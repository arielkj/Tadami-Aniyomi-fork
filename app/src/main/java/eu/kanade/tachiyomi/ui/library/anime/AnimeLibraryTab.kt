package eu.kanade.tachiyomi.ui.library.anime

import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastAll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.tadami.aurora.R
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.UserProfilePreferences
import eu.kanade.domain.ui.model.EInkProfile
import eu.kanade.presentation.category.components.ChangeCategoryDialog
import eu.kanade.presentation.category.visualName
import eu.kanade.presentation.components.AURORA_TAB_LEADING_STIFFNESS
import eu.kanade.presentation.components.TabContent
import eu.kanade.presentation.components.TabbedScreenAurora
import eu.kanade.presentation.components.auroraMenuRimLightBrush
import eu.kanade.presentation.components.auroraTabEdgeSpring
import eu.kanade.presentation.components.rememberAsymmetricTabEdgeSprings
import eu.kanade.presentation.components.resolveAuroraTabContainerColor
import eu.kanade.presentation.components.resolveAuroraTabSelectionBorderColor
import eu.kanade.presentation.entries.components.AuroraEntryDropdownMenu
import eu.kanade.presentation.entries.components.AuroraEntryDropdownMenuItem
import eu.kanade.presentation.entries.components.LibraryBottomActionMenu
import eu.kanade.presentation.library.DeleteLibraryEntryDialog
import eu.kanade.presentation.library.DeleteLibraryEntryType
import eu.kanade.presentation.library.anime.AnimeLibraryAuroraContent
import eu.kanade.presentation.library.anime.AnimeLibraryContent
import eu.kanade.presentation.library.anime.AnimeLibrarySettingsDialog
import eu.kanade.presentation.library.components.AnimeLibraryFeaturedHeader
import eu.kanade.presentation.library.components.LAZY_LIBRARY_GRID_DEFAULT_ADAPTIVE_MIN_CELL_DP
import eu.kanade.presentation.library.components.LibraryToolbar
import eu.kanade.presentation.library.components.MangaLibraryFeaturedHeader
import eu.kanade.presentation.library.manga.MangaLibraryAuroraContent
import eu.kanade.presentation.library.manga.MangaLibrarySettingsDialog
import eu.kanade.presentation.library.novel.NovelLibraryAuroraContent
import eu.kanade.presentation.library.novel.NovelLibrarySettingsDialog
import eu.kanade.presentation.library.novel.components.AddToSeriesDialog
import eu.kanade.presentation.library.novel.components.CreateSeriesDialog
import eu.kanade.presentation.more.onboarding.GETTING_STARTED_URL
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.theme.aurora.adaptive.AuroraDeviceClass
import eu.kanade.presentation.theme.aurora.adaptive.auroraCenteredMaxWidth
import eu.kanade.presentation.theme.aurora.adaptive.rememberAuroraAdaptiveSpec
import eu.kanade.presentation.theme.FloatingNavPalette
import eu.kanade.presentation.theme.auroraHeaderIconSurface
import eu.kanade.presentation.theme.rememberFloatingNavPaletteActive
import eu.kanade.presentation.util.LocalBottomNavVisibilityController
import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.data.download.novel.NovelTranslatedDownloadFormat
import eu.kanade.tachiyomi.data.library.anime.AnimeLibraryUpdateJob
import eu.kanade.tachiyomi.data.library.manga.MangaLibraryUpdateJob
import eu.kanade.tachiyomi.data.library.novel.NovelLibraryUpdateJob
import eu.kanade.tachiyomi.ui.browse.anime.migration.config.AnimeMigrationConfigScreen
import eu.kanade.tachiyomi.ui.browse.anime.source.globalsearch.GlobalAnimeSearchScreen
import eu.kanade.tachiyomi.ui.browse.manga.migration.config.MigrationConfigScreen
import eu.kanade.tachiyomi.ui.browse.manga.source.globalsearch.GlobalMangaSearchScreen
import eu.kanade.tachiyomi.ui.browse.novel.migration.config.NovelMigrationConfigScreen
import eu.kanade.tachiyomi.ui.browse.novel.source.globalsearch.GlobalNovelSearchScreen
import eu.kanade.tachiyomi.ui.category.CategoriesTab
import eu.kanade.tachiyomi.ui.entries.anime.AnimeScreen
import eu.kanade.tachiyomi.ui.entries.manga.MangaScreen
import eu.kanade.tachiyomi.ui.entries.novel.NovelBatchDownloadDialog
import eu.kanade.tachiyomi.ui.entries.novel.NovelDownloadChapterPickerDialog
import eu.kanade.tachiyomi.ui.entries.novel.NovelScreen
import eu.kanade.tachiyomi.ui.entries.novel.NovelTranslatedDownloadDialog
import eu.kanade.tachiyomi.ui.home.HomeScreen
import eu.kanade.tachiyomi.ui.library.LibraryImmersiveChromeState
import eu.kanade.tachiyomi.ui.library.manga.MangaLibraryItem
import eu.kanade.tachiyomi.ui.library.manga.MangaLibraryScreenModel
import eu.kanade.tachiyomi.ui.library.manga.MangaLibrarySettingsScreenModel
import eu.kanade.tachiyomi.ui.library.novel.NovelLibraryScreenModel
import eu.kanade.tachiyomi.ui.library.resolveLibraryImmersiveChromeState
import eu.kanade.tachiyomi.ui.main.MainActivity
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.player.settings.PlayerPreferences
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import eu.kanade.tachiyomi.ui.reader.novel.NovelReaderScreen
import eu.kanade.tachiyomi.ui.reader.novel.setting.NovelReaderPreferences
import eu.kanade.tachiyomi.ui.series.anime.AnimeSeriesScreen
import eu.kanade.tachiyomi.ui.series.manga.MangaSeriesScreen
import eu.kanade.tachiyomi.ui.series.novel.NovelSeriesScreen
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.lang.launchIO
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.domain.items.episode.model.Episode
import tachiyomi.domain.library.anime.LibraryAnime
import tachiyomi.domain.library.manga.LibraryManga
import tachiyomi.domain.library.model.AuroraLibraryCardStyle
import tachiyomi.domain.library.model.LibraryDisplayMode
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.EmptyScreenAction
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.LocalAppHaptics
import tachiyomi.presentation.core.util.collectAsStateWithLifecycle
import tachiyomi.presentation.core.util.showSoftKeyboard
import tachiyomi.source.local.entries.anime.isLocal
import tachiyomi.source.local.entries.manga.isLocal
import tachiyomi.source.local.entries.novel.isLocal
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import uy.kohesive.injekt.injectLazy
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random
import eu.kanade.presentation.library.anime.components.AddToSeriesDialog as AnimeAddToSeriesDialog
import eu.kanade.presentation.library.anime.components.CreateSeriesDialog as AnimeCreateSeriesDialog
import eu.kanade.presentation.library.manga.components.AddToSeriesDialog as MangaAddToSeriesDialog
import tachiyomi.domain.items.novelchapter.model.NovelChapter as DomainNovelChapter

data object AnimeLibraryTab : Tab {

    enum class Section {
        Anime,
        Manga,
        Novel,
    }

    private var lastAuroraSection: Section = Section.Anime

    /** One-shot restore of the persisted section on the first composition after process death. */
    private var lastAuroraSectionRestored = false

    private val userProfilePreferences: UserProfilePreferences by injectLazy()

    private const val AURORA_LIBRARY_IDLE_PRELOAD_DELAY_MS = 2000L

    // v7.9.15: cada cuánto se renueva la selección del destacado (las
    // sugerencias): 6 horas.
    private const val AURORA_FEATURED_SEED_REFRESH_MS = 6L * 60L * 60L * 1000L

