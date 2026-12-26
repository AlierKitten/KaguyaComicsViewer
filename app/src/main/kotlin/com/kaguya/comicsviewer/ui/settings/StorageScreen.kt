package com.kaguya.comicsviewer.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.animateFloatAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.ui.theme.FloatingNavigationBarSpace
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun StorageScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = kaguyaHiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    var showClearDialog by remember { mutableStateOf(false) }
    var showClearCoversDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        WindowDialog(
            show = true,
            title = stringResource(R.string.clear_all_cache),
            summary = stringResource(R.string.clear_cache_confirm),
            onDismissRequest = { showClearDialog = false }
        ) {
            DialogActionRow(
                DialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = { showClearDialog = false }
                ),
                DialogAction(
                    text = stringResource(R.string.ok),
                    role = GlassDialogButtonRole.Destructive,
                    onClick = {
                        viewModel.clearAllCache()
                        showClearDialog = false
                    }
                )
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
            DialogActionRow(
                DialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = { showClearCoversDialog = false }
                ),
                DialogAction(
                    text = stringResource(R.string.ok),
                    role = GlassDialogButtonRole.Destructive,
                    onClick = {
                        viewModel.clearAllCovers()
                        showClearCoversDialog = false
                    }
                )
            )
        }
    }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.section_storage),
                expandable = false,
                progressiveBlur = true,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    GlassIconButton(onClick = onBack) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    GlassIconButton(onClick = viewModel::refreshStorage) {
                        if (state.isRefreshing) {
                            InfiniteProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                                contentDescription = stringResource(R.string.refresh)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .layerBackdrop(backdrop),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 24.dp,
                bottom = padding.calculateBottomPadding() + FloatingNavigationBarSpace + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val darkSurface = MiuixTheme.colorScheme.surface.luminance() < 0.5f
                val items = listOf(
                    StorageSlice(
                        id = "cache",
                        label = stringResource(R.string.storage_cache),
                        valueText = state.cacheSize,
                        weight = state.cacheBytes,
                        color = StorageColors.Cache
                    ),
                    StorageSlice(
                        id = "covers",
                        label = stringResource(R.string.storage_covers),
                        valueText = state.coverSize,
                        weight = state.coverBytes,
                        color = StorageColors.Covers
                    ),
                    StorageSlice(
                        id = "free",
                        label = stringResource(R.string.storage_free),
                        valueText = state.freeSpace,
                        weight = state.freeBytes,
                        color = if (darkSurface) StorageColors.DarkOther else StorageColors.Other
                    )
                )
                CylinderStatistics(items = items, modifier = Modifier.fillMaxWidth())
            }

            item { SmallTitle(text = stringResource(R.string.section_storage)) }
            item {
                StorageCard {
                    ArrowPreference(
                        title = stringResource(R.string.clear_all_cache),
                        summary = stringResource(R.string.cache_size, state.cacheSize),
                        onClick = { showClearDialog = true },
                        enabled = !state.isClearing
                    )
                    ArrowPreference(
                        title = stringResource(R.string.clear_all_covers),
                        summary = stringResource(R.string.covers_label) + state.coverSize,
                        onClick = { showClearCoversDialog = true },
                        enabled = !state.isClearingCovers
                    )
                }
            }
        }
    }
}

@Composable
private fun StorageCard(content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .squircleSurface(MiuixTheme.colorScheme.surfaceContainer, 16.dp, 16.dp, 16.dp, 16.dp),
            content = content
        )
    }
}

private object StorageColors {
    val Cache = Color(0xFFFCD231)
    val Covers = Color(0xFF3193FB)
    val Other = Color(0xFFF9DA2BC)
    val DarkOther = Color(0xFF666F8E)
}

private data class StorageSlice(
    val id: String,
    val label: String,
    val valueText: String,
    val weight: Long,
    val color: Color,
)

private data class CylinderSegment(
    val index: Int,
    val top: Float,
    val bottom: Float,
) {
    val centerY: Float get() = (top + bottom) / 2f
}

