package com.kaguya.comicsviewer.ui.reader

import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.domain.model.ComicPage
import com.kaguya.comicsviewer.domain.model.ReadingMode
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.components.SymbolIcon
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.SwapSmallWindows
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import java.io.File

@Composable
fun ReaderScreen(
    comicId: Long,
    onBack: () -> Unit,
    viewModel: ReaderViewModel = kaguyaHiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalActivity.current as? ComponentActivity

    LaunchedEffect(comicId) { viewModel.load(comicId) }

    DisposableEffect(state.keepScreenOn) {
        activity?.window?.let { w ->
            if (state.keepScreenOn) w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    var showOverlay by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    val readerBackground = Color.Black
    val overlayText = Color.White
    val modePagedToast = stringResource(R.string.current_mode, stringResource(R.string.mode_paged))
    val modeContinuousToast = stringResource(R.string.current_mode, stringResource(R.string.mode_continuous))
    val modeWebtoonToast = stringResource(R.string.current_mode, stringResource(R.string.mode_webtoon))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(readerBackground)
    ) {
        when {
            state.isLoading -> LoadingState()
            state.error != null -> ErrorState(
                error = state.error!!,
                onRetry = viewModel::retry,
                onBack = onBack,
                background = readerBackground,
                textColor = overlayText
            )
            state.pages.isEmpty() -> EmptyState(
                onRetry = viewModel::retry,
                onBack = onBack,
                background = readerBackground,
                textColor = overlayText
            )
            else -> {
                when (state.mode) {
                    ReadingMode.PAGED -> PagedReader(
                        state = state,
                        viewModel = viewModel,
                        onPageChange = viewModel::goTo,
                        onTap = { showOverlay = !showOverlay },
                        zoomEnabled = showOverlay
                    )
                    ReadingMode.CONTINUOUS -> VerticalPagedReader(
                        state = state,
                        viewModel = viewModel,
                        onPageChange = viewModel::goTo,
                        onTap = { showOverlay = !showOverlay },
                        zoomEnabled = showOverlay
                    )
                    ReadingMode.WEBTOON -> ContinuousReader(
                        state = state,
                        viewModel = viewModel,
                        onPageChange = viewModel::goTo,
                        onTap = { showOverlay = !showOverlay }
                    )
                }
            }
        }

        if (showOverlay && state.pages.isNotEmpty() && !state.isLoading) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        SymbolIcon(MiuixIcons.Symbol.Back, null, tint = Color.White)
                    }
                    Text(
                        state.comic?.title.orEmpty(),
                        color = Color.White,
                        style = MiuixTheme.textStyles.subtitle,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        val nextMode = when (state.mode) {
                            ReadingMode.PAGED -> ReadingMode.CONTINUOUS
                            ReadingMode.CONTINUOUS -> ReadingMode.WEBTOON
                            ReadingMode.WEBTOON -> ReadingMode.PAGED
                        }
                        viewModel.setMode(nextMode)
                        val toastText = when (nextMode) {
                            ReadingMode.PAGED -> modePagedToast
                            ReadingMode.CONTINUOUS -> modeContinuousToast
                            ReadingMode.WEBTOON -> modeWebtoonToast
                        }
                        Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
                    }) {
                        SymbolIcon(MiuixIcons.Symbol.SwapSmallWindows, null, tint = Color.White)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .navigationBarsPadding()
                    .clickable { showJumpDialog = true }
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.page_indicator_click, state.page + 1, state.pages.size),
                        color = Color.White,
                        style = MiuixTheme.textStyles.footnote1
                    )
                }
            }
        }
    }

    if (showJumpDialog) {
        JumpDialog(
            total = state.pages.size,
            current = state.page + 1,
            onDismiss = { showJumpDialog = false },
            onConfirm = { target ->
                viewModel.jumpTo(target - 1)
                showJumpDialog = false
            }
        )
    }
}

@Composable
private fun JumpDialog(
    total: Int,
    current: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var text by remember { mutableStateOf(current.toString()) }
    WindowDialog(
        show = true,
        title = stringResource(R.string.jump_title),
        summary = stringResource(R.string.jump_total, total),
        onDismissRequest = onDismiss
    ) {
        TextField(
            value = text,
            onValueChange = { text = it.filter { c -> c.isDigit() } },
            label = stringResource(R.string.jump_title),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.size(8.dp))
        DialogActionRow(
            DialogAction(
                text = stringResource(R.string.cancel),
                onClick = onDismiss
            ),
            DialogAction(
                text = stringResource(R.string.jump),
                role = GlassDialogButtonRole.Primary,
                onClick = {
                    val target = text.toIntOrNull()?.coerceIn(1, total) ?: current
                    onConfirm(target)
                }
            )
        )
    }
}

