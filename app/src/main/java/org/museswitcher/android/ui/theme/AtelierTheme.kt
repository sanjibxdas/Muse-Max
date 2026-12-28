package org.museswitcher.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AtelierPrimaryLight = Color(0xFF0064E0)
val AtelierPrimaryDark = Color(0xFF3B82F6)
val AtelierOnline = Color(0xFF0E9F6E)
val AtelierWarn = Color(0xFFC27803)
val AtelierDanger = Color(0xFFD92D4B)

data class AccentPreset(
    val key: String,
    val label: String,
    val lightPrimary: Color,
    val lightContainer: Color,
    val lightOnContainer: Color,
    val darkPrimary: Color,
    val darkContainer: Color,
    val darkOnContainer: Color,
)

val AccentPresets = listOf(
    AccentPreset(
        key = "blue",
        label = "Ocean",
        lightPrimary = Color(0xFF0064E0),
        lightContainer = Color(0xFFE6F0FF),
        lightOnContainer = Color(0xFF003B8E),
        darkPrimary = Color(0xFF3B82F6),
        darkContainer = Color(0xFF1A2B4C),
        darkOnContainer = Color(0xFFBFD7FF),
    ),
    AccentPreset(
        key = "emerald",
        label = "Emerald",
        lightPrimary = Color(0xFF0E9F6E),
        lightContainer = Color(0xFFE3F7EF),
        lightOnContainer = Color(0xFF065F46),
        darkPrimary = Color(0xFF34D399),
        darkContainer = Color(0xFF123228),
        darkOnContainer = Color(0xFFA7F3D0),
    ),
    AccentPreset(
        key = "violet",
        label = "Violet",
        lightPrimary = Color(0xFF7C3AED),
        lightContainer = Color(0xFFF0E9FF),
        lightOnContainer = Color(0xFF4C1D95),
        darkPrimary = Color(0xFFA78BFA),
        darkContainer = Color(0xFF281D45),
        darkOnContainer = Color(0xFFDDD6FE),
    ),
    AccentPreset(
        key = "coral",
        label = "Coral",
        lightPrimary = Color(0xFFFF3B30),
        lightContainer = Color(0xFFFFE9E7),
        lightOnContainer = Color(0xFF991B1B),
        darkPrimary = Color(0xFFFF6961),
        darkContainer = Color(0xFF3F1D1E),
        darkOnContainer = Color(0xFFFECACA),
    ),
    AccentPreset(
        key = "amber",
        label = "Amber",
        lightPrimary = Color(0xFFD97706),
        lightContainer = Color(0xFFFEF3C7),
        lightOnContainer = Color(0xFF78350F),
        darkPrimary = Color(0xFFFBBF24),
        darkContainer = Color(0xFF3A2910),
        darkOnContainer = Color(0xFFFDE68A),
    ),
)

fun resolveAccentPreset(key: String): AccentPreset =
    AccentPresets.firstOrNull { it.key == key } ?: AccentPresets.first()

@Composable
fun MuseAtelierTheme(
    darkModePref: String,
    accentPreset: String = "blue",
    content: @Composable () -> Unit,
) {
    val useDark = when (darkModePref) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val accent = resolveAccentPreset(accentPreset)

    val colors = if (useDark) {
        darkColorScheme(
            primary = accent.darkPrimary,
            onPrimary = Color.White,
            primaryContainer = accent.darkContainer,
            onPrimaryContainer = accent.darkOnContainer,
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = accent.darkContainer,
            onSecondaryContainer = accent.darkOnContainer,
            tertiary = Color(0xFF34D399),
            background = Color(0xFF11141B),
            onBackground = Color(0xFFF2F4F8),
            surface = Color(0xFF191E29),
            onSurface = Color(0xFFF2F4F8),
            surfaceVariant = Color(0xFF202635),
            onSurfaceVariant = Color(0xFF9BA6BA),
            surfaceContainerLowest = Color(0xFF11141B),
            surfaceContainerLow = Color(0xFF151922),
            surfaceContainer = Color(0xFF191E29),
            surfaceContainerHigh = Color(0xFF1E2432),
            surfaceContainerHighest = Color(0xFF252C3D),
            outline = Color(0xFF2B3245),
            outlineVariant = Color(0xFF23293A),
            error = Color(0xFFFB7185),
        )
    } else {
        lightColorScheme(
            primary = accent.lightPrimary,
            onPrimary = Color.White,
            primaryContainer = accent.lightContainer,
            onPrimaryContainer = accent.lightOnContainer,
            secondary = Color(0xFF4B5565),
            onSecondary = Color.White,
            secondaryContainer = accent.lightContainer,
            onSecondaryContainer = accent.lightOnContainer,
            tertiary = AtelierOnline,
            background = Color(0xFFF6F4EF),
            onBackground = Color(0xFF14171F),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF14171F),
            surfaceVariant = Color(0xFFEFEDE6),
            onSurfaceVariant = Color(0xFF5A6475),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFAF9F6),
            surfaceContainer = Color(0xFFF6F4EF),
            surfaceContainerHigh = Color(0xFFFFFFFF),
            surfaceContainerHighest = Color(0xFFEFEDE6),
            outline = Color(0xFFE4E0D6),
            outlineVariant = Color(0xFFECE8DF),
            error = AtelierDanger,
        )
    }

    MaterialTheme(
        colorScheme = colors,
        content = content,
    )
}
