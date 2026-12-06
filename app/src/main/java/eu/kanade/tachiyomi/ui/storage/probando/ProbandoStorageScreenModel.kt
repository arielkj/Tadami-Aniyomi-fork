package eu.kanade.tachiyomi.ui.storage.probando

import androidx.compose.ui.graphics.Color
import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import eu.kanade.presentation.more.storage.StorageItem
import eu.kanade.presentation.more.storage.StorageScreenState
import eu.kanade.tachiyomi.data.download.manga.MangaDownloadCache
import eu.kanade.tachiyomi.data.download.manga.MangaDownloadManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import tachiyomi.core.common.util.lang.launchIO
import tachiyomi.core.common.util.lang.launchNonCancellable
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.entries.manga.interactor.GetLibraryManga
import tachiyomi.domain.entries.manga.interactor.GetManga
import tachiyomi.domain.source.manga.service.MangaSourceManager
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import kotlin.random.Random

/**
 * The "Probando" tab in Storage: downloaded manga that are NOT in the library
 * (e.g. a first chapter read to try it, whose auto-downloaded next chapters
 * stayed on disk). Same list UI as the other Storage tabs, but no category
 * filter — these manga have no category because they are not in the library.
 */
class ProbandoStorageScreenModel(
    private val downloadCache: MangaDownloadCache = Injekt.get(),
    private val downloadManager: MangaDownloadManager = Injekt.get(),
    private val sourceManager: MangaSourceManager = Injekt.get(),
    private val getManga: GetManga = Injekt.get(),
    private val getLibraries: GetLibraryManga = Injekt.get(),
) : StateScreenModel<StorageScreenState>(StorageScreenState.Loading) {

    init {
        screenModelScope.launchIO {
            combine(
                downloadCache.changes,
                downloadCache.isInitializing,
            ) { _, _ -> refresh() }.collectLatest {}
        }
    }

    private suspend fun refresh() {
        val libraryIds = getLibraries.await().map { it.id }.toSet()
        val items = downloadCache.getDownloadedManga()
            .filter { it.mangaId != null && it.mangaId !in libraryIds }
            .mapNotNull { entry ->
                val manga = getManga.await(entry.mangaId!!) ?: return@mapNotNull null
                val size = downloadManager.getDownloadSize(manga)
                val count = downloadManager.getDownloadCount(manga)
                if (size <= 0L && count <= 0) return@mapNotNull null
                val random = Random(manga.id)
                StorageItem(
                    id = manga.id,
                    title = manga.title,
                    size = size,
                    thumbnail = manga.thumbnailUrl,
                    entriesCount = count,
                    color = Color(
                        random.nextInt(255),
                        random.nextInt(255),
                        random.nextInt(255),
                    ),
                )
            }
            .sortedByDescending { it.size }

        mutableState.value = StorageScreenState.Success(
            selectedCategory = AllCategory,
            categories = listOf(AllCategory),
            items = items,
        )
    }

    fun deleteEntry(id: Long) {
        screenModelScope.launchNonCancellable {
            val manga = getManga.await(id) ?: return@launchNonCancellable
            val source = sourceManager.get(manga.source) ?: return@launchNonCancellable
            downloadManager.deleteManga(manga, source)
        }
    }

    companion object {
        /** Dummy single category; the tab shows no category filter. */
        private val AllCategory = Category(
            id = -1L,
            name = "All",
            order = 0L,
            flags = 0L,
            hidden = false,
            hiddenFromHomeHub = false,
        )
    }
}
