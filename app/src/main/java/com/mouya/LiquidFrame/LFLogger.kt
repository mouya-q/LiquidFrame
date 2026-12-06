package com.mouya.LiquidFrame

import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

object LFLogger {

    private const val TAG = "LiquidFrame"
    private const val RING_CAPACITY = 2_000
    private const val MAX_READ_BYTES = 512 * 1024

    enum class Level(val tag: String) {
        VERBOSE("V"), DEBUG("D"), INFO("I"), WARN("W"), ERROR("E")
    }

    private val ring = ConcurrentLinkedQueue<String>()
    private val ringSize = AtomicInteger(0)
    private val timeFmt = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US)

    fun v(msg: String) = log(Level.VERBOSE, msg)
    fun d(msg: String) = log(Level.DEBUG, msg)
    fun i(msg: String) = log(Level.INFO, msg)
    fun w(msg: String) = log(Level.WARN, msg)
    fun e(msg: String, t: Throwable? = null) {
        val full = if (t != null) {
            val sw = StringWriter()
            t.printStackTrace(PrintWriter(sw))
            "$msg\n$sw"
        } else msg
        log(Level.ERROR, full)
    }

    @Synchronized
    fun log(level: Level, msg: String) {
        val line = "[${timeFmt.format(Date())}] ${level.tag}/$TAG [${Thread.currentThread().name}] $msg"
        when (level) {
            Level.VERBOSE -> Log.v(TAG, msg)
            Level.DEBUG -> Log.d(TAG, msg)
            Level.INFO -> Log.i(TAG, msg)
            Level.WARN -> Log.w(TAG, msg)
            Level.ERROR -> Log.e(TAG, msg)
        }

        ring.add(line)
        while (ringSize.incrementAndGet() > RING_CAPACITY) {
            ring.poll()
            ringSize.decrementAndGet()
        }
    }

    private fun tail(n: Int = 500): List<String> {
        val all = ring.toList()
        return all.takeLast(n.coerceIn(1, RING_CAPACITY))
    }

    // logcat lines carry no year; "MM-dd HH:mm:ss.SSS" orders correctly
    // against the logcat prefix within a session, which is all clear() needs.
    @Volatile
    private var clearedAt: String? = null

    fun readTail(n: Int = 200): List<String> {
        val count = n.coerceIn(1, 2_000)
        // logcat is the only channel that survives process boundaries:
        // SELinux blocks untrusted_app from writing /data/local/tmp, so the
        // hook process records to logcat and this UI process dumps it via root.
        val cutoff = clearedAt
        val fromLogcat = runSuCapture("logcat -d -s $TAG")
            .lineSequence()
            .mapNotNull { raw ->
                if (raw.length >= 18 && cutoff != null && raw.substring(0, 18) <= cutoff) {
                    return@mapNotNull null
                }
                // "12-06 17:41:15.597 <pid> <tid> D LiquidFrame: msg" -> keep msg
                val idx = raw.indexOf(": ")
                if (idx < 0) null else raw.substring(idx + 2).trim()
            }
            .filter { it.isNotBlank() }
            .toList()
            .takeLast(count)
        if (fromLogcat.isNotEmpty()) return fromLogcat
        return tail(count)
    }

    fun clear() {
        ring.clear()
        ringSize.set(0)
        clearedAt = timeFmt.format(Date())
    }

    private fun runSuCapture(script: String): String {
        val (code, output) = executeSu(script, capture = true)
        return if (code == 0) output else ""
    }

    private fun executeSu(script: String, capture: Boolean): Pair<Int, String> {
        for (binary in listOf("su", "/system/bin/su", "/system/xbin/su")) {
            var process: Process? = null
            try {
                val activeProcess = ProcessBuilder(binary, "-c", script).redirectErrorStream(true).start()
                process = activeProcess
                val output = ByteArrayOutputStream()
                val reader = Thread({
                    runCatching {
                        activeProcess.inputStream.use { input ->
                            val buffer = ByteArray(8 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read < 0) break
                                if (capture && output.size() < MAX_READ_BYTES) {
                                    val remaining = MAX_READ_BYTES - output.size()
                                    output.write(buffer, 0, minOf(read, remaining))
                                }
                            }
                        }
                    }
                }, "LiquidFrame-SuReader").apply { isDaemon = true }
                reader.start()
                runCatching { activeProcess.outputStream.close() }

                if (!activeProcess.waitFor(4, TimeUnit.SECONDS)) {
                    activeProcess.destroyForcibly()
                    reader.join(250)
                    return -1 to ""
                }
                reader.join(300)
                val code = activeProcess.exitValue()
                if (code == 0) return code to output.toString(Charsets.UTF_8.name())
            } catch (t: Throwable) {
                Log.w(TAG, "su command failed: ${t.javaClass.simpleName}: ${t.message}")
            } finally {
                runCatching { process?.destroy() }
            }
        }
        return -1 to ""
    }
}