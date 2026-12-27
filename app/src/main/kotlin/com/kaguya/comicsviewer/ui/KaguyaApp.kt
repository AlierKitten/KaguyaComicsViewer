package com.kaguya.comicsviewer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.domain.model.CacheState
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.ui.library.LibraryScreen
import com.kaguya.comicsviewer.ui.library.LibraryViewModel
import com.kaguya.comicsviewer.ui.library.LoadingDialog
import com.kaguya.comicsviewer.ui.library.RecentScreen
import com.kaguya.comicsviewer.ui.reader.ReaderScreen
import com.kaguya.comicsviewer.ui.settings.AboutScreen
import com.kaguya.comicsviewer.ui.settings.AppearanceScreen
import com.kaguya.comicsviewer.ui.settings.SettingsScreen
import com.kaguya.comicsviewer.ui.settings.StorageScreen
import com.kaguya.comicsviewer.ui.sources.AddSmbScreen
import com.kaguya.comicsviewer.ui.sources.SourcesScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Book
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Recent
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Serializable
sealed interface Route : NavKey {
    @Serializable data object Home : Route
    @Serializable data object Sources : Route
    @Serializable data object Storage : Route
    @Serializable data object Appearance : Route
    @Serializable data object About : Route
    @Serializable data class Reader(val comicId: Long) : Route
    @Serializable data object AddSmb : Route
}

private data class TabItem(
    val label: Int,
    val icon: ImageVector
)

