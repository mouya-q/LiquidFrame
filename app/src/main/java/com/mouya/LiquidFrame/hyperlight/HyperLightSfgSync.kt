package com.mouya.LiquidFrame

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.Process
import android.util.Log
import com.mouya.LiquidFrame.glass.HyperLightGlassProfile
import com.mouya.LiquidFrame.hyperlight.HyperLightVersion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

object HyperLightSfgSync {
    const val PACKAGE_NAME = "com.kiminonawa.HyperLight"
    const val API_VERSION = 1
    const val MIN_VERSION = "1.2.5"

    private val callUri = Uri.parse("content://$PACKAGE_NAME.provider.softglass")
    private val notifyUri = Uri.withAppendedPath(callUri, "snapshot")

    enum class Status {
        Checking, Missing, UnsupportedVersion, ApiMismatch, Disabled, LiquidGlassActive, Ready, Error
    }

    data class State(
        val status: Status = Status.Checking,
        val hyperLightVersion: String = "",
        val versionCode: Int = 0,
        val revision: Long = 0L,
        val message: String = "正在检查 HyperLight",
    ) {
        val isReady: Boolean get() = status == Status.Ready
    }

    data class Snapshot(
        val apiVersion: Int,
        val revision: Long,
        val versionCode: Int,
        val softGlassEnabled: Boolean,
        val liquidGlassEnabled: Boolean,
        val materialActive: Boolean,
        val slotMask: Long,
        val offsets: FloatArray,
        val unifiedBase: FloatArray,
        val blurPercent: Int,
        val backgroundBlurPercent: Int,
    ) {
        fun tunedParams(): FloatArray =
            HyperLightGlassProfile.tuneParams(unifiedBase, offsets, slotMask)

        fun toProfile(): HyperLightGlassProfile =
            HyperLightGlassProfile(tunedParams(), blurPercent, backgroundBlurPercent, revision, versionCode)

        companion object {
            fun fromBundle(bundle: Bundle): Snapshot {
                val api = bundle.getInt("api_version", -1)
                if (api != API_VERSION) throw ApiVersionException(api)

                val offsets = requireNotNull(bundle.getFloatArray("slot_offsets")) {
                    "slot_offsets missing"
                }.copyOf()
                val base = requireNotNull(bundle.getFloatArray("unified_base_params")) {
                    "unified_base_params missing"
                }.copyOf()
                val mask = bundle.getLong("slot_mask", -1L)
                val blur = bundle.getInt("glass_blur_percent", -1)
                val backgroundBlur = bundle.getInt("background_blur_percent", 100)
                val versionCode = bundle.getInt("hl_version_code", 0)
                val revision = bundle.getLong("revision", 0L)

                require(offsets.size == HyperLightGlassProfile.PARAM_COUNT) {
                    "slot_offsets length ${offsets.size}"
                }
                require(base.size == HyperLightGlassProfile.PARAM_COUNT) {
                    "unified_base_params length ${base.size}"
                }
                require(mask ushr HyperLightGlassProfile.PARAM_COUNT == 0L) { "invalid slot_mask" }
                require(offsets.all { it.isFinite() && it in -50f..50f }) {
                    "slot_offsets outside -50..50"
                }
                require(base.all(Float::isFinite)) { "unified_base_params contain non-finite values" }
                require(blur in 0..200) { "invalid glass_blur_percent $blur" }
                require(backgroundBlur in 0..200) { "invalid background_blur_percent $backgroundBlur" }
                require(versionCode > 0) { "invalid hl_version_code" }
                require(revision >= 0L) { "invalid revision" }

                return Snapshot(
                    apiVersion = api,
                    revision = revision,
                    versionCode = versionCode,
                    softGlassEnabled = bundle.getBoolean("soft_glass_enabled", false),
                    liquidGlassEnabled = bundle.getBoolean("liquid_glass_enabled", false),
                    materialActive = bundle.getBoolean("material_active", false),
                    slotMask = mask,
                    offsets = offsets,
                    unifiedBase = base,
                    blurPercent = blur,
                    backgroundBlurPercent = backgroundBlur,
                )
            }
        }
    }

