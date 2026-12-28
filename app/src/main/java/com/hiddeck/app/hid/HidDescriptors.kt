package com.hiddeck.app.hid

object HidDescriptors {
    const val REPORT_ID_KEYBOARD: Int = 1
    const val REPORT_ID_MOUSE: Int = 2
    const val REPORT_ID_CONSUMER: Int = 3

    /**
     * Composite USB/Bluetooth HID 1.11 Report Descriptor:
     * - Report ID 1: Standard 6KRO Keyboard (8 bytes input, 1 byte LED output)
     * - Report ID 2: 5-Button Mouse + X, Y + Vertical Wheel + Horizontal Pan (5 bytes input)
     * - Report ID 3: Consumer Control 16-bit Usage Array 0x0000..0x03FF (2 bytes input)
     */
    val COMPOSITE_DESCRIPTOR: ByteArray = intArrayOf(
        // ================= Report ID 1: Keyboard =================
        0x05, 0x01,       // Usage Page (Generic Desktop)
        0x09, 0x06,       // Usage (Keyboard)
        0xA1, 0x01,       // Collection (Application)
        0x85, REPORT_ID_KEYBOARD, // Report ID (1)
        // Modifier byte (8 bits: LCtrl..RGui)
        0x05, 0x07,       //   Usage Page (Keyboard/Keypad)
        0x19, 0xE0,       //   Usage Minimum (224 = Left Control)
        0x29, 0xE7,       //   Usage Maximum (231 = Right GUI)
        0x15, 0x00,       //   Logical Minimum (0)
        0x25, 0x01,       //   Logical Maximum (1)
        0x75, 0x01,       //   Report Size (1)
        0x95, 0x08,       //   Report Count (8)
        0x81, 0x02,       //   Input (Data, Var, Abs)
        // Reserved byte
        0x95, 0x01,       //   Report Count (1)
        0x75, 0x08,       //   Report Size (8)
        0x81, 0x01,       //   Input (Const)
        // LED Output report (5 LEDs + 3 pad bits)
        0x95, 0x05,       //   Report Count (5)
        0x75, 0x01,       //   Report Size (1)
        0x05, 0x08,       //   Usage Page (LEDs)
        0x19, 0x01,       //   Usage Minimum (Num Lock)
        0x29, 0x05,       //   Usage Maximum (Kana)
        0x91, 0x02,       //   Output (Data, Var, Abs)
        0x95, 0x01,       //   Report Count (1)
        0x75, 0x03,       //   Report Size (3)
        0x91, 0x01,       //   Output (Const)
        // 6 Keycodes array
        0x95, 0x06,       //   Report Count (6)
        0x75, 0x08,       //   Report Size (8)
        0x15, 0x00,       //   Logical Minimum (0)
        0x26, 0xFF, 0x00, //   Logical Maximum (255)
        0x05, 0x07,       //   Usage Page (Keyboard/Keypad)
        0x19, 0x00,       //   Usage Minimum (0)
        0x2A, 0xFF, 0x00, //   Usage Maximum (255)
        0x81, 0x00,       //   Input (Data, Array)
        0xC0,             // End Collection

        // ================= Report ID 2: Mouse =================
        0x05, 0x01,       // Usage Page (Generic Desktop)
        0x09, 0x02,       // Usage (Mouse)
        0xA1, 0x01,       // Collection (Application)
        0x85, REPORT_ID_MOUSE, // Report ID (2)
        0x09, 0x01,       //   Usage (Pointer)
        0xA1, 0x00,       //   Collection (Physical)
        // 5 Mouse Buttons + 3 padding bits
        0x05, 0x09,       //     Usage Page (Button)
        0x19, 0x01,       //     Usage Minimum (Button 1)
        0x29, 0x05,       //     Usage Maximum (Button 5)
        0x15, 0x00,       //     Logical Minimum (0)
        0x25, 0x01,       //     Logical Maximum (1)
        0x95, 0x05,       //     Report Count (5)
        0x75, 0x01,       //     Report Size (1)
        0x81, 0x02,       //     Input (Data, Var, Abs)
        0x95, 0x01,       //     Report Count (1)
        0x75, 0x03,       //     Report Size (3)
        0x81, 0x01,       //     Input (Const)
        // X, Y, Vertical Wheel (-127..127)
        0x05, 0x01,       //     Usage Page (Generic Desktop)
        0x09, 0x30,       //     Usage (X)
        0x09, 0x31,       //     Usage (Y)
        0x09, 0x38,       //     Usage (Wheel)
        0x15, 0x81,       //     Logical Minimum (-127)
        0x25, 0x7F,       //     Logical Maximum (127)
        0x75, 0x08,       //     Report Size (8)
        0x95, 0x03,       //     Report Count (3)
        0x81, 0x06,       //     Input (Data, Var, Rel)
        // Horizontal Pan / AC Pan (-127..127)
        0x05, 0x0C,       //     Usage Page (Consumer)
        0x0A, 0x38, 0x02, //     Usage (AC Pan)
        0x95, 0x01,       //     Report Count (1)
        0x81, 0x06,       //     Input (Data, Var, Rel)
        0xC0,             //   End Collection (Physical)
        0xC0,             // End Collection (Application)

        // ================= Report ID 3: Consumer Control =================
        0x05, 0x0C,       // Usage Page (Consumer)
        0x09, 0x01,       // Usage (Consumer Control)
        0xA1, 0x01,       // Collection (Application)
        0x85, REPORT_ID_CONSUMER, // Report ID (3)
        0x15, 0x00,       //   Logical Minimum (0)
        0x26, 0xFF, 0x03, //   Logical Maximum (1023 = 0x03FF)
        0x19, 0x00,       //   Usage Minimum (0)
        0x2A, 0xFF, 0x03, //   Usage Maximum (1023 = 0x03FF)
        0x75, 0x10,       //   Report Size (16)
        0x95, 0x01,       //   Report Count (1)
        0x81, 0x00,       //   Input (Data, Array)
        0xC0              // End Collection
    ).map { it.toByte() }.toByteArray()
}

