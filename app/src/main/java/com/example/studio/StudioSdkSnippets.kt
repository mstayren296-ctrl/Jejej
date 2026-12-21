package com.example.studio

object StudioSdkSnippets {

    val forceUpdateGateSnippet = """
// User App-এর MainActivity.kt এ একবার বসান!
// এই কোড বসানোর পর এই আপডেটার অ্যাপ থেকে ফোর্স আপডেট পুশ করলেই
// ইউজার অ্যাপের ভেতরে আপডেট পপ-আপ চলে আসবে — আপডেট না করলে চালাতে পারবে না।

data class RemoteAppUpdate(
    val forceUpdate: Boolean = false,
    val latestVersionName: String = "1.0.0",
    val latestVersionCode: Int = 1,
    val minRequiredVersionCode: Int = 1,
    val updateTitle: String = "নতুন আপডেট চলে এসেছে!",
    val updateMessage: String = "",
    val updateButtonText: String = "এখনই আপডেট করুন",
    val updateUrl: String = "",
    val changelog: String = "",
    val appName: String = "Vesper",
    val logoUrl: String = "",
    val primaryColor: String = "#06B6D4"
)

@Composable
fun ForceUpdateGate(
    currentVersionCode: Int, // BuildConfig.VERSION_CODE
    rtdb: FirebaseDatabase,
    content: @Composable (RemoteAppUpdate) -> Unit
) {
    val context = LocalContext.current
    var remote by remember { mutableStateOf(RemoteAppUpdate()) }

    DisposableEffect(Unit) {
        val ref = rtdb.getReference("system/appUpdate")
        val listener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                remote = RemoteAppUpdate(
                    forceUpdate = snap.child("forceUpdate").getValue(Boolean::class.java) ?: false,
                    latestVersionName = snap.child("latestVersionName").getValue(String::class.java) ?: "1.0.0",
                    latestVersionCode = (snap.child("latestVersionCode").value as? Number)?.toInt() ?: 1,
                    minRequiredVersionCode = (snap.child("minRequiredVersionCode").value as? Number)?.toInt() ?: 1,
                    updateTitle = snap.child("updateTitle").getValue(String::class.java) ?: "নতুন আপডেট!",
                    updateMessage = snap.child("updateMessage").getValue(String::class.java) ?: "",
                    updateButtonText = snap.child("updateButtonText").getValue(String::class.java) ?: "আপডেট করুন",
                    updateUrl = snap.child("updateUrl").getValue(String::class.java) ?: "",
                    changelog = snap.child("changelog").getValue(String::class.java) ?: "",
                    appName = snap.child("appName").getValue(String::class.java) ?: "Vesper",
                    logoUrl = snap.child("logoUrl").getValue(String::class.java) ?: "",
                    primaryColor = snap.child("primaryColor").getValue(String::class.java) ?: "#06B6D4"
                )
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)
        onDispose { ref.removeEventListener(listener) }
    }

    val mustUpdate = remote.forceUpdate || currentVersionCode < remote.minRequiredVersionCode

    if (mustUpdate) {
        // ব্যাক বাটনও ব্লক থাকবে — আপডেট না করলে চালাতে পারবে না!
        BackHandler(enabled = true) { }
        BlockingForceUpdateScreen(
            update = remote,
            onUpdateClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(remote.updateUrl))
                context.startActivity(intent)
            }
        )
    } else {
        content(remote) // লাইভ logoUrl, appName, primaryColor সব অটো পাবেন!
    }
}
    """.trimIndent()

    val logoSyncSnippet = """
// User App-এর যেকোনো স্ক্রিনে লাইভ লোগো ও অ্যাপ নাম দেখান:
if (remote.logoUrl.isNotBlank()) {
    AsyncImage(
        model = remote.logoUrl,
        contentDescription = remote.appName,
        modifier = Modifier.size(36.dp).clip(CircleShape)
    )
}
Text(text = remote.appName)
    """.trimIndent()

    val appConfigSyncInfo = """
// এই আপডেটার অ্যাপ থেকে পাবলিশ করলে সরাসরি এই পথগুলোতে আপডেট যায়:
1. RTDB:      system/appUpdate         (ফোর্স আপডেট + লোগো + নাম + লিংক)
2. Firestore: system/appUpdate         (ফোর্স আপডেট + লোগো মিরর)
3. RTDB:      system/liveUi            (সম্পূর্ণ ইন্টারফেস JSON কোড)
4. RTDB:      system/liveUiVersions/*  (সকল ভার্সন হিস্ট্রি ও রোলব্যাক)
5. RTDB:      system/appConfig         (আপনার Vesper User App কনফিগ)
6. Firestore: system/appConfig         (ক্লাউড মিরর)
    """.trimIndent()
}
