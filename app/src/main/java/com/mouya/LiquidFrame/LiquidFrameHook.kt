package com.mouya.LiquidFrame

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Process
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.util.concurrent.atomic.AtomicBoolean

class LiquidFrameHook : IXposedHookLoadPackage {

    private val applicationInitialized = AtomicBoolean(false)

    override fun handleLoadPackage(param: XC_LoadPackage.LoadPackageParam) {
        if (param.packageName != CAMERA_PACKAGE && param.packageName != MIUI_CAMERA_PACKAGE) return

        XposedBridge.log("LiquidFrame: Camera loaded (${param.packageName})")
        LFLogger.i("Camera package loaded: ${param.packageName}")

        GlassConfig.init(param.classLoader)
        WatermarkHooks.install(param)

        val application = currentApplication(param.classLoader)
        if (application != null) {
            initializeApplication(application)
        } else {
            hookApplicationAttach()
        }
    }

    private fun currentApplication(loader: ClassLoader): Context? = try {
        XposedHelpers.callStaticMethod(
            XposedHelpers.findClass("android.app.ActivityThread", loader),
            "currentApplication",
        ) as? Context
    } catch (t: Throwable) {
        XposedBridge.log("LiquidFrame: currentApplication unavailable: ${t.javaClass.simpleName}")
        null
    }

    private fun hookApplicationAttach() {
        runCatching {
            XposedHelpers.findAndHookMethod(
                Application::class.java,
                "attach",
                Context::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val application = param.thisObject as? Application ?: return
                        initializeApplication(application)
                    }
                },
            )
        }.onFailure {
            XposedBridge.log("LiquidFrame: Application.attach hook failed: ${it.javaClass.simpleName}: ${it.message}")
        }
    }

    private fun initializeApplication(context: Context) {
        if (context.packageName != CAMERA_PACKAGE && context.packageName != MIUI_CAMERA_PACKAGE) return
        if (!applicationInitialized.compareAndSet(false, true)) return

        val app = context.applicationContext ?: context
        XposedBridge.log("LiquidFrame: camera Application attached (${app.packageName})")
        XposedBridge.log("LiquidFrame: camera APK sourceDir=${app.applicationInfo.sourceDir}")

        HyperLightSfgSync.start(app)
        registerRestartReceiver(app)
    }

    private fun registerRestartReceiver(context: Context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val uid = try {
                    BroadcastReceiver::class.java
                        .getMethod("getSendingUid")
                        .invoke(this) as? Int
                } catch (t: Throwable) {
                    XposedBridge.log("LiquidFrame: getSendingUid failed: ${t.javaClass.simpleName}")
                    null
                }
                val senderOk = uid != null && context.packageManager
                    .getPackagesForUid(uid)
                    ?.any { it == MODULE_PACKAGE } == true
                if (!senderOk) return

                XposedBridge.log("LiquidFrame: restart camera broadcast received, killing self")
                Process.killProcess(Process.myPid())
            }
        }
        val filter = IntentFilter(ACTION_RESTART_CAMERA)
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.registerReceiver(receiver, filter)
            }
            XposedBridge.log("LiquidFrame: kill-switch receiver registered")
        } catch (t: Throwable) {
            XposedBridge.log("LiquidFrame: receiver registration failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }

    private companion object {
        const val CAMERA_PACKAGE = "com.android.camera"
        const val MIUI_CAMERA_PACKAGE = "com.miui.camera"
        const val MODULE_PACKAGE = "com.mouya.LiquidFrame"
        const val ACTION_RESTART_CAMERA = "com.mouya.LiquidFrame.ACTION_RESTART_CAMERA"
    }
}
