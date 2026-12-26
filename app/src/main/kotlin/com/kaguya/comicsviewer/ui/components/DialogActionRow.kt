package com.kaguya.comicsviewer.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class DialogAction(
    val text: String,
    val onClick: () -> Unit,
    val role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    val enabled: Boolean = true,
)

@Composable
fun DialogActionRow(
    vararg actions: DialogAction,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        actions.forEach { action ->
            GlassDialogButton(
                onClick = action.onClick,
                modifier = Modifier.weight(1f),
                enabled = action.enabled,
                role = action.role,
            ) {
                Text(text = action.text, style = MiuixTheme.textStyles.button)
            }
        }
    }
}
