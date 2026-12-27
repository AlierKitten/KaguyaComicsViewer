package com.kaguya.comicsviewer.util

import android.content.Context

/** 运行时从安装包读取当前版本信息，避免硬编码版本号。 */
object AppVersion {
    fun versionName(context: Context): String? =
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull()?.takeIf { it.isNotBlank() }

    fun versionCode(context: Context): Long =
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode
        }.getOrDefault(0L)

    /** 形如 2.0.0-202612261 的完整版本标识。 */
    fun displayVersion(context: Context): String {
        val name = versionName(context) ?: "—"
        val code = versionCode(context)
        return if (code > 0L) "$name-$code" else name
    }
}
