package com.kaguya.comicsviewer.data.prefs

import com.kaguya.comicsviewer.domain.model.ComicSortField
import com.kaguya.comicsviewer.domain.model.DefaultLaunchPage
import com.kaguya.comicsviewer.domain.model.ReadingMode
import com.kaguya.comicsviewer.domain.model.ThemeMode
import com.kaguya.comicsviewer.util.LocaleHelper
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

object CoverSize {
    const val MIN_LEVEL = 0
    const val MAX_LEVEL = 9
    const val LEVEL_COUNT = MAX_LEVEL - MIN_LEVEL + 1
    const val DEFAULT_LEVEL = 2
    private const val LIST_COVER_MIN_WIDTH_DP = 60f
    /** 第 10 档等价于网格第 3 档两列布局下的封面宽度（约 160dp）。 */
    private const val LIST_COVER_MAX_WIDTH_DP = 160f
    const val COVER_ASPECT_RATIO = 0.72f

    /** 网格列最小宽度（dp），默认第 3 档为 120dp，与原有设置一致。 */
    fun gridMinWidthDp(level: Int): Float =
        80f + level.coerceIn(MIN_LEVEL, MAX_LEVEL) * 20f

    /** 列表模式封面宽度（dp），10 档从 60dp 线性放大到 160dp。 */
    fun listCoverWidthDp(level: Int): Float {
        val t = (level.coerceIn(MIN_LEVEL, MAX_LEVEL) - MIN_LEVEL).toFloat() / (MAX_LEVEL - MIN_LEVEL)
        return LIST_COVER_MIN_WIDTH_DP + t * (LIST_COVER_MAX_WIDTH_DP - LIST_COVER_MIN_WIDTH_DP)
    }
}

data class AppSettings(
    val readingMode: ReadingMode,
    val keepScreenOn: Boolean,
    val autoMarkRead: Boolean,
    val libraryDisplayMode: Int = 0,
    val showCovers: Boolean = true,
    val showCleanTitle: Boolean = true,
    val indexCoverOnScan: Boolean = true,
    val sortField: ComicSortField = ComicSortField.NAME,
    val sortAscending: Boolean = true,
    val hideFromRecents: Boolean = false,
    val language: String = LocaleHelper.DEFAULT,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val coverSizeLevel: Int = CoverSize.DEFAULT_LEVEL,
    val defaultLaunchPage: DefaultLaunchPage = DefaultLaunchPage.LIBRARY,
    val enableTabletOptimization: Boolean = true
)

@Singleton
class SettingsRepository @Inject constructor() {

    private val kv: MMKV = MMKV.defaultMMKV()

    private val keyReadingMode = "reading_mode"
    private val keyKeepScreenOn = "keep_screen_on"
    private val keyAutoMarkRead = "auto_mark_read"
    private val keyLibraryDisplayMode = "library_display_mode"
    private val keyShowCovers = "show_covers"
    private val keyShowCleanTitle = "show_clean_title"
    private val keyIndexCoverOnScan = "index_cover_on_scan"
    private val keySortField = "sort_field"
    private val keySortAscending = "sort_ascending"
    private val keyHideFromRecents = "hide_from_recents"
    private val keyLanguage = "language"
    private val keyThemeMode = "theme_mode"
    private val keyCoverSizeLevel = "cover_size_level"
    private val keyDefaultLaunchPage = "default_launch_page"
    private val keyEnableTabletOptimization = "enable_tablet_optimization"

