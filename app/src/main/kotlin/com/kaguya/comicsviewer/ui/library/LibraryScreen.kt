package com.kaguya.comicsviewer.ui.library

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.data.prefs.CoverSize
import com.kaguya.comicsviewer.domain.model.CacheState
import com.kaguya.comicsviewer.domain.model.ComicSortField
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.components.LocalTabletCenterObstructionStart
import com.kaguya.comicsviewer.ui.components.LocalTabletTitleAlpha
import com.kaguya.comicsviewer.ui.components.SymbolIcon
import com.kaguya.comicsviewer.ui.components.bottomNavigationSpace
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.util.FormatUtils
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Book
import top.yukonga.miuix.kmp.icon.symbol.Clear
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.CloudFill
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.popup.OverlayDropdownPopup
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import java.io.File

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun LibraryScreen(
    onOpenReader: (Long) -> Unit,
    scrollToTopSignal: Long = 0L,
    searchVisible: Boolean = false,
    onSearchVisibleChange: (Boolean) -> Unit = {},
    tabletAction: (@Composable () -> Unit)? = null,
    viewModel: LibraryViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)

    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal > 0) {
            when (state.displayMode) {
                LibraryDisplayMode.GRID -> scope.launch { gridState.scrollToItem(0) }
                LibraryDisplayMode.LIST -> scope.launch { listState.scrollToItem(0) }
            }
        }
    }

    LaunchedEffect(searchVisible) {
        if (!searchVisible && state.query.isNotEmpty()) viewModel.clearQuery()
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event ->
            Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.tab_library),
                progressiveBlur = true,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                titleAlpha = LocalTabletTitleAlpha.current,
                centerObstructionStart = LocalTabletCenterObstructionStart.current,
                actions = {
                    var showOptions by remember { mutableStateOf(false) }
                    val labels = mapOf(
                        ComicSortField.NAME to stringResource(R.string.sort_name),
                        ComicSortField.ARTIST to stringResource(R.string.sort_artist),
                        ComicSortField.SIZE to stringResource(R.string.sort_size),
                        ComicSortField.DATE to stringResource(R.string.sort_date)
                    )
                    val sortEntry = remember(state.sortField, state.sortAscending, labels) {
                        DropdownEntry(
                            items = ComicSortField.entries.map { field ->
                                val isCurrent = state.sortField == field
                                val arrow = if (state.sortAscending) "↑" else "↓"
                                DropdownItem(
                                    text = (labels[field] ?: labels.getValue(ComicSortField.NAME)) +
                                        if (isCurrent) " $arrow" else "",
                                    selected = isCurrent,
                                    onClick = {
                                        if (state.sortField == field) viewModel.toggleSortDirection()
                                        else viewModel.setSortField(field)
                                    }
                                )
                            }
                        )
                    }
                    val gridLabel = stringResource(R.string.view_grid)
                    val listLabel = stringResource(R.string.view_list)
                    val viewEntry = remember(state.displayMode, gridLabel, listLabel) {
                        DropdownEntry(
                            items = listOf(
                                DropdownItem(
                                    text = gridLabel,
                                    selected = state.displayMode == LibraryDisplayMode.GRID,
                                    onClick = { viewModel.setDisplayMode(LibraryDisplayMode.GRID) }
                                ),
                                DropdownItem(
                                    text = listLabel,
                                    selected = state.displayMode == LibraryDisplayMode.LIST,
                                    onClick = { viewModel.setDisplayMode(LibraryDisplayMode.LIST) }
                                )
                            )
                        )
                    }
                    Box {
                        GlassIconButton(onClick = { showOptions = true }) {
                            SymbolIcon(MiuixIcons.Symbol.Tune, stringResource(R.string.library_options))
                        }
                        OverlayDropdownPopup(
                            entries = listOf(sortEntry, viewEntry),
                            show = showOptions,
                            onDismiss = { showOptions = false },
                            maxHeight = null,
                            dropdownColors = DropdownDefaults.dropdownColors(),
                            renderInRootScaffold = true,
                            collapseOnSelection = true
                        )
                    }
                    tabletAction?.invoke()
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface)
        ) {
            val topContentPadding = padding.calculateTopPadding() +
                (if (searchVisible) 72.dp else 0.dp) + 16.dp
            val coverMinWidth = CoverSize.gridMinWidthDp(state.coverSizeLevel).dp
            val listCoverWidth = CoverSize.listCoverWidthDp(state.coverSizeLevel).dp
            if (state.comics.isEmpty() && state.recent.isEmpty()) {
                EmptyLibrary()
            } else if (state.displayMode == LibraryDisplayMode.GRID) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(coverMinWidth),
                    contentPadding = PaddingValues(
                        start = 16.dp, top = topContentPadding,
                        end = 16.dp, bottom = 16.dp + bottomNavigationSpace()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScrollBar(gridState, topAppBarScrollBehavior = scrollBehavior)
                ) {
                    items(state.comics, key = { it.comic.id }) { row ->
                        ComicGridItem(row, showCover = state.showCovers, onClick = {
                            handleComicClick(row, onOpenReader, viewModel)
                        })
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 16.dp, top = topContentPadding,
                        end = 16.dp, bottom = 16.dp + bottomNavigationSpace()
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScrollBar(listState, topAppBarScrollBehavior = scrollBehavior)
                ) {
                    items(state.comics, key = { it.comic.id }) { row ->
                        ComicListItem(
                            row,
                            showCover = state.showCovers,
                            coverWidth = listCoverWidth,
                            onClick = { handleComicClick(row, onOpenReader, viewModel) }
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = searchVisible,
                modifier = Modifier.align(Alignment.TopStart),
                enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandVertically(),
                exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.shrinkVertically()
            ) {
                top.yukonga.miuix.kmp.basic.TextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp, end = 16.dp,
                            top = padding.calculateTopPadding() + 4.dp, bottom = 8.dp
                        ),
                    label = stringResource(R.string.search_comics),
                    useLabelAsPlaceholder = true,
                    singleLine = true,
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clearQuery() }) {
                                SymbolIcon(MiuixIcons.Symbol.Clear, "清空")
                            }
                        } else {
                            IconButton(onClick = {
                                viewModel.clearQuery()
                                onSearchVisibleChange(false)
                            }) {
                                SymbolIcon(MiuixIcons.Symbol.Close1, stringResource(R.string.cancel))
                            }
                        }
                    }
                )
            }
        }
    }


}

