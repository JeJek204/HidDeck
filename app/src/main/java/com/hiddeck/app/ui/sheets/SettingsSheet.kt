package com.hiddeck.app.ui.sheets

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hiddeck.app.R
import com.hiddeck.app.data.DonateConfig
import com.hiddeck.app.data.SettingsRepository
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settingsRepository: SettingsRepository,
    onResetPresets: () -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val settings by settingsRepository.settings.collectAsState()

    fun openUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {}
    }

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
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                color = scheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.setting_touchpad_sens), color = scheme.onSurface, fontSize = 14.sp)
                Text("${(settings.touchpadSensitivity * 100).roundToInt()}%", color = scheme.primary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = settings.touchpadSensitivity,
                onValueChange = { v -> settingsRepository.update { it.copy(touchpadSensitivity = v) } },
                valueRange = 0.4f..3.0f,
                colors = SliderDefaults.colors(thumbColor = scheme.primary, activeTrackColor = scheme.primary)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.setting_scroll_speed), color = scheme.onSurface, fontSize = 14.sp)
                Text("${(settings.scrollSpeed * 100).roundToInt()}%", color = scheme.primary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = settings.scrollSpeed,
                onValueChange = { v -> settingsRepository.update { it.copy(scrollSpeed = v) } },
                valueRange = 0.4f..3.0f,
                colors = SliderDefaults.colors(thumbColor = scheme.primary, activeTrackColor = scheme.primary)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.setting_air_mouse_sens), color = scheme.onSurface, fontSize = 14.sp)
                Text("${(settings.airMouseSensitivity * 100).roundToInt()}%", color = scheme.primary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = settings.airMouseSensitivity,
                onValueChange = { v -> settingsRepository.update { it.copy(airMouseSensitivity = v) } },
                valueRange = 0.4f..3.0f,
                colors = SliderDefaults.colors(thumbColor = scheme.primary, activeTrackColor = scheme.primary)
            )

            Spacer(Modifier.height(6.dp))

            SettingsSwitchRow(
                title = stringResource(R.string.setting_spen_draw),
                checked = settings.sPenDrawMode,
                onCheckedChange = { v -> settingsRepository.update { it.copy(sPenDrawMode = v) } }
            )
            SettingsSwitchRow(
                title = stringResource(R.string.setting_natural_scroll),
                checked = settings.naturalScroll,
                onCheckedChange = { v -> settingsRepository.update { it.copy(naturalScroll = v) } }
            )
            SettingsSwitchRow(
                title = stringResource(R.string.setting_haptics),
                checked = settings.hapticFeedback,
                onCheckedChange = { v -> settingsRepository.update { it.copy(hapticFeedback = v) } }
            )
            SettingsSwitchRow(
                title = stringResource(R.string.setting_keep_screen),
                checked = settings.keepScreenOn,
                onCheckedChange = { v -> settingsRepository.update { it.copy(keepScreenOn = v) } }
            )
            SettingsSwitchRow(
                title = stringResource(R.string.setting_auto_reconnect),
                checked = settings.autoReconnect,
                onCheckedChange = { v -> settingsRepository.update { it.copy(autoReconnect = v) } }
            )

            Spacer(Modifier.height(14.dp))

            // Clean, non-intrusive Monet Donation Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(scheme.primaryContainer.copy(alpha = 0.55f))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.donate_title),
                        color = scheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.donate_subtitle),
                    color = scheme.onPrimaryContainer.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { openUrl(DonateConfig.KOFI_URL) },
                        modifier = Modifier.weight(1.3f),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        )
                    ) {
                        Text(stringResource(R.string.donate_btn_kofi), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { openUrl(DonateConfig.GITHUB_URL) },
                        modifier = Modifier.weight(1f),
                        shape = CircleShape
                    ) {
                        Text(stringResource(R.string.donate_btn_github), fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = scheme.outlineVariant)
            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    onResetPresets()
                    onDismiss()
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_reset_presets), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = scheme.onSurface, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
