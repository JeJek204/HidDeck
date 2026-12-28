package com.hiddeck.app.hid

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.hiddeck.app.HidDeckApp
import com.hiddeck.app.MainActivity
import com.hiddeck.app.R

class HidQuickTileService : TileService() {
    companion object {
        fun requestUpdate(context: Context) {
            try {
                requestListeningState(
                    context,
                    ComponentName(context, HidQuickTileService::class.java)
                )
            } catch (_: Exception) {}
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val app = application as? HidDeckApp
        val controller = app?.hidController
        val state = controller?.state?.value

        // If not connected yet, kick off background HID init + reconnect to last device while opening UI
        if (controller != null && state != null && state.status != HidConnectionStatus.CONNECTED) {
            controller.initialize()
            val lastAddr = controller.getLastConnectedAddress()
            if (lastAddr != null && state.status == HidConnectionStatus.READY) {
                controller.connect(lastAddr)
            }
        }

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = PendingIntent.getActivity(
                this,
                0,
                launchIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            startActivityAndCollapse(pi)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(launchIntent)
        }
        refreshTile()
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val app = application as? HidDeckApp
        val state = app?.hidController?.state?.value

        when (state?.status) {
            HidConnectionStatus.CONNECTED -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "HidDeck"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = state.connectedDeviceName ?: getString(R.string.status_connected)
                }
            }
            HidConnectionStatus.CONNECTING -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "HidDeck"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = getString(R.string.status_connecting)
                }
            }
            else -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "HidDeck"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = getString(R.string.tile_subtitle_idle)
                }
            }
        }
        tile.updateTile()
    }
}
