package com.kaguya.comicsviewer.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme

val CollapsibleSearchBarHeight: Dp = 64.dp

class CollapsibleSearchState internal constructor(
    val scrollBehavior: ScrollBehavior,
    private val searchHeightPx: Float,
) {
    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        private fun canCollapseTopBar(): Boolean =
            -scrollBehavior.state.contentOffset >= searchHeightPx

        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val canExpandTopBar = available.y > 0f && scrollBehavior.state.heightOffset < 0f
            if (!canCollapseTopBar() && !canExpandTopBar) return Offset.Zero
            return scrollBehavior.nestedScrollConnection.onPreScroll(available, source)
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            if (canCollapseTopBar() || scrollBehavior.state.heightOffset < 0f) {
                return scrollBehavior.nestedScrollConnection.onPostScroll(consumed, available, source)
            }
            scrollBehavior.state.contentOffset += consumed.y
            return Offset.Zero
        }

        override suspend fun onPreFling(available: Velocity): Velocity =
            if (canCollapseTopBar()) {
                scrollBehavior.nestedScrollConnection.onPreFling(available)
            } else {
                Velocity.Zero
            }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
            if (canCollapseTopBar()) {
                scrollBehavior.nestedScrollConnection.onPostFling(consumed, available)
            } else {
                Velocity.Zero
            }
    }

    val isContentScrolled: State<Boolean> = derivedStateOf {
        -scrollBehavior.state.contentOffset >= searchHeightPx ||
            scrollBehavior.state.overscrollOffset < -1f
    }

    fun collapseProgress(): Float =
        (-scrollBehavior.state.contentOffset / searchHeightPx).coerceIn(0f, 1f)
}

@Composable
fun rememberCollapsibleSearchState(
    scrollBehavior: ScrollBehavior,
    searchBarHeight: Dp = CollapsibleSearchBarHeight
): CollapsibleSearchState {
    val searchHeightPx = with(LocalDensity.current) { searchBarHeight.toPx() }
    return remember(scrollBehavior, searchHeightPx) {
        CollapsibleSearchState(scrollBehavior, searchHeightPx)
    }
}

@Composable
fun CollapsibleSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    collapseProgress: () -> Float,
    modifier: Modifier = Modifier,
    trailingIcon: @Composable () -> Unit = {}
) {
    Box(
        modifier = modifier
            .height(CollapsibleSearchBarHeight)
            .graphicsLayer { alpha = (1f - collapseProgress()).coerceIn(0f, 1f) }
            .clipToBounds()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val visible = (1f - collapseProgress()).coerceIn(0f, 1f)
                val compressedHeight = (placeable.height * visible).roundToInt()
                layout(placeable.width, compressedHeight) {
                    placeable.placeRelative(0, -((placeable.height - compressedHeight) / 2f).roundToInt())
                }
            }
    ) {
        Box(Modifier.graphicsLayer { alpha = (1f - collapseProgress()).coerceIn(0f, 1f) }) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                label = label,
                useLabelAsPlaceholder = true,
                singleLine = true,
                leadingIcon = {
                    SymbolIcon(
                        MiuixIcons.Symbol.Search,
                        null,
                        modifier = Modifier
                            .padding(start = 16.dp, end = 8.dp)
                            .size(20.dp),
                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                },
                trailingIcon = trailingIcon
            )
        }
    }
}
