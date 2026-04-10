package com.hideany.app

import android.view.WindowManager
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        // 1. Hook MainActivity to update UI status
        if (lpparam.packageName == "com.hideany.app") {
            try {
                XposedHelpers.findAndHookMethod(
                    "com.hideany.app.MainActivityKt",
                    lpparam.classLoader,
                    "isModuleActivated",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            param.result = true
                        }
                    }
                )
            } catch (e: Throwable) {
                XposedBridge.log("HideAny: Failed to hook MainActivity - ${e.message}")
            }
        }

        // 2. Hook System Framework to hide windows marked with our tag
        if (lpparam.packageName == "android") {
            hookSystemServer(lpparam)
        } 
        // 3. Hook Target Apps selected by user in LSPosed
        else if (lpparam.packageName != "com.hideany.app") {
            hookTargetApp(lpparam)
        }
    }

    private fun isAppTargeted(packageName: String): Boolean {
        try {
            val pref = de.robv.android.xposed.XSharedPreferences("com.hideany.app", "hideany_prefs")
            pref.makeWorldReadable()
            pref.reload()
            return pref.getBoolean(packageName, false)
        } catch (e: Throwable) {
            XposedBridge.log("HideAny: Failed to read preferences - ${e.message}")
            return false
        }
    }

    private fun isHideMainWindowEnabled(): Boolean {
        try {
            val pref = de.robv.android.xposed.XSharedPreferences("com.hideany.app", "hideany_prefs")
            pref.makeWorldReadable()
            pref.reload()
            return pref.getBoolean("global_hide_main_window", false)
        } catch (e: Throwable) {
            return false
        }
    }

    private fun hookTargetApp(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (!isAppTargeted(lpparam.packageName)) return
        
        val hideMainWindow = isHideMainWindowEnabled()
        
        try {
            val windowManagerImplClass = XposedHelpers.findClass("android.view.WindowManagerImpl", lpparam.classLoader)
            val hook = object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val params = param.args[1] as? WindowManager.LayoutParams ?: return
                    // Target floating windows (type >= 2000) or main windows if enabled
                    val isFloatingWindow = params.type >= WindowManager.LayoutParams.FIRST_SYSTEM_WINDOW
                    val isMainWindow = params.type == WindowManager.LayoutParams.TYPE_BASE_APPLICATION || params.type == WindowManager.LayoutParams.TYPE_APPLICATION
                    
                    if (isFloatingWindow || (hideMainWindow && isMainWindow)) {
                        val currentTitle = params.title?.toString() ?: ""
                        if (!currentTitle.contains("||HIDE_ANY||")) {
                            params.title = "$currentTitle||HIDE_ANY||"
                        }
                    }
                }
            }
            XposedBridge.hookAllMethods(windowManagerImplClass, "addView", hook)
            XposedBridge.hookAllMethods(windowManagerImplClass, "updateViewLayout", hook)
        } catch (e: Throwable) {
            XposedBridge.log("HideAny: Failed to hook target app ${lpparam.packageName} - ${e.message}")
        }
    }

    private fun hookSystemServer(lpparam: XC_LoadPackage.LoadPackageParam) {
        try {
            val wmsClass = XposedHelpers.findClass("com.android.server.wm.WindowManagerService", lpparam.classLoader)
            
            // Hook addWindow
            XposedBridge.hookAllMethods(wmsClass, "addWindow", object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    applyHideLogicToWinMap(param)
                }
            })

            // Hook relayoutWindow
            XposedBridge.hookAllMethods(wmsClass, "relayoutWindow", object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    applyHideLogicToWinMap(param)
                }
            })
        } catch (e: Throwable) {
            XposedBridge.log("HideAny: Failed to hook system server - ${e.message}")
        }
    }

    private fun applyHideLogicToWinMap(param: XC_MethodHook.MethodHookParam) {
        try {
            val client = param.args[1] as? android.os.IInterface ?: return
            val mWindowMap = XposedHelpers.getObjectField(param.thisObject, "mWindowMap") as? java.util.HashMap<*, *> ?: return
            val win = mWindowMap[client.asBinder()] ?: return
            
            val attrs = XposedHelpers.getObjectField(win, "mAttrs") as? WindowManager.LayoutParams ?: return
            val title = attrs.title?.toString() ?: ""
            
            if (title.contains("||HIDE_ANY||")) {
                // 1. Set PRIVATE_FLAG_IS_ROUNDED_CORNERS_OVERLAY for Android 12+
                val PRIVATE_FLAG_IS_ROUNDED_CORNERS_OVERLAY = 0x00100000
                try {
                    val privateFlags = XposedHelpers.getIntField(attrs, "privateFlags")
                    XposedHelpers.setIntField(attrs, "privateFlags", privateFlags or PRIVATE_FLAG_IS_ROUNDED_CORNERS_OVERLAY)
                } catch (e: Throwable) {
                    XposedBridge.log("HideAny: Failed to set privateFlags - ${e.message}")
                }

                // 2. Set skip screenshot on SurfaceControl for Android 13+
                val sc = try {
                    XposedHelpers.callMethod(win, "getSurfaceControl") as? android.view.SurfaceControl
                } catch (e: Throwable) {
                    try {
                        val winAnimator = XposedHelpers.getObjectField(win, "mWinAnimator")
                        val surfaceController = XposedHelpers.getObjectField(winAnimator, "mSurfaceController")
                        XposedHelpers.getObjectField(surfaceController, "mSurfaceControl") as? android.view.SurfaceControl
                    } catch (ex: Throwable) {
                        null
                    }
                }

                if (sc != null && sc.isValid) {
                    try {
                        val t = android.view.SurfaceControl.Transaction()
                        XposedHelpers.callMethod(t, "setSkipScreenshot", sc, true)
                        t.apply()
                    } catch (e: Throwable) {
                        // Ignore, method might not exist on older Android versions
                    }
                }
            }
        } catch (e: Throwable) {
            XposedBridge.log("HideAny: applyHideLogicToWinMap error - ${e.message}")
        }
    }
}