private data class CylinderGeometry(
    val left: Float,
    val right: Float,
    val width: Float,
    val segments: List<CylinderSegment>,
) {
    val ellipseHeight: Float get() = width * ELLIPSE_HEIGHT_RATIO

    fun segmentIndexAt(y: Float): Int? = segments.firstOrNull { y in it.top..it.bottom }?.index

    fun bodyPath(segment: CylinderSegment): Path {
        val bodyTop = segment.top
        val curveDepth = width * ELLIPSE_HEIGHT_RATIO / 2f
        val centerX = (left + right) / 2f
        val radiusX = width / 2f
        return Path().apply {
            moveTo(left, bodyTop)
            lineTo(left, segment.bottom)
            cubicTo(
                left, segment.bottom + ELLIPSE_CONTROL_POINT * curveDepth,
                centerX - ELLIPSE_CONTROL_POINT * radiusX, segment.bottom + curveDepth,
                centerX, segment.bottom + curveDepth,
            )
            cubicTo(
                centerX + ELLIPSE_CONTROL_POINT * radiusX, segment.bottom + curveDepth,
                right, segment.bottom + ELLIPSE_CONTROL_POINT * curveDepth,
                right, segment.bottom,
            )
            lineTo(right, bodyTop)
            cubicTo(
                right, bodyTop + ELLIPSE_CONTROL_POINT * curveDepth,
                centerX + ELLIPSE_CONTROL_POINT * radiusX, bodyTop + curveDepth,
                centerX, bodyTop + curveDepth,
            )
            cubicTo(
                centerX - ELLIPSE_CONTROL_POINT * radiusX, bodyTop + curveDepth,
                left, bodyTop + ELLIPSE_CONTROL_POINT * curveDepth,
                left, bodyTop,
            )
            close()
        }
    }
}

private const val ELLIPSE_CONTROL_POINT = 0.5522847498f
private const val ELLIPSE_HEIGHT_RATIO = 0.19f
private const val MIN_SEGMENT_HEIGHT_TO_WIDTH_RATIO = 0.05f
private val CylinderChartHeight = 480.dp
private val CylinderLeft = 36.dp
private val CylinderWidth = 112.dp
private val LegendGap = 44.dp
private val LegendWidth = 170.dp
private val LegendTop = 40.dp
private val LegendRowHeight = 84.dp

