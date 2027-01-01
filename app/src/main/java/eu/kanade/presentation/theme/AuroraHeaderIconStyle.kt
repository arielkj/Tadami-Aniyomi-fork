package eu.kanade.presentation.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import dev.chrisbanes.haze.HazeState
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.model.BottomNavAppearance
import eu.kanade.domain.ui.model.EInkProfile
import kotlinx.coroutines.flow.MutableStateFlow
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/**
 * Single source of truth for Aurora header / top bar icon button surfaces.
 *
 * "Lens" style: clean frosted glass fill with a top specular highlight rim,
 * so the button reads as a raised optical glass lens in both dark and light themes
 * with 100% artifact-free, uniform surface rendering.
 *
 * Used by Titles (library), Updates, Browse, Settings/More scaffolds,
 * History and Dictionary top bars, plus shared [AuroraAppBarActions].
 */
fun Modifier.auroraHeaderIconSurface(
    colors: AuroraColors,
    shape: Shape = CircleShape,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState? = null,
    scrollProgress: Float = 0f,
    isPosterMode: Boolean = false,
    // v7.9.64: con el modo Flotante activo, los iconos superiores llevan
    // la misma paleta que la cápsula (solo colores, mismo diseño).
    floatingPalette: Boolean = false,
): Modifier {
    if (colors.eInkProfile != EInkProfile.OFF) {
        return background(resolveAuroraIconSurfaceColor(colors), shape)
    }

    if (floatingPalette && colors.isDark) {
        return this
            .clip(shape)
            .background(color = FloatingNavPalette.Background, shape = shape)
            .border(width = 1.dp, color = FloatingNavPalette.Border, shape = shape)
    }

    val density = scrollProgress.coerceIn(0f, 1f)
    val useDarkLens = colors.isDark

    // Glass fill color with scroll densification.
    // v7.9.3: en AMOLED el fondo era negro puro opaco y los botones
    // circulares se veían como círculos negros sólidos sobre el póster
    // (detalle, 20 Nov). Ahora es cristal glass como las cápsulas de
    // género (Romance/Drama/Comedia): blanco translúcido con borde claro,
    // legible sobre el fondo negro y sobre la imagen.
    val glassColor = if (colors.isAmoled) {
        Color.White.copy(alpha = 0.16f + 0.10f * density)
    } else if (useDarkLens) {
        if (isPosterMode) {
            Color(0xFF161922).copy(alpha = 0.85f)
        } else {
            Color(0xFF161922).copy(alpha = 0.70f + 0.18f * density)
        }
    } else {
        if (isPosterMode) {
            Color.White.copy(alpha = 0.85f)
        } else {
            Color.White.copy(alpha = 0.68f + 0.17f * density)
        }
    }

    val bgModifier = this
        .clip(shape)
        .background(color = glassColor, shape = shape)

    return if (useDarkLens) {
        bgModifier.border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = if (isPosterMode) 0.35f else 0.28f),
                0.50f to Color.White.copy(alpha = 0.10f),
                1f to Color.White.copy(alpha = 0.04f),
            ),
            shape = shape,
        )
    } else {
        bgModifier.border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.90f),
                0.50f to Color.White.copy(alpha = 0.40f),
                1f to Color.White.copy(alpha = 0.18f),
            ),
            shape = shape,
        )
    }
}


/**
 * v7.9.64: paleta del modo de navegación Flotante, compartida por la
 * cápsula inferior, los iconos superiores y la barra de categorías para
 * que todo se vea con la misma tonalidad. Solo colores; el diseño de cada
 * pieza no cambia.
 */
object FloatingNavPalette {
    val Background = Color(0xFF000000)
    val Border = Color(0xFF34343A)
    val IconGray = Color(0xFF9C9CA4)
    val Pill = Color(0xFFF5F5F7)
    val Ink = Color(0xFF0C0C0E)
}

/** True cuando el usuario tiene activo el modo de navegación Flotante. */
/**
 * v7.9.70: el modo Flotante se lee UNA sola vez en la raíz (MainActivity
 * lo publica en [FloatingNavPaletteState]) y todos los iconos/pestañas
 * leen ese valor ya calculado. Antes cada uno leía el ajuste por su
 * cuenta creando una lectura nueva en cada redibujo, y eso se notaba en
 * la fluidez general.
 */
object FloatingNavPaletteState {
    val active = MutableStateFlow<Boolean?>(null)
}

@Composable
fun rememberFloatingNavPaletteActive(): Boolean {
    val published by FloatingNavPaletteState.active.collectAsState()
    published?.let { return it }
    // Respaldo mientras la raíz aún no publica: preferencia recordada,
    // una sola suscripción estable.
    val uiPreferences: UiPreferences = remember { Injekt.get() }
    val preference = remember(uiPreferences) { uiPreferences.bottomNavAppearance() }
    val appearance by preference.collectAsState()
    return appearance == BottomNavAppearance.Floating
}
