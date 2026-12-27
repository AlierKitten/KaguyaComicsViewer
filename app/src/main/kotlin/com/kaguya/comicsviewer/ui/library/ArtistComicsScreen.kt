package com.kaguya.comicsviewer.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.data.prefs.CoverSize
import com.kaguya.comicsviewer.ui.components.LocalTabletCenterObstructionStart
import com.kaguya.comicsviewer.ui.components.LocalTabletTitleAlpha
import com.kaguya.comicsviewer.ui.components.SymbolIcon
import com.kaguya.comicsviewer.ui.components.SymbolIcon
import com.kaguya.comicsviewer.ui.components.bottomNavigationSpace
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Book
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun ArtistComicsScreen(
    artist: String,
    onBack: () -> Unit,
    onOpenReader: (Long) -> Unit,
    viewModel: LibraryViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    val comics = remember(state.artistGroups, artist) {
        state.artistGroups.firstOrNull { it.artist == artist }?.comics ?: emptyList()
    }
    var editingGroup by remember { mutableStateOf(false) }
    var editingComicId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = artist,
                progressiveBlur = true,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                titleAlpha = LocalTabletTitleAlpha.current,
                centerObstructionStart = LocalTabletCenterObstructionStart.current,
                actions = {
                    if (comics.isNotEmpty()) {
                        GlassIconButton(onClick = { editingGroup = true }) {
                            SymbolIcon(
                                MiuixIcons.Symbol.Edit,
                                stringResource(R.string.edit_artist_all)
                            )
                        }
                    }
                },
                navigationIcon = {
                    GlassIconButton(onClick = onBack) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface)
        ) {
            if (comics.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SymbolIcon(
                            MiuixIcons.Symbol.Book,
                            null,
                            modifier = Modifier.size(64.dp),
                            tint = MiuixTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            stringResource(R.string.empty_artist_comics),
                            style = MiuixTheme.textStyles.title2
                        )
                    }
                }
            } else {
                val topContentPadding = padding.calculateTopPadding() + 16.dp
                val bottomContentPadding = 16.dp + bottomNavigationSpace()
                val coverMinWidth = CoverSize.gridMinWidthDp(state.coverSizeLevel).dp
                val listCoverWidth = CoverSize.listCoverWidthDp(state.coverSizeLevel).dp
                if (state.displayMode == LibraryDisplayMode.GRID) {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Adaptive(coverMinWidth),
                        contentPadding = PaddingValues(
                            start = 16.dp, top = topContentPadding,
                            end = 16.dp, bottom = bottomContentPadding
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .verticalScrollBar(gridState, topAppBarScrollBehavior = scrollBehavior)
                    ) {
                        items(comics, key = { it.comic.id }) { row ->
                            ComicGridItem(
                                row,
                                showCover = state.showCovers,
                                onClick = { handleComicClick(row, onOpenReader, viewModel) },
                                onEditArtist = { editingComicId = row.comic.id }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 16.dp, top = topContentPadding,
                            end = 16.dp, bottom = bottomContentPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .verticalScrollBar(listState, topAppBarScrollBehavior = scrollBehavior)
                    ) {
                        items(comics, key = { it.comic.id }) { row ->
                            ComicListItem(
                                row,
                                showCover = state.showCovers,
                                coverWidth = listCoverWidth,
                                onClick = { handleComicClick(row, onOpenReader, viewModel) },
                                onEditArtist = { editingComicId = row.comic.id }
                            )
                        }
                    }
                }
            }
        }
    }

    if (editingGroup) {
        ArtistEditDialog(
            title = stringResource(R.string.edit_artist_all),
            summary = stringResource(R.string.edit_artist_all_summary, artist, comics.size),
            currentArtist = artist,
            onDismiss = { editingGroup = false },
            onConfirm = { newArtist ->
                viewModel.updateArtist(comics.map { it.comic.id }, newArtist)
                editingGroup = false
                if (newArtist != artist) onBack()
            }
        )
    }
    editingComicId?.let { comicId ->
        val editingComic = comics.firstOrNull { it.comic.id == comicId }?.comic
        val current = editingComic?.artist ?: artist
        ArtistEditDialog(
            title = stringResource(R.string.edit_artist_single),
            summary = stringResource(R.string.edit_artist_single_summary),
            currentArtist = current,
            initialInput = editingComic?.title,
            onDismiss = { editingComicId = null },
            onConfirm = { newArtist ->
                viewModel.updateArtist(listOf(comicId), newArtist)
                editingComicId = null
            }
        )
    }
}
