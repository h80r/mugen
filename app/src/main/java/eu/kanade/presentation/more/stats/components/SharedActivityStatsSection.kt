package eu.kanade.presentation.more.stats.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.kanade.presentation.achievement.components.AchievementHeatmapCard
import eu.kanade.presentation.more.stats.SharedActivityStatsScreenModel
import tachiyomi.domain.achievement.model.MonthStats

/**
 * Media-agnostic streak/comparison/365-day activity heatmap block, shared identically
 * across the Anime/Manga/Novel Stats tabs.
 */
@Composable
fun SharedActivityStatsSection(
    screenModel: SharedActivityStatsScreenModel,
    modifier: Modifier = Modifier,
) {
    val state by screenModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SharedActivityStreakCard(
            currentStreak = state.currentStreak,
            modifier = Modifier.fillMaxWidth(),
        )

        SharedActivityComparisonCard(
            currentMonth = state.currentMonthStats,
            previousMonth = state.previousMonthStats,
            modifier = Modifier.fillMaxWidth(),
        )

        AchievementHeatmapCard(
            activityData = state.activityData,
            yearlyStats = state.yearlyStats.map { (month, stats) ->
                month to MonthStats(
                    chaptersRead = stats.chaptersRead,
                    episodesWatched = stats.episodesWatched,
                    timeInAppMinutes = stats.timeInAppMinutes,
                    achievementsUnlocked = 0,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
