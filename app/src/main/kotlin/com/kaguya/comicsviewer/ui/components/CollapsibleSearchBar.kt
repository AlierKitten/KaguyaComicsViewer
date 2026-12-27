package com.kaguya.comicsviewer.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.kaguya.comicsviewer.R
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme

val CollapsibleSearchBarHeight: Dp = 64.dp
private val SearchPillHeight: Dp = 52.dp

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
private fun SearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val colors = TextFieldDefaults.textFieldColors()
    val placeholderColor = MiuixTheme.colorScheme.onSurfaceVariantSummary
    Row(
        modifier = modifier
            .height(SearchPillHeight)
            .clip(RoundedCornerShape(50))
            .background(colors.backgroundColor)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SymbolIcon(
            MiuixIcons.Symbol.Search,
            null,
            modifier = Modifier
                .padding(start = 16.dp, end = 8.dp)
                .size(20.dp),
            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
        if (onClick == null) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MiuixTheme.textStyles.body1.copy(color = MiuixTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MiuixTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                label,
                                style = MiuixTheme.textStyles.body1,
                                color = placeholderColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        inner()
                    }
                }
            )
        } else {
            Text(
                label,
                style = MiuixTheme.textStyles.body1,
                color = placeholderColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        trailingIcon?.invoke()
    }
}

@Composable
fun CollapsibleSearchBar(
    label: String,
    collapseProgress: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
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
            SearchPill(
                query = "",
                onQueryChange = {},
                label = label,
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp)
            )
        }
    }
}

@Composable
fun IndependentSearchPage(
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    BackHandler { onDismiss() }

    val colors = TextFieldDefaults.textFieldColors()
    Box(
        modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.systemBars
                        .union(WindowInsets.captionBar)
                        .union(WindowInsets.displayCutout)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchPill(
                    query = query,
                    onQueryChange = onQueryChange,
                    label = label,
                    modifier = Modifier.weight(1f),
                    focusRequester = focusRequester,
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.35f))
                                    .clickable { onQueryChange("") },
                                contentAlignment = Alignment.Center
                            ) {
                                SymbolIcon(
                                    MiuixIcons.Symbol.Close1,
                                    stringResource(R.string.clear),
                                    modifier = Modifier.size(12.dp),
                                    tint = MiuixTheme.colorScheme.surface
                                )
                            }
                        }
                    }
                )
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(colors.backgroundColor)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    SymbolIcon(
                        MiuixIcons.Symbol.Close1,
                        stringResource(R.string.cancel),
                        modifier = Modifier.size(24.dp),
                        tint = MiuixTheme.colorScheme.onSurface
                    )
                }
            }
            content()
        }
    }
}
