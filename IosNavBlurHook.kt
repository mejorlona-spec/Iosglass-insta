package com.rudra.instaglass.hooks

import android.app.Activity
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

object IosNavBlurHook {
    fun init(lpparam: XC_LoadPackage.LoadPackageParam) {
        XposedHelpers.findAndHookMethod(
            Activity::class.java,
            "onCreate",
            Bundle::class.java,
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val activity = param.thisObject as Activity
                    val window = activity.window ?: return

                    window.statusBarColor = Color.TRANSPARENT
                    window.navigationBarColor = Color.TRANSPARENT
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                        window.attributes.blurBehindRadius = 40
                    }
                }
            }
        )

        XposedHelpers.findAndHookMethod(
            View::class.java,
            "onAttachedToWindow",
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val view = param.thisObject as View
                    val resName = try {
                        if (view.id != View.NO_ID) view.resources.getResourceEntryName(view.id) else ""
                    } catch (_: Throwable) { "" }

                    if (resName.contains("tab_bar", ignoreCase = true) ||
                        resName.contains("bottom_sheet", ignoreCase = true)
                    ) {
                        val glassBg = GradientDrawable().apply {
                            setColor(Color.parseColor("#B3121212"))
                            cornerRadius = 24f * view.resources.displayMetrics.density
                            setStroke(1, Color.parseColor("#33FFFFFF"))
                        }
                        view.background = glassBg
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            view.setRenderEffect(
                                RenderEffect.createBlurEffect(28f, 28f, Shader.TileMode.CLAMP)
                            )
                        }
                    }
                }
            }
        )
    }
}
