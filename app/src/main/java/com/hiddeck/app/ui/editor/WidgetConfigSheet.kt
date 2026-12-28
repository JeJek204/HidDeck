package com.hiddeck.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hiddeck.app.hid.HidConsumerCodes
import com.hiddeck.app.hid.HidKeyCodes
import com.hiddeck.app.hid.HidModifiers
import com.hiddeck.app.hid.HidMouseButtons
import com.hiddeck.app.model.DeckWidget
import com.hiddeck.app.model.HidAction
import com.hiddeck.app.model.MacroStep
import com.hiddeck.app.model.WidgetType
import com.hiddeck.app.ui.components.IconRegistry
import com.hiddeck.app.ui.theme.DeckColors
import com.hiddeck.app.ui.theme.resolveWidgetTonalColors

private val ACCENT_PALETTE: List<Pair<String, Long?>> = listOf(
    "База" to null,
    "Плотный" to DeckColors.HEX_SLATE,
    "Акцент 1" to DeckColors.HEX_CYAN,
    "Акцент 2" to DeckColors.HEX_INDIGO,
    "Акцент 3" to DeckColors.HEX_AMBER,
    "Зелёный" to DeckColors.HEX_EMERALD,
    "Красный" to DeckColors.HEX_ROSE,
    "Фиолет" to 0xFF6B21A8L
)

