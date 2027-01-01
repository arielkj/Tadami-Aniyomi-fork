package eu.kanade.tachiyomi.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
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
 * v7.9.66 — cabecera del Historial: Normal | Privado. En Privado solo se
 * ve el historial de las extensiones que el usuario marque; en Normal esas
 * extensiones no aparecen. Colores de la paleta Flotante cuando ese modo
 * está activo; si no, los colores Aurora de siempre.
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
    val floatingPalette = rememberFloatingNavPaletteActive() &&
        colors.isDark && !colors.isEInk
    var showPicker by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(CircleShape)
                .background(
                    if (floatingPalette) {
                        FloatingNavPalette.Background
                    } else {
                        colors.cardBackground
                    },
                )
                .border(
                    width = 1.dp,
                    color = if (floatingPalette) {
                        FloatingNavPalette.Border
                    } else {
                        colors.divider
                    },
                    shape = CircleShape,
                )
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrivateHistorySegment(
                label = stringResource(AYMR.strings.aurora_history_normal),
                selected = !privateMode,
                floatingPalette = floatingPalette,
                onClick = { onPrivateModeChange(false) },
                modifier = Modifier.weight(1f),
            )
            PrivateHistorySegment(
                label = stringResource(AYMR.strings.aurora_history_private),
                selected = privateMode,
                floatingPalette = floatingPalette,
                onClick = { onPrivateModeChange(true) },
                modifier = Modifier.weight(1f),
            )
        }
        if (privateMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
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

@Composable
private fun PrivateHistorySegment(
    label: String,
    selected: Boolean,
    floatingPalette: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AuroraTheme.colors
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                when {
                    selected && floatingPalette -> FloatingNavPalette.Pill
                    selected -> colors.accent.copy(alpha = 0.25f)
                    else -> androidx.compose.ui.graphics.Color.Transparent
                },
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = when {
                selected && floatingPalette -> FloatingNavPalette.Ink
                selected -> colors.textPrimary
                floatingPalette -> FloatingNavPalette.IconGray
                else -> colors.textSecondary
            },
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}