object HidModifiers {
    const val NONE = 0x00
    const val LEFT_CTRL = 0x01
    const val LEFT_SHIFT = 0x02
    const val LEFT_ALT = 0x04
    const val LEFT_GUI = 0x08
    const val RIGHT_CTRL = 0x10
    const val RIGHT_SHIFT = 0x20
    const val RIGHT_ALT = 0x40
    const val RIGHT_GUI = 0x80

    fun format(mask: Int): String {
        if (mask == 0) return ""
        val parts = mutableListOf<String>()
        if (mask and (LEFT_CTRL or RIGHT_CTRL) != 0) parts += "Ctrl"
        if (mask and (LEFT_ALT or RIGHT_ALT) != 0) parts += "Alt"
        if (mask and (LEFT_SHIFT or RIGHT_SHIFT) != 0) parts += "Shift"
        if (mask and (LEFT_GUI or RIGHT_GUI) != 0) parts += "Win"
        return parts.joinToString("+")
    }
}

object HidMouseButtons {
    const val NONE = 0x00
    const val LEFT = 0x01
    const val RIGHT = 0x02
    const val MIDDLE = 0x04
    const val BACK = 0x08
    const val FORWARD = 0x10

    val OPTIONS = listOf(
        LEFT to "ЛКМ (Left)",
        RIGHT to "ПКМ (Right)",
        MIDDLE to "СКМ (Middle)",
        BACK to "Мышь Назад (Btn 4)",
        FORWARD to "Мышь Вперёд (Btn 5)"
    )
}

object HidKeyCodes {
    const val NONE = 0x00
    const val A = 0x04
    const val B = 0x05
    const val C = 0x06
    const val D = 0x07
    const val E = 0x08
    const val F = 0x09
    const val G = 0x0A
    const val H = 0x0B
    const val I = 0x0C
    const val J = 0x0D
    const val K = 0x0E
    const val L = 0x0F
    const val M = 0x10
    const val N = 0x11
    const val O = 0x12
    const val P = 0x13
    const val Q = 0x14
    const val R = 0x15
    const val S = 0x16
    const val T = 0x17
    const val U = 0x18
    const val V = 0x19
    const val W = 0x1A
    const val X = 0x1B
    const val Y = 0x1C
    const val Z = 0x1D

    const val NUM_1 = 0x1E
    const val NUM_2 = 0x1F
    const val NUM_3 = 0x20
    const val NUM_4 = 0x21
    const val NUM_5 = 0x22
    const val NUM_6 = 0x23
    const val NUM_7 = 0x24
    const val NUM_8 = 0x25
    const val NUM_9 = 0x26
    const val NUM_0 = 0x27

    const val ENTER = 0x28
    const val ESC = 0x29
    const val BACKSPACE = 0x2A
    const val TAB = 0x2B
    const val SPACE = 0x2C
    const val MINUS = 0x2D
    const val EQUAL = 0x2E
    const val LEFT_BRACE = 0x2F
    const val RIGHT_BRACE = 0x30
    const val BACKSLASH = 0x31
    const val SEMICOLON = 0x33
    const val APOSTROPHE = 0x34
    const val GRAVE = 0x35
    const val COMMA = 0x36
    const val DOT = 0x37
    const val SLASH = 0x38
    const val CAPS_LOCK = 0x39

