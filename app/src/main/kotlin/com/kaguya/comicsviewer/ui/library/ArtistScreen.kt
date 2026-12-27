package com.kaguya.comicsviewer.ui.library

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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.ui.components.LocalTabletCenterObstructionStart
import com.kaguya.comicsviewer.ui.components.LocalTabletTitleAlpha
import com.kaguya.comicsviewer.ui.components.SymbolIcon
import com.kaguya.comicsviewer.ui.components.bottomNavigationSpace
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Clear
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Profile
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun ArtistScreen(
    onOpenArtist: (String) -> Unit,
    scrollToTopSignal: Long = 0L,
    viewModel: LibraryViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    var search by remember { mutableStateOf("") }

    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal > 0) scope.launch { listState.scrollToItem(0) }
    }

    val groups = remember(state.artistGroups, search) {
        val keyword = search.trim()
        if (keyword.isEmpty()) {
            state.artistGroups
        } else {
            state.artistGroups.filter { it.artist.contains(keyword, ignoreCase = true) }
        }
    }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.tab_artist),
                progressiveBlur = true,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                titleAlpha = LocalTabletTitleAlpha.current,
                centerObstructionStart = LocalTabletCenterObstructionStart.current
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface)
        ) {
            Column(Modifier.fillMaxSize()) {
                TextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp, end = 16.dp,
                            top = padding.calculateTopPadding() + 8.dp, bottom = 8.dp
                        ),
                    label = stringResource(R.string.artist_search),
                    useLabelAsPlaceholder = true,
                    singleLine = true,
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { search = "" }) {
                                SymbolIcon(MiuixIcons.Symbol.Clear, stringResource(R.string.clear))
                            }
                        }
                    }
                )
                if (groups.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SymbolIcon(
                                MiuixIcons.Symbol.Profile,
                                null,
                                modifier = Modifier.size(64.dp),
                                tint = MiuixTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                stringResource(R.string.empty_artist),
                                style = MiuixTheme.textStyles.title2
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .verticalScrollBar(listState, topAppBarScrollBehavior = scrollBehavior),
                        contentPadding = PaddingValues(
                            start = 16.dp, top = 8.dp,
                            end = 16.dp, bottom = 16.dp + bottomNavigationSpace()
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(groups, key = { it.artist }) { group ->
                            Card(
                                onClick = { onOpenArtist(group.artist) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        group.artist,
                                        style = MiuixTheme.textStyles.subtitle,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        stringResource(R.string.artist_comics_count, group.comics.size),
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    SymbolIcon(
                                        MiuixIcons.Symbol.ChevronForward,
                                        null,
                                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
