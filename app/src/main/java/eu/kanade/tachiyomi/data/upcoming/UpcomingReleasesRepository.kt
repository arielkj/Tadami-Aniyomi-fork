package eu.kanade.tachiyomi.data.upcoming

import eu.kanade.tachiyomi.data.suggestions.sources.AniListRequestGuard
import eu.kanade.tachiyomi.data.track.tmdb.TmdbApi
import eu.kanade.tachiyomi.data.track.tmdb.TmdbUpcomingItem
import eu.kanade.tachiyomi.network.NetworkHelper
import eu.kanade.tachiyomi.network.POST
import eu.kanade.tachiyomi.network.jsonMime
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import tachiyomi.core.common.util.lang.withIOContext
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId

/**
 * Un anime que estrena pronto (o acaba de estrenar), según AniList.
 * No hace falta cuenta: los estrenos de temporada de AniList son públicos.
 */
data class AiringAnimeItem(
    val anilistId: Long,
    val title: String,
    val coverUrl: String?,
    // Segundos epoch de la fecha de estreno.
    val airingAtEpochSeconds: Long,
    val episode: Int,
    // Datos extra para la ficha de información (v7.9.62).
    val englishTitle: String? = null,
    val description: String? = null,
    val genres: List<String> = emptyList(),
    val format: String? = null,
    val episodes: Int? = null,
    val averageScore: Int? = null,
    val popularity: Int = 0,
    val studio: String? = null,
    val bannerUrl: String? = null,
    val trailerId: String? = null,
    val trailerSite: String? = null,
    val status: String? = null,
)

/**
 * v7.9.2 — estrenos próximos para la parte superior de Actualizaciones.
 * - Anime: estrenos de temporada en AniList (GraphQL público, sin clave).
 * - Películas y series: TMDB (necesita la clave gratuita del usuario).
 *
 * v7.9.62: el carrusel de anime salía siempre vacío. La petición iba con un
 * OkHttpClient pelado y el User-Agent por defecto de okhttp, patrón al que
 * AniList/Cloudflare responde 403 (ver AniListRequestGuard), y el fallo se
 * tragaba como lista vacía. Ahora pide como el resto de la app (cliente de
 * NetworkHelper + encabezados identificativos + guardián de ritmo), por
 * temporada actual y siguiente en vez de solo el mes en curso, y devuelve
 * Result para que la UI distinga «sin estrenos» de «no se pudo cargar».
 */
