
package compose.project.sit_research_hub.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

// Shared SIT Research Hub palette
val ResearchBlue = Color(0xFF263A63)
val ResearchLightBlue = Color(0xFF4776B4)
val ResearchPaleBlue = Color(0xFFEAF0FA)
val ResearchBackground = Color(0xFFF4F7FB)

private val LightColors = lightColorScheme(
    primary = ResearchBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE8F8),
    onPrimaryContainer = ResearchBlue,

    secondary = ResearchLightBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5EDF8),
    onSecondaryContainer = ResearchBlue,

    tertiary = ResearchPaleBlue,
    onTertiary = ResearchBlue,
    tertiaryContainer = ResearchPaleBlue,
    onTertiaryContainer = ResearchBlue,

    background = ResearchBackground,
    onBackground = Color(0xFF172033),

    // Shared surfaces for cards, menus, dropdowns and dialogs
    surface = Color.White,
    onSurface = Color(0xFF172033),
    surfaceVariant = Color(0xFFE8EEF7),
    onSurfaceVariant = Color(0xFF46546A),
    surfaceTint = ResearchBlue,

    surfaceDim = Color(0xFFDCE4EF),
    surfaceBright = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFD),
    surfaceContainer = Color(0xFFF0F4FA),
    surfaceContainerHigh = Color(0xFFE8EEF7),
    surfaceContainerHighest = Color(0xFFDCE6F2),

    inverseSurface = Color(0xFF29364A),
    inverseOnSurface = Color(0xFFF4F7FB),

    outline = ResearchLightBlue,
    outlineVariant = Color(0xFFC8D5E6),

    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),

    scrim = Color(0x990D1624)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9BB8DF),
    onPrimary = Color(0xFF102039),
    primaryContainer = Color(0xFF304766),
    onPrimaryContainer = Color(0xFFE8EEF7),

    secondary = Color(0xFF86A9D4),
    onSecondary = Color(0xFF07111F),
    secondaryContainer = Color(0xFF3A5273),
    onSecondaryContainer = Color(0xFFE8EEF7),

    tertiary = Color(0xFF304766),
    onTertiary = Color(0xFFE8EEF7),
    tertiaryContainer = Color(0xFF304766),
    onTertiaryContainer = Color(0xFFE8EEF7),

    background = Color(0xFF0D1624),
    onBackground = Color(0xFFE8EEF7),

    surface = Color(0xFF172337),
    onSurface = Color(0xFFE8EEF7),
    surfaceVariant = Color(0xFF22334B),
    onSurfaceVariant = Color(0xFFB9C7DA),
    surfaceTint = Color(0xFFA9C5EE),

    surfaceDim = Color(0xFF0D1624),
    surfaceBright = Color(0xFF354963),
    surfaceContainerLowest = Color(0xFF0A1220),
    surfaceContainerLow = Color(0xFF111D2E),
    surfaceContainer = Color(0xFF172337),
    surfaceContainerHigh = Color(0xFF1D2B40),
    surfaceContainerHighest = Color(0xFF26374F),

    inverseSurface = Color(0xFFE8EEF7),
    inverseOnSurface = Color(0xFF172337),

    outline = Color(0xFF71839C),
    outlineVariant = Color(0xFF3B4C64),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    scrim = Color(0x99000000)
)

private val AppTypography = Typography().copy(
    displayLarge = Typography().displayLarge.copy(fontSize = 59.sp),
    displayMedium = Typography().displayMedium.copy(fontSize = 47.sp),
    displaySmall = Typography().displaySmall.copy(fontSize = 38.sp),

    headlineLarge = Typography().headlineLarge.copy(fontSize = 34.sp),
    headlineMedium = Typography().headlineMedium.copy(fontSize = 30.sp),
    headlineSmall = Typography().headlineSmall.copy(fontSize = 26.sp),

    titleLarge = Typography().titleLarge.copy(fontSize = 24.sp),
    titleMedium = Typography().titleMedium.copy(fontSize = 18.sp),
    titleSmall = Typography().titleSmall.copy(fontSize = 16.sp),

    bodyLarge = Typography().bodyLarge.copy(fontSize = 18.sp),
    bodyMedium = Typography().bodyMedium.copy(fontSize = 16.sp),
    bodySmall = Typography().bodySmall.copy(fontSize = 14.sp),

    labelLarge = Typography().labelLarge.copy(fontSize = 16.sp),
    labelMedium = Typography().labelMedium.copy(fontSize = 14.sp),
    labelSmall = Typography().labelSmall.copy(fontSize = 13.sp)
)

@Composable
fun ResearchHubTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
