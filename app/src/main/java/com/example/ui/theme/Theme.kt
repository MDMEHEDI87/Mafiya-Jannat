package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MidnightJasmineColorScheme = darkColorScheme(
    primary = SoftBlueGlow,
    onPrimary = AbsoluteBlack,
    primaryContainer = RoyalBlue,
    onPrimaryContainer = PearlWhite,
    secondary = ChampagneSilver,
    onSecondary = MidnightBlack,
    secondaryContainer = DeepNavy,
    onSecondaryContainer = JasmineWhite,
    tertiary = SubtleLavender,
    onTertiary = AbsoluteBlack,
    background = AbsoluteBlack,
    onBackground = JasmineWhite,
    surface = MidnightBlack,
    onSurface = PearlWhite,
    surfaceVariant = DeepNavy,
    onSurfaceVariant = ChampagneSilver,
    outline = ChampagneSilver.copy(alpha = 0.35f),
    outlineVariant = SoftBlueGlow.copy(alpha = 0.22f),
)

private val JasmineShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun JasminePromiseTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MidnightJasmineColorScheme,
        typography = JasmineTypography,
        shapes = JasmineShapes,
        content = content,
    )
}
