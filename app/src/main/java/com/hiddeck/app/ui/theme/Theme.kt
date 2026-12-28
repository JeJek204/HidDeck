package com.hiddeck.app.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Pure AMOLED + One UI + full System Monet (android.R.color.system_accent* / system_neutral*).
 */
object DeckColors {
    val AmoledBlack = Color(0xFF000000)

    // Semantic statuses (soft AMOLED-friendly tones)
    val EmeraldOk = Color(0xFF34D399)
    val EmeraldContainer = Color(0xFF0A2E22)
    val EmeraldOnContainer = Color(0xFF6EE7B7)

    val AmberWarn = Color(0xFFFBBF24)
    val RoseDanger = Color(0xFFFB7185)
    val RoseContainer = Color(0xFF33111B)
    val RoseOnContainer = Color(0xFFFDA4AF)

    // Preset accent hex constants mapped dynamically to System Monet containers
    const val HEX_CYAN = 0xFF0E7490L
    const val HEX_INDIGO = 0xFF3730A3L
    const val HEX_EMERALD = 0xFF047857L
    const val HEX_ROSE = 0xFF9F1239L
    const val HEX_AMBER = 0xFF92400EL
    const val HEX_SLATE = 0xFF1E293BL
}

private val FallbackAmoledScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF071E3D),
    primaryContainer = Color(0xFF193252),
    onPrimaryContainer = Color(0xFFD2E3FC),
    secondary = Color(0xFFB4A7F5),
    onSecondary = Color(0xFF1F164B),
    secondaryContainer = Color(0xFF2A244A),
    onSecondaryContainer = Color(0xFFE6DEFF),
    tertiary = Color(0xFF7DD3C0),
    onTertiary = Color(0xFF062922),
    tertiaryContainer = Color(0xFF13332C),
    onTertiaryContainer = Color(0xFFC2F5E9),
    background = DeckColors.AmoledBlack,
    onBackground = Color(0xFFF5F6FA),
    surface = DeckColors.AmoledBlack,
    onSurface = Color(0xFFF5F6FA),
    surfaceVariant = Color(0xFF17181E),
    onSurfaceVariant = Color(0xFF9CA3AF),
    surfaceContainerLowest = DeckColors.AmoledBlack,
    surfaceContainerLow = Color(0xFF101115),
    surfaceContainer = Color(0xFF17181E),
    surfaceContainerHigh = Color(0xFF21232B),
    surfaceContainerHighest = Color(0xFF2B2E39),
    outline = Color(0xFF2D303B),
    outlineVariant = Color(0xFF1D1F27),
    error = DeckColors.RoseDanger,
    onError = Color(0xFF3B0914)
)

/**
 * Resolves a widget's container & content colors directly from the active System Monet palette.
 */
fun resolveWidgetTonalColors(colorHex: Long?, scheme: ColorScheme): Pair<Color, Color> {
    return when (colorHex) {
        null -> scheme.surfaceContainer to scheme.onSurface
        DeckColors.HEX_SLATE -> scheme.surfaceContainerHigh to scheme.onSurface
        DeckColors.HEX_CYAN -> scheme.primaryContainer to scheme.onPrimaryContainer
        DeckColors.HEX_INDIGO -> scheme.secondaryContainer to scheme.onSecondaryContainer
        DeckColors.HEX_AMBER -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        DeckColors.HEX_EMERALD -> DeckColors.EmeraldContainer to DeckColors.EmeraldOnContainer
        DeckColors.HEX_ROSE -> DeckColors.RoseContainer to DeckColors.RoseOnContainer
        else -> {
            val raw = Color(colorHex)
            val blended = lerp(scheme.surfaceContainer, raw, 0.58f)
            blended to Color.White
        }
    }
}

@Composable
fun HidDeckTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    // Re-read Monet resources automatically if system theme / wallpaper palette changes
    @Suppress("UNUSED_VARIABLE")
    val config = LocalConfiguration.current

    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        fun sysColor(resId: Int) = Color(ContextCompat.getColor(context, resId))

        val dyn = dynamicDarkColorScheme(context)
        val accent1_100 = sysColor(android.R.color.system_accent1_100)
        val accent1_200 = sysColor(android.R.color.system_accent1_200)
        val accent1_700 = sysColor(android.R.color.system_accent1_700)
        val accent1_800 = sysColor(android.R.color.system_accent1_800)

        val accent2_100 = sysColor(android.R.color.system_accent2_100)
        val accent2_200 = sysColor(android.R.color.system_accent2_200)
        val accent2_700 = sysColor(android.R.color.system_accent2_700)
        val accent2_800 = sysColor(android.R.color.system_accent2_800)

        val accent3_100 = sysColor(android.R.color.system_accent3_100)
        val accent3_200 = sysColor(android.R.color.system_accent3_200)
        val accent3_700 = sysColor(android.R.color.system_accent3_700)

        val neutral1_100 = sysColor(android.R.color.system_neutral1_100)
        val neutral1_900 = sysColor(android.R.color.system_neutral1_900)
        val neutral2_300 = sysColor(android.R.color.system_neutral2_300)
        val neutral2_700 = sysColor(android.R.color.system_neutral2_700)
        val neutral2_800 = sysColor(android.R.color.system_neutral2_800)
        val neutral2_900 = sysColor(android.R.color.system_neutral2_900)

        // True Pure AMOLED (#000000) base with authentic System Monet tonal surfaces
        val sheetBg = lerp(DeckColors.AmoledBlack, neutral1_900, 0.58f)
        val cardBg = lerp(neutral1_900, accent1_800, 0.14f)
        val cardHighBg = lerp(neutral2_800, accent1_800, 0.22f)
        val cardHighestBg = lerp(neutral2_700, accent1_700, 0.28f)

        dyn.copy(
            primary = accent1_200,
            onPrimary = accent1_800,
            primaryContainer = accent1_700,
            onPrimaryContainer = accent1_100,
            secondary = accent2_200,
            onSecondary = accent2_800,
            secondaryContainer = accent2_700,
            onSecondaryContainer = accent2_100,
            tertiary = accent3_200,
            tertiaryContainer = accent3_700,
            onTertiaryContainer = accent3_100,
            background = DeckColors.AmoledBlack,
            onBackground = neutral1_100,
            surface = DeckColors.AmoledBlack,
            onSurface = neutral1_100,
            surfaceVariant = cardBg,
            onSurfaceVariant = neutral2_300,
            surfaceContainerLowest = DeckColors.AmoledBlack,
            surfaceContainerLow = sheetBg,
            surfaceContainer = cardBg,
            surfaceContainerHigh = cardHighBg,
            surfaceContainerHighest = cardHighestBg,
            outline = neutral2_700,
            outlineVariant = lerp(neutral2_900, neutral2_800, 0.55f)
        )
    } else {
        FallbackAmoledScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
