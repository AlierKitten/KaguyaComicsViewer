package com.kaguya.comicsviewer.ui.settings

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.domain.model.DefaultLaunchPage
import com.kaguya.comicsviewer.domain.model.ReadingMode
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.ui.components.LocalTabletCenterObstructionStart
import com.kaguya.comicsviewer.ui.components.LocalTabletTitleAlpha
import com.kaguya.comicsviewer.ui.components.bottomNavigationSpace
import com.kaguya.comicsviewer.util.AppVersion
import com.kaguya.comicsviewer.util.LocaleHelper
import com.kaguya.comicsviewer.util.UpdateChecker
import com.kaguya.comicsviewer.util.openUrl
import kotlinx.coroutines.flow.collectLatest
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
fun SettingsScreen(
    onOpenStorage: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenSources: () -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: SettingsViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsStateWithLifecycle()
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    val context = LocalContext.current
    val versionName = AppVersion.displayVersion(context)
    var newVersionTag by remember { mutableStateOf<String?>(null) }

    fun openExternalUrl(url: String) {
        if (!context.openUrl(url)) {
            Toast.makeText(context, R.string.open_browser_failed, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(context) {
        viewModel.toastEvents.collectLatest { resId ->
            Toast.makeText(context, resId, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.newVersion.collectLatest { tag -> newVersionTag = tag }
    }

    val availableTag = newVersionTag
    if (availableTag != null) {
        WindowDialog(
            show = true,
            title = stringResource(R.string.update_available_title),
            summary = stringResource(
                R.string.update_available_message,
                availableTag,
                versionName
            ),
            onDismissRequest = { newVersionTag = null }
        ) {
            DialogActionRow(
                DialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = { newVersionTag = null }
                ),
                DialogAction(
                    text = stringResource(R.string.update_view),
                    role = GlassDialogButtonRole.Primary,
                    onClick = {
                        openExternalUrl(UpdateChecker.TAGS_URL)
                        newVersionTag = null
                    }
                )
            )
        }
    }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.settings_title),
                progressiveBlur = true,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                titleAlpha = LocalTabletTitleAlpha.current,
                centerObstructionStart = LocalTabletCenterObstructionStart.current
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .layerBackdrop(backdrop),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + bottomNavigationSpace()
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SmallTitle(text = stringResource(R.string.section_personalization)) }
            item {
                val options = listOf(
                    LocaleHelper.LANG_ZH_CN to "zh-CN",
                    LocaleHelper.LANG_EN_US to "en-US",
                    LocaleHelper.LANG_JA_JP to "ja-JP"
                )
                val activity = LocalActivity.current as? ComponentActivity
                SettingsCard {
                    ArrowPreference(
                        title = stringResource(R.string.appearance_title),
                        onClick = onOpenAppearance
                    )
                    val launchPages = listOf(
                        DefaultLaunchPage.LIBRARY to stringResource(R.string.tab_library),
                        DefaultLaunchPage.RECENT to stringResource(R.string.tab_recent),
                        DefaultLaunchPage.ARTIST to stringResource(R.string.tab_artist)
                    )
                    OverlayDropdownPreference(
                        title = stringResource(R.string.default_launch_page),
                        items = launchPages.map { it.second },
                        selectedIndex = launchPages.indexOfFirst { it.first == state.settings.defaultLaunchPage }
                            .coerceAtLeast(0),
                        onSelectedIndexChange = { viewModel.setDefaultLaunchPage(launchPages[it].first) }
                    )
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
                    SwitchPreference(
                        title = stringResource(R.string.show_covers),
                        checked = state.settings.showCovers,
                        onCheckedChange = viewModel::setShowCovers
                    )
                    SwitchPreference(
                        title = stringResource(R.string.hide_task_preview),
                        checked = state.settings.hideFromRecents,
                        onCheckedChange = viewModel::setHideFromRecents
                    )
                }
            }

            item { SmallTitle(text = stringResource(R.string.section_reading)) }
            item {
                SettingsCard {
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

            item { SmallTitle(text = stringResource(R.string.section_storage)) }
            item {
                SettingsCard {
                    ArrowPreference(
                        title = stringResource(R.string.sources_title),
                        onClick = onOpenSources
                    )
                    ArrowPreference(
                        title = stringResource(R.string.section_storage),
                        onClick = onOpenStorage
                    )
                }
            }

            item { SmallTitle(text = stringResource(R.string.section_other)) }
            item {
                SettingsCard {
                    ArrowPreference(
                        title = stringResource(R.string.check_update),
                        summary = if (isCheckingUpdate) {
                            stringResource(R.string.checking_update)
                        } else {
                            stringResource(R.string.current_version, versionName)
                        },
                        onClick = viewModel::checkUpdate,
                        enabled = !isCheckingUpdate
                    )
                    ArrowPreference(
                        title = stringResource(R.string.feedback),
                        onClick = { openExternalUrl(UpdateChecker.FEEDBACK_URL) }
                    )
                    ArrowPreference(
                        title = stringResource(R.string.about),
                        onClick = onOpenAbout
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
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
