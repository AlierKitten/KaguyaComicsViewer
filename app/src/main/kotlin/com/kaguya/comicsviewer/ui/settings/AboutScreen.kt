package com.kaguya.comicsviewer.ui.settings

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.ui.components.effect.BgEffectBackground
import com.kaguya.comicsviewer.ui.theme.LocalIsDarkTheme
import com.kaguya.comicsviewer.util.AppVersion
import com.kaguya.comicsviewer.util.UpdateChecker
import com.kaguya.comicsviewer.util.openUrl
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode

@Composable
fun AboutScreen(onBack: () -> Unit, onOpenLicense: () -> Unit) {
    val scrollBehavior = MiuixScrollBehavior()
    val scheme = MiuixTheme.colorScheme
    val isInDark = LocalIsDarkTheme.current
    val blurEnabled = isRuntimeShaderSupported()
    val backdrop = rememberLayerBackdrop(backgroundColor = scheme.surface)
    val context = LocalContext.current
    val displayVersion = AppVersion.displayVersion(context)

    // 与 Miuix 官方关于页一致的磨砂文字混合配置
    val logoBlend = remember(isInDark) {
        if (isInDark) {
            listOf(
                BlendColorEntry(Color(0xe6a1a1a1), BlurBlendMode.ColorDodge),
                BlendColorEntry(Color(0x4de6e6e6), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xff1af500), BlurBlendMode.Lab),
            )
        } else {
            listOf(
                BlendColorEntry(Color(0xcc4a4a4a), BlurBlendMode.ColorBurn),
                BlendColorEntry(Color(0xff4f4f4f), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xff1af200), BlurBlendMode.Lab),
            )
        }
    }

    fun openLink(url: String) {
        if (!context.openUrl(url)) {
            Toast.makeText(context, R.string.open_browser_failed, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.about),
                isContentScrolled = true,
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
                }
            )
        }
    ) { padding ->
        BgEffectBackground(
            dynamicBackground = true,
            isFullSize = true,
            modifier = Modifier.fillMaxSize(),
            bgModifier = Modifier.layerBackdrop(backdrop)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.SpaceBetween,
                overscrollEffect = null
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillParentMaxHeight(0.68f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .squircleClip(24.dp)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_launcher_fg),
                                contentDescription = stringResource(R.string.app_name),
                                modifier = Modifier.size(80.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            color = scheme.onBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 35.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.then(
                                if (blurEnabled) {
                                    Modifier.textureBlur(
                                        backdrop = backdrop,
                                        shape = RoundedCornerShape(16.dp),
                                        blurRadius = 100f,
                                        colors = BlurDefaults.blurColors(blendColors = logoBlend),
                                        contentBlendMode = ComposeBlendMode.DstIn
                                    )
                                } else {
                                    Modifier
                                }
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = displayVersion,
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }
                item {
                    AboutCard {
                        ArrowPreference(
                            title = stringResource(R.string.about_author),
                            endActions = {
                                Text(
                                    text = "AlierKitten",
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.End,
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                            },
                            onClick = { openLink(UpdateChecker.AUTHOR_PROFILE_URL) }
                        )
                        ArrowPreference(
                            title = stringResource(R.string.about_repository),
                            endActions = {
                                Text(
                                    text = "KaguyaComicsViewer",
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.End,
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                            },
                            onClick = { openLink(UpdateChecker.REPOSITORY_URL) }
                        )
                        ArrowPreference(
                            title = stringResource(R.string.about_license),
                            endActions = {
                                Text(
                                    text = "Apache-2.0",
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.End,
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                            },
                            onClick = onOpenLicense
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LicenseScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val licenseText = remember {
        runCatching {
            context.resources.openRawResource(R.raw.license).bufferedReader().use { it.readText() }
        }.getOrDefault("")
    }
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.about_license),
                isContentScrolled = true,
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
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 16.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            overscrollEffect = null
        ) {
            item {
                Text(
                    text = licenseText,
                    color = MiuixTheme.colorScheme.onSurface,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutCard(content: @Composable ColumnScope.() -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        content = content
    )
}
