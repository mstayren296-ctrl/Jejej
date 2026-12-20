package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.os.Build
import android.util.Base64
import android.util.Log
import com.example.data.FirebaseBootstrap
import com.example.data.UserProfile
import com.example.data.VoiceParticipant
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Real-time crystal-clear multi-speaker group voice engine.
 * - Captures 24kHz wideband HD speech (with 16kHz automatic hardware fallback).
 * - Uses VOICE_COMMUNICATION source + hardware AcousticEchoCanceler & NoiseSuppressor,
 *   while intentionally keeping hardware AGC off so silence never pumps background hiss.
 * - Applies 120Hz high-pass filtering, speech-band (>260Hz) dual-condition VAD gate,
 *   soft-knee downward noise expander, speech-only adaptive leveller, presence clarity,
 *   and zero-click fade-in / fade-out tails so idle silence transmits 0 noise.
 */
class GroupVoiceEngine(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val rtdb = FirebaseBootstrap.rtdb
    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val playbackExecutor = Executors.newSingleThreadExecutor()

    private val _activeGroupId = MutableStateFlow<String?>(null)
    val activeGroupId: StateFlow<String?> = _activeGroupId.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isCameraOn = MutableStateFlow(false)
    val isCameraOn: StateFlow<Boolean> = _isCameraOn.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(true)
    val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

    private val _localSpeakingLevel = MutableStateFlow(0f)
    val localSpeakingLevel: StateFlow<Float> = _localSpeakingLevel.asStateFlow()

    private val _participants = MutableStateFlow<List<VoiceParticipant>>(emptyList())
    val participants: StateFlow<List<VoiceParticipant>> = _participants.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    fun clearVoiceError() {
        _voiceError.value = null
    }

    private var captureJob: Job? = null
    private var membersRef: DatabaseReference? = null
    private var membersListener: ValueEventListener? = null
    private var audioRef: DatabaseReference? = null
    private var audioListener: ChildEventListener? = null
    private var offsetRef: DatabaseReference? = null
    private var offsetListener: ValueEventListener? = null
    private var myMemberRef: DatabaseReference? = null
    private var myAudioRef: DatabaseReference? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private data class RemoteTrackHolder(val sampleRate: Int, val track: AudioTrack)

    private val remoteTracks = ConcurrentHashMap<String, RemoteTrackHolder>()
    private val remoteLastSeq = ConcurrentHashMap<String, Long>()
    private val remoteDecoderStates = ConcurrentHashMap<String, ImaAdpcm.State>()

    private var currentUid: String = ""
    private var currentUser: UserProfile = UserProfile()

    @Volatile
    private var serverOffsetMs: Long = 0L

    @Volatile
    private var joinedAtServerMs: Long = 0L

    @Volatile
    private var lastRemoteAudioAtMs: Long = 0L

    // Voice note recorder
    private var voiceNoteRecorder: MediaRecorder? = null
    private var voiceNoteFile: File? = null
    private var voiceNoteStartMillis: Long = 0L

    private fun serverNowMs(): Long = System.currentTimeMillis() + serverOffsetMs

    @SuppressLint("MissingPermission")
    fun joinVoiceRoom(groupId: String, uid: String, user: UserProfile) {
        if (_activeGroupId.value == groupId) return
        leaveVoiceRoom()

        currentUid = uid
        currentUser = user
        joinedAtServerMs = serverNowMs()
        lastRemoteAudioAtMs = 0L
        _voiceError.value = null
        _activeGroupId.value = groupId
        _isMuted.value = false
        _isSpeakerOn.value = true

        requestVoiceAudioFocus()
        configureCommunicationAudio(speakerOn = true)

        val oRef = rtdb.getReference(".info/serverTimeOffset")
        val oListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val offset = snapshot.getValue(Long::class.java) ?: 0L
                serverOffsetMs = offset
                if (joinedAtServerMs <= 0L) {
                    joinedAtServerMs = System.currentTimeMillis() + offset
                }
            }

            override fun onCancelled(error: DatabaseError) = Unit
        }
        offsetRef = oRef
        offsetListener = oListener
        oRef.addValueEventListener(oListener)

        val roomBase = rtdb.getReference("voice_rooms").child(groupId)
        val mRef = roomBase.child("members")
        val aRef = roomBase.child("audio")
        membersRef = mRef
        audioRef = aRef

        val selfMember = mRef.child(uid)
        val selfAudio = aRef.child(uid)
        myMemberRef = selfMember
        myAudioRef = selfAudio

        selfMember.onDisconnect().removeValue()
        selfAudio.onDisconnect().removeValue()

        pushMemberPresence(speakingLevel = 0f)

        val mListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    val memberUid = child.key ?: return@mapNotNull null
                    VoiceParticipant(
                        uid = memberUid,
                        fullName = child.child("fullName").getValue(String::class.java).orEmpty(),
                        username = child.child("username").getValue(String::class.java).orEmpty(),
                        avatarUrl = child.child("avatarUrl").getValue(String::class.java).orEmpty(),
                        isMuted = child.child("isMuted").getValue(Boolean::class.java) ?: false,
                        isCameraOn = child.child("isCameraOn").getValue(Boolean::class.java) ?: false,
                        speakingLevel = (child.child("speakingLevel").getValue(Double::class.java) ?: 0.0).toFloat()
                    )
                }
                _participants.value = list
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Members listener cancelled: ${error.message}")
                _voiceError.value = "Voice room sync error: ${error.message}"
            }
        }
        membersListener = mListener
        mRef.addValueEventListener(mListener)

        val aListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                handleIncomingAudio(snapshot)
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                handleIncomingAudio(snapshot)
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                val speakerUid = snapshot.key ?: return
                releaseRemoteTrack(speakerUid)
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) = Unit

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Audio listener cancelled: ${error.message}")
                _voiceError.value = "Voice audio stream error: ${error.message}"
            }
        }
        audioListener = aListener
        aRef.addChildEventListener(aListener)

        startCaptureLoop(uid, selfAudio)
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        if (next) _localSpeakingLevel.value = 0f
        pushMemberPresence(speakingLevel = 0f)
    }

    fun setCameraEnabled(enabled: Boolean) {
        if (_isCameraOn.value == enabled) return
        _isCameraOn.value = enabled
        pushMemberPresence(speakingLevel = _localSpeakingLevel.value)
    }

    fun toggleCamera() {
        setCameraEnabled(!_isCameraOn.value)
    }

    fun toggleSpeakerphone() {
        val next = !_isSpeakerOn.value
        _isSpeakerOn.value = next
        configureCommunicationAudio(speakerOn = next)
    }

    fun leaveVoiceRoom() {
        captureJob?.cancel()
        captureJob = null
        _localSpeakingLevel.value = 0f
        _isCameraOn.value = false

        membersListener?.let { listener -> membersRef?.removeEventListener(listener) }
        audioListener?.let { listener -> audioRef?.removeEventListener(listener) }
        offsetListener?.let { listener -> offsetRef?.removeEventListener(listener) }
        membersListener = null
        audioListener = null
        offsetListener = null
        offsetRef = null

        myMemberRef?.removeValue()
        myAudioRef?.removeValue()
        myMemberRef = null
        myAudioRef = null
        membersRef = null
        audioRef = null

        remoteTracks.keys.toList().forEach { releaseRemoteTrack(it) }
        remoteLastSeq.clear()
        remoteDecoderStates.clear()

        _participants.value = emptyList()
        _activeGroupId.value = null
        resetAudioMode()
    }

    @SuppressLint("MissingPermission")
    private fun startCaptureLoop(uid: String, selfAudioRef: DatabaseReference) {
        captureJob = engineScope.launch {
            var activeSampleRate = SAMPLE_RATE_HD
            var minBuf = AudioRecord.getMinBufferSize(
                activeSampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) {
                activeSampleRate = SAMPLE_RATE_STD
                minBuf = AudioRecord.getMinBufferSize(
                    activeSampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            }
            val frameSamples = (activeSampleRate * FRAME_DURATION_MS) / 1000
            val safeBufBytes = minBuf.coerceAtLeast(frameSamples * 4) * 2

            var recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                activeSampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                safeBufBytes
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED && activeSampleRate != SAMPLE_RATE_STD) {
                runCatching { recorder.release() }
                activeSampleRate = SAMPLE_RATE_STD
                val stdFrames = (activeSampleRate * FRAME_DURATION_MS) / 1000
                val stdMin = AudioRecord.getMinBufferSize(
                    activeSampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(stdFrames * 4)
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    activeSampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    stdMin * 2
                )
            }
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                runCatching { recorder.release() }
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    activeSampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    safeBufBytes
                )
            }
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                runCatching { recorder.release() }
                Log.e(TAG, "AudioRecord failed to initialize")
                _voiceError.value = "Microphone capture could not start. Check audio permissions."
                return@launch
            }

            // Hardware AEC + NoiseSuppressor enabled; hardware AGC intentionally kept OFF
            // so silence never causes mic gain pumping or continuous background static.
            val aec = runCatching {
                if (AcousticEchoCanceler.isAvailable()) {
                    AcousticEchoCanceler.create(recorder.audioSessionId)?.apply { enabled = true }
                } else null
            }.getOrNull()
            val ns = runCatching {
                if (NoiseSuppressor.isAvailable()) {
                    NoiseSuppressor.create(recorder.audioSessionId)?.apply { enabled = true }
                } else null
            }.getOrNull()

            val activeFrameSamples = (activeSampleRate * FRAME_DURATION_MS) / 1000
            val pcmBuffer = ShortArray(activeFrameSamples)
            val filteredFloat = FloatArray(activeFrameSamples)
            val cleanBuffer = ShortArray(activeFrameSamples)
            val encoderState = ImaAdpcm.State()
            var seq = 0L
            var lastLevelPush = 0L

            // 120Hz high-pass filter coefficients (cuts AC mains hum, DC offset, wind/fan rumble)
            val hpAlpha = if (activeSampleRate >= 24000) 0.969f else 0.954f
            var hpPrevIn = 0f
            var hpPrevOut = 0f

            // 260Hz speech-presence detector filter (keeps steady low hum from triggering VAD)
            val speechHpAlpha = if (activeSampleRate >= 24000) 0.934f else 0.903f
            var spPrevIn = 0f
            var spPrevOut = 0f

            // Clarity presence shelf state
            var preEmphPrev = 0f

            // Adaptive VAD + software speech leveller state
            var noiseFloorRms = 0.005f
            var speechGain = 1.9f
            var consecutiveVoiceFrames = 0
            var hangoverFramesLeft = 0
            var isGateOpen = false
            var wasSpeakingPushed = false
            var warmupFrames = 5

            try {
                recorder.startRecording()
                while (isActive && _activeGroupId.value != null) {
                    val read = recorder.read(pcmBuffer, 0, activeFrameSamples)
                    if (read <= 0) continue

                    // Discard initial hardware startup click/transient frames
                    if (warmupFrames > 0) {
                        warmupFrames -= 1
                        continue
                    }

                    if (_isMuted.value) {
                        isGateOpen = false
                        consecutiveVoiceFrames = 0
                        hangoverFramesLeft = 0
                        encoderState.reset()
                        _localSpeakingLevel.value = 0f
                        if (wasSpeakingPushed) {
                            wasSpeakingPushed = false
                            pushMemberPresence(speakingLevel = 0f)
                        }
                        continue
                    }

                    // Step 1: 120Hz High-Pass Filter + Speech-Band (>260Hz) VAD Energy Measurement
                    var sumSqTotal = 0.0
                    var sumSqSpeech = 0.0
                    var peakAbs = 0f
                    for (i in 0 until read) {
                        val x = pcmBuffer[i] / 32768f
                        val y = hpAlpha * (hpPrevOut + x - hpPrevIn)
                        hpPrevIn = x
                        hpPrevOut = y
                        filteredFloat[i] = y

                        val sp = speechHpAlpha * (spPrevOut + y - spPrevIn)
                        spPrevIn = y
                        spPrevOut = sp

                        val ay = abs(y)
                        if (ay > peakAbs) peakAbs = ay
                        sumSqTotal += (y * y).toDouble()
                        sumSqSpeech += (sp * sp).toDouble()
                    }
                    val rawRms = sqrt(sumSqTotal / read).toFloat()
                    val speechRms = sqrt(sumSqSpeech / read).toFloat()

                    val now = System.currentTimeMillis()
                    val echoGuardMultiplier = if (_isSpeakerOn.value && (now - lastRemoteAudioAtMs) < 160L) {
                        1.35f
                    } else {
                        1.0f
                    }

                    // Step 2: Adaptive Noise Floor Tracking (strictly while gate is closed)
                    if (!isGateOpen) {
                        val measuredFloor = minOf(rawRms, speechRms * 1.15f).coerceIn(0.002f, 0.014f)
                        noiseFloorRms = if (measuredFloor < noiseFloorRms) {
                            noiseFloorRms * 0.80f + measuredFloor * 0.20f
                        } else {
                            noiseFloorRms * 0.985f + measuredFloor * 0.015f
                        }
                    }

                    val openThreshold = max(noiseFloorRms * 3.5f, MIN_VOICE_OPEN_RMS) * echoGuardMultiplier
                    val closeThreshold = max(noiseFloorRms * 2.2f, MIN_VOICE_CLOSE_RMS) * echoGuardMultiplier
                    val minPeakThreshold = MIN_VOICE_PEAK * echoGuardMultiplier

                    var isOpeningFrame = false
                    var isTailClosingFrame = false
                    var hangoverGain = 1.0f

                    if (isGateOpen) {
                        if (speechRms >= closeThreshold && peakAbs >= minPeakThreshold * 0.65f) {
                            hangoverFramesLeft = HANGOVER_FRAMES
                        } else if (hangoverFramesLeft > 0) {
                            hangoverGain = when (hangoverFramesLeft) {
                                3 -> 0.55f
                                2 -> 0.24f
                                else -> 0.0f
                            }
                            if (hangoverFramesLeft == 1) {
                                isTailClosingFrame = true
                            }
                            hangoverFramesLeft -= 1
                        } else {
                            isGateOpen = false
                            consecutiveVoiceFrames = 0
                            encoderState.reset()
                        }
                    } else {
                        if (speechRms >= openThreshold && peakAbs >= minPeakThreshold) {
                            consecutiveVoiceFrames += 1
                            // Fast 1-frame onset on clear voice so start of words never clips
                            if (speechRms >= openThreshold * 1.25f || consecutiveVoiceFrames >= ATTACK_FRAMES) {
                                isGateOpen = true
                                isOpeningFrame = true
                                hangoverFramesLeft = HANGOVER_FRAMES
                                encoderState.reset()
                            }
                        } else {
                            consecutiveVoiceFrames = 0
                        }
                    }

                    // Silence Gate Closed -> Transmit ZERO bytes so listener hears absolute silence
                    if (!isGateOpen) {
                        _localSpeakingLevel.value = 0f
                        if (wasSpeakingPushed && now - lastLevelPush > 150L) {
                            lastLevelPush = now
                            wasSpeakingPushed = false
                            pushMemberPresence(speakingLevel = 0f)
                        }
                        continue
                    }

                    // Step 3: Speech-Only Adaptive Leveller (boosts clear speech, NEVER silence)
                    if (speechRms >= closeThreshold && hangoverGain > 0.8f) {
                        val desiredGain = (TARGET_SPEECH_RMS / max(rawRms, 0.02f)).coerceIn(1.2f, 3.0f)
                        val coeff = if (desiredGain < speechGain) 0.25f else 0.06f
                        speechGain = speechGain * (1f - coeff) + desiredGain * coeff
                    }

                    val normalizedLevel = ((speechRms - closeThreshold * 0.4f) * 6.5f).coerceIn(0.08f, 1f)
                    _localSpeakingLevel.value = normalizedLevel
                    wasSpeakingPushed = true
                    if (now - lastLevelPush > 200L) {
                        lastLevelPush = now
                        pushMemberPresence(speakingLevel = normalizedLevel)
                    }

                    // Step 4: Soft-Knee Downward Noise Expander + Clarity Presence + Zero-Click Fade Envelope
                    val noiseGateFloor = max(noiseFloorRms * 1.8f, 0.008f)
                    val fadeInSamples = minOf(read, (activeSampleRate * 6) / 1000)

                    for (i in 0 until read) {
                        var s = filteredFloat[i]

                        // Soft-knee downward expander suppresses tiny room noise between syllables
                        val absS = abs(s)
                        if (absS < noiseGateFloor) {
                            val ratio = absS / noiseGateFloor
                            s *= (ratio * ratio)
                        }

                        // Subtle high-frequency voice clarity shelf
                        val clarity = s + 0.16f * (s - preEmphPrev)
                        preEmphPrev = s

                        // Smooth fade-in at start of speech & fade-to-zero on final closing frame
                        var env = hangoverGain
                        if (isOpeningFrame && i < fadeInSamples) {
                            env *= (i.toFloat() / fadeInSamples.toFloat())
                        }
                        if (isTailClosingFrame) {
                            val tailFrac = 1f - (i.toFloat() / read.toFloat())
                            env = (0.20f * tailFrac).coerceAtLeast(0f)
                        }

                        val shaped = tanh((clarity * speechGain * env).toDouble())
                        cleanBuffer[i] = (shaped * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
                    }

                    if (isTailClosingFrame) {
                        isGateOpen = false
                        consecutiveVoiceFrames = 0
                        hangoverFramesLeft = 0
                    }

                    val encoded = ImaAdpcm.encode(cleanBuffer, read, encoderState)
                    val b64 = Base64.encodeToString(encoded, Base64.NO_WRAP)
                    seq += 1L
                    selfAudioRef.setValue(
                        mapOf(
                            "uid" to uid,
                            "v" to 2,
                            "sr" to activeSampleRate,
                            "seq" to seq,
                            "ts" to ServerValue.TIMESTAMP,
                            "pcm" to b64
                        )
                    )

                    if (isTailClosingFrame) {
                        encoderState.reset()
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Capture loop stopped", e)
            } finally {
                runCatching { recorder.stop() }
                runCatching { recorder.release() }
                runCatching { aec?.release() }
                runCatching { ns?.release() }
            }
        }
    }

    private fun handleIncomingAudio(snapshot: DataSnapshot) {
        val speakerUid = snapshot.key ?: return
        if (speakerUid == currentUid) return
        val ts = snapshot.child("ts").getValue(Long::class.java) ?: 0L
        val nowServer = serverNowMs()
        if (ts > 0L && (nowServer - ts > 2_000L || ts < joinedAtServerMs - 2_000L)) {
            return
        }
        val seq = snapshot.child("seq").getValue(Long::class.java) ?: return
        val last = remoteLastSeq[speakerUid] ?: -1L
        if (seq <= last) return
        remoteLastSeq[speakerUid] = seq

        val codecVersion = snapshot.child("v").getValue(Int::class.java) ?: 1
        val sampleRate = (snapshot.child("sr").getValue(Int::class.java) ?: SAMPLE_RATE_STD)
            .coerceIn(8000, 48000)

        val b64 = snapshot.child("pcm").getValue(String::class.java) ?: return
        val bytes = runCatching { Base64.decode(b64, Base64.DEFAULT) }.getOrNull() ?: return
        if (bytes.size <= 4) return

        playbackExecutor.execute {
            if (_activeGroupId.value == null) return@execute
            val state = remoteDecoderStates.getOrPut(speakerUid) { ImaAdpcm.State() }
            val pcm = if (codecVersion >= 2) {
                ImaAdpcm.decodeV2(bytes, state)
            } else {
                ImaAdpcm.decodeLegacy(bytes, state)
            }
            if (pcm.isEmpty()) return@execute

            // Compute RMS and clamp ultra-low quantization floor to exact zero
            var sumSq = 0.0
            for (i in pcm.indices) {
                val n = pcm[i] / 32768.0
                sumSq += n * n
            }
            val frameRms = sqrt(sumSq / pcm.size).toFloat()
            if (frameRms < 0.0045f) {
                pcm.fill(0)
            } else {
                for (i in pcm.indices) {
                    val sampleNorm = pcm[i] / 32768.0
                    val absS = abs(sampleNorm)
                    val cleaned = if (absS < 0.006) {
                        val r = absS / 0.006
                        sampleNorm * (r * r)
                    } else {
                        sampleNorm
                    }
                    val out = tanh(cleaned * RECEIVE_GAIN)
                    pcm[i] = (out * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
                }
            }

            lastRemoteAudioAtMs = System.currentTimeMillis()
            val track = getOrCreateRemoteTrack(speakerUid, sampleRate)
            runCatching {
                track.write(pcm, 0, pcm.size)
            }
        }
    }

    private fun getOrCreateRemoteTrack(speakerUid: String, sampleRate: Int): AudioTrack {
        val existing = remoteTracks[speakerUid]
        if (existing != null && existing.sampleRate == sampleRate) {
            return existing.track
        }
        if (existing != null) {
            runCatching { existing.track.stop() }
            runCatching { existing.track.release() }
            remoteTracks.remove(speakerUid)
        }

        val frameSamples = (sampleRate * FRAME_DURATION_MS) / 1000
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(frameSamples * 6)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
            .apply {
                setVolume(AudioTrack.getMaxVolume())
                play()
            }

        remoteTracks[speakerUid] = RemoteTrackHolder(sampleRate, track)
        return track
    }

    private fun releaseRemoteTrack(speakerUid: String) {
        remoteLastSeq.remove(speakerUid)
        remoteDecoderStates.remove(speakerUid)
        remoteTracks.remove(speakerUid)?.let { holder ->
            runCatching { holder.track.stop() }
            runCatching { holder.track.release() }
        }
    }

    private fun pushMemberPresence(speakingLevel: Float) {
        val ref = myMemberRef ?: return
        ref.setValue(
            mapOf(
                "fullName" to currentUser.fullName.ifBlank { currentUser.username.ifBlank { "Vesper Member" } },
                "username" to currentUser.username.ifBlank { "member" },
                "avatarUrl" to currentUser.resolvedAvatarRef,
                "isMuted" to _isMuted.value,
                "isCameraOn" to _isCameraOn.value,
                "speakingLevel" to speakingLevel.toDouble()
            )
        ).addOnFailureListener { err ->
            Log.w(TAG, "Presence update failed: ${err.message}")
        }
    }

    private fun requestVoiceAudioFocus() {
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener { }
                    .build()
                audioFocusRequest = req
                audioManager.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                audioManager.requestAudioFocus(
                    null,
                    AudioManager.STREAM_VOICE_CALL,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                )
            }
        }
    }

    private fun configureCommunicationAudio(speakerOn: Boolean) {
        runCatching {
            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val devices = audioManager.availableCommunicationDevices
                val target = if (speakerOn) {
                    devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                } else {
                    devices.firstOrNull {
                        it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                            it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
                    }
                }
                if (target != null) {
                    audioManager.setCommunicationDevice(target)
                } else {
                    audioManager.clearCommunicationDevice()
                }
            } else {
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = speakerOn
            }
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
            val curVol = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
            if (curVol < maxVol / 2 && maxVol > 0) {
                audioManager.setStreamVolume(AudioManager.STREAM_VOICE_CALL, (maxVol * 0.85f).toInt().coerceAtLeast(1), 0)
            }
        }
    }

    private fun resetAudioMode() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                audioManager.clearCommunicationDevice()
            } else {
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = false
            }
            audioManager.mode = AudioManager.MODE_NORMAL
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(null)
            }
        }
    }

    // HD Wideband AAC-LC Voice Note Recording for Group Chat (VOICE_RECOGNITION avoids call-band hiss)
    fun startVoiceNoteRecording(): Boolean {
        stopVoiceNoteRecording(discard = true)
        return try {
            val file = File(appContext.cacheDir, "vesper_voice_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(48000)
                setAudioEncodingBitRate(160000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            voiceNoteRecorder = recorder
            voiceNoteFile = file
            voiceNoteStartMillis = System.currentTimeMillis()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start voice note", e)
            stopVoiceNoteRecording(discard = true)
            false
        }
    }

    fun stopVoiceNoteRecording(discard: Boolean = false): Pair<File, Int>? {
        val recorder = voiceNoteRecorder ?: return null
        val file = voiceNoteFile
        voiceNoteRecorder = null
        voiceNoteFile = null

        val durationSec = ((System.currentTimeMillis() - voiceNoteStartMillis) / 1000L)
            .toInt()
            .coerceAtLeast(1)

        runCatching { recorder.stop() }
        runCatching { recorder.release() }

        if (discard || file == null || !file.exists() || file.length() < 512L) {
            file?.delete()
            return null
        }
        return file to durationSec
    }

    fun release() {
        leaveVoiceRoom()
        stopVoiceNoteRecording(discard = true)
        playbackExecutor.shutdownNow()
    }

    companion object {
        private const val TAG = "GroupVoiceEngine"
        private const val SAMPLE_RATE_HD = 24000
        private const val SAMPLE_RATE_STD = 16000
        private const val FRAME_DURATION_MS = 40 // crisp 40ms low-latency frame
        private const val MIN_VOICE_OPEN_RMS = 0.022f
        private const val MIN_VOICE_CLOSE_RMS = 0.014f
        private const val MIN_VOICE_PEAK = 0.055f
        private const val TARGET_SPEECH_RMS = 0.18f
        private const val ATTACK_FRAMES = 2
        private const val HANGOVER_FRAMES = 3 // ~120ms smooth tail with zero-fade
        private const val RECEIVE_GAIN = 1.15
    }
}

/**
 * Lightweight 4:1 IMA-ADPCM codec for crystal-clear speech over low bandwidth.
 */
private object ImaAdpcm {
    data class State(var predictor: Int = 0, var index: Int = 0) {
        fun reset() {
            predictor = 0
            index = 0
        }
    }

    private val INDEX_TABLE = intArrayOf(
        -1, -1, -1, -1, 2, 4, 6, 8,
        -1, -1, -1, -1, 2, 4, 6, 8
    )

    private val STEP_TABLE = intArrayOf(
        7, 8, 9, 10, 11, 12, 13, 14, 16, 17,
        19, 21, 23, 25, 28, 31, 34, 37, 41, 45,
        50, 55, 60, 66, 73, 80, 88, 97, 107, 118,
        130, 143, 157, 173, 190, 209, 230, 253, 279, 307,
        337, 371, 408, 449, 494, 544, 598, 658, 724, 796,
        876, 963, 1060, 1166, 1282, 1411, 1552, 1707, 1878, 2066,
        2272, 2499, 2749, 3024, 3327, 3660, 4026, 4428, 4871, 5358,
        5894, 6484, 7132, 7845, 8630, 9493, 10442, 11487, 12635, 13899,
        15289, 16818, 18500, 20350, 22385, 24623, 27086, 29794, 32767
    )

    fun encode(pcm: ShortArray, count: Int, state: State): ByteArray {
        val outSize = 5 + (count + 1) / 2
        val out = ByteArray(outSize)
        val pred = state.predictor.coerceIn(-32768, 32767)
        out[0] = (pred and 0xFF).toByte()
        out[1] = ((pred shr 8) and 0xFF).toByte()
        out[2] = state.index.coerceIn(0, 88).toByte()
        out[3] = ((count shr 8) and 0xFF).toByte()
        out[4] = (count and 0xFF).toByte()

        var outPos = 5
        var highNibble = false
        var currentByte = 0

        for (i in 0 until count) {
            val nibble = encodeSample(pcm[i].toInt(), state)
            if (!highNibble) {
                currentByte = nibble and 0x0F
                highNibble = true
            } else {
                currentByte = currentByte or ((nibble and 0x0F) shl 4)
                out[outPos++] = currentByte.toByte()
                highNibble = false
            }
        }
        if (highNibble && outPos < out.size) {
            out[outPos] = currentByte.toByte()
        }
        return out
    }

    fun decodeV2(data: ByteArray, state: State): ShortArray {
        if (data.size <= 5) return ShortArray(0)
        val predLow = data[0].toInt() and 0xFF
        val predHigh = data[1].toInt()
        state.predictor = ((predHigh shl 8) or predLow).toShort().toInt()
        state.index = (data[2].toInt() and 0xFF).coerceIn(0, 88)
        val expectedCount = ((data[3].toInt() and 0xFF) shl 8) or (data[4].toInt() and 0xFF)
        val maxSamples = (data.size - 5) * 2
        val count = expectedCount.coerceIn(0, maxSamples)
        if (count == 0) return ShortArray(0)

        val pcm = ShortArray(count)
        var outIdx = 0
        for (i in 5 until data.size) {
            val b = data[i].toInt() and 0xFF
            if (outIdx < count) {
                pcm[outIdx++] = decodeSample(b and 0x0F, state).toShort()
            }
            if (outIdx < count) {
                pcm[outIdx++] = decodeSample((b shr 4) and 0x0F, state).toShort()
            }
        }
        return pcm
    }

    fun decodeLegacy(data: ByteArray, state: State): ShortArray {
        if (data.size <= 4) return ShortArray(0)
        val predLow = data[0].toInt() and 0xFF
        val predHigh = data[1].toInt()
        state.predictor = ((predHigh shl 8) or predLow).toShort().toInt()
        state.index = (data[2].toInt() and 0xFF).coerceIn(0, 88)

        val nibbleBytes = data.size - 4
        val pcm = ShortArray(nibbleBytes * 2)
        var outIdx = 0
        for (i in 4 until data.size) {
            val b = data[i].toInt() and 0xFF
            pcm[outIdx++] = decodeSample(b and 0x0F, state).toShort()
            pcm[outIdx++] = decodeSample((b shr 4) and 0x0F, state).toShort()
        }
        return pcm
    }

    private fun encodeSample(sample: Int, state: State): Int {
        var diff = sample - state.predictor
        var nibble = 0
        if (diff < 0) {
            nibble = 8
            diff = -diff
        }
        var step = STEP_TABLE[state.index]
        var vpdiff = step shr 3
        if (diff >= step) {
            nibble = nibble or 4
            diff -= step
            vpdiff += step
        }
        step = step shr 1
        if (diff >= step) {
            nibble = nibble or 2
            diff -= step
            vpdiff += step
        }
        step = step shr 1
        if (diff >= step) {
            nibble = nibble or 1
            vpdiff += step
        }
        if ((nibble and 8) != 0) {
            state.predictor -= vpdiff
        } else {
            state.predictor += vpdiff
        }
        state.predictor = state.predictor.coerceIn(-32768, 32767)
        state.index = (state.index + INDEX_TABLE[nibble]).coerceIn(0, 88)
        return nibble
    }

    private fun decodeSample(nibble: Int, state: State): Int {
        val step = STEP_TABLE[state.index]
        var vpdiff = step shr 3
        if ((nibble and 4) != 0) vpdiff += step
        if ((nibble and 2) != 0) vpdiff += (step shr 1)
        if ((nibble and 1) != 0) vpdiff += (step shr 2)
        if ((nibble and 8) != 0) {
            state.predictor -= vpdiff
        } else {
            state.predictor += vpdiff
        }
        state.predictor = state.predictor.coerceIn(-32768, 32767)
        state.index = (state.index + INDEX_TABLE[nibble]).coerceIn(0, 88)
        return state.predictor
    }
}
