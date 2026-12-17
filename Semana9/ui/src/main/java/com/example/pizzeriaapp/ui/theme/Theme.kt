package com.example.pizzeriaapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Paleta cálida: terracota, crema, carbón y verde oliva.
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFB44425),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCF),
    onPrimaryContainer = Color(0xFF371108),

    secondary = Color(0xFF52633A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEBC5),
    onSecondaryContainer = Color(0xFF18220D),

    tertiary = Color(0xFF79543B),
    onTertiary = Color.White,

    background = Color(0xFFFFF8EF),
    onBackground = Color(0xFF292524),
    surface = Color(0xFFFFFBF6),
    onSurface = Color(0xFF292524),
    surfaceVariant = Color(0xFFF0E4D8),
    onSurfaceVariant = Color(0xFF52463F),
    outline = Color(0xFF85756D),
    outlineVariant = Color(0xFFD8C6B8)
)

// Equivalentes cálidos para dispositivos con modo oscuro.
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB59D),
    onPrimary = Color(0xFF5B1E0C),
    primaryContainer = Color(0xFF85361F),
    onPrimaryContainer = Color(0xFFFFDBCF),

    secondary = Color(0xFFBDD18F),
    onSecondary = Color(0xFF263315),
    secondaryContainer = Color(0xFF3D4B29),
    onSecondaryContainer = Color(0xFFD5E8BD),

    tertiary = Color(0xFFE0B899),
    onTertiary = Color(0xFF422B1D),

    background = Color(0xFF1D1A18),
    onBackground = Color(0xFFF0E8DF),
    surface = Color(0xFF24201D),
    onSurface = Color(0xFFF0E8DF),
    surfaceVariant = Color(0xFF473A32),
    onSurfaceVariant = Color(0xFFD6C4BA),
    outline = Color(0xFF9F8D82),
    outlineVariant = Color(0xFF55463C)
)

@Composable
fun PizzeriaAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Desactivado por defecto: los colores dinámicos de Android
    // reemplazarían nuestra paleta personalizada.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