internal fun handleComicClick(
    row: ComicRow,
    onOpenReader: (Long) -> Unit,
    viewModel: LibraryViewModel
) {
    when (row.cache?.state) {
        CacheState.READY -> onOpenReader(row.comic.id)
        else -> viewModel.startLoading(row.comic.id, row.comic.title)
    }
}

@Composable
fun LoadingDialog(
    progress: LoadingProgress,
    onDismiss: () -> Unit,
    onCancel: () -> Unit = {}
) {
    val stateText = when (progress.state) {
        CacheState.PENDING -> stringResource(R.string.loading_title_pending)
        CacheState.DOWNLOADING, CacheState.EXTRACTING -> stringResource(R.string.loading_title_loading)
        CacheState.DOWNLOADED -> stringResource(R.string.loading_title_extracting)
        CacheState.READY -> stringResource(R.string.loading_title_done)
        CacheState.FAILED -> stringResource(R.string.loading_title_failed)
    }
    val showProgress = progress.totalBytes > 0 && progress.state != CacheState.FAILED && progress.state != CacheState.READY
    val progressValue = if (showProgress) progress.downloadedBytes.toFloat() / progress.totalBytes.toFloat() else 0f

    WindowDialog(
        show = true,
        title = progress.title,
        summary = stateText,
        onDismissRequest = {
            if (progress.state == CacheState.FAILED) onDismiss()
        }
    ) {
        Column {
            if (showProgress) {
                LinearProgressIndicator(
                    progress = { progressValue },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${FormatUtils.formatBytes(progress.downloadedBytes)} / ${FormatUtils.formatBytes(progress.totalBytes)}",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
            if (progress.state == CacheState.FAILED && progress.error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    progress.error!!,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.error
                )
            }
            Spacer(Modifier.height(12.dp))
            val actions = buildList {
                if (progress.state in listOf(
                        CacheState.DOWNLOADING, CacheState.EXTRACTING,
                        CacheState.PENDING, CacheState.DOWNLOADED
                    )
                ) {
                    add(
                        DialogAction(
                            text = stringResource(R.string.cancel_loading),
                            role = GlassDialogButtonRole.Destructive,
                            onClick = {
                                onCancel()
                                onDismiss()
                            }
                        )
                    )
                }
                add(
                    DialogAction(
                        text = stringResource(
                            if (progress.state == CacheState.FAILED || progress.state == CacheState.READY)
                                R.string.close else R.string.background_loading
                        ),
                        onClick = onDismiss
                    )
                )
            }
            DialogActionRow(*actions.toTypedArray())
        }
    }
}

@Composable
private fun EmptyLibrary() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SymbolIcon(
                MiuixIcons.Symbol.Book,
                null,
                modifier = Modifier.size(64.dp),
                tint = MiuixTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.empty_library), style = MiuixTheme.textStyles.title2)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.add_source_hint),
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}

