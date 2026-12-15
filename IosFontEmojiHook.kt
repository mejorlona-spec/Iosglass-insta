package com.rudra.instaglass.hooks

import android.content.res.XModuleResources
import android.graphics.Typeface
import android.widget.TextView
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.io.File
import java.io.FileOutputStream

object IosFontEmojiHook {
    private var cachedIosTypeface: Typeface? = null

    fun init(lpparam: XC_LoadPackage.LoadPackageParam, modulePath: String) {
        XposedHelpers.findAndHookMethod(
            TextView::class.java,
            "setTypeface",
            Typeface::class.java,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val tv = param.thisObject as? TextView ?: return
                    val tf = getIosTypeface(tv, modulePath) ?: return
                    if (param.args[0] !== tf) {
                        param.args[0] = tf
                    }
                }
            }
        )
    }

    private fun getIosTypeface(tv: TextView, modulePath: String): Typeface? {
        cachedIosTypeface?.let { return it }
        return try {
            val modRes = XModuleResources.createInstance(modulePath, null)
            val outFile = File(tv.context.cacheDir, "instaglass_ios.ttf")
            if (!outFile.exists()) {
                modRes.assets.open("fonts/ios_merged.ttf").use { input ->
                    FileOutputStream(outFile).use { output -> input.copyTo(output) }
                }
            }
            Typeface.createFromFile(outFile).also { cachedIosTypeface = it }
        } catch (_: Throwable) {
            null
        }
    }
}
