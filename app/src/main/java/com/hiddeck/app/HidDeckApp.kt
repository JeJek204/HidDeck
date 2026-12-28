package com.hiddeck.app

import android.app.Application
import com.hiddeck.app.data.LayoutRepository
import com.hiddeck.app.data.SettingsRepository
import com.hiddeck.app.hid.AirMouseController
import com.hiddeck.app.hid.BluetoothHidController

class HidDeckApp : Application() {
    lateinit var hidController: BluetoothHidController
        private set
    lateinit var layoutRepository: LayoutRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var airMouseController: AirMouseController
        private set

    override fun onCreate() {
        super.onCreate()
        hidController = BluetoothHidController(this)
        layoutRepository = LayoutRepository(this)
        settingsRepository = SettingsRepository(this)
        airMouseController = AirMouseController(this, hidController) {
            settingsRepository.settings.value.airMouseSensitivity
        }
    }
}
