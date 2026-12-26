package com.kaguya.comicsviewer.util

import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * 通过 GitHub 仓库 tags 检查是否存在高于当前版本号的标签。
 */
object UpdateChecker {
    const val REPOSITORY_URL = "https://github.com/AlierKitten/KaguyaComicsViewer"
    const val AUTHOR_PROFILE_URL = "https://github.com/AlierKitten"
    const val TAGS_URL = "$REPOSITORY_URL/tags"
    const val FEEDBACK_URL = "$REPOSITORY_URL/issues/new"

    private const val API_TAGS_URL = "https://api.github.com/repos/AlierKitten/KaguyaComicsViewer/tags"
    private const val TIMEOUT_MS = 10_000
    private val VERSION_REGEX = Regex("""^v?(\d+(?:\.\d+)*)(?:[-+].*)?$""")
    private val HTML_TAG_REGEX = Regex("""/AlierKitten/KaguyaComicsViewer/(?:releases/tag|tree)/([A-Za-z0-9._-]+)""")

    /** 返回高于 [currentVersion] 的最新 tag；没有则返回 null。网络或解析失败时抛出异常。 */
    fun findNewerVersion(currentVersion: String): String? {
        val current = parseVersion(currentVersion) ?: return null
        val tags = runCatching { fetchFromApi() }.getOrElse { fetchFromHtml() }
        return tags.asSequence()
            .mapNotNull { tag -> parseVersion(tag)?.let { tag to it } }
            .filter { (_, parts) -> compareVersions(parts, current) > 0 }
            .maxWithOrNull(Comparator { a, b -> compareVersions(a.second, b.second) })?.first
    }

    private fun fetchFromApi(): List<String> {
        val connection = connect(API_TAGS_URL) {
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "KaguyaComicsViewer")
        }
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val array = JSONArray(body)
            return (0 until array.length()).mapNotNull { i ->
                array.getJSONObject(i).optString("name").takeIf { it.isNotBlank() }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchFromHtml(): List<String> {
        val connection = connect(TAGS_URL) {
            setRequestProperty("User-Agent", "KaguyaComicsViewer")
        }
        try {
            val html = connection.inputStream.bufferedReader().use { it.readText() }
            return HTML_TAG_REGEX.findAll(html).map { it.groupValues[1] }.toList().distinct()
        } finally {
            connection.disconnect()
        }
    }

    private fun connect(url: String, configure: HttpURLConnection.() -> Unit): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.configure()
        try {
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP $code from $url")
            }
        } catch (e: Exception) {
            connection.disconnect()
            throw e
        }
        return connection
    }

    private fun parseVersion(tag: String): List<Int>? {
        val match = VERSION_REGEX.matchEntire(tag.trim()) ?: return null
        return match.groupValues[1].split('.').map { it.toIntOrNull() ?: return null }
    }

    private fun compareVersions(a: List<Int>, b: List<Int>): Int {
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }
}
