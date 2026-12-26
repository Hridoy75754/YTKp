package io.github.aedev.flow.ui.screens.home

import io.github.aedev.flow.data.model.Video
import io.github.aedev.flow.innertube.YouTube
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

/** A viewer with no subscriptions and fewer interactions than this is shown their country's videos. */
internal const val NEW_VIEWER_INTERACTIONS = 5

private val REGIONAL_TOPICS = listOf("trending", "new videos", "news", "songs", "funny")

/** Popular videos for [region]: its music video chart and a few searches naming the country, taken in turns. */
internal suspend fun regionalVideos(
    region: String,
    search: suspend (String) -> List<Video>,
): List<Video> =
    coroutineScope {
        val country = Locale("", region).getDisplayCountry(Locale.ENGLISH)
        val searches =
            REGIONAL_TOPICS.map { topic ->
                async {
                    runCatching { withTimeoutOrNull(HOME_SEARCH_TIMEOUT_MS) { search("$country $topic") } }.getOrNull().orEmpty()
                }
            }
        val chart =
            async {
                runCatching {
                    withTimeoutOrNull(HOME_SEARCH_TIMEOUT_MS) { YouTube.musicVideoChart(region).getOrNull()?.entries }
                }.getOrNull().orEmpty()
            }
        takeInTurns(searches.awaitAll() + listOf(chart.await()))
    }

/** One from each list in order, then the second of each, with repeats dropped. */
internal fun takeInTurns(lists: List<List<Video>>): List<Video> =
    (0 until (lists.maxOfOrNull { it.size } ?: 0))
        .flatMap { index -> lists.mapNotNull { it.getOrNull(index) } }
        .distinctBy { it.id }
