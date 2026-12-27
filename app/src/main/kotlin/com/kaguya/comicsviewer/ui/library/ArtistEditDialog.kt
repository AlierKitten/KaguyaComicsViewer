package com.kaguya.comicsviewer.ui.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.util.ComicFilenameParser
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.window.WindowDialog

/** 编辑艺术家弹窗：输入新名称完成重命名或归类，留空归为 #。 */
@Composable
fun ArtistEditDialog(
    title: String,
    summary: String,
    currentArtist: String,
    initialInput: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var input by remember(currentArtist, initialInput) {
        mutableStateOf(initialInput ?: if (currentArtist == ComicFilenameParser.UNKNOWN_ARTIST) "" else currentArtist)
    }
    WindowDialog(
        show = true,
        title = title,
        summary = summary,
        onDismissRequest = onDismiss
    ) {
        Column {
            TextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(R.string.artist_name),
                useLabelAsPlaceholder = true,
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))
            DialogActionRow(
                DialogAction(text = stringResource(R.string.cancel), onClick = onDismiss),
                DialogAction(
                    text = stringResource(R.string.save),
                    role = GlassDialogButtonRole.Primary,
                    onClick = { onConfirm(input.trim()) }
                )
            )
        }
    }
}
