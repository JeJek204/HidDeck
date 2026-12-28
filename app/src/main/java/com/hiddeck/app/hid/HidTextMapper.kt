package com.hiddeck.app.hid

/**
 * Maps Unicode characters (US-ASCII + Russian ЙЦУКЕН physical QWERTY positions)
 * to HID (keyCode, modifiers).
 */
object HidTextMapper {
    data class KeyStroke(val keyCode: Int, val modifiers: Int = 0)

    private val charMap: Map<Char, KeyStroke> = buildMap {
        // Lowercase English a-z
        for (i in 0 until 26) {
            val lower = ('a' + i)
            val upper = ('A' + i)
            val code = HidKeyCodes.A + i
            put(lower, KeyStroke(code, 0))
            put(upper, KeyStroke(code, HidModifiers.LEFT_SHIFT))
        }

        // Digits & shifted symbols (US QWERTY)
        val digits = listOf(
            '1' to '!', '2' to '@', '3' to '#', '4' to '$', '5' to '%',
            '6' to '^', '7' to '&', '8' to '*', '9' to '(', '0' to ')'
        )
        digits.forEachIndexed { idx, (normal, shifted) ->
            val code = HidKeyCodes.NUM_1 + idx
            put(normal, KeyStroke(code, 0))
            put(shifted, KeyStroke(code, HidModifiers.LEFT_SHIFT))
        }

        // Whitespace & control
        put(' ', KeyStroke(HidKeyCodes.SPACE, 0))
        put('\n', KeyStroke(HidKeyCodes.ENTER, 0))
        put('\t', KeyStroke(HidKeyCodes.TAB, 0))

        // Punctuation (US QWERTY)
        put('-', KeyStroke(HidKeyCodes.MINUS, 0))
        put('_', KeyStroke(HidKeyCodes.MINUS, HidModifiers.LEFT_SHIFT))
        put('=', KeyStroke(HidKeyCodes.EQUAL, 0))
        put('+', KeyStroke(HidKeyCodes.EQUAL, HidModifiers.LEFT_SHIFT))
        put('[', KeyStroke(HidKeyCodes.LEFT_BRACE, 0))
        put('{', KeyStroke(HidKeyCodes.LEFT_BRACE, HidModifiers.LEFT_SHIFT))
        put(']', KeyStroke(HidKeyCodes.RIGHT_BRACE, 0))
        put('}', KeyStroke(HidKeyCodes.RIGHT_BRACE, HidModifiers.LEFT_SHIFT))
        put('\\', KeyStroke(HidKeyCodes.BACKSLASH, 0))
        put('|', KeyStroke(HidKeyCodes.BACKSLASH, HidModifiers.LEFT_SHIFT))
        put(';', KeyStroke(HidKeyCodes.SEMICOLON, 0))
        put(':', KeyStroke(HidKeyCodes.SEMICOLON, HidModifiers.LEFT_SHIFT))
        put('\'', KeyStroke(HidKeyCodes.APOSTROPHE, 0))
        put('"', KeyStroke(HidKeyCodes.APOSTROPHE, HidModifiers.LEFT_SHIFT))
        put('`', KeyStroke(HidKeyCodes.GRAVE, 0))
        put('~', KeyStroke(HidKeyCodes.GRAVE, HidModifiers.LEFT_SHIFT))
        put(',', KeyStroke(HidKeyCodes.COMMA, 0))
        put('<', KeyStroke(HidKeyCodes.COMMA, HidModifiers.LEFT_SHIFT))
        put('.', KeyStroke(HidKeyCodes.DOT, 0))
        put('>', KeyStroke(HidKeyCodes.DOT, HidModifiers.LEFT_SHIFT))
        put('/', KeyStroke(HidKeyCodes.SLASH, 0))
        put('?', KeyStroke(HidKeyCodes.SLASH, HidModifiers.LEFT_SHIFT))

        // Russian ЙЦУКЕН -> physical QWERTY scancodes (works when host is in RU layout)
        val ruPairs = listOf(
            'й' to HidKeyCodes.Q, 'ц' to HidKeyCodes.W, 'у' to HidKeyCodes.E,
            'к' to HidKeyCodes.R, 'е' to HidKeyCodes.T, 'н' to HidKeyCodes.Y,
            'г' to HidKeyCodes.U, 'ш' to HidKeyCodes.I, 'щ' to HidKeyCodes.O,
            'з' to HidKeyCodes.P, 'х' to HidKeyCodes.LEFT_BRACE, 'ъ' to HidKeyCodes.RIGHT_BRACE,
            'ф' to HidKeyCodes.A, 'ы' to HidKeyCodes.S, 'в' to HidKeyCodes.D,
            'а' to HidKeyCodes.F, 'п' to HidKeyCodes.G, 'р' to HidKeyCodes.H,
            'о' to HidKeyCodes.J, 'л' to HidKeyCodes.K, 'д' to HidKeyCodes.L,
            'ж' to HidKeyCodes.SEMICOLON, 'э' to HidKeyCodes.APOSTROPHE,
            'я' to HidKeyCodes.Z, 'ч' to HidKeyCodes.X, 'с' to HidKeyCodes.C,
            'м' to HidKeyCodes.V, 'и' to HidKeyCodes.B, 'т' to HidKeyCodes.N,
            'ь' to HidKeyCodes.M, 'б' to HidKeyCodes.COMMA, 'ю' to HidKeyCodes.DOT,
            'ё' to HidKeyCodes.GRAVE
        )
        for ((ch, code) in ruPairs) {
            put(ch, KeyStroke(code, 0))
            put(ch.uppercaseChar(), KeyStroke(code, HidModifiers.LEFT_SHIFT))
        }
    }

    fun mapChar(ch: Char): KeyStroke? = charMap[ch]
}
