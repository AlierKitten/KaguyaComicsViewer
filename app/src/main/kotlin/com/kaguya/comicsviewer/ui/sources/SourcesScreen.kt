package com.kaguya.comicsviewer.ui.sources

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaguya.comicsviewer.R
import com.kaguya.comicsviewer.data.source.smb.SmbClient
import com.kaguya.comicsviewer.domain.model.ComicSource
import com.kaguya.comicsviewer.domain.model.ComicSourceType
import com.kaguya.comicsviewer.ui.components.DialogAction
import com.kaguya.comicsviewer.ui.components.DialogActionRow
import com.kaguya.comicsviewer.ui.components.SymbolIcon
import com.kaguya.comicsviewer.ui.components.kaguyaHiltViewModel
import com.kaguya.comicsviewer.util.NearbyDevicePermission
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.CloudFill
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.File
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
fun SourcesScreen(
    onBack: () -> Unit,
    onAddSmb: () -> Unit,
    viewModel: SourcesViewModel = kaguyaHiltViewModel()
) {
    val context = LocalContext.current
    val sources by viewModel.sources.collectAsStateWithLifecycle()
    val scanningIds by viewModel.scanningIds.collectAsStateWithLifecycle()
    val isIndexing by viewModel.isIndexing.collectAsStateWithLifecycle()
    val stopping by viewModel.stopping.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    var pendingLocalName by remember { mutableStateOf<String?>(null) }
    var renameTarget by remember { mutableStateOf<ComicSource?>(null) }
    var deleteTarget by remember { mutableStateOf<ComicSource?>(null) }
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    val nearbyPermissionDeniedText = stringResource(R.string.toast_nearby_permission_denied)
    val localSourceTypeLabel = stringResource(R.string.source_type_local)

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event ->
            Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
        }
    }

    val localPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null && pendingLocalName != null) {
            val takeFlags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
            viewModel.addLocalSource(pendingLocalName!!, uri.toString())
            pendingLocalName = null
        }
    }

    val nearbyPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it } && NearbyDevicePermission.isGranted(context)) {
            onAddSmb()
        } else {
            Toast.makeText(context, nearbyPermissionDeniedText, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.sources_title),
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = padding.calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                overscrollEffect = null,
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
            ) {
            item {
                Button(
                    onClick = {
                        if (isIndexing) {
                            if (!stopping) viewModel.cancelIndexing()
                        } else {
                            viewModel.scanAllEnabled()
                        }
                    },
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        stringResource(
                            if (isIndexing) R.string.stop_indexing else R.string.start_scan
                        )
                    )
                }
            }

            item { SmallTitle(text = stringResource(R.string.custom_folders)) }
            item {
                SourceSettingsCard {
                    ArrowPreference(
                        title = stringResource(R.string.add_source),
                        onClick = {
                            pendingLocalName = "$localSourceTypeLabel ${sources.size + 1}"
                            localPicker.launch(null)
                        }
                    )
                    ArrowPreference(
                        title = stringResource(R.string.add_smb_source),
                        onClick = {
                            if (NearbyDevicePermission.isGranted(context)) {
                                onAddSmb()
                            } else {
                                nearbyPermissionLauncher.launch(NearbyDevicePermission.requiredPermissions())
                            }
                        }
                    )
                    SwitchPreference(
                        title = stringResource(R.string.index_covers),
                        checked = appSettings.indexCoverOnScan,
                        onCheckedChange = viewModel::setIndexCoverOnScan
                    )
                }
            }

            if (sources.isNotEmpty()) {
                item { SmallTitle(text = stringResource(R.string.sources_title)) }
                items(sources, key = { it.source.id }) { row ->
                    SourceItem(
                        row = row,
                        isScanning = row.source.id in scanningIds || row.source.indexStatus == com.kaguya.comicsviewer.domain.model.IndexStatus.SCANNING,
                        onToggle = { viewModel.toggleEnabled(row.source, it) },
                        onScan = { viewModel.scan(row.source) },
                        onRename = { renameTarget = row.source },
                        onDelete = { deleteTarget = row.source }
                    )
                }
            }
            }
        }
    }

    renameTarget?.let { source ->
        RenameSourceDialog(
            currentName = source.name,
            onDismiss = { renameTarget = null },
            onConfirm = { newName ->
                viewModel.renameSource(source, newName)
                renameTarget = null
            }
        )
    }

    deleteTarget?.let { source ->
        WindowDialog(
            show = true,
            title = stringResource(R.string.delete),
            summary = stringResource(R.string.delete_source_confirm, source.name),
            onDismissRequest = { deleteTarget = null }
        ) {
            DialogActionRow(
                DialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = { deleteTarget = null }
                ),
                DialogAction(
                    text = stringResource(R.string.delete),
                    role = GlassDialogButtonRole.Destructive,
                    onClick = {
                        viewModel.delete(source)
                        deleteTarget = null
                    }
                )
            )
        }
    }
}