    @OptIn(ExperimentalAnimationGraphicsApi::class)
    override val options: TabOptions
        @Composable
        get() {
            val title = AYMR.strings.label_titles
            val isSelected = LocalTabNavigator.current.current.key == key
            val image = AnimatedImageVector.animatedVectorResource(
                R.drawable.anim_animelibrary_leave,
            )
            return TabOptions(
                index = 0u,
                title = stringResource(title),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }

    override suspend fun onReselect(navigator: Navigator) {
        requestOpenSettingsSheet()
    }

    // J1: tab-held screen models. The composition-scoped rememberScreenModel died on EVERY
    // navigator push (Voyager disposes the home tab tree when another screen covers it), so
    // returning from an entry screen re-created all section models: a full-screen spinner,
    // three DB pipelines re-run (+300 ms preload), and silent loss of search and selection.
    // Tab objects live for the whole process; the models now survive pushes, and their
    // pipelines are gated by the composition-lifetime DisposableEffect in Content (I21).
    private val sharedAnimeScreenModel: AnimeLibraryScreenModel by lazy { AnimeLibraryScreenModel() }
    private val sharedMangaScreenModel: MangaLibraryScreenModel by lazy {
        MangaLibraryScreenModel(startActive = false)
    }
    private val sharedAnimeSettingsScreenModel: AnimeLibrarySettingsScreenModel by lazy {
        AnimeLibrarySettingsScreenModel()
    }
    private val sharedMangaSettingsScreenModel: MangaLibrarySettingsScreenModel by lazy {
        MangaLibrarySettingsScreenModel()
    }
    private val sharedNovelScreenModel: NovelLibraryScreenModel by lazy {
        NovelLibraryScreenModel(startActive = false)
    }

    // H15: scroll-position retention for the Aurora pagers - section pages beyond ±1 (and
    // category pages beyond ±1 inside them) are disposed; the map survives that AND navigator
    // pushes (composition-level retention died with the content on every push).
    private val auroraScrollPositions =
        mutableMapOf<Triple<Section, Long, LibraryDisplayMode>, Pair<Int, Int>>()

    // v7.9.21: retención del colapso del encabezado (destacado + "Seguir
    // viendo") por sección. El estado vivía en `remember` y moría con la
    // composición al abrir un detalle (Voyager dispone el árbol del tab al
    // cubrirlo otra pantalla): al volver, el encabezado se recreaba
    // expandido (offsetPx = 0) aunque la cuadrícula sí restauraba su
    // posición desde auroraScrollPositions, y la biblioteca aparecía
    // arriba. Mismo patrón que H15: el mapa vive en el objeto y sobrevive
    // a los pushes del navegador. La clave es la sección (Anime/Manga);
    // Novela no tiene encabezado colapsable.
    private val auroraHeaderOffsets = mutableMapOf<Section, Float>()

    // H19-S2: holders for cross-section UI state that used to live in the Content scope as
    // mutableStateOf - every write (continue tap, novel picker dialog open) invalidated the
    // whole screen. Plain/snapshot state in object holders scopes the invalidation to the
    // actual readers.
    private val continueActionGuard = ContinueActionGuard()
    private val novelPickerDialogState = NovelPickerDialogState()

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val haptic = LocalHapticFeedback.current

        val screenModel = sharedAnimeScreenModel
        val mangaScreenModel = sharedMangaScreenModel
        val settingsScreenModel = sharedAnimeSettingsScreenModel
        val mangaSettingsScreenModel = sharedMangaSettingsScreenModel
        val state by screenModel.state.collectAsStateWithLifecycle()
        val mangaState by mangaScreenModel.state.collectAsStateWithLifecycle()
        val novelReaderPreferences = remember { Injekt.get<NovelReaderPreferences>() }
        val isNovelTranslatorEnabled by novelReaderPreferences.geminiEnabled().collectAsStateWithLifecycle()

        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        val theme by uiPreferences.appTheme().collectAsStateWithLifecycle()
        val showAnimeSection by uiPreferences.showAnimeSection().collectAsStateWithLifecycle()
        val showMangaSection by uiPreferences.showMangaSection().collectAsStateWithLifecycle()
        val showNovelSection by uiPreferences.showNovelSection().collectAsStateWithLifecycle()
        val immersiveModeEnabled by uiPreferences.auroraLibraryImmersiveMode().collectAsStateWithLifecycle()
        val swipeSwitchesCategories by uiPreferences
            .auroraLibrarySwipeSwitchesCategories()
            .collectAsStateWithLifecycle()
        val featuredSource by uiPreferences
            .auroraLibraryFeaturedSource()
            .collectAsStateWithLifecycle()
        // v7.9.15: fuentes ocultas de "Seguir viendo" y del destacado
        // (Ajustes → "Seguir viendo y sugerencias", privacidad).
        val featuredHiddenSources by uiPreferences
            .auroraLibraryFeaturedHiddenSources()
            .collectAsStateWithLifecycle()
        // v7.9.15: semilla del destacado — ya NO es aleatoria a cada
        // entrada (v7.9.6), sino guardada en preferencias y renovada
        // cada 6 horas: las sugerencias se actualizan solas cada 6 h
        // para no ser siempre las mismas. Al abrir Títulos, si pasaron
        // 6 h desde la última renovación, se genera una semilla nueva
        // (otra selección, si hay alternativas) y se guarda la hora.
        // La semilla la leen el destacado de anime y el de manga.
        val featuredSeed by uiPreferences
            .auroraLibraryFeaturedSeed()
            .collectAsStateWithLifecycle()
        LaunchedEffect(Unit) {
            val now = System.currentTimeMillis()
            val lastRefresh = uiPreferences.auroraLibraryFeaturedSeedTime().get()
            if (lastRefresh == 0L || now - lastRefresh >= AURORA_FEATURED_SEED_REFRESH_MS) {
                uiPreferences.auroraLibraryFeaturedSeed().set(Random.nextInt())
                uiPreferences.auroraLibraryFeaturedSeedTime().set(now)
            }
        }
        val bottomNavVisibilityController = LocalBottomNavVisibilityController.current
        val useSeparateDisplayModePerMedia by settingsScreenModel
            .libraryPreferences
            .separateDisplayModePerMedia()
            .collectAsStateWithLifecycle()
        val showContinueViewingButton by settingsScreenModel
            .libraryPreferences
            .showContinueViewingButton()
            .collectAsStateWithLifecycle()
        val showCategoryTabs by settingsScreenModel
            .libraryPreferences
            .categoryTabs()
            .collectAsStateWithLifecycle()
        val showCategoryNumberOfItems by settingsScreenModel
            .libraryPreferences
            .categoryNumberOfItems()
            .collectAsStateWithLifecycle()
        val showFullCategoryNumberOfItems by settingsScreenModel
            .libraryPreferences
            .categoryFullNumberOfItems()
            .collectAsStateWithLifecycle()
        val groupCategoryNumberOfItems by settingsScreenModel
            .libraryPreferences
            .categoryGroupedNumberOfItems()
            .collectAsStateWithLifecycle()
        val isAurora = theme.isAuroraStyle
        val configuration = LocalConfiguration.current
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val availableSections = listOfNotNull(
            Section.Anime.takeIf { showAnimeSection },
            Section.Manga.takeIf { showMangaSection },
            Section.Novel.takeIf { showNovelSection },
        )
        val auroraPageCount = availableSections.size.coerceAtLeast(1)
        // Restore the section the user actually worked in (survives process death); fall back
        // to the first enabled one when the stored value is missing or now hidden.
        // C9: resolve the restored section WITHOUT writing the tab-level globals during
        // composition - a discarded speculative composition used to consume the one-shot
        // restore flag; the globals are updated in the effect below instead.
        // Fix del "jug" de la píldora: una sección pedida explícitamente
        // (routeIntent pendiente, fijado síncronamente por la píldora antes
        // de navegar) gana a la última sección guardada; si no, manda la
        // preferencia recién escrita, que en estado estable coincide con el
        // global pero es la verdad fresca durante el cambio de pestaña. Sin
        // esto el pager arrancaba en la última sección y luego saltaba a la
        // tocada cuando el colector aplicaba la intención.
        val restoredSection = remember {
            routeIntent.value?.section
                ?: userProfilePreferences.libraryLastSection().get()
                    .let { stored ->
                        Section.entries.firstOrNull { it.name.equals(stored, ignoreCase = true) }
                    }
                ?: lastAuroraSection
        }
        val initialSection = restoredSection.takeIf { it in availableSections }
            ?: availableSections.firstOrNull()
            ?: restoredSection
        LaunchedEffect(Unit) {
            lastAuroraSection = initialSection
            lastAuroraSectionRestored = true
        }
        val initialAuroraPage = availableSections.indexOf(initialSection)
            .takeIf { it >= 0 }
            ?.coerceIn(0, auroraPageCount - 1)
            ?: 0
        val auroraPagerState = rememberPagerState(initialAuroraPage) { auroraPageCount }
        val sectionAtPage: (Int) -> Section? = { index ->
            resolveAuroraLibrarySection(availableSections, index)
        }
        // H18-refined: the section UI (pills, category row, search routing) follows currentPage
        // - settledPage only updates once the pager settles, so the header visibly lagged the
        // posters during the switch animation. Settled page stays the source for the two
        // conservative actions: persisting lastAuroraSection and clearing the leaving
        // section's selection (an aborted swipe must not double-write or drop selections).
        val auroraCurrentSection = if (isAurora) {
            sectionAtPage(auroraPagerState.currentPage.coerceAtMost(auroraPageCount - 1))
        } else {
            null
        }
        val novelScreenModel = if (showNovelSection) sharedNovelScreenModel else null
        val novelState = novelScreenModel?.state?.collectAsStateWithLifecycle()?.value ?: NovelLibraryScreenModel.State(
            isLoading = false,
        )
        // I21: with the J1 tab-held models the pipelines outlive composition - STOP everything
        // when the library leaves composition. Before, activation was one-way (there was not a
        // single setLibraryPipelineActive(false) call site repo-wide) and every visited library
        // recomputed its full O(N log N) pipeline on every DB/pref change for the rest of the
        // process. The holders are referenced directly (not the composition-local nullable
        // vals) so toggling section visibility can not leave a pipeline running after dispose.
        DisposableEffect(Unit) {
            onDispose {
                sharedAnimeScreenModel.setLibraryPipelineActive(false)
                sharedMangaScreenModel.setLibraryPipelineActive(false)
                sharedNovelScreenModel.setLibraryPipelineActive(false)
            }
        }
        LaunchedEffect(isAurora, auroraCurrentSection, showMangaSection, showNovelSection, novelScreenModel) {
            screenModel.setLibraryPipelineActive(true)
            if (!isAurora) {
                // H19-S4: classic renders anime only - the manga/novel pipelines fed nothing
                // here yet recomputed their full libraries on every DB/pref change while the
                // user sat on the classic screen.
                return@LaunchedEffect
            }

            if (showMangaSection && auroraCurrentSection == Section.Manga) {
                mangaScreenModel.setLibraryPipelineActive(true)
            }
            if (showNovelSection && auroraCurrentSection == Section.Novel) {
                novelScreenModel?.setLibraryPipelineActive(true)
            }
        }
        // Idle preload of the neighbour sections. Deliberately NOT keyed on auroraCurrentSection:
        // the old single effect restarted on every section change, so a swipe cancelled the
        // pending delay before it could warm anything. The neighbours then stayed on
        // isLoading = true for the whole session and every first visit to a section paid the full
        // pipeline cost (behind a spinner) under the user's finger. Only section visibility
        // restarts it, so a real idle window is finally reachable.
        LaunchedEffect(isAurora, showMangaSection, showNovelSection) {
            if (!isAurora) return@LaunchedEffect
            delay(AURORA_LIBRARY_IDLE_PRELOAD_DELAY_MS)
            if (showMangaSection) mangaScreenModel.setLibraryPipelineActive(true)
            if (showNovelSection) novelScreenModel?.setLibraryPipelineActive(true)
        }
        // G1: PreferenceMutableState registers a permanent preference collector in the screen
        // model scope per creation, and the classic-content lambdas below used to create a
        // fresh one on EVERY pager page recomposition (unbounded coroutine/listener leak).
        // Create them once per tab and hand out the cached instances.
        val animeDisplayModePref = remember(useSeparateDisplayModePerMedia) {
            screenModel.getDisplayMode(useSeparateDisplayModePerMedia)
        }
        val animeDisplayMode by animeDisplayModePref
        val mangaDisplayModePref = remember(useSeparateDisplayModePerMedia) {
            mangaScreenModel.getDisplayMode(useSeparateDisplayModePerMedia)
        }
        // H15: the novel section resolves its display mode inside NovelLibraryAuroraContent;
        // the tab needs the same value to key the retained scroll states.
        val novelDisplayModePref = remember(useSeparateDisplayModePerMedia) {
            if (useSeparateDisplayModePerMedia) {
                screenModel.libraryPreferences.novelDisplayMode()
            } else {
                screenModel.libraryPreferences.displayMode()
            }
        }
        val novelDisplayMode by novelDisplayModePref.changes()
            .collectAsStateWithLifecycle(initialValue = novelDisplayModePref.get())
        val mangaDisplayMode by mangaDisplayModePref
        // v7.9.37: estilo de tarjeta de la biblioteca (GlowContour /
        // Estándar) — el encabezado lo usa para calcular el tamaño exacto
        // de la portada de "Seguir viendo" en el diseño ancho.
        val auroraCardStylePref = remember {
            screenModel.libraryPreferences.auroraLibraryCardStyle()
        }
        val auroraCardStyle by auroraCardStylePref.changes()
            .collectAsStateWithLifecycle(initialValue = auroraCardStylePref.get())
        val animeColumnsPortraitPref = remember {
            screenModel.getColumnsPreferenceForCurrentOrientation(false)
        }
        val animeColumnsLandscapePref = remember {
            screenModel.getColumnsPreferenceForCurrentOrientation(true)
        }
        val animeColumns by if (isLandscape) animeColumnsLandscapePref else animeColumnsPortraitPref
        val mangaColumnsPortraitPref = remember {
            mangaScreenModel.getColumnsPreferenceForCurrentOrientation(false)
        }
        val mangaColumnsLandscapePref = remember {
            mangaScreenModel.getColumnsPreferenceForCurrentOrientation(true)
        }
        val mangaColumns by if (isLandscape) mangaColumnsLandscapePref else mangaColumnsPortraitPref

        val snackbarHostState = remember { SnackbarHostState() }
        // H15: scroll positions are retained in the object-level auroraScrollPositions map -
        // they survive both page-slot disposal and navigator pushes.
        val epubImportLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments(),
            onResult = { uris ->
                if (!uris.isNullOrEmpty()) {
                    val activeNovelScreenModel = novelScreenModel ?: return@rememberLauncherForActivityResult
                    scope.launchIO {
                        val (succeeded, total) = activeNovelScreenModel.importLocalBooks(uris)
                        snackbarHostState.showSnackbar(
                            context.stringResource(
                                if (succeeded > 0) {
                                    AYMR.strings.novel_library_import_result
                                } else {
                                    AYMR.strings.novel_library_import_failed
                                },
                                succeeded,
                                total,
                            ),
                            duration = SnackbarDuration.Short,
                        )
                    }
                }
            },
        )
        val folderImportLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocumentTree(),
            onResult = { uri ->
                if (uri != null) {
                    val activeNovelScreenModel = novelScreenModel ?: return@rememberLauncherForActivityResult
                    scope.launchIO {
                        try {
                            activeNovelScreenModel.importLocalBookFolder(uri)
                            snackbarHostState.showSnackbar(
                                context.stringResource(AYMR.strings.novel_library_import_success),
                                duration = SnackbarDuration.Short,
                            )
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar(
                                context.stringResource(AYMR.strings.novel_library_import_failed),
                                duration = SnackbarDuration.Short,
                            )
                        }
                    }
                }
            },
        )
        val updatingAnimeMessage = context.stringResource(AYMR.strings.aurora_updating_anime)
        val updatingMangaMessage = context.stringResource(AYMR.strings.aurora_updating_manga)
        val updatingNovelMessage = context.stringResource(MR.strings.updating_library)
        val updateAlreadyRunningMessage = context.stringResource(MR.strings.update_already_running)
        val hideThresholdPx = with(LocalDensity.current) { 56.dp.toPx() }
        var immersiveChromeState by remember { mutableStateOf(LibraryImmersiveChromeState()) }
        // H19-S1: the widest cross-section coupling - reading this in the Content scope
        // subscribed the whole screen to every section's searchQuery/selection. derivedStateOf
        // narrows the subscription to the chrome remember/LE below.
        val forceChromeVisible by derivedStateOf {
            state.searchQuery != null ||
                mangaState.searchQuery != null ||
                novelState.searchQuery != null ||
                state.selectionMode ||
                mangaState.selectionMode ||
                novelState.selectionMode ||
                novelPickerDialogState.showBatchDownload ||
                novelPickerDialogState.showBatchChapterPicker ||
                novelPickerDialogState.showTranslatedDownload ||
                novelPickerDialogState.showTranslatedChapterPicker
        }

        val immersiveScrollConnection = remember(immersiveModeEnabled, forceChromeVisible, hideThresholdPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (!immersiveModeEnabled || source != NestedScrollSource.UserInput) return Offset.Zero

                    val nextState = resolveLibraryImmersiveChromeState(
                        currentState = immersiveChromeState,
                        scrollDeltaPx = -available.y,
                        enabled = immersiveModeEnabled,
                        forceVisible = forceChromeVisible,
                        hideThresholdPx = hideThresholdPx,
                    )
                    if (nextState != immersiveChromeState) {
                        immersiveChromeState = nextState
                    }

                    return Offset.Zero
                }
            }
        }

        LaunchedEffect(immersiveModeEnabled, forceChromeVisible, immersiveChromeState.isVisible) {
            if (!immersiveModeEnabled || forceChromeVisible) {
                immersiveChromeState = LibraryImmersiveChromeState()
                bottomNavVisibilityController.updateVisible(true)
            } else {
                bottomNavVisibilityController.updateVisible(immersiveChromeState.isVisible)
            }
        }

        DisposableEffect(Unit) {
            onDispose {
                bottomNavVisibilityController.updateVisible(true)
            }
        }

        fun showLibraryUpdateFeedback(started: Boolean, startedMessage: String) {
            if (isAurora) {
                val message = if (started) startedMessage else updateAlreadyRunningMessage
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                return
            }
            scope.launch {
                val msgRes = if (started) MR.strings.updating_category else MR.strings.update_already_running
                snackbarHostState.showSnackbar(context.stringResource(msgRes))
            }
        }

        // I15: startNow is suspend - the enqueue guard queries WorkManager (blocking IPC).
        val onClickRefresh: suspend (Category?) -> Boolean = { category ->
            val started = AnimeLibraryUpdateJob.startNow(context, category)
            showLibraryUpdateFeedback(started, updatingAnimeMessage)
            started
        }

        val onClickRefreshManga: suspend (Category?) -> Boolean = { category ->
            val started = MangaLibraryUpdateJob.startNow(context, category)
            showLibraryUpdateFeedback(started, updatingMangaMessage)
            started
        }
        val onClickRefreshNovel: suspend () -> Boolean = {
            val started = NovelLibraryUpdateJob.startNow(context)
            showLibraryUpdateFeedback(started, updatingNovelMessage)
            started
        }

        suspend fun openEpisode(episode: Episode) {
            val playerPreferences: PlayerPreferences by injectLazy()
            val extPlayer = playerPreferences.alwaysUseExternalPlayer().get()
            MainActivity.startPlayerActivity(context, episode.animeId, episode.id, extPlayer)
        }

        val defaultTitle = stringResource(AYMR.strings.label_anime_library)
        val animeCategoryIndex = coerceAuroraLibraryCategoryIndex(
            requestedIndex = screenModel.activeCategoryIndex,
            categoryCount = state.categories.size,
        )
        val mangaCategoryIndex = coerceAuroraLibraryCategoryIndex(
            requestedIndex = mangaScreenModel.activeCategoryIndex,
            categoryCount = mangaState.categories.size,
        )
        val novelCategoryIndex = coerceAuroraLibraryCategoryIndex(
            requestedIndex = novelScreenModel?.activeCategoryIndex ?: 0,
            categoryCount = novelState.categories.size,
        )

        LaunchedEffect(state.categories.size, animeCategoryIndex) {
            if (shouldSyncAuroraLibraryCategoryIndex(
                    categoryCount = state.categories.size,
                    currentIndex = screenModel.activeCategoryIndex,
                    targetIndex = animeCategoryIndex,
                )
            ) {
                screenModel.activeCategoryIndex = animeCategoryIndex
            }
        }
        LaunchedEffect(mangaState.categories.size, mangaCategoryIndex) {
            if (shouldSyncAuroraLibraryCategoryIndex(
                    categoryCount = mangaState.categories.size,
                    currentIndex = mangaScreenModel.activeCategoryIndex,
                    targetIndex = mangaCategoryIndex,
                )
            ) {
                mangaScreenModel.activeCategoryIndex = mangaCategoryIndex
            }
        }
        LaunchedEffect(novelState.categories.size, novelCategoryIndex) {
            val activeNovelScreenModel = novelScreenModel ?: return@LaunchedEffect
            if (shouldSyncAuroraLibraryCategoryIndex(
                    categoryCount = novelState.categories.size,
                    currentIndex = activeNovelScreenModel.activeCategoryIndex,
                    targetIndex = novelCategoryIndex,
                )
            ) {
                activeNovelScreenModel.activeCategoryIndex = novelCategoryIndex
            }
        }

        // v7.9.6: formato del contador de las píldoras de categoría,
        // compartido por las tres secciones (antes vivía en la llamada al
        // encabezado fijo).
        val formatAuroraCategoryCount: (Int) -> String = { count ->
            formatAuroraLibraryCategoryBadgeCount(
                count = count,
                showFullCount = showFullCategoryNumberOfItems,
                groupDigits = groupCategoryNumberOfItems,
            )
        }

        val animeTab = TabContent(
            titleRes = AYMR.strings.label_anime,
            searchEnabled = true,
            content = { contentPadding, _ ->
                val auroraAdaptiveSpec = rememberAuroraAdaptiveSpec()
                // Per-section-page gate: a section that has never emitted shows its spinner INSIDE
                // the page slot, so the pager, header and category row survive the first visit.
                if (state.isLoading) {
                    return@TabContent LoadingScreen(Modifier.padding(contentPadding))
                }
                val pagerState = rememberPagerState(
                    initialPage = animeCategoryIndex,
                    pageCount = { state.categories.size },
                )
                // Sync pager → model only when the pager has settled: this cannot
                // interleave with programmatic animations and never drops a user
                // swipe performed mid-animation (the old flag-based sync could).
                LaunchedEffect(pagerState) {
                    snapshotFlow { pagerState.currentPage to pagerState.isScrollInProgress }
                        .collect { (page, scrolling) ->
                            // B3: skip transient empty-category settles (pageCount = 0 right after
                            // returning from a pushed screen) and redundant rewrites of the same page.
                            if (!scrolling && pagerState.pageCount > 0 && page != screenModel.activeCategoryIndex) {
                                screenModel.activeCategoryIndex = page
                            }
                        }
                }
                // When model changes from tap → animate pager
                LaunchedEffect(animeCategoryIndex) {
                    if (animeCategoryIndex != pagerState.currentPage) {
                        pagerState.animateScrollToPage(animeCategoryIndex)
                    }
                }
                // v7.9.9: el destacado y el carrusel son UN SOLO encabezado
                // por sección, por encima del paginador de categorías: al
                // deslizar de categoría no se mueve ni se recarga (antes
                // vivía dentro de cada página y se iba con ella,
                // reiniciando el banner y el carrusel). Al bajar, el
                // encabezado se oculta con el contenido (nada fijo
                // verticalmente): el desplazamiento vertical de la
                // cuadrícula lo colapsa y al subir vuelve. La puerta sigue
                // siendo de la sección (navegar, sin buscar ni filtrar, con
                // títulos); si nada está empezado, el banner usa su
                // respaldo (toda la sección).
                val animeSectionItems = state.items
                val showAnimeFeaturedHeader = state.searchQuery == null &&
                    !state.hasActiveFilters &&
                    animeSectionItems.isNotEmpty()
                // v7.9.13: las píldoras son UNA sola barra por sección,
                // por encima del paginador de categorías (antes cada
                // página dibujaba la suya dentro de su contenido y la
                // fila entera se desplazaba al cambiar de categoría).
                // La barra es fija en vertical (no se va al bajar: vive
                // fuera de la cuadrícula, como hermana del paginador) y
                // fija en horizontal (no se desliza con el cambio de
                // página); solo se mueve la cápsula de selección, con
                // el revelado mínimo de la v7.9.11 si la píldora no se
                // ve. La condición es la misma de siempre (más de una
                // categoría); no depende de la página.
                val showAnimeCategoryTabs = shouldShowAuroraLibraryCategoryTabsRow(
                    section = Section.Anime,
                    categoryCount = state.categories.size,
                    showCategoryTabs = state.showCategoryTabs,
                    searchQuery = state.searchQuery,
                )
                // v7.9.12 — por qué el encabezado NO va en una LazyColumn:
                // una lista vertical anidada dentro de otra consume el
                // desplazamiento en `onPostScroll` (su `onPreScroll`
                // devuelve cero): la cuadrícula se desplazaría primero y
                // el encabezado solo se iría al llegar al final de la
                // cuadrícula, y un arrastre empezado sobre el encabezado
                // moriría al colapsar este sin bajar nunca la cuadrícula.
                // Por eso el encabezado sigue siendo un hermano no
                // desplazable sobre el paginador (v7.9.9) y su colapso lo
                // mueve la conexión anidada de abajo: al bajar, el
                // encabezado colapsa primero y luego baja la cuadrícula.
                //
                // Lo que faltaba en la v7.9.9 era que los arrastres que
                // empezaban SOBRE el encabezado no llegaban a ningún
                // desplazable y morían ahí (el encabezado ocupa gran
                // parte de la pantalla: de ahí el "no detecta el touch
                // para bajar"). El arreglo es el reenviador de abajo: el
                // encabezado es un `scrollable` vertical que le pasa sus
                // arrastres a la cuadrícula/lista de la página actual —
                // la conexión anidada ya consumió antes (pre-scroll) lo
                // que colapsa el encabezado, así que el orden se
                // mantiene: primero colapsa el encabezado y luego baja
                // la cuadrícula, empiece el arrastre donde empiece.
                // Las páginas registran su estado en este mapa al
                // componerse; la retención duradera sigue en
                // auroraScrollPositions.
                val retainedAnimeScrollStates = remember {
                    mutableMapOf<Triple<Section, Long, LibraryDisplayMode>, ScrollableState>()
                }
                val animeHeaderDragState = remember {
                    AuroraHeaderScrollForwarder {
                        val page = pagerState.currentPage
                        val categoryId = state.categories.getOrNull(page)?.id ?: -1L
                        retainedAnimeScrollStates[
                            Triple(Section.Anime, categoryId, animeDisplayMode)
                        ]
                    }
                }
                val animeHeaderState = rememberAuroraCollapsingHeaderState(
                    section = Section.Anime,
                    savedOffsets = auroraHeaderOffsets,
                )
                LaunchedEffect(showAnimeFeaturedHeader) {
                    if (!showAnimeFeaturedHeader) {
                        // v7.9.12: también se reinicia la altura — si
                        // quedaba la vieja (~800px), la conexión se
                        // comía el desplazamiento en búsqueda/filtros
                        // ocultando un encabezado que no estaba.
                        animeHeaderState.offsetPx = 0f
                        animeHeaderState.heightPx = 0
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(animeHeaderState.nestedScrollConnection),
                ) {
                    if (showAnimeFeaturedHeader) {
                        AuroraCollapsingLibraryHeader(
                            state = animeHeaderState,
                            contentPadding = contentPadding,
                            listMaxWidthDp = auroraAdaptiveSpec.listMaxWidthDp,
                            dragState = animeHeaderDragState,
                        ) {
                            AnimeLibraryFeaturedHeader(
                                items = animeSectionItems,
                                featuredSource = featuredSource,
                                seed = featuredSeed,
                                // v7.9.16: columnas de la rejilla (el mismo
                                // ajuste que usa la rejilla) para que la
                                // portada de "Seguir viendo" tenga el mismo
                                // tamaño que las de la cuadrícula.
                                columns = animeColumns,
                                // v7.9.38: la celda mínima adaptable tiene
                                // que ser la MISMA que usa la rejilla para
                                // el modo activo, o el cálculo de la celda
                                // sale distinto: la compacta usa el valor
                                // por defecto de la rejilla (128dp), la de
                                // solo portadas su propio valor y la cómoda
                                // el suyo.
                                adaptiveMinCellDp = when (animeDisplayMode) {
                                    LibraryDisplayMode.CompactGrid -> LAZY_LIBRARY_GRID_DEFAULT_ADAPTIVE_MIN_CELL_DP
                                    LibraryDisplayMode.CoverOnlyGrid -> auroraAdaptiveSpec.coverOnlyGridAdaptiveMinCellDp
                                    else -> auroraAdaptiveSpec.comfortableGridAdaptiveMinCellDp
                                },
                                // v7.9.15: fuentes ocultas en Ajustes
                                // (privacidad) y avance automático del
                                // destacado solo si el encabezado está
                                // visible (offsetPx va de 0 visible a
                                // -heightPx oculto; heightPx 0 = aún sin
                                // medir, se asume visible).
                                hiddenSourceKeys = featuredHiddenSources,
                                headerVisible = {
                                    animeHeaderState.heightPx <= 0 ||
                                        animeHeaderState.offsetPx > -animeHeaderState.heightPx / 2f
                                },
                                // v7.9.37: diseño ancho + estilo de tarjeta +
                                // modo de vista, para que la portada de
                                // "Seguir viendo" mida EXACTAMENTE lo mismo
                                // que la de la cuadrícula en la tablet/TV.
                                // v7.9.38: se pasa el modo de vista entero —
                                // cada modo dibuja la portada de la cuadrícula
                                // con su propia geometría.
                                isWideLayout = auroraAdaptiveSpec.deviceClass != AuroraDeviceClass.Phone,
                                useGlowContourCards = auroraCardStyle == AuroraLibraryCardStyle.GlowContour,
                                displayMode = animeDisplayMode,
                                onDetailsClick = { item ->
                                    when (item) {
                                        is AnimeLibraryItem.Single -> {
                                            navigator.push(AnimeScreen(item.libraryAnime.anime.id))
                                        }
                                        is AnimeLibraryItem.Series -> {
                                            navigator.push(AnimeSeriesScreen(item.librarySeries.id))
                                        }
                                    }
                                },
                                onContinueClick = { item ->
                                    if (!continueActionGuard.inFlight) {
                                        continueActionGuard.inFlight = true
                                        scope.launchIO {
                                            try {
                                                val episode = screenModel.getNextUnseenEpisode(item)
                                                if (episode != null) openEpisode(episode)
                                            } finally {
                                                continueActionGuard.inFlight = false
                                            }
                                        }
                                    }
                                    Unit
                                },
                            )
                        }
                    }
                    // v7.9.13: la barra de píldoras, UNA por sección y
                    // por encima del paginador. El arrastre vertical
                    // que empieza sobre ella se reenvía a la
                    // cuadrícula/lista con el mismo reenviador del
                    // encabezado (v7.9.12): sin él, la barra sería una
                    // franja muerta donde no bajaría la lista. La
                    // conexión anidada de la columna ya consumió antes
                    // (pre-scroll) lo que colapsa el encabezado, así
                    // que el orden no cambia: primero colapsa el
                    // encabezado y luego baja la cuadrícula.
                    if (showAnimeCategoryTabs) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = contentPadding.calculateStartPadding(LocalLayoutDirection.current) + 8.dp,
                                    end = contentPadding.calculateEndPadding(LocalLayoutDirection.current) + 8.dp,
                                    top = 8.dp,
                                    bottom = 8.dp,
                                )
                                .scrollable(animeHeaderDragState, Orientation.Vertical),
                        ) {
                            AuroraLibraryCategoryTabs(
                                categories = state.categories,
                                // v7.9.14: la barra sigue la página REAL del
                                // paginador (currentPage), no el índice del
                                // modelo: el modelo solo se actualiza cuando
                                // el paginador se asienta, así que tras un
                                // deslizamiento rápido por varias categorías
                                // la barra se quedaba congelada (y sin
                                // cápsula) en la categoría anterior mientras
                                // la cuadrícula ya mostraba otra. El tap
                                // sigue escribiendo en el modelo, que anima
                                // el paginador (ver LaunchedEffect abajo).
                                selectedIndex = pagerState.currentPage,
                                // v7.9.15: la cápsula sigue el deslizamiento
                                // en vivo (currentPage + fracción), no solo
                                // cuando la página se asienta.
                                pageOffsetFractionProvider = { pagerState.currentPageOffsetFraction },
                                onCategorySelected = { index ->
                                    screenModel.activeCategoryIndex = coerceAuroraLibraryCategoryIndex(
                                        requestedIndex = index,
                                        categoryCount = state.categories.size,
                                    )
                                },
                                onCategoryLongSelected = { index ->
                                    screenModel.selectAll(
                                        coerceAuroraLibraryCategoryIndex(
                                            requestedIndex = index,
                                            categoryCount = state.categories.size,
                                        ),
                                    )
                                },
                                getCountForCategory = { category ->
                                    state.getAnimeCountForCategory(category)
                                },
                                formatCountForCategory = formatAuroraCategoryCount,
                            )
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.Top,
                        userScrollEnabled = swipeSwitchesCategories && state.categories.size > 1,
                    ) { page ->
                    val items = state.getAnimelibItemsByPage(page)
                    // H15: retained per-(section, category, display mode) scroll states - the
                    // page slot dies outside the ±1 window and took the scroll position with it.
                    val scrollCategoryId = state.categories.getOrNull(page)?.id ?: -1L
                    val scrollKey = Triple(Section.Anime, scrollCategoryId, animeDisplayMode)
                    val restoredScroll = auroraScrollPositions[scrollKey]
                    val retainedListState = remember(scrollKey) {
                        LazyListState(restoredScroll?.first ?: 0, restoredScroll?.second ?: 0)
                    }
                    val retainedGridState = remember(scrollKey) {
                        LazyGridState(restoredScroll?.first ?: 0, restoredScroll?.second ?: 0)
                    }
                    DisposableEffect(scrollKey) {
                        onDispose {
                            val (index, offset) = if (animeDisplayMode == LibraryDisplayMode.List) {
                                retainedListState.firstVisibleItemIndex to
                                    retainedListState.firstVisibleItemScrollOffset
                            } else {
                                retainedGridState.firstVisibleItemIndex to
                                    retainedGridState.firstVisibleItemScrollOffset
                            }
                            auroraScrollPositions[scrollKey] = index to offset
                        }
                    }
                    // v7.9.12: la página activa registra su estado para
                    // el reenviador de arrastres del encabezado (la
                    // lista o la cuadrícula según el modo de vista).
                    SideEffect {
                        retainedAnimeScrollStates[scrollKey] =
                            if (animeDisplayMode == LibraryDisplayMode.List) {
                                retainedListState
                            } else {
                                retainedGridState
                            }
                    }
                    AnimeLibraryAuroraContent(
                        items = items,
                        selection = state.selection,
                        selectedIds = state.selectedIds,
                        searchQuery = state.searchQuery,
                        hasActiveFilters = state.hasActiveFilters,
                        displayMode = animeDisplayMode,
                        columns = animeColumns,
                        onAnimeClicked = { navigator.push(AnimeScreen(it)) },
                        onSeriesClicked = { navigator.push(AnimeSeriesScreen(it)) },
                        onToggleSelection = screenModel::toggleSelection,
                        onToggleRangeSelection = {
                            screenModel.toggleRangeSelection(it)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onTogglePinned = screenModel::togglePinned,
                        onContinueWatchingClicked = { item: LibraryAnime ->
                            if (!continueActionGuard.inFlight) {
                                continueActionGuard.inFlight = true
                                scope.launchIO {
                                    try {
                                        val episode = screenModel.getNextUnseenEpisode(item.anime)
                                        if (episode != null) openEpisode(episode)
                                    } finally {
                                        continueActionGuard.inFlight = false
                                    }
                                }
                            }
                            Unit
                        }.takeIf { showContinueViewingButton },
                        onGlobalSearchClicked = {
                            navigator.push(GlobalAnimeSearchScreen(state.searchQuery ?: ""))
                        },
                        contentPadding = contentPadding,
                        libraryPreferences = screenModel.libraryPreferences,
                        listState = retainedListState,
                        gridState = retainedGridState,
                        // v7.9.13: sin categoryTabsContent — la barra de
                        // píldoras vive UNA vez por encima del paginador
                        // (antes cada página dibujaba la suya).
                    )
                }
                }
            },
        )
        val mangaTab = TabContent(
            titleRes = AYMR.strings.label_manga,
            searchEnabled = true,
            content = { contentPadding, _ ->
                val auroraAdaptiveSpec = rememberAuroraAdaptiveSpec()
                // Per-section-page gate: a section that has never emitted shows its spinner INSIDE
                // the page slot, so the pager, header and category row survive the first visit.
                if (mangaState.isLoading) {
                    return@TabContent LoadingScreen(Modifier.padding(contentPadding))
                }
                val pagerState = rememberPagerState(
                    initialPage = mangaCategoryIndex,
                    pageCount = { mangaState.categories.size },
                )
                // Settled-page sync (see anime tab comment): race-free pager → model.
                LaunchedEffect(pagerState) {
                    snapshotFlow { pagerState.currentPage to pagerState.isScrollInProgress }
                        .collect { (page, scrolling) ->
                            // B3: skip transient empty-category settles (pageCount = 0 right after
                            // returning from a pushed screen) and redundant rewrites of the same page.
                            if (!scrolling && pagerState.pageCount > 0 &&
                                page != mangaScreenModel.activeCategoryIndex
                            ) {
                                mangaScreenModel.activeCategoryIndex = page
                            }
                        }
                }
                LaunchedEffect(mangaCategoryIndex) {
                    if (mangaCategoryIndex != pagerState.currentPage) {
                        pagerState.animateScrollToPage(mangaCategoryIndex)
                    }
                }
                // v7.9.9: igual que en anime — el destacado y el carrusel
                // son UN SOLO encabezado por sección, por encima del
                // paginador de categorías: al deslizar de categoría no se
                // mueve ni se recarga. Al bajar, el encabezado se oculta
                // con el contenido (nada fijo verticalmente).
                val mangaSectionItems = mangaState.items
                val showMangaFeaturedHeader = mangaState.searchQuery == null &&
                    !mangaState.hasActiveFilters &&
                    mangaSectionItems.isNotEmpty()
                // v7.9.13: igual que en anime — UNA sola barra de
                // píldoras por sección, por encima del paginador.
                val showMangaCategoryTabs = shouldShowAuroraLibraryCategoryTabsRow(
                    section = Section.Manga,
                    categoryCount = mangaState.categories.size,
                    showCategoryTabs = mangaState.showCategoryTabs,
                    searchQuery = mangaState.searchQuery,
                )
                // v7.9.12: igual que en anime — el encabezado sigue
                // siendo un hermano no desplazable sobre el paginador y
                // su colapso lo mueve la conexión anidada (ver el
                // comentario del destacado de anime); el reenviador de
                // abajo le pasa sus arrastres a la cuadrícula/lista de
                // la página actual de manga.
                val retainedMangaScrollStates = remember {
                    mutableMapOf<Triple<Section, Long, LibraryDisplayMode>, ScrollableState>()
                }
                val mangaHeaderDragState = remember {
                    AuroraHeaderScrollForwarder {
                        val page = pagerState.currentPage
                        val categoryId = mangaState.categories.getOrNull(page)?.id ?: -1L
                        retainedMangaScrollStates[
                            Triple(Section.Manga, categoryId, mangaDisplayMode)
                        ]
                    }
                }
                val mangaHeaderState = rememberAuroraCollapsingHeaderState(
                    section = Section.Manga,
                    savedOffsets = auroraHeaderOffsets,
                )
                LaunchedEffect(showMangaFeaturedHeader) {
                    if (!showMangaFeaturedHeader) {
                        // v7.9.12: también se reinicia la altura (ver el
                        // comentario del reinicio del destacado de anime).
                        mangaHeaderState.offsetPx = 0f
                        mangaHeaderState.heightPx = 0
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(mangaHeaderState.nestedScrollConnection),
                ) {
                    if (showMangaFeaturedHeader) {
                        AuroraCollapsingLibraryHeader(
                            state = mangaHeaderState,
                            contentPadding = contentPadding,
                            listMaxWidthDp = auroraAdaptiveSpec.listMaxWidthDp,
                            dragState = mangaHeaderDragState,
                        ) {
                            MangaLibraryFeaturedHeader(
                                items = mangaSectionItems,
                                featuredSource = featuredSource,
                                seed = featuredSeed,
                                // v7.9.16: igual que en anime — columnas de
                                // la rejilla para el tamaño de la portada
                                // de "Seguir viendo".
                                columns = mangaColumns,
                                // v7.9.38: igual que en anime — la celda
                                // mínima adaptable tiene que ser la MISMA
                                // que usa la rejilla para el modo activo.
                                adaptiveMinCellDp = when (mangaDisplayMode) {
                                    LibraryDisplayMode.CompactGrid -> LAZY_LIBRARY_GRID_DEFAULT_ADAPTIVE_MIN_CELL_DP
                                    LibraryDisplayMode.CoverOnlyGrid -> auroraAdaptiveSpec.coverOnlyGridAdaptiveMinCellDp
                                    else -> auroraAdaptiveSpec.comfortableGridAdaptiveMinCellDp
                                },
                                // v7.9.15: igual que en anime — fuentes
                                // ocultas y avance automático solo con el
                                // encabezado visible.
                                hiddenSourceKeys = featuredHiddenSources,
                                headerVisible = {
                                    mangaHeaderState.heightPx <= 0 ||
                                        mangaHeaderState.offsetPx > -mangaHeaderState.heightPx / 2f
                                },
                                // v7.9.37: igual que en anime — diseño ancho,
                                // estilo de tarjeta y modo de vista para el
                                // tamaño exacto de la portada en la tablet/TV.
                                // v7.9.38: se pasa el modo de vista entero.
                                isWideLayout = auroraAdaptiveSpec.deviceClass != AuroraDeviceClass.Phone,
                                useGlowContourCards = auroraCardStyle == AuroraLibraryCardStyle.GlowContour,
                                displayMode = mangaDisplayMode,
                                onDetailsClick = { item ->
                                    when (item) {
                                        is MangaLibraryItem.Single -> {
                                            navigator.push(MangaScreen(item.libraryManga.manga.id))
                                        }
                                        is MangaLibraryItem.Series -> {
                                            navigator.push(MangaSeriesScreen(item.librarySeries.id))
                                        }
                                    }
                                },
                                onContinueClick = { item ->
                                    if (!continueActionGuard.inFlight) {
                                        continueActionGuard.inFlight = true
                                        scope.launchIO {
                                            try {
                                                val targetManga = when (item) {
                                                    is MangaLibraryItem.Single -> item.libraryManga
                                                    is MangaLibraryItem.Series -> {
                                                        item.librarySeries.entries.firstOrNull {
                                                            it.manga.id == item.librarySeries.activeManga?.id
                                                        } ?: item.libraryManga
                                                    }
                                                }
                                                val chapter = mangaScreenModel.getNextUnreadChapter(
                                                    targetManga.manga,
                                                )
                                                if (chapter != null) {
                                                    context.startActivity(
                                                        ReaderActivity.newIntent(
                                                            context,
                                                            chapter.mangaId,
                                                            chapter.id,
                                                        ),
                                                    )
                                                } else {
                                                    snackbarHostState.showSnackbar(
                                                        context.stringResource(MR.strings.no_next_chapter),
                                                    )
                                                }
                                            } finally {
                                                continueActionGuard.inFlight = false
                                            }
                                        }
                                    }
                                    Unit
                                },
                            )
                        }
                    }
                    // v7.9.13: la barra de píldoras, UNA por sección y
                    // por encima del paginador (igual que en anime), con
                    // el mismo reenviador de arrastres del encabezado.
                    if (showMangaCategoryTabs) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = contentPadding.calculateStartPadding(LocalLayoutDirection.current) + 8.dp,
                                    end = contentPadding.calculateEndPadding(LocalLayoutDirection.current) + 8.dp,
                                    top = 8.dp,
                                    bottom = 8.dp,
                                )
                                .scrollable(mangaHeaderDragState, Orientation.Vertical),
                        ) {
                            AuroraLibraryCategoryTabs(
                                categories = mangaState.categories,
                                // v7.9.14: igual que en anime — la barra
                                // sigue la página REAL del paginador
                                // (currentPage), no el índice del modelo
                                // (ver comentario en la llamada de anime).
                                selectedIndex = pagerState.currentPage,
                                // v7.9.15: la cápsula sigue el deslizamiento
                                // en vivo (currentPage + fracción).
                                pageOffsetFractionProvider = { pagerState.currentPageOffsetFraction },
                                onCategorySelected = { index ->
                                    mangaScreenModel.activeCategoryIndex = coerceAuroraLibraryCategoryIndex(
                                        requestedIndex = index,
                                        categoryCount = mangaState.categories.size,
                                    )
                                },
                                onCategoryLongSelected = { index ->
                                    mangaScreenModel.selectAll(
                                        coerceAuroraLibraryCategoryIndex(
                                            requestedIndex = index,
                                            categoryCount = mangaState.categories.size,
                                        ),
                                    )
                                },
                                getCountForCategory = { category ->
                                    mangaState.getMangaCountForCategory(category)
                                },
                                formatCountForCategory = formatAuroraCategoryCount,
                            )
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.Top,
                        userScrollEnabled = swipeSwitchesCategories && mangaState.categories.size > 1,
                    ) { page ->
                    val items = mangaState.getLibraryItemsByPage(page)
                    // H15: retained scroll states (see the anime section page).
                    val scrollCategoryId = mangaState.categories.getOrNull(page)?.id ?: -1L
                    val scrollKey = Triple(Section.Manga, scrollCategoryId, mangaDisplayMode)
                    val restoredScroll = auroraScrollPositions[scrollKey]
                    val retainedListState = remember(scrollKey) {
                        LazyListState(restoredScroll?.first ?: 0, restoredScroll?.second ?: 0)
                    }
                    val retainedGridState = remember(scrollKey) {
                        LazyGridState(restoredScroll?.first ?: 0, restoredScroll?.second ?: 0)
                    }
                    DisposableEffect(scrollKey) {
                        onDispose {
                            val (index, offset) = if (mangaDisplayMode == LibraryDisplayMode.List) {
                                retainedListState.firstVisibleItemIndex to
                                    retainedListState.firstVisibleItemScrollOffset
                            } else {
                                retainedGridState.firstVisibleItemIndex to
                                    retainedGridState.firstVisibleItemScrollOffset
                            }
                            auroraScrollPositions[scrollKey] = index to offset
                        }
                    }
                    // v7.9.12: la página activa registra su estado para
                    // el reenviador de arrastres del encabezado (la
                    // lista o la cuadrícula según el modo de vista).
                    SideEffect {
                        retainedMangaScrollStates[scrollKey] =
                            if (mangaDisplayMode == LibraryDisplayMode.List) {
                                retainedListState
                            } else {
                                retainedGridState
                            }
                    }
                    MangaLibraryAuroraContent(
                        items = items,
                        selection = mangaState.selection,
                        selectedIds = mangaState.selectedIds,
                        searchQuery = mangaState.searchQuery,
                        hasActiveFilters = mangaState.hasActiveFilters,
                        displayMode = mangaDisplayMode,
                        columns = mangaColumns,
                        onMangaClicked = { navigator.push(MangaScreen(it)) },
                        onSeriesClicked = { navigator.push(MangaSeriesScreen(it)) },
                        onToggleSelection = mangaScreenModel::toggleSelection,
                        onToggleRangeSelection = {
                            mangaScreenModel.toggleRangeSelection(it)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onTogglePinned = mangaScreenModel::togglePinned,
                        onContinueReadingClicked = { item: LibraryManga ->
                            if (!continueActionGuard.inFlight) {
                                continueActionGuard.inFlight = true
                                scope.launchIO {
                                    try {
                                        val chapter = mangaScreenModel.getNextUnreadChapter(item.manga)
                                        if (chapter != null) {
                                            context.startActivity(
                                                ReaderActivity.newIntent(context, chapter.mangaId, chapter.id),
                                            )
                                        } else {
                                            snackbarHostState.showSnackbar(
                                                context.stringResource(MR.strings.no_next_chapter),
                                            )
                                        }
                                    } finally {
                                        continueActionGuard.inFlight = false
                                    }
                                }
                            }
                            Unit
                        }.takeIf { showContinueViewingButton },
                        onGlobalSearchClicked = {
                            navigator.push(GlobalMangaSearchScreen(mangaState.searchQuery ?: ""))
                        },
                        contentPadding = contentPadding,
                        libraryPreferences = mangaScreenModel.libraryPreferences,
                        listState = retainedListState,
                        gridState = retainedGridState,
                        // v7.9.13: sin categoryTabsContent — la barra de
                        // píldoras vive UNA vez por encima del paginador.
                    )
                }
                }
            },
        )
        val novelTab = TabContent(
            titleRes = AYMR.strings.label_novel,
            searchEnabled = true,
            content = { contentPadding, _ ->
                val activeNovelScreenModel = novelScreenModel
                    ?: return@TabContent LoadingScreen(Modifier.padding(contentPadding))
                // Per-section-page gate: a section that has never emitted shows its spinner INSIDE
                // the page slot, so the pager, header and category row survive the first visit.
                if (novelState.isLoading) {
                    return@TabContent LoadingScreen(Modifier.padding(contentPadding))
                }

                val pagerState = rememberPagerState(
                    initialPage = novelCategoryIndex,
                    pageCount = { novelState.categories.size },
                )
                // Settled-page sync (see anime tab comment): race-free pager → model.
                LaunchedEffect(pagerState) {
                    snapshotFlow { pagerState.currentPage to pagerState.isScrollInProgress }
                        .collect { (page, scrolling) ->
                            // B3: skip transient empty-category settles (pageCount = 0 right after
                            // returning from a pushed screen) and redundant rewrites of the same page.
                            if (!scrolling &&
                                pagerState.pageCount > 0 &&
                                page != activeNovelScreenModel.activeCategoryIndex
                            ) {
                                activeNovelScreenModel.activeCategoryIndex = page
                            }
                        }
                }
                LaunchedEffect(novelCategoryIndex) {
                    if (novelCategoryIndex != pagerState.currentPage) {
                        pagerState.animateScrollToPage(novelCategoryIndex)
                    }
                }
                // v7.9.13: igual que en anime y manga — UNA sola barra
                // de píldoras por sección, por encima del paginador
                // (antes cada página dibujaba la suya). En novelas no
                // hay encabezado que colapse, así que la barra es
                // simplemente el primer hijo fijo de la columna; los
                // arrastres verticales que empiezan sobre ella se
                // reenvían a la lista/cuadrícula con el mismo
                // reenviador de la v7.9.12.
                val showNovelCategoryTabs = shouldShowAuroraLibraryCategoryTabsRow(
                    section = Section.Novel,
                    categoryCount = novelState.categories.size,
                    showCategoryTabs = showCategoryTabs,
                    searchQuery = novelState.searchQuery,
                )
                val retainedNovelScrollStates = remember {
                    mutableMapOf<Triple<Section, Long, LibraryDisplayMode>, ScrollableState>()
                }
                val novelHeaderDragState = remember {
                    AuroraHeaderScrollForwarder {
                        val page = pagerState.currentPage
                        val categoryId = novelState.categories.getOrNull(page)?.id ?: -1L
                        retainedNovelScrollStates[
                            Triple(Section.Novel, categoryId, novelDisplayMode)
                        ]
                    }
                }
                Column(modifier = Modifier.fillMaxSize()) {
                if (showNovelCategoryTabs) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = contentPadding.calculateStartPadding(LocalLayoutDirection.current) + 8.dp,
                                end = contentPadding.calculateEndPadding(LocalLayoutDirection.current) + 8.dp,
                                top = 8.dp,
                                bottom = 8.dp,
                            )
                            .scrollable(novelHeaderDragState, Orientation.Vertical),
                    ) {
                        AuroraLibraryCategoryTabs(
                            categories = novelState.categories,
                            // v7.9.14: igual que en anime/manga — la barra
                            // sigue la página REAL del paginador
                            // (currentPage), no el índice del modelo.
                            selectedIndex = pagerState.currentPage,
                            // v7.9.15: la cápsula sigue el deslizamiento
                            // en vivo (currentPage + fracción).
                            pageOffsetFractionProvider = { pagerState.currentPageOffsetFraction },
                            onCategorySelected = { index ->
                                activeNovelScreenModel.activeCategoryIndex =
                                    coerceAuroraLibraryCategoryIndex(
                                        requestedIndex = index,
                                        categoryCount = novelState.categories.size,
                                    )
                            },
                            onCategoryLongSelected = { index ->
                                activeNovelScreenModel.selectAll(
                                    coerceAuroraLibraryCategoryIndex(
                                        requestedIndex = index,
                                        categoryCount = novelState.categories.size,
                                    ),
                                )
                            },
                            getCountForCategory = { category ->
                                if (showCategoryNumberOfItems ||
                                    !novelState.searchQuery.isNullOrEmpty()
                                ) {
                                    novelState.library[category]?.size ?: 0
                                } else {
                                    null
                                }
                            },
                            formatCountForCategory = formatAuroraCategoryCount,
                        )
                    }
                }
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top,
                    userScrollEnabled = swipeSwitchesCategories && novelState.categories.size > 1,
                ) { page ->
                    val items = novelState.getLibraryItemsByPage(page)
                    // H15: retained scroll states (see the anime section page).
                    val scrollCategoryId = novelState.categories.getOrNull(page)?.id ?: -1L
                    val scrollKey = Triple(Section.Novel, scrollCategoryId, novelDisplayMode)
                    val restoredScroll = auroraScrollPositions[scrollKey]
                    val retainedListState = remember(scrollKey) {
                        LazyListState(restoredScroll?.first ?: 0, restoredScroll?.second ?: 0)
                    }
                    val retainedGridState = remember(scrollKey) {
                        LazyGridState(restoredScroll?.first ?: 0, restoredScroll?.second ?: 0)
                    }
                    DisposableEffect(scrollKey) {
                        onDispose {
                            val (index, offset) = if (novelDisplayMode == LibraryDisplayMode.List) {
                                retainedListState.firstVisibleItemIndex to
                                    retainedListState.firstVisibleItemScrollOffset
                            } else {
                                retainedGridState.firstVisibleItemIndex to
                                    retainedGridState.firstVisibleItemScrollOffset
                            }
                            auroraScrollPositions[scrollKey] = index to offset
                        }
                    }
                    // v7.9.13: la página activa registra su estado para
                    // el reenviador de arrastres de la barra de
                    // píldoras (igual que en anime y manga).
                    SideEffect {
                        retainedNovelScrollStates[scrollKey] =
                            if (novelDisplayMode == LibraryDisplayMode.List) {
                                retainedListState
                            } else {
                                retainedGridState
                            }
                    }
                    NovelLibraryAuroraContent(
                        items = items,
                        selection = novelState.selection,
                        selectedIds = novelState.selectedIds,
                        searchQuery = novelState.searchQuery,
                        onSearchQueryChange = activeNovelScreenModel::search,
                        onNovelClicked = { id ->
                            if (id < 0) {
                                navigator.push(NovelSeriesScreen(-id))
                            } else {
                                navigator.push(NovelScreen(id))
                            }
                        },
                        onToggleSelection = activeNovelScreenModel::toggleSelection,
                        onToggleRangeSelection = { novelItem ->
                            activeNovelScreenModel.toggleRangeSelection(novelItem)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onTogglePinned = activeNovelScreenModel::togglePinned,
                        contentPadding = contentPadding,
                        hasActiveFilters = novelState.hasActiveFilters,
                        onFilterClicked = activeNovelScreenModel::showSettingsDialog,
                        onRefresh = { scope.launch { onClickRefreshNovel() } },
                        onGlobalUpdate = { scope.launch { onClickRefreshNovel() } },
                        onOpenRandomEntry = {
                            scope.launch {
                                val randomItem = novelState.items.randomOrNull()
                                if (randomItem != null) {
                                    if (randomItem is eu.kanade.presentation.library.novel.NovelLibraryItem.Series) {
                                        navigator.push(NovelSeriesScreen(randomItem.librarySeries.id))
                                    } else {
                                        navigator.push(NovelScreen(randomItem.id))
                                    }
                                } else {
                                    snackbarHostState.showSnackbar(
                                        context.stringResource(MR.strings.information_no_entries_found),
                                    )
                                }
                            }
                        },
                        onGlobalSearchClicked = {
                            navigator.push(GlobalNovelSearchScreen(novelState.searchQuery ?: ""))
                        },
                        onContinueReadingClicked = { item: eu.kanade.presentation.library.novel.NovelLibraryItem ->
                            if (!continueActionGuard.inFlight) {
                                continueActionGuard.inFlight = true
                                scope.launch {
                                    try {
                                        val chapter = withContext(Dispatchers.IO) {
                                            activeNovelScreenModel.getNextUnreadChapter(item)
                                        }
                                        if (chapter != null) {
                                            navigator.push(NovelReaderScreen(chapter.id))
                                        } else {
                                            snackbarHostState.showSnackbar(
                                                context.stringResource(MR.strings.no_next_chapter),
                                            )
                                        }
                                    } finally {
                                        continueActionGuard.inFlight = false
                                    }
                                }
                            }
                            Unit
                        }.takeIf { showContinueViewingButton },
                        onImportEpub = {
                            epubImportLauncher.launch(
                                eu.kanade.domain.entries.novel.LocalNovelBookImport.PICKER_MIME_TYPES,
                            )
                        },
                        onImportFolder = {
                            folderImportLauncher.launch(null)
                        },
                        showInlineHeader = false,
                        libraryPreferences = activeNovelScreenModel.libraryPreferences,
                        listState = retainedListState,
                        gridState = retainedGridState,
                        // v7.9.13: sin categoryTabsContent — la barra de
                        // píldoras vive UNA vez por encima del paginador.
                    )
                }
                }
            },
        )

        val sectionTabs = listOfNotNull(
            (Section.Anime to animeTab).takeIf { showAnimeSection },
            (Section.Manga to mangaTab).takeIf { showMangaSection },
            (Section.Novel to novelTab).takeIf { showNovelSection },
        )
        val auroraSections = sectionTabs.map { it.first }
        val auroraTabs = sectionTabs.map { it.second }.toImmutableList()
        val mangaTabIndex = sectionTabs.indexOfFirst { it.first == Section.Manga }.takeIf { it >= 0 } ?: -1
        val novelTabIndex = sectionTabs.indexOfFirst { it.first == Section.Novel }.takeIf { it >= 0 } ?: -1
        val isMangaTab: (Int) -> Boolean = { index -> index == mangaTabIndex }

        LaunchedEffect(auroraPageCount) {
            if (auroraPagerState.currentPage > auroraPageCount - 1) {
                auroraPagerState.scrollToPage(auroraPageCount - 1)
            }
        }

        // H18: persist on SETTLED page - an aborted swipe used to write the section pref twice
        // (flip at 50% + spring-back).
        LaunchedEffect(auroraPagerState.settledPage, auroraPageCount, isAurora) {
            if (isAurora) {
                sectionAtPage(auroraPagerState.settledPage.coerceAtMost(auroraPageCount - 1))?.let {
                    lastAuroraSection = it
                    userProfilePreferences.libraryLastSection().set(it.name.lowercase(Locale.ROOT))
                }
            }
        }

        // Treat a section as empty only after its first library emission has arrived;
        // otherwise a faster-loading current section briefly renders the global empty
        // screen while the other sections are still loading.
        // H19-S1: derivedStateOf - these summaries read other sections' states; without the
        // wrapper every manga/novel emission invalidated the whole Content scope.
        val isAnimeLibraryEmpty by derivedStateOf {
            state.searchQuery.isNullOrEmpty() &&
                !state.hasActiveFilters &&
                !state.isLoading &&
                state.isLibraryEmpty
        }
        val isMangaLibraryEmpty by derivedStateOf {
            mangaState.searchQuery.isNullOrEmpty() &&
                !mangaState.hasActiveFilters &&
                !mangaState.isLoading &&
                mangaState.isLibraryEmpty
        }
        val isNovelLibraryEmpty by derivedStateOf {
            novelState.searchQuery.isNullOrEmpty() &&
                (!showNovelSection || (novelState.hasLoaded && novelState.isLibraryEmpty))
        }
        val isSectionEmpty: (Section) -> Boolean = { section ->
            when (section) {
                Section.Anime -> isAnimeLibraryEmpty
                Section.Manga -> isMangaLibraryEmpty
                Section.Novel -> isNovelLibraryEmpty
            }
        }
        val isLibraryEmpty by derivedStateOf {
            if (isAurora) {
                sectionTabs.all { (section, _) -> isSectionEmpty(section) }
            } else {
                isAnimeLibraryEmpty
            }
        }
        val isNovelLoading by derivedStateOf { novelState.isLoading }
        val isSectionLoading: (Section) -> Boolean = { section ->
            when (section) {
                Section.Anime -> state.isLoading
                Section.Manga -> mangaState.isLoading
                Section.Novel -> isNovelLoading
            }
        }
        val isLoading by derivedStateOf {
            if (isAurora) {
                auroraCurrentSection?.let(isSectionLoading)
                    ?: sectionTabs.all { (section, _) -> isSectionLoading(section) }
            } else {
                state.isLoading
            }
        }
        val auroraSearchQuery by derivedStateOf {
            when (auroraCurrentSection) {
                Section.Anime -> state.searchQuery
                Section.Manga -> mangaState.searchQuery
                Section.Novel -> novelState.searchQuery
                null -> null
            }
        }
        val onAuroraSearchQueryChange: (String?) -> Unit = { query ->
            when (auroraCurrentSection) {
                Section.Anime -> screenModel.search(query)
                Section.Manga -> mangaScreenModel.search(query)
                Section.Novel -> novelScreenModel?.search(query)
                null -> Unit
            }
        }
        // v7.9.13: las píldoras de categoría son UNA sola barra por
        // sección, por encima del paginador de categorías (ver animeTab /
        // mangaTab / novelTab). No viven en el encabezado fijo (eran un
        // derivado global de la sección actual y el pager precompone la
        // página vecina: la píldora seguiría a la sección equivocada) ni
        // dentro de cada página (cada una dibujaba la suya y la fila
        // entera se desplazaba al cambiar de categoría). Al ser una
        // barra por sección, guiada por el paginador de esa sección, no
        // hay mezcla entre secciones.
        val onAuroraFilterClick: () -> Unit = {
            when (auroraCurrentSection) {
                Section.Anime -> screenModel.showSettingsDialog()
                Section.Manga -> mangaScreenModel.showSettingsDialog()
                Section.Novel -> novelScreenModel?.showSettingsDialog()
                null -> Unit
            }
        }
        val onAuroraRefreshCurrent: () -> Unit = {
            // I15: refresh lambdas are suspend (blocking WM guard) - launch them off MAIN.
            scope.launch {
                when (auroraCurrentSection) {
                    Section.Anime -> onClickRefresh(state.categories.getOrNull(animeCategoryIndex))
                    Section.Manga -> onClickRefreshManga(mangaState.categories.getOrNull(mangaCategoryIndex))
                    Section.Novel -> onClickRefreshNovel()
                    null -> Unit
                }
            }
        }
        val onAuroraRefreshGlobal: () -> Unit = {
            scope.launch {
                when (auroraCurrentSection) {
                    Section.Anime -> onClickRefresh(null)
                    Section.Manga -> onClickRefreshManga(null)
                    Section.Novel -> onClickRefreshNovel()
                    null -> Unit
                }
            }
        }
        val onAuroraOpenRandom: () -> Unit = {
            when (auroraCurrentSection) {
                Section.Anime -> {
                    scope.launch {
                        val randomItem = screenModel.getRandomAnimelibItemForCurrentCategory()
                        if (randomItem != null) {
                            if (randomItem is AnimeLibraryItem.Series) {
                                navigator.push(AnimeSeriesScreen(randomItem.librarySeries.id))
                            } else {
                                navigator.push(AnimeScreen(randomItem.libraryAnime.anime.id))
                            }
                        } else {
                            snackbarHostState.showSnackbar(
                                context.stringResource(MR.strings.information_no_entries_found),
                            )
                        }
                    }
                }
                Section.Manga -> {
                    scope.launch {
                        val randomItem = mangaScreenModel.getRandomLibraryItemForCurrentCategory()
                        if (randomItem != null) {
                            if (randomItem is MangaLibraryItem.Series) {
                                navigator.push(MangaSeriesScreen(randomItem.librarySeries.id))
                            } else {
                                navigator.push(MangaScreen(randomItem.libraryManga.manga.id))
                            }
                        } else {
                            snackbarHostState.showSnackbar(
                                context.stringResource(MR.strings.information_no_entries_found),
                            )
                        }
                    }
                }
                Section.Novel -> {
                    scope.launch {
                        val randomItem = novelState.items.randomOrNull()
                        if (randomItem != null) {
                            if (randomItem is eu.kanade.presentation.library.novel.NovelLibraryItem.Series) {
                                navigator.push(NovelSeriesScreen(randomItem.librarySeries.id))
                            } else {
                                // v7.9.12: sin `!!` — si una novela suelta
                                // no trae portada, no se abre nada en vez
                                // de romper la app.
                                val coverNovel = randomItem.coverNovel
                                if (coverNovel != null) {
                                    navigator.push(NovelScreen(coverNovel.id))
                                } else {
                                    snackbarHostState.showSnackbar(
                                        context.stringResource(MR.strings.information_no_entries_found),
                                    )
                                }
                            }
                        } else {
                            snackbarHostState.showSnackbar(
                                context.stringResource(MR.strings.information_no_entries_found),
                            )
                        }
                    }
                }
                null -> Unit
            }
        }

        Scaffold(
            topBar = { scrollBehavior ->
                if (isAurora) return@Scaffold

                val title = state.getToolbarTitle(
                    defaultTitle = defaultTitle,
                    defaultCategoryTitle = stringResource(MR.strings.label_default),
                    page = screenModel.activeCategoryIndex,
                )
                val tabVisible = state.showCategoryTabs && state.categories.size > 1
                LibraryToolbar(
                    hasActiveFilters = state.hasActiveFilters,
                    selectedCount = state.selection.size,
                    title = title,
                    onClickUnselectAll = screenModel::clearSelection,
                    onClickSelectAll = { screenModel.selectAll(screenModel.activeCategoryIndex) },
                    onClickInvertSelection = {
                        screenModel.invertSelection(
                            screenModel.activeCategoryIndex,
                        )
                    },
                    onClickFilter = screenModel::showSettingsDialog,
                    onClickRefresh = {
                        // D-M8 (NEW-13): getOrNull - the persistent activeCategoryIndex can go
                        // stale when categories shrink; the manga-side toolbar is guarded, this
                        // anime-side sibling was not. Falls back to the global update.
                        scope.launch {
                            onClickRefresh(
                                state.categories.getOrNull(screenModel.activeCategoryIndex),
                            )
                        }
                    },
                    onClickGlobalUpdate = { scope.launch { onClickRefresh(null) } },
                    onClickOpenRandomEntry = {
                        scope.launch {
                            val randomItem = screenModel.getRandomAnimelibItemForCurrentCategory()
                            if (randomItem != null) {
                                if (randomItem is AnimeLibraryItem.Series) {
                                    navigator.push(AnimeSeriesScreen(randomItem.librarySeries.id))
                                } else {
                                    navigator.push(AnimeScreen(randomItem.libraryAnime.anime.id))
                                }
                            } else {
                                snackbarHostState.showSnackbar(
                                    context.stringResource(MR.strings.information_no_entries_found),
                                )
                            }
                        }
                    },
                    searchQuery = state.searchQuery,
                    onSearchQueryChange = screenModel::search,
                    scrollBehavior = scrollBehavior.takeIf { !tabVisible }, // For scroll overlay when no tab
                )
            },
            bottomBar = {
                when {
                    !isAurora || auroraCurrentSection == Section.Anime || auroraCurrentSection == null -> {
                        LibraryBottomActionMenu(
                            visible = state.selectionMode,
                            onChangeCategoryClicked = screenModel::openChangeCategoryDialog,
                            onTogglePinnedClicked = screenModel::setPinnedSelection,
                            isPinned = state.selection.fastAll { it.pinned },
                            onMarkAsViewedClicked = { screenModel.markSeenSelection(true) },
                            onMarkAsUnviewedClicked = { screenModel.markSeenSelection(false) },
                            onDownloadClicked = screenModel::runDownloadActionSelection
                                .takeIf {
                                    state.selection.fastAll { selected ->
                                        when (selected) {
                                            is AnimeLibraryItem.Single -> !selected.libraryAnime.anime.isLocal()
                                            is AnimeLibraryItem.Series -> selected.librarySeries.entries.fastAll {
                                                !it.anime.isLocal()
                                            }
                                        }
                                    }
                                },
                            onMigrateClicked = {
                                val selectedAnimeIds = state.selection
                                    .flatMap { selected ->
                                        when (selected) {
                                            is AnimeLibraryItem.Single -> listOf(selected.libraryAnime.id)
                                            is AnimeLibraryItem.Series -> selected.librarySeries.entries.map { it.id }
                                        }
                                    }
                                    .distinct()
                                screenModel.clearSelection()
                                if (selectedAnimeIds.isNotEmpty()) {
                                    navigator.push(AnimeMigrationConfigScreen(selectedAnimeIds))
                                }
                            }.takeIf {
                                state.selection.isNotEmpty()
                            },
                            onSeriesClicked = { screenModel.openAddToSeries() },
                            onDeleteClicked = screenModel::openDeleteAnimeDialog,
                            isManga = false,
                        )
                    }
                    auroraCurrentSection == Section.Manga -> {
                        LibraryBottomActionMenu(
                            visible = mangaState.selectionMode,
                            onChangeCategoryClicked = mangaScreenModel::openChangeCategoryDialog,
                            onTogglePinnedClicked = mangaScreenModel::setPinnedSelection,
                            isPinned = mangaState.selection.fastAll { it.pinned },
                            onMarkAsViewedClicked = { mangaScreenModel.markReadSelection(true) },
                            onMarkAsUnviewedClicked = { mangaScreenModel.markReadSelection(false) },
                            onDownloadClicked = mangaScreenModel::runDownloadActionSelection
                                .takeIf {
                                    mangaState.selection.fastAll { selected ->
                                        when (selected) {
                                            is MangaLibraryItem.Single -> !selected.libraryManga.manga.isLocal()
                                            is MangaLibraryItem.Series -> selected.librarySeries.entries.fastAll {
                                                !it.manga.isLocal()
                                            }
                                        }
                                    }
                                },
                            onMigrateClicked = {
                                val selectionIds = mangaState.selection
                                    .flatMap { selected ->
                                        when (selected) {
                                            is MangaLibraryItem.Single -> listOf(selected.libraryManga.id)
                                            is MangaLibraryItem.Series -> selected.librarySeries.entries.map { it.id }
                                        }
                                    }
                                    .distinct()
                                mangaScreenModel.clearSelection()
                                if (selectionIds.isNotEmpty()) {
                                    navigator.push(MigrationConfigScreen(selectionIds))
                                }
                            },
                            onSeriesClicked = { mangaScreenModel.openAddToSeries() },
                            onDeleteClicked = mangaScreenModel::openDeleteMangaDialog,
                            isManga = true,
                        )
                    }
                    auroraCurrentSection == Section.Novel -> {
                        LibraryBottomActionMenu(
                            visible = novelState.selectionMode,
                            onChangeCategoryClicked = { novelScreenModel?.openChangeCategoryDialog() },
                            onTogglePinnedClicked = { pinned ->
                                novelScreenModel?.setPinnedSelection(pinned)
                            },
                            isPinned = novelState.selection.fastAll { it.pinned },
                            onMarkAsViewedClicked = { novelScreenModel?.markReadSelection(true) },
                            onMarkAsUnviewedClicked = { novelScreenModel?.markReadSelection(false) },
                            onDownloadClicked = null,
                            onOpenDownloadDialog = { novelPickerDialogState.showBatchDownload = true },
                            onMigrateClicked = {
                                val selectionIds = novelState.selection.map { it.id }
                                novelScreenModel?.clearSelection()
                                navigator.push(NovelMigrationConfigScreen(selectionIds))
                            }.takeIf { novelState.selection.isNotEmpty() },
                            onTranslatedDownloadClicked = {
                                novelPickerDialogState.showTranslatedDownload = true
                            }.takeIf { isNovelTranslatorEnabled },
                            onSeriesClicked = { novelScreenModel?.openAddToSeries() },
                            onDeleteClicked = { novelScreenModel?.openDeleteNovelsDialog() },
                            isManga = true,
                        )
                    }
                }
            },
            snackbarHost = {
                // The Aurora bottom nav is a floating glass pill drawn over tab
                // content; lift snackbars above it or they render underneath.
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 80.dp),
                )
            },
        ) { contentPadding ->
            when {
                // Aurora gates loading per SECTION PAGE (see the content lambdas below): a
                // full-screen spinner here replaced the whole TabbedScreenAurora, and because
                // auroraCurrentSection follows PagerState.currentPage - which flips before a
                // swipe gesture ends - the first visit to any section tore the pager down
                // mid-drag, killed the gesture and flashed background -> spinner -> content.
                // Warm sections never take that path, which is why only the first visit flickered.
                shouldShowAuroraLibraryFullScreenLoading(isAurora, isLoading) ->
                    LoadingScreen(Modifier.padding(contentPadding))
                isLibraryEmpty -> {
                    val handler = LocalUriHandler.current
                    EmptyScreen(
                        stringRes = MR.strings.information_empty_library,
                        modifier = Modifier.padding(contentPadding),
                        actions = persistentListOf(
                            EmptyScreenAction(
                                stringRes = MR.strings.getting_started_guide,
                                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                                onClick = { handler.openUri(GETTING_STARTED_URL) },
                            ),
                        ),
                    )
                }
                else -> {
                    if (isAurora) {
                        TabbedScreenAurora(
                            modifier = if (immersiveModeEnabled) {
                                Modifier.nestedScroll(immersiveScrollConnection)
                            } else {
                                Modifier
                            },
                            titleRes = null,
                            tabs = auroraTabs,
                            state = auroraPagerState,
                            isMangaTab = isMangaTab,
                            showCompactHeader = true,
                            showTabs = false,
                            // V7.4: se revierte el cambio instantáneo de la
                            // v7.3 (instantTabSwitching=true): en modo
                            // instantáneo las píldoras de la cabecera animaban
                            // el pager directamente sin actualizar
                            // instantSelectedPage, y el efecto de sincronización
                            // devolvía el pager a Anime al tocar Manga (y podía
                            // dejar la ruedita de carga). Con el cambio
                            // animado de siempre el botón de Manga funciona y
                            // la píldora y el contenido van juntos; el flujo
                            // compartido de v7 cubre que no haya parpadeo.
                            instantTabSwitching = false,
                            extraHeaderContent = {
                                AuroraLibraryPinnedHeader(
                                    title = stringResource(AYMR.strings.label_titles),
                                    novelSectionIndex = availableSections.indexOf(Section.Novel),
                                    // H18-refined: currentPage keeps the pill highlight in sync
                                    // with the sliding posters (settledPage lagged them).
                                    selectedSectionIndex = auroraPagerState.currentPage.coerceIn(
                                        0,
                                        (auroraTabs.size - 1).coerceAtLeast(0),
                                    ),
                                    onSectionSelected = { index ->
                                        if (index in auroraTabs.indices && auroraPagerState.currentPage != index) {
                                            scope.launch { auroraPagerState.animateScrollToPage(index) }
                                        }
                                    },
                                    searchQuery = auroraSearchQuery,
                                    onSearchQueryChange = onAuroraSearchQueryChange,
                                    onFilterClick = onAuroraFilterClick,
                                    topChromeVisible = immersiveChromeState.isVisible,
                                    onRefreshCurrent = onAuroraRefreshCurrent,
                                    onRefreshGlobal = onAuroraRefreshGlobal,
                                    onOpenRandomEntry = onAuroraOpenRandom,
                                    onImportEpub = if (shouldShowLibraryBookImport(auroraCurrentSection)) {
                                        {
                                            epubImportLauncher.launch(
                                                eu.kanade.domain.entries.novel.LocalNovelBookImport.PICKER_MIME_TYPES,
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onImportFolder = if (shouldShowLibraryBookImport(auroraCurrentSection)) {
                                        {
                                            folderImportLauncher.launch(null)
                                        }
                                    } else {
                                        null
                                    },
                                    // v7.9.13: las píldoras de categoría ya no van aquí:
                                    // son UNA sola barra por sección, por encima del
                                    // paginador de categorías (ver animeTab/mangaTab/novelTab).
                                )
                            },
                            disablePagerScroll = swipeSwitchesCategories,
                        )
                    } else {
                        AnimeLibraryContent(
                            categories = state.categories,
                            searchQuery = state.searchQuery,
                            selection = state.selection,
                            contentPadding = contentPadding,
                            currentPage = { screenModel.activeCategoryIndex },
                            hasActiveFilters = state.hasActiveFilters,
                            showPageTabs = state.showCategoryTabs || !state.searchQuery.isNullOrEmpty(),
                            onChangeCurrentPage = { screenModel.activeCategoryIndex = it },
                            onCategoryLongSelected = screenModel::selectAll,
                            onAnimeClicked = { navigator.push(AnimeScreen(it)) },
                            onSeriesClicked = { navigator.push(AnimeSeriesScreen(it)) },
                            onContinueWatchingClicked = { it: LibraryAnime ->
                                // D7: single-flight guard - a double tap used to launch two players.
                                if (!continueActionGuard.inFlight) {
                                    continueActionGuard.inFlight = true
                                    scope.launchIO {
                                        try {
                                            val episode = screenModel.getNextUnseenEpisode(it.anime)
                                            if (episode != null) openEpisode(episode)
                                        } finally {
                                            continueActionGuard.inFlight = false
                                        }
                                    }
                                }
                                Unit
                            }.takeIf { state.showAnimeContinueButton },
                            onToggleSelection = screenModel::toggleSelection,
                            onToggleRangeSelection = {
                                screenModel.toggleRangeSelection(it)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onTogglePinned = screenModel::togglePinned,
                            onRefresh = onClickRefresh,
                            onGlobalSearchClicked = {
                                navigator.push(
                                    GlobalAnimeSearchScreen(screenModel.state.value.searchQuery ?: ""),
                                )
                            },
                            getNumberOfAnimeForCategory = { state.getAnimeCountForCategory(it) },
                            getDisplayMode = { animeDisplayModePref },
                            getColumnsForOrientation = { landscape ->
                                if (landscape) animeColumnsLandscapePref else animeColumnsPortraitPref
                            },
                        ) { state.getAnimelibItemsByPage(it) }
                    }
                }
            }
        }

        val onDismissRequest = screenModel::closeDialog
        when (val dialog = state.dialog) {
            is AnimeLibraryScreenModel.Dialog.SettingsSheet -> {
                val category = state.categories.getOrNull(screenModel.activeCategoryIndex)
                    ?: state.categories.firstOrNull()
                AnimeLibrarySettingsDialog(
                    onDismissRequest = onDismissRequest,
                    screenModel = settingsScreenModel,
                    libraryScreenModel = screenModel,
                    category = category,
                )
            }
            is AnimeLibraryScreenModel.Dialog.ChangeCategory -> {
                ChangeCategoryDialog(
                    initialSelection = dialog.initialSelection,
                    onDismissRequest = onDismissRequest,
                    onEditCategories = {
                        screenModel.clearSelection()
                        navigator.push(CategoriesTab)
                    },
                    onConfirm = { include, exclude ->
                        screenModel.clearSelection()
                        screenModel.setAnimeCategories(dialog.anime, include, exclude)
                    },
                )
            }
            is AnimeLibraryScreenModel.Dialog.DeleteAnime -> {
                DeleteLibraryEntryDialog(
                    containsLocalEntry = dialog.anime.any(Anime::isLocal),
                    onDismissRequest = onDismissRequest,
                    onConfirm = { deleteAnime, deleteEpisode ->
                        screenModel.removeAnimes(dialog.anime, deleteAnime, deleteEpisode)
                        screenModel.clearSelection()
                    },
                    entryType = DeleteLibraryEntryType.Anime,
                )
            }
            AnimeLibraryScreenModel.Dialog.CreateSeries -> {
                AnimeCreateSeriesDialog(
                    onDismissRequest = onDismissRequest,
                    onCreate = screenModel::createSeries,
                )
            }
            is AnimeLibraryScreenModel.Dialog.AddToSeries -> {
                AnimeAddToSeriesDialog(
                    onDismissRequest = onDismissRequest,
                    series = dialog.series,
                    onSelect = screenModel::addSelectionToSeries,
                    onCreateSeries = screenModel::openCreateSeries,
                )
            }
            null -> {}
        }

        val onDismissMangaRequest = mangaScreenModel::closeDialog
        when (val dialog = mangaState.dialog) {
            is MangaLibraryScreenModel.Dialog.SettingsSheet -> {
                val category = mangaState.categories.getOrNull(mangaScreenModel.activeCategoryIndex)
                    ?: mangaState.categories.firstOrNull()
                MangaLibrarySettingsDialog(
                    onDismissRequest = onDismissMangaRequest,
                    screenModel = mangaSettingsScreenModel,
                    libraryScreenModel = mangaScreenModel,
                    category = category,
                )
            }
            is MangaLibraryScreenModel.Dialog.ChangeCategory -> {
                ChangeCategoryDialog(
                    initialSelection = dialog.initialSelection,
                    onDismissRequest = onDismissMangaRequest,
                    onEditCategories = {
                        mangaScreenModel.clearSelection()
                        navigator.push(CategoriesTab)
                        CategoriesTab.showMangaCategory()
                    },
                    onConfirm = { include, exclude ->
                        mangaScreenModel.clearSelection()
                        mangaScreenModel.setMangaCategories(dialog.manga, include, exclude)
                    },
                )
            }
            is MangaLibraryScreenModel.Dialog.DeleteManga -> {
                DeleteLibraryEntryDialog(
                    containsLocalEntry = dialog.manga.any(Manga::isLocal),
                    onDismissRequest = onDismissMangaRequest,
                    onConfirm = { deleteManga, deleteChapter ->
                        mangaScreenModel.removeMangas(dialog.manga, deleteManga, deleteChapter)
                        mangaScreenModel.clearSelection()
                    },
                    entryType = DeleteLibraryEntryType.Manga,
                )
            }
            MangaLibraryScreenModel.Dialog.CreateSeries -> {
                CreateSeriesDialog(
                    onDismissRequest = onDismissMangaRequest,
                    onCreate = mangaScreenModel::createSeries,
                )
            }
            is MangaLibraryScreenModel.Dialog.AddToSeries -> {
                MangaAddToSeriesDialog(
                    onDismissRequest = onDismissMangaRequest,
                    series = dialog.series,
                    onSelect = mangaScreenModel::addSelectionToSeries,
                    onCreateSeries = mangaScreenModel::openCreateSeries,
                )
            }
            null -> {}
        }

        novelScreenModel?.let { activeNovelScreenModel ->
            when (val dialog = novelState.dialog) {
                NovelLibraryScreenModel.Dialog.Settings -> {
                    NovelLibrarySettingsDialog(
                        onDismissRequest = activeNovelScreenModel::closeDialog,
                        screenModel = activeNovelScreenModel,
                    )
                }
                is NovelLibraryScreenModel.Dialog.ChangeCategory -> {
                    ChangeCategoryDialog(
                        initialSelection = dialog.initialSelection,
                        onDismissRequest = activeNovelScreenModel::closeDialog,
                        onEditCategories = {
                            activeNovelScreenModel.clearSelection()
                            navigator.push(CategoriesTab)
                            CategoriesTab.showNovelCategory()
                        },
                        onConfirm = { include, exclude ->
                            activeNovelScreenModel.clearSelection()
                            activeNovelScreenModel.updateNovelCategories(dialog.novels, include, exclude)
                        },
                    )
                }
                is NovelLibraryScreenModel.Dialog.DeleteNovels -> {
                    DeleteLibraryEntryDialog(
                        // H1: was hardcoded false - imported local EPUB/FB2 novels always offered
                        // the "delete downloaded" checkbox the other two sections suppress for
                        // local entries; the copy was manga-flavored (isManga = true).
                        containsLocalEntry = dialog.novels.any { it.isLocal() },
                        onDismissRequest = activeNovelScreenModel::closeDialog,
                        onConfirm = { deleteFromLibrary, deleteChapters ->
                            activeNovelScreenModel.removeNovels(dialog.novels, deleteFromLibrary, deleteChapters)
                            activeNovelScreenModel.clearSelection()
                        },
                        entryType = DeleteLibraryEntryType.Novel,
                    )
                }
                NovelLibraryScreenModel.Dialog.CreateSeries -> {
                    CreateSeriesDialog(
                        onDismissRequest = activeNovelScreenModel::closeDialog,
                        onCreate = activeNovelScreenModel::createSeries,
                    )
                }
                is NovelLibraryScreenModel.Dialog.AddToSeries -> {
                    AddToSeriesDialog(
                        onDismissRequest = activeNovelScreenModel::closeDialog,
                        series = dialog.series,
                        onSelect = activeNovelScreenModel::addSelectionToSeries,
                        onCreateSeries = activeNovelScreenModel::openCreateSeries,
                    )
                }
                null -> {}
            }
        }

        // H19-S2: the four novel picker dialog trees moved into their own composable - their
        // flag reads/writes no longer subscribe (or invalidate) the whole Content scope.
        if (novelScreenModel != null) {
            NovelPickerDialogs(
                novelScreenModel = novelScreenModel,
                dialogs = novelPickerDialogState,
                snackbarHostState = snackbarHostState,
            )
        }

        // H19-S1: cross-section reads wrapped - the BackHandler below is the only consumer and
        // it now subscribes through the derived values instead of the Content scope.
        val hasAnimeSearchQuery by derivedStateOf { state.searchQuery != null }
        val hasMangaSearchQuery by derivedStateOf { mangaState.searchQuery != null }
        val hasNovelSearchQuery by derivedStateOf { novelState.searchQuery != null }
        val currentSection = if (isAurora) auroraCurrentSection else Section.Anime
        val currentSelectionMode by derivedStateOf {
            resolveAuroraLibrarySelectionMode(
                isAurora = isAurora,
                section = currentSection,
                animeSelectionMode = state.selectionMode,
                mangaSelectionMode = mangaState.selectionMode,
                novelSelectionMode = novelState.selectionMode,
            )
        }

        // Q8/D6: leaving a section clears its selection - a hidden multi-select used to survive
        // section switches: the bottom nav reappeared and back exited the library while bulk
        // actions were still armed in the other section. Keyed on the SETTLED page so an
        // aborted swipe clears nothing.
        val settledSection = if (isAurora) {
            sectionAtPage(auroraPagerState.settledPage.coerceAtMost(auroraPageCount - 1))
        } else {
            null
        }
        var previousSettledSection by remember { mutableStateOf(settledSection) }
        LaunchedEffect(settledSection) {
            val previous = previousSettledSection
            previousSettledSection = settledSection
            if (previous == null || previous == settledSection) return@LaunchedEffect
            when (previous) {
                Section.Anime -> if (screenModel.state.value.selectionMode) screenModel.clearSelection()
                Section.Manga -> if (mangaScreenModel.state.value.selectionMode) mangaScreenModel.clearSelection()
                Section.Novel -> {
                    val novelModel = novelScreenModel
                    if (novelModel != null && novelModel.state.value.selectionMode) novelModel.clearSelection()
                }
            }
        }

        // Q10: back acts on the CURRENT section only. The old fallback branches cleared other
        // sections' invisible searches, eating a back press with no visible effect; the C1
        // route-intent makes cross-section invisible queries unreachable anyway.
        val currentSectionHasSearch = when (currentSection) {
            Section.Anime -> hasAnimeSearchQuery
            Section.Manga -> hasMangaSearchQuery
            Section.Novel -> hasNovelSearchQuery
            null -> false
        }
        BackHandler(enabled = currentSelectionMode || currentSectionHasSearch) {
            when {
                currentSelectionMode -> {
                    when (currentSection) {
                        Section.Anime -> screenModel.clearSelection()
                        Section.Manga -> mangaScreenModel.clearSelection()
                        Section.Novel -> novelScreenModel?.clearSelection()
                        null -> Unit
                    }
                }
                else -> {
                    when (currentSection) {
                        Section.Anime -> screenModel.search(null)
                        Section.Manga -> mangaScreenModel.search(null)
                        Section.Novel -> novelScreenModel?.search(null)
                        null -> Unit
                    }
                }
            }
        }

        // H19-S1: keyed on the CURRENT section's dialog only - anime/manga dialogs used to
        // re-run this effect (re-posting showBottomNav) while another section was visible.
        val currentSectionDialog: Any? by derivedStateOf {
            when (currentSection) {
                Section.Anime -> state.dialog
                Section.Manga -> mangaState.dialog
                Section.Novel -> novelState.dialog
                null -> null
            }
        }
        LaunchedEffect(currentSelectionMode, currentSectionDialog, currentSection, isAurora) {
            HomeScreen.showBottomNav(!currentSelectionMode)
        }

        LaunchedEffect(isLoading) {
            if (!isLoading) {
                (context as? MainActivity)?.ready = true
            }
        }

        // C7: read the routing inputs through rememberUpdatedState - the LaunchedEffect(Unit)
        // closure would otherwise capture first-composition values (stale section indices).
        val currentIsAurora by rememberUpdatedState(isAurora)
        val currentSectionTabs by rememberUpdatedState(sectionTabs)
        val currentAuroraPageCount by rememberUpdatedState(auroraPageCount)
        LaunchedEffect(Unit) {
            routeIntent.collect { intent ->
                intent ?: return@collect
                // Stale emission: superseded while an earlier apply was in flight - the newer
                // value gets its own emission.
                if (routeIntent.value !== intent) return@collect
                applyThenConsume(routeIntent, intent) { applied ->
                    val targetSection = applied.section
                    if (targetSection != null && currentIsAurora) {
                        val targetPage = currentSectionTabs.indexOfFirst { it.first == targetSection }
                        if (targetPage in 0 until currentAuroraPageCount) {
                            if (auroraPagerState.currentPage != targetPage) {
                                auroraPagerState.scrollToPage(targetPage)
                            }
                            // Persist the routed section immediately: in the SHORTCUT_MANGA flow
                            // the library is covered by the MangaScreen push right after routing
                            // and the composition can die before the settled-page effect (H18)
                            // runs - the restore path reads lastAuroraSection.
                            lastAuroraSection = targetSection
                            userProfilePreferences.libraryLastSection()
                                .set(targetSection.name.lowercase(Locale.ROOT))
                        }
                    }

                    val query = applied.query
                    if (query != null) {
                        when (targetSection) {
                            Section.Anime -> screenModel.search(query)
                            Section.Manga -> mangaScreenModel.search(query)
                            Section.Novel -> novelScreenModel?.search(query)
                            null -> Unit
                        }
                    }

                    if (applied.openSettings) {
                        // C4: reselect used to always open the ANIME settings sheet even while a
                        // Manga/Novel section was visible; resolve the section actually on screen.
                        val visibleSection = if (currentIsAurora) {
                            resolveAuroraLibrarySection(
                                currentSectionTabs.map { it.first },
                                auroraPagerState.settledPage,
                            )
                        } else {
                            Section.Anime
                        }
                        when (visibleSection) {
                            Section.Anime -> screenModel.showSettingsDialog()
                            Section.Manga -> mangaScreenModel.showSettingsDialog()
                            Section.Novel -> novelScreenModel?.showSettingsDialog()
                            null -> screenModel.showSettingsDialog()
                        }
                    }
                }
            }
        }
    }

    /**
     * One-shot routing intent (C1/C5/C6): section switch + search query + settings request,
     * applied atomically by the collector in [Content]. Replaces the rendezvous/buffered channel
     * zoo whose sends were silently lost when the tab was not composed (rendezvous with no
     * receiver), raced each other (section and query traveled separate channels), or applied
     * twice (pendingNovelSearchQuery + direct search). The StateFlow keeps at most one pending
     * intent (last wins); the collector applies it first and only then consumes it
     * ([applyThenConsume]) so an intent can not be swallowed by a composition killed mid-apply.
     */
    private data class LibraryRouteIntent(
        val section: Section? = null,
        val query: String? = null,
        val openSettings: Boolean = false,
    )

    private val routeIntent = MutableStateFlow<LibraryRouteIntent?>(null)

    // For invoking search from other screens
    suspend fun search(query: String) {
        routeIntent.value = LibraryRouteIntent(section = Section.Anime, query = query)
    }

    suspend fun searchManga(query: String) {
        routeIntent.value = LibraryRouteIntent(section = Section.Manga, query = query)
    }

    suspend fun searchNovel(query: String) {
        routeIntent.value = LibraryRouteIntent(section = Section.Novel, query = query)
    }

    suspend fun requestSection(section: Section) {
        routeIntent.value = LibraryRouteIntent(section = section)
    }

    /**
     * Variante síncrona de [requestSection] para la píldora Anime/Manga:
     * la intención de ruta debe quedar fijada ANTES de cambiar de pestaña
     * (en el mismo turno del clic), porque la biblioteca se compone
     * inmediatamente y su restauración lee [routeIntent] para arrancar en
     * la sección pedida. La versión suspendida iba dentro de un launch y
     * podía aterrizar después de la composición: el pager arrancaba en la
     * última sección y luego saltaba (el "jug" de la píldora).
     */
    fun requestSectionNow(section: Section) {
        routeIntent.value = LibraryRouteIntent(section = section)
    }

    suspend fun showNovelSection() = requestSection(Section.Novel)
    suspend fun showMangaSection() = requestSection(Section.Manga)

    // For opening settings sheet in LibraryController (onReselect)
    private suspend fun requestOpenSettingsSheet() {
        routeIntent.value = LibraryRouteIntent(openSettings = true)
    }
}

/**
 * Apply-then-consume for the one-shot AnimeLibraryTab.LibraryRouteIntent (fix for the lost
 * "switch to the Manga section" route in the SHORTCUT_MANGA flow: back from the manga page
 * landed on the stale Anime section because the intent was already consumed). The previous
 * consume-first CAS let a composition killed mid-apply (the push covers the library in the
 * same turn) swallow the intent permanently. Cancelling [apply] mid-flight leaves the intent
 * pending for the next composition; an intent superseded during the apply survives because the
 * CAS expects exactly the applied instance. Re-applying after a cancelled partial apply is
 * idempotent (same page scroll, same query, same settings sheet). Contract pinned by
 * LibraryRouteIntentConsumptionTest.
 */
internal suspend fun <T> applyThenConsume(
    pendingIntents: MutableStateFlow<T?>,
    intent: T,
    apply: suspend (T) -> Unit,
) {
    apply(intent)
    pendingIntents.compareAndSet(intent, null)
}

// H19-S2: holder for the D7 single-flight continue guard - shared by all three section
// lambdas and the classic branch; plain field, no composition subscription.
private class ContinueActionGuard {
    var inFlight = false
}

// H19-S2: snapshot-state holder for the novel batch/translated picker dialogs - writes from
// section lambdas and reads inside NovelPickerDialogs stay scoped to their own readers
// instead of invalidating the whole library Content scope.
private class NovelPickerDialogState {
    var showBatchDownload by mutableStateOf(false)
    var showBatchChapterPicker by mutableStateOf(false)
    var batchPickerChapters by mutableStateOf<List<DomainNovelChapter>>(emptyList())
    var showTranslatedDownload by mutableStateOf(false)
    var showTranslatedChapterPicker by mutableStateOf(false)
    var translatedPickerFormat by mutableStateOf(NovelTranslatedDownloadFormat.TXT)
    var translatedPickerChapters by mutableStateOf<List<DomainNovelChapter>>(emptyList())
}

@Composable
private fun NovelPickerDialogs(
    novelScreenModel: NovelLibraryScreenModel,
    dialogs: NovelPickerDialogState,
    snackbarHostState: SnackbarHostState,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (dialogs.showBatchDownload) {
        NovelBatchDownloadDialog(
            onDismissRequest = { dialogs.showBatchDownload = false },
            onSelectChapters = {
                scope.launch {
                    val candidates = novelScreenModel.getSingleSelectionDownloadCandidates(
                        onlyNotDownloaded = true,
                    )
                    if (candidates.isEmpty()) {
                        snackbarHostState.showSnackbar(
                            message = context.stringResource(AYMR.strings.novel_download_no_available),
                            duration = SnackbarDuration.Short,
                        )
                        return@launch
                    }
                    dialogs.batchPickerChapters = candidates
                    dialogs.showBatchDownload = false
                    dialogs.showBatchChapterPicker = true
                }
            },
            onActionSelected = { action, amount ->
                scope.launch {
                    val added = novelScreenModel.runDownloadActionSelection(action, amount)
                    val message = if (added > 0) {
                        context.stringResource(AYMR.strings.novel_download_queue_started_count, added)
                    } else {
                        context.stringResource(AYMR.strings.novel_download_no_available)
                    }
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short,
                    )
                }
                dialogs.showBatchDownload = false
            },
        )
    }

    if (dialogs.showBatchChapterPicker) {
        NovelDownloadChapterPickerDialog(
            title = context.stringResource(AYMR.strings.novel_download_select_chapters_title),
            chapters = dialogs.batchPickerChapters,
            onDismissRequest = { dialogs.showBatchChapterPicker = false },
            onConfirm = { chapterIds ->
                scope.launch {
                    val added = novelScreenModel.runDownloadForSingleSelectionChapterIds(chapterIds)
                    val message = if (added > 0) {
                        context.stringResource(AYMR.strings.novel_download_queue_started_count, added)
                    } else {
                        context.stringResource(AYMR.strings.novel_download_no_available)
                    }
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short,
                    )
                }
                dialogs.showBatchChapterPicker = false
            },
        )
    }

    if (dialogs.showTranslatedDownload) {
        NovelTranslatedDownloadDialog(
            onDismissRequest = { dialogs.showTranslatedDownload = false },
            onSelectChapters = { format ->
                scope.launch {
                    dialogs.translatedPickerFormat = format
                    val candidates = novelScreenModel.getSingleSelectionTranslatedCandidates(
                        format = format,
                        onlyNotDownloaded = true,
                    )
                    if (candidates.isEmpty()) {
                        snackbarHostState.showSnackbar(
                            message = context.stringResource(AYMR.strings.novel_translated_download_no_available),
                            duration = SnackbarDuration.Short,
                        )
                        return@launch
                    }
                    dialogs.translatedPickerChapters = candidates
                    dialogs.showTranslatedDownload = false
                    dialogs.showTranslatedChapterPicker = true
                }
            },
            onActionSelected = { action, amount, format ->
                scope.launch {
                    val added = novelScreenModel.runTranslatedDownloadActionSelection(
                        action = action,
                        amount = amount,
                        format = format,
                    )
                    val message = if (added > 0) {
                        context.stringResource(AYMR.strings.novel_download_queue_started_count, added)
                    } else {
                        context.stringResource(AYMR.strings.novel_translated_download_no_available)
                    }
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short,
                    )
                }
                dialogs.showTranslatedDownload = false
            },
        )
    }

    if (dialogs.showTranslatedChapterPicker) {
        NovelDownloadChapterPickerDialog(
            title = context.stringResource(AYMR.strings.novel_translated_download_select_title),
            chapters = dialogs.translatedPickerChapters,
            onDismissRequest = { dialogs.showTranslatedChapterPicker = false },
            onConfirm = { chapterIds ->
                scope.launch {
                    val added = novelScreenModel.runTranslatedDownloadForSingleSelectionChapterIds(
                        chapterIds = chapterIds,
                        format = dialogs.translatedPickerFormat,
                    )
                    val message = if (added > 0) {
                        context.stringResource(AYMR.strings.novel_download_queue_started_count, added)
                    } else {
                        context.stringResource(AYMR.strings.novel_translated_download_no_available)
                    }
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short,
                    )
                }
                dialogs.showTranslatedChapterPicker = false
            },
        )
    }
}