    class ApiVersionException(val found: Int) : IllegalArgumentException("unsupported SFG API version $found")

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    @Volatile
    var snapshot: Snapshot? = null
        private set

    private val lock = Any()
    private var appContext: Context? = null
    private var thread: HandlerThread? = null
    private var worker: Handler? = null
    private var observer: ContentObserver? = null
    private var receiver: BroadcastReceiver? = null
    private val started = AtomicBoolean(false)
    private val reconnect = Runnable { connect() }
    private val refreshLock = Any()
    private var refreshPending = false
    private val refreshTask = Runnable {
        synchronized(refreshLock) { refreshPending = false }
        if (started.get()) refreshSnapshot()
    }
    private var hyperLightVersion = ""

    fun start(context: Context) {
        val app = context.applicationContext ?: context
        synchronized(lock) {
            if (started.get()) return
            appContext = app
            val handlerThread = HandlerThread("LiquidFrame-HyperLightSFG", Process.THREAD_PRIORITY_BACKGROUND)
                .apply { start() }
            thread = handlerThread
            worker = Handler(handlerThread.looper)
            started.set(true)
            worker?.post { connect() }
        }
    }

    fun stop() {
        val oldHandler: Handler?
        val oldThread: HandlerThread?
        val oldContext: Context?
        val oldObserver: ContentObserver?
        val oldReceiver: BroadcastReceiver?
        synchronized(lock) {
            if (!started.compareAndSet(true, false)) return
            oldHandler = worker
            oldThread = thread
            oldContext = appContext
            oldObserver = observer
            oldReceiver = receiver
            worker = null
            thread = null
            appContext = null
            observer = null
            receiver = null
            snapshot = null
            _state.value = State(status = Status.Checking, message = "未连接")
        }
        oldHandler?.removeCallbacks(refreshTask)
        oldHandler?.removeCallbacks(reconnect)
        synchronized(refreshLock) { refreshPending = false }
        oldHandler?.post {
            val identity = Bundle().apply {
                putString("client_package", BuildConfig.APPLICATION_ID)
                putString("client_name", "LiquidFrame")
                putString("client_version", BuildConfig.VERSION_NAME)
                putString("client_process", runCatching {
                    if (Build.VERSION.SDK_INT >= 28) android.app.Application.getProcessName()
                    else oldContext?.packageName.orEmpty()
                }.getOrDefault(oldContext?.packageName.orEmpty()))
            }
            runCatching {
                oldContext?.contentResolver?.call(callUri, "unregister_client", null, identity)
            }
            oldObserver?.let { active ->
                runCatching { oldContext?.contentResolver?.unregisterContentObserver(active) }
            }
            oldReceiver?.let { active ->
                runCatching { oldContext?.unregisterReceiver(active) }
            }
            oldThread?.quitSafely()
        } ?: oldThread?.quitSafely()
    }

    fun refresh() {
        scheduleRefresh()
    }

    private fun scheduleRefresh() {
        val handler = worker ?: return
        synchronized(refreshLock) {
            if (!started.get() || refreshPending) return
            refreshPending = true
            if (!handler.postDelayed(refreshTask, 24L)) {
                refreshPending = false
            }
        }
    }

