package com.cl0udly.clipflutuante

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ClipThemePalette(
    val id: Int,
    val name: String,
    val background: Color,
    val surface: Color,
    val pinnedSurface: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val ClipThemes = listOf(
    ClipThemePalette(
        id = 0,
        name = "Escuro Grafite",
        background = Color(0xFF16181D),
        surface = Color(0xFF232730),
        pinnedSurface = Color(0xFF2A3242),
        accent = Color(0xFF4DA3FF),
        textPrimary = Color(0xFFF2F4F8),
        textSecondary = Color(0xFFA0A8B8)
    ),
    ClipThemePalette(
        id = 1,
        name = "AMOLED Preto",
        background = Color(0xFF000000),
        surface = Color(0xFF141414),
        pinnedSurface = Color(0xFF1D2430),
        accent = Color(0xFF00D2A0),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFF9E9E9E)
    ),
    ClipThemePalette(
        id = 2,
        name = "Azul Marinho",
        background = Color(0xFF0E1B2A),
        surface = Color(0xFF172A40),
        pinnedSurface = Color(0xFF213C59),
        accent = Color(0xFF64B5F6),
        textPrimary = Color(0xFFEBF3FA),
        textSecondary = Color(0xFF9EB5CC)
    ),
    ClipThemePalette(
        id = 3,
        name = "Claro Minimal",
        background = Color(0xFFF4F6F9),
        surface = Color(0xFFFFFFFF),
        pinnedSurface = Color(0xFFE7F0FD),
        accent = Color(0xFF1E6BD6),
        textPrimary = Color(0xFF1A1D24),
        textSecondary = Color(0xFF5D6575)
    )
)

private enum class ActiveScreen {
    LIST,
    EDITOR,
    COLORS,
    ABOUT
}

