package com.hiddeck.app.data

import com.hiddeck.app.hid.HidConsumerCodes
import com.hiddeck.app.hid.HidKeyCodes
import com.hiddeck.app.hid.HidModifiers
import com.hiddeck.app.hid.HidMouseButtons
import com.hiddeck.app.model.DeckLayout
import com.hiddeck.app.model.DeckWidget
import com.hiddeck.app.model.HidAction
import com.hiddeck.app.model.WidgetType

object DefaultPresets {
    private const val ACCENT_CYAN = 0xFF0E7490L
    private const val ACCENT_INDIGO = 0xFF3730A3L
    private const val ACCENT_EMERALD = 0xFF047857L
    private const val ACCENT_ROSE = 0xFF9F1239L
    private const val ACCENT_AMBER = 0xFF92400EL
    private const val ACCENT_SLATE = 0xFF1E293BL

    fun all(): List<DeckLayout> = listOf(
        mousePreset(),
        tvPreset(),
        mediaPreset(),
        pcPreset(),
        keyboardPlusPreset()
    )

    fun mousePreset() = DeckLayout(
        id = "preset_mouse",
        name = "Мышь",
        icon = "mouse",
        columns = 12,
        rows = 16,
        isBuiltIn = true,
        widgets = listOf(
            DeckWidget(
                id = "m_pad",
                type = WidgetType.TOUCHPAD,
                col = 0, row = 0, colSpan = 12, rowSpan = 11,
                label = "Тачпад"
            ),
            DeckWidget(
                id = "m_lmb",
                type = WidgetType.BUTTON,
                col = 0, row = 11, colSpan = 5, rowSpan = 3,
                label = "ЛКМ",
                colorHex = ACCENT_SLATE,
                action = HidAction.MouseButton(HidMouseButtons.LEFT)
            ),
            DeckWidget(
                id = "m_mmb",
                type = WidgetType.BUTTON,
                col = 5, row = 11, colSpan = 2, rowSpan = 3,
                label = "СКМ",
                colorHex = ACCENT_SLATE,
                action = HidAction.MouseButton(HidMouseButtons.MIDDLE)
            ),
            DeckWidget(
                id = "m_rmb",
                type = WidgetType.BUTTON,
                col = 7, row = 11, colSpan = 5, rowSpan = 3,
                label = "ПКМ",
                colorHex = ACCENT_SLATE,
                action = HidAction.MouseButton(HidMouseButtons.RIGHT)
            ),
            DeckWidget(
                id = "m_back",
                type = WidgetType.BUTTON,
                col = 0, row = 14, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "arrow_back",
                action = HidAction.MouseButton(HidMouseButtons.BACK)
            ),
            DeckWidget(
                id = "m_fwd",
                type = WidgetType.BUTTON,
                col = 2, row = 14, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "arrow_forward",
                action = HidAction.MouseButton(HidMouseButtons.FORWARD)
            ),
            DeckWidget(
                id = "m_voldown",
                type = WidgetType.BUTTON,
                col = 4, row = 14, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "volume_down",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.VOLUME_DOWN)
            ),
            DeckWidget(
                id = "m_mute",
                type = WidgetType.BUTTON,
                col = 6, row = 14, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "volume_off",
                action = HidAction.ConsumerPress(HidConsumerCodes.MUTE)
            ),
            DeckWidget(
                id = "m_volup",
                type = WidgetType.BUTTON,
                col = 8, row = 14, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "volume_up",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.VOLUME_UP)
            ),
            DeckWidget(
                id = "m_kb",
                type = WidgetType.KEYBOARD_TRIGGER,
                col = 10, row = 14, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "keyboard",
                colorHex = ACCENT_CYAN,
                action = HidAction.OpenKeyboard
            )
        )
    )

    fun tvPreset() = DeckLayout(
        id = "preset_tv",
        name = "ТВ",
        icon = "tv",
        columns = 12,
        rows = 16,
        isBuiltIn = true,
        widgets = listOf(
            DeckWidget(
                id = "tv_power",
                type = WidgetType.BUTTON,
                col = 0, row = 0, colSpan = 3, rowSpan = 2,
                label = "Питание",
                icon = "power",
                colorHex = ACCENT_ROSE,
                action = HidAction.ConsumerPress(HidConsumerCodes.POWER)
            ),
            DeckWidget(
                id = "tv_menu",
                type = WidgetType.BUTTON,
                col = 3, row = 0, colSpan = 3, rowSpan = 2,
                label = "Меню",
                icon = "menu",
                action = HidAction.ConsumerPress(HidConsumerCodes.MENU)
            ),
            DeckWidget(
                id = "tv_search",
                type = WidgetType.BUTTON,
                col = 6, row = 0, colSpan = 3, rowSpan = 2,
                label = "Поиск",
                icon = "search",
                action = HidAction.ConsumerPress(HidConsumerCodes.AC_SEARCH)
            ),
            DeckWidget(
                id = "tv_kb",
                type = WidgetType.KEYBOARD_TRIGGER,
                col = 9, row = 0, colSpan = 3, rowSpan = 2,
                label = "Текст",
                icon = "keyboard",
                colorHex = ACCENT_CYAN,
                action = HidAction.OpenKeyboard
            ),
            DeckWidget(
                id = "tv_dpad",
                type = WidgetType.DPAD,
                col = 1, row = 2, colSpan = 10, rowSpan = 7,
                label = "OK"
            ),
            DeckWidget(
                id = "tv_back",
                type = WidgetType.BUTTON,
                col = 0, row = 9, colSpan = 4, rowSpan = 2,
                label = "Назад",
                icon = "arrow_back",
                action = HidAction.ConsumerPress(HidConsumerCodes.AC_BACK)
            ),
            DeckWidget(
                id = "tv_home",
                type = WidgetType.BUTTON,
                col = 4, row = 9, colSpan = 4, rowSpan = 2,
                label = "Домой",
                icon = "home",
                colorHex = ACCENT_INDIGO,
                action = HidAction.ConsumerPress(HidConsumerCodes.AC_HOME)
            ),
            DeckWidget(
                id = "tv_esc",
                type = WidgetType.BUTTON,
                col = 8, row = 9, colSpan = 4, rowSpan = 2,
                label = "Esc",
                action = HidAction.KeyPress(HidKeyCodes.ESC)
            ),
            DeckWidget(
                id = "tv_voldown",
                type = WidgetType.BUTTON,
                col = 0, row = 11, colSpan = 4, rowSpan = 2,
                label = "Тише",
                icon = "volume_down",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.VOLUME_DOWN)
            ),
            DeckWidget(
                id = "tv_mute",
                type = WidgetType.BUTTON,
                col = 4, row = 11, colSpan = 4, rowSpan = 2,
                label = "Mute",
                icon = "volume_off",
                action = HidAction.ConsumerPress(HidConsumerCodes.MUTE)
            ),
            DeckWidget(
                id = "tv_volup",
                type = WidgetType.BUTTON,
                col = 8, row = 11, colSpan = 4, rowSpan = 2,
                label = "Громче",
                icon = "volume_up",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.VOLUME_UP)
            ),
            DeckWidget(
                id = "tv_rw",
                type = WidgetType.BUTTON,
                col = 0, row = 13, colSpan = 3, rowSpan = 3,
                label = "",
                icon = "fast_rewind",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.REWIND)
            ),
            DeckWidget(
                id = "tv_prev",
                type = WidgetType.BUTTON,
                col = 3, row = 13, colSpan = 3, rowSpan = 3,
                label = "",
                icon = "skip_previous",
                action = HidAction.ConsumerPress(HidConsumerCodes.PREV_TRACK)
            ),
            DeckWidget(
                id = "tv_play",
                type = WidgetType.BUTTON,
                col = 6, row = 13, colSpan = 3, rowSpan = 3,
                label = "",
                icon = "play_pause",
                colorHex = ACCENT_EMERALD,
                action = HidAction.ConsumerPress(HidConsumerCodes.PLAY_PAUSE)
            ),
            DeckWidget(
                id = "tv_next",
                type = WidgetType.BUTTON,
                col = 9, row = 13, colSpan = 3, rowSpan = 3,
                label = "",
                icon = "skip_next",
                action = HidAction.ConsumerPress(HidConsumerCodes.NEXT_TRACK)
            )
        )
    )

    fun mediaPreset() = DeckLayout(
        id = "preset_media",
        name = "Медиа",
        icon = "media",
        columns = 12,
        rows = 16,
        isBuiltIn = true,
        widgets = listOf(
            DeckWidget(
                id = "med_fs",
                type = WidgetType.BUTTON,
                col = 0, row = 0, colSpan = 3, rowSpan = 2,
                label = "Экран",
                icon = "fullscreen",
                action = HidAction.KeyPress(HidKeyCodes.F)
            ),
            DeckWidget(
                id = "med_sub",
                type = WidgetType.BUTTON,
                col = 3, row = 0, colSpan = 3, rowSpan = 2,
                label = "Субт.",
                icon = "subtitles",
                action = HidAction.KeyPress(HidKeyCodes.C)
            ),
            DeckWidget(
                id = "med_esc",
                type = WidgetType.BUTTON,
                col = 6, row = 0, colSpan = 3, rowSpan = 2,
                label = "Esc",
                action = HidAction.KeyPress(HidKeyCodes.ESC)
            ),
            DeckWidget(
                id = "med_space",
                type = WidgetType.BUTTON,
                col = 9, row = 0, colSpan = 3, rowSpan = 2,
                label = "Пробел",
                action = HidAction.KeyPress(HidKeyCodes.SPACE)
            ),
            DeckWidget(
                id = "med_prev",
                type = WidgetType.BUTTON,
                col = 0, row = 2, colSpan = 3, rowSpan = 5,
                label = "Назад",
                icon = "skip_previous",
                action = HidAction.ConsumerPress(HidConsumerCodes.PREV_TRACK)
            ),
            DeckWidget(
                id = "med_play",
                type = WidgetType.BUTTON,
                col = 3, row = 2, colSpan = 6, rowSpan = 5,
                label = "Play / Pause",
                icon = "play_pause",
                colorHex = ACCENT_EMERALD,
                action = HidAction.ConsumerPress(HidConsumerCodes.PLAY_PAUSE)
            ),
            DeckWidget(
                id = "med_next",
                type = WidgetType.BUTTON,
                col = 9, row = 2, colSpan = 3, rowSpan = 5,
                label = "Далее",
                icon = "skip_next",
                action = HidAction.ConsumerPress(HidConsumerCodes.NEXT_TRACK)
            ),
            DeckWidget(
                id = "med_seek_l",
                type = WidgetType.BUTTON,
                col = 0, row = 7, colSpan = 3, rowSpan = 3,
                label = "-5с",
                icon = "replay_5",
                repeatOnHold = true,
                action = HidAction.KeyPress(HidKeyCodes.LEFT_ARROW)
            ),
            DeckWidget(
                id = "med_rw",
                type = WidgetType.BUTTON,
                col = 3, row = 7, colSpan = 3, rowSpan = 3,
                label = "RW",
                icon = "fast_rewind",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.REWIND)
            ),
            DeckWidget(
                id = "med_ff",
                type = WidgetType.BUTTON,
                col = 6, row = 7, colSpan = 3, rowSpan = 3,
                label = "FF",
                icon = "fast_forward",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.FAST_FORWARD)
            ),
            DeckWidget(
                id = "med_seek_r",
                type = WidgetType.BUTTON,
                col = 9, row = 7, colSpan = 3, rowSpan = 3,
                label = "+5с",
                icon = "forward_5",
                repeatOnHold = true,
                action = HidAction.KeyPress(HidKeyCodes.RIGHT_ARROW)
            ),
            DeckWidget(
                id = "med_voldown",
                type = WidgetType.BUTTON,
                col = 0, row = 10, colSpan = 4, rowSpan = 3,
                label = "Громк. -",
                icon = "volume_down",
                colorHex = ACCENT_INDIGO,
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.VOLUME_DOWN)
            ),
            DeckWidget(
                id = "med_mute",
                type = WidgetType.BUTTON,
                col = 4, row = 10, colSpan = 4, rowSpan = 3,
                label = "Mute",
                icon = "volume_off",
                colorHex = ACCENT_AMBER,
                action = HidAction.ConsumerPress(HidConsumerCodes.MUTE)
            ),
            DeckWidget(
                id = "med_volup",
                type = WidgetType.BUTTON,
                col = 8, row = 10, colSpan = 4, rowSpan = 3,
                label = "Громк. +",
                icon = "volume_up",
                colorHex = ACCENT_INDIGO,
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.VOLUME_UP)
            ),
            DeckWidget(
                id = "med_stop",
                type = WidgetType.BUTTON,
                col = 0, row = 13, colSpan = 4, rowSpan = 3,
                label = "Стоп",
                icon = "stop",
                action = HidAction.ConsumerPress(HidConsumerCodes.STOP)
            ),
            DeckWidget(
                id = "med_br_down",
                type = WidgetType.BUTTON,
                col = 4, row = 13, colSpan = 4, rowSpan = 3,
                label = "Яркость -",
                icon = "brightness_low",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.BRIGHTNESS_DOWN)
            ),
            DeckWidget(
                id = "med_br_up",
                type = WidgetType.BUTTON,
                col = 8, row = 13, colSpan = 4, rowSpan = 3,
                label = "Яркость +",
                icon = "brightness_high",
                repeatOnHold = true,
                action = HidAction.ConsumerPress(HidConsumerCodes.BRIGHTNESS_UP)
            )
        )
    )

    fun pcPreset() = DeckLayout(
        id = "preset_pc",
        name = "Linux",
        icon = "computer",
        columns = 12,
        rows = 24,
        isBuiltIn = true,
        widgets = listOf(
            // Huge full-width touchpad with integrated right-edge scroll bar (67% of height!)
            DeckWidget(
                id = "pc_pad",
                type = WidgetType.TOUCHPAD,
                col = 0, row = 0, colSpan = 12, rowSpan = 16,
                label = "Тачпад Niri"
            ),
            // Mouse clicks + keyboard trigger
            DeckWidget(
                id = "pc_lmb",
                type = WidgetType.BUTTON,
                col = 0, row = 16, colSpan = 5, rowSpan = 2,
                label = "ЛКМ",
                colorHex = ACCENT_SLATE,
                action = HidAction.MouseButton(HidMouseButtons.LEFT)
            ),
            DeckWidget(
                id = "pc_kb",
                type = WidgetType.KEYBOARD_TRIGGER,
                col = 5, row = 16, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "keyboard",
                colorHex = ACCENT_CYAN,
                action = HidAction.OpenKeyboard
            ),
            DeckWidget(
                id = "pc_rmb",
                type = WidgetType.BUTTON,
                col = 7, row = 16, colSpan = 5, rowSpan = 2,
                label = "ПКМ",
                colorHex = ACCENT_SLATE,
                action = HidAction.MouseButton(HidMouseButtons.RIGHT)
            ),
            // Row 18..19: Niri windows & workspaces (compact 2x2)
            DeckWidget(
                id = "niri_col_left",
                type = WidgetType.BUTTON,
                col = 0, row = 18, colSpan = 2, rowSpan = 2,
                label = "◀ Окно",
                repeatOnHold = true,
                action = HidAction.KeyPress(HidKeyCodes.LEFT_ARROW, HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_col_right",
                type = WidgetType.BUTTON,
                col = 2, row = 18, colSpan = 2, rowSpan = 2,
                label = "Окно ▶",
                repeatOnHold = true,
                action = HidAction.KeyPress(HidKeyCodes.RIGHT_ARROW, HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_ws_up",
                type = WidgetType.BUTTON,
                col = 4, row = 18, colSpan = 2, rowSpan = 2,
                label = "WS ▲",
                colorHex = ACCENT_INDIGO,
                action = HidAction.MouseScroll(deltaY = 1, modifiers = HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_ws_down",
                type = WidgetType.BUTTON,
                col = 6, row = 18, colSpan = 2, rowSpan = 2,
                label = "WS ▼",
                colorHex = ACCENT_INDIGO,
                action = HidAction.MouseScroll(deltaY = -1, modifiers = HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_overview",
                type = WidgetType.BUTTON,
                col = 8, row = 18, colSpan = 2, rowSpan = 2,
                label = "Обзор",
                icon = "apps",
                colorHex = ACCENT_CYAN,
                action = HidAction.KeyPress(HidKeyCodes.O, HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_ws_prev",
                type = WidgetType.BUTTON,
                col = 10, row = 18, colSpan = 2, rowSpan = 2,
                label = "WS ⇄",
                action = HidAction.KeyPress(HidKeyCodes.TAB, HidModifiers.LEFT_GUI)
            ),
            // Row 20..21: Launcher, Fullscreen, Max, Clipboard, Controls, Language (RU/EN)
            DeckWidget(
                id = "niri_launcher",
                type = WidgetType.BUTTON,
                col = 0, row = 20, colSpan = 2, rowSpan = 2,
                label = "Поиск",
                icon = "search",
                action = HidAction.KeyPress(HidKeyCodes.D, HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_fs",
                type = WidgetType.BUTTON,
                col = 2, row = 20, colSpan = 2, rowSpan = 2,
                label = "Экран",
                icon = "fullscreen",
                action = HidAction.KeyPress(HidKeyCodes.F, HidModifiers.LEFT_GUI or HidModifiers.LEFT_SHIFT)
            ),
            DeckWidget(
                id = "niri_max",
                type = WidgetType.BUTTON,
                col = 4, row = 20, colSpan = 2, rowSpan = 2,
                label = "Макс.",
                action = HidAction.KeyPress(HidKeyCodes.F, HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_clip",
                type = WidgetType.BUTTON,
                col = 6, row = 20, colSpan = 2, rowSpan = 2,
                label = "Буфер",
                action = HidAction.KeyPress(HidKeyCodes.V, HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_controls",
                type = WidgetType.BUTTON,
                col = 8, row = 20, colSpan = 2, rowSpan = 2,
                label = "Панель",
                icon = "tune",
                action = HidAction.KeyPress(HidKeyCodes.S, HidModifiers.LEFT_GUI)
            ),
            DeckWidget(
                id = "niri_lang",
                type = WidgetType.BUTTON,
                col = 10, row = 20, colSpan = 2, rowSpan = 2,
                label = "RU/EN",
                colorHex = ACCENT_AMBER,
                action = HidAction.KeyPress(HidKeyCodes.NONE, HidModifiers.LEFT_ALT or HidModifiers.LEFT_SHIFT)
            ),
            // Row 22..23: Essentials + Close (Mod+Q)
            DeckWidget(
                id = "niri_esc",
                type = WidgetType.BUTTON,
                col = 0, row = 22, colSpan = 2, rowSpan = 2,
                label = "Esc",
                action = HidAction.KeyPress(HidKeyCodes.ESC)
            ),
            DeckWidget(
                id = "niri_bksp",
                type = WidgetType.BUTTON,
                col = 2, row = 22, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "backspace",
                repeatOnHold = true,
                action = HidAction.KeyPress(HidKeyCodes.BACKSPACE)
            ),
            DeckWidget(
                id = "niri_enter",
                type = WidgetType.BUTTON,
                col = 4, row = 22, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "enter",
                colorHex = ACCENT_EMERALD,
                action = HidAction.KeyPress(HidKeyCodes.ENTER)
            ),
            DeckWidget(
                id = "niri_copy",
                type = WidgetType.BUTTON,
                col = 6, row = 22, colSpan = 2, rowSpan = 2,
                label = "C+C",
                action = HidAction.KeyPress(HidKeyCodes.C, HidModifiers.LEFT_CTRL)
            ),
            DeckWidget(
                id = "niri_paste",
                type = WidgetType.BUTTON,
                col = 8, row = 22, colSpan = 2, rowSpan = 2,
                label = "C+V",
                action = HidAction.KeyPress(HidKeyCodes.V, HidModifiers.LEFT_CTRL)
            ),
            DeckWidget(
                id = "niri_close",
                type = WidgetType.BUTTON,
                col = 10, row = 22, colSpan = 2, rowSpan = 2,
                label = "",
                icon = "close",
                colorHex = ACCENT_ROSE,
                action = HidAction.KeyPress(HidKeyCodes.Q, HidModifiers.LEFT_GUI)
            )
        )
    )

    fun keyboardPlusPreset() = DeckLayout(
        id = "preset_kb",
        name = "Клава+",
        icon = "keyboard",
        columns = 12,
        rows = 16,
        isBuiltIn = true,
        widgets = listOf(
            // F1..F6
            DeckWidget("kb_f1", WidgetType.BUTTON, 0, 0, 2, 2, "F1", action = HidAction.KeyPress(HidKeyCodes.F1)),
            DeckWidget("kb_f2", WidgetType.BUTTON, 2, 0, 2, 2, "F2", action = HidAction.KeyPress(HidKeyCodes.F2)),
            DeckWidget("kb_f3", WidgetType.BUTTON, 4, 0, 2, 2, "F3", action = HidAction.KeyPress(HidKeyCodes.F3)),
            DeckWidget("kb_f4", WidgetType.BUTTON, 6, 0, 2, 2, "F4", action = HidAction.KeyPress(HidKeyCodes.F4)),
            DeckWidget("kb_f5", WidgetType.BUTTON, 8, 0, 2, 2, "F5", action = HidAction.KeyPress(HidKeyCodes.F5)),
            DeckWidget("kb_f6", WidgetType.BUTTON, 10, 0, 2, 2, "F6", action = HidAction.KeyPress(HidKeyCodes.F6)),
            // F7..F12
            DeckWidget("kb_f7", WidgetType.BUTTON, 0, 2, 2, 2, "F7", action = HidAction.KeyPress(HidKeyCodes.F7)),
            DeckWidget("kb_f8", WidgetType.BUTTON, 2, 2, 2, 2, "F8", action = HidAction.KeyPress(HidKeyCodes.F8)),
            DeckWidget("kb_f9", WidgetType.BUTTON, 4, 2, 2, 2, "F9", action = HidAction.KeyPress(HidKeyCodes.F9)),
            DeckWidget("kb_f10", WidgetType.BUTTON, 6, 2, 2, 2, "F10", action = HidAction.KeyPress(HidKeyCodes.F10)),
            DeckWidget("kb_f11", WidgetType.BUTTON, 8, 2, 2, 2, "F11", action = HidAction.KeyPress(HidKeyCodes.F11)),
            DeckWidget("kb_f12", WidgetType.BUTTON, 10, 2, 2, 2, "F12", action = HidAction.KeyPress(HidKeyCodes.F12)),
            // Utility row
            DeckWidget("kb_esc", WidgetType.BUTTON, 0, 4, 2, 2, "Esc", action = HidAction.KeyPress(HidKeyCodes.ESC)),
            DeckWidget("kb_tab", WidgetType.BUTTON, 2, 4, 2, 2, "Tab", action = HidAction.KeyPress(HidKeyCodes.TAB)),
            DeckWidget("kb_ins", WidgetType.BUTTON, 4, 4, 2, 2, "Ins", action = HidAction.KeyPress(HidKeyCodes.INSERT)),
            DeckWidget("kb_del", WidgetType.BUTTON, 6, 4, 2, 2, "Del", repeatOnHold = true, action = HidAction.KeyPress(HidKeyCodes.DELETE)),
            DeckWidget("kb_prtsc", WidgetType.BUTTON, 8, 4, 2, 2, "PrtSc", action = HidAction.KeyPress(HidKeyCodes.PRINT_SCREEN)),
            DeckWidget("kb_bksp", WidgetType.BUTTON, 10, 4, 2, 2, "Bksp", icon = "backspace", repeatOnHold = true, action = HidAction.KeyPress(HidKeyCodes.BACKSPACE)),
            // Nav row
            DeckWidget("kb_home", WidgetType.BUTTON, 0, 6, 3, 2, "Home", action = HidAction.KeyPress(HidKeyCodes.HOME)),
            DeckWidget("kb_pgup", WidgetType.BUTTON, 3, 6, 3, 2, "PgUp", repeatOnHold = true, action = HidAction.KeyPress(HidKeyCodes.PAGE_UP)),
            DeckWidget("kb_pgdn", WidgetType.BUTTON, 6, 6, 3, 2, "PgDn", repeatOnHold = true, action = HidAction.KeyPress(HidKeyCodes.PAGE_DOWN)),
            DeckWidget("kb_end", WidgetType.BUTTON, 9, 6, 3, 2, "End", action = HidAction.KeyPress(HidKeyCodes.END)),
            // Arrows D-Pad + Hotkeys
            DeckWidget("kb_dpad", WidgetType.DPAD, 0, 8, 7, 6, "Enter"),
            DeckWidget(
                "kb_taskmgr", WidgetType.BUTTON, 7, 8, 5, 2, "Диспетчер",
                colorHex = ACCENT_AMBER,
                action = HidAction.KeyPress(HidKeyCodes.ESC, HidModifiers.LEFT_CTRL or HidModifiers.LEFT_SHIFT)
            ),
            DeckWidget(
                "kb_selall", WidgetType.BUTTON, 7, 10, 5, 2, "Выделить всё",
                action = HidAction.KeyPress(HidKeyCodes.A, HidModifiers.LEFT_CTRL)
            ),
            DeckWidget(
                "kb_lang", WidgetType.BUTTON, 7, 12, 5, 2, "Alt+Shift",
                colorHex = ACCENT_INDIGO,
                action = HidAction.KeyPress(HidKeyCodes.NONE, HidModifiers.LEFT_ALT or HidModifiers.LEFT_SHIFT)
            ),
            // Bottom keyboard launch + space
            DeckWidget(
                "kb_open", WidgetType.KEYBOARD_TRIGGER, 0, 14, 8, 2, "Открыть клавиатуру",
                icon = "keyboard", colorHex = ACCENT_CYAN, action = HidAction.OpenKeyboard
            ),
            DeckWidget(
                "kb_space", WidgetType.BUTTON, 8, 14, 4, 2, "Пробел",
                action = HidAction.KeyPress(HidKeyCodes.SPACE)
            )
        )
    )
}
