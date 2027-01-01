package eu.kanade.tachiyomi.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.theme.FloatingNavPalette
import eu.kanade.presentation.theme.rememberFloatingNavPaletteActive
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource

/** Una extensión elegible para el historial privado. */
data class PrivateHistorySource(
    val id: Long,
    val name: String,
    val lang: String,
)

/**
 * v7.9.66/67 — historial privado. El modo se activa con el candado al
 * lado de la cápsula Anime|Manga (con huella/PIN); esta cabecera solo
 * aparece dentro del modo privado, con el aviso y el botón para elegir
 * las extensiones privadas.
 */
@Composable
fun PrivateHistoryHeader(
    privateMode: Boolean,
    onPrivateModeChange: (Boolean) -> Unit,
    sources: List<PrivateHistorySource>,
    privateSourceIds: Set<Long>,
    onToggleSource: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AuroraTheme.colors
    var showPicker by remember { mutableStateOf(false) }

    if (privateMode) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    AYMR.strings.aurora_private_history_hint,
                ),
                color = colors.textSecondary,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { showPicker = true }) {
                Text(
                    text = stringResource(
                        AYMR.strings.aurora_private_history_sources,
                    ),
                    color = colors.accent,
                )
            }
        }
    }

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(text = stringResource(AYMR.strings.aurora_done))
                }
            },
            title = {
                Text(
                    text = stringResource(
                        AYMR.strings.aurora_private_history_sources,
                    ),
                    color = colors.textPrimary,
                )
            },
            text = {
                if (sources.isEmpty()) {
                    Text(
                        text = stringResource(
                            AYMR.strings.aurora_private_history_no_sources,
                        ),
                        color = colors.textSecondary,
                        fontSize = 14.sp,
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                        items(items = sources, key = { it.id }) { source ->
                            val checked = source.id in privateSourceIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onToggleSource(source.id, !checked)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { value ->
                                        onToggleSource(source.id, value)
                                    },
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = source.name,
                                        color = colors.textPrimary,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (source.lang.isNotBlank()) {
                                        Text(
                                            text = source.lang.uppercase(),
                                            color = colors.textSecondary,
                                            fontSize = 12.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
        )
    }
}

/**
 * Candado del historial privado, en la misma línea que la cápsula
 * Anime|Manga. Apagado: cápsula negra con candado gris. Activo (modo
 * privado desbloqueado): cápsula blanca con candado abierto en tinta,
 * igual que el botón de Historial de la barra Flotante.
 */
@Composable
fun PrivateHistoryLockButton(
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AuroraTheme.colors
    val floatingPalette = rememberFloatingNavPaletteActive() &&
        colors.isDark && !colors.isEInk
    // v7.9.69: círculo como el botón de Historial de la barra de
    // navegación, no rectángulo redondeado.
    val shape = CircleShape
    Box(
        modifier = modifier
            .padding(end = 16.dp)
            .size(52.dp)
            .clip(shape)
            .background(
                when {
                    active && floatingPalette -> FloatingNavPalette.Pill
                    active -> colors.accent.copy(alpha = 0.25f)
                    floatingPalette -> FloatingNavPalette.Background
                    else -> colors.cardBackground
                },
            )
            .border(
                width = 1.dp,
                color = when {
                    active && floatingPalette -> FloatingNavPalette.Pill
                    floatingPalette -> FloatingNavPalette.Border
                    else -> colors.divider
                },
                shape = shape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (active) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
            contentDescription = stringResource(
                AYMR.strings.aurora_history_private,
            ),
            tint = when {
                active && floatingPalette -> FloatingNavPalette.Ink
                active -> colors.textPrimary
                floatingPalette -> FloatingNavPalette.IconGray
                else -> colors.textSecondary
            },
            modifier = Modifier.size(22.dp),
        )
    }
}
