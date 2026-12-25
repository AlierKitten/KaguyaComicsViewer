package com.kaguya.comicsviewer.ui.settings

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.BuildConfig
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.domain.model.ReadingMode
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.util.LocaleHelper
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }
    var showClearCoversDialog by remember { mutableStateOf(false) }
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    if (showClearDialog) {
        WindowDialog(
            show = true,
            title = stringResource(R.string.clear_all_cache),
            summary = stringResource(R.string.clear_cache_confirm),
            onDismissRequest = { showClearDialog = false }
        ) {
            TextButton(
                text = stringResource(R.string.ok),
                colors = ButtonDefaults.textButtonColors(textColor = MiuixTheme.colorScheme.error),
                onClick = {
                    viewModel.clearAllCache()
                    showClearDialog = false
                },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                text = stringResource(R.string.cancel),
                onClick = { showClearDialog = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showClearCoversDialog) {
        WindowDialog(
            show = true,
            title = stringResource(R.string.clear_all_covers),
            summary = stringResource(R.string.clear_covers_confirm),
            onDismissRequest = { showClearCoversDialog = false }
        ) {
            TextButton(
                text = stringResource(R.string.ok),
                colors = ButtonDefaults.textButtonColors(textColor = MiuixTheme.colorScheme.error),
                onClick = {
                    viewModel.clearAllCovers()
                    showClearCoversDialog = false
                },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                text = stringResource(R.string.cancel),
                onClick = { showClearCoversDialog = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(R.string.settings_title),
                subtitle = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DemoCard {
                    val modes = listOf(
                        ReadingMode.PAGED to stringResource(R.string.mode_paged),
                        ReadingMode.CONTINUOUS to stringResource(R.string.mode_continuous),
                        ReadingMode.WEBTOON to stringResource(R.string.mode_webtoon)
                    )
                    OverlayDropdownPreference(
                        title = stringResource(R.string.default_reading_mode),
                        items = modes.map { it.second },
                        selectedIndex = modes.indexOfFirst { it.first == state.settings.readingMode }.coerceAtLeast(0),
                        onSelectedIndexChange = { viewModel.setMode(modes[it].first) }
                    )
                    SwitchPreference(
                        title = stringResource(R.string.keep_screen_on),
                        checked = state.settings.keepScreenOn,
                        onCheckedChange = viewModel::setKeepScreenOn
                    )
                }
            }

            item { SmallTitle(text = stringResource(R.string.covers)) }
            item {
                DemoCard {
                    SwitchPreference(
                        title = stringResource(R.string.show_covers),
                        checked = state.settings.showCovers,
                        onCheckedChange = viewModel::setShowCovers
                    )
                    SwitchPreference(
                        title = stringResource(R.string.index_covers),
                        checked = state.settings.indexCoverOnScan,
                        onCheckedChange = viewModel::setIndexCoverOnScan
                    )
                }
            }

            item { SmallTitle(text = stringResource(R.string.section_storage)) }
            item {
                DemoCard {
                    ArrowPreference(
                        title = stringResource(R.string.cache_size, state.cacheSize),
                        startAction = {
                            IconButton(onClick = viewModel::refreshStorage, enabled = !state.isRefreshing) {
                                if (state.isRefreshing) InfiniteProgressIndicator(modifier = Modifier.size(20.dp))
                                else Icon(
                                    painter = top.yukonga.miuix.kmp.symbol.rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                                    contentDescription = stringResource(R.string.refresh)
                                )
                            }
                        },
                        onClick = { showClearDialog = true },
                        enabled = !state.isClearing
                    )
                    ArrowPreference(
                        title = stringResource(R.string.covers_label) + state.coverSize,
                        onClick = { showClearCoversDialog = true },
                        enabled = !state.isClearingCovers
                    )
                }
            }

            item { SmallTitle(text = stringResource(R.string.section_privacy)) }
            item {
                DemoCard {
                    SwitchPreference(
                        title = stringResource(R.string.hide_task_preview),
                        checked = state.settings.hideFromRecents,
                        onCheckedChange = viewModel::setHideFromRecents
                    )
                }
            }

            item { SmallTitle(text = stringResource(R.string.section_language)) }
            item {
                val options = listOf(
                    LocaleHelper.LANG_ZH_CN to "zh-CN",
                    LocaleHelper.LANG_EN_US to "en-US",
                    LocaleHelper.LANG_JA_JP to "ja-JP"
                )
                @Suppress("ComposeLocalActivityCast")
                val activity = LocalContext.current as? ComponentActivity
                DemoCard {
                    OverlayDropdownPreference(
                        title = stringResource(R.string.section_language),
                        items = options.map { it.second },
                        selectedIndex = options.indexOfFirst { it.first == state.settings.language }.coerceAtLeast(0),
                        onSelectedIndexChange = {
                            val code = options[it].first
                            if (code != state.settings.language) {
                                viewModel.setLanguage(code)
                                activity?.recreate()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DemoCard(
    content: @Composable ColumnScope.() -> Unit
) {
    val color = MiuixTheme.colorScheme.surfaceContainer
    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .squircleSurface(color, 16.dp, 16.dp, 16.dp, 16.dp),
            content = content
        )
    }
}
