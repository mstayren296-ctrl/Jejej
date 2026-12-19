package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs
import kotlin.math.max

data class UploadSafetyVerdict(
    val isSafe: Boolean,
    val category: String = "",
    val reason: String = "",
    val userMessage: String = ""
) {
    companion object {
        val SAFE = UploadSafetyVerdict(isSafe = true)
    }
}

/**
 * Lightweight automatic safety guard that intercepts inappropriate text,
 * unsafe filenames, admin-blocked terms, and explicit visual frames
 * right when a user tries to upload or post.
 */
object UploadSafetyGuard {

    private val EXPLICIT_AND_ABUSE_TERMS = setOf(
        // English explicit / 18+ / severe abuse
        "porn", "porno", "pornography", "pornhub", "xvideos", "xnxx", "xhamster",
        "redtube", "youporn", "onlyfans", "nsfw", "hentai", "xxx", "18plus",
        "nude", "nudes", "nudity", "naked", "blowjob", "handjob", "rimjob",
        "footjob", "boobs", "tits", "titties", "pussy", "vagina", "penis",
        "dick", "cock", "cumshot", "creampie", "gangbang", "threesome",
        "orgasm", "masturbate", "masturbation", "dildo", "vibrator", "stripper",
        "striptease", "camgirl", "escort", "prostitute", "brothel", "incest",
        "rapist", "rape", "molest", "childporn", "cpvideo", "bestiality",
        "fuck", "fucking", "fucker", "motherfucker", "shit", "bitch", "whore",
        "slut", "cunt", "asshole", "bastard", "dickhead",
        // Severe violence / self-harm / hate / illegal scams
        "behead", "beheading", "gore", "kill yourself", "kys", "suicide",
        "selfharm", "bombmaking", "terrorist", "isis", "cocaine", "heroin",
        "methamphetamine", "phishing", "carding",
        // Banglish / Romanized Bengali & South Asian explicit / abusive terms
        "chuda", "chudi", "choda", "chudai", "chodon", "magi", "khanki",
        "beshya", "randi", "vodai", "bhoda", "voda", "bara", "baler",
        "madarchod", "bainchod", "behenchod", "bhosdike", "chutiya", "gandu",
        "haramjada", "haramkhor", "nangta", "lengta", "chudling", "sexyvideo",
        "sexvideo", "hotvideo", "desisex", "bengalisex"
    )

    private val UNICODE_BLOCKED_TERMS = listOf(
        "চোদা", "চুদা", "চুদি", "চুদ", "মাগি", "মাগী", "খানকি", "খাঁকি",
        "বেশ্যা", "রান্ডি", "ভোদা", "ভোদাই", "গুদ", "বাঁড়া", "ধন", "মাদারচোদ",
        "বাইনচোদ", "খানকির", "ন্যুড", "নুড", "পর্ন", "পর্নোগ্রাফি", "সেক্স ভিডিও",
        "বালের", "হারামজাদা", "লেংটা", "ন্যাংটা"
    )

    private val SUGGESTIVE_HINT_TERMS = setOf(
        "sex", "sexy", "hot", "18+", "adult", "erotic", "bikini", "lingerie",
        "strip", "uncensored", "leaked", "mms", "viralmms", "privatemms"
    )

    private val WHITESPACE_AND_SYMBOLS = Regex("[\\s._\\-*~`|/\\\\]+")
    private val NON_ALNUM_OR_BENGALI = Regex("[^a-z0-9\\u0980-\\u09FF\\s]")

