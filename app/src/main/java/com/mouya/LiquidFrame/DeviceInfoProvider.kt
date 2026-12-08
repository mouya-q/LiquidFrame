package com.mouya.LiquidFrame

import android.os.Build
import java.util.concurrent.TimeUnit

internal data class DeviceDetails(
    val systemVersion: String,
    val deviceModel: String,
)

internal object DeviceInfoProvider {
    fun load(): DeviceDetails = DeviceDetails(
        systemVersion = property("ro.build.version.incremental")
            .ifBlank { property("ro.mi.os.version.name") }
            .ifBlank { Build.VERSION.INCREMENTAL.orEmpty() }
            .ifBlank { Build.DISPLAY.orEmpty() }
            .ifBlank { "Android ${Build.VERSION.RELEASE}" },
        deviceModel = property("ro.product.marketname")
            .ifBlank { property("ro.product.model") }
            .ifBlank { Build.MODEL.orEmpty() }
            .ifBlank { "未知设备" },
    )

    private fun property(key: String, default: String = ""): String {
        if (key.isBlank()) return default
        val reflected = runCatching {
            val properties = Class.forName("android.os.SystemProperties")
            val get = properties.getMethod("get", String::class.java, String::class.java)
            (get.invoke(null, key, default) as? String).orEmpty().trim()
        }.getOrDefault("")
        if (reflected.isNotBlank()) return reflected

        return runCatching {
            val process = ProcessBuilder("/system/bin/getprop", key)
                .redirectErrorStream(true)
                .start()
            if (!process.waitFor(1, TimeUnit.SECONDS)) {
                process.destroy()
                return@runCatching default
            }
            process.inputStream.bufferedReader().use { it.readText().trim() }
                .ifBlank { default }
        }.getOrDefault(default)
    }
}
