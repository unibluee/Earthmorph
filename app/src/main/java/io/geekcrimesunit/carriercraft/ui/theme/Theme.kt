package io.geekcrimesunit.carriercraft.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.geekcrimesunit.carriercraft.data.ThemeSettings
import io.geekcrimesunit.carriercraft.data.UiStyle

data class PresetPalette(
    val name: String,
    val previewColor: Color,
    val light: ColorScheme,
    val dark: ColorScheme,
)

val PresetColorPalettes: List<PresetPalette> = listOf(
    PresetPalette(
        name = "Sapphire",
        previewColor = Color(0xFF2563EB),
        light = lightColorScheme(
            primary = Color(0xFF2563EB),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDBEAFE),
            onPrimaryContainer = Color(0xFF1E3A8A),
            secondary = Color(0xFF0284C7),
            secondaryContainer = Color(0xFFE0F2FE),
            surface = Color(0xFFF7F9FC),
            background = Color(0xFFF7F9FC),
        ),
        dark = darkColorScheme(
            primary = Color(0xFF60A5FA),
            onPrimary = Color(0xFF0F172A),
            primaryContainer = Color(0xFF1E3A8A),
            onPrimaryContainer = Color(0xFFDBEAFE),
            secondary = Color(0xFF38BDF8),
            secondaryContainer = Color(0xFF0C4A6E),
            surface = Color(0xFF0B1120),
            background = Color(0xFF0B1120),
        ),
    ),
    PresetPalette(
        name = "Emerald",
        previewColor = Color(0xFF059669),
        light = lightColorScheme(
            primary = Color(0xFF059669),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD1FAE5),
            onPrimaryContainer = Color(0xFF064E3B),
            secondary = Color(0xFF0D9488),
            secondaryContainer = Color(0xFFCCFBF1),
            surface = Color(0xFFF6FBF9),
            background = Color(0xFFF6FBF9),
        ),
        dark = darkColorScheme(
            primary = Color(0xFF34D399),
            onPrimary = Color(0xFF022C22),
            primaryContainer = Color(0xFF065F46),
            onPrimaryContainer = Color(0xFFD1FAE5),
            secondary = Color(0xFF2DD4BF),
            secondaryContainer = Color(0xFF115E59),
            surface = Color(0xFF071310),
            background = Color(0xFF071310),
        ),
    ),
    PresetPalette(
        name = "Violet",
        previewColor = Color(0xFF7C3AED),
        light = lightColorScheme(
            primary = Color(0xFF7C3AED),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEDE9FE),
            onPrimaryContainer = Color(0xFF4C1D95),
            secondary = Color(0xFF9333EA),
            secondaryContainer = Color(0xFFF3E8FF),
            surface = Color(0xFFFAF8FF),
            background = Color(0xFFFAF8FF),
        ),
        dark = darkColorScheme(
            primary = Color(0xFFA78BFA),
            onPrimary = Color(0xFF1E1B4B),
            primaryContainer = Color(0xFF4C1D95),
            onPrimaryContainer = Color(0xFFEDE9FE),
            secondary = Color(0xFFC084FC),
            secondaryContainer = Color(0xFF581C87),
            surface = Color(0xFF0F0B1A),
            background = Color(0xFF0F0B1A),
        ),
    ),
    PresetPalette(
        name = "Coral",
        previewColor = Color(0xFFEA580C),
        light = lightColorScheme(
            primary = Color(0xFFEA580C),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFEDD5),
            onPrimaryContainer = Color(0xFF7C2D12),
            secondary = Color(0xFFD97706),
            secondaryContainer = Color(0xFFFEF3C7),
            surface = Color(0xFFFFFAF5),
            background = Color(0xFFFFFAF5),
        ),
        dark = darkColorScheme(
            primary = Color(0xFFFB923C),
            onPrimary = Color(0xFF431407),
            primaryContainer = Color(0xFF7C2D12),
            onPrimaryContainer = Color(0xFFFFEDD5),
            secondary = Color(0xFFFBBF24),
            secondaryContainer = Color(0xFF78350F),
            surface = Color(0xFF170E09),
            background = Color(0xFF170E09),
        ),
    ),
    PresetPalette(
        name = "Rose",
        previewColor = Color(0xFFE11D48),
        light = lightColorScheme(
            primary = Color(0xFFE11D48),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFE4E6),
            onPrimaryContainer = Color(0xFF881337),
            secondary = Color(0xFFDB2777),
            secondaryContainer = Color(0xFFFCE7F3),
            surface = Color(0xFFFFF8F9),
            background = Color(0xFFFFF8F9),
        ),
        dark = darkColorScheme(
            primary = Color(0xFFFB7185),
            onPrimary = Color(0xFF4C0519),
            primaryContainer = Color(0xFF881337),
            onPrimaryContainer = Color(0xFFFFE4E6),
            secondary = Color(0xFFF472B6),
            secondaryContainer = Color(0xFF831843),
            surface = Color(0xFF17090D),
            background = Color(0xFF17090D),
        ),
    ),
    PresetPalette(
        name = "Cyan",
        previewColor = Color(0xFF0891B2),
        light = lightColorScheme(
            primary = Color(0xFF0891B2),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFCFFAFE),
            onPrimaryContainer = Color(0xFF164E63),
            secondary = Color(0xFF0284C7),
            secondaryContainer = Color(0xFFE0F2FE),
            surface = Color(0xFFF5FCFE),
            background = Color(0xFFF5FCFE),
        ),
        dark = darkColorScheme(
            primary = Color(0xFF22D3EE),
            onPrimary = Color(0xFF083344),
            primaryContainer = Color(0xFF155E75),
            onPrimaryContainer = Color(0xFFCFFAFE),
            secondary = Color(0xFF38BDF8),
            secondaryContainer = Color(0xFF0C4A6E),
            surface = Color(0xFF071418),
            background = Color(0xFF071418),
        ),
    ),
)