private enum class ActionTab(val title: String) {
    KEYBOARD("Клавиша"),
    CONSUMER("Медиа/ТВ"),
    MOUSE("Мышь"),
    MACRO("Макрос"),
    SYSTEM_KB("Клава")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetConfigSheet(
    widget: DeckWidget,
    onSave: (DeckWidget) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var label by remember(widget.id) { mutableStateOf(widget.label) }
    var selectedIcon by remember(widget.id) { mutableStateOf(widget.icon) }
    var selectedColor by remember(widget.id) { mutableStateOf(widget.colorHex) }
    var repeatOnHold by remember(widget.id) { mutableStateOf(widget.repeatOnHold) }
    var horizontal by remember(widget.id) { mutableStateOf(widget.horizontal) }
    var useConsumerDpad by remember(widget.id) { mutableStateOf(widget.useConsumerDpad) }

    val initialTab = when (widget.action) {
        is HidAction.KeyPress -> ActionTab.KEYBOARD
        is HidAction.ConsumerPress -> ActionTab.CONSUMER
        is HidAction.MouseButton, is HidAction.MouseScroll -> ActionTab.MOUSE
        is HidAction.Macro -> ActionTab.MACRO
        is HidAction.OpenKeyboard -> ActionTab.SYSTEM_KB
        null -> ActionTab.KEYBOARD
    }
    var activeTab by remember(widget.id) { mutableStateOf(initialTab) }

    var keyCode by remember(widget.id) {
        mutableIntStateOf((widget.action as? HidAction.KeyPress)?.keyCode ?: HidKeyCodes.SPACE)
    }
    var keyMods by remember(widget.id) {
        mutableIntStateOf((widget.action as? HidAction.KeyPress)?.modifiers ?: 0)
    }
    var keySearch by remember { mutableStateOf("") }

    var consumerCode by remember(widget.id) {
        mutableIntStateOf((widget.action as? HidAction.ConsumerPress)?.usageCode ?: HidConsumerCodes.PLAY_PAUSE)
    }

    var mouseMask by remember(widget.id) {
        mutableIntStateOf((widget.action as? HidAction.MouseButton)?.buttonMask ?: HidMouseButtons.LEFT)
    }
    var mouseScrollDir by remember(widget.id) {
        mutableIntStateOf((widget.action as? HidAction.MouseScroll)?.deltaY ?: 0)
    }
    var mouseScrollMods by remember(widget.id) {
        mutableIntStateOf((widget.action as? HidAction.MouseScroll)?.modifiers ?: 0)
    }

    val macroSteps = remember(widget.id) {
        mutableStateListOf<MacroStep>().apply {
            val existing = (widget.action as? HidAction.Macro)?.steps
            if (!existing.isNullOrEmpty()) addAll(existing)
            else add(MacroStep(keyCode = HidKeyCodes.C, modifiers = HidModifiers.LEFT_CTRL, delayBeforeMs = 0L))
        }
    }
    var macroPickKey by remember { mutableIntStateOf(HidKeyCodes.ENTER) }
    var macroPickMods by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Настройка виджета",
                color = scheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Подпись") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )
            Spacer(Modifier.height(14.dp))

            Text("Тон кнопки (Material You)", color = scheme.onSurfaceVariant, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ACCENT_PALETTE.forEach { (_, hex) ->
                    val (swatchColor, fgColor) = resolveWidgetTonalColors(hex, scheme)
                    val picked = selectedColor == hex
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (picked) 2.5.dp else 1.dp,
                                color = if (picked) scheme.primary else scheme.outlineVariant,
                                shape = CircleShape
                            )
                            .clickable { selectedColor = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (picked) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = fgColor, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            if (widget.type == WidgetType.BUTTON || widget.type == WidgetType.KEYBOARD_TRIGGER) {
                Spacer(Modifier.height(14.dp))
                Text("Иконка", color = scheme.onSurfaceVariant, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val noneSelected = selectedIcon == null
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (noneSelected) scheme.primaryContainer else scheme.surfaceContainer)
                            .clickable { selectedIcon = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Block,
                            contentDescription = "Нет",
                            tint = if (noneSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconRegistry.all.forEach { (name, vec) ->
                        val isSel = selectedIcon == name
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isSel) scheme.primaryContainer else scheme.surfaceContainer)
                                .clickable { selectedIcon = name },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                vec,
                                contentDescription = name,
                                tint = if (isSel) scheme.onPrimaryContainer else scheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (widget.type == WidgetType.SCROLL_STRIP) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Горизонтальный скролл", color = scheme.onSurface)
                    Switch(checked = horizontal, onCheckedChange = { horizontal = it })
                }
            }

            if (widget.type == WidgetType.DPAD) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Режим Consumer Menu", color = scheme.onSurface)
                        Text(
                            "Выкл = Стрелки + Enter (лучше для ПК и Android TV)",
                            color = scheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    Switch(checked = useConsumerDpad, onCheckedChange = { useConsumerDpad = it })
                }
            }

            if (widget.type == WidgetType.BUTTON) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Повторять при удержании", color = scheme.onSurface)
                    Switch(checked = repeatOnHold, onCheckedChange = { repeatOnHold = it })
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = scheme.outlineVariant)
                Spacer(Modifier.height(10.dp))

                Text("Действие кнопки", color = scheme.onSurfaceVariant, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ActionTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            shape = CircleShape,
                            label = { Text(tab.title, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                when (activeTab) {
                    ActionTab.KEYBOARD -> {
                        Text("Модификаторы", color = scheme.onSurfaceVariant, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                HidModifiers.LEFT_CTRL to "Ctrl",
                                HidModifiers.LEFT_ALT to "Alt",
                                HidModifiers.LEFT_SHIFT to "Shift",
                                HidModifiers.LEFT_GUI to "Super"
                            ).forEach { (bit, title) ->
                                FilterChip(
                                    selected = (keyMods and bit) != 0,
                                    onClick = { keyMods = keyMods xor bit },
                                    shape = CircleShape,
                                    label = { Text(title, fontSize = 12.sp) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = keySearch,
                            onValueChange = { keySearch = it },
                            placeholder = { Text("Поиск клавиши (F11, Tab, Enter, A...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        val filtered = remember(keySearch) {
                            if (keySearch.isBlank()) HidKeyCodes.ALL_OPTIONS
                            else HidKeyCodes.ALL_OPTIONS.filter {
                                it.name.contains(keySearch, ignoreCase = true) ||
                                    it.category.contains(keySearch, ignoreCase = true)
                            }
                        }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(DeckColors.AmoledBlack)
                                .border(0.8.dp, scheme.outlineVariant, RoundedCornerShape(18.dp))
                        ) {
                            items(filtered) { opt ->
                                val picked = opt.code == keyCode
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (picked) scheme.primaryContainer else Color.Transparent)
                                        .clickable { keyCode = opt.code }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        opt.name,
                                        color = if (picked) scheme.onPrimaryContainer else scheme.onSurface,
                                        fontSize = 13.sp
                                    )
                                    Text(opt.category, color = scheme.onSurfaceVariant, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    ActionTab.CONSUMER -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(DeckColors.AmoledBlack)
                                .border(0.8.dp, scheme.outlineVariant, RoundedCornerShape(18.dp))
                        ) {
                            items(HidConsumerCodes.ALL_OPTIONS) { opt ->
                                val picked = opt.code == consumerCode
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (picked) scheme.primaryContainer else Color.Transparent)
                                        .clickable { consumerCode = opt.code }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        opt.name,
                                        color = if (picked) scheme.onPrimaryContainer else scheme.onSurface,
                                        fontSize = 13.sp
                                    )
                                    if (picked) Icon(Icons.Rounded.Check, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    ActionTab.MOUSE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HidMouseButtons.OPTIONS.forEach { (mask, title) ->
                                val picked = mouseScrollDir == 0 && mouseMask == mask
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (picked) scheme.primaryContainer else scheme.surfaceContainer)
                                        .clickable {
                                            mouseScrollDir = 0
                                            mouseMask = mask
                                        }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        title,
                                        color = if (picked) scheme.onPrimaryContainer else scheme.onSurface,
                                        fontSize = 13.sp
                                    )
                                    if (picked) Icon(Icons.Rounded.Check, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                            listOf(
                                Triple(1, 0, "Скролл вверх"),
                                Triple(-1, 0, "Скролл вниз"),
                                Triple(1, HidModifiers.LEFT_GUI, "Super + Скролл вверх (WS ▲)"),
                                Triple(-1, HidModifiers.LEFT_GUI, "Super + Скролл вниз (WS ▼)")
                            ).forEach { (dir, mods, title) ->
                                val picked = mouseScrollDir == dir && mouseScrollMods == mods
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (picked) scheme.primaryContainer else scheme.surfaceContainer)
                                        .clickable {
                                            mouseScrollDir = dir
                                            mouseScrollMods = mods
                                        }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        title,
                                        color = if (picked) scheme.onPrimaryContainer else scheme.onSurface,
                                        fontSize = 13.sp
                                    )
                                    if (picked) Icon(Icons.Rounded.Check, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    ActionTab.MACRO -> {
                        Text(
                            "Шаги выполняются по очереди",
                            color = scheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        macroSteps.forEachIndexed { idx, step ->
                            val desc = HidAction.KeyPress(step.keyCode, step.modifiers).describe()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(scheme.surfaceContainer)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${idx + 1}. $desc (+${step.delayBeforeMs}мс)", color = scheme.onSurface, fontSize = 13.sp)
                                IconButton(
                                    onClick = { if (macroSteps.size > 1) macroSteps.removeAt(idx) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Удалить", tint = DeckColors.RoseDanger, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                HidModifiers.LEFT_CTRL to "Ctrl",
                                HidModifiers.LEFT_ALT to "Alt",
                                HidModifiers.LEFT_SHIFT to "Shift",
                                HidModifiers.LEFT_GUI to "Super"
                            ).forEach { (bit, title) ->
                                FilterChip(
                                    selected = (macroPickMods and bit) != 0,
                                    onClick = { macroPickMods = macroPickMods xor bit },
                                    shape = CircleShape,
                                    label = { Text(title, fontSize = 11.sp) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                HidKeyCodes.ENTER, HidKeyCodes.ESC, HidKeyCodes.TAB,
                                HidKeyCodes.SPACE, HidKeyCodes.C, HidKeyCodes.V,
                                HidKeyCodes.A, HidKeyCodes.D, HidKeyCodes.R, HidKeyCodes.F4
                            ).forEach { code ->
                                FilterChip(
                                    selected = macroPickKey == code,
                                    onClick = { macroPickKey = code },
                                    shape = CircleShape,
                                    label = { Text(HidKeyCodes.nameOf(code), fontSize = 11.sp) }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                macroSteps.add(MacroStep(keyCode = macroPickKey, modifiers = macroPickMods, delayBeforeMs = 80L))
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.surfaceContainerHigh,
                                contentColor = scheme.onSurface
                            )
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = scheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Text("Добавить шаг", fontSize = 12.sp)
                        }
                    }

                    ActionTab.SYSTEM_KB -> {
                        Text(
                            "Нажатие откроет системную клавиатуру телефона для ввода текста на ПК/ТВ.",
                            color = scheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    val newAction = when (widget.type) {
                        WidgetType.BUTTON -> when (activeTab) {
                            ActionTab.KEYBOARD -> HidAction.KeyPress(keyCode, keyMods)
                            ActionTab.CONSUMER -> HidAction.ConsumerPress(consumerCode)
                            ActionTab.MOUSE -> if (mouseScrollDir != 0) HidAction.MouseScroll(mouseScrollDir, modifiers = mouseScrollMods) else HidAction.MouseButton(mouseMask)
                            ActionTab.MACRO -> HidAction.Macro(macroSteps.toList())
                            ActionTab.SYSTEM_KB -> HidAction.OpenKeyboard
                        }
                        WidgetType.KEYBOARD_TRIGGER -> HidAction.OpenKeyboard
                        else -> widget.action
                    }
                    onSave(
                        widget.copy(
                            label = label,
                            icon = selectedIcon,
                            colorHex = selectedColor,
                            repeatOnHold = repeatOnHold,
                            horizontal = horizontal,
                            useConsumerDpad = useConsumerDpad,
                            action = newAction
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary
                )
            ) {
                Text("Сохранить виджет", fontWeight = FontWeight.Bold)
            }
        }
    }
}
