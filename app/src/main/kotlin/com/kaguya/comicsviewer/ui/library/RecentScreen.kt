package com.kaguya.comicsviewer.ui.library

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.domain.model.CacheState
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.components.SymbolIcon
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.ui.components.LocalTabletCenterObstructionStart
import com.kaguya.comicsviewer.ui.components.LocalTabletTitleAlpha
import com.kaguya.comicsviewer.ui.components.bottomNavigationSpace
import com.kaguya.comicsviewer.util.ToastEvent
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Book
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import java.io.File

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun RecentScreen(
    onOpenReader: (Long) -> Unit,
    scrollToTopSignal: Long = 0L,
    clearHistorySignal: Long = 0L,
    tabletAction: (@Composable () -> Unit)? = null,
    viewModel: LibraryViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    var deleteTarget by remember { mutableStateOf<ComicRow?>(null) }

    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal > 0) scope.launch { listState.scrollToItem(0) }
    }

    LaunchedEffect(clearHistorySignal) {
        if (clearHistorySignal > 0) viewModel.clearProgress()
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event: ToastEvent ->
            Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
        }
    }

    deleteTarget?.let { target ->
        WindowDialog(
            show = true,
            title = stringResource(R.string.clear_history),
            summary = stringResource(R.string.clear_history_item_confirm, target.comic.title),
            onDismissRequest = { deleteTarget = null }
        ) {
            DialogActionRow(
                DialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = { deleteTarget = null }
                ),
                DialogAction(
                    text = stringResource(R.string.delete),
                    role = GlassDialogButtonRole.Destructive,
                    onClick = {
                        viewModel.clearProgress(target.comic.id)
                        deleteTarget = null
                    }
                )
            )
        }
    }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.tab_recent),
                progressiveBlur = true,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                titleAlpha = LocalTabletTitleAlpha.current,
                centerObstructionStart = LocalTabletCenterObstructionStart.current,
                actions = { tabletAction?.invoke() }
            )
        }
    ) { padding ->
        if (state.recent.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(MiuixTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SymbolIcon(
                        MiuixIcons.Symbol.Book,
                        null,
                        modifier = Modifier.size(64.dp),
                        tint = MiuixTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.empty_recent), style = MiuixTheme.textStyles.title2)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.empty_recent_hint),
                        style = MiuixTheme.textStyles.body1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
            }
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(MiuixTheme.colorScheme.surface)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                        .verticalScrollBar(listState, topAppBarScrollBehavior = scrollBehavior),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = padding.calculateTopPadding() + 16.dp,
                        end = 16.dp,
                        bottom = 16.dp + bottomNavigationSpace()
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.recent, key = { it.comic.id }) { row ->
                        RecentListItem(
                            row, showCover = state.showCovers,
                            onClick = {
                                when (row.cache?.state) {
                                    CacheState.READY -> onOpenReader(row.comic.id)
                                    else -> viewModel.startLoading(row.comic.id, row.comic.title)
                                }
                            },
                            onCancel = { viewModel.cancelLoading(row.comic.id) },
                            onClear = { deleteTarget = row }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentListItem(
    row: ComicRow,
    showCover: Boolean,
    onClick: () -> Unit,
    onCancel: () -> Unit,
    onClear: () -> Unit
) {
    val isLoading = row.cache?.state in listOf(
        CacheState.PENDING, CacheState.DOWNLOADING, CacheState.DOWNLOADED, CacheState.EXTRACTING
    )

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = 100.dp)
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
                if (row.isFinished) {
                    Text(
                        stringResource(R.string.finished),
                        style = MiuixTheme.textStyles.footnote1,
                        color = Color(0xFF4CAF50)
                    )
                } else {
                    Text(
                        stringResource(R.string.read_progress, row.progress + 1, row.comic.pageCount.takeIf { it > 0 } ?: "?"),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }

                if (row.progress > 0 || row.isFinished) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (row.isFinished) 1f
                            else (row.progress.toFloat() / (row.comic.pageCount.takeIf { it > 0 } ?: 1))
                                .coerceIn(0f, 1f)
                        },
                        modifier = Modifier.fillMaxWidth().height(4.dp)
                    )
                }

                row.cache?.let { cache ->
                    Spacer(Modifier.height(4.dp))
                    when (cache.state) {
                        CacheState.READY -> Text(
                            stringResource(R.string.state_ready),
                            style = MiuixTheme.textStyles.footnote1,
                            color = Color(0xFF4CAF50)
                        )
                        CacheState.DOWNLOADING -> Text(
                            stringResource(R.string.state_downloading, if (cache.totalBytes > 0) "${((cache.downloadedBytes * 100) / cache.totalBytes).toInt()}%" else "..."),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.primary
                        )
                        CacheState.EXTRACTING -> Text(
                            stringResource(R.string.state_extracting),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.primary
                        )
                        CacheState.DOWNLOADED -> Text(
                            stringResource(R.string.state_downloaded),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.primary
                        )
                        CacheState.PENDING -> Text(
                            stringResource(R.string.state_pending),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                        CacheState.FAILED -> Text(
                            stringResource(R.string.state_failed),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.error
                        )
                    }
                    if (cache.state == CacheState.DOWNLOADING && cache.totalBytes > 0) {
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (cache.downloadedBytes.toFloat() / cache.totalBytes.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(4.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onClear) {
                SymbolIcon(
                    MiuixIcons.Symbol.Delete,
                    stringResource(R.string.clear_history),
                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
            if (isLoading) {
                IconButton(onClick = onCancel) {
                    SymbolIcon(
                        MiuixIcons.Symbol.Close1,
                        stringResource(R.string.cancel_loading),
                        tint = MiuixTheme.colorScheme.error
                    )
                }
            } else {
                SymbolIcon(
                    MiuixIcons.Symbol.Play,
                    null,
                    modifier = Modifier.size(24.dp),
                    tint = MiuixTheme.colorScheme.primary
                )
            }
        }
    }
}