val LocalUiStyle = staticCompositionLocalOf { UiStyle.MATERIAL }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun CarrierCraftTheme(
    settings: ThemeSettings,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseScheme = when {
        settings.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            val palette = PresetColorPalettes[settings.presetColorIndex.coerceIn(0, PresetColorPalettes.lastIndex)]
            if (darkTheme) palette.dark else palette.light
        }
    }

    val styledScheme = when (settings.uiStyle) {
        UiStyle.MATERIAL -> baseScheme
        UiStyle.MIUIX -> baseScheme.copy(
            background = if (darkTheme) Color(0xFF000000) else Color(0xFFF2F3F7),
            surface = if (darkTheme) Color(0xFF000000) else Color(0xFFF2F3F7),
            surfaceVariant = if (darkTheme) Color(0xFF1C1C1E) else Color(0xFFFFFFFF),
        )
        UiStyle.LIQUID_GLASS -> baseScheme.copy(
            background = Color.Transparent,
            surface = Color.Transparent,
        )
    }

    CompositionLocalProvider(
        LocalUiStyle provides settings.uiStyle,
        LocalIsDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = styledScheme,
            content = content
        )
    }
}

@Composable
fun StyledAppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val uiStyle = LocalUiStyle.current
    val dark = LocalIsDarkTheme.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val bgModifier = when (uiStyle) {
        UiStyle.LIQUID_GLASS -> {
            val baseColor = if (dark) Color(0xFF070D19) else Color(0xFFEAF3FF)
            val glow1 = primary.copy(alpha = if (dark) 0.34f else 0.24f)
            val glow2 = secondary.copy(alpha = if (dark) 0.25f else 0.18f)
            modifier
                .fillMaxSize()
                .background(baseColor)
                .background(
                    Brush.radialGradient(
                        colors = listOf(glow1, Color.Transparent),
                        center = Offset(180f, 160f),
                        radius = 900f
                    )
                )
                .background(
                    Brush.radialGradient(
                        colors = listOf(glow2, Color.Transparent),
                        center = Offset(950f, 1600f),
                        radius = 1000f
                    )
                )
        }
        else -> modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    }

    Box(modifier = bgModifier, content = content)
}

@Composable
fun StyledCard(
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val uiStyle = LocalUiStyle.current
    val dark = LocalIsDarkTheme.current
    val cs = MaterialTheme.colorScheme

    when (uiStyle) {
        UiStyle.MATERIAL -> {
            Card(
                modifier = modifier,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (emphasized) {
                        cs.primaryContainer.copy(alpha = 0.85f)
                    } else {
                        cs.surfaceVariant.copy(alpha = 0.48f)
                    }
                ),
                content = content
            )
        }

        UiStyle.MIUIX -> {
            val container = when {
                emphasized && dark -> cs.primaryContainer.copy(alpha = 0.55f)
                emphasized -> cs.primaryContainer.copy(alpha = 0.55f)
                dark -> Color(0xFF1C1C1E)
                else -> Color.White
            }
            val border = BorderStroke(
                width = 0.6.dp,
                color = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
            )
            Card(
                modifier = modifier,
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = container),
                border = border,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                content = content
            )
        }

        UiStyle.LIQUID_GLASS -> {
            val glassFill = when {
                emphasized && dark -> cs.primary.copy(alpha = 0.24f)
                emphasized -> cs.primary.copy(alpha = 0.16f)
                dark -> Color.White.copy(alpha = 0.10f)
                else -> Color.White.copy(alpha = 0.62f)
            }
            val specularBorder = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (dark) {
                        listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color.White.copy(alpha = 0.06f),
                            cs.primary.copy(alpha = 0.25f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.92f),
                            Color.White.copy(alpha = 0.35f),
                            cs.primary.copy(alpha = 0.22f)
                        )
                    }
                )
            )
            Card(
                modifier = modifier,
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = glassFill),
                border = specularBorder,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                content = content
            )
        }
    }
}