@Composable
fun FloatingClipboardContent(
    items: List<ClipItem>,
    opacity: Float,
    themeId: Int,
    isMinimized: Boolean,
    onOpacityChange: (Float) -> Unit,
    onThemeChange: (Int) -> Unit,
    onDragWindow: (Float, Float) -> Unit,
    onResizeWindow: (Float, Float) -> Unit,
    onCopyItem: (ClipItem) -> Unit,
    onCaptureCurrent: () -> Unit,
    onAddItem: (String, Boolean) -> Unit,
    onEditItem: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearUnpinned: () -> Unit,
    onSetFocusable: (Boolean) -> Unit,
    onToggleMinimize: () -> Unit,
    onClose: () -> Unit
) {
    val palette = ClipThemes.firstOrNull { it.id == themeId } ?: ClipThemes.first()

    if (isMinimized) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDragWindow(dragAmount.x, dragAmount.y)
                    }
                }
                .clickable { onToggleMinimize() }
                .border(
                    width = 1.5.dp,
                    color = palette.accent,
                    shape = CircleShape
                ),
            shape = CircleShape,
            color = palette.background.copy(alpha = opacity.coerceAtLeast(0.8f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_tile_clip),
                    contentDescription = "Restaurar ClipFlutuante",
                    tint = palette.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        return
    }

    var activeScreen by remember { mutableStateOf(ActiveScreen.LIST) }
    var showMenu by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ClipItem?>(null) }
    var copiedToastText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeScreen) {
        onSetFocusable(activeScreen == ActiveScreen.EDITOR)
    }

    LaunchedEffect(copiedToastText) {
        if (copiedToastText != null) {
            delay(1400)
            copiedToastText = null
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .border(
                width = 1.dp,
                color = palette.accent.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        color = palette.background.copy(alpha = opacity)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                TopHeaderBar(
                    opacity = opacity,
                    palette = palette,
                    showMenu = showMenu,
                    onToggleMenu = { showMenu = !showMenu },
                    onDismissMenu = { showMenu = false },
                    onOpacityChange = onOpacityChange,
                    onSelectColors = {
                        showMenu = false
                        activeScreen = ActiveScreen.COLORS
                    },
                    onSelectAbout = {
                        showMenu = false
                        activeScreen = ActiveScreen.ABOUT
                    },
                    onDragWindow = onDragWindow,
                    onToggleMinimize = onToggleMinimize,
                    onClose = onClose
                )

                HorizontalDivider(color = palette.textSecondary.copy(alpha = 0.18f))

                when (activeScreen) {
                    ActiveScreen.LIST -> {
                        ClipListView(
                            items = items,
                            palette = palette,
                            onCaptureCurrent = {
                                onCaptureCurrent()
                                copiedToastText = "Capturado"
                            },
                            onOpenAdd = {
                                editingItem = null
                                activeScreen = ActiveScreen.EDITOR
                            },
                            onCopyItem = { item ->
                                onCopyItem(item)
                                copiedToastText = "Copiado"
                            },
                            onTogglePin = onTogglePin,
                            onStartEdit = { item ->
                                editingItem = item
                                activeScreen = ActiveScreen.EDITOR
                            },
                            onDeleteItem = onDeleteItem,
                            onClearUnpinned = onClearUnpinned,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ActiveScreen.EDITOR -> {
                        ClipEditorView(
                            initialItem = editingItem,
                            palette = palette,
                            onCancel = {
                                editingItem = null
                                activeScreen = ActiveScreen.LIST
                            },
                            onSave = { text, pinned ->
                                val current = editingItem
                                if (current == null) {
                                    onAddItem(text, pinned)
                                } else {
                                    onEditItem(current.id, text)
                                }
                                editingItem = null
                                activeScreen = ActiveScreen.LIST
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ActiveScreen.COLORS -> {
                        ColorsView(
                            currentThemeId = themeId,
                            palette = palette,
                            onSelectTheme = onThemeChange,
                            onBack = { activeScreen = ActiveScreen.LIST },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ActiveScreen.ABOUT -> {
                        AboutView(
                            palette = palette,
                            onBack = { activeScreen = ActiveScreen.LIST },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (copiedToastText != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.accent)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = copiedToastText ?: "",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onResizeWindow(dragAmount.x, dragAmount.y)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clip_resize),
                    contentDescription = "Redimensionar",
                    tint = palette.textSecondary.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun TopHeaderBar(
    opacity: Float,
    palette: ClipThemePalette,
    showMenu: Boolean,
    onToggleMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onOpacityChange: (Float) -> Unit,
    onSelectColors: () -> Unit,
    onSelectAbout: () -> Unit,
    onDragWindow: (Float, Float) -> Unit,
    onToggleMinimize: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDragWindow(dragAmount.x, dragAmount.y)
                }
            }
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            IconButton(onClick = onToggleMenu, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Menu",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = onDismissMenu
            ) {
                DropdownMenuItem(
                    text = { Text("Cores") },
                    onClick = onSelectColors
                )
                DropdownMenuItem(
                    text = { Text("Sobre") },
                    onClick = onSelectAbout
                )
            }
        }

        Slider(
            value = opacity,
            onValueChange = onOpacityChange,
            valueRange = 0.35f..1.0f,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.textSecondary.copy(alpha = 0.3f)
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        )

        IconButton(onClick = onToggleMinimize, modifier = Modifier.size(30.dp)) {
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(2.dp)
                    .background(palette.textPrimary)
            )
        }

        IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Fechar",
                tint = Color(0xFFFF4D4D),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ClipListView(
    items: List<ClipItem>,
    palette: ClipThemePalette,
    onCaptureCurrent: () -> Unit,
    onOpenAdd: () -> Unit,
    onCopyItem: (ClipItem) -> Unit,
    onTogglePin: (String) -> Unit,
    onStartEdit: (ClipItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearUnpinned: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.surface)
                    .clickable { onCaptureCurrent() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clip_paste),
                    contentDescription = "Capturar",
                    tint = palette.accent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Capturar",
                    color = palette.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.surface)
                    .clickable { onOpenAdd() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Novo item",
                    tint = palette.accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Novo",
                    color = palette.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nenhum item salvo.\\nCopie um texto ou toque em Novo.",
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    ClipItemCard(
                        item = item,
                        palette = palette,
                        onCopy = { onCopyItem(item) },
                        onTogglePin = { onTogglePin(item.id) },
                        onEdit = { onStartEdit(item) },
                        onDelete = { onDeleteItem(item.id) }
                    )
                }
            }
        }

        val hasUnpinned = items.any { !it.pinned }
        if (hasUnpinned) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 28.dp, top = 2.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${items.size} item(ns)",
                    color = palette.textSecondary,
                    fontSize = 11.sp
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onClearUnpinned() }
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clip_clear_all),
                        contentDescription = "Limpar nao fixados",
                        tint = Color(0xFFFF4D4D),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Limpar nao fixados",
                        color = Color(0xFFFF4D4D),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipItemCard(
    item: ClipItem,
    palette: ClipThemePalette,
    onCopy: () -> Unit,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cardColor = if (item.pinned) palette.pinnedSurface else palette.surface
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(cardColor)
            .clickable { onCopy() }
            .padding(8.dp)
    ) {
        Text(
            text = item.text,
            color = palette.textPrimary,
            fontSize = 12.sp,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCopy, modifier = Modifier.size(26.dp)) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clip_copy),
                    contentDescription = "Copiar",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
            IconButton(onClick = onTogglePin, modifier = Modifier.size(26.dp)) {
                Icon(
                    painter = painterResource(
                        id = if (item.pinned) R.drawable.ic_clip_pin_filled else R.drawable.ic_clip_pin_outline
                    ),
                    contentDescription = if (item.pinned) "Desafixar" else "Fixar",
                    tint = if (item.pinned) palette.accent else palette.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(26.dp)) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Editar",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(26.dp)) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Excluir",
                    tint = Color(0xFFFF4D4D),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun ClipEditorView(
    initialItem: ClipItem?,
    palette: ClipThemePalette,
    onCancel: () -> Unit,
    onSave: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(initialItem) { mutableStateOf(initialItem?.text ?: "") }
    var pinned by remember(initialItem) { mutableStateOf(initialItem?.pinned ?: false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (initialItem == null) "Novo item" else "Editar item",
            color = palette.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("Digite ou cole o texto...", fontSize = 12.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.textSecondary.copy(alpha = 0.5f),
                cursorColor = palette.accent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        if (initialItem == null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { pinned = !pinned }
            ) {
                Checkbox(
                    checked = pinned,
                    onCheckedChange = { pinned = it }
                )
                Text(
                    text = "Fixar no topo (pin)",
                    color = palette.textPrimary,
                    fontSize = 12.sp
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 18.dp),
            horizontalArrangement = Arrangement.End
        ) {
            OutlinedButton(
                onClick = onCancel,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("Cancelar", fontSize = 12.sp, color = palette.textPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onSave(text, pinned) },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text("Salvar", fontSize = 12.sp, color = Color.White)
            }
        }
    }
}

@Composable
private fun ColorsView(
    currentThemeId: Int,
    palette: ClipThemePalette,
    onSelectTheme: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Cores da janela",
            color = palette.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        ClipThemes.forEach { theme ->
            val selected = theme.id == currentThemeId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surface)
                    .border(
                        width = if (selected) 1.5.dp else 0.5.dp,
                        color = if (selected) palette.accent else palette.textSecondary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectTheme(theme.id) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(theme.background)
                        .border(1.5.dp, theme.accent, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = theme.name,
                    color = palette.textPrimary,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selecionado",
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(
            onClick = onBack,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text("Voltar", fontSize = 12.sp, color = palette.textPrimary)
        }
    }
}

@Composable
private fun AboutView(
    palette: ClipThemePalette,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var updateStatus by remember { mutableStateOf<UpdateStatus>(UpdateStatus.Idle) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "ClipFlutuante v${BuildConfig.VERSION_NAME}",
            color = palette.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Gerenciador flutuante da area de transferencia acionado por Quick Settings Tile.",
            color = palette.textSecondary,
            fontSize = 11.sp
        )

        Button(
            onClick = {
                scope.launch {
                    updateStatus = UpdateStatus.Checking
                    updateStatus = UpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
                }
            },
            enabled = updateStatus !is UpdateStatus.Checking && updateStatus !is UpdateStatus.Downloading,
            colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text("Verificar atualizacoes", fontSize = 12.sp, color = Color.White)
        }

        when (val status = updateStatus) {
            UpdateStatus.Idle -> Unit
            UpdateStatus.Checking -> {
                Text("Verificando atualizacoes...", color = palette.textSecondary, fontSize = 11.sp)
            }
            UpdateStatus.UpToDate -> {
                Text("Voce ja esta na versao mais recente.", color = palette.accent, fontSize = 11.sp)
            }
            is UpdateStatus.Downloading -> {
                Text("Baixando atualizacao: ${status.progress}%", color = palette.accent, fontSize = 11.sp)
            }
            is UpdateStatus.Error -> {
                Text(status.message, color = Color(0xFFFF4D4D), fontSize = 11.sp)
            }
            is UpdateStatus.Available -> {
                Text(
                    text = "Nova versao ${status.version} disponivel.",
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Button(
                    onClick = {
                        scope.launch {
                            updateStatus = UpdateStatus.Downloading(0)
                            val result = UpdateChecker.downloadAndInstallApk(
                                context = context,
                                apkUrl = status.apkUrl,
                                onProgress = { pct -> updateStatus = UpdateStatus.Downloading(pct) }
                            )
                            result.onFailure { err ->
                                updateStatus = UpdateStatus.Error(err.localizedMessage ?: "Falha na instalacao.")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Baixar e instalar v${status.version}", fontSize = 12.sp, color = Color.White)
                }
            }
        }

        HorizontalDivider(color = palette.textSecondary.copy(alpha = 0.2f))

        Text(
            text = "Historico de versoes",
            color = palette.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "v1.0.0 - Versao 1.0.0",
            color = palette.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "- Acionamento rapido pelo Quick Settings Tile.\\n- Janela flutuante arrastavel, redimensionavel, minimizavel, com barra superior de opacidade direta e temas.\\n- Monitoramento ativo da area de transferencia com captura, copia com um toque, pin de fixacao, edicao, inclusao manual e exclusao.\\n- Icone adaptativo com prancheta e aneis orbitais, vetores enxutos, R8/ABI otimizados e atualizacao interna na tela Sobre.",
            color = palette.textSecondary,
            fontSize = 11.sp
        )

        OutlinedButton(
            onClick = onBack,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text("Voltar", fontSize = 12.sp, color = palette.textPrimary)
        }
    }
}
