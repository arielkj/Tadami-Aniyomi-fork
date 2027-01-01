package eu.kanade.tachiyomi.ui.updates

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import coil3.compose.AsyncImage
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.rememberAuroraCoverPlaceholderPainter
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.updates.anime.AnimeDetailDialog
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.data.database.models.anime.AnimeTrack
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.upcoming.AiringAnimeItem
import eu.kanade.tachiyomi.data.upcoming.UpcomingReleasesRepository
import eu.kanade.tachiyomi.ui.browse.anime.source.globalsearch.GlobalAnimeSearchScreen
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * v7.9.63 — «Ver todo» de Próximos animes: todos los estrenos de la
 * temporada actual y la siguiente (AniList) en cuadrícula, como una
 * extensión. Antes «Ver todo» mandaba al calendario de la biblioteca.
 * Tocar un anime abre su ficha (imagen + resumen); buscarlo en la app es
 * un botón dentro de la ficha.
 */
class SeasonAnimeScreen : Screen() {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val colors = AuroraTheme.colors
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val model = rememberScreenModel { Model() }
        val state by model.state.collectAsStateWithLifecycle()
        var detail by remember { mutableStateOf<AiringAnimeItem?>(null) }
        var addedAnimeIds by remember { mutableStateOf(setOf<Long>()) }
        var seasonFilter by remember { mutableStateOf(SeasonFilter.ALL) }
        val addedToPlanningMsg = stringResource(AYMR.strings.aurora_added_to_planning)
        val anilistNotLinkedMsg = stringResource(AYMR.strings.aurora_anilist_not_linked)

        val today = LocalDate.now()
        val currentSeason = UpcomingReleasesRepository.seasonOf(today)
        val nextSeason = UpcomingReleasesRepository.nextSeason(
            currentSeason.first,
            currentSeason.second,
        )
        val visibleItems = state.items.filter { item ->
            val itemSeason = UpcomingReleasesRepository.seasonOf(item.premiereDate())
            when (seasonFilter) {
                SeasonFilter.ALL -> true
                SeasonFilter.CURRENT -> itemSeason == currentSeason
                SeasonFilter.NEXT -> itemSeason == nextSeason
            }
        }

