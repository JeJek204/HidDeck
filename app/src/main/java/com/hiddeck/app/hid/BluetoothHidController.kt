package com.hiddeck.app.hid

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.hiddeck.app.model.HidAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import kotlin.math.abs

enum class HidConnectionStatus {
    BLUETOOTH_OFF,
    PERMISSION_NEEDED,
    UNREGISTERED,
    READY,
    CONNECTING,
    CONNECTED
}

data class BondedHostInfo(
    val name: String,
    val address: String,
    val isConnected: Boolean = false
)

data class HidUiState(
    val status: HidConnectionStatus = HidConnectionStatus.UNREGISTERED,
    val connectedDeviceName: String? = null,
    val connectedDeviceAddress: String? = null,
    val bondedDevices: List<BondedHostInfo> = emptyList(),
    val lastError: String? = null,
    val activeModifiers: Int = 0
)

class BluetoothHidController(private val context: Context) {
    companion object {
        private const val TAG = "HidDeckBT"
        private const val PREFS_NAME = "hiddeck_bt_prefs"
        private const val KEY_LAST_ADDRESS = "last_device_address"
    }

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? get() = bluetoothManager.adapter
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val btExecutor = Executors.newSingleThreadExecutor()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var hidDevice: BluetoothHidDevice? = null
    private var connectedHost: BluetoothDevice? = null
    private var isAppRegistered = false
    private var receiverRegistered = false

    // Thread-safe HID report state
    private val reportLock = Any()
    private val heldKeys = LinkedHashSet<Int>()
    private var heldKeyModifiers = 0
    private var stickyModifiers = 0
    private var heldMouseButtons = 0

    private val _state = MutableStateFlow(HidUiState())
    val state: StateFlow<HidUiState> = _state.asStateFlow()

    fun hasBluetoothPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun getLastConnectedAddress(): String? = prefs.getString(KEY_LAST_ADDRESS, null)

