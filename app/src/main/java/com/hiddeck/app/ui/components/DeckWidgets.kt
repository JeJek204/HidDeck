package com.hiddeck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hiddeck.app.R
import com.hiddeck.app.data.AppSettings
import com.hiddeck.app.hid.BluetoothHidController
import com.hiddeck.app.hid.HidConsumerCodes
import com.hiddeck.app.hid.HidKeyCodes
import com.hiddeck.app.hid.HidMouseButtons
import com.hiddeck.app.model.DeckWidget
import com.hiddeck.app.model.HidAction
import com.hiddeck.app.model.WidgetType
import com.hiddeck.app.ui.theme.DeckColors
import com.hiddeck.app.ui.theme.resolveWidgetTonalColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.truncate

@Composable
fun LiveDeckWidget(
    widget: DeckWidget,
    hidController: BluetoothHidController,
    settings: AppSettings,
    onOpenKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (widget.type) {
        WidgetType.TOUCHPAD -> TouchpadSurface(
            label = widget.label,
            hidController = hidController,
            settings = settings,
            modifier = modifier
        )
        WidgetType.SCROLL_STRIP -> ScrollStripSurface(
            horizontal = widget.horizontal,
            hidController = hidController,
            settings = settings,
            modifier = modifier
        )
        WidgetType.DPAD -> DPadSurface(
            centerLabel = widget.label.ifBlank { "OK" },
            useConsumer = widget.useConsumerDpad,
            hidController = hidController,
            settings = settings,
            modifier = modifier
        )
        WidgetType.KEYBOARD_TRIGGER -> DeckActionButton(
            widget = widget.copy(action = HidAction.OpenKeyboard),
            hidController = hidController,
            settings = settings,
            onOpenKeyboard = onOpenKeyboard,
            modifier = modifier
        )
        WidgetType.BUTTON -> DeckActionButton(
            widget = widget,
            hidController = hidController,
            settings = settings,
            onOpenKeyboard = onOpenKeyboard,
            modifier = modifier
        )
    }
}

@Composable
fun DeckActionButton(
    widget: DeckWidget,
    hidController: BluetoothHidController,
    settings: AppSettings,
    onOpenKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentWidget by rememberUpdatedState(widget)
    val currentSettings by rememberUpdatedState(settings)
    var isPressed by remember { mutableStateOf(false) }

    val (baseBg, contentColor) = resolveWidgetTonalColors(widget.colorHex, scheme)
    val pressedBg = lerp(baseBg, scheme.primary, 0.24f)

    val bgColor by animateColorAsState(
        targetValue = if (isPressed) pressedBg else baseBg,
        label = "btnBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) scheme.primary.copy(alpha = 0.7f) else scheme.outlineVariant.copy(alpha = 0.7f),
        label = "btnBorder"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow * 2.2f),
        label = "btnScale"
    )

    // Signature One UI squircle/pill corners
    val corner = if (widget.colSpan <= 2 && widget.rowSpan <= 2) 18.dp else 22.dp
    val shape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(bgColor)
            .border(0.8.dp, borderColor, shape)
            .pointerInput(widget.id) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    if (currentSettings.hapticFeedback) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    val action = currentWidget.action
                    var repeatJob: Job? = null

                    if (action == HidAction.OpenKeyboard) {
                        // Trigger on release
                    } else if (action != null) {
                        if (currentWidget.repeatOnHold) {
                            hidController.performActionTap(action)
                            repeatJob = scope.launch {
                                delay(360L)
                                while (true) {
                                    hidController.performActionTap(action)
                                    if (currentSettings.hapticFeedback) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    delay(85L)
                                }
                            }
                        } else {
                            hidController.performActionDown(action)
                        }
                    }

                    val up = waitForUpOrCancellation()
                    repeatJob?.cancel()
                    isPressed = false

                    if (action == HidAction.OpenKeyboard) {
                        if (up != null) onOpenKeyboard()
                    } else if (action != null && !currentWidget.repeatOnHold) {
                        hidController.performActionUp(action)
                    }
                }
            }
            .padding(horizontal = 5.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val iconVec = IconRegistry.get(widget.icon)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (iconVec != null) {
                Icon(
                    imageVector = iconVec,
                    contentDescription = widget.label,
                    tint = contentColor,
                    modifier = Modifier.size(
                        when {
                            widget.label.isBlank() -> 22.dp
                            widget.colSpan <= 2 -> 16.dp
                            else -> 20.dp
                        }
                    )
                )
            }
            if (widget.label.isNotBlank()) {
                if (iconVec != null) Spacer(Modifier.height(1.dp))
                Text(
                    text = widget.label,
                    color = contentColor,
                    fontSize = if (widget.colSpan <= 2) 10.sp else 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    lineHeight = 12.sp
                )
            }
        }
    }
}

