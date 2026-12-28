package com.hiddeck.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hiddeck.app.R
import com.hiddeck.app.data.LayoutRepository
import com.hiddeck.app.data.SettingsRepository
import com.hiddeck.app.hid.AirMouseController
import com.hiddeck.app.hid.BluetoothHidController
import com.hiddeck.app.hid.HidConnectionStatus
import com.hiddeck.app.hid.HidKeyCodes
import com.hiddeck.app.model.DeckLayout
import com.hiddeck.app.model.DeckWidget
import com.hiddeck.app.model.HidAction
import com.hiddeck.app.model.WidgetType
import com.hiddeck.app.ui.components.IconRegistry
import com.hiddeck.app.ui.components.KeyboardOverlaySheet
import com.hiddeck.app.ui.editor.DeckGridCanvas
import com.hiddeck.app.ui.editor.EditorBottomToolbar
import com.hiddeck.app.ui.editor.WidgetConfigSheet
import com.hiddeck.app.ui.sheets.DevicesSheet
import com.hiddeck.app.ui.sheets.LayoutManagerSheet
import com.hiddeck.app.ui.sheets.LayoutPropertiesDialog
import com.hiddeck.app.ui.sheets.SettingsSheet
import com.hiddeck.app.ui.theme.DeckColors
import java.util.UUID

