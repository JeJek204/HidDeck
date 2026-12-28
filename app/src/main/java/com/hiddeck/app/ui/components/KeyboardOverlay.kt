package com.hiddeck.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hiddeck.app.R
import com.hiddeck.app.hid.BluetoothHidController
import com.hiddeck.app.hid.HidKeyCodes
import com.hiddeck.app.hid.HidModifiers
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyboardOverlaySheet(
    hidController: BluetoothHidController,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val btState by hidController.state.collectAsState()
    var liveMode by remember { mutableStateOf(true) }

    val sentinel = "\u200B"
    var liveField by remember {
        mutableStateOf(TextFieldValue(text = sentinel, selection = TextRange(1)))
    }
    var batchText by remember { mutableStateOf("") }
    var lastSentPreview by remember { mutableStateOf("") }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(liveMode) {
        delay(120L)
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    ModalBottomSheet(
        onDismissRequest = {
            hidController.clearStickyModifiers()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.kb_title),
                    color = scheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                IconButton(onClick = {
                    hidController.clearStickyModifiers()
                    onDismiss()
                }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Закрыть", tint = scheme.onSurfaceVariant)
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = liveMode,
                    onClick = { liveMode = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text(stringResource(R.string.kb_mode_live))
                }
                SegmentedButton(
                    selected = !liveMode,
                    onClick = { liveMode = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text(stringResource(R.string.kb_mode_batch))
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val mods = listOf(
                    HidModifiers.LEFT_CTRL to "Ctrl",
                    HidModifiers.LEFT_ALT to "Alt",
                    HidModifiers.LEFT_SHIFT to "Shift",
                    HidModifiers.LEFT_GUI to "Super"
                )
                mods.forEach { (bit, label) ->
                    val selected = (btState.activeModifiers and bit) != 0
                    FilterChip(
                        selected = selected,
                        onClick = { hidController.toggleStickyModifier(bit) },
                        shape = CircleShape,
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = scheme.primaryContainer,
                            selectedLabelColor = scheme.onPrimaryContainer
                        )
                    )
                }
                QuickKeyChip("Esc") { hidController.tapKey(HidKeyCodes.ESC) }
                QuickKeyChip("Tab") { hidController.tapKey(HidKeyCodes.TAB) }
                QuickKeyChip("Enter") { hidController.tapKey(HidKeyCodes.ENTER) }
                QuickKeyChip("Bksp") { hidController.tapKey(HidKeyCodes.BACKSPACE) }
                QuickKeyChip("RU/EN") {
                    hidController.tapKey(HidKeyCodes.NONE, HidModifiers.LEFT_ALT or HidModifiers.LEFT_SHIFT)
                }
            }

            Spacer(Modifier.height(10.dp))

            if (liveMode) {
                OutlinedTextField(
                    value = liveField,
                    onValueChange = { newVal ->
                        val text = newVal.text
                        if (text.isEmpty()) {
                            hidController.tapKey(HidKeyCodes.BACKSPACE)
                            lastSentPreview = lastSentPreview.dropLast(1)
                            liveField = TextFieldValue(sentinel, TextRange(1))
                        } else if (text.startsWith(sentinel) && text.length > 1) {
                            val typed = text.removePrefix(sentinel)
                            if (typed.length == 1) {
                                hidController.sendChar(typed[0])
                            } else {
                                hidController.sendText(typed)
                            }
                            lastSentPreview = (lastSentPreview + typed).takeLast(48)
                            liveField = TextFieldValue(sentinel, TextRange(1))
                        } else if (text != sentinel) {
                            hidController.sendText(text.replace(sentinel, ""))
                            lastSentPreview = (lastSentPreview + text.replace(sentinel, "")).takeLast(48)
                            liveField = TextFieldValue(sentinel, TextRange(1))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    placeholder = { Text(stringResource(R.string.kb_live_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            hidController.tapKey(HidKeyCodes.ENTER)
                            lastSentPreview = ""
                        }
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                if (lastSentPreview.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.kb_sent_prefix, lastSentPreview),
                        color = scheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            } else {
                OutlinedTextField(
                    value = batchText,
                    onValueChange = { batchText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    placeholder = { Text(stringResource(R.string.kb_batch_placeholder)) },
                    maxLines = 3,
                    shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (batchText.isNotEmpty()) {
                                hidController.sendText(batchText)
                                batchText = ""
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                        Spacer(Modifier.padding(4.dp))
                        Text(stringResource(R.string.kb_send_text), fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = {
                            if (batchText.isNotEmpty()) {
                                hidController.sendText(batchText + "\n")
                                batchText = ""
                            } else {
                                hidController.tapKey(HidKeyCodes.ENTER)
                            }
                        },
                        shape = CircleShape
                    ) {
                        Text("+ Enter")
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.kb_hint),
                color = scheme.onSurfaceVariant.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun QuickKeyChip(label: String, onClick: () -> Unit) {
    FilterChip(
        selected = false,
        onClick = onClick,
        shape = CircleShape,
        label = { Text(label, fontSize = 12.sp) }
    )
}