@Composable
private fun PagedReader(
    state: ReaderUiState,
    viewModel: ReaderViewModel,
    onPageChange: (Int) -> Unit,
    onTap: () -> Unit,
    zoomEnabled: Boolean
) {
    if (state.pages.isEmpty()) {
        EmptyState()
        return
    }
    val pagerState = rememberPagerState(
        initialPage = state.page.coerceIn(0, state.pages.size - 1)
    ) { state.pages.size }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { p ->
            onPageChange(p)
        }
    }
    LaunchedEffect(Unit) {
        viewModel.jumpEvent.collect { target ->
            pagerState.scrollToPage(target)
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onTap() })
            }
    ) { pageIndex ->
        PageView(state.pages[pageIndex], zoomEnabled = zoomEnabled)
    }
}

@Composable
private fun VerticalPagedReader(
    state: ReaderUiState,
    viewModel: ReaderViewModel,
    onPageChange: (Int) -> Unit,
    onTap: () -> Unit,
    zoomEnabled: Boolean
) {
    if (state.pages.isEmpty()) {
        EmptyState()
        return
    }
    val pagerState = rememberPagerState(
        initialPage = state.page.coerceIn(0, state.pages.size - 1)
    ) { state.pages.size }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { p ->
            onPageChange(p)
        }
    }
    LaunchedEffect(Unit) {
        viewModel.jumpEvent.collect { target ->
            pagerState.scrollToPage(target)
        }
    }

    VerticalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onTap() })
            }
    ) { pageIndex ->
        PageView(state.pages[pageIndex], zoomEnabled = zoomEnabled)
    }
}

@Composable
private fun ContinuousReader(
    state: ReaderUiState,
    viewModel: ReaderViewModel,
    onPageChange: (Int) -> Unit,
    onTap: () -> Unit
) {
    if (state.pages.isEmpty()) {
        EmptyState()
        return
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = state.page)
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.distinctUntilChanged().collect { p ->
            onPageChange(p)
        }
    }
    LaunchedEffect(Unit) {
        viewModel.jumpEvent.collect { target ->
            listState.scrollToItem(target)
        }
    }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onTap() })
            }
    ) {
        items(state.pages, key = { it.index }) { p ->
            PageView(p)
        }
    }
}

@Composable
private fun PageView(page: ComicPage, zoomEnabled: Boolean = false) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(zoomEnabled) {
        if (!zoomEnabled) {
            scale = 1f
            offset = Offset.Zero
        }
    }

    val model: Any = if (page.isArchive) {
        ArchiveImage(page)
    } else {
        ImageRequest.Builder(LocalContext.current)
            .data(File(page.path!!))
            .crossfade(false)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .pointerInput(zoomEnabled) {
                if (zoomEnabled) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        if (scale > 1f) {
                            offset = offset + pan
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = model,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            loading = {
                InfiniteProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = Color.White.copy(alpha = 0.5f)
                )
            },
            error = { Text(stringResource(R.string.load_failed), color = Color.White) },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
        )
    }
}

@Composable
private fun EmptyState(
    onRetry: () -> Unit = {},
    onBack: () -> Unit = {},
    background: Color = Color.Black,
    textColor: Color = Color.White
) {
    Box(Modifier.fillMaxSize().background(background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.no_pages), color = textColor)
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.no_pages_hint), color = textColor.copy(alpha = 0.6f))
            Spacer(Modifier.size(16.dp))
            Row {
                TextButton(
                    text = stringResource(R.string.back),
                    onClick = onBack,
                    colors = ButtonDefaults.textButtonColors(textColor = textColor)
                )
                Spacer(Modifier.width(12.dp))
                Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator(modifier = Modifier.size(40.dp), color = Color.White)
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.loading), color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun ErrorState(
    error: String,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    background: Color = Color.Black,
    textColor: Color = Color.White
) {
    Box(Modifier.fillMaxSize().background(background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.load_failed), color = textColor, style = MiuixTheme.textStyles.title2)
            Spacer(Modifier.size(8.dp))
            Text(error, color = textColor.copy(alpha = 0.6f), style = MiuixTheme.textStyles.body1)
            Spacer(Modifier.size(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(color = Color.White.copy(alpha = 0.15f))
                ) { Text(stringResource(R.string.back), color = textColor) }
                Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}
