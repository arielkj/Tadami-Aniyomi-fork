package eu.kanade.tachiyomi.ui.storage.manga

import androidx.compose.ui.graphics.Color
import cafe.adriel.voyager.core.model.screenModelScope
import eu.kanade.presentation.more.storage.StorageItem
import eu.kanade.tachiyomi.data.download.manga.MangaDownloadCache
import eu.kanade.tachiyomi.data.download.manga.MangaDownloadManager
import eu.kanade.tachiyomi.ui.storage.CommonStorageScreenModel
import tachiyomi.core.common.util.lang.launchNonCancellable
import tachiyomi.domain.category.manga.interactor.GetMangaCategories
import tachiyomi.domain.category.manga.interactor.GetVisibleMangaCategories
import tachiyomi.domain.entries.manga.interactor.GetLibraryManga
import tachiyomi.domain.entries.manga.interactor.GetManga
import tachiyomi.domain.library.manga.LibraryManga
import tachiyomi.domain.source.manga.service.MangaSourceManager
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import kotlin.random.Random

class MangaStorageScreenModel(
    downloadCache: MangaDownloadCache = Injekt.get(),
    private val getLibraries: GetLibraryManga = Injekt.get(),
    getCategories: GetMangaCategories = Injekt.get(),
    getVisibleCategories: GetVisibleMangaCategories = Injekt.get(),
    private val downloadManager: MangaDownloadManager = Injekt.get(),
    private val sourceManager: MangaSourceManager = Injekt.get(),
    private val getManga: GetManga = Injekt.get(),
) : CommonStorageScreenModel<LibraryManga>(
    downloadCacheChanges = downloadCache.changes,
    downloadCacheIsInitializing = downloadCache.isInitializing,
    libraries = getLibraries.subscribe(),
    categories = { hideHiddenCategories ->
        if (hideHiddenCategories) {
            getVisibleCategories.subscribe()
        } else {
            getCategories.subscribe()
        }
    },
    getDownloadSize = { downloadManager.getDownloadSize(manga) },
    getDownloadCount = { downloadManager.getDownloadCount(manga) },
    getId = { id },
    getCategoryId = { category },
    getTitle = { manga.title },
    getThumbnail = { manga.thumbnailUrl },
    // Extra section: downloaded manga that are NOT in the library (e.g. a first
    // chapter read to try it, whose auto-downloaded next chapters stayed on disk).
    // Resolved by the manga id parsed from the download folder name.
    extraItemsProvider = { existingIds ->
        downloadCache.getDownloadedManga()
            .filter { it.mangaId != null && it.mangaId !in existingIds }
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
    },
) {
    override fun deleteEntry(id: Long) {
        screenModelScope.launchNonCancellable {
            // Library manga first; non-library downloads resolve by id from the DB.
            val manga = getLibraries.await().find {
                it.id == id
            }?.manga ?: getManga.await(id) ?: return@launchNonCancellable
            val source = sourceManager.get(manga.source) ?: return@launchNonCancellable
            downloadManager.deleteManga(manga, source)
        }
    }
}
