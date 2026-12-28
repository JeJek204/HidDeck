package com.hiddeck.app.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.hiddeck.app.R
import com.hiddeck.app.data.AppSettings
import com.hiddeck.app.hid.BluetoothHidController
import com.hiddeck.app.model.DeckLayout
import com.hiddeck.app.model.DeckWidget
import com.hiddeck.app.model.WidgetType
import com.hiddeck.app.ui.components.IconRegistry
import com.hiddeck.app.ui.components.LiveDeckWidget
import com.hiddeck.app.ui.theme.DeckColors
import com.hiddeck.app.ui.theme.resolveWidgetTonalColors
import kotlin.math.roundToInt

@Composable
fun DeckGridCanvas(
    layout: DeckLayout,
    editMode: Boolean,
    selectedWidgetId: String?,
    hidController: BluetoothHidController,
    settings: AppSettings,
    onOpenKeyboard: () -> Unit,
    onSelectWidget: (String?) -> Unit,
    onUpdateWidget: (DeckWidget) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (editMode) {
                    Modifier.clickable(
                        interactionSource = null,
                        indication = null
                    ) { onSelectWidget(null) }
                } else Modifier
            )
    ) {
        val totalW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val totalH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val cellW = totalW / layout.columns.coerceAtLeast(1)
        val cellH = totalH / layout.rows.coerceAtLeast(1)

        if (editMode) {
            val lineColor = scheme.outlineVariant
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (c in 0..layout.columns) {
                    val x = c * cellW
                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                }
                for (r in 0..layout.rows) {
                    val y = r * cellH
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                }
            }
        }

        val padPx = with(density) { 3.5.dp.toPx() }

        layout.widgets.forEach { widget ->
            val safeCol = widget.col.coerceIn(0, (layout.columns - 1).coerceAtLeast(0))
            val safeRow = widget.row.coerceIn(0, (layout.rows - 1).coerceAtLeast(0))
            val safeColSpan = widget.colSpan.coerceIn(1, (layout.columns - safeCol).coerceAtLeast(1))
            val safeRowSpan = widget.rowSpan.coerceIn(1, (layout.rows - safeRow).coerceAtLeast(1))

            val isSelected = editMode && widget.id == selectedWidgetId
            val currentWidget by rememberUpdatedState(widget)
            val currentLayout by rememberUpdatedState(layout)

            var dragOffsetX by remember(widget.id, editMode) { mutableFloatStateOf(0f) }
            var dragOffsetY by remember(widget.id, editMode) { mutableFloatStateOf(0f) }
            var resizeOffsetX by remember(widget.id, editMode) { mutableFloatStateOf(0f) }
            var resizeOffsetY by remember(widget.id, editMode) { mutableFloatStateOf(0f) }

            val xPx = safeCol * cellW + padPx + dragOffsetX
            val yPx = safeRow * cellH + padPx + dragOffsetY
            val wPx = (safeColSpan * cellW - padPx * 2 + resizeOffsetX).coerceAtLeast(cellW * 0.7f)
            val hPx = (safeRowSpan * cellH - padPx * 2 + resizeOffsetY).coerceAtLeast(cellH * 0.7f)

            val wDp = with(density) { wPx.toDp() }
            val hDp = with(density) { hPx.toDp() }

            Box(
                modifier = Modifier
                    .zIndex(if (isSelected) 10f else 1f)
                    .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                    .size(width = wDp, height = hDp)
            ) {
                if (!editMode) {
                    LiveDeckWidget(
                        widget = widget,
                        hidController = hidController,
                        settings = settings,
                        onOpenKeyboard = onOpenKeyboard,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    EditableWidgetTile(
                        widget = widget,
                        isSelected = isSelected,
                        onSelect = { onSelectWidget(widget.id) },
                        onDragDelta = { dx, dy ->
                            dragOffsetX += dx
                            dragOffsetY += dy
                        },
                        onDragEnd = {
                            val dCol = (dragOffsetX / cellW).roundToInt()
                            val dRow = (dragOffsetY / cellH).roundToInt()
                            dragOffsetX = 0f
                            dragOffsetY = 0f
                            val w = currentWidget
                            val maxCol = (currentLayout.columns - w.colSpan).coerceAtLeast(0)
                            val maxRow = (currentLayout.rows - w.rowSpan).coerceAtLeast(0)
                            val nextCol = (w.col + dCol).coerceIn(0, maxCol)
                            val nextRow = (w.row + dRow).coerceIn(0, maxRow)
                            if (nextCol != w.col || nextRow != w.row) {
                                onUpdateWidget(w.copy(col = nextCol, row = nextRow))
                            }
                        },
                        onResizeDelta = { dx, dy ->
                            resizeOffsetX += dx
                            resizeOffsetY += dy
                        },
                        onResizeEnd = {
                            val dSpanW = (resizeOffsetX / cellW).roundToInt()
                            val dSpanH = (resizeOffsetY / cellH).roundToInt()
                            resizeOffsetX = 0f
                            resizeOffsetY = 0f
                            val w = currentWidget
                            val maxSpanW = (currentLayout.columns - w.col).coerceAtLeast(1)
                            val maxSpanH = (currentLayout.rows - w.row).coerceAtLeast(1)
                            val nextW = (w.colSpan + dSpanW).coerceIn(1, maxSpanW)
                            val nextH = (w.rowSpan + dSpanH).coerceIn(1, maxSpanH)
                            if (nextW != w.colSpan || nextH != w.rowSpan) {
                                onUpdateWidget(w.copy(colSpan = nextW, rowSpan = nextH))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditableWidgetTile(
    widget: DeckWidget,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDragDelta: (Float, Float) -> Unit,
    onDragEnd: () -> Unit,
    onResizeDelta: (Float, Float) -> Unit,
    onResizeEnd: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    val (baseBg, fgColor) = when (widget.type) {
        WidgetType.TOUCHPAD, WidgetType.DPAD, WidgetType.SCROLL_STRIP ->
            scheme.surfaceContainerLow to scheme.onSurface
        else -> resolveWidgetTonalColors(widget.colorHex, scheme)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(baseBg)
            .border(
                width = if (isSelected) 2.dp else 0.8.dp,
                color = if (isSelected) scheme.primary else scheme.outlineVariant,
                shape = shape
            )
            .clickable { onSelect() }
            .pointerInput(widget.id) {
                detectDragGestures(
                    onDragStart = { onSelect() },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragDelta(dragAmount.x, dragAmount.y)
                    }
                )
            }
            .padding(4.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val icon = IconRegistry.get(widget.icon) ?: when (widget.type) {
                WidgetType.TOUCHPAD -> Icons.Rounded.TouchApp
                else -> null
            }
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            val title = widget.label.ifBlank {
                when (widget.type) {
                    WidgetType.TOUCHPAD -> "Тачпад"
                    WidgetType.DPAD -> "D-Pad"
                    WidgetType.SCROLL_STRIP -> "Скролл"
                    WidgetType.KEYBOARD_TRIGGER -> "Клава"
                    WidgetType.BUTTON -> widget.action?.describe() ?: "Кнопка"
                }
            }
            Text(
                text = title,
                color = fgColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (isSelected) {
                Text(
                    text = "${widget.colSpan}×${widget.rowSpan}",
                    color = scheme.primary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(scheme.primary)
                    .pointerInput(widget.id) {
                        detectDragGestures(
                            onDragEnd = { onResizeEnd() },
                            onDragCancel = { onResizeEnd() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onResizeDelta(dragAmount.x, dragAmount.y)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = "Размер",
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun EditorBottomToolbar(
    selectedWidget: DeckWidget?,
    onAddWidget: () -> Unit,
    onEditGridSettings: () -> Unit,
    onConfigureWidget: () -> Unit,
    onDuplicateWidget: () -> Unit,
    onDeleteWidget: () -> Unit,
    onResizeStep: (dCol: Int, dRow: Int) -> Unit,
    onDone: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    Surface(
        color = scheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(0.8.dp, scheme.outlineVariant, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (selectedWidget != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedWidget.label.ifBlank { selectedWidget.type.name },
                            color = scheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedWidget.action?.describe()
                                ?: "${selectedWidget.colSpan}×${selectedWidget.rowSpan} @ (${selectedWidget.col},${selectedWidget.row})",
                            color = scheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TinyStepChip("W-") { onResizeStep(-1, 0) }
                        Spacer(Modifier.width(3.dp))
                        TinyStepChip("W+") { onResizeStep(1, 0) }
                        Spacer(Modifier.width(6.dp))
                        TinyStepChip("H-") { onResizeStep(0, -1) }
                        Spacer(Modifier.width(3.dp))
                        TinyStepChip("H+") { onResizeStep(0, 1) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onConfigureWidget,
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primaryContainer,
                            contentColor = scheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_configure), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = onDuplicateWidget) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Копия", tint = scheme.onSurface)
                    }
                    IconButton(onClick = onDeleteWidget) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Удалить", tint = DeckColors.RoseDanger)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onAddWidget,
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primaryContainer,
                            contentColor = scheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.btn_add_widget), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onEditGridSettings,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.surfaceContainerHigh,
                            contentColor = scheme.onSurface
                        )
                    ) {
                        Icon(Icons.Rounded.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.btn_grid), fontSize = 13.sp)
                    }
                    Button(
                        onClick = onDone,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        )
                    ) {
                        Text(stringResource(R.string.btn_done), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TinyStepChip(text: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(scheme.surfaceContainerHigh)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(text, color = scheme.onSurface, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