@Composable
fun HidDeckRoot(
    hidController: BluetoothHidController,
    airMouseController: AirMouseController,
    layoutRepository: LayoutRepository,
    settingsRepository: SettingsRepository,
    onRequestBtPermissions: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val btState by hidController.state.collectAsState()
    val airMouseActive by airMouseController.isActive.collectAsState()
    val layouts by layoutRepository.layouts.collectAsState()
    val selectedLayoutId by layoutRepository.selectedLayoutId.collectAsState()
    val settings by settingsRepository.settings.collectAsState()

    val currentLayout = remember(layouts, selectedLayoutId) {
        layouts.firstOrNull { it.id == selectedLayoutId } ?: layouts.first()
    }

    var editMode by remember { mutableStateOf(false) }
    var selectedWidgetId by remember { mutableStateOf<String?>(null) }

    var showDevicesSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showLayoutManager by remember { mutableStateOf(false) }
    var showKeyboardOverlay by remember { mutableStateOf(false) }
    var showAddWidgetDialog by remember { mutableStateOf(false) }
    var showGridPropsDialog by remember { mutableStateOf(false) }
    var editingWidget by remember { mutableStateOf<DeckWidget?>(null) }

    var triedAutoReconnect by remember { mutableStateOf(false) }
    LaunchedEffect(btState.status, settings.autoReconnect) {
        if (!triedAutoReconnect && settings.autoReconnect && btState.status == HidConnectionStatus.READY) {
            val lastAddr = hidController.getLastConnectedAddress()
            if (lastAddr != null && btState.bondedDevices.any { it.address == lastAddr }) {
                triedAutoReconnect = true
                hidController.connect(lastAddr)
            }
        }
    }

    val selectedWidget = remember(currentLayout, selectedWidgetId) {
        currentLayout.widgets.firstOrNull { it.id == selectedWidgetId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeckColors.AmoledBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ================= One UI / Material You Top Capsule Bar =================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val (dotColor, statusText) = when (btState.status) {
                HidConnectionStatus.CONNECTED -> DeckColors.EmeraldOk to (btState.connectedDeviceName ?: stringResource(R.string.status_connected))
                HidConnectionStatus.CONNECTING -> DeckColors.AmberWarn to stringResource(R.string.status_connecting)
                HidConnectionStatus.READY -> scheme.primary to stringResource(R.string.status_select_device)
                HidConnectionStatus.BLUETOOTH_OFF -> DeckColors.RoseDanger to stringResource(R.string.status_bt_off)
                HidConnectionStatus.PERMISSION_NEEDED -> DeckColors.RoseDanger to stringResource(R.string.status_bt_perm)
                HidConnectionStatus.UNREGISTERED -> scheme.onSurfaceVariant to stringResource(R.string.status_connect_bt)
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainer)
                    .border(
                        0.8.dp,
                        if (btState.status == HidConnectionStatus.CONNECTED) DeckColors.EmeraldOk.copy(alpha = 0.45f)
                        else scheme.outlineVariant,
                        CircleShape
                    )
                    .clickable {
                        if (btState.status == HidConnectionStatus.PERMISSION_NEEDED) {
                            onRequestBtPermissions()
                        } else {
                            showDevicesSheet = true
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = statusText,
                    color = scheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            if (airMouseController.isAvailable) {
                IconButton(
                    onClick = { airMouseController.toggle() },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (airMouseActive) scheme.primary else scheme.surfaceContainer)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = "Аэромышь",
                        tint = if (airMouseActive) scheme.onPrimary else scheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(6.dp))
            }

            IconButton(
                onClick = { showKeyboardOverlay = true },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainer)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = "Клавиатура",
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(6.dp))

            IconButton(
                onClick = {
                    editMode = !editMode
                    selectedWidgetId = null
                },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (editMode) scheme.primary else scheme.surfaceContainer)
            ) {
                Icon(
                    imageVector = if (editMode) Icons.Rounded.Check else Icons.Rounded.Edit,
                    contentDescription = "Редактировать",
                    tint = if (editMode) scheme.onPrimary else scheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(Modifier.width(6.dp))

            IconButton(
                onClick = { showSettingsSheet = true },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainer)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Настройки",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // ================= Active Air Mouse Pill Banner =================
        if (airMouseActive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 3.dp)
                    .clip(CircleShape)
                    .background(scheme.primaryContainer)
                    .clickable { airMouseController.stop() }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.air_mouse_active_banner),
                    color = scheme.onPrimaryContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.btn_off),
                    color = scheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // ================= One UI Pill Layout Switcher =================
        if (!editMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                layouts.forEach { layout ->
                    val isSelected = layout.id == currentLayout.id
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) scheme.primaryContainer else scheme.surfaceContainerLow)
                            .border(
                                0.8.dp,
                                if (isSelected) scheme.primary.copy(alpha = 0.55f) else scheme.outlineVariant,
                                CircleShape
                            )
                            .clickable { layoutRepository.selectLayout(layout.id) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val icon = IconRegistry.get(layout.icon) ?: Icons.Rounded.Tune
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = layout.name,
                            color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(scheme.surfaceContainerLow)
                        .border(0.8.dp, scheme.outlineVariant, CircleShape)
                        .clickable { showLayoutManager = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Лейауты",
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(CircleShape)
                    .background(scheme.primaryContainer.copy(alpha = 0.65f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.editor_banner_title, currentLayout.name, currentLayout.columns, currentLayout.rows),
                    color = scheme.onPrimaryContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.editor_banner_hint),
                    color = scheme.onPrimaryContainer.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }

        // ================= Main Deck Grid =================
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            DeckGridCanvas(
                layout = currentLayout,
                editMode = editMode,
                selectedWidgetId = selectedWidgetId,
                hidController = hidController,
                settings = settings,
                onOpenKeyboard = { showKeyboardOverlay = true },
                onSelectWidget = { selectedWidgetId = it },
                onUpdateWidget = { updated ->
                    val nextWidgets = currentLayout.widgets.map { if (it.id == updated.id) updated else it }
                    layoutRepository.updateLayout(currentLayout.copy(widgets = nextWidgets))
                }
            )
        }

        // ================= Editor Bottom Toolbar =================
        if (editMode) {
            EditorBottomToolbar(
                selectedWidget = selectedWidget,
                onAddWidget = { showAddWidgetDialog = true },
                onEditGridSettings = { showGridPropsDialog = true },
                onConfigureWidget = { editingWidget = selectedWidget },
                onDuplicateWidget = {
                    val src = selectedWidget ?: return@EditorBottomToolbar
                    val (freeCol, freeRow) = findFreeSlot(currentLayout, src.colSpan, src.rowSpan)
                    val copy = src.copy(
                        id = "w_${UUID.randomUUID().toString().take(8)}",
                        col = freeCol,
                        row = freeRow
                    )
                    layoutRepository.updateLayout(currentLayout.copy(widgets = currentLayout.widgets + copy))
                    selectedWidgetId = copy.id
                },
                onDeleteWidget = {
                    val id = selectedWidgetId ?: return@EditorBottomToolbar
                    layoutRepository.updateLayout(
                        currentLayout.copy(widgets = currentLayout.widgets.filterNot { it.id == id })
                    )
                    selectedWidgetId = null
                },
                onResizeStep = { dCol, dRow ->
                    val w = selectedWidget ?: return@EditorBottomToolbar
                    val maxW = (currentLayout.columns - w.col).coerceAtLeast(1)
                    val maxH = (currentLayout.rows - w.row).coerceAtLeast(1)
                    val updated = w.copy(
                        colSpan = (w.colSpan + dCol).coerceIn(1, maxW),
                        rowSpan = (w.rowSpan + dRow).coerceIn(1, maxH)
                    )
                    val nextWidgets = currentLayout.widgets.map { if (it.id == updated.id) updated else it }
                    layoutRepository.updateLayout(currentLayout.copy(widgets = nextWidgets))
                },
                onDone = {
                    editMode = false
                    selectedWidgetId = null
                }
            )
        }
    }

    if (showDevicesSheet) {
        DevicesSheet(
            hidController = hidController,
            onRequestPermissions = onRequestBtPermissions,
            onDismiss = { showDevicesSheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            settingsRepository = settingsRepository,
            onResetPresets = { layoutRepository.resetBuiltInPresets() },
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showLayoutManager) {
        LayoutManagerSheet(
            layoutRepository = layoutRepository,
            onSelectAndEdit = { id ->
                layoutRepository.selectLayout(id)
                editMode = true
                selectedWidgetId = null
            },
            onDismiss = { showLayoutManager = false }
        )
    }

    if (showKeyboardOverlay) {
        KeyboardOverlaySheet(
            hidController = hidController,
            onDismiss = { showKeyboardOverlay = false }
        )
    }

    editingWidget?.let { target ->
        WidgetConfigSheet(
            widget = target,
            onSave = { updated ->
                val nextWidgets = currentLayout.widgets.map { if (it.id == updated.id) updated else it }
                layoutRepository.updateLayout(currentLayout.copy(widgets = nextWidgets))
                editingWidget = null
            },
            onDismiss = { editingWidget = null }
        )
    }

    if (showAddWidgetDialog) {
        AddWidgetDialog(
            onPick = { type ->
                val (spanW, spanH) = when (type) {
                    WidgetType.BUTTON -> 2 to 2
                    WidgetType.TOUCHPAD -> 12 to 10
                    WidgetType.DPAD -> 8 to 6
                    WidgetType.SCROLL_STRIP -> 2 to 6
                    WidgetType.KEYBOARD_TRIGGER -> 4 to 2
                }
                val clampedW = spanW.coerceAtMost(currentLayout.columns)
                val clampedH = spanH.coerceAtMost(currentLayout.rows)
                val (col, row) = findFreeSlot(currentLayout, clampedW, clampedH)
                val created = DeckWidget(
                    id = "w_${UUID.randomUUID().toString().take(8)}",
                    type = type,
                    col = col,
                    row = row,
                    colSpan = clampedW,
                    rowSpan = clampedH,
                    label = when (type) {
                        WidgetType.BUTTON -> "Кнопка"
                        WidgetType.TOUCHPAD -> "Тачпад"
                        WidgetType.DPAD -> "OK"
                        WidgetType.SCROLL_STRIP -> "Скролл"
                        WidgetType.KEYBOARD_TRIGGER -> "Клава"
                    },
                    icon = if (type == WidgetType.KEYBOARD_TRIGGER) "keyboard" else null,
                    action = when (type) {
                        WidgetType.BUTTON -> HidAction.KeyPress(HidKeyCodes.SPACE)
                        WidgetType.KEYBOARD_TRIGGER -> HidAction.OpenKeyboard
                        else -> null
                    }
                )
                layoutRepository.updateLayout(currentLayout.copy(widgets = currentLayout.widgets + created))
                selectedWidgetId = created.id
                showAddWidgetDialog = false
                if (type == WidgetType.BUTTON) {
                    editingWidget = created
                }
            },
            onDismiss = { showAddWidgetDialog = false }
        )
    }

    if (showGridPropsDialog) {
        LayoutPropertiesDialog(
            title = "Настройки лейаута",
            initialName = currentLayout.name,
            initialIcon = currentLayout.icon,
            initialCols = currentLayout.columns,
            initialRows = currentLayout.rows,
            onConfirm = { name, icon, cols, rows ->
                val clampedWidgets = currentLayout.widgets.map { w ->
                    val c = w.col.coerceIn(0, cols - 1)
                    val r = w.row.coerceIn(0, rows - 1)
                    w.copy(
                        col = c,
                        row = r,
                        colSpan = w.colSpan.coerceIn(1, cols - c),
                        rowSpan = w.rowSpan.coerceIn(1, rows - r)
                    )
                }
                layoutRepository.updateLayout(
                    currentLayout.copy(
                        name = name,
                        icon = icon,
                        columns = cols,
                        rows = rows,
                        widgets = clampedWidgets
                    )
                )
                showGridPropsDialog = false
            },
            onDismiss = { showGridPropsDialog = false }
        )
    }
}

@Composable
private fun AddWidgetDialog(
    onPick: (WidgetType) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val options: List<Triple<WidgetType, String, ImageVector>> = listOf(
        Triple(WidgetType.BUTTON, stringResource(R.string.widget_opt_button), Icons.Rounded.SmartButton),
        Triple(WidgetType.TOUCHPAD, stringResource(R.string.widget_opt_touchpad), Icons.Rounded.TouchApp),
        Triple(WidgetType.DPAD, stringResource(R.string.widget_opt_dpad), Icons.Rounded.Gamepad),
        Triple(WidgetType.SCROLL_STRIP, stringResource(R.string.widget_opt_scroll), Icons.Rounded.SwapVert),
        Triple(WidgetType.KEYBOARD_TRIGGER, stringResource(R.string.widget_opt_keyboard), Icons.Rounded.Keyboard)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerLow,
        shape = RoundedCornerShape(28.dp),
        title = { Text(stringResource(R.string.dialog_add_widget), color = scheme.onSurface, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (type, title, icon) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(scheme.surfaceContainer)
                            .clickable { onPick(type) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(title, color = scheme.onSurface, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

private fun findFreeSlot(layout: DeckLayout, spanW: Int, spanH: Int): Pair<Int, Int> {
    val occupied = Array(layout.rows) { BooleanArray(layout.columns) }
    for (w in layout.widgets) {
        for (r in w.row until (w.row + w.rowSpan).coerceAtMost(layout.rows)) {
            for (c in w.col until (w.col + w.colSpan).coerceAtMost(layout.columns)) {
                if (r in 0 until layout.rows && c in 0 until layout.columns) {
                    occupied[r][c] = true
                }
            }
        }
    }
    for (r in 0..(layout.rows - spanH).coerceAtLeast(0)) {
        for (c in 0..(layout.columns - spanW).coerceAtLeast(0)) {
            var fits = true
            outer@ for (dr in 0 until spanH) {
                for (dc in 0 until spanW) {
                    if (occupied[r + dr][c + dc]) {
                        fits = false
                        break@outer
                    }
                }
            }
            if (fits) return c to r
        }
    }
    return 0 to 0
}
