package com.kaguya.comicsviewer.util

/** 从漫画文件名解析出的艺术家与正式漫画名。 */
data class ParsedComicName(
    val artist: String,
    val cleanTitle: String
)

/**
 * 从漫画文件名（已去掉扩展名）中解析艺术家与正式漫画名。
 *
 * 支持常见命名：
 * - `[Artist] Title`、`(Artist) Title`、`[Circle (Artist)] Title`
 * - `Artist - Title`、`Artist - Title - Subtitle`
 * - 开头日期/时间前缀（可带括号），如 `2023-04-01`、`[2023.04.01]`、`20230401`、`2023年4月5日`、`12:30`
 * - 尾部标签剥离，如 `[Chinese] [丧尸汉化] [Digital]`
 *
 * 无法识别艺术家时 artist 为 [UNKNOWN_ARTIST]，cleanTitle 为完整文件名（仅排除开头日期/时间与尾部标签）。
 */
object ComicFilenameParser {
    const val UNKNOWN_ARTIST = "#"

    private const val DATE_TOKEN =
        "(?:(?:19|20)\\d{2}[-./年]\\d{1,2}[-./月]\\d{1,2}日?" +
            "|(?:19|20)\\d{2}\\d{4}" +
            "|(?:19|20)\\d{2}[-./年]\\d{1,2}月?" +
            "|\\d{1,2}:\\d{2}(?::\\d{2})?)"

    private val LEADING_DATE_TIME = Regex(
        "^\\s*(?:[\\[\\(【]\\s*$DATE_TOKEN\\s*[\\]\\)】]|$DATE_TOKEN)" +
            "(?:\\s*(?:[-–—－_~]|\\s)+\\s*|\\s+)?"
    )
    private val LEADING_BRACKET = Regex("^(?:\\[([^\\]]+)\\]|\\(([^)]+)\\)|【([^】]+)】)\\s*(.*)")
    private val SEPARATOR = Regex("\\s+(?:--|[-–—－]|[_~])\\s+")
    private val TRAILING_TAG = Regex("\\s*\\[[^\\]\\[]+\\]\\s*$")
    private val MULTI_SPACE = Regex("\\s+")
    private val EDGE_SEPARATORS = Regex("^[-–—－_~\\s]+|[-–—－_~\\s]+$")

    /** 括号内容或分隔符左侧若为发行/翻译/版本等元信息，则不视为艺术家。 */
    private val TAG_ENGLISH_KEYWORDS = listOf(
        "chinese", "english", "japanese", "korean", "translated", "translation",
        "digital", "ebook", "pdf", "raw", "scan", "scanlation",
        "censored", "uncensored", "original", "comic", "vol", "chapter", "ch",
        "sub", "tl", "group", "team"
    )
    private val TAG_ENGLISH_PATTERN = Regex(
        "(?:^|[^a-z])(?:${TAG_ENGLISH_KEYWORDS.joinToString("|")})(?:[^a-z]|$)",
        RegexOption.IGNORE_CASE
    )
    private val TAG_CJK_KEYWORDS = listOf(
        "dl版", "web版", "オリジナル", "中国翻訳", "中文翻訳", "中文翻译",
        "汉化", "漢化", "翻译", "翻訳", "繁體", "繁体", "简体", "简中", "繁中",
        "无修正", "無修正"
    )

    private val TAG_PATTERNS = listOf(
        Regex("^\\d+(?:[.\\-/]\\d+)*\\s*(?:v|卷|話|话)?$"),
        Regex("^(?:vol\\.?|ch(?:apter)?\\.?|no\\.?|#|part|page)\\s*\\d+.*$", RegexOption.IGNORE_CASE),
        Regex("(?:^|\\s)(?:19|20)\\d{2}(?:[-./年\\s]|$)"),
        Regex("^[\\d\\s\\-./_~:]+$")
    )