@Composable
private fun SourceSettingsCard(content: @Composable ColumnScope.() -> Unit) {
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

@Composable
private fun SourceItem(
    row: SourceRow,
    isScanning: Boolean,
    onToggle: (Boolean) -> Unit,
    onScan: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SymbolIcon(
                    if (row.source.type == ComicSourceType.LOCAL) MiuixIcons.Symbol.Folder else MiuixIcons.Symbol.CloudFill,
                    null,
                    modifier = Modifier.size(28.dp),
                    tint = MiuixTheme.colorScheme.primary
                )
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        row.source.name,
                        style = MiuixTheme.textStyles.subtitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sub = when (row.source.type) {
                        ComicSourceType.LOCAL -> stringResource(R.string.local_source_sub)
                        ComicSourceType.SMB -> {
                            val host = row.source.host.orEmpty()
                            val share = row.source.share.orEmpty()
                            stringResource(R.string.smb_source_sub, host, share)
                        }
                    }
                    Text(
                        sub,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.size(8.dp))
                Switch(checked = row.source.enabled, onCheckedChange = onToggle)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        row.lastScanned,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Text(
                        stringResource(R.string.scanned_comics_count, row.comicCount),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.primary
                    )
                    val statusLabel = when (row.source.indexStatus) {
                        com.kaguya.comicsviewer.domain.model.IndexStatus.DONE ->
                            stringResource(R.string.indexed_status, row.source.indexCurrent, row.source.indexTotal) to MiuixTheme.colorScheme.primary
                        com.kaguya.comicsviewer.domain.model.IndexStatus.FAILED ->
                            stringResource(R.string.index_failed) to MiuixTheme.colorScheme.error
                        com.kaguya.comicsviewer.domain.model.IndexStatus.CANCELLED ->
                            stringResource(R.string.index_cancelled) to MiuixTheme.colorScheme.onSurfaceVariantSummary
                        else -> null
                    }
                    if (statusLabel != null) {
                        Text(statusLabel.first, style = MiuixTheme.textStyles.footnote1, color = statusLabel.second)
                    }
                }
                IconButton(onClick = onScan, enabled = !isScanning) {
                    if (isScanning) InfiniteProgressIndicator(modifier = Modifier.size(20.dp))
                    else SymbolIcon(MiuixIcons.Symbol.Refresh, null)
                }
                IconButton(onClick = onRename) { SymbolIcon(MiuixIcons.Symbol.Edit, null) }
                IconButton(onClick = onDelete) {
                    SymbolIcon(MiuixIcons.Symbol.Delete, null, tint = MiuixTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun RenameSourceDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    WindowDialog(
        show = true,
        title = stringResource(R.string.rename_source),
        onDismissRequest = onDismiss
    ) {
        Column {
            TextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.source_name),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            DialogActionRow(
                DialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss
                ),
                DialogAction(
                    text = stringResource(R.string.save),
                    role = GlassDialogButtonRole.Primary,
                    enabled = name.trim().isNotBlank() && name.trim() != currentName,
                    onClick = { onConfirm(name) }
                )
            )
        }
    }
}

private data class StatusMessage(val resId: Int, val args: Array<out Any>)