@Composable
private fun AuroraLibraryPinnedHeader(
    title: String,
    // Índice de la sección Novela en el pager (-1 si no está habilitada).
    // El selector superior Anime/Manga/Novela se eliminó: el cambio
    // Anime/Manga vive solo en la píldora de la barra inferior Aurora y
    // Novela queda accesible desde el menú ⋮ de esta cabecera.
    novelSectionIndex: Int,
    selectedSectionIndex: Int,
    onSectionSelected: (Int) -> Unit,
    searchQuery: String?,
    onSearchQueryChange: (String?) -> Unit,
    onFilterClick: () -> Unit,
    topChromeVisible: Boolean,
    onRefreshCurrent: () -> Unit,
    onRefreshGlobal: () -> Unit,
    onOpenRandomEntry: () -> Unit,
    onImportEpub: (() -> Unit)?,
    onImportFolder: (() -> Unit)?,
) {
    val colors = AuroraTheme.colors
    val appHaptics = LocalAppHaptics.current
    // "Más" ya no está en la barra inferior Aurora: vive en este menú ⋮.
    val tabNavigator = LocalTabNavigator.current
    var isSearchExpanded by remember(selectedSectionIndex) { mutableStateOf(searchQuery != null) }
    var previousSearchQuery by remember(selectedSectionIndex) { mutableStateOf(searchQuery) }
    val isSearchActive = shouldShowAuroraSearchField(
        isSearchExpanded = isSearchExpanded,
        searchQuery = searchQuery,
    )
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(searchQuery, selectedSectionIndex) {
        when {
            previousSearchQuery == null && searchQuery != null -> isSearchExpanded = true
            previousSearchQuery != null && searchQuery == null -> isSearchExpanded = false
        }
        previousSearchQuery = searchQuery
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        AnimatedVisibility(
            visible = topChromeVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isSearchActive) {
                        TextField(
                            value = searchQuery.orEmpty(),
                            onValueChange = { onSearchQueryChange(it.ifBlank { null }) },
                            placeholder = {
                                Text(
                                    text = stringResource(MR.strings.action_search),
                                    color = colors.textSecondary,
                                )
                            },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        appHaptics.tap()
                                        isSearchExpanded = false
                                        onSearchQueryChange(null)
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = null,
                                        tint = colors.textSecondary,
                                    )
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = colors.cardBackground,
                                unfocusedContainerColor = colors.cardBackground,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .showSoftKeyboard(true),
                        )
                    } else {
                        Text(
                            text = title,
                            color = colors.textPrimary,
                            fontSize = 22.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        )

                        val homeHazeState = eu.kanade.tachiyomi.ui.home.LocalHomeHazeState.current
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            eu.kanade.presentation.more.settings.AuroraTopBarIconButton(
                                onClick = {
                                    isSearchExpanded = true
                                },
                                icon = Icons.Filled.Search,
                                contentDescription = stringResource(MR.strings.action_search),
                                hazeState = homeHazeState,
                            )
                            eu.kanade.presentation.more.settings.AuroraTopBarIconButton(
                                onClick = onFilterClick,
                                icon = Icons.Filled.FilterList,
                                contentDescription = null,
                                hazeState = homeHazeState,
                            )
                            androidx.compose.foundation.layout.Box {
                                eu.kanade.presentation.more.settings.AuroraTopBarIconButton(
                                    onClick = {
                                        showMenu = true
                                    },
                                    icon = Icons.Filled.MoreVert,
                                    contentDescription = null,
                                    hazeState = homeHazeState,
                                )
                                AuroraEntryDropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                ) {
                                    auroraLibraryPinnedHeaderMenuItems(
                                        includeImportEpub = onImportEpub != null,
                                        includeImportFolder = onImportFolder != null,
                                        includeNovelSection = novelSectionIndex >= 0,
                                    ).forEach { item ->
                                        AuroraEntryDropdownMenuItem(
                                            text = when (item) {
                                                AuroraLibraryPinnedHeaderMenuItem.RefreshCurrent ->
                                                    stringResource(MR.strings.action_update_library)
                                                AuroraLibraryPinnedHeaderMenuItem.RefreshGlobal ->
                                                    stringResource(MR.strings.pref_category_library_update)
                                                AuroraLibraryPinnedHeaderMenuItem.OpenRandomEntry ->
                                                    stringResource(MR.strings.action_open_random_manga)
                                                AuroraLibraryPinnedHeaderMenuItem.ImportEpub ->
                                                    stringResource(AYMR.strings.novel_library_import_epub)
                                                AuroraLibraryPinnedHeaderMenuItem.ImportFolder ->
                                                    stringResource(AYMR.strings.novel_library_import_folder)
                                                AuroraLibraryPinnedHeaderMenuItem.OpenNovelSection ->
                                                    stringResource(AYMR.strings.label_novel)
                                                AuroraLibraryPinnedHeaderMenuItem.OpenMore ->
                                                    stringResource(MR.strings.label_more)
                                            },
                                            leadingIcon = when (item) {
                                                AuroraLibraryPinnedHeaderMenuItem.RefreshCurrent,
                                                AuroraLibraryPinnedHeaderMenuItem.RefreshGlobal,
                                                -> Icons.Filled.Refresh
                                                AuroraLibraryPinnedHeaderMenuItem.OpenRandomEntry -> {
                                                    Icons.Filled.Shuffle
                                                }
                                                AuroraLibraryPinnedHeaderMenuItem.ImportEpub -> {
                                                    Icons.Filled.Add
                                                }
                                                AuroraLibraryPinnedHeaderMenuItem.ImportFolder -> {
                                                    Icons.Filled.Add
                                                }
                                                AuroraLibraryPinnedHeaderMenuItem.OpenNovelSection -> {
                                                    Icons.Filled.MenuBook
                                                }
                                                AuroraLibraryPinnedHeaderMenuItem.OpenMore -> {
                                                    Icons.Filled.MoreHoriz
                                                }
                                            },
                                            onClick = {
                                                when (item) {
                                                    AuroraLibraryPinnedHeaderMenuItem.RefreshCurrent -> {
                                                        onRefreshCurrent()
                                                    }
                                                    AuroraLibraryPinnedHeaderMenuItem.RefreshGlobal -> {
                                                        onRefreshGlobal()
                                                    }
                                                    AuroraLibraryPinnedHeaderMenuItem.OpenRandomEntry -> {
                                                        onOpenRandomEntry()
                                                    }
                                                    AuroraLibraryPinnedHeaderMenuItem.ImportEpub -> {
                                                        onImportEpub?.invoke()
                                                    }
                                                    AuroraLibraryPinnedHeaderMenuItem.ImportFolder -> {
                                                        onImportFolder?.invoke()
                                                    }
                                                    AuroraLibraryPinnedHeaderMenuItem.OpenNovelSection -> {
                                                        if (novelSectionIndex >= 0) {
                                                            onSectionSelected(novelSectionIndex)
                                                        }
                                                    }
                                                    AuroraLibraryPinnedHeaderMenuItem.OpenMore -> {
                                                        tabNavigator.current = MoreTab
                                                    }
                                                }
                                                showMenu = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // El selector superior de secciones (cápsulas Anime/Manga/Novela)
                // se eliminó a propósito: el cambio Anime/Manga vive solo en la
                // píldora de la barra inferior Aurora. Novela sigue accesible
                // desde el menú ⋮ de esta cabecera (OpenNovelSection).
                // v7.9.13: las píldoras de categoría también salieron de aquí:
                // son UNA sola barra por sección, por encima del paginador
                // de categorías (ver animeTab/mangaTab/novelTab).
            }
        }
    }
}

internal enum class AuroraLibraryPinnedHeaderMenuItem {
    RefreshCurrent,
    RefreshGlobal,
    OpenRandomEntry,
    ImportEpub,
    ImportFolder,
    // Sin selector superior, esta es la vía para llegar a Novelas.
    OpenNovelSection,
    // "Más" ya no está en la barra inferior Aurora: vive en este menú ⋮.
    OpenMore,
}

internal fun auroraLibraryPinnedHeaderMenuItems(
    includeImportEpub: Boolean,
    includeImportFolder: Boolean,
    includeNovelSection: Boolean,
): List<AuroraLibraryPinnedHeaderMenuItem> {
    return buildList {
        add(AuroraLibraryPinnedHeaderMenuItem.RefreshCurrent)
        add(AuroraLibraryPinnedHeaderMenuItem.RefreshGlobal)
        add(AuroraLibraryPinnedHeaderMenuItem.OpenRandomEntry)
        if (includeNovelSection) {
            add(AuroraLibraryPinnedHeaderMenuItem.OpenNovelSection)
        }
        if (includeImportEpub) {
            add(AuroraLibraryPinnedHeaderMenuItem.ImportEpub)
        }
        if (includeImportFolder) {
            add(AuroraLibraryPinnedHeaderMenuItem.ImportFolder)
        }
        add(AuroraLibraryPinnedHeaderMenuItem.OpenMore)
    }
}

/** Import book is a local-novel action; never expose it on anime/manga library sections. */
internal fun shouldShowLibraryBookImport(section: AnimeLibraryTab.Section?): Boolean {
    return section == AnimeLibraryTab.Section.Novel
}

/**
 * v7.9.17 — medida de una píldora de categoría para la cápsula de
 * selección: posición y tamaño de CONTENIDO, relativos a la fila
 * (positionInParent). NO se mueven con el desplazamiento de la fila:
 * son invariantes al scroll, así que quien las compare contra el
 * ancho visible o calcule desplazamientos debe restar antes
 * scrollState.value (ver el revelado y el seguimiento en vivo). El id
 * es lo que impide leer medidas de otra sección: la fila es
 * compartida por Anime, Manga y Novela y los índices se reutilizan,
 * así que sin el id la cápsula leería posiciones de la sección
 * anterior.
 */
private data class AuroraTabMeasurement(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val categoryId: Long,
)

@Composable
private fun AuroraLibraryCategoryTabs(
    categories: List<Category>,
    selectedIndex: Int,
    onCategorySelected: (Int) -> Unit,
    onCategoryLongSelected: ((Int) -> Unit)? = null,
    getCountForCategory: (Category) -> Int?,
    formatCountForCategory: (Int) -> String,
    // v7.9.15: fracción de desplazamiento EN VIVO del paginador de
    // categorías (currentPageOffsetFraction, ±0.5). La cápsula la lee
    // para seguir al dedo mientras se desliza, no solo cuando la
    // página se asienta (eso era lo que fallaba en la 7.9.14). Se pasa
    // como lambda para que SOLO esta fila se suscriba a los cambios
    // del paginador: leer la fracción en el llamador recompondría
    // toda la sección a cada fotograma del deslizamiento.
    pageOffsetFractionProvider: () -> Float = { 0f },
) {
    val colors = AuroraTheme.colors
    val appHaptics = LocalAppHaptics.current
    val coercedSelected = coerceAuroraLibraryCategoryIndex(selectedIndex, categories.size)
    // v7.9.14: las píldoras de categoría llevan el MISMO radio que las
    // tarjetas de la biblioteca (4.dp, ligeramente redondeadas), no la
    // forma de cápsula totalmente redondeada de antes. Aplica a la barra,
    // a cada píldora y a la cápsula de selección (ver drawBehind abajo).
    val isLightTheme = !colors.isDark && !colors.isEInk
    // v7.9.64: con el modo Flotante activo, la barra de categorías lleva la
    // misma paleta que la cápsula inferior: píldora elegida blanca y
    // textos tinta/gris. v7.9.68 (boceto A aprobado): sin marco exterior,
    // solo la píldora blanca totalmente redonda donde estás, como la
    // barra de navegación.
    val floatingPalette = rememberFloatingNavPaletteActive() &&
        colors.isDark && colors.eInkProfile == EInkProfile.OFF
    val rowShape = RoundedCornerShape(4.dp)
    val tabShape = if (floatingPalette) {
        androidx.compose.foundation.shape.CircleShape
    } else {
        RoundedCornerShape(4.dp)
    }
    val defaultRowContainerColor =
        remember(colors) { resolveAuroraLibraryCategoryTabRowContainerColor(colors) }
    val defaultSelectedTabBrush =
        remember(colors) { resolveAuroraLibraryCategorySelectedTabBrush(colors) }
    val defaultSelectedTabBorderColor =
        remember(colors) { resolveAuroraTabSelectionBorderColor(colors) }
    val rowContainerColor = if (floatingPalette) {
        Color.Transparent
    } else {
        defaultRowContainerColor
    }
    val selectedTabBrush = if (floatingPalette) {
        Brush.linearGradient(
            colors = listOf(FloatingNavPalette.Pill, FloatingNavPalette.Pill),
        )
    } else {
        defaultSelectedTabBrush
    }
    val selectedTabBorderColor = if (floatingPalette) {
        FloatingNavPalette.Pill
    } else {
        defaultSelectedTabBorderColor
    }
    val menuBorderBrush = remember(colors) { auroraMenuRimLightBrush(colors) }

    val scrollState = rememberScrollState()
    var containerWidthPx by remember { mutableIntStateOf(0) }

    // NOT keyed on `categories`: this row is shared by every library section, and the maps are
    // re-measured in the same layout pass that composes the new section's tabs. Keying them on the
    // list re-created them empty on every section switch, so the indicator targets fell back to
    // 0f and the pill visibly collapsed into the left corner before flying back out.
    //
    // v7.9.16: cada medida guarda el id de su categoría y solo vale para
    // esa categoría (ver AuroraTabMeasurement): al cambiar de sección los
    // índices se reutilizan para otras categorías, y leer la medida vieja
    // dibujaba la cápsula en la posición de otra píldora — la barra
    // "detectaba solo dos y se olvidaba de la del medio". Una medida con
    // otro id se trata como ausente (respaldo lastGood / cápsula nula).
    val animTabMeasurements = remember { mutableStateMapOf<Int, AuroraTabMeasurement>() }
    fun measurementFor(index: Int): AuroraTabMeasurement? {
        val measurement = animTabMeasurements[index] ?: return null
        return if (measurement.categoryId == categories.getOrNull(index)?.id) measurement else null
    }

    // v7.9.17: separación entre las píldoras (Arrangement.spacedBy) y
    // el padding lateral de la fila: ambos 6.dp. Sirven para estimar
    // la posición de una píldora sin medida (abajo) y para que el
    // revelado la deje a 6.dp del borde, no pegada a él.
    val tabSpacingPx = with(LocalDensity.current) { 6.dp.toPx() }

    // v7.9.17: respaldo ROBUSTO cuando la píldora seleccionada no tiene
    // medida válida. El respaldo de la 7.9.14 (lastGood) guardaba la
    // posición de la píldora ANTERIOR sin recordar de cuál era: si la
    // medida de la nueva selección no llegaba, la cápsula se quedaba
    // congelada para siempre en la píldora vieja (en el vídeo, en
    // "Yaoi Terminados" mientras la cuadrícula pasaba por un montón de
    // categorías). Ahora la posición se estima desde la medida válida
    // más cercana, con el ancho medio de las píldoras medidas; lastGood
    // solo vale para la píldora de la que salió (mismo índice), nunca
    // para otra.
    val validMeasuredWidths = (0 until categories.size)
        .mapNotNull { measurementFor(it)?.width }
        .filter { it > 0f }
    val avgTabWidth = if (validMeasuredWidths.isNotEmpty()) {
        validMeasuredWidths.average().toFloat()
    } else {
        0f
    }
    fun estimatedMeasurement(index: Int): AuroraTabMeasurement? {
        measurementFor(index)?.let { return it }
        if (avgTabWidth <= 0f) return null
        val categoryId = categories.getOrNull(index)?.id ?: return null
        // Medida válida más cercana a la izquierda.
        var j = index - 1
        while (j >= 0) {
            val neighbor = measurementFor(j)
            if (neighbor != null) {
                val left = neighbor.left + neighbor.width +
                    (index - j) * tabSpacingPx +
                    (index - j - 1) * avgTabWidth
                return AuroraTabMeasurement(
                    left = left,
                    top = neighbor.top,
                    width = avgTabWidth,
                    height = neighbor.height,
                    categoryId = categoryId,
                )
            }
            j--
        }
        // Si no hay nada a la izquierda, desde la derecha.
        j = index + 1
        while (j < categories.size) {
            val neighbor = measurementFor(j)
            if (neighbor != null) {
                val left = neighbor.left - (j - index) * (avgTabWidth + tabSpacingPx)
                return AuroraTabMeasurement(
                    left = left,
                    top = neighbor.top,
                    width = avgTabWidth,
                    height = neighbor.height,
                    categoryId = categoryId,
                )
            }
            j++
        }
        return null
    }
    // La medida que usa la cápsula: la real si existe, la estimada si
    // no. La estimación nunca se guarda en lastGood (no es real).
    fun measurementOrEstimate(index: Int): AuroraTabMeasurement? =
        measurementFor(index) ?: estimatedMeasurement(index)

    val realMeasurement = measurementFor(coercedSelected)
    val activeMeasurement = realMeasurement ?: estimatedMeasurement(coercedSelected)
    val activeWidth = activeMeasurement?.width ?: 0f
    val activeHeight = activeMeasurement?.height ?: 0f
    val activeX = activeMeasurement?.left ?: 0f
    val activeY = activeMeasurement?.top ?: 0f
    // v7.9.14: la cápsula no debe desaparecer nunca por una medición
    // momentáneamente ausente (al cambiar rápido de categoría, la píldora
    // seleccionada puede no tener medida en ese fotograma y la cápsula
    // colapsaba a ancho 0 y no volvía). Se guarda la última medición
    // buena y se usa como respaldo mientras la actual sea 0.
    // v7.9.17: lastGood solo vale para SU píldora (mismo índice): si
    // la selección cambió y no hay medida, usar la posición vieja es
    // congelar la cápsula en otra píldora. En ese caso manda la
    // estimación de arriba, y si tampoco hay estimación, la cápsula se
    // esconde (no se dibuja en un sitio que no es el suyo).
    var lastGoodWidth by remember { mutableFloatStateOf(0f) }
    var lastGoodHeight by remember { mutableFloatStateOf(0f) }
    var lastGoodX by remember { mutableFloatStateOf(0f) }
    var lastGoodY by remember { mutableFloatStateOf(0f) }
    var lastGoodIndex by remember { mutableIntStateOf(-1) }
    SideEffect {
        if (realMeasurement != null && realMeasurement.width > 0f && realMeasurement.height > 0f) {
            lastGoodWidth = realMeasurement.width
            lastGoodHeight = realMeasurement.height
            lastGoodX = realMeasurement.left
            lastGoodY = realMeasurement.top
            lastGoodIndex = coercedSelected
        }
    }
    val effWidth = if (activeWidth > 0f) activeWidth
        else if (lastGoodIndex == coercedSelected) lastGoodWidth else 0f
    val effHeight = if (activeHeight > 0f) activeHeight
        else if (lastGoodIndex == coercedSelected) lastGoodHeight else 0f
    val effX = if (activeWidth > 0f) activeX
        else if (lastGoodIndex == coercedSelected) lastGoodX else 0f
    val effY = if (activeHeight > 0f) activeY
        else if (lastGoodIndex == coercedSelected) lastGoodY else 0f
    // Only meaningful once the selected tab has been laid out at least once; before that the
    // targets above are all 0f and drawing would animate the pill into the row origin.
    val selectionMeasured = effWidth > 0f && effHeight > 0f

    // v7.9.15: seguimiento EN VIVO de la cápsula. La posición continua
    // es currentPage + currentPageOffsetFraction: un flotante que va de
    // 5.0 a 6.0 al deslizar de la 5 a la 6 sin saltos (la fracción va en
    // ±0.5 y currentPage cambia justo a la mitad, así que la suma es
    // continua — verificado en el fuente de PagerState de Compose
    // foundation 1.12.1: currentPage es "la página más cercana a la
    // posición de ajuste" y cambia mientras el paginador se desliza,
    // no solo al asentarse; la fracción "se invierte cuando cambia la
    // página actual"). La cápsula interpola su izquierda y su derecha
    // entre las píldoras de los dos índices que rodean esa posición,
    // así se desliza pegada al dedo mientras el usuario desliza, y
    // pasa por la píldora del medio al cruzar varias páginas (la
    // posición continua no salta ninguna). Si alguna de las dos
    // píldoras aún no tiene medida válida, se estima desde la medida
    // válida más cercana (v7.9.17); solo si no hay ninguna medida
    // válida se cae a la cápsula animada de siempre (liveCapsule = null).
    val liveOffset = pageOffsetFractionProvider()
    val livePage = (coercedSelected + liveOffset)
        .coerceIn(0f, (categories.size - 1).coerceAtLeast(0).toFloat())
    val liveFromIndex = livePage.toInt().coerceIn(0, (categories.size - 1).coerceAtLeast(0))
    val liveToIndex = (liveFromIndex + 1).coerceAtMost((categories.size - 1).coerceAtLeast(0))
    val liveT = (livePage - liveFromIndex).coerceIn(0f, 1f)
    val liveFrom = measurementOrEstimate(liveFromIndex)
    val liveTo = measurementOrEstimate(liveToIndex)
    val liveCapsule: Pair<Float, Float>? =
        if (liveFrom != null && liveTo != null &&
            liveFrom.width > 0f && liveTo.width > 0f
        ) {
            val fromRight = liveFrom.left + liveFrom.width
            val toRight = liveTo.left + liveTo.width
            (liveFrom.left + (liveTo.left - liveFrom.left) * liveT) to
                (fromRight + (toRight - fromRight) * liveT)
        } else {
            null
        }
    val isLiveTracking = liveOffset != 0f && liveCapsule != null

    val activeLeft = effX
    val activeRight = effX + effWidth

    // Asymmetric spring stretch (variant A): sticky leading/trailing for whole travel.
    val (leftSpring, rightSpring) = rememberAsymmetricTabEdgeSprings(coercedSelected)
    val bodySpring = remember {
        auroraTabEdgeSpring(AURORA_TAB_LEADING_STIFFNESS)
    }

    val animatedLeft by animateFloatAsState(
        // v7.9.16: mientras se desliza, el muelle persigue la posición
        // EN VIVO de la cápsula, no la píldora asentada. Antes el muelle
        // seguía apuntando a la píldora vieja durante todo el gesto (con
        // los muelles asimétricos 250/500 tarda ~300 ms en llegar), así
        // que al soltar, el dibujo pasaba de la cápsula en vivo al valor
        // rezagado del muelle: la cápsula SALTABA HACIA ATRÁS, hacia la
        // píldora anterior, y luego volvía con el muelle — en el teléfono
        // "para retroceder falla", y al pasar rápido por varias páginas
        // el salto hacía que la píldora del medio no se viera. Con el
        // objetivo en vivo, al asentarse el muelle ya está en la posición
        // de la cápsula y el cambio es sin salto. Mientras se desliza se
        // sigue dibujando la cápsula en vivo directamente (abajo), así
        // que el muelle no retrasa nada: solo se mantiene pegado.
        targetValue = if (isLiveTracking && liveCapsule != null) liveCapsule.first else activeLeft,
        animationSpec = leftSpring,
        label = "tabLeft",
    )
    val animatedRight by animateFloatAsState(
        targetValue = if (isLiveTracking && liveCapsule != null) liveCapsule.second else activeRight,
        animationSpec = rightSpring,
        label = "tabRight",
    )
    val animatedHeight by animateFloatAsState(
        targetValue = effHeight,
        animationSpec = bodySpring,
        label = "tabHeight",
    )
    val animatedY by animateFloatAsState(
        targetValue = effY,
        animationSpec = bodySpring,
        label = "tabY",
    )

    // v7.9.15: durante el deslizamiento, la cápsula se dibuja DIRECTO
    // en la posición interpolada (sin pasar por el muelle: el muelle
    // la dejaría atrás del dedo). Al asentarse (offset 0) vuelve la
    // animación con muelle de siempre, que ya está en la posición de
    // la cápsula (v7.9.16: el muelle persigue la posición en vivo
    // durante el gesto, ver arriba) y termina el recorrido sin salto.
    val drawLeft = if (isLiveTracking && liveCapsule != null) liveCapsule.first else animatedLeft
    val drawRight = if (isLiveTracking && liveCapsule != null) liveCapsule.second else animatedRight

    // Scroll only to reveal: the row stays put and only the selection capsule slides
    // (TabLayout-style). The row moves just enough to bring the selected pill into
    // view, and only when it is not fully visible already.
    // Keys: selection change, categories change, or container laid out (first time / resize).
    LaunchedEffect(coercedSelected, categories.size, containerWidthPx) {
        if (containerWidthPx <= 0) return@LaunchedEffect

        // Let one frame pass so the pill measurements reflect the new selection
        // (the selected pill is SemiBold, slightly wider than Medium).
        withFrameNanos { }

        // v7.9.14: esperar a que la selección se asiente antes de mover
        // la fila. Al deslizar rápido por varias categorías la selección
        // cambia cada ~100 ms: sin esta espera, cada cambio reiniciaba el
        // efecto y cancelaba el animateScrollTo a mitad de camino, así que
        // la fila saltaba y terminaba en un desplazamiento arbitrario (la
        // cápsula, que sigue al paginador en vivo, quedaba en la píldora
        // equivocada o fuera de la vista). Con la espera, durante el
        // deslizamiento la fila NO se mueve y solo la cápsula se desliza;
        // al asentarse la selección, la fila hace UN solo desplazamiento
        // mínimo y suave para revelar la píldora. La espera también deja
        // que el layout se asiente, así las medidas leídas abajo son las
        // frescas (ancho SemiBold de la píldora seleccionada).
        delay(150)

        // v7.9.17: las medidas son de CONTENIDO (relativas a la fila,
        // no se mueven con el desplazamiento). Para compararlas con el
        // ancho visible hay que restar el desplazamiento actual de la
        // fila: sin eso, una píldora fuera de vista a la izquierda
        // (con left de contenido pequeño pero >= 0) pasaba el chequeo
        // como "visible" y la fila no se movía nunca — la cápsula
        // quedaba fuera de vista a la izquierda (al volver a "Anime")
        // o congelada (en Manga, con la fila siempre desplazada). Las
        // medidas llevan el tamaño completo de la píldora, incluido su
        // padding lateral de 14dp. Solo valen si son de la categoría
        // actual (v7.9.16: measurementFor comprueba el id); si no hay
        // medida real, vale la estimada (v7.9.17).
        val selectedMeasurement = measurementOrEstimate(coercedSelected) ?: return@LaunchedEffect
        val tabLeft = selectedMeasurement.left
        val tabWidth = selectedMeasurement.width
        if (tabWidth <= 0f) return@LaunchedEffect
        val tabRight = tabLeft + tabWidth
        // Coordenadas de vista: lo que se ve de la píldora dentro de
        // la fila (0 = borde izquierdo visible).
        val viewLeft = tabLeft - scrollState.value.toFloat()
        val viewRight = tabRight - scrollState.value.toFloat()

        // Fully visible already: do not touch the scroll, the row stays fixed.
        if (viewLeft >= 0f && viewRight <= containerWidthPx.toFloat()) return@LaunchedEffect

        // Minimal reveal: shift just enough to bring the pill into view,
        // dejándola a 6.dp del borde (el padding de la fila), no pegada.
        val targetScroll = when {
            viewLeft < 0f -> scrollState.value + viewLeft - tabSpacingPx
            else -> scrollState.value + (viewRight - containerWidthPx.toFloat()) + tabSpacingPx
        }.toInt().coerceAtLeast(0)

        if (scrollState.value != targetScroll) {
            scrollState.animateScrollTo(targetScroll, animationSpec = tween(durationMillis = 350))
        }
    }

    // v7.9.15: la fila sigue a la cápsula EN VIVO. El revelado de
    // arriba solo actúa cuando la selección se asienta (con su espera
    // de 150 ms); durante el deslizamiento, la cápsula puede viajar
    // hacia una píldora fuera de la vista y quedarse invisible. Este
    // efecto corre tras cada composición — la fila se recompone a cada
    // fotograma del deslizamiento, porque lee la fracción en vivo — y
    // desplaza la fila lo mínimo e instantáneo (sin animación, para ir
    // pegada al dedo) para mantener visible la cápsula en movimiento.
    // Cuando no se está deslizando no hace nada (isLiveTracking) y el
    // revelado asentado sigue de red de seguridad.
    SideEffect {
        if (!isLiveTracking) return@SideEffect
        val capsule = liveCapsule ?: return@SideEffect
        if (containerWidthPx <= 0) return@SideEffect
        // v7.9.17: la cápsula viene en coordenadas de CONTENIDO
        // (relativas a la fila). Para saber si está fuera de vista hay
        // que restar el desplazamiento actual: antes se comparaba el
        // left de contenido contra 0 y nunca era < 0, así que la fila
        // jamás seguía a la cápsula hacia la izquierda; y a la derecha
        // se despachaba (right - ancho) sin restar el scroll, pasándose
        // de largo. La cápsula se deja a 6.dp del borde, como en el
        // revelado asentado.
        val (left, right) = capsule
        val viewLeft = left - scrollState.value.toFloat()
        val viewRight = right - scrollState.value.toFloat()
        if (viewLeft < tabSpacingPx) {
            scrollState.dispatchRawDelta(viewLeft - tabSpacingPx)
        } else if (viewRight > containerWidthPx.toFloat() - tabSpacingPx) {
            scrollState.dispatchRawDelta(
                viewRight - containerWidthPx.toFloat() + tabSpacingPx,
            )
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isLightTheme) {
                    Modifier
                        .shadow(
                            elevation = 16.dp,
                            shape = rowShape,
                        )
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.70f),
                                    Color.White.copy(alpha = 0.60f),
                                ),
                            ),
                            shape = rowShape,
                        )
                } else {
                    Modifier
                },
            ),
        shape = rowShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isLightTheme) Color.Transparent else rowContainerColor,
        ),
        border = when {
            floatingPalette -> null
            colors.isDark || colors.isEInk -> BorderStroke(0.75.dp, menuBorderBrush)
            else -> null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { containerWidthPx = it.width }
                .horizontalScroll(scrollState)
                .padding(6.dp)
                .drawBehind {
                    if (selectionMeasured &&
                        drawRight > drawLeft &&
                        animatedHeight > 0f &&
                        colors.eInkProfile != EInkProfile.MONOCHROME
                    ) {
                        // v7.9.15: el ancho mínimo usa el ancho real de
                        // la cápsula dibujada (interpolado en vivo),
                        // no el de la píldora seleccionada.
                        val minWidth = minOf(drawRight - drawLeft, animatedHeight)
                        val drawWidth = (drawRight - drawLeft).coerceAtLeast(minWidth)
                        val drawX = if (drawRight - drawLeft < minWidth) {
                            drawLeft - (minWidth - (drawRight - drawLeft)) / 2f
                        } else {
                            drawLeft
                        }

                        // v7.9.14: la cápsula de selección usa el mismo
                        // radio fijo de 4.dp que las tarjetas de la
                        // biblioteca (antes era medio alto de la píldora,
                        // o sea, cápsula totalmente redondeada). El
                        // estiramiento asimétrico al deslizar se mantiene
                        // (minWidth/drawWidth), solo cambia el radio.
                        val radiusPx = if (floatingPalette) {
                            animatedHeight / 2f
                        } else {
                            4.dp.toPx()
                        }
                        drawRoundRect(
                            brush = selectedTabBrush,
                            topLeft = Offset(drawX, animatedY),
                            size = Size(drawWidth, animatedHeight),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                        )
                        drawRoundRect(
                            color = selectedTabBorderColor,
                            topLeft = Offset(drawX, animatedY),
                            size = Size(drawWidth, animatedHeight),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            categories.forEachIndexed { index, category ->
                val isSelected = index == coercedSelected
                val badgeCount = getCountForCategory(category)
                val baseTabColors = auroraLibraryCategoryTabColors(
                    isSelected = isSelected,
                    eInkProfile = colors.eInkProfile,
                    accent = colors.accent,
                    accentVariant = colors.accentVariant,
                    textPrimary = colors.textPrimary,
                    textSecondary = colors.textSecondary,
                    textOnAccent = colors.textOnAccent,
                    background = colors.background,
                )
                val tabColors = if (floatingPalette) {
                    baseTabColors.copy(
                        tabTextColor = if (isSelected) {
                            FloatingNavPalette.Ink
                        } else {
                            FloatingNavPalette.IconGray
                        },
                    )
                } else {
                    baseTabColors
                }

                // v7.9.17: la clave es la categoría entera, no solo su
                // id: los ids de Anime y de Manga colisionan (ambos
                // empiezan en 1), así que con key(id) al cambiar de
                // sección Compose reutilizaba la píldora y su medida
                // quedaba con el id viejo — la cápsula leía posiciones
                // de otra sección. Category es data class: la igualdad
                // por valor solo reutiliza el nodo para la misma
                // categoría.
                key(category) {
                    Row(
                        modifier = Modifier
                            .clip(tabShape)
                            .background(
                                brush = if (colors.eInkProfile == EInkProfile.MONOCHROME) {
                                    Brush.linearGradient(
                                        colors = listOf(tabColors.tabBackground, tabColors.tabBackground),
                                    )
                                } else {
                                    Brush.linearGradient(
                                        colors = listOf(Color.Transparent, Color.Transparent),
                                    )
                                },
                                shape = tabShape,
                            )
                            .then(
                                if (colors.eInkProfile == EInkProfile.MONOCHROME && isSelected) {
                                    Modifier.border(1.dp, selectedTabBorderColor, tabShape)
                                } else {
                                    Modifier
                                },
                            )
                            .combinedClickable(
                                onClick = {
                                    appHaptics.tap()
                                    onCategorySelected(index)
                                },
                                onLongClick = if (onCategoryLongSelected != null) {
                                    {
                                        appHaptics.tap()
                                        onCategoryLongSelected(index)
                                    }
                                } else {
                                    null
                                },
                            )
                            .onGloballyPositioned { coordinates ->
                                // v7.9.16: la medida guarda el id de la
                                // categoría (ver AuroraTabMeasurement):
                                // la fila es compartida por las tres
                                // secciones y los índices se reutilizan.
                                val pos = coordinates.positionInParent()
                                animTabMeasurements[index] = AuroraTabMeasurement(
                                    left = pos.x,
                                    top = pos.y,
                                    width = coordinates.size.width.toFloat(),
                                    height = coordinates.size.height.toFloat(),
                                    categoryId = category.id,
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = category.visualName,
                            color = tabColors.tabTextColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        if (badgeCount != null) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                    .background(
                                        color = tabColors.badgeBackground,
                                        shape = CircleShape,
                                    )
                                    .padding(horizontal = 5.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = formatCountForCategory(badgeCount),
                                    color = tabColors.badgeTextColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun resolveAuroraLibrarySection(
    sections: List<AnimeLibraryTab.Section>,
    page: Int,
): AnimeLibraryTab.Section? {
    return sections.getOrNull(page)
}

internal fun resolveAuroraLibrarySelectionMode(
    isAurora: Boolean,
    section: AnimeLibraryTab.Section?,
    animeSelectionMode: Boolean,
    mangaSelectionMode: Boolean,
    novelSelectionMode: Boolean,
): Boolean {
    if (!isAurora) return animeSelectionMode
    return when (section) {
        AnimeLibraryTab.Section.Anime -> animeSelectionMode
        AnimeLibraryTab.Section.Manga -> mangaSelectionMode
        AnimeLibraryTab.Section.Novel -> novelSelectionMode
        null -> false
    }
}

/**
 * Where the "section is still loading" spinner belongs.
 *
 * Classic (non-Aurora) mode has a single section, so a full-screen spinner above the content is
 * correct and cheap. Aurora composes one pager page per section and tracks the current section by
 * [androidx.compose.foundation.pager.PagerState.currentPage] - a value that flips while a swipe is
 * still in flight. Gating the WHOLE [eu.kanade.presentation.components.TabbedScreenAurora] on it
 * therefore tore down the pager, header and background mid-gesture on the first visit to any
 * section (background -> spinner -> content flash, gesture killed). The Aurora spinner is rendered
 * inside the section page instead, so the surrounding chrome survives the first visit.
 */
internal fun shouldShowAuroraLibraryFullScreenLoading(
    isAurora: Boolean,
    isCurrentSectionLoading: Boolean,
): Boolean {
    return !isAurora && isCurrentSectionLoading
}

internal fun shouldShowAuroraLibraryCategoryTabs(section: AnimeLibraryTab.Section?): Boolean {
    return section == AnimeLibraryTab.Section.Anime ||
        section == AnimeLibraryTab.Section.Manga ||
        section == AnimeLibraryTab.Section.Novel
}

internal fun shouldShowAuroraLibraryCategoryTabsRow(
    section: AnimeLibraryTab.Section?,
    categoryCount: Int,
    showCategoryTabs: Boolean,
    searchQuery: String?,
): Boolean {
    if (!shouldShowAuroraLibraryCategoryTabs(section)) return false
    if (categoryCount <= 1) return false
    // v7.9.7: las píldoras salen siempre en Títulos cuando hay varias
    // categorías, sin depender del ajuste "Pestañas de categoría" — el
    // usuario debe ver siempre en qué categoría está y poder cambiar
    // tocando. showCategoryTabs y searchQuery se mantienen en la firma
    // para no tocar las tres llamadas; ya no deciden.
    return true
}

internal fun shouldShowAuroraSearchField(
    isSearchExpanded: Boolean,
    searchQuery: String?,
): Boolean {
    return isSearchExpanded || searchQuery != null
}

internal fun coerceAuroraLibraryCategoryIndex(requestedIndex: Int, categoryCount: Int): Int {
    if (categoryCount <= 0) return 0
    return requestedIndex.coerceIn(0, categoryCount - 1)
}

/**
 * Pure colour computation for a single Aurora library category tab + its count badge.
 *
 * Goals:
 *  - Selected tab carries a clear accent presence in BOTH themes (so the selection is obvious in
 *    dark mode, where it used to fall back to a flat translucent-white pill with no accent).
 *  - Unselected badges stay available as category counts, but use a quieter accent surface so they
 *    do not compete with the selected category.
 *  - Monochrome e-ink avoids translucent accent blends and relies on flat, high-contrast fills.
 */
internal data class AuroraLibraryCategoryTabColors(
    val tabBackground: Color,
    val badgeBackground: Color,
    val tabTextColor: Color,
    val badgeTextColor: Color,
)

internal fun resolveAuroraLibraryCategoryTabRowContainerColor(
    colors: eu.kanade.presentation.theme.AuroraColors,
): Color {
    return resolveAuroraTabContainerColor(colors)
}

internal fun resolveAuroraLibraryCategorySelectedTabBrush(colors: eu.kanade.presentation.theme.AuroraColors): Brush {
    return Brush.linearGradient(
        colors = when (colors.eInkProfile) {
            EInkProfile.MONOCHROME -> listOf(colors.accentVariant, colors.accentVariant)
            EInkProfile.COLOR,
            EInkProfile.OFF,
            -> listOf(
                if (colors.isDark) {
                    lerp(colors.accent, Color.White, 0.18f).copy(alpha = 0.32f)
                } else {
                    colors.accent.copy(alpha = 0.20f)
                },
                if (colors.isDark) {
                    colors.accent.copy(alpha = 0.18f)
                } else {
                    Color.White.copy(alpha = 0.40f)
                },
            )
        },
        start = Offset.Zero,
        end = Offset(0f, 240f),
    )
}

internal fun auroraLibraryCategoryTabColors(
    isSelected: Boolean,
    eInkProfile: EInkProfile,
    accent: Color,
    accentVariant: Color,
    textPrimary: Color,
    textSecondary: Color,
    textOnAccent: Color,
    background: Color,
): AuroraLibraryCategoryTabColors {
    val tabBackground = when {
        eInkProfile == EInkProfile.MONOCHROME && isSelected -> accentVariant
        eInkProfile == EInkProfile.MONOCHROME -> Color.White
        else -> Color.Transparent
    }
    val badgeBackground = when {
        eInkProfile == EInkProfile.MONOCHROME && isSelected -> background
        eInkProfile == EInkProfile.MONOCHROME -> accentVariant
        isSelected -> accent
        else -> accent.copy(alpha = 0.56f)
    }
    val tabTextColor = when {
        eInkProfile == EInkProfile.MONOCHROME && isSelected -> textOnAccent
        eInkProfile == EInkProfile.MONOCHROME -> textPrimary
        isSelected -> textPrimary
        else -> textSecondary
    }
    val badgeTextColor = when {
        eInkProfile == EInkProfile.MONOCHROME -> resolveAuroraMonochromeBadgeTextColor(badgeBackground)
        else -> textOnAccent
    }
    return AuroraLibraryCategoryTabColors(
        tabBackground = tabBackground,
        badgeBackground = badgeBackground,
        tabTextColor = tabTextColor,
        badgeTextColor = badgeTextColor,
    )
}

internal fun resolveAuroraMonochromeBadgeTextColor(background: Color): Color {
    return if (background.luminance() < 0.5f) Color.White else Color.Black
}

internal fun formatAuroraLibraryCategoryBadgeCount(
    count: Int,
    showFullCount: Boolean,
    groupDigits: Boolean,
    locale: Locale = Locale.getDefault(),
): String {
    if (!showFullCount && count > AURORA_LIBRARY_CATEGORY_BADGE_LIMIT) {
        return "$AURORA_LIBRARY_CATEGORY_BADGE_LIMIT+"
    }
    if (!groupDigits) return count.toString()
    return auroraBadgeNumberFormat(locale).format(count)
}

private const val AURORA_LIBRARY_CATEGORY_BADGE_LIMIT = 99

// H16: NumberFormat.getIntegerInstance is an expensive java.text factory; the badge formatter
// ran it per category tab on every header recomposition. Main-thread (composition) access only.
private val auroraBadgeNumberFormatsByLocale = HashMap<Locale, NumberFormat>()

private fun auroraBadgeNumberFormat(locale: Locale): NumberFormat {
    return auroraBadgeNumberFormatsByLocale.getOrPut(locale) { NumberFormat.getIntegerInstance(locale) }
}

/**
 * Decides whether the Aurora library should propagate a category index back to the section's
 * screen model. We must skip the sync while the category list has not been loaded yet (e.g. right
 * after returning from a pushed entry screen, when category flows briefly emit an empty initial
 * value), otherwise the screen model would be permanently reset to the first category.
 */
internal fun shouldSyncAuroraLibraryCategoryIndex(
    categoryCount: Int,
    currentIndex: Int,
    targetIndex: Int,
): Boolean {
    if (categoryCount <= 0) return false
    return currentIndex != targetIndex
}

// ---------------------------------------------------------------------------
// v7.9.9 — encabezado colapsable de Títulos (destacado + "Seguir viendo").
//
// El encabezado es UN SOLO elemento por sección, por encima del paginador
// de categorías: al deslizar de categoría no se mueve ni se recarga (antes
// vivía dentro de cada página y se iba con ella, reiniciando el banner y el
// carrusel). Al desplazar verticalmente hacia abajo, el encabezado se
// oculta con el contenido — nada fijo ni anclado: el desplazamiento
// vertical de la cuadrícula lo colapsa y al subir vuelve.
//
// Cómo colapsa: el contenido se mide sin límite de alto (SubcomposeLayout),
// así su alto intrínseco no depende del colapso y nunca queda obsoleto
// cuando el contenido cambia (p. ej. aparece el carrusel). La conexión de
// desplazamiento anidado consume el desplazamiento vertical antes que la
// cuadrícula para ocultar el encabezado, y lo que sobra al llegar la
// cuadrícula arriba lo vuelve a mostrar. Las píldoras de categoría NO van
// aquí: siguen dentro de cada página, con su comportamiento actual.
//
// v7.9.12 — `dragState`: el encabezado también es un `scrollable`
// vertical que reenvía sus arrastres a la cuadrícula/lista de la página
// actual (ver AuroraHeaderScrollForwarder). Sin él, los arrastres que
// empezaban sobre el encabezado no llegaban a ningún desplazable y la
// cuadrícula no bajaba.
// ---------------------------------------------------------------------------

private const val AURORA_COLLAPSING_HEADER_SLOT = "library_collapsing_header"

private class AuroraCollapsingHeaderState(
    private val section: AnimeLibraryTab.Section,
    private val savedOffsets: MutableMap<AnimeLibraryTab.Section, Float>,
) {
    /** Alto total del encabezado en px (con el hueco superior incluido). */
    var heightPx: Int = 0

    /** Desplazamiento vertical actual en px: 0 = visible, -heightPx = oculto. */
    // v7.9.21: el offset se restaura del mapa del objeto (sobrevive a los
    // pushes del navegador, igual que auroraScrollPositions) y cada
    // escritura lo guarda ahí: al volver del detalle el encabezado aparece
    // tal como estaba, no expandido.
    private var offsetBacking by mutableFloatStateOf(savedOffsets[section] ?: 0f)
    var offsetPx: Float
        get() = offsetBacking
        set(value) {
            offsetBacking = value
            savedOffsets[section] = value
        }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            // Al subir el contenido (available.y < 0) se oculta primero el
            // encabezado, antes de que la cuadrícula se mueva.
            if (available.y >= 0f || heightPx <= 0) return Offset.Zero
            val hide = minOf(-available.y, offsetPx + heightPx)
            if (hide <= 0f) return Offset.Zero
            offsetPx -= hide
            return Offset(0f, -hide)
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            // Al bajar, lo que sobra tras llegar la cuadrícula arriba
            // vuelve a mostrar el encabezado.
            if (available.y <= 0f || heightPx <= 0) return Offset.Zero
            val reveal = minOf(available.y, -offsetPx)
            if (reveal <= 0f) return Offset.Zero
            offsetPx += reveal
            return Offset(0f, reveal)
        }
    }
}

@Composable
private fun rememberAuroraCollapsingHeaderState(
    section: AnimeLibraryTab.Section,
    savedOffsets: MutableMap<AnimeLibraryTab.Section, Float>,
): AuroraCollapsingHeaderState {
    return remember(section) { AuroraCollapsingHeaderState(section, savedOffsets) }
}

@Composable
private fun AuroraCollapsingLibraryHeader(
    state: AuroraCollapsingHeaderState,
    contentPadding: PaddingValues,
    listMaxWidthDp: Int?,
    dragState: ScrollableState? = null,
    content: @Composable () -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    // v7.9.12: el reenviador de arrastres (si lo hay) va como `scrollable`
    // vertical del encabezado: los toques verticales que empiezan sobre
    // él (paginador del destacado, carrusel) llegan aquí y se le pasan a
    // la cuadrícula/lista de la página actual. La conexión anidada de la
    // columna ya consumió antes (pre-scroll) lo que colapsa el
    // encabezado, así que el orden no cambia: primero colapsa el
    // encabezado y luego baja la cuadrícula.
    val dragModifier = if (dragState != null) {
        Modifier.scrollable(dragState, Orientation.Vertical)
    } else {
        Modifier
    }
    SubcomposeLayout(
        modifier = Modifier
            .fillMaxWidth()
            .auroraCenteredMaxWidth(listMaxWidthDp)
            .padding(
                start = contentPadding.calculateStartPadding(layoutDirection) + 8.dp,
                end = contentPadding.calculateEndPadding(layoutDirection) + 8.dp,
            )
            .clipToBounds()
            .then(dragModifier),
    ) { constraints ->
        // El hueco superior de 8dp va DENTRO del contenido medido (igual
        // que el que tenía dentro de la rejilla), para que también se
        // colapse y no quede una franja vacía con el encabezado oculto.
        val placeables = subcompose(AURORA_COLLAPSING_HEADER_SLOT) {
            Column {
                Spacer(Modifier.height(8.dp))
                content()
            }
        }.map {
            it.measure(constraints.copy(maxHeight = Constraints.Infinity))
        }
        val fullHeight = placeables.maxOfOrNull { it.height } ?: 0
        state.heightPx = fullHeight
        // v7.9.21: el offset restaurado puede superar la altura actual si
        // el contenido cambió (p. ej. sin destacado): sin limitarlo, el
        // encabezado no podría volver a aparecer al bajar (el presupuesto
        // de ocultación offsetPx + heightPx quedaría negativo).
        state.offsetPx = state.offsetPx.coerceIn(-fullHeight.toFloat(), 0f)
        val visibleHeight = (fullHeight + state.offsetPx.roundToInt()).coerceAtLeast(0)
        layout(constraints.maxWidth, visibleHeight) {
            placeables.forEach { it.place(0, state.offsetPx.roundToInt()) }
        }
    }
}

/**
 * v7.9.12 — reenviador de arrastres del encabezado de Títulos.
 *
 * El encabezado (destacado + "Seguir viendo") vive fuera de la
 * cuadrícula, como hermano del paginador: un arrastre vertical que
 * empieza sobre él no llega a ningún desplazable y moriría ahí. Este
 * estado es el `scrollable` vertical del encabezado: cada arrastre se
 * le pasa a la cuadrícula/lista de la página actual (la que devuelve
 * [getCurrentState]), que es la que sabe desplazarse. La conexión
 * anidada de la columna ya consumió antes (pre-scroll) la parte que
 * colapsa el encabezado, así que el orden se mantiene: primero
 * colapsa el encabezado y luego baja la cuadrícula, empiece el
 * arrastre donde empiece. Si la página actual aún no registró su
 * estado, no se consume nada y el arrastre sigue su curso normal.
 */
private class AuroraHeaderScrollForwarder(
    private val getCurrentState: () -> ScrollableState?,
) : ScrollableState {
    // Nota: ScrollableState NO tiene `scrollBy` como miembro (es una
    // extensión que llama a `scroll`); por eso solo se delega `scroll`:
    // el `scrollable` del encabezado termina llamando aquí y el bloque
    // se ejecuta sobre la cuadrícula/lista de la página actual.
    override suspend fun scroll(
        scrollPriority: MutatePriority,
        block: suspend ScrollScope.() -> Unit,
    ) {
        getCurrentState()?.scroll(scrollPriority, block)
    }

    override val isScrollInProgress: Boolean
        get() = getCurrentState()?.isScrollInProgress ?: false

    override fun dispatchRawDelta(delta: Float): Float {
        return getCurrentState()?.dispatchRawDelta(delta) ?: 0f
    }
}