        Scaffold(
            topBar = {
                AppBar(
                    title = stringResource(AYMR.strings.aurora_upcoming_anime),
                    navigateUp = navigator::pop,
                )
            },
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = seasonFilter == SeasonFilter.ALL,
                        onClick = { seasonFilter = SeasonFilter.ALL },
                        label = { Text(stringResource(AYMR.strings.aurora_season_all)) },
                    )
                    FilterChip(
                        selected = seasonFilter == SeasonFilter.CURRENT,
                        onClick = { seasonFilter = SeasonFilter.CURRENT },
                        label = { Text(stringResource(AYMR.strings.aurora_season_current)) },
                    )
                    FilterChip(
                        selected = seasonFilter == SeasonFilter.NEXT,
                        onClick = { seasonFilter = SeasonFilter.NEXT },
                        label = { Text(stringResource(AYMR.strings.aurora_season_next)) },
                    )
                }
                when {
                    state.loading && state.items.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = colors.accent)
                        }
                    }
                    state.items.isEmpty() && state.error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(
                                    AYMR.strings.aurora_upcoming_anime_error,
                                ),
                                color = colors.textSecondary,
                                fontSize = 14.sp,
                            )
                            TextButton(onClick = { model.refresh() }) {
                                Text(text = stringResource(AYMR.strings.aurora_retry))
                            }
                        }
                    }
                    visibleItems.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Text(
                                text = stringResource(
                                    AYMR.strings.aurora_no_upcoming_anime,
                                ),
                                color = colors.textSecondary,
                                fontSize = 14.sp,
                            )
                        }
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(
                                items = visibleItems,
                                key = { it.anilistId },
                            ) { item ->
                                SeasonAnimeCard(
                                    item = item,
                                    onClick = { detail = item },
                                )
                            }
                        }
                    }
                }
            }
        }

        val detailItem = detail
        if (detailItem != null) {
            AnimeDetailDialog(
                item = detailItem,
                isAdded = detailItem.anilistId in addedAnimeIds,
                onSearch = {
                    detail = null
                    navigator.push(GlobalAnimeSearchScreen(detailItem.title))
                },
                onAddToPlanning = {
                    scope.launch {
                        val added = model.addToAnilistPlanning(detailItem)
                        if (added) {
                            addedAnimeIds = addedAnimeIds + detailItem.anilistId
                            context.toast(addedToPlanningMsg)
                        } else {
                            context.toast(anilistNotLinkedMsg)
                        }
                    }
                },
                onDismiss = { detail = null },
            )
        }
    }

    private enum class SeasonFilter { ALL, CURRENT, NEXT }

    private class Model(
        private val repository: UpcomingReleasesRepository = UpcomingReleasesRepository(),
        private val uiPreferences: UiPreferences = Injekt.get(),
        private val trackerManager: TrackerManager = Injekt.get(),
    ) : ScreenModel {

        data class State(
            val items: List<AiringAnimeItem> = emptyList(),
            val loading: Boolean = true,
            val error: Boolean = false,
        )

        private val _state = MutableStateFlow(State())
        val state: StateFlow<State> = _state.asStateFlow()

        init {
            screenModelScope.launch { load(force = false) }
        }

        fun refresh() {
            screenModelScope.launch { load(force = true) }
        }

        private suspend fun load(force: Boolean) {
            val cached = UpcomingReleasesRepository
                .parseCached(uiPreferences.upcomingAnimeCache().get())
            if (cached != null) {
                _state.update { it.copy(items = cached.second, loading = false) }
                val fresh = System.currentTimeMillis() - cached.first < CACHE_TTL_MS
                if (fresh && !force) return
            } else {
                _state.update { it.copy(loading = true) }
            }
            repository.fetchSeasonPremieres()
                .onSuccess { items ->
                    if (items.isNotEmpty()) {
                        uiPreferences.upcomingAnimeCache().set(
                            UpcomingReleasesRepository.serializeItems(
                                items,
                                System.currentTimeMillis(),
                            ),
                        )
                    }
                    _state.update { current ->
                        current.copy(
                            items = items.ifEmpty { current.items },
                            loading = false,
                            error = false,
                        )
                    }
                }
                .onFailure { e ->
                    logcat(LogPriority.WARN, e) { "SeasonAnime: AniList premieres failed" }
                    _state.update {
                        it.copy(loading = false, error = it.items.isEmpty())
                    }
                }
        }

        suspend fun addToAnilistPlanning(item: AiringAnimeItem): Boolean {
            val anilist = trackerManager.aniList
            if (!anilist.isLoggedIn) return false
            return try {
                val track = AnimeTrack.create(TrackerManager.ANILIST).apply {
                    remote_id = item.anilistId
                    title = item.title
                    status = Anilist.PLAN_TO_WATCH
                    last_episode_seen = 0.0
                    total_episodes = 0
                    score = 0.0
                    private = false
                }
                anilist.api.addLibAnime(track)
                true
            } catch (e: Exception) {
                logcat(LogPriority.WARN, e) { "SeasonAnime: AniList Planning add failed" }
                false
            }
        }

        companion object {
            private const val CACHE_TTL_MS = 12 * 60 * 60 * 1000L
        }
    }
}

@Composable
private fun SeasonAnimeCard(
    item: AiringAnimeItem,
    onClick: () -> Unit,
) {
    val colors = AuroraTheme.colors
    val placeholderPainter = rememberAuroraCoverPlaceholderPainter()
    Column(
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = item.coverUrl,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            error = placeholderPainter,
            fallback = placeholderPainter,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.cardBackground),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.title,
            color = colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 16.sp,
        )
        Text(
            text = formatSeasonDate(item.premiereDate()),
            color = colors.textSecondary,
            fontSize = 12.sp,
        )
    }
}

private fun AiringAnimeItem.premiereDate(): LocalDate =
    Instant.ofEpochSecond(airingAtEpochSeconds)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

private fun formatSeasonDate(date: LocalDate): String {
    val pattern = if (date.year == LocalDate.now().year) "d MMM" else "d MMM yyyy"
    return DateTimeFormatter.ofPattern(pattern, Locale.getDefault()).format(date)
}