@Composable
fun AddSmbScreen(
    onBack: () -> Unit,
    viewModel: SourcesViewModel = kaguyaHiltViewModel()
) {
    val smbClient = viewModel.smbClient
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    var name by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("445") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    var connected by remember { mutableStateOf(false) }
    var shares by remember { mutableStateOf<List<String>>(emptyList()) }
    var share by remember { mutableStateOf("") }
    var currentPath by remember { mutableStateOf(listOf<String>()) }
    var dirEntries by remember { mutableStateOf<List<SmbClient.DirEntry>>(emptyList()) }

    var status by remember { mutableStateOf<StatusMessage?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val portNum = port.toIntOrNull() ?: 445

    fun loadDir(shareName: String, pathSegments: List<String>) {
        scope.launch {
            isLoading = true
            status = null
            val pathStr = pathSegments.joinToString("/")
            val entries = smbClient.listDirEntries(host, portNum, user, pass, shareName, pathStr)
            dirEntries = entries.getOrDefault(emptyList())
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.add_smb_title),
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 16.dp, end = 16.dp,
                        top = padding.calculateTopPadding() + 12.dp, bottom = 12.dp
                    )
            ) {
                TextField(
                    value = name, onValueChange = { name = it },
                    label = stringResource(R.string.source_name), singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                TextField(
                    value = host, onValueChange = { host = it; connected = false },
                    label = stringResource(R.string.source_host_required),
                    useLabelAsPlaceholder = true,
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                TextField(
                    value = port, onValueChange = { port = it.filter { c -> c.isDigit() }.take(5); connected = false },
                    label = stringResource(R.string.source_port),
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                TextField(
                    value = user, onValueChange = { user = it; connected = false },
                    label = stringResource(R.string.source_username_required), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth()
                )
                TextField(
                    value = pass, onValueChange = { pass = it; connected = false },
                    label = stringResource(R.string.source_password),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            status = null
                            connected = false
                            shares = emptyList()
                            share = ""
                            currentPath = emptyList()
                            dirEntries = emptyList()

                            val result = smbClient.testConnection(host, portNum, user, pass)
                            if (result.isSuccess) {
                                statusIsError = false
                                status = StatusMessage(R.string.connection_success, emptyArray())
                                val sharesResult = smbClient.listShares(host, portNum, user, pass)
                                shares = sharesResult.getOrDefault(emptyList())
                                connected = true
                                if (shares.isEmpty()) {
                                    status = StatusMessage(R.string.connection_no_shares, emptyArray())
                                }
                            } else {
                                statusIsError = true
                                status = StatusMessage(
                                    R.string.connection_failed,
                                    arrayOf(result.exceptionOrNull()?.message ?: "")
                                )
                            }
                            isLoading = false
                        }
                    },
                    enabled = host.isNotBlank() && user.isNotBlank() && !isLoading,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading && !connected) {
                        InfiniteProgressIndicator(modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (isLoading && !connected) stringResource(R.string.connection_testing) else stringResource(R.string.connect_and_list))
                }

                status?.let { msg ->
                    Text(
                        stringResource(msg.resId, *msg.args),
                        style = MiuixTheme.textStyles.footnote1,
                        color = if (statusIsError) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary
                    )
                }

                if (connected) {
                    HorizontalDivider()

                    if (shares.isNotEmpty()) {
                        Text(stringResource(R.string.select_share), style = MiuixTheme.textStyles.footnote1)
                        LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                            items(shares) { shareName ->
                                val selected = share == shareName
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            share = shareName
                                            currentPath = emptyList()
                                            loadDir(shareName, emptyList())
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SymbolIcon(
                                        MiuixIcons.Symbol.Folder, null,
                                        modifier = Modifier.size(18.dp),
                                        tint = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        shareName,
                                        modifier = Modifier.weight(1f),
                                        color = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onBackground
                                    )
                                    if (selected) SymbolIcon(MiuixIcons.Symbol.Ok, null, tint = MiuixTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    if (shares.isEmpty()) {
                        TextField(
                            value = share, onValueChange = { share = it },
                            label = stringResource(R.string.source_share_required), singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                currentPath = emptyList()
                                loadDir(share, emptyList())
                            },
                            enabled = share.isNotBlank() && !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.browse)) }
                    }

                    if (share.isNotBlank() && (dirEntries.isNotEmpty() || currentPath.isNotEmpty() || isLoading)) {
                        HorizontalDivider()

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text(
                                share,
                                style = MiuixTheme.textStyles.body1,
                                color = MiuixTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable {
                                        currentPath = emptyList()
                                        loadDir(share, emptyList())
                                    }
                                    .padding(horizontal = 2.dp, vertical = 4.dp)
                            )

                            currentPath.forEachIndexed { index, seg ->
                                Text(
                                    "/",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                                Text(
                                    seg,
                                    style = MiuixTheme.textStyles.body1,
                                    color = MiuixTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable {
                                            currentPath = currentPath.take(index + 1)
                                            loadDir(share, currentPath)
                                        }
                                        .padding(horizontal = 2.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SymbolIcon(MiuixIcons.Symbol.Ok, null, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.use_current_dir),
                                color = MiuixTheme.colorScheme.primary
                            )
                        }

                        if (isLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                                InfiniteProgressIndicator(modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.loading), style = MiuixTheme.textStyles.footnote1)
                            }
                        } else if (dirEntries.isNotEmpty()) {
                            LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                                items(dirEntries) { entry ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (entry.isDirectory) {
                                                    currentPath = currentPath + entry.name
                                                    loadDir(share, currentPath)
                                                }
                                            }
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SymbolIcon(
                                            if (entry.isDirectory) MiuixIcons.Symbol.Folder else MiuixIcons.Symbol.File,
                                            null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(entry.name, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            Text(
                                stringResource(R.string.dir_empty),
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            DialogActionRow(
                DialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = onBack
                ),
                DialogAction(
                    text = stringResource(R.string.save),
                    role = GlassDialogButtonRole.Primary,
                    enabled = connected && share.isNotBlank(),
                    onClick = {
                        val fullHost = if (port.isNotBlank() && port != "445") "$host:$port" else host
                        val pathStr = currentPath.joinToString("/").ifBlank { null }
                        viewModel.addSmbSource(
                            name.ifBlank { "$host/$share" },
                            fullHost, share, pathStr,
                            user.ifBlank { null }, pass.ifBlank { null }, null
                        )
                        onBack()
                    }
                ),
                modifier = Modifier.padding(
                    start = 16.dp, end = 16.dp,
                    bottom = padding.calculateBottomPadding() + 8.dp
                )
            )
        }
    }
}
