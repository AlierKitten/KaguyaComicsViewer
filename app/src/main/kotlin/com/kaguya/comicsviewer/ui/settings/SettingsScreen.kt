package com.kaguya.comicsviewer.ui.settings

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.domain.model.ReadingMode
import com.kaguya.comicsviewer.ui.components.SymbolIcon
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.util.LocaleHelper
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }
    var showClearCoversDialog by remember { mutableStateOf(false) }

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

    Scaffold(topBar = { SmallTopAppBar(title = stringResource(R.string.settings_title)) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard(title = stringResource(R.string.section_reading)) {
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
                    summary = stringResource(R.string.keep_screen_on_summary),
                    checked = state.settings.keepScreenOn,
                    onCheckedChange = viewModel::setKeepScreenOn
                )
            }

            SectionCard(title = stringResource(R.string.covers)) {
                SwitchPreference(
                    title = stringResource(R.string.show_covers),
                    summary = stringResource(R.string.show_covers_summary),
                    checked = state.settings.showCovers,
                    onCheckedChange = viewModel::setShowCovers
                )
                SwitchPreference(
                    title = stringResource(R.string.index_covers),
                    summary = stringResource(R.string.index_covers_summary),
                    checked = state.settings.indexCoverOnScan,
                    onCheckedChange = viewModel::setIndexCoverOnScan
                )
            }

            SectionCard(
                title = stringResource(R.string.section_storage),
                action = {
                    IconButton(onClick = viewModel::refreshStorage, enabled = !state.isRefreshing) {
                        if (state.isRefreshing) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        else SymbolIcon(MiuixIcons.Symbol.Refresh, stringResource(R.string.refresh))
                    }
                }
            ) {
                Text(stringResource(R.string.cache_size, state.cacheSize), style = MiuixTheme.textStyles.body1)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { showClearDialog = true },
                    enabled = !state.isClearing,
                    colors = ButtonDefaults.buttonColors(
                        color = MiuixTheme.colorScheme.errorContainer,
                        contentColor = MiuixTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isClearing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    } else {
                        SymbolIcon(MiuixIcons.Symbol.Delete, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (state.isClearing) stringResource(R.string.cleaning) else stringResource(R.string.clear_all_cache))
                }
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.covers_label) + state.coverSize, style = MiuixTheme.textStyles.body1)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { showClearCoversDialog = true },
                    enabled = !state.isClearingCovers,
                    colors = ButtonDefaults.buttonColors(
                        color = MiuixTheme.colorScheme.errorContainer,
                        contentColor = MiuixTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isClearingCovers) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    } else {
                        SymbolIcon(MiuixIcons.Symbol.Delete, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (state.isClearingCovers) stringResource(R.string.cleaning) else stringResource(R.string.clear_all_covers))
                }
            }

            SectionCard(title = stringResource(R.string.section_privacy)) {
                SwitchPreference(
                    title = stringResource(R.string.hide_task_preview),
                    summary = stringResource(R.string.hide_task_preview_summary),
                    checked = state.settings.hideFromRecents,
                    onCheckedChange = viewModel::setHideFromRecents
                )
            }

            @Suppress("ComposeLocalActivityCast")
            val activity = LocalContext.current as? ComponentActivity
            LanguageCard(
                current = state.settings.language,
                onSelect = { code ->
                    viewModel.setLanguage(code)
                    activity?.recreate()
                }
            )
        }
    }
}

@Composable
private fun LanguageCard(current: String, onSelect: (String) -> Unit) {
    val options = listOf(
        LocaleHelper.LANG_ZH_CN to "zh-CN",
        LocaleHelper.LANG_EN_US to "en-US",
        LocaleHelper.LANG_JA_JP to "ja-JP"
    )
    SectionCard(title = stringResource(R.string.section_language)) {
        Text(stringResource(R.string.language_summary), style = MiuixTheme.textStyles.footnote1)
        Spacer(Modifier.height(8.dp))
        OverlayDropdownPreference(
            title = stringResource(R.string.section_language),
            items = options.map { it.second },
            selectedIndex = options.indexOfFirst { it.first == current }.coerceAtLeast(0),
            onSelectedIndexChange = {
                val code = options[it].first
                if (code != current) onSelect(code)
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    action: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MiuixTheme.textStyles.title2, modifier = Modifier.weight(1f))
                action?.invoke()
            }
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}