@Composable
fun KaguyaApp(initialPage: Int = 0) {
    val backStack = rememberNavBackStack<Route>(Route.Home)
    val current = backStack.lastOrNull() ?: Route.Home
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.background)
    val coroutineScope = rememberCoroutineScope()

    val tabs = remember {
        listOf(
            TabItem(R.string.tab_library, MiuixIcons.Symbol.Book.toImageVector(SymbolWeights.Regular)),
            TabItem(R.string.tab_recent, MiuixIcons.Symbol.Recent.toImageVector(SymbolWeights.Regular)),
            TabItem(R.string.tab_settings, MiuixIcons.Symbol.Settings.toImageVector(SymbolWeights.Regular))
        )
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, tabs.lastIndex),
        pageCount = { tabs.size }
    )
    val selectedIndex by remember { derivedStateOf { pagerState.currentPage } }

    // 点击已选中的 Tab 时自增，用于通知对应页面滚动到顶部
    var scrollToTopSignal by remember { mutableLongStateOf(0L) }
    // 漫画库搜索栏展开状态（仅漫画库 tab 显示）
    var librarySearchVisible by remember { mutableStateOf(false) }
    // 清除阅读记录确认弹窗
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    // 自增通知继续阅读页执行清除
    var clearHistorySignal by remember { mutableLongStateOf(0L) }

    val showBar = current is Route.Home

    fun switchTab(index: Int) {
        if (index == selectedIndex) {
            scrollToTopSignal++
        } else {
            librarySearchVisible = false
            coroutineScope.launch {
                pagerState.animateScrollToPage(index)
            }
        }
    }

    fun openReader(comicId: Long) {
        if (backStack.none { it == Route.Reader(comicId) }) {
            backStack.add(Route.Reader(comicId))
        }
    }

    if (showClearHistoryDialog) {
        WindowDialog(
            show = true,
            title = stringResource(R.string.clear_history),
            summary = stringResource(R.string.clear_history_confirm),
            onDismissRequest = { showClearHistoryDialog = false }
        ) {
            DialogActionRow(
                DialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = { showClearHistoryDialog = false }
                ),
                DialogAction(
                    text = stringResource(R.string.ok),
                    role = GlassDialogButtonRole.Destructive,
                    onClick = {
                        clearHistorySignal++
                        showClearHistoryDialog = false
                    }
                )
            )
        }
    }

    val glassItems = tabs.map { tab ->
        GlassNavigationItem(
            icon = tab.icon,
            label = stringResource(tab.label),
        )
    }

    Scaffold { _ ->
        Box(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(MiuixTheme.colorScheme.surface)
            ) {
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    entry<Route.Home> {
                        val libraryViewModel: LibraryViewModel = kaguyaHiltViewModel()
                        val loadingProgress by libraryViewModel.loadingProgress.collectAsStateWithLifecycle()

                        // 加载完成自动打开阅读器与加载弹窗只在此处订阅一次，
                        // 避免 LibraryScreen / RecentScreen 同时组合时重复触发导航。
                        LaunchedEffect(loadingProgress?.state) {
                            if (loadingProgress?.state == CacheState.READY) {
                                val comicId = loadingProgress!!.comicId
                                libraryViewModel.dismissLoading()
                                openReader(comicId)
                            }
                        }
                        loadingProgress?.let { lp ->
                            if (lp.state in listOf(
                                    CacheState.DOWNLOADING, CacheState.EXTRACTING,
                                    CacheState.DOWNLOADED, CacheState.PENDING, CacheState.FAILED
                                )
                            ) {
                                LoadingDialog(
                                    progress = lp,
                                    onDismiss = { libraryViewModel.dismissLoading() },
                                    onCancel = { libraryViewModel.cancelLoading(lp.comicId) }
                                )
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = false,
                            beyondViewportPageCount = tabs.lastIndex,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            when (page) {
                                0 -> LibraryScreen(
                                    onOpenReader = { id -> openReader(id) },
                                    scrollToTopSignal = scrollToTopSignal,
                                    searchVisible = librarySearchVisible,
                                    onSearchVisibleChange = { librarySearchVisible = it }
                                )
                                1 -> RecentScreen(
                                    onOpenReader = { id -> openReader(id) },
                                    scrollToTopSignal = scrollToTopSignal,
                                    clearHistorySignal = clearHistorySignal
                                )
                                2 -> SettingsScreen(
                                    onOpenStorage = { backStack.add(Route.Storage) },
                                    onOpenAppearance = { backStack.add(Route.Appearance) },
                                    onOpenSources = { backStack.add(Route.Sources) },
                                    onOpenAbout = { backStack.add(Route.About) }
                                )
                            }
                        }
                    }
                    entry<Route.Sources> {
                        SourcesScreen(
                            onBack = { backStack.removeLastOrNull() },
                            onAddSmb = { backStack.add(Route.AddSmb) }
                        )
                    }
                    entry<Route.AddSmb> {
                        AddSmbScreen(onBack = { backStack.removeLastOrNull() })
                    }
                    entry<Route.Storage> {
                        StorageScreen(onBack = { backStack.removeLastOrNull() })
                    }
                    entry<Route.Appearance> {
                        AppearanceScreen(onBack = { backStack.removeLastOrNull() })
                    }
                    entry<Route.About> {
                        AboutScreen(onBack = { backStack.removeLastOrNull() })
                    }
                    entry<Route.Reader> { route ->
                        ReaderScreen(
                            comicId = route.comicId,
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                }
            }
            if (showBar) {
                GlassNavigationBar(
                    items = glassItems,
                    selectedIndex = selectedIndex,
                    onSelect = { switchTab(it) },
                    backdrop = backdrop,
                    material = GlassNavigationBarDefaults.material().copy(blurRadius = 28.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    trailingAction = when (selectedIndex) {
                        0 -> {
                            {
                                GlassIconButton(
                                    onClick = { librarySearchVisible = !librarySearchVisible },
                                    backdrop = backdrop,
                                    size = GlassNavigationBarDefaults.Height,
                                    shadow = GlassShadows.Float,
                                ) {
                                    Icon(
                                        painter = rememberSymbolPainter(
                                            if (librarySearchVisible) MiuixIcons.Symbol.Close1 else MiuixIcons.Symbol.Search
                                        ),
                                        contentDescription = stringResource(R.string.search_comics),
                                        modifier = Modifier.size(28.dp),
                                        tint = MiuixTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        1 -> {
                            {
                                GlassIconButton(
                                    onClick = { showClearHistoryDialog = true },
                                    backdrop = backdrop,
                                    size = GlassNavigationBarDefaults.Height,
                                    shadow = GlassShadows.Float,
                                ) {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                                        contentDescription = stringResource(R.string.clear_history),
                                        modifier = Modifier.size(28.dp),
                                        tint = MiuixTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        else -> null
                    }
                )
            }
        }
    }
}
