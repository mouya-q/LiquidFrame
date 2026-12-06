package com.mouya.LiquidFrame

object LogHelper {
    private const val LOGCAT_TAG = "LiquidFrame"

    // Every channel converges on logcat: untrusted_app cannot write
    // /data/local/tmp under SELinux, and the UI reads via LFLogger.readTail.
    fun log(tag: String, message: String) {
        try {
            android.util.Log.d(LOGCAT_TAG, "[$tag] $message")
        } catch (_: Throwable) {
        }
    }
}
