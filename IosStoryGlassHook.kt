package com.rudra.instaglass.hooks

import android.graphics.Outline
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

object IosStoryGlassHook {
    fun init(lpparam: XC_LoadPackage.LoadPackageParam) {
        XposedHelpers.findAndHookMethod(
            ViewGroup::class.java,
            "addView",
            View::class.java,
            Int::class.javaPrimitiveType,
            ViewGroup.LayoutParams::class.java,
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val child = param.args[0] as? View ?: return
                    val resName = try {
                        if (child.id != View.NO_ID) child.resources.getResourceEntryName(child.id) else ""
                    } catch (_: Throwable) { "" }

                    if (resName.contains("reel_viewer", ignoreCase = true) ||
                        resName.contains("story_container", ignoreCase = true) ||
                        resName.contains("media_container", ignoreCase = true)
                    ) {
                        applyIosRoundedCorners(child, 22f)
                    }
                }
            }
        )
    }

    private fun applyIosRoundedCorners(view: View, radiusDp: Float) {
        val radiusPx = radiusDp * view.resources.displayMetrics.density
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, outline: Outline) {
                outline.setRoundRect(0, 0, v.width, v.height, radiusPx)
            }
        }
        view.clipToOutline = true
    }
}