@Composable
private fun gridCoverModifier(): Modifier = Modifier
    .squircleClip(
        topStart = CardDefaults.CornerRadius,
        topEnd = CardDefaults.CornerRadius,
        bottomEnd = 0.dp,
        bottomStart = 0.dp
    )
    .background(MiuixTheme.colorScheme.background)

@Composable
internal fun listCoverModifier(cornerRadius: Dp = CardDefaults.CornerRadius): Modifier = Modifier
    .shadow(elevation = 3.dp, shape = RoundedCornerShape(cornerRadius))
    .squircleClip(cornerRadius)
    .squircleBackground(MiuixTheme.colorScheme.background, cornerRadius)
    .squircleBorder(
        width = 1.dp,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.18f),
        cornerRadius = cornerRadius
    )

@Composable
internal fun ComicGridItem(
    row: ComicRow,
    showCover: Boolean,
    onClick: () -> Unit,
    onEditArtist: (() -> Unit)? = null
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
                    .then(gridCoverModifier())
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(if (showCover) row.comic.coverPath?.let { File(it) } else null)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    },
                    error = {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            SymbolIcon(
                                MiuixIcons.Symbol.Book,
                                null,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                row.cache?.let { cache ->
                    when (cache.state) {
                        CacheState.DOWNLOADING, CacheState.EXTRACTING -> {
                            Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(50))
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SymbolIcon(MiuixIcons.Symbol.CloudFill, null, tint = Color.White)
                                }
                            }
                        }
                        CacheState.PENDING -> {
                            Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(50)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SymbolIcon(MiuixIcons.Symbol.CloudFill, null, tint = MiuixTheme.colorScheme.primary)
                                }
                            }
                        }
                        else -> Unit
                    }
                }
            }
            Column(Modifier.padding(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        row.displayTitle,
                        style = MiuixTheme.textStyles.body1,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (onEditArtist != null) {
                        IconButton(onClick = onEditArtist, modifier = Modifier.size(32.dp)) {
                            SymbolIcon(
                                MiuixIcons.Symbol.Edit,
                                stringResource(R.string.edit_artist_single),
                                tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        FormatUtils.formatBytes(row.comic.sizeBytes),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    if (row.isFinished) {
                        Text(
                            stringResource(R.string.finished),
                            style = MiuixTheme.textStyles.footnote1,
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ComicListItem(
    row: ComicRow,
    showCover: Boolean,
    coverWidth: Dp,
    onClick: () -> Unit,
    onEditArtist: (() -> Unit)? = null
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(coverWidth)
                    .aspectRatio(CoverSize.COVER_ASPECT_RATIO)
                    .then(listCoverModifier())
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(if (showCover) row.comic.coverPath?.let { File(it) } else null)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            SymbolIcon(MiuixIcons.Symbol.Book, null)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    row.displayTitle,
                    style = MiuixTheme.textStyles.subtitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        FormatUtils.formatBytes(row.comic.sizeBytes),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    if (row.isFinished) {
                        Text(
                            stringResource(R.string.finished),
                            style = MiuixTheme.textStyles.footnote1,
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
                row.cache?.let { cache ->
                    when (cache.state) {
                        CacheState.DOWNLOADING, CacheState.EXTRACTING -> {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.cache_loading),
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.primary
                            )
                        }
                        CacheState.PENDING -> {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.cache_waiting),
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                        }
                        else -> Unit
                    }
                }
            }
            if (onEditArtist != null) {
                IconButton(onClick = onEditArtist) {
                    SymbolIcon(
                        MiuixIcons.Symbol.Edit,
                        stringResource(R.string.edit_artist_single),
                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
            }
        }
    }
}