    const val F1 = 0x3A
    const val F2 = 0x3B
    const val F3 = 0x3C
    const val F4 = 0x3D
    const val F5 = 0x3E
    const val F6 = 0x3F
    const val F7 = 0x40
    const val F8 = 0x41
    const val F9 = 0x42
    const val F10 = 0x43
    const val F11 = 0x44
    const val F12 = 0x45

    const val PRINT_SCREEN = 0x46
    const val SCROLL_LOCK = 0x47
    const val PAUSE = 0x48
    const val INSERT = 0x49
    const val HOME = 0x4A
    const val PAGE_UP = 0x4B
    const val DELETE = 0x4C
    const val END = 0x4D
    const val PAGE_DOWN = 0x4E
    const val RIGHT_ARROW = 0x4F
    const val LEFT_ARROW = 0x50
    const val DOWN_ARROW = 0x51
    const val UP_ARROW = 0x52

    const val CONTEXT_MENU = 0x65

    data class KeyOption(val code: Int, val name: String, val category: String)

    val ALL_OPTIONS: List<KeyOption> = listOf(
        // Special / Navigation
        KeyOption(NONE, "Только модификатор (Win/Ctrl/...)", "Управление"),
        KeyOption(ENTER, "Enter", "Управление"),
        KeyOption(ESC, "Escape (Esc)", "Управление"),
        KeyOption(SPACE, "Space (Пробел)", "Управление"),
        KeyOption(BACKSPACE, "Backspace", "Управление"),
        KeyOption(TAB, "Tab", "Управление"),
        KeyOption(DELETE, "Delete", "Управление"),
        KeyOption(INSERT, "Insert", "Управление"),
        KeyOption(UP_ARROW, "Стрелка Вверх (Up)", "Навигация"),
        KeyOption(DOWN_ARROW, "Стрелка Вниз (Down)", "Навигация"),
        KeyOption(LEFT_ARROW, "Стрелка Влево (Left)", "Навигация"),
        KeyOption(RIGHT_ARROW, "Стрелка Вправо (Right)", "Навигация"),
        KeyOption(HOME, "Home", "Навигация"),
        KeyOption(END, "End", "Навигация"),
        KeyOption(PAGE_UP, "Page Up", "Навигация"),
        KeyOption(PAGE_DOWN, "Page Down", "Навигация"),
        KeyOption(PRINT_SCREEN, "Print Screen", "Управление"),
        KeyOption(CAPS_LOCK, "Caps Lock", "Управление"),
        KeyOption(CONTEXT_MENU, "Menu (Контекст)", "Управление"),
        // F-keys
        KeyOption(F1, "F1", "F-клавиши"),
        KeyOption(F2, "F2", "F-клавиши"),
        KeyOption(F3, "F3", "F-клавиши"),
        KeyOption(F4, "F4", "F-клавиши"),
        KeyOption(F5, "F5", "F-клавиши"),
        KeyOption(F6, "F6", "F-клавиши"),
        KeyOption(F7, "F7", "F-клавиши"),
        KeyOption(F8, "F8", "F-клавиши"),
        KeyOption(F9, "F9", "F-клавиши"),
        KeyOption(F10, "F10", "F-клавиши"),
        KeyOption(F11, "F11", "F-клавиши"),
        KeyOption(F12, "F12", "F-клавиши"),
        // Letters
        KeyOption(A, "A", "Буквы"),
        KeyOption(B, "B", "Буквы"),
        KeyOption(C, "C", "Буквы"),
        KeyOption(D, "D", "Буквы"),
        KeyOption(E, "E", "Буквы"),
        KeyOption(F, "F", "Буквы"),
        KeyOption(G, "G", "Буквы"),
        KeyOption(H, "H", "Буквы"),
        KeyOption(I, "I", "Буквы"),
        KeyOption(J, "J", "Буквы"),
        KeyOption(K, "K", "Буквы"),
        KeyOption(L, "L", "Буквы"),
        KeyOption(M, "M", "Буквы"),
        KeyOption(N, "N", "Буквы"),
        KeyOption(O, "O", "Буквы"),
        KeyOption(P, "P", "Буквы"),
        KeyOption(Q, "Q", "Буквы"),
        KeyOption(R, "R", "Буквы"),
        KeyOption(S, "S", "Буквы"),
        KeyOption(T, "T", "Буквы"),
        KeyOption(U, "U", "Буквы"),
        KeyOption(V, "V", "Буквы"),
        KeyOption(W, "W", "Буквы"),
        KeyOption(X, "X", "Буквы"),
        KeyOption(Y, "Y", "Буквы"),
        KeyOption(Z, "Z", "Буквы"),
        // Numbers
        KeyOption(NUM_1, "1", "Цифры"),
        KeyOption(NUM_2, "2", "Цифры"),
        KeyOption(NUM_3, "3", "Цифры"),
        KeyOption(NUM_4, "4", "Цифры"),
        KeyOption(NUM_5, "5", "Цифры"),
        KeyOption(NUM_6, "6", "Цифры"),
        KeyOption(NUM_7, "7", "Цифры"),
        KeyOption(NUM_8, "8", "Цифры"),
        KeyOption(NUM_9, "9", "Цифры"),
        KeyOption(NUM_0, "0", "Цифры"),
        // Punctuation
        KeyOption(MINUS, "- / _", "Символы"),
        KeyOption(EQUAL, "= / +", "Символы"),
        KeyOption(LEFT_BRACE, "[", "Символы"),
        KeyOption(RIGHT_BRACE, "]", "Символы"),
        KeyOption(SLASH, "/ / ?", "Символы"),
        KeyOption(COMMA, ",", "Символы"),
        KeyOption(DOT, ".", "Символы"),
        KeyOption(GRAVE, "` / ~", "Символы")
    )

