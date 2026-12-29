package com.kaguya.comicsviewer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.data.prefs.CoverSize
import com.kaguya.comicsviewer.domain.model.CacheState
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.components.IndependentSearchPage
import com.kaguya.comicsviewer.ui.components.LocalBottomNavigationSpace
import com.kaguya.comicsviewer.ui.components.LocalTabletCenterObstructionStart
import com.kaguya.comicsviewer.ui.components.LocalTabletTitleAlpha
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.ui.components.shouldExpandTabletRail
import com.kaguya.comicsviewer.ui.components.shouldUseTabletNavigation
import com.kaguya.comicsviewer.ui.theme.FloatingNavigationBarSpace
import com.kaguya.comicsviewer.ui.library.ArtistComicsScreen
import com.kaguya.comicsviewer.ui.library.ArtistGroup
import com.kaguya.comicsviewer.ui.library.ArtistGroupRow
import com.kaguya.comicsviewer.ui.library.ArtistScreen
import com.kaguya.comicsviewer.ui.library.ComicListItem
import com.kaguya.comicsviewer.ui.library.ComicRow
import com.kaguya.comicsviewer.ui.library.LibraryScreen
import com.kaguya.comicsviewer.ui.library.LibraryUiState
import com.kaguya.comicsviewer.ui.library.LibraryViewModel
import com.kaguya.comicsviewer.ui.library.LoadingDialog
import com.kaguya.comicsviewer.ui.library.RecentScreen
import com.kaguya.comicsviewer.ui.library.handleComicClick
import com.kaguya.comicsviewer.ui.reader.ReaderScreen
import com.kaguya.comicsviewer.ui.settings.AboutScreen
import com.kaguya.comicsviewer.ui.settings.LicenseScreen
import com.kaguya.comicsviewer.ui.settings.AppearanceScreen
import com.kaguya.comicsviewer.ui.settings.SettingsScreen
import com.kaguya.comicsviewer.ui.settings.StorageScreen
import com.kaguya.comicsviewer.ui.sources.AddSmbScreen
import com.kaguya.comicsviewer.ui.sources.SourcesScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Book
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Profile
import top.yukonga.miuix.kmp.icon.symbol.Recent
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
    @Serializable data object License : Route
    @Serializable data class Reader(val comicId: Long) : Route
    @Serializable data class ArtistComics(val artist: String) : Route
    @Serializable data object AddSmb : Route
}

private data class TabItem(
    val label: Int,
    val icon: ImageVector
)

private enum class SearchScope { Library, Artist }