class UpcomingReleasesRepository(
    private val clientProvider: () -> OkHttpClient = { Injekt.get<NetworkHelper>().client },
) {

    /**
     * Estrenos de la temporada actual y la siguiente en todo AniList, sin
     * filtrar por biblioteca, ordenados por popularidad. Incluye los que
     * aún no salen (NOT_YET_RELEASED) y los que estrenaron esta temporada
     * y siguen en emisión (RELEASING).
     */
    suspend fun fetchSeasonPremieres(
        today: LocalDate = LocalDate.now(),
        perSeason: Int = 50,
        maxItems: Int = 50,
    ): Result<List<AiringAnimeItem>> {
        return try {
            val (currentSeason, currentYear) = seasonOf(today)
            val (nextSeason, nextYear) = nextSeason(currentSeason, currentYear)
            val items = mutableListOf<AiringAnimeItem>()
            items += fetchSeason(currentSeason, currentYear, perSeason)
            items += fetchSeason(nextSeason, nextYear, perSeason)
            Result.success(
                items
                    .distinctBy { it.anilistId }
                    .sortedByDescending { it.popularity }
                    .take(maxItems),
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun fetchSeason(
        season: String,
        seasonYear: Int,
        perPage: Int,
    ): List<AiringAnimeItem> = withIOContext {
        AniListRequestGuard.ensureClosed()
        AniListRequestGuard.acquire()
        val query = """
            query (${'$'}page: Int, ${'$'}perPage: Int, ${'$'}season: MediaSeason, ${'$'}seasonYear: Int) {
                Page(page: ${'$'}page, perPage: ${'$'}perPage) {
                    media(type: ANIME, season: ${'$'}season, seasonYear: ${'$'}seasonYear, status_in: [NOT_YET_RELEASED, RELEASING], sort: POPULARITY_DESC) {
                        id
                        title { romaji english }
                        coverImage { extraLarge large }
                        bannerImage
                        startDate { year month day }
                        status
                        format
                        episodes
                        genres
                        description(asHtml: false)
                        averageScore
                        popularity
                        studios(isMain: true) { nodes { name } }
                        trailer { id site }
                    }
                }
            }
        """.trimIndent()
        val payload = buildJsonObject {
            put("query", query)
            putJsonObject("variables") {
                put("page", 1)
                put("perPage", perPage)
                put("season", season)
                put("seasonYear", seasonYear)
            }
        }.toString()

        val response = clientProvider().newCall(
            POST(
                "https://graphql.anilist.co",
                headers = AniListRequestGuard.headers,
                body = payload.toRequestBody(jsonMime),
            ),
        ).execute()
        val body = response.use {
            if (it.code == 403) {
                AniListRequestGuard.reportForbidden()
                throw IOException("AniList HTTP 403")
            }
            if (!it.isSuccessful) {
                throw IOException("AniList HTTP ${it.code}")
            }
            it.body.string()
        }
        val media = JSONObject(body)
            .optJSONObject("data")
            ?.optJSONObject("Page")
            ?.optJSONArray("media")
            ?: throw IOException("AniList: respuesta sin datos")

        val items = mutableListOf<AiringAnimeItem>()
        for (i in 0 until media.length()) {
            val entry = media.optJSONObject(i) ?: continue
            parseItem(entry, season, seasonYear)?.let { items.add(it) }
        }
        items
    }

    private fun parseItem(
        entry: JSONObject,
        season: String,
        seasonYear: Int,
    ): AiringAnimeItem? {
        val id = entry.optLong("id")
        if (id == 0L) return null
        val format = entry.optString("format").takeIf { it.isNotBlank() }
        // Vídeos musicales y anuncios no son estrenos de anime.
        if (format == "MUSIC" || format == "CM" || format == "PV") return null
        val titleObj = entry.optJSONObject("title")
        val romaji = titleObj?.optString("romaji")?.takeIf { it.isNotBlank() }
        val english = titleObj?.optString("english")?.takeIf { it.isNotBlank() }
        val title = romaji ?: english ?: return null
        val coverObj = entry.optJSONObject("coverImage")
        val coverUrl = coverObj?.optString("extraLarge")?.takeIf { it.isNotBlank() }
            ?: coverObj?.optString("large")?.takeIf { it.isNotBlank() }
        // Fecha de estreno; si AniList aún no tiene día/mes exacto, se usa
        // el inicio aproximado de la temporada para poder fecharlo.
        val start = entry.optJSONObject("startDate")
        val year = start?.optInt("year")?.takeIf { it > 0 } ?: seasonYear
        val month = start?.optInt("month")?.takeIf { it in 1..12 }
            ?: seasonStartMonth(season)
        val day = start?.optInt("day")?.takeIf { it in 1..31 } ?: 1
        val premiereDate = runCatching { LocalDate.of(year, month, day) }
            .getOrElse { LocalDate.of(seasonYear, seasonStartMonth(season), 1) }
        val genres = entry.optJSONArray("genres")?.let { array ->
            (0 until array.length()).mapNotNull {
                array.optString(it).takeIf { genre -> genre.isNotBlank() }
            }
        }.orEmpty()
        val studio = entry.optJSONObject("studios")
            ?.optJSONArray("nodes")
            ?.optJSONObject(0)
            ?.optString("name")
            ?.takeIf { it.isNotBlank() }
        val trailer = entry.optJSONObject("trailer")
        return AiringAnimeItem(
            anilistId = id,
            title = title,
            coverUrl = coverUrl,
            airingAtEpochSeconds = premiereDate
                .atStartOfDay(ZoneId.systemDefault())
                .toEpochSecond(),
            episode = 1,
            englishTitle = english,
            description = entry.optString("description")
                .takeIf { it.isNotBlank() }
                ?.replace(Regex("<[^>]+>"), "")
                ?.trim(),
            genres = genres,
            format = format,
            episodes = entry.optInt("episodes").takeIf { it > 0 },
            averageScore = entry.optInt("averageScore").takeIf { it > 0 },
            popularity = entry.optInt("popularity"),
            studio = studio,
            bannerUrl = entry.optString("bannerImage").takeIf { it.isNotBlank() },
            trailerId = trailer?.optString("id")?.takeIf { it.isNotBlank() },
            trailerSite = trailer?.optString("site")?.takeIf { it.isNotBlank() },
            status = entry.optString("status").takeIf { it.isNotBlank() },
        )
    }

    suspend fun fetchUpcomingMovies(apiKey: String): List<TmdbUpcomingItem> {
        return withIOContext {
            TmdbApi(clientProvider(), apiKey).getUpcomingMovies()
        }
    }

    suspend fun fetchUpcomingSeries(apiKey: String): List<TmdbUpcomingItem> {
        return withIOContext {
            TmdbApi(clientProvider(), apiKey).getUpcomingTv()
        }
    }

    companion object {
        /** Temporada AniList de una fecha: invierno dic-feb, etc. */
        fun seasonOf(date: LocalDate): Pair<String, Int> = when (date.monthValue) {
            12 -> "WINTER" to date.year + 1
            1, 2 -> "WINTER" to date.year
            3, 4, 5 -> "SPRING" to date.year
            6, 7, 8 -> "SUMMER" to date.year
            else -> "FALL" to date.year
        }

        fun nextSeason(season: String, seasonYear: Int): Pair<String, Int> =
            when (season) {
                "WINTER" -> "SPRING" to seasonYear
                "SPRING" -> "SUMMER" to seasonYear
                "SUMMER" -> "FALL" to seasonYear
                else -> "WINTER" to seasonYear + 1
            }

        fun seasonStartMonth(season: String): Int = when (season) {
            "WINTER" -> 1
            "SPRING" -> 4
            "SUMMER" -> 7
            else -> 10
        }

        /** Caché local del último resultado bueno, en JSON. */
        fun serializeItems(items: List<AiringAnimeItem>, savedAtMs: Long): String {
            val array = JSONArray()
            items.forEach { item ->
                array.put(
                    JSONObject().apply {
                        put("id", item.anilistId)
                        put("title", item.title)
                        put("cover", item.coverUrl ?: JSONObject.NULL)
                        put("airingAt", item.airingAtEpochSeconds)
                        put("episode", item.episode)
                        put("english", item.englishTitle ?: JSONObject.NULL)
                        put("description", item.description ?: JSONObject.NULL)
                        put("genres", JSONArray(item.genres))
                        put("format", item.format ?: JSONObject.NULL)
                        put("episodes", item.episodes ?: JSONObject.NULL)
                        put("score", item.averageScore ?: JSONObject.NULL)
                        put("popularity", item.popularity)
                        put("studio", item.studio ?: JSONObject.NULL)
                        put("banner", item.bannerUrl ?: JSONObject.NULL)
                        put("trailerId", item.trailerId ?: JSONObject.NULL)
                        put("trailerSite", item.trailerSite ?: JSONObject.NULL)
                        put("status", item.status ?: JSONObject.NULL)
                    },
                )
            }
            return JSONObject().apply {
                put("savedAt", savedAtMs)
                put("items", array)
            }.toString()
        }

        /** Devuelve (guardadoEnMs, items) o null si no hay caché válida. */
        fun parseCached(json: String): Pair<Long, List<AiringAnimeItem>>? {
            if (json.isBlank()) return null
            return try {
                val root = JSONObject(json)
                val savedAt = root.optLong("savedAt")
                val array = root.optJSONArray("items") ?: return null
                val items = mutableListOf<AiringAnimeItem>()
                for (i in 0 until array.length()) {
                    val entry = array.optJSONObject(i) ?: continue
                    val id = entry.optLong("id")
                    val title = entry.optString("title").takeIf { it.isNotBlank() }
                        ?: continue
                    if (id == 0L) continue
                    val genres = entry.optJSONArray("genres")?.let { genresArray ->
                        (0 until genresArray.length()).mapNotNull {
                            genresArray.optString(it)
                                .takeIf { genre -> genre.isNotBlank() }
                        }
                    }.orEmpty()
                    items.add(
                        AiringAnimeItem(
                            anilistId = id,
                            title = title,
                            coverUrl = entry.optString("cover")
                                .takeIf { it.isNotBlank() },
                            airingAtEpochSeconds = entry.optLong("airingAt"),
                            episode = entry.optInt("episode", 1),
                            englishTitle = entry.optString("english")
                                .takeIf { it.isNotBlank() },
                            description = entry.optString("description")
                                .takeIf { it.isNotBlank() },
                            genres = genres,
                            format = entry.optString("format")
                                .takeIf { it.isNotBlank() },
                            episodes = entry.optInt("episodes").takeIf { it > 0 },
                            averageScore = entry.optInt("score").takeIf { it > 0 },
                            popularity = entry.optInt("popularity"),
                            studio = entry.optString("studio")
                                .takeIf { it.isNotBlank() },
                            bannerUrl = entry.optString("banner")
                                .takeIf { it.isNotBlank() },
                            trailerId = entry.optString("trailerId")
                                .takeIf { it.isNotBlank() },
                            trailerSite = entry.optString("trailerSite")
                                .takeIf { it.isNotBlank() },
                            status = entry.optString("status")
                                .takeIf { it.isNotBlank() },
                        ),
                    )
                }
                if (items.isEmpty()) null else savedAt to items
            } catch (e: Exception) {
                null
            }
        }
    }
}
