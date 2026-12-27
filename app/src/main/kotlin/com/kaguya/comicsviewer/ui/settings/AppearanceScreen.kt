package com.kaguya.comicsviewer.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.R
import kotlin.math.roundToInt
import com.kaguya.comicsviewer.data.prefs.CoverSize
import com.kaguya.comicsviewer.domain.model.ThemeMode
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.ui.components.bottomNavigationSpace
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical

@Composable
fun AppearanceScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    val systemDark = isSystemInDarkTheme()
    val themeMode = state.settings.themeMode
    val effectiveMode = when (themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) ThemeMode.DARK else ThemeMode.LIGHT
        else -> themeMode
    }
    var followSystem by remember(themeMode) { mutableStateOf(themeMode == ThemeMode.SYSTEM) }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.appearance_title),
                isContentScrolled = true,
                expandable = false,
                progressiveBlur = true,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    GlassIconButton(onClick = onBack) {
                        Icon(
                            painter = top.yukonga.miuix.kmp.symbol.rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = padding.calculateBottomPadding() + bottomNavigationSpace() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                overscrollEffect = null
            ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemeModePreviewCard(
                        label = stringResource(R.string.theme_mode_light),
                        dark = false,
                        isSelected = effectiveMode == ThemeMode.LIGHT,
                        onClick = {
                            followSystem = false
                            viewModel.setThemeMode(ThemeMode.LIGHT)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeModePreviewCard(
                        label = stringResource(R.string.theme_mode_dark),
                        dark = true,
                        isSelected = effectiveMode == ThemeMode.DARK,
                        onClick = {
                            followSystem = false
                            viewModel.setThemeMode(ThemeMode.DARK)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                AppearanceCard {
                    SwitchPreference(
                        title = stringResource(R.string.follow_system),
                        checked = followSystem,
                        onCheckedChange = { checked ->
                            followSystem = checked
                            viewModel.setThemeMode(if (checked) ThemeMode.SYSTEM else effectiveMode)
                        }
                    )
                    SwitchPreference(
                        title = stringResource(R.string.show_clean_title),
                        summary = stringResource(R.string.show_clean_title_summary),
                        checked = state.settings.showCleanTitle,
                        onCheckedChange = viewModel::setShowCleanTitle
                    )
                    SwitchPreference(
                        title = stringResource(R.string.enable_tablet_optimization),
                        checked = state.settings.enableTabletOptimization,
                        onCheckedChange = viewModel::setEnableTabletOptimization
                    )
                }
            }

            item {
                AppearanceCard {
                    val level = state.settings.coverSizeLevel
                    SliderPreference(
                        title = stringResource(R.string.cover_size),
                        value = level.toFloat(),
                        onValueChange = { viewModel.setCoverSizeLevel(it.roundToInt()) },
                        valueRange = CoverSize.MIN_LEVEL.toFloat()..CoverSize.MAX_LEVEL.toFloat(),
                        steps = CoverSize.LEVEL_COUNT - 2,
                        showKeyPoints = true,
                        keyPoints = (CoverSize.MIN_LEVEL..CoverSize.MAX_LEVEL).map { it.toFloat() },
                        valueText = "${level - CoverSize.MIN_LEVEL + 1}/${CoverSize.LEVEL_COUNT}"
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun ThemeModePreviewCard(
    label: String,
    dark: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outlineColor = if (isSelected) MiuixTheme.colorScheme.primary else Color.Transparent
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.RadioButton
            selected = isSelected
        },
        cornerRadius = 26.dp,
        insideMargin = PaddingValues(vertical = 6.dp),
        colors = CardDefaults.defaultColors(color = Color.Transparent),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(26.dp))
                .background(outlineColor)
                .padding(3.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(23.dp))
                .background(MiuixTheme.colorScheme.surfaceContainer)
                .padding(6.dp)
        ) {
            ThemeModeIllustration(dark = dark, modifier = Modifier.fillMaxWidth().height(160.dp))
        }
        Text(
            text = label,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            color = if (isSelected) MiuixTheme.colorScheme.primary
            else MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ThemeModeIllustration(
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.squircleClip(20.dp)) {
        drawRect(brush = Brush.verticalGradient(listOf(Color(0xFF406EFF), Color(0xFF55B9FA))))
        val unitX = size.width / 680f
        val unitY = size.height / 680f
        val cornerUnit = minOf(unitX, unitY)
        val panelColor = if (dark) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.2f)
        val lineColor = if (dark) Color.White.copy(alpha = 0.35f) else Color(0xFF285ABC).copy(alpha = 0.6f)
        for (top in listOf(148f, 356f)) {
            drawRoundRect(
                color = panelColor,
                topLeft = Offset(48f * unitX, top * unitY),
                size = Size(584f * unitX, 176f * unitY),
                cornerRadius = CornerRadius(44f * cornerUnit)
            )
            for ((offset, width) in listOf(52f to 460f, 100f to 312f)) {
                drawRoundRect(
                    color = lineColor,
                    topLeft = Offset(112f * unitX, (top + offset) * unitY),
                    size = Size(width * unitX, 24f * unitY),
                    cornerRadius = CornerRadius(12f * cornerUnit)
                )
            }
        }
    }
}

@Composable
private fun AppearanceCard(content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .background(MiuixTheme.colorScheme.surfaceContainer),
            content = content
        )
    }
}
