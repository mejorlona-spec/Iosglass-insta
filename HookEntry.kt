package com.rudra.instaglass

import com.rudra.instaglass.hooks.IosFontEmojiHook
import com.rudra.instaglass.hooks.IosNavBlurHook
import com.rudra.instaglass.hooks.IosStoryGlassHook
import com.rudra.instaglass.hooks.IosSwipeBackHook
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.IXposedHookZygoteInit
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage

class HookEntry : IXposedHookLoadPackage, IXposedHookZygoteInit {

    companion object {
        var modulePath: String = ""
    }

    override fun initZygote(startupParam: IXposedHookZygoteInit.StartupParam) {
        modulePath = startupParam.modulePath
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.instagram.android") return

        XposedBridge.log("InstaGlass: Injecting iOS UI engine into Instagram...")

        IosFontEmojiHook.init(lpparam, modulePath)
        IosStoryGlassHook.init(lpparam)
        IosNavBlurHook.init(lpparam)
        IosSwipeBackHook.init(lpparam)
    }
}
