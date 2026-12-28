package com.hiddeck.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.hiddeck.app.ui.HidDeckRoot
import com.hiddeck.app.ui.theme.HidDeckTheme

class MainActivity : ComponentActivity() {
    private val app by lazy { application as HidDeckApp }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        app.hidController.initialize()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        requestRuntimePermissionsIfNeeded()
        app.hidController.initialize()

        setContent {
            val settings by app.settingsRepository.settings.collectAsState()

            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            HidDeckTheme {
                HidDeckRoot(
                    hidController = app.hidController,
                    airMouseController = app.airMouseController,
                    layoutRepository = app.layoutRepository,
                    settingsRepository = app.settingsRepository,
                    onRequestBtPermissions = { requestRuntimePermissionsIfNeeded(force = true) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        app.hidController.initialize()
        app.hidController.refreshBondedDevices()
    }

    override fun onPause() {
        super.onPause()
        app.airMouseController.stop()
    }

    private fun requestRuntimePermissionsIfNeeded(force: Boolean = false) {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            needed += Manifest.permission.BLUETOOTH_CONNECT
            needed += Manifest.permission.BLUETOOTH_SCAN
            needed += Manifest.permission.BLUETOOTH_ADVERTISE
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }
        if (needed.isNotEmpty() && (force || !app.hidController.hasBluetoothPermissions())) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }
}