    fun checkTextSafety(
        text: String,
        adminBlockedKeywords: List<String> = emptyList()
    ): UploadSafetyVerdict {
        val raw = text.trim()
        if (raw.isBlank()) return UploadSafetyVerdict.SAFE

        val lower = raw.lowercase()
        val leetNormalized = normalizeLeetspeak(lower)
        val spacedClean = NON_ALNUM_OR_BENGALI.replace(leetNormalized, " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val compact = WHITESPACE_AND_SYMBOLS.replace(leetNormalized, "")

        // 1. Admin custom blocked keywords
        for (kw in adminBlockedKeywords) {
            val cleanKw = kw.trim().lowercase()
            if (cleanKw.isBlank()) continue
            val normKw = WHITESPACE_AND_SYMBOLS.replace(normalizeLeetspeak(cleanKw), "")
            if (lower.contains(cleanKw) || spacedClean.contains(cleanKw) || (normKw.length >= 3 && compact.contains(normKw))) {
                return UploadSafetyVerdict(
                    isSafe = false,
                    category = "Restricted Keyword",
                    reason = "Matched restricted word: $cleanKw",
                    userMessage = "Upload blocked: Restricted or inappropriate word detected."
                )
            }
        }

        // 2. Bengali / Unicode severe terms
        for (bnTerm in UNICODE_BLOCKED_TERMS) {
            if (lower.contains(bnTerm) || compact.contains(bnTerm)) {
                return UploadSafetyVerdict(
                    isSafe = false,
                    category = "Inappropriate Content",
                    reason = "Matched restricted Bengali term",
                    userMessage = "Upload blocked: Inappropriate or abusive language is not allowed."
                )
            }
        }

        // 3. Token-level & phrase-level check for English / Banglish terms
        val tokens = spacedClean.split(' ').filter { it.isNotBlank() }
        for (token in tokens) {
            val collapsed = collapseRepeatedChars(token)
            if (token in EXPLICIT_AND_ABUSE_TERMS || collapsed in EXPLICIT_AND_ABUSE_TERMS) {
                return UploadSafetyVerdict(
                    isSafe = false,
                    category = "Explicit / Abusive Text",
                    reason = "Matched unsafe token: $token",
                    userMessage = "Upload blocked: Explicit, abusive, or unsafe content is not allowed."
                )
            }
        }

        val compactCollapsed = collapseRepeatedChars(compact)
        for (term in EXPLICIT_AND_ABUSE_TERMS) {
            val cleanTerm = term.replace(" ", "")
            if (cleanTerm.length >= 4 && (compact.contains(cleanTerm) || compactCollapsed.contains(cleanTerm))) {
                // Guard against innocent short substrings like "cockpit", "dickens", "cocktail", "scunthorpe"
                if (cleanTerm in setOf("cock", "dick", "cunt", "shit", "fuck", "porn", "nude", "rape", "gore", "bara")) {
                    if (spacedClean.split(' ').any { w -> w == cleanTerm || w.startsWith(cleanTerm) && w.length <= cleanTerm.length + 3 }) {
                        return UploadSafetyVerdict(
                            isSafe = false,
                            category = "Explicit / Abusive Text",
                            reason = "Matched unsafe phrase pattern ($cleanTerm)",
                            userMessage = "Upload blocked: Explicit, abusive, or unsafe content is not allowed."
                        )
                    }
                } else {
                    return UploadSafetyVerdict(
                        isSafe = false,
                        category = "Explicit / Abusive Text",
                        reason = "Matched unsafe phrase ($cleanTerm)",
                        userMessage = "Upload blocked: Explicit, abusive, or unsafe content is not allowed."
                    )
                }
            }
        }

        return UploadSafetyVerdict.SAFE
    }

    fun inspectUploadMetadata(
        context: Context,
        mediaUri: Uri?,
        title: String,
        caption: String,
        soundLabel: String = "",
        adminBlockedKeywords: List<String> = emptyList()
    ): UploadSafetyVerdict {
        val textVerdict = checkTextSafety("$title $caption $soundLabel", adminBlockedKeywords)
        if (!textVerdict.isSafe) return textVerdict

        if (mediaUri != null) {
            val fileName = resolveUriDisplayName(context, mediaUri)
            if (fileName.isNotBlank()) {
                val fileVerdict = checkTextSafety(fileName, adminBlockedKeywords)
                if (!fileVerdict.isSafe) {
                    return fileVerdict.copy(
                        category = "Unsafe Media File",
                        reason = "Blocked filename: $fileName",
                        userMessage = "Upload blocked: Selected media file name indicates restricted/unsafe content."
                    )
                }
            }
        }
        return UploadSafetyVerdict.SAFE
    }

    suspend fun inspectUploadDeep(
        context: Context,
        mediaUri: Uri?,
        isVideo: Boolean,
        title: String,
        caption: String,
        soundLabel: String = "",
        extractedFrames: List<File> = emptyList(),
        customThumbUri: Uri? = null,
        adminBlockedKeywords: List<String> = emptyList()
    ): UploadSafetyVerdict = withContext(Dispatchers.IO) {
        val metaVerdict = inspectUploadMetadata(
            context = context,
            mediaUri = mediaUri,
            title = title,
            caption = caption,
            soundLabel = soundLabel,
            adminBlockedKeywords = adminBlockedKeywords
        )
        if (!metaVerdict.isSafe) return@withContext metaVerdict

        if (mediaUri == null) return@withContext UploadSafetyVerdict.SAFE

        val fileName = resolveUriDisplayName(context, mediaUri)
        val combinedHint = "$title $caption $fileName".lowercase()
        val hasSuggestiveHint = SUGGESTIVE_HINT_TERMS.any { hint ->
            combinedHint.contains(hint)
        }

        val bitmapsToScan = mutableListOf<Bitmap>()
        try {
            if (customThumbUri != null) {
                decodeSampledBitmap(context, customThumbUri, 160)?.let { bitmapsToScan.add(it) }
            }
            for (frameFile in extractedFrames.take(4)) {
                if (frameFile.exists() && frameFile.length() > 0L) {
                    decodeSampledFileBitmap(frameFile, 160)?.let { bitmapsToScan.add(it) }
                }
            }
            if (!isVideo && bitmapsToScan.isEmpty()) {
                decodeSampledBitmap(context, mediaUri, 160)?.let { bitmapsToScan.add(it) }
            }
            if (isVideo && bitmapsToScan.isEmpty()) {
                extractQuickVideoSamples(context, mediaUri, count = 3).forEach { bitmapsToScan.add(it) }
            }

            var flaggedFrames = 0
            for (bmp in bitmapsToScan) {
                val stats = analyzeSkinExposure(bmp)
                val highSkinExplicit = stats.totalSkinRatio >= 0.72f &&
                    stats.centerBodySkinRatio >= 0.74f &&
                    stats.lumaStdDev >= 10f
                val suggestiveWithSkin = hasSuggestiveHint &&
                    stats.totalSkinRatio >= 0.48f &&
                    stats.centerBodySkinRatio >= 0.50f &&
                    stats.lumaStdDev >= 8f

                if (highSkinExplicit || suggestiveWithSkin) {
                    flaggedFrames++
                }
            }

            if (flaggedFrames > 0) {
                return@withContext UploadSafetyVerdict(
                    isSafe = false,
                    category = "NSFW / Visual Safety",
                    reason = "Visual scanner flagged $flaggedFrames/${bitmapsToScan.size} frame(s) for high explicit skin exposure",
                    userMessage = "Upload blocked: Visual safety check detected potentially explicit or inappropriate imagery."
                )
            }
        } finally {
            bitmapsToScan.forEach { bmp ->
                if (!bmp.isRecycled) bmp.recycle()
            }
        }

        UploadSafetyVerdict.SAFE
    }

    private data class VisualSkinStats(
        val totalSkinRatio: Float,
        val centerBodySkinRatio: Float,
        val lumaStdDev: Float
    )

    private fun analyzeSkinExposure(bitmap: Bitmap): VisualSkinStats {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return VisualSkinStats(0f, 0f, 0f)

        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        var totalPixels = 0
        var totalSkin = 0
        var centerPixels = 0
        var centerSkin = 0

        var lumaSum = 0.0
        var lumaSqSum = 0.0

        val minCx = (w * 0.15f).toInt()
        val maxCx = (w * 0.85f).toInt()
        val minCy = (h * 0.20f).toInt()
        val maxCy = (h * 0.90f).toInt()

        for (y in 0 until h) {
            val inCenterY = y in minCy..maxCy
            val rowOffset = y * w
            for (x in 0 until w) {
                val c = pixels[rowOffset + x]
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)

                // YCbCr skin-tone heuristic (handles varied lighting & skin tones)
                val yLuma = (0.299 * r + 0.587 * g + 0.114 * b)
                val cb = 128.0 - 0.168736 * r - 0.331264 * g + 0.5 * b
                val cr = 128.0 + 0.5 * r - 0.418688 * g - 0.081312 * b

                lumaSum += yLuma
                lumaSqSum += yLuma * yLuma

                val isSkin = yLuma > 65.0 &&
                    cb in 76.0..129.0 &&
                    cr in 132.0..176.0 &&
                    r > b &&
                    abs(r - g) > 10 &&
                    (max(r, max(g, b)) - kotlin.math.min(r, kotlin.math.min(g, b))) > 15

                totalPixels++
                if (isSkin) totalSkin++

                if (inCenterY && x in minCx..maxCx) {
                    centerPixels++
                    if (isSkin) centerSkin++
                }
            }
        }

        val mean = lumaSum / totalPixels.coerceAtLeast(1)
        val variance = ((lumaSqSum / totalPixels.coerceAtLeast(1)) - (mean * mean)).coerceAtLeast(0.0)
        val stdDev = kotlin.math.sqrt(variance).toFloat()

        return VisualSkinStats(
            totalSkinRatio = totalSkin.toFloat() / totalPixels.coerceAtLeast(1),
            centerBodySkinRatio = centerSkin.toFloat() / centerPixels.coerceAtLeast(1),
            lumaStdDev = stdDev
        )
    }