@Composable
fun TouchpadSurface(
    label: String,
    hidController: BluetoothHidController,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val currentSettings by rememberUpdatedState(settings)
    var activeFingers by remember { mutableStateOf(0) }
    var isDraggingLmb by remember { mutableStateOf(false) }
    var isEdgeScrolling by remember { mutableStateOf(false) }
    var stylusHoverPos by remember { mutableStateOf<Offset?>(null) }
    var stylusDrawing by remember { mutableStateOf(false) }
    var stylusRmbHeld by remember { mutableStateOf(false) }

    val shape = RoundedCornerShape(28.dp)
    val borderColor by animateColorAsState(
        targetValue = when {
            stylusDrawing || isDraggingLmb -> DeckColors.EmeraldOk
            stylusHoverPos != null -> scheme.tertiary
            isEdgeScrolling -> scheme.primary
            activeFingers >= 2 -> scheme.secondary
            activeFingers == 1 -> scheme.primary.copy(alpha = 0.85f)
            else -> scheme.outlineVariant
        },
        label = "padBorder"
    )
    val surfaceBg = lerp(DeckColors.AmoledBlack, scheme.surfaceContainer, 0.48f)
    val dotColor = scheme.onSurface.copy(alpha = 0.08f)
    val pillTrackColor = if (isEdgeScrolling) scheme.primary.copy(alpha = 0.2f) else scheme.surfaceContainer
    val pillTickColor = if (isEdgeScrolling) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .clip(shape)
            .background(surfaceBg)
            .border(1.2.dp, borderColor, shape)
            // Dedicated S Pen Air Hover + Barrel Button tracking (no screen touch needed!)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var lastHoverPos: Offset? = null
                    var hRemX = 0f
                    var hRemY = 0f
                    var hoverRmbDown = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val stylusChange = event.changes.firstOrNull {
                            it.type == PointerType.Stylus || it.type == PointerType.Eraser
                        }
                        if (stylusChange != null && !stylusChange.pressed) {
                            when (event.type) {
                                PointerEventType.Enter -> {
                                    lastHoverPos = stylusChange.position
                                    stylusHoverPos = stylusChange.position
                                }
                                PointerEventType.Move -> {
                                    val pos = stylusChange.position
                                    stylusHoverPos = pos
                                    val prev = lastHoverPos
                                    if (prev != null) {
                                        val gain = currentSettings.touchpadSensitivity * 1.15f
                                        hRemX += (pos.x - prev.x) * gain
                                        hRemY += (pos.y - prev.y) * gain
                                        val sx = truncate(hRemX).toInt()
                                        val sy = truncate(hRemY).toInt()
                                        if (sx != 0 || sy != 0) {
                                            hRemX -= sx
                                            hRemY -= sy
                                            hidController.mouseMove(sx, sy)
                                        }
                                    }
                                    lastHoverPos = pos

                                    // S Pen barrel button while hovering -> Right Click!
                                    val barrelDown = event.buttons.isSecondaryPressed || event.buttons.isTertiaryPressed
                                    if (barrelDown && !hoverRmbDown) {
                                        hoverRmbDown = true
                                        stylusRmbHeld = true
                                        hidController.mouseButtonDown(HidMouseButtons.RIGHT)
                                    } else if (!barrelDown && hoverRmbDown) {
                                        hoverRmbDown = false
                                        stylusRmbHeld = false
                                        hidController.mouseButtonUp(HidMouseButtons.RIGHT)
                                    }
                                }
                                PointerEventType.Exit -> {
                                    lastHoverPos = null
                                    stylusHoverPos = null
                                    if (hoverRmbDown) {
                                        hoverRmbDown = false
                                        stylusRmbHeld = false
                                        hidController.mouseButtonUp(HidMouseButtons.RIGHT)
                                    }
                                }
                                else -> Unit
                            }
                        } else if (stylusChange != null && stylusChange.pressed) {
                            // Finger/tip touched down — clear hover reticle
                            lastHoverPos = null
                            stylusHoverPos = null
                            if (hoverRmbDown) {
                                hoverRmbDown = false
                                stylusRmbHeld = false
                                hidController.mouseButtonUp(HidMouseButtons.RIGHT)
                            }
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                var lastSingleTapUpTime = 0L
                val edgeStripWidthPx = 30.dp.toPx()

                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    val downTime = System.currentTimeMillis()
                    val isStylus = firstDown.type == PointerType.Stylus || firstDown.type == PointerType.Eraser
                    val startedInEdge = !isStylus && firstDown.position.x >= (size.width - edgeStripWidthPx)

                    if (startedInEdge) {
                        isEdgeScrolling = true
                        var edgeAcc = 0f
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.pressed } ?: break
                                val dy = change.positionChange().y
                                change.consume()
                                val dir = if (currentSettings.naturalScroll) 1f else -1f
                                edgeAcc += dy * currentSettings.scrollSpeed * 0.085f * dir
                                val step = truncate(edgeAcc).toInt()
                                if (step != 0) {
                                    edgeAcc -= step
                                    hidController.mouseMove(0, 0, wheel = step, hWheel = 0)
                                }
                            }
                        } finally {
                            isEdgeScrolling = false
                        }
                        return@awaitEachGesture
                    }

                    // S Pen direct touch mode: tip down = LMB (or RMB if barrel button held) + precision drag/draw!
                    if (isStylus) {
                        var remX = 0f
                        var remY = 0f
                        var heldBtn = 0
                        var totalTravel = 0f
                        stylusDrawing = currentSettings.sPenDrawMode

                        if (currentSettings.sPenDrawMode) {
                            heldBtn = HidMouseButtons.LEFT
                            hidController.mouseButtonDown(heldBtn)
                            if (currentSettings.hapticFeedback) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.pressed } ?: break
                                val barrelDown = event.buttons.isSecondaryPressed || event.buttons.isTertiaryPressed
                                if (barrelDown && heldBtn != HidMouseButtons.RIGHT) {
                                    if (heldBtn != 0) hidController.mouseButtonUp(heldBtn)
                                    heldBtn = HidMouseButtons.RIGHT
                                    stylusRmbHeld = true
                                    hidController.mouseButtonDown(heldBtn)
                                }

                                val delta = change.positionChange()
                                if (delta != Offset.Zero) {
                                    totalTravel += hypot(delta.x, delta.y)
                                    val gain = currentSettings.touchpadSensitivity * 1.15f
                                    remX += delta.x * gain
                                    remY += delta.y * gain
                                    val sx = truncate(remX).toInt()
                                    val sy = truncate(remY).toInt()
                                    if (sx != 0 || sy != 0) {
                                        remX -= sx
                                        remY -= sy
                                        hidController.mouseMove(sx, sy)
                                    }
                                    change.consume()
                                }
                            }
                            if (!currentSettings.sPenDrawMode && totalTravel < 14f) {
                                hidController.tapMouseButton(HidMouseButtons.LEFT)
                                if (currentSettings.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        } finally {
                            stylusDrawing = false
                            stylusRmbHeld = false
                            if (heldBtn != 0) {
                                hidController.mouseButtonUp(heldBtn)
                            }
                        }
                        return@awaitEachGesture
                    }

                    var maxPointers = 1
                    var totalTravel = 0f
                    var remX = 0f
                    var remY = 0f
                    var remScrollY = 0f
                    var remScrollX = 0f

                    val holdingDrag = (downTime - lastSingleTapUpTime) < 260L
                    if (holdingDrag) {
                        isDraggingLmb = true
                        hidController.mouseButtonDown(HidMouseButtons.LEFT)
                        if (currentSettings.hapticFeedback) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }

                    activeFingers = 1
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            activeFingers = pressed.size
                            if (pressed.isEmpty()) break

                            if (pressed.size > maxPointers) {
                                maxPointers = pressed.size
                                if (holdingDrag && maxPointers > 1) {
                                    isDraggingLmb = false
                                    hidController.mouseButtonUp(HidMouseButtons.LEFT)
                                }
                            }

                            if (pressed.size == 1 && maxPointers == 1) {
                                val delta = pressed[0].positionChange()
                                if (delta != Offset.Zero) {
                                    val dist = hypot(delta.x, delta.y)
                                    totalTravel += dist
                                    val accel = 1f + min(dist * 0.035f, 1.35f)
                                    val gain = currentSettings.touchpadSensitivity * accel
                                    remX += delta.x * gain
                                    remY += delta.y * gain
                                    val sendX = truncate(remX).toInt()
                                    val sendY = truncate(remY).toInt()
                                    if (sendX != 0 || sendY != 0) {
                                        remX -= sendX
                                        remY -= sendY
                                        hidController.mouseMove(sendX, sendY)
                                    }
                                    pressed[0].consume()
                                }
                            } else if (pressed.size >= 2) {
                                var avgDx = 0f
                                var avgDy = 0f
                                pressed.forEach {
                                    val d = it.positionChange()
                                    avgDx += d.x
                                    avgDy += d.y
                                    it.consume()
                                }
                                avgDx /= pressed.size
                                avgDy /= pressed.size
                                totalTravel += hypot(avgDx, avgDy)

                                val scrollDir = if (currentSettings.naturalScroll) 1f else -1f
                                val factor = currentSettings.scrollSpeed * 0.055f
                                remScrollY += avgDy * factor * scrollDir
                                remScrollX += avgDx * factor * -scrollDir

                                val wy = truncate(remScrollY).toInt()
                                val wx = truncate(remScrollX).toInt()
                                if (wy != 0 || wx != 0) {
                                    remScrollY -= wy
                                    remScrollX -= wx
                                    hidController.mouseMove(0, 0, wheel = wy, hWheel = wx)
                                }
                            }
                        }

                        val elapsed = System.currentTimeMillis() - downTime
                        val isQuickTap = totalTravel < 16f && elapsed < 240L

                        if (holdingDrag) {
                            if (isDraggingLmb) {
                                isDraggingLmb = false
                                hidController.mouseButtonUp(HidMouseButtons.LEFT)
                            }
                            lastSingleTapUpTime = 0L
                        } else if (isQuickTap) {
                            if (maxPointers == 1) {
                                hidController.tapMouseButton(HidMouseButtons.LEFT)
                                lastSingleTapUpTime = System.currentTimeMillis()
                                if (currentSettings.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            } else if (maxPointers == 2) {
                                hidController.tapMouseButton(HidMouseButtons.RIGHT)
                                if (currentSettings.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            } else if (maxPointers >= 3) {
                                hidController.tapMouseButton(HidMouseButtons.MIDDLE)
                                if (currentSettings.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        }
                    } finally {
                        activeFingers = 0
                        if (isDraggingLmb) {
                            isDraggingLmb = false
                            hidController.mouseButtonUp(HidMouseButtons.LEFT)
                        }
                    }
                }
            }
    ) {
        // Minimal AMOLED dot matrix + sleek One UI floating capsule scroll strip on right edge
        Canvas(modifier = Modifier.fillMaxSize()) {
            val edgeW = 28.dp.toPx()
            val stripLeft = size.width - edgeW + 4.dp.toPx()
            val stripW = edgeW - 10.dp.toPx()
            val stripTop = 18.dp.toPx()
            val stripHeight = (size.height - 36.dp.toPx()).coerceAtLeast(24.dp.toPx())

            // Subtle micro-dots in main area
            val step = 30.dp.toPx()
            var y = step
            while (y < size.height - 16.dp.toPx()) {
                var x = step
                while (x < stripLeft - 10.dp.toPx()) {
                    drawCircle(
                        color = dotColor,
                        radius = 1.25.dp.toPx(),
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }

            // One UI rounded pill scroll track on right edge
            drawRoundRect(
                color = pillTrackColor,
                topLeft = Offset(stripLeft, stripTop),
                size = Size(stripW, stripHeight),
                cornerRadius = CornerRadius(stripW / 2f, stripW / 2f)
            )

            // Tactile ticks inside pill
            val centerX = stripLeft + stripW / 2f
            val tickStep = 15.dp.toPx()
            var ty = stripTop + 16.dp.toPx()
            while (ty < stripTop + stripHeight - 16.dp.toPx()) {
                drawLine(
                    color = pillTickColor,
                    start = Offset(centerX - 3.5.dp.toPx(), ty),
                    end = Offset(centerX + 3.5.dp.toPx(), ty),
                    strokeWidth = 1.6.dp.toPx()
                )
                ty += tickStep
            }
            // Subtle S Pen hover reticle
            stylusHoverPos?.let { pos ->
                drawCircle(
                    color = scheme.primary.copy(alpha = 0.25f),
                    radius = 16.dp.toPx(),
                    center = pos
                )
                drawCircle(
                    color = scheme.primary,
                    radius = 4.dp.toPx(),
                    center = pos
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when {
                    stylusRmbHeld -> stringResource(R.string.pad_state_spen_rmb)
                    stylusDrawing -> stringResource(R.string.pad_state_spen_draw)
                    stylusHoverPos != null -> stringResource(R.string.pad_state_spen_hover)
                    isEdgeScrolling -> stringResource(R.string.pad_state_scroll)
                    isDraggingLmb -> stringResource(R.string.pad_state_drag)
                    activeFingers >= 2 -> stringResource(R.string.pad_state_two_finger)
                    else -> label.ifBlank { stringResource(R.string.pad_label_default) }
                },
                color = if (isEdgeScrolling || activeFingers > 0 || stylusHoverPos != null || stylusDrawing) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.6f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            if (activeFingers == 0 && !isDraggingLmb && !isEdgeScrolling && stylusHoverPos == null && !stylusDrawing) {
                Text(
                    text = stringResource(R.string.pad_hint),
                    color = scheme.onSurfaceVariant.copy(alpha = 0.35f),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ScrollStripSurface(
    horizontal: Boolean,
    hidController: BluetoothHidController,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val currentSettings by rememberUpdatedState(settings)
    var active by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(22.dp)
    val borderColor by animateColorAsState(
        targetValue = if (active) scheme.primary else scheme.outlineVariant,
        label = "scrollBorder"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(lerp(DeckColors.AmoledBlack, scheme.surfaceContainer, 0.48f))
            .border(1.dp, borderColor, shape)
            .pointerInput(horizontal) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    active = true
                    var acc = 0f
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.pressed } ?: break
                            val delta = change.positionChange()
                            change.consume()
                            val raw = if (horizontal) delta.x else delta.y
                            val dir = if (currentSettings.naturalScroll) 1f else -1f
                            acc += raw * currentSettings.scrollSpeed * 0.08f * dir
                            val step = truncate(acc).toInt()
                            if (step != 0) {
                                acc -= step
                                if (horizontal) {
                                    hidController.mouseMove(0, 0, wheel = 0, hWheel = -step)
                                } else {
                                    hidController.mouseMove(0, 0, wheel = step, hWheel = 0)
                                }
                            }
                        }
                    } finally {
                        active = false
                    }
                }
            }
    ) {
        val tickColor = if (active) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.35f)
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (horizontal) {
                val step = 12.dp.toPx()
                var x = step
                while (x < size.width - step * 0.5f) {
                    drawLine(
                        color = tickColor,
                        start = Offset(x, size.height * 0.3f),
                        end = Offset(x, size.height * 0.7f),
                        strokeWidth = 2.dp.toPx()
                    )
                    x += step
                }
            } else {
                val step = 12.dp.toPx()
                var y = step
                while (y < size.height - step * 0.5f) {
                    drawLine(
                        color = tickColor,
                        start = Offset(size.width * 0.28f, y),
                        end = Offset(size.width * 0.72f, y),
                        strokeWidth = 2.dp.toPx()
                    )
                    y += step
                }
            }
        }
    }
}

@Composable
fun DPadSurface(
    centerLabel: String,
    useConsumer: Boolean,
    hidController: BluetoothHidController,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val upAction = if (useConsumer) HidAction.ConsumerPress(HidConsumerCodes.MENU_UP) else HidAction.KeyPress(HidKeyCodes.UP_ARROW)
    val downAction = if (useConsumer) HidAction.ConsumerPress(HidConsumerCodes.MENU_DOWN) else HidAction.KeyPress(HidKeyCodes.DOWN_ARROW)
    val leftAction = if (useConsumer) HidAction.ConsumerPress(HidConsumerCodes.MENU_LEFT) else HidAction.KeyPress(HidKeyCodes.LEFT_ARROW)
    val rightAction = if (useConsumer) HidAction.ConsumerPress(HidConsumerCodes.MENU_RIGHT) else HidAction.KeyPress(HidKeyCodes.RIGHT_ARROW)
    val okAction = if (useConsumer) HidAction.ConsumerPress(HidConsumerCodes.MENU_PICK) else HidAction.KeyPress(HidKeyCodes.ENTER)

    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(lerp(DeckColors.AmoledBlack, scheme.surfaceContainer, 0.48f))
            .border(1.dp, scheme.outlineVariant, shape)
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                DPadZoneButton(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    action = upAction,
                    repeat = true,
                    hidController = hidController,
                    settings = settings,
                    modifier = Modifier.weight(1.35f).fillMaxHeight()
                )
                Spacer(Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.weight(1.25f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                DPadZoneButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    action = leftAction,
                    repeat = true,
                    hidController = hidController,
                    settings = settings,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                DPadZoneButton(
                    label = centerLabel,
                    action = okAction,
                    repeat = false,
                    accent = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    isCircle = true,
                    hidController = hidController,
                    settings = settings,
                    modifier = Modifier.weight(1.2f).fillMaxHeight()
                )
                DPadZoneButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    action = rightAction,
                    repeat = true,
                    hidController = hidController,
                    settings = settings,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                DPadZoneButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    action = downAction,
                    repeat = true,
                    hidController = hidController,
                    settings = settings,
                    modifier = Modifier.weight(1.35f).fillMaxHeight()
                )
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DPadZoneButton(
    action: HidAction,
    repeat: Boolean,
    hidController: BluetoothHidController,
    settings: AppSettings,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    label: String? = null,
    accent: Color? = null,
    contentColor: Color? = null,
    isCircle: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentSettings by rememberUpdatedState(settings)
    var pressed by remember { mutableStateOf(false) }

    val baseBg = accent ?: scheme.surfaceContainer
    val fgColor = contentColor ?: scheme.onSurface
    val shape = if (isCircle) CircleShape else RoundedCornerShape(20.dp)
    val bg by animateColorAsState(
        targetValue = if (pressed) lerp(baseBg, scheme.primary, 0.28f) else baseBg,
        label = "dpadBg"
    )
    val border by animateColorAsState(
        targetValue = if (pressed) scheme.primary else scheme.outlineVariant.copy(alpha = 0.6f),
        label = "dpadBorder"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow * 2.2f),
        label = "dpadScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(bg)
            .border(0.8.dp, border, shape)
            .pointerInput(action) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    if (currentSettings.hapticFeedback) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    var repeatJob: Job? = null
                    if (repeat) {
                        hidController.performActionTap(action)
                        repeatJob = scope.launch {
                            delay(360L)
                            while (true) {
                                hidController.performActionTap(action)
                                delay(85L)
                            }
                        }
                    } else {
                        hidController.performActionDown(action)
                    }
                    waitForUpOrCancellation()
                    repeatJob?.cancel()
                    pressed = false
                    if (!repeat) {
                        hidController.performActionUp(action)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(28.dp)
            )
        }
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                color = fgColor,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