    fun nameOf(code: Int): String =
        ALL_OPTIONS.firstOrNull { it.code == code }?.name ?: "0x${code.toString(16).uppercase()}"
}

object HidConsumerCodes {
    const val POWER = 0x0030
    const val MENU = 0x0040
    const val MENU_PICK = 0x0041
    const val MENU_UP = 0x0042
    const val MENU_DOWN = 0x0043
    const val MENU_LEFT = 0x0044
    const val MENU_RIGHT = 0x0045
    const val MENU_ESCAPE = 0x0046
    const val BRIGHTNESS_UP = 0x006F
    const val BRIGHTNESS_DOWN = 0x0070
    const val CHANNEL_UP = 0x009C
    const val CHANNEL_DOWN = 0x009D
    const val PLAY = 0x00B0
    const val PAUSE = 0x00B1
    const val FAST_FORWARD = 0x00B3
    const val REWIND = 0x00B4
    const val NEXT_TRACK = 0x00B5
    const val PREV_TRACK = 0x00B6
    const val STOP = 0x00B7
    const val PLAY_PAUSE = 0x00CD
    const val MUTE = 0x00E2
    const val VOLUME_UP = 0x00E9
    const val VOLUME_DOWN = 0x00EA
    const val CALCULATOR = 0x0192
    const val FILE_BROWSER = 0x0194
    const val AC_SEARCH = 0x0221
    const val AC_HOME = 0x0223
    const val AC_BACK = 0x0224
    const val AC_FORWARD = 0x0225
    const val AC_REFRESH = 0x0227
    const val AC_BOOKMARKS = 0x022A

    data class ConsumerOption(val code: Int, val name: String)

    val ALL_OPTIONS: List<ConsumerOption> = listOf(
        ConsumerOption(PLAY_PAUSE, "Play / Pause"),
        ConsumerOption(NEXT_TRACK, "Следующий трек"),
        ConsumerOption(PREV_TRACK, "Предыдущий трек"),
        ConsumerOption(FAST_FORWARD, "Перемотка вперёд"),
        ConsumerOption(REWIND, "Перемотка назад"),
        ConsumerOption(STOP, "Стоп"),
        ConsumerOption(VOLUME_UP, "Громкость +"),
        ConsumerOption(VOLUME_DOWN, "Громкость -"),
        ConsumerOption(MUTE, "Без звука (Mute)"),
        ConsumerOption(AC_HOME, "TV Домой (Home)"),
        ConsumerOption(AC_BACK, "TV Назад (Back)"),
        ConsumerOption(AC_SEARCH, "Поиск / Голос (Search)"),
        ConsumerOption(MENU, "Меню (Menu)"),
        ConsumerOption(POWER, "Питание / Сон (Power)"),
        ConsumerOption(CHANNEL_UP, "Канал +"),
        ConsumerOption(CHANNEL_DOWN, "Канал -"),
        ConsumerOption(BRIGHTNESS_UP, "Яркость +"),
        ConsumerOption(BRIGHTNESS_DOWN, "Яркость -"),
        ConsumerOption(MENU_PICK, "Menu OK / Select"),
        ConsumerOption(AC_REFRESH, "Обновить (Refresh)"),
        ConsumerOption(AC_FORWARD, "Браузер Вперёд"),
        ConsumerOption(CALCULATOR, "Калькулятор"),
        ConsumerOption(FILE_BROWSER, "Проводник")
    )

    fun nameOf(code: Int): String =
        ALL_OPTIONS.firstOrNull { it.code == code }?.name ?: "0x${code.toString(16).uppercase()}"
}