@Composable
private fun CylinderStatistics(
    items: List<StorageSlice>,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by remember(items) { mutableIntStateOf(-1) }
    val itemAlphas = items.mapIndexed { index, _ ->
        val target = when {
            selectedIndex < 0 || selectedIndex == index -> 1f
            else -> 0.16f
        }
        animateFloatAsState(targetValue = target, label = "storageSliceAlpha").value
    }
    val legendAlphas = items.mapIndexed { index, _ ->
        val target = when {
            selectedIndex < 0 || selectedIndex == index -> 1f
            else -> 0.38f
        }
        animateFloatAsState(targetValue = target, label = "storageLegendAlpha").value
    }
    val density = LocalDensity.current
    val geometry by derivedStateOf {
        val heightPx = with(density) { CylinderChartHeight.toPx() }
        val widthPx = with(density) { CylinderWidth.toPx() }
        val leftPx = with(density) { CylinderLeft.toPx() }
        calculateCylinderGeometry(items, leftPx, widthPx, heightPx)
    }

    val legendLeftPx = with(density) { (geometry.right + LegendGap.toPx()).roundToInt() }
    val legendDotOffsetPx = with(density) { (10.dp + 4.dp).toPx() }
    val legendTopPx = with(density) { LegendTop.toPx() }
    val rowHeightPx = with(density) { LegendRowHeight.toPx() }
    val legendCenterY = { index: Int -> legendTopPx + index * rowHeightPx + rowHeightPx / 2f }

    Box(modifier = modifier.height(CylinderChartHeight)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(geometry) {
                    detectTapGestures { offset ->
                        val hit = geometry.segmentIndexAt(offset.y)
                            ?.takeIf { offset.x in geometry.left..geometry.right }
                        selectedIndex = if (hit != null && hit == selectedIndex) -1 else (hit ?: -1)
                    }
                }
                .semantics { contentDescription = "存储占用统计" }
        ) {
            if (geometry.segments.isEmpty()) return@Canvas
            val bodyGradients = items.map { slice ->
                cylinderGradient(slice.color, geometry.left, geometry.right)
            }
            val capColor = items.first().color
            val capGradient = Brush.horizontalGradient(
                colors = listOf(
                    capColor.copy(alpha = 0.96f),
                    capColor,
                    capColor.copy(alpha = 0.86f),
                ),
                startX = geometry.left,
                endX = geometry.right,
            )

            for (index in geometry.segments.indices.reversed()) {
                val segment = geometry.segments[index]
                val alpha = itemAlphas.getOrNull(index) ?: 1f
                drawPath(
                    path = geometry.bodyPath(segment),
                    brush = bodyGradients[index],
                    alpha = alpha,
                )
                if (index == 0) {
                    drawOval(
                        brush = capGradient,
                        topLeft = Offset(geometry.left, segment.top - geometry.ellipseHeight / 2f),
                        size = Size(geometry.width, geometry.ellipseHeight),
                        alpha = alpha,
                    )
                }
            }

            // 选中分段时，从柱子边缘绘制折线连到对应固定位置的图例色点
            val selected = geometry.segments.getOrNull(selectedIndex)
            if (selected != null) {
                val lineColor = items[selectedIndex].color
                val start = Offset(geometry.right, selected.centerY)
                val elbowX = geometry.right + 14.dp.toPx()
                val end = Offset(legendLeftPx + legendDotOffsetPx, legendCenterY(selectedIndex))
                val elbow = Offset(elbowX, end.y)
                val strokeWidth = 1.5.dp.toPx()
                drawLine(lineColor, start, Offset(elbowX, start.y), strokeWidth = strokeWidth)
                drawLine(lineColor, Offset(elbowX, start.y), elbow, strokeWidth = strokeWidth)
                drawLine(lineColor, elbow, end, strokeWidth = strokeWidth)
            }
        }

        items.forEachIndexed { index, item ->
            val rowTop = (legendTopPx + index * rowHeightPx).roundToInt()
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(x = legendLeftPx, y = rowTop) }
                    .width(with(density) { LegendWidth.toPx().toDp() })
                    .height(LegendRowHeight)
                    .then(
                        if (selectedIndex == index) {
                            Modifier.background(
                                MiuixTheme.colorScheme.surfaceContainer,
                                RoundedCornerShape(12.dp)
                            )
                        } else Modifier
                    )
                    .graphicsLayer { alpha = legendAlphas.getOrNull(index) ?: 1f }
                    .padding(horizontal = 10.dp)
                    .clickable {
                        selectedIndex = if (selectedIndex == index) -1 else index
                    }
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${item.label}, ${item.valueText}"
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(item.color, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = item.label,
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.valueText,
                            style = MiuixTheme.textStyles.body1,
                            fontWeight = FontWeight.Medium,
                            color = MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private fun calculateCylinderGeometry(
    items: List<StorageSlice>,
    left: Float,
    cylinderWidth: Float,
    height: Float,
): CylinderGeometry {
    if (items.isEmpty() || cylinderWidth <= 0f || height <= 0f) {
        return CylinderGeometry(0f, 0f, 0f, emptyList())
    }
    val width = min(cylinderWidth, height)
    val cylinderBodyHeight = (height - width * ELLIPSE_HEIGHT_RATIO).coerceAtLeast(items.size.toFloat())
    val top = ((height - cylinderBodyHeight) / 2f).coerceAtLeast(0f)
    val bottom = (top + cylinderBodyHeight).coerceAtMost(height)
    val availableHeight = (bottom - top).coerceAtLeast(items.size.toFloat())
    val minSegmentHeight = min(width * MIN_SEGMENT_HEIGHT_TO_WIDTH_RATIO, availableHeight / items.size)
    val proportionalHeight = (availableHeight - minSegmentHeight * items.size).coerceAtLeast(0f)
    val totalWeight = items.sumOf { it.weight.coerceAtLeast(0L) }
    var currentTop = top
    val segments = items.mapIndexed { index, item ->
        val weight = item.weight.coerceAtLeast(0L)
        val segHeight = if (index == items.lastIndex) {
            bottom - currentTop
        } else {
            minSegmentHeight + proportionalHeight * (
                if (totalWeight > 0L) weight.toFloat() / totalWeight else 1f / items.size
                )
        }
        val segment = CylinderSegment(
            index = index,
            top = currentTop,
            bottom = (currentTop + segHeight).coerceAtMost(bottom),
        )
        currentTop = segment.bottom
        segment
    }
    return CylinderGeometry(left, left + width, width, segments)
}

private fun cylinderGradient(
    color: Color,
    left: Float,
    right: Float,
): Brush {
    val lighten = 0.04f
    val darken = 0.05f
    return Brush.horizontalGradient(
        colors = listOf(
            lerpColor(color, Color.White, lighten),
            lerpColor(color, Color.White, lighten * 0.55f),
            color,
            lerpColor(color, Color.Black, darken * 0.45f),
            lerpColor(color, Color.Black, darken),
        ),
        startX = left,
        endX = right,
    )
}

private fun lerpColor(a: Color, b: Color, fraction: Float): Color = Color(
    red = a.red + (b.red - a.red) * fraction,
    green = a.green + (b.green - a.green) * fraction,
    blue = a.blue + (b.blue - a.blue) * fraction,
    alpha = a.alpha,
)

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue
