package com.hiddeck.app.ui.sheets

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsBluetooth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hiddeck.app.R
import com.hiddeck.app.hid.BluetoothHidController
import com.hiddeck.app.hid.HidConnectionStatus
import com.hiddeck.app.ui.theme.DeckColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevicesSheet(
    hidController: BluetoothHidController,
    onRequestPermissions: () -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val state by hidController.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        hidController.refreshBondedDevices()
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
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.devices_title),
                    color = scheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
                IconButton(onClick = { hidController.initialize() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Обновить", tint = scheme.primary)
                }
            }

            if (state.status == HidConnectionStatus.PERMISSION_NEEDED) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onRequestPermissions,
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = scheme.primary, contentColor = scheme.onPrimary)
                ) {
                    Text(stringResource(R.string.btn_grant_bt))
                }
                Spacer(Modifier.height(12.dp))
            }

            if (state.status == HidConnectionStatus.BLUETOOTH_OFF) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        context.startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = DeckColors.AmberWarn)
                ) {
                    Text(stringResource(R.string.btn_enable_bt), color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }

            if (state.lastError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeckColors.RoseContainer)
                        .padding(12.dp)
                ) {
                    Text(state.lastError ?: "", color = DeckColors.RoseOnContainer, fontSize = 12.sp)
                }
                Spacer(Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.BluetoothSearching, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_discoverable), fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.SettingsBluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_bt_settings), fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.devices_hint),
                color = scheme.onSurfaceVariant,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(14.dp))

            if (state.bondedDevices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(scheme.surfaceContainer)
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.devices_empty), color = scheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.bondedDevices, key = { it.address }) { dev ->
                        val isConn = dev.isConnected && state.status == HidConnectionStatus.CONNECTED
                        val isConnecting = state.connectedDeviceAddress == dev.address && state.status == HidConnectionStatus.CONNECTING

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isConn) DeckColors.EmeraldContainer else scheme.surfaceContainer)
                                .border(
                                    0.8.dp,
                                    if (isConn) DeckColors.EmeraldOk.copy(alpha = 0.6f) else scheme.outlineVariant,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    if (isConn) hidController.disconnect()
                                    else hidController.connect(dev.address)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isConn) DeckColors.EmeraldOk.copy(alpha = 0.22f) else scheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isConn) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
                                    contentDescription = null,
                                    tint = if (isConn) DeckColors.EmeraldOk else scheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dev.name,
                                    color = if (isConn) DeckColors.EmeraldOnContainer else scheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = when {
                                        isConn -> stringResource(R.string.device_connected_sub)
                                        isConnecting -> stringResource(R.string.status_connecting)
                                        else -> dev.address
                                    },
                                    color = if (isConn) DeckColors.EmeraldOk else scheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                            if (isConn) {
                                IconButton(onClick = { hidController.disconnect() }) {
                                    Icon(Icons.Rounded.LinkOff, contentDescription = "Отключить", tint = DeckColors.RoseDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
