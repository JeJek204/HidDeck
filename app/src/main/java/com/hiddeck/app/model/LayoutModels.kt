package com.hiddeck.app.model

import com.hiddeck.app.hid.HidConsumerCodes
import com.hiddeck.app.hid.HidKeyCodes
import com.hiddeck.app.hid.HidModifiers
import com.hiddeck.app.hid.HidMouseButtons
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MacroStep(
    val keyCode: Int = 0,
    val modifiers: Int = 0,
    val consumerCode: Int = 0,
    val delayBeforeMs: Long = 0L
)

@Serializable
sealed class HidAction {
    @Serializable
    @SerialName("key")
    data class KeyPress(
        val keyCode: Int,
        val modifiers: Int = 0
    ) : HidAction()

    @Serializable
    @SerialName("consumer")
    data class ConsumerPress(
        val usageCode: Int
    ) : HidAction()

    @Serializable
    @SerialName("mouse_btn")
    data class MouseButton(
        val buttonMask: Int
    ) : HidAction()

    @Serializable
    @SerialName("mouse_scroll")
    data class MouseScroll(
        val deltaY: Int,
        val deltaX: Int = 0,
        val modifiers: Int = 0
    ) : HidAction()

    @Serializable
    @SerialName("macro")
    data class Macro(
        val steps: List<MacroStep>
    ) : HidAction()

    @Serializable
    @SerialName("open_keyboard")
    data object OpenKeyboard : HidAction()

    fun describe(): String = when (this) {
        is KeyPress -> {
            val modStr = HidModifiers.format(modifiers)
            val keyStr = if (keyCode == HidKeyCodes.NONE) "" else HidKeyCodes.nameOf(keyCode)
            listOf(modStr, keyStr).filter { it.isNotEmpty() }.joinToString("+").ifEmpty { "Пусто" }
        }
        is ConsumerPress -> HidConsumerCodes.nameOf(usageCode)
        is MouseButton -> HidMouseButtons.OPTIONS.firstOrNull { it.first == buttonMask }?.second ?: "Мышь"
        is MouseScroll -> {
            val mod = HidModifiers.format(modifiers)
            val dir = if (deltaY > 0) "Скролл ▲" else if (deltaY < 0) "Скролл ▼" else "Скролл"
            if (mod.isNotEmpty()) "$mod+$dir" else dir
        }
        is Macro -> "Макрос (${steps.size} шаг.)"
        is OpenKeyboard -> "Системная клавиатура"
    }
}

@Serializable
enum class WidgetType {
    BUTTON,
    TOUCHPAD,
    DPAD,
    SCROLL_STRIP,
    KEYBOARD_TRIGGER
}

@Serializable
data class DeckWidget(
    val id: String,
    val type: WidgetType,
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int,
    val label: String = "",
    val icon: String? = null,
    val colorHex: Long? = null,
    val action: HidAction? = null,
    val repeatOnHold: Boolean = false,
    val horizontal: Boolean = false,
    val useConsumerDpad: Boolean = false
)

@Serializable
data class DeckLayout(
    val id: String,
    val name: String,
    val icon: String = "tune",
    val columns: Int = 12,
    val rows: Int = 16,
    val widgets: List<DeckWidget> = emptyList(),
    val isBuiltIn: Boolean = false
)
