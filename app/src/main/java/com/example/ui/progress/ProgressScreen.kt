package com.example.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentResult
import com.example.data.model.SpeakingSession
import com.example.data.model.UserProfile
import com.example.ui.components.BoluCard
import com.example.ui.components.SkillProgressBar
import com.example.ui.components.WeeklyActivityBarChart
import com.example.ui.theme.BoluCream
import com.example.ui.theme.BoluOrange
import com.example.ui.theme.BoluTeal
import com.example.ui.theme.BoluTextPrimary
import com.example.ui.theme.BoluTextSecondary
import com.example.ui.theme.BoluWhite
import com.example.ui.theme.InterFamily
import com.example.ui.theme.PoppinsFamily
import java.util.Calendar

// SCREEN 14: Progress Dashboard (all real Firestore metrics)
@Composable
fun ProgressScreen(
    profile: UserProfile,
    latestResult: AssessmentResult?,
    speakingSessions: List<SpeakingSession>
) {
    val weeklyList = if (profile.weeklyMinutes.size == 7) profile.weeklyMinutes else List(7) { 0 }
    val weeklyMins = weeklyList.sum()
    val weeklyHours = weeklyMins / 60
    val weeklyRemMins = weeklyMins % 60
    val totalMins = profile.totalLearningMinutes
    val totalHours = totalMins / 60
    val totalRemMins = totalMins % 60
    val completedMods = profile.completedModulesCount.coerceIn(0, 15)
    val modPct = ((completedMods * 100f) / 15f).toInt()
    val todayIdx = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        else -> 6
    }

    val vocabScore = latestResult?.vocabularyScore ?: 0
    val grammarScore = latestResult?.grammarScore ?: 0
    val readingScore = latestResult?.readingScore ?: 0
    val listeningScore = latestResult?.listeningScore ?: 0
    val speakingScore = latestResult?.speakingScore ?: (
        if (speakingSessions.isNotEmpty()) speakingSessions.map { it.averageScore }.average().toInt() else 0
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(
            text = "Your Progress",
            style = MaterialTheme.typography.headlineLarge,
            color = BoluTextPrimary
        )
        Spacer(Modifier.height(16.dp))

        // Row 1: Streak + Modules
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BoluTeal,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Daily Streak",
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        color = BoluWhite.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${profile.dailyStreakDays} Days",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = BoluWhite
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = BoluOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            BoluCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Module Completion", style = MaterialTheme.typography.bodySmall, color = BoluTextSecondary)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$completedMods / 15",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = BoluTeal
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("($modPct%)", style = MaterialTheme.typography.bodySmall, color = BoluTextSecondary)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressMetricCard("${weeklyHours}h ${weeklyRemMins}m", "Weekly Time", BoluTextPrimary, Modifier.weight(1f))
            ProgressMetricCard("${totalHours}h ${totalRemMins}m", "Total Time", BoluTextPrimary, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressMetricCard("${profile.wordsLearnedCount}", "Words Learned", BoluTeal, Modifier.weight(1f))
            ProgressMetricCard("${profile.speakingMinutesTotal} min", "Speaking Minutes", BoluOrange, Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))
        BoluCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Weekly Activity", style = MaterialTheme.typography.titleMedium, color = BoluTextPrimary)
                    Text(
                        text = "$weeklyMins min logged",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = BoluTeal
                    )
                }
                Spacer(Modifier.height(14.dp))
                WeeklyActivityBarChart(values = weeklyList, highlightDayIndex = todayIdx)
            }
        }

        Spacer(Modifier.height(16.dp))
        BoluCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Skill-wise Performance", style = MaterialTheme.typography.titleMedium, color = BoluTextPrimary)
                Spacer(Modifier.height(14.dp))
                if (latestResult == null && speakingSessions.isEmpty()) {
                    Text(
                        text = "Complete your 15-question assessment or practice with Bolu AI Coach to unlock live skill scores.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BoluTextSecondary
                    )
                } else {
                    SkillProgressBar("Vocabulary", vocabScore, BoluTeal)
                    Spacer(Modifier.height(12.dp))
                    SkillProgressBar("Grammar", grammarScore, if (grammarScore >= 52) BoluTeal else BoluOrange)
                    Spacer(Modifier.height(12.dp))
                    SkillProgressBar("Reading", readingScore, BoluTeal)
                    Spacer(Modifier.height(12.dp))
                    SkillProgressBar("Listening", listeningScore, BoluTeal)
                    Spacer(Modifier.height(12.dp))
                    SkillProgressBar("Speaking", speakingScore, if (speakingScore >= 52) BoluTeal else BoluOrange)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        if (speakingSessions.isNotEmpty()) {
            BoluCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Recent Speaking Sessions", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    speakingSessions.take(4).forEach { sp ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sp.scenario, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${sp.messageCount} turns • ${(sp.durationSeconds / 60).coerceAtLeast(1)} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BoluTextSecondary
                                )
                            }
                            Text(
                                "${sp.averageScore}%",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (sp.averageScore >= 70) BoluTeal else BoluOrange
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun ProgressMetricCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    BoluCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = color
            )
            Spacer(Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = BoluTextSecondary)
        }
    }
}
