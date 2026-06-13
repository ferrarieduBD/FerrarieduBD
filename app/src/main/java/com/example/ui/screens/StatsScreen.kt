package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.QuizRecordEntity
import com.example.data.database.UserStatsEntity
import com.example.ui.theme.CheckpointBlue
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CyberGold
import com.example.ui.viewmodel.AcademyViewModel
import java.text.SimpleDateFormat
import java.util.*

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val tintColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: AcademyViewModel,
    modifier: Modifier = Modifier
) {
    val userStats by viewModel.userStats.collectAsState()
    val lessonProgress by viewModel.lessonProgress.collectAsState()
    val quizRecords by viewModel.quizRecords.collectAsState()

    // Determine badge completion states dynamic rules
    val completedLessonIds = lessonProgress.filter { it.completed }.map { it.lessonId }.toSet()
    val totalLessonsEarned = completedLessonIds.size
    val highQuizRecord = quizRecords.maxOfOrNull { it.score } ?: 0

    val badges = listOf(
        BadgeDefinition(
            id = "first_step",
            title = "First Core Spark",
            description = "Completed your biological introduction lesson on AI Foundations.",
            icon = Icons.Default.Psychology,
            tintColor = CheckpointBlue
        ),
        BadgeDefinition(
            id = "scholar_3",
            title = "Literacy Scholar",
            description = "Completed 3 or more detailed AI learning syllabus chapters.",
            icon = Icons.Default.MenuBook,
            tintColor = MaterialTheme.colorScheme.primary
        ),
        BadgeDefinition(
            id = "perfect_alignment",
            title = "Perfect Alignment",
            description = "Achieve a perfect 5/5 score inside our Daily Quiz Challenge.",
            icon = Icons.Default.CheckCircle,
            tintColor = CorrectGreen
        ),
        BadgeDefinition(
            id = "prompt_sandbox_pro",
            title = "Prompt Sandbox Pro",
            description = "Experimented on prompting models with custom persona instructions.",
            icon = Icons.Default.Science,
            tintColor = CyberGold
        ),
        BadgeDefinition(
            id = "ethics_detective",
            title = "Ethics Detective",
            description = "Solved at least one complex training data bias scenario case.",
            icon = Icons.Default.Gavel,
            tintColor = MaterialTheme.colorScheme.secondary
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(bottom = 30.dp, top = 16.dp)
    ) {
        // Upper title block
        item {
            Column {
                Text(
                    "Academic Progress Labs",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    "Trace historical records, unlocked achievements, and credentials indicators.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // Expanded statistics Grid Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Study Metrics",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatItemBlock(
                            label = "Study XP",
                            value = "${userStats.totalXp}",
                            subLabel = "Study Points",
                            icon = Icons.Default.Star,
                            iconColor = CyberGold
                        )

                        Divider(modifier = Modifier.height(50.dp).width(1.dp))

                        StatItemBlock(
                            label = "Streak",
                            value = "${userStats.dailyStreak} Days",
                            subLabel = "Active Days",
                            icon = Icons.Default.Thunderstorm, // Spark streak!
                            iconColor = CorrectGreen
                        )

                        Divider(modifier = Modifier.height(50.dp).width(1.dp))

                        StatItemBlock(
                            label = "Chapters",
                            value = "$totalLessonsEarned",
                            subLabel = "Mastered",
                            icon = Icons.Default.MenuBook,
                            iconColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Achievements Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Unlocked Badges (${badges.count { isBadgeUnlocked(it, totalLessonsEarned, userStats, highQuizRecord) }} / ${badges.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    badges.forEach { badge ->
                        val unlocked = isBadgeUnlocked(badge, totalLessonsEarned, userStats, highQuizRecord)
                        BadgeRowItem(badge = badge, unlocked = unlocked)
                    }
                }
            }
        }

        // Historical Log Table
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Practice Performance Logs",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                if (quizRecords.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No daily quiz history records found. Finish your first quiz to log study metrics!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_history_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            quizRecords.take(5).forEachIndexed { entryIdx, record ->
                                RecordEntryRow(record)
                                if (entryIdx < quizRecords.take(5).size - 1) {
                                    Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatItemBlock(
    label: String,
    value: String,
    subLabel: String,
    icon: ImageVector,
    iconColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(90.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Text(subLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
    }
}

@Composable
fun BadgeRowItem(badge: BadgeDefinition, unlocked: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badge_row_${badge.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        ),
        border = if (unlocked) BoxBorder(badge.tintColor.copy(alpha = 0.25f), 1.dp) else null
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        if (unlocked) badge.tintColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    badge.icon,
                    contentDescription = null,
                    tint = if (unlocked) badge.tintColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    badge.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                )
                Text(
                    badge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (unlocked) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                )
            }

            if (unlocked) {
                Icon(
                    Icons.Default.Stars,
                    contentDescription = "Achieved Badge",
                    tint = CyberGold,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun RecordEntryRow(record: QuizRecordEntity) {
    val date = remember(record.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
        sdf.format(Date(record.timestamp))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Quiz Challenge Result", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            Text(date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
        }

        val accuracy = record.score.toFloat() / record.totalQuestions
        val color = when {
            accuracy >= 0.8f -> CorrectGreen
            accuracy >= 0.5f -> CheckpointBlue
            else -> MaterialTheme.colorScheme.primary
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.1f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                "${record.score} / ${record.totalQuestions} Correct",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = color)
            )
        }
    }
}

private fun isBadgeUnlocked(
    badge: BadgeDefinition,
    totalLessons: Int,
    userStats: UserStatsEntity,
    highScore: Int
): Boolean {
    return when (badge.id) {
        "first_step" -> totalLessons >= 1
        "scholar_3" -> totalLessons >= 3
        "perfect_alignment" -> highScore >= 5
        "prompt_sandbox_pro" -> userStats.promptSuccessCount >= 1
        "ethics_detective" -> userStats.totalXp >= 150 // Satisfied if they solve at least one case (cases give 50xp, lessons 100xp, quizzes 100xp) or stats reflect activity
        else -> false
    }
}