    private fun readSettings(): AppSettings = AppSettings(
        readingMode = kv.decodeString(keyReadingMode)?.let { runCatching { ReadingMode.valueOf(it) }.getOrNull() }
            ?: ReadingMode.PAGED,
        keepScreenOn = kv.decodeBool(keyKeepScreenOn, true),
        autoMarkRead = kv.decodeBool(keyAutoMarkRead, false),
        libraryDisplayMode = kv.decodeInt(keyLibraryDisplayMode, 0),
        showCovers = kv.decodeBool(keyShowCovers, true),
        showCleanTitle = kv.decodeBool(keyShowCleanTitle, true),
        indexCoverOnScan = kv.decodeBool(keyIndexCoverOnScan, true),
        sortField = kv.decodeString(keySortField)?.let { runCatching { ComicSortField.valueOf(it) }.getOrNull() }
            ?: ComicSortField.NAME,
        sortAscending = kv.decodeBool(keySortAscending, true),
        hideFromRecents = kv.decodeBool(keyHideFromRecents, false),
        language = kv.decodeString(keyLanguage) ?: LocaleHelper.DEFAULT,
        themeMode = ThemeMode.fromOrdinal(kv.decodeInt(keyThemeMode, ThemeMode.SYSTEM.ordinal)),
        coverSizeLevel = kv.decodeInt(keyCoverSizeLevel, CoverSize.DEFAULT_LEVEL)
            .coerceIn(CoverSize.MIN_LEVEL, CoverSize.MAX_LEVEL),
        defaultLaunchPage = kv.decodeString(keyDefaultLaunchPage)
            ?.let { runCatching { DefaultLaunchPage.valueOf(it) }.getOrNull() }
            ?: DefaultLaunchPage.LIBRARY,
        enableTabletOptimization = kv.decodeBool(keyEnableTabletOptimization, true)
    )

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings

    private fun emit() {
        _settings.value = readSettings()
    }

    fun setReadingMode(mode: ReadingMode) {
        kv.encode(keyReadingMode, mode.name)
        emit()
    }

    fun setKeepScreenOn(enabled: Boolean) {
        kv.encode(keyKeepScreenOn, enabled)
        emit()
    }

    fun setAutoMarkRead(enabled: Boolean) {
        kv.encode(keyAutoMarkRead, enabled)
        emit()
    }

    fun setLibraryDisplayMode(mode: Int) {
        kv.encode(keyLibraryDisplayMode, mode)
        emit()
    }

    fun setShowCovers(enabled: Boolean) {
        kv.encode(keyShowCovers, enabled)
        emit()
    }

    fun setShowCleanTitle(enabled: Boolean) {
        kv.encode(keyShowCleanTitle, enabled)
        emit()
    }

    fun setIndexCoverOnScan(enabled: Boolean) {
        kv.encode(keyIndexCoverOnScan, enabled)
        emit()
    }

    fun setSortField(field: ComicSortField) {
        kv.encode(keySortField, field.name)
        emit()
    }

    fun setSortAscending(ascending: Boolean) {
        kv.encode(keySortAscending, ascending)
        emit()
    }

    fun setHideFromRecents(enabled: Boolean) {
        kv.encode(keyHideFromRecents, enabled)
        emit()
    }

    fun setLanguage(code: String) {
        val lang = if (LocaleHelper.SUPPORTED.contains(code)) code else LocaleHelper.DEFAULT
        kv.encode(keyLanguage, lang)
        emit()
    }

    fun setThemeMode(mode: ThemeMode) {
        kv.encode(keyThemeMode, mode.ordinal)
        emit()
    }

    fun setCoverSizeLevel(level: Int) {
        kv.encode(keyCoverSizeLevel, level.coerceIn(CoverSize.MIN_LEVEL, CoverSize.MAX_LEVEL))
        emit()
    }

    fun setDefaultLaunchPage(page: DefaultLaunchPage) {
        kv.encode(keyDefaultLaunchPage, page.name)
        emit()
    }

    fun setEnableTabletOptimization(enabled: Boolean) {
        kv.encode(keyEnableTabletOptimization, enabled)
        emit()
    }

    fun getLanguage(): String =
        kv.decodeString(keyLanguage)?.takeIf { LocaleHelper.SUPPORTED.contains(it) }
            ?: LocaleHelper.DEFAULT
}
