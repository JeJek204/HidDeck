package com.hiddeck.app.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.hiddeck.app.model.DeckLayout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

class LayoutRepository(context: Context) {
    companion object {
        const val ACTION_RELOAD_LAYOUTS = "com.hiddeck.app.RELOAD_LAYOUTS"
        const val EXTRA_SELECT_ID = "select_id"
    }

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val layoutsFile = File(context.filesDir, "layouts_v1.json")
    private val prefs = context.getSharedPreferences("hiddeck_layout_prefs", Context.MODE_PRIVATE)

    private val _layouts = MutableStateFlow<List<DeckLayout>>(loadLayouts())
    val layouts: StateFlow<List<DeckLayout>> = _layouts.asStateFlow()

    private val _selectedLayoutId = MutableStateFlow(
        prefs.getString("selected_layout_id", null)
            ?.takeIf { id -> _layouts.value.any { it.id == id } }
            ?: _layouts.value.first().id
    )
    val selectedLayoutId: StateFlow<String> = _selectedLayoutId.asStateFlow()

    init {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == ACTION_RELOAD_LAYOUTS) {
                    reloadFromDisk(intent.getStringExtra(EXTRA_SELECT_ID))
                }
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(ACTION_RELOAD_LAYOUTS),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    fun reloadFromDisk(selectId: String? = null) {
        if (!layoutsFile.exists()) return
        try {
            val parsed = json.decodeFromString<List<DeckLayout>>(layoutsFile.readText())
            if (parsed.isNotEmpty()) {
                _layouts.value = parsed
                val targetId = selectId?.takeIf { id -> parsed.any { it.id == id } }
                    ?: _selectedLayoutId.value.takeIf { id -> parsed.any { it.id == id } }
                    ?: parsed.first().id
                selectLayout(targetId)
            }
        } catch (_: Exception) {}
    }

    private fun loadLayouts(): List<DeckLayout> {
        if (layoutsFile.exists()) {
            try {
                val parsed = json.decodeFromString<List<DeckLayout>>(layoutsFile.readText())
                if (parsed.isNotEmpty()) return parsed
            } catch (_: Exception) {
                // Fall back to defaults on corrupted file
            }
        }
        val defaults = DefaultPresets.all()
        saveLayouts(defaults)
        return defaults
    }

    private fun saveLayouts(list: List<DeckLayout>) {
        try {
            layoutsFile.writeText(json.encodeToString(list))
        } catch (_: Exception) {}
    }

    fun selectLayout(id: String) {
        if (_layouts.value.any { it.id == id }) {
            _selectedLayoutId.value = id
            prefs.edit().putString("selected_layout_id", id).apply()
        }
    }

    fun updateLayout(updated: DeckLayout) {
        val next = _layouts.value.map { if (it.id == updated.id) updated else it }
        _layouts.value = next
        saveLayouts(next)
    }

    fun addLayout(name: String, icon: String = "tune", columns: Int = 12, rows: Int = 16): DeckLayout {
        val created = DeckLayout(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = name.ifBlank { "Новый лейаут" },
            icon = icon,
            columns = columns.coerceIn(4, 16),
            rows = rows.coerceIn(6, 24),
            widgets = emptyList(),
            isBuiltIn = false
        )
        val next = _layouts.value + created
        _layouts.value = next
        saveLayouts(next)
        selectLayout(created.id)
        return created
    }

    fun duplicateLayout(sourceId: String): DeckLayout? {
        val src = _layouts.value.firstOrNull { it.id == sourceId } ?: return null
        val copy = src.copy(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = "${src.name} (копия)",
            isBuiltIn = false,
            widgets = src.widgets.map { w ->
                w.copy(id = "w_${UUID.randomUUID().toString().take(8)}")
            }
        )
        val next = _layouts.value + copy
        _layouts.value = next
        saveLayouts(next)
        selectLayout(copy.id)
        return copy
    }

    fun deleteLayout(id: String): Boolean {
        if (_layouts.value.size <= 1) return false
        val next = _layouts.value.filterNot { it.id == id }
        _layouts.value = next
        saveLayouts(next)
        if (_selectedLayoutId.value == id) {
            selectLayout(next.first().id)
        }
        return true
    }

    fun resetBuiltInPresets() {
        val customs = _layouts.value.filterNot { it.isBuiltIn }
        val next = DefaultPresets.all() + customs
        _layouts.value = next
        saveLayouts(next)
        if (next.none { it.id == _selectedLayoutId.value }) {
            selectLayout(next.first().id)
        }
    }

    fun exportLayoutJson(layout: DeckLayout): String = json.encodeToString(layout)

    fun importLayoutJson(raw: String): Result<DeckLayout> = runCatching {
        val imported = json.decodeFromString<DeckLayout>(raw.trim())
        val normalized = imported.copy(
            id = "import_${UUID.randomUUID().toString().take(8)}",
            isBuiltIn = false,
            columns = imported.columns.coerceIn(4, 16),
            rows = imported.rows.coerceIn(6, 24)
        )
        val next = _layouts.value + normalized
        _layouts.value = next
        saveLayouts(next)
        selectLayout(normalized.id)
        normalized
    }
}
