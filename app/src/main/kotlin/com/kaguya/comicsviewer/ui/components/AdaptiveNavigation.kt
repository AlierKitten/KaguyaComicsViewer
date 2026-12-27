package com.kaguya.comicsviewer.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kaguya.comicsviewer.ui.theme.FloatingNavigationBarSpace

/** 当前布局下悬浮底部导航栏需要预留的空间，平板模式下为 0。 */
val LocalBottomNavigationSpace = compositionLocalOf { FloatingNavigationBarSpace }

@Composable
fun bottomNavigationSpace(): Dp = LocalBottomNavigationSpace.current

/** 折叠态胶囊占据顶栏中央时，标题的绘制透明度；0 为隐藏，1 为显示。 */
val LocalTabletTitleAlpha = compositionLocalOf<() -> Float> { { 1f } }

/** 折叠态胶囊在顶栏中的起始位置，供 GlassTopAppBar 限制标题宽度避免重叠。 */
val LocalTabletCenterObstructionStart = compositionLocalOf<Dp> { Dp.Unspecified }

/** 与 Miuix 示例一致的宽屏判定：宽度 >= 840dp，或宽度 >= 600dp 且为横向比例。 */
@Composable
fun shouldUseTabletNavigation(): Boolean {
    val size = LocalWindowInfo.current.containerSize
    if (size.width <= 0) return false
    return with(LocalDensity.current) {
        val widthDp = size.width.toDp()
        val heightDp = size.height.toDp()
        widthDp >= 840.dp || (widthDp >= 600.dp && heightDp / widthDp < 1.2f)
    }
}

/** 超宽屏时自动展开玻璃侧边栏。 */
@Composable
fun shouldExpandTabletRail(): Boolean {
    val size = LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) { size.width.toDp() >= 1200.dp }
}
