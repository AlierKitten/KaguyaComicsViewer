package com.kaguya.comicsviewer.util

import android.content.Context
import android.content.Intent
import android.net.Uri

/** 在系统浏览器中打开外部链接，返回是否成功发起。 */
fun Context.openUrl(url: String): Boolean {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching { startActivity(intent) }.isSuccess
}