    private fun decodeSampledBitmap(context: Context, uri: Uri, maxSide: Int): Bitmap? = runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val largest = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (largest / sample > maxSide * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return@runCatching null
        scaleDownIfNeeded(raw, maxSide)
    }.getOrNull()

    private fun decodeSampledFileBitmap(file: File, maxSide: Int): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val largest = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (largest / sample > maxSide * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return@runCatching null
        scaleDownIfNeeded(raw, maxSide)
    }.getOrNull()

    private fun extractQuickVideoSamples(context: Context, uri: Uri, count: Int): List<Bitmap> {
        val retriever = MediaMetadataRetriever()
        val out = mutableListOf<Bitmap>()
        runCatching {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.coerceAtLeast(1_000L) ?: 3_000L
            for (i in 0 until count) {
                val frac = (i + 0.5f) / count.toFloat()
                val timeUs = (durationMs * 1000L * frac).toLong()
                val frame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                if (frame != null) {
                    out.add(scaleDownIfNeeded(frame, 160))
                }
            }
        }
        runCatching { retriever.release() }
        return out
    }

    private fun scaleDownIfNeeded(src: Bitmap, maxSide: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxSide && h <= maxSide) return src
        val ratio = maxSide.toFloat() / max(w, h).toFloat()
        val scaled = Bitmap.createScaledBitmap(
            src,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
        if (scaled !== src) src.recycle()
        return scaled
    }

    private fun resolveUriDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = c.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/').orEmpty()
    }

    private fun normalizeLeetspeak(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(
                when (ch) {
                    '0' -> 'o'
                    '1', '!' -> 'i'
                    '3' -> 'e'
                    '4', '@' -> 'a'
                    '5', '$' -> 's'
                    '7' -> 't'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    private fun collapseRepeatedChars(input: String): String {
        if (input.length <= 2) return input
        val sb = StringBuilder(input.length)
        var prev = '\u0000'
        var count = 0
        for (ch in input) {
            if (ch == prev) {
                count++
                if (count < 2) sb.append(ch)
            } else {
                prev = ch
                count = 1
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