    private fun connect() {
        if (!started.get()) return
        val context = appContext ?: return
        disconnect()
        registerPackageReceiver(context)

        val compatible = try {
            @Suppress("DEPRECATION")
            val packageInfo = context.packageManager.getPackageInfo(PACKAGE_NAME, 0)
            hyperLightVersion = packageInfo.versionName.orEmpty()
            if (!isSupportedVersion(hyperLightVersion)) {
                publish(Status.UnsupportedVersion, "需要 HyperLight $MIN_VERSION 或更高版本")
                false
            } else {
                true
            }
        } catch (_: PackageManager.NameNotFoundException) {
            // The camera process inherits host package visibility; probe the public API if it filters HyperLight.
            val revision = runCatching {
                context.contentResolver.call(callUri, "get_revision", null, clientIdentity(context))
            }.getOrNull()
            if (revision == null) {
                hyperLightVersion = ""
                publish(Status.Missing, "未检测到 HyperLight")
                false
            } else {
                val apiVersion = revision.getInt("api_version", -1)
                val versionCode = revision.getInt("hl_version_code", 0)
                hyperLightVersion = "SFG API v$apiVersion · #$versionCode"
                when {
                    apiVersion != API_VERSION -> {
                        publish(Status.ApiMismatch, "不支持 SFG API v$apiVersion，需要 v$API_VERSION")
                        false
                    }
                    versionCode <= 0 -> {
                        publish(Status.Error, "HyperLight 未返回有效版本码")
                        false
                    }
                    else -> {
                        hyperLightVersion = "SFG API v$apiVersion · #$versionCode"
                        true
                    }
                }
            }
        } catch (t: Throwable) {
            publish(Status.Error, "无法检查 HyperLight：${t.javaClass.simpleName}")
            false
        }
        if (!compatible || !started.get()) return

        val handler = worker ?: return
        val contentObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                scheduleRefresh()
            }
        }
        observer = contentObserver
        val observing = runCatching {
            context.contentResolver.registerContentObserver(notifyUri, false, contentObserver)
        }.isSuccess
        if (!observing) {
            publish(Status.Error, "无法监听 HyperLight 配置")
            return
        }
        refreshSnapshot()
    }

    private fun registerPackageReceiver(context: Context) {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
            addDataSchemeSpecificPart(PACKAGE_NAME, android.os.PatternMatcher.PATTERN_LITERAL)
        }
        val packageReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                worker?.removeCallbacks(reconnect)
                worker?.postDelayed(reconnect, 350L)
            }
        }
        if (receiver != null) return
        runCatching {
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(packageReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.registerReceiver(packageReceiver, filter)
            }
            receiver = packageReceiver
        }.onFailure {
            Log.w(TAG, "package receiver registration failed", it)
        }
    }

    private fun disconnect() {
        worker?.removeCallbacks(refreshTask)
        synchronized(refreshLock) { refreshPending = false }
        observer?.let { active ->
            runCatching { appContext?.contentResolver?.unregisterContentObserver(active) }
        }
        observer = null
    }

    private fun refreshSnapshot() {
        if (!started.get()) return
        val context = appContext ?: return
        try {
            val bundle = context.contentResolver.call(
                callUri, "get_snapshot", null, clientIdentity(context),
            )
                ?: throw IllegalStateException("provider returned null")
            val next = Snapshot.fromBundle(bundle)
            snapshot = when {
                !next.softGlassEnabled -> {
                    publish(Status.Disabled, "HyperLight 柔光玻璃未启用", next)
                    null
                }
                next.liquidGlassEnabled -> {
                    publish(Status.LiquidGlassActive, "HyperLight 液态玻璃已启用，暂不覆盖", next)
                    null
                }
                else -> {
                    publish(Status.Ready, "已同步 · 修订号 ${next.revision}", next)
                    next
                }
            }
        } catch (e: ApiVersionException) {
            snapshot = null
            publish(Status.ApiMismatch, "不支持 SFG API v${e.found}，需要 v$API_VERSION")
        } catch (t: Throwable) {
            snapshot = null
            publish(Status.Error, "SFG 读取失败：${t.message ?: t.javaClass.simpleName}")
        }
    }

    private fun clientIdentity(context: Context): Bundle = Bundle().apply {
        putString("client_package", BuildConfig.APPLICATION_ID)
        putString("client_name", "LiquidFrame")
        putString("client_version", BuildConfig.VERSION_NAME)
        putString("client_process", runCatching {
            if (Build.VERSION.SDK_INT >= 28) android.app.Application.getProcessName()
            else context.packageName
        }.getOrDefault(context.packageName))
    }

    private fun publish(status: Status, message: String, snapshot: Snapshot? = null) {
        _state.value = State(
            status = status,
            hyperLightVersion = hyperLightVersion,
            versionCode = snapshot?.versionCode ?: 0,
            revision = snapshot?.revision ?: 0L,
            message = message,
        )
    }

    fun profile(): HyperLightGlassProfile? = snapshot?.takeIf {
        it.softGlassEnabled && !it.liquidGlassEnabled
    }?.toProfile()

    private const val TAG = "LiquidFrame-SFG"
    fun isSupportedVersion(versionName: String?): Boolean =
        HyperLightVersion.isSupported(versionName)
}