@Composable
fun KaguyaApp(
    initialPage: Int = 0,
    enableTabletOptimization: Boolean = true
) {
    val backStack = rememberNavBackStack<Route>(Route.Home)
    val current = backStack.lastOrNull() ?: Route.Home
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.background)
    val coroutineScope = rememberCoroutineScope()

    val tabs = remember {
        listOf(
            TabItem(R.string.tab_library, MiuixIcons.Symbol.Book.toImageVector(SymbolWeights.Regular)),
            TabItem(R.string.tab_recent, MiuixIcons.Symbol.Recent.toImageVector(SymbolWeights.Regular)),
            TabItem(R.string.tab_artist, MiuixIcons.Symbol.Profile.toImageVector(SymbolWeights.Regular)),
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
    // 清除阅读记录确认弹窗
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    // 自增通知继续阅读页执行清除
    var clearHistorySignal by remember { mutableLongStateOf(0L) }
    // 独立搜索页作用域与艺术家搜索词
    var searchScope by remember { mutableStateOf<SearchScope?>(null) }
    var artistSearchQuery by remember { mutableStateOf("") }

    val showBar = current is Route.Home && searchScope == null
    val libraryViewModel: LibraryViewModel = kaguyaHiltViewModel()
    val libraryState by libraryViewModel.state.collectAsStateWithLifecycle()
    val loadingProgress by libraryViewModel.loadingProgress.collectAsStateWithLifecycle()
    val isTablet = enableTabletOptimization && shouldUseTabletNavigation()
    val expandRail = shouldExpandTabletRail()
    val railState = rememberGlassNavigationRailState(initialExpanded = expandRail)
    LaunchedEffect(isTablet, expandRail) {
        if (isTablet) railState.expanded = expandRail
    }
    val tabletTitleAlpha: () -> Float = remember(isTablet, railState) {
        { if (isTablet) railState.progress else 1f }
    }
    val tabletCenterObstructionStart: Dp =
        if (isTablet && !railState.expanded && railState.collapsedWidth > 0.dp) {
            railState.collapsedStart
        } else {
            Dp.Unspecified
        }
    // 与 miuix 示例的 contentInsets 一致：仅让页面内容避开覆盖式玻璃侧栏，
    // 整屏背景与 backdrop 记录保持不位移，供侧栏玻璃模糊采样。
    val railOverlayStart: () -> Dp = remember(isTablet, railState) {
        {
            if (isTablet) {
                (GlassNavigationRailDefaults.Margin + GlassNavigationRailDefaults.ExpandedWidth) *
                    railState.progress
            } else {
                0.dp
            }
        }
    }
    val systemInsets = WindowInsets.systemBars.union(WindowInsets.captionBar).union(WindowInsets.displayCutout)
    val railContentInsets = remember(railOverlayStart, systemInsets) {
        object : WindowInsets {
            override fun getLeft(density: Density, layoutDirection: LayoutDirection): Int =
                systemInsets.getLeft(density, layoutDirection) +
                    if (layoutDirection == LayoutDirection.Ltr) with(density) { railOverlayStart().roundToPx() } else 0

            override fun getRight(density: Density, layoutDirection: LayoutDirection): Int =
                systemInsets.getRight(density, layoutDirection) +
                    if (layoutDirection == LayoutDirection.Rtl) with(density) { railOverlayStart().roundToPx() } else 0

            override fun getTop(density: Density): Int = 0
            override fun getBottom(density: Density): Int = 0
        }
    }

    fun switchTab(index: Int) {
        if (index == selectedIndex) {
            scrollToTopSignal++
        } else {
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

    // 提升到顶层订阅一次：无论从漫画库、继续阅读还是艺术家漫画列表点击漫画，
    // 加载进度弹窗与 READY 自动跳转阅读器都能正常工作，且避免多页面重复订阅。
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

    val clearHistoryAction: @Composable () -> Unit = {
        GlassIconButton(
            onClick = { showClearHistoryDialog = true },
            backdrop = backdrop,
            size = if (isTablet) GlassTopAppBarDefaults.ButtonSize else GlassNavigationBarDefaults.Height,
            shadow = if (isTablet) GlassShadows.Regular else GlassShadows.Float,
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                contentDescription = stringResource(R.string.clear_history),
                modifier = Modifier.size(28.dp),
                tint = MiuixTheme.colorScheme.onSurface
            )
        }
    }

    CompositionLocalProvider(
        LocalBottomNavigationSpace provides if (isTablet) 0.dp else FloatingNavigationBarSpace,
        LocalTabletTitleAlpha provides tabletTitleAlpha,
        LocalTabletCenterObstructionStart provides tabletCenterObstructionStart,
    ) {
    Scaffold { _ ->
        Box(
            Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.surface)
        ) {
            Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
                Box(Modifier.fillMaxSize().background(MiuixTheme.colorScheme.surface)) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },
                        modifier = Modifier.fillMaxSize()
                    ) {
                    entry<Route.Home> {
                        Box(Modifier.fillMaxSize().windowInsetsPadding(railContentInsets)) {
                            HorizontalPager(
                                state = pagerState,
                                userScrollEnabled = false,
                                beyondViewportPageCount = tabs.lastIndex,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                when (page) {
                                    0 -> LibraryScreen(
                                        onOpenReader = { id -> openReader(id) },
                                        onOpenSearch = {
                                            libraryViewModel.clearQuery()
                                            searchScope = SearchScope.Library
                                        },
                                        scrollToTopSignal = scrollToTopSignal,
                                        viewModel = libraryViewModel
                                    )
                                    1 -> RecentScreen(
                                        onOpenReader = { id -> openReader(id) },
                                        scrollToTopSignal = scrollToTopSignal,
                                        clearHistorySignal = clearHistorySignal,
                                        tabletAction = clearHistoryAction.takeIf { isTablet && selectedIndex == 1 },
                                        viewModel = libraryViewModel
                                    )
                                    2 -> ArtistScreen(
                                        onOpenArtist = { artist -> backStack.add(Route.ArtistComics(artist)) },
                                        onOpenSearch = {
                                            artistSearchQuery = ""
                                            searchScope = SearchScope.Artist
                                        },
                                        scrollToTopSignal = scrollToTopSignal,
                                        viewModel = libraryViewModel
                                    )
                                    3 -> SettingsScreen(
                                        onOpenStorage = { backStack.add(Route.Storage) },
                                        onOpenAppearance = { backStack.add(Route.Appearance) },
                                        onOpenSources = { backStack.add(Route.Sources) },
                                        onOpenAbout = { backStack.add(Route.About) }
                                    )
                                }
                            }
                        }
                    }
                    entry<Route.ArtistComics> { route ->
                        ArtistComicsScreen(
                            artist = route.artist,
                            onBack = { backStack.removeLastOrNull() },
                            onOpenReader = { id -> openReader(id) },
                            viewModel = libraryViewModel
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
                    entry<Route.Storage> {
                        StorageScreen(onBack = { backStack.removeLastOrNull() })
                    }
                    entry<Route.Appearance> {
                        AppearanceScreen(onBack = { backStack.removeLastOrNull() })
                    }
                    entry<Route.About> {
                        AboutScreen(
                            onBack = { backStack.removeLastOrNull() },
                            onOpenLicense = { backStack.add(Route.License) }
                        )
                    }
                    entry<Route.License> {
                        LicenseScreen(onBack = { backStack.removeLastOrNull() })
                    }
                    entry<Route.Reader> { route ->
                        ReaderScreen(
                            comicId = route.comicId,
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                }
            }
                }
            if (showBar) {
                if (isTablet) {
                    GlassNavigationRail(
                        items = glassItems,
                        selectedIndex = selectedIndex,
                        onSelect = { switchTab(it) },
                        backdrop = backdrop,
                        modifier = Modifier.windowInsetsPadding(systemInsets),
                        defaultWindowInsetsPadding = false,
                        state = railState,
                    )
                } else {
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
                        trailingAction = clearHistoryAction.takeIf { selectedIndex == 1 }
                    )
                }
            }
            val activeScope = searchScope
            if (activeScope != null && current is Route.Home) {
                IndependentSearchPage(
                    query = if (activeScope == SearchScope.Library) libraryState.query else artistSearchQuery,
                    onQueryChange = { query ->
                        if (activeScope == SearchScope.Library) libraryViewModel.setQuery(query)
                        else artistSearchQuery = query
                    },
                    onDismiss = {
                        if (activeScope == SearchScope.Library) libraryViewModel.clearQuery()
                        else artistSearchQuery = ""
                        searchScope = null
                    },
                    label = stringResource(
                        if (activeScope == SearchScope.Library) R.string.search_comics else R.string.artist_search
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (activeScope == SearchScope.Library) {
                        LibrarySearchResults(
                            state = libraryState,
                            onOpenReader = { id -> openReader(id) },
                            viewModel = libraryViewModel
                        )
                    } else {
                        ArtistSearchResults(
                            query = artistSearchQuery,
                            groups = libraryState.artistGroups,
                            onOpenArtist = { artist ->
                                searchScope = null
                                artistSearchQuery = ""
                                backStack.add(Route.ArtistComics(artist))
                            }
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun LibrarySearchResults(
    state: LibraryUiState,
    onOpenReader: (Long) -> Unit,
    viewModel: LibraryViewModel
) {
    if (state.comics.isEmpty()) {
        SearchEmptyState()
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.comics, key = { it.comic.id }) { row ->
                ComicListItem(
                    row,
                    showCover = state.showCovers,
                    coverWidth = CoverSize.listCoverWidthDp(state.coverSizeLevel).dp,
                    onClick = { handleComicClick(row, onOpenReader, viewModel) }
                )
            }
        }
    }
}

@Composable
private fun ArtistSearchResults(
    query: String,
    groups: List<ArtistGroup>,
    onOpenArtist: (String) -> Unit
) {
    val filtered = remember(query, groups) {
        val keyword = query.trim()
        if (keyword.isEmpty()) groups
        else groups.filter { it.artist.contains(keyword, ignoreCase = true) }
    }
    if (filtered.isEmpty()) {
        SearchEmptyState()
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.artist }) { group ->
                ArtistGroupRow(group, onClick = { onOpenArtist(group.artist) })
            }
        }
    }
}

@Composable
private fun SearchEmptyState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "!",
                    style = MiuixTheme.textStyles.title2,
                    color = MiuixTheme.colorScheme.surface
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.search_no_results),
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}
