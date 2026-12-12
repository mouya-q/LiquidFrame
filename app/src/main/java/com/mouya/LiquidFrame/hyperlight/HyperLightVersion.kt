package com.mouya.LiquidFrame.hyperlight

internal object HyperLightVersion {
    private val versionPrefix = Regex("""^(\d+)\.(\d+)\.(\d+)""")

    fun isSupported(versionName: String?): Boolean {
        val match = versionName?.let(versionPrefix::find) ?: return false
        val major = match.groupValues[1].toIntOrNull() ?: return false
        val minor = match.groupValues[2].toIntOrNull() ?: return false
        val patch = match.groupValues[3].toIntOrNull() ?: return false
        return major > 1 || (major == 1 && (minor > 2 || (minor == 2 && patch >= 5)))
    }
}
