package com.rudra.instaglass.hooks

import android.app.Activity
import android.view.MotionEvent
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

object IosSwipeBackHook {
    private var startX = 0f

    fun init(lpparam: XC_LoadPackage.LoadPackageParam) {
        XposedHelpers.findAndHookMethod(
            Activity::class.java,
            "dispatchTouchEvent",
            MotionEvent::class.java,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val activity = param.thisObject as Activity
                    val event = param.args[0] as MotionEvent
                    val edgeThreshold = 45f * activity.resources.displayMetrics.density
                    val swipeTrigger = 140f * activity.resources.displayMetrics.density

                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> startX = event.x
                        MotionEvent.ACTION_UP -> {
                            val deltaX = event.x - startX
                            if (startX <= edgeThreshold && deltaX >= swipeTrigger && !activity.isTaskRoot) {
                                activity.onBackPressedDispatcher.onBackPressed()
                            }
                        }
                    }
                }
            }
        )
    }
}