    private val btReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val btState = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    if (btState == BluetoothAdapter.STATE_ON) {
                        initialize()
                    } else if (btState == BluetoothAdapter.STATE_OFF) {
                        connectedHost = null
                        isAppRegistered = false
                        _state.update {
                            it.copy(
                                status = HidConnectionStatus.BLUETOOTH_OFF,
                                connectedDeviceName = null,
                                connectedDeviceAddress = null
                            )
                        }
                    }
                }
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    refreshBondedDevices()
                }
            }
        }
    }

    private val hidCallback = object : BluetoothHidDevice.Callback() {
        @SuppressLint("MissingPermission")
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            Log.d(TAG, "onAppStatusChanged: registered=$registered, device=${pluggedDevice?.address}")
            isAppRegistered = registered
            if (registered) {
                _state.update {
                    it.copy(
                        status = if (connectedHost != null) HidConnectionStatus.CONNECTED else HidConnectionStatus.READY,
                        lastError = null
                    )
                }
                refreshBondedDevices()
                // If host already plugged in, reflect it
                if (pluggedDevice != null && connectedHost == null) {
                    val connState = hidDevice?.getConnectionState(pluggedDevice)
                    if (connState == BluetoothProfile.STATE_CONNECTED) {
                        onDeviceConnected(pluggedDevice)
                    }
                }
            } else {
                connectedHost = null
                _state.update {
                    it.copy(
                        status = HidConnectionStatus.UNREGISTERED,
                        connectedDeviceName = null,
                        connectedDeviceAddress = null
                    )
                }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
            Log.d(TAG, "onConnectionStateChanged: device=${device?.address}, state=$state")
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> {
                    if (device != null) {
                        onDeviceConnected(device)
                    }
                }
                BluetoothProfile.STATE_CONNECTING -> {
                    val name = safeDeviceName(device)
                    _state.update {
                        it.copy(
                            status = HidConnectionStatus.CONNECTING,
                            connectedDeviceName = name,
                            connectedDeviceAddress = device?.address,
                            lastError = null
                        )
                    }
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    if (connectedHost?.address == device?.address || connectedHost == null) {
                        connectedHost = null
                        resetHeldState()
                        HidForegroundService.stop(context)
                        HidQuickTileService.requestUpdate(context)
                        _state.update {
                            it.copy(
                                status = if (isAppRegistered) HidConnectionStatus.READY else HidConnectionStatus.UNREGISTERED,
                                connectedDeviceName = null,
                                connectedDeviceAddress = null
                            )
                        }
                    }
                    refreshBondedDevices()
                }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onGetReport(device: BluetoothDevice?, type: Byte, id: Byte, bufferSize: Int) {
            val hid = hidDevice ?: return
            if (device == null || !hasBluetoothPermissions()) return
            val emptyReport = when (id.toInt()) {
                HidDescriptors.REPORT_ID_KEYBOARD -> ByteArray(8)
                HidDescriptors.REPORT_ID_MOUSE -> ByteArray(5)
                HidDescriptors.REPORT_ID_CONSUMER -> ByteArray(2)
                else -> ByteArray(1)
            }
            try {
                hid.replyReport(device, type, id, emptyReport)
            } catch (e: Exception) {
                Log.w(TAG, "replyReport error", e)
            }
        }

        @SuppressLint("MissingPermission")
        override fun onSetReport(device: BluetoothDevice?, type: Byte, id: Byte, data: ByteArray?) {
            val hid = hidDevice ?: return
            if (device == null || !hasBluetoothPermissions()) return
            try {
                hid.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
            } catch (e: Exception) {
                Log.w(TAG, "onSetReport error", e)
            }
        }

        @SuppressLint("MissingPermission")
        override fun onSetProtocol(device: BluetoothDevice?, protocol: Byte) {
            val hid = hidDevice ?: return
            if (device == null || !hasBluetoothPermissions()) return
            try {
                hid.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
            } catch (e: Exception) {
                Log.w(TAG, "onSetProtocol error", e)
            }
        }
    }

    private val profileListener = object : BluetoothProfile.ServiceListener {
        @SuppressLint("MissingPermission")
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile?) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            val hid = proxy as? BluetoothHidDevice ?: return
            hidDevice = hid
            registerHidApp(hid)
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            hidDevice = null
            connectedHost = null
            isAppRegistered = false
            _state.update {
                it.copy(
                    status = HidConnectionStatus.UNREGISTERED,
                    connectedDeviceName = null,
                    connectedDeviceAddress = null
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun initialize() {
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            }
            ContextCompat.registerReceiver(context, btReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
            receiverRegistered = true
        }

        if (!hasBluetoothPermissions()) {
            _state.update { it.copy(status = HidConnectionStatus.PERMISSION_NEEDED) }
            return
        }

        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _state.update { it.copy(status = HidConnectionStatus.BLUETOOTH_OFF) }
            return
        }

        refreshBondedDevices()

        val existing = hidDevice
        if (existing != null) {
            if (!isAppRegistered) {
                registerHidApp(existing)
            } else {
                _state.update {
                    it.copy(
                        status = if (connectedHost != null) HidConnectionStatus.CONNECTED else HidConnectionStatus.READY
                    )
                }
            }
            return
        }

        adapter.getProfileProxy(context, profileListener, BluetoothProfile.HID_DEVICE)
    }

    @SuppressLint("MissingPermission")
    private fun registerHidApp(hid: BluetoothHidDevice) {
        if (!hasBluetoothPermissions()) return
        val sdp = BluetoothHidDeviceAppSdpSettings(
            "HidDeck Remote",
            "Wireless Keyboard, Mouse & Media Remote",
            "HidDeck",
            BluetoothHidDevice.SUBCLASS1_COMBO,
            HidDescriptors.COMPOSITE_DESCRIPTOR
        )
        try {
            val ok = hid.registerApp(sdp, null, null, btExecutor, hidCallback)
            Log.d(TAG, "registerApp returned $ok")
            if (!ok) {
                _state.update {
                    it.copy(
                        status = HidConnectionStatus.UNREGISTERED,
                        lastError = "Не удалось зарегистрировать HID-профиль (возможно занят другим приложением)"
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "registerApp failed", e)
            _state.update { it.copy(lastError = "Ошибка HID: ${e.message}") }
        }
    }

    @SuppressLint("MissingPermission")
    private fun onDeviceConnected(device: BluetoothDevice) {
        connectedHost = device
        val name = safeDeviceName(device)
        prefs.edit().putString(KEY_LAST_ADDRESS, device.address).apply()
        _state.update {
            it.copy(
                status = HidConnectionStatus.CONNECTED,
                connectedDeviceName = name,
                connectedDeviceAddress = device.address,
                lastError = null
            )
        }
        refreshBondedDevices()
        HidForegroundService.start(context, name)
        HidQuickTileService.requestUpdate(context)
    }

    @SuppressLint("MissingPermission")
    fun refreshBondedDevices() {
        if (!hasBluetoothPermissions()) return
        val adapter = bluetoothAdapter ?: return
        if (!adapter.isEnabled) return
        val bonded = try {
            adapter.bondedDevices?.map { dev ->
                BondedHostInfo(
                    name = safeDeviceName(dev),
                    address = dev.address,
                    isConnected = connectedHost?.address == dev.address
                )
            }?.sortedWith(compareByDescending<BondedHostInfo> { it.isConnected }.thenBy { it.name.lowercase() })
                ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        _state.update { it.copy(bondedDevices = bonded) }
    }

    @SuppressLint("MissingPermission")
    fun connect(address: String) {
        if (!hasBluetoothPermissions()) return
        val adapter = bluetoothAdapter ?: return
        val hid = hidDevice ?: run {
            initialize()
            _state.update { it.copy(lastError = "Инициализирую HID, попробуй ещё раз") }
            return
        }
        if (!isAppRegistered) {
            registerHidApp(hid)
            _state.update { it.copy(lastError = "Регистрирую HID-профиль, нажми ещё раз через секунду") }
            return
        }

        val device = try {
            adapter.getRemoteDevice(address)
        } catch (e: Exception) {
            _state.update { it.copy(lastError = "Неверный MAC: $address") }
            return
        }

        // Disconnect previous host if switching
        val prev = connectedHost
        if (prev != null && prev.address != address) {
            try {
                hid.disconnect(prev)
            } catch (_: Exception) {}
        }

        _state.update {
            it.copy(
                status = HidConnectionStatus.CONNECTING,
                connectedDeviceName = safeDeviceName(device),
                connectedDeviceAddress = device.address,
                lastError = null
            )
        }

        btExecutor.execute {
            try {
                val ok = hid.connect(device)
                Log.d(TAG, "connect($address) -> $ok")
                if (!ok) {
                    _state.update {
                        it.copy(
                            status = HidConnectionStatus.READY,
                            connectedDeviceName = null,
                            connectedDeviceAddress = null,
                            lastError = "Устройство отклонило подключение. Убедись, что Bluetooth включён на хосте."
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "connect error", e)
                _state.update {
                    it.copy(
                        status = HidConnectionStatus.READY,
                        lastError = "Ошибка подключения: ${e.message}"
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        val hid = hidDevice ?: return
        val host = connectedHost ?: return
        if (!hasBluetoothPermissions()) return
        resetHeldState()
        btExecutor.execute {
            try {
                hid.disconnect(host)
            } catch (e: Exception) {
                Log.w(TAG, "disconnect error", e)
            }
        }
        HidForegroundService.stop(context)
    }

    fun clearError() {
        _state.update { it.copy(lastError = null) }
    }

    fun toggleStickyModifier(modifierBit: Int) {
        synchronized(reportLock) {
            stickyModifiers = stickyModifiers xor modifierBit
            _state.update { it.copy(activeModifiers = stickyModifiers) }
            sendKeyboardReportLocked()
        }
    }

    fun clearStickyModifiers() {
        synchronized(reportLock) {
            if (stickyModifiers != 0) {
                stickyModifiers = 0
                _state.update { it.copy(activeModifiers = 0) }
                sendKeyboardReportLocked()
            }
        }
    }

    // ================= HID Report Sending =================

    @SuppressLint("MissingPermission")
    private fun sendReportRaw(reportId: Int, data: ByteArray): Boolean {
        val hid = hidDevice ?: return false
        val host = connectedHost ?: return false
        if (!hasBluetoothPermissions()) return false
        return try {
            hid.sendReport(host, reportId, data)
        } catch (e: Exception) {
            Log.w(TAG, "sendReport($reportId) failed", e)
            false
        }
    }

    private fun sendKeyboardReportLocked() {
        val report = ByteArray(8)
        report[0] = ((heldKeyModifiers or stickyModifiers) and 0xFF).toByte()
        report[1] = 0
        var idx = 2
        for (code in heldKeys) {
            if (idx >= 8) break
            report[idx++] = (code and 0xFF).toByte()
        }
        sendReportRaw(HidDescriptors.REPORT_ID_KEYBOARD, report)
    }

    fun keyDown(keyCode: Int, modifiers: Int = 0) {
        synchronized(reportLock) {
            heldKeyModifiers = heldKeyModifiers or modifiers
            if (keyCode != HidKeyCodes.NONE) {
                heldKeys.add(keyCode)
            }
            sendKeyboardReportLocked()
        }
    }

    fun keyUp(keyCode: Int, modifiers: Int = 0) {
        synchronized(reportLock) {
            heldKeyModifiers = heldKeyModifiers and modifiers.inv()
            if (keyCode != HidKeyCodes.NONE) {
                heldKeys.remove(keyCode)
            }
            sendKeyboardReportLocked()
        }
    }

    fun tapKey(keyCode: Int, modifiers: Int = 0, holdMs: Long = 22L) {
        scope.launch {
            keyDown(keyCode, modifiers)
            delay(holdMs)
            keyUp(keyCode, modifiers)
        }
    }

    fun consumerDown(usageCode: Int) {
        val lo = (usageCode and 0xFF).toByte()
        val hi = ((usageCode shr 8) and 0xFF).toByte()
        sendReportRaw(HidDescriptors.REPORT_ID_CONSUMER, byteArrayOf(lo, hi))
    }

    fun consumerUp() {
        sendReportRaw(HidDescriptors.REPORT_ID_CONSUMER, byteArrayOf(0, 0))
    }

    fun tapConsumer(usageCode: Int, holdMs: Long = 35L) {
        scope.launch {
            consumerDown(usageCode)
            delay(holdMs)
            consumerUp()
        }
    }

    fun mouseMove(dx: Int, dy: Int, wheel: Int = 0, hWheel: Int = 0) {
        synchronized(reportLock) {
            var remX = dx
            var remY = dy
            var remW = wheel
            var remH = hWheel
            // Split large deltas into <= 127 chunks
            do {
                val stepX = remX.coerceIn(-127, 127)
                val stepY = remY.coerceIn(-127, 127)
                val stepW = remW.coerceIn(-127, 127)
                val stepH = remH.coerceIn(-127, 127)
                val report = byteArrayOf(
                    (heldMouseButtons and 0x1F).toByte(),
                    stepX.toByte(),
                    stepY.toByte(),
                    stepW.toByte(),
                    stepH.toByte()
                )
                sendReportRaw(HidDescriptors.REPORT_ID_MOUSE, report)
                remX -= stepX
                remY -= stepY
                remW -= stepW
                remH -= stepH
            } while (abs(remX) > 0 || abs(remY) > 0 || abs(remW) > 0 || abs(remH) > 0)
        }
    }

    fun mouseButtonDown(buttonMask: Int) {
        synchronized(reportLock) {
            heldMouseButtons = heldMouseButtons or buttonMask
            val report = byteArrayOf((heldMouseButtons and 0x1F).toByte(), 0, 0, 0, 0)
            sendReportRaw(HidDescriptors.REPORT_ID_MOUSE, report)
        }
    }

    fun mouseButtonUp(buttonMask: Int) {
        synchronized(reportLock) {
            heldMouseButtons = heldMouseButtons and buttonMask.inv()
            val report = byteArrayOf((heldMouseButtons and 0x1F).toByte(), 0, 0, 0, 0)
            sendReportRaw(HidDescriptors.REPORT_ID_MOUSE, report)
        }
    }

    fun tapMouseButton(buttonMask: Int, holdMs: Long = 28L) {
        scope.launch {
            mouseButtonDown(buttonMask)
            delay(holdMs)
            mouseButtonUp(buttonMask)
        }
    }

    fun sendChar(ch: Char) {
        val stroke = HidTextMapper.mapChar(ch) ?: return
        tapKey(stroke.keyCode, stroke.modifiers, holdMs = 16L)
    }

    fun sendText(text: String) {
        if (text.isEmpty()) return
        scope.launch {
            for (ch in text) {
                val stroke = HidTextMapper.mapChar(ch) ?: continue
                keyDown(stroke.keyCode, stroke.modifiers)
                delay(16L)
                keyUp(stroke.keyCode, stroke.modifiers)
                delay(14L)
            }
        }
    }

    fun mouseScrollWithModifiers(deltaY: Int, deltaX: Int = 0, modifiers: Int = 0) {
        if (modifiers == 0) {
            mouseMove(0, 0, wheel = deltaY, hWheel = deltaX)
            return
        }
        scope.launch {
            keyDown(HidKeyCodes.NONE, modifiers)
            delay(24L)
            mouseMove(0, 0, wheel = deltaY, hWheel = deltaX)
            delay(36L)
            keyUp(HidKeyCodes.NONE, modifiers)
        }
    }

    fun performActionDown(action: HidAction) {
        when (action) {
            is HidAction.KeyPress -> keyDown(action.keyCode, action.modifiers)
            is HidAction.ConsumerPress -> consumerDown(action.usageCode)
            is HidAction.MouseButton -> mouseButtonDown(action.buttonMask)
            is HidAction.MouseScroll -> mouseScrollWithModifiers(action.deltaY, action.deltaX, action.modifiers)
            is HidAction.Macro -> runMacro(action)
            is HidAction.OpenKeyboard -> Unit
        }
    }

    fun performActionUp(action: HidAction) {
        when (action) {
            is HidAction.KeyPress -> keyUp(action.keyCode, action.modifiers)
            is HidAction.ConsumerPress -> consumerUp()
            is HidAction.MouseButton -> mouseButtonUp(action.buttonMask)
            is HidAction.MouseScroll -> Unit
            is HidAction.Macro -> Unit
            is HidAction.OpenKeyboard -> Unit
        }
    }

    fun performActionTap(action: HidAction) {
        when (action) {
            is HidAction.KeyPress -> tapKey(action.keyCode, action.modifiers)
            is HidAction.ConsumerPress -> tapConsumer(action.usageCode)
            is HidAction.MouseButton -> tapMouseButton(action.buttonMask)
            is HidAction.MouseScroll -> mouseScrollWithModifiers(action.deltaY, action.deltaX, action.modifiers)
            is HidAction.Macro -> runMacro(action)
            is HidAction.OpenKeyboard -> Unit
        }
    }

    private fun runMacro(macro: HidAction.Macro) {
        scope.launch {
            for (step in macro.steps) {
                if (step.delayBeforeMs > 0) delay(step.delayBeforeMs)
                when {
                    step.consumerCode != 0 -> {
                        consumerDown(step.consumerCode)
                        delay(30L)
                        consumerUp()
                    }
                    step.keyCode != 0 || step.modifiers != 0 -> {
                        keyDown(step.keyCode, step.modifiers)
                        delay(28L)
                        keyUp(step.keyCode, step.modifiers)
                    }
                }
                delay(20L)
            }
        }
    }

    private fun resetHeldState() {
        synchronized(reportLock) {
            heldKeys.clear()
            heldKeyModifiers = 0
            stickyModifiers = 0
            heldMouseButtons = 0
            _state.update { it.copy(activeModifiers = 0) }
        }
    }

    @SuppressLint("MissingPermission")
    private fun safeDeviceName(device: BluetoothDevice?): String {
        if (device == null) return "Unknown"
        return try {
            device.name?.takeIf { it.isNotBlank() } ?: device.address
        } catch (_: Exception) {
            device.address
        }
    }
}
