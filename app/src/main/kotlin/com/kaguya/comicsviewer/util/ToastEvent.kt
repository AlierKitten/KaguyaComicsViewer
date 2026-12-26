package com.kaguya.comicsviewer.util

import android.content.Context

/**
 * 已解析为当前语言的 Toast 文本事件。
 * 在 ViewModel 层用 Application Context 解析资源，避免 Composable 中通过
 * LocalContext 读取字符串在配置变更时取到过时值。
 */
data class ToastEvent(val message: String)

fun Context.toastEvent(resId: Int, vararg args: Any): ToastEvent =
    ToastEvent(getString(resId, *args))