    fun parse(rawTitle: String): ParsedComicName {
        val original = normalize(rawTitle)
        if (original.isEmpty()) return ParsedComicName(UNKNOWN_ARTIST, UNKNOWN_ARTIST)

        var body = stripLeadingDateTime(original)
        body = stripLeadingDateTime(body)
        val baseForUnknown = body.ifEmpty { original }

        var cursor = body
        while (cursor.isNotEmpty()) {
            val match = LEADING_BRACKET.find(cursor) ?: break
            val content = normalize(match.groupValues[1].ifBlank { match.groupValues[2] }.ifBlank { match.groupValues[3] })
            val rest = match.groupValues[4]
            if (isMetadataTag(content)) {
                cursor = rest
                continue
            }
            val clean = cleanTitleFrom(rest)
            return ParsedComicName(content, clean.ifEmpty { baseForUnknown })
        }

        var searchFrom = 0
        while (searchFrom < cursor.length) {
            val match = SEPARATOR.find(cursor, searchFrom) ?: break
            val left = normalize(cursor.substring(0, match.range.first))
            val right = cursor.substring(match.range.last + 1)
            if (left.isNotEmpty() && !isMetadataTag(left)) {
                val clean = cleanTitleFrom(right)
                return ParsedComicName(left, clean.ifEmpty { baseForUnknown })
            }
            searchFrom = match.range.last + 1
        }

        return ParsedComicName(UNKNOWN_ARTIST, cleanTitleFrom(baseForUnknown).ifEmpty { original })
    }

    /**
     * 手工修改艺术家后，从原始文件名重新计算正式漫画名。
     * 先剥离自动识别出的艺术家前缀（避免旧艺术家残留），再按需剥离手工指定的艺术家前缀，
     * 并清理开头日期/时间与尾部标签；未匹配到前缀时沿用自动解析的正式名。
     */
    fun reclean(rawTitle: String, manualArtist: String): String {
        val auto = parse(rawTitle)
        val original = normalize(rawTitle)
        if (original.isEmpty()) return auto.cleanTitle

        var rest = stripLeadingDateTime(stripLeadingDateTime(original))
        if (auto.artist != UNKNOWN_ARTIST) {
            repeat(2) {
                rest = skipLeadingMetadataTags(rest)
                rest = stripArtistPrefix(rest, auto.artist)
            }
        }
        if (manualArtist != UNKNOWN_ARTIST && !manualArtist.equals(auto.artist, ignoreCase = true)) {
            rest = skipLeadingMetadataTags(rest)
            rest = stripArtistPrefix(rest, manualArtist)
        }
        return cleanTitleFrom(rest).ifEmpty { auto.cleanTitle }
    }

    private fun stripLeadingDateTime(value: String): String =
        LEADING_DATE_TIME.replaceFirst(value, "")

    private fun skipLeadingMetadataTags(value: String): String {
        var cursor = value
        while (true) {
            val match = LEADING_BRACKET.find(cursor) ?: break
            val content = normalize(match.groupValues[1].ifBlank { match.groupValues[2] }.ifBlank { match.groupValues[3] })
            if (!isMetadataTag(content)) break
            cursor = match.groupValues[4]
        }
        return cursor
    }

    private fun stripArtistPrefix(value: String, artist: String): String {
        val s = normalize(value)
        val escaped = Regex.escape(artist.trim())
        val bracketed = Regex("^(?:\\[|\\(|【)\\s*$escaped\\s*(?:\\]|\\)|】)\\s*", RegexOption.IGNORE_CASE)
        if (bracketed.containsMatchIn(s)) return bracketed.replaceFirst(s, "")
        val separated = Regex("^$escaped\\s*(?:--|[-–—－]|[_~])\\s*", RegexOption.IGNORE_CASE)
        return separated.replaceFirst(s, "")
    }

    private fun cleanTitleFrom(value: String): String {
        var s = normalize(value)
        while (true) {
            val match = TRAILING_TAG.find(s) ?: break
            if (!isMetadataTag(match.groupValues[0])) break
            s = s.substring(0, match.range.first)
        }
        return s.replace(EDGE_SEPARATORS, "").trim()
    }

    private fun isMetadataTag(content: String): Boolean {
        val c = normalize(content)
        if (c.isEmpty()) return true
        val lower = c.lowercase()
        if (TAG_ENGLISH_PATTERN.containsMatchIn(lower)) return true
        if (TAG_CJK_KEYWORDS.any { lower.contains(it) }) return true
        return TAG_PATTERNS.any { it.containsMatchIn(c) }
    }

    private fun normalize(value: String): String =
        MULTI_SPACE.replace(value.replace('\u3000', ' ').trim(), " ").trim()
}
