package com.kaguya.comicsviewer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.library.LibraryScreen
import com.kaguya.comicsviewer.ui.library.RecentScreen
import com.kaguya.comicsviewer.ui.reader.ReaderScreen
import com.kaguya.comicsviewer.ui.settings.AboutScreen
import com.kaguya.comicsviewer.ui.settings.AppearanceScreen
import com.kaguya.comicsviewer.ui.settings.SettingsScreen
import com.kaguya.comicsviewer.ui.settings.StorageScreen
import com.kaguya.comicsviewer.ui.sources.AddSmbScreen
import com.kaguya.comicsviewer.ui.sources.SourcesScreen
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
    @Serializable data object Library : Route
    @Serializable data object Recent : Route
    @Serializable data object Sources : Route
    @Serializable data object Settings : Route
    @Serializable data object Storage : Route
    @Serializable data object Appearance : Route
    @Serializable data object About : Route
    @Serializable data class Reader(val comicId: Long) : Route
    @Serializable data object AddSmb : Route
}

private data class TabItem(
    val route: Route,
    val label: Int,
    val icon: ImageVector
)

@Composable
fun KaguyaApp() {
    val backStack = rememberNavBackStack(Route.Library)
    val current = backStack.lastOrNull() ?: Route.Library
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.background)

    // 点击已选中的 Tab 时自增，用于通知对应页面滚动到顶部
    var scrollToTopSignal by remember { mutableLongStateOf(0L) }
    // 漫画库搜索栏展开状态（仅漫画库 tab 显示）
    var librarySearchVisible by remember { mutableStateOf(false) }
    // 清除阅读记录确认弹窗
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    // 自增通知继续阅读页执行清除
    var clearHistorySignal by remember { mutableLongStateOf(0L) }

    val tabs = remember {
        listOf(
            TabItem(Route.Library, R.string.tab_library, MiuixIcons.Symbol.Book.toImageVector(SymbolWeights.Regular)),
            TabItem(Route.Recent, R.string.tab_recent, MiuixIcons.Symbol.Recent.toImageVector(SymbolWeights.Regular)),
            TabItem(Route.Settings, R.string.tab_settings, MiuixIcons.Symbol.Settings.toImageVector(SymbolWeights.Regular))
        )
    }
    val showBar = current !is Route.Reader && current !is Route.Storage &&
        current !is Route.Appearance && current !is Route.About &&
        current !is Route.Sources && current !is Route.AddSmb
    val selectedIndex = tabs.indexOfFirst { it.route::class == current::class }.coerceAtLeast(0)

    fun switchTab(index: Int) {
        val target = tabs[index].route
        if (current == target) {
            scrollToTopSignal++
        } else {
            // 保留一个主 Tab 栈：点击新 Tab 回到主界面并替换栈顶
            backStack.clear()
            backStack.add(target)
            librarySearchVisible = false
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
                    entry<Route.Library> {
                        LibraryScreen(
                            onOpenReader = { id -> backStack.add(Route.Reader(id)) },
                            scrollToTopSignal = scrollToTopSignal,
                            searchVisible = librarySearchVisible,
                            onSearchVisibleChange = { librarySearchVisible = it }
                        )
                    }
                    entry<Route.Recent> {
                        RecentScreen(
                            onOpenReader = { id -> backStack.add(Route.Reader(id)) },
                            scrollToTopSignal = scrollToTopSignal,
                            clearHistorySignal = clearHistorySignal
                        )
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
                    entry<Route.Settings> {
                        SettingsScreen(
                            onOpenStorage = { backStack.add(Route.Storage) },
                            onOpenAppearance = { backStack.add(Route.Appearance) },
                            onOpenSources = { backStack.add(Route.Sources) },
                            onOpenAbout = { backStack.add(Route.About) }
                        )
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
                    trailingAction = when (current) {
                        is Route.Library -> {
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
                        is Route.Recent -> {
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
