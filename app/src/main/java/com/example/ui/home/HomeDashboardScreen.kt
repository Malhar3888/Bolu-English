package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.CurriculumData
import com.example.data.model.AssessmentResult
import com.example.data.model.EnglishLevel
import com.example.data.model.UserProfile
import com.example.ui.components.BoluCard
import com.example.ui.components.initialsOf
import com.example.ui.theme.BoluBorder
import com.example.ui.theme.BoluCream
import com.example.ui.theme.BoluFieldBg
import com.example.ui.theme.BoluOrange
import com.example.ui.theme.BoluOrangeContainer
import com.example.ui.theme.BoluTeal
import com.example.ui.theme.BoluTealContainer
import com.example.ui.theme.BoluTealDark
import com.example.ui.theme.BoluTextMuted
import com.example.ui.theme.BoluTextPrimary
import com.example.ui.theme.BoluTextSecondary
import com.example.ui.theme.BoluWhite
import com.example.ui.theme.InterFamily
import com.example.ui.theme.PoppinsFamily

@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    latestResult: AssessmentResult?,
    onStartTodaySession: (Int, Int) -> Unit,
    onOpenLearningMap: () -> Unit,
    onOpenAssessment: () -> Unit,
    onOpenSpeakingCoach: () -> Unit
) {
    val firstName = profile.fullName.substringBefore(" ").ifBlank { "Student" }
    val level = EnglishLevel.fromRaw(profile.assignedLevel)
    val modules = CurriculumData.modulesForLevel(level)
    val currentModNum = profile.currentModuleIndex.coerceIn(1, 15)
    val currentMod = modules.firstOrNull { it.number == currentModNum } ?: modules.first()
    val dayNum = profile.currentSessionDay.coerceIn(1, 6)
    val speakingScore = latestResult?.speakingScore ?: profile.overallScore
    var showMentorDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Greeting header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(BoluTeal),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initialsOf(profile.fullName),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BoluWhite
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Good Morning,",
                    style = MaterialTheme.typography.bodySmall,
                    color = BoluTextSecondary
                )
                Text(
                    text = "$firstName!",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = BoluTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BoluOrangeContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = BoluOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${profile.dailyStreakDays} Days",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = BoluOrange
                    )
                }
            }

            Spacer(Modifier.width(4.dp))
            Surface(
                shape = CircleShape,
                color = BoluWhite,
                border = BorderStroke(1.dp, BoluBorder)
            ) {
                IconButton(onClick = { showNotificationDialog = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = BoluOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Hero Today's Learning Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = BoluTeal,
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BoluTeal, BoluTealDark)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BoluWhite.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (profile.assignedLevel == EnglishLevel.UNASSIGNED.name)
                                "RECOMMENDED FIRST STEP" else "TODAY'S LEARNING",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.7.sp,
                            color = BoluWhite
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (profile.assignedLevel == EnglishLevel.UNASSIGNED.name) {
                            "Take Your 15-Question Placement Test"
                        } else {
                            "Module ${currentMod.number.toString().padStart(2, '0')} – ${currentMod.title}"
                        },
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = BoluWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (profile.assignedLevel == EnglishLevel.UNASSIGNED.name) {
                            "10–15 Minutes • Unlocks your personalised 90-day roadmap"
                        } else {
                            "Day $dayNum of 6 • 20 Minutes • ${currentMod.scenario}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = BoluWhite.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            if (profile.assignedLevel == EnglishLevel.UNASSIGNED.name) {
                                onOpenAssessment()
                            } else {
                                onStartTodaySession(currentMod.number, dayNum)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BoluWhite,
                            contentColor = BoluTeal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_start_learning_button")
                    ) {
                        Text(
                            text = if (profile.assignedLevel == EnglishLevel.UNASSIGNED.name)
                                "Start Placement Test" else "Start Learning",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 3 Stat Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardMiniStat(
                value = "${profile.wordsLearnedCount}",
                label = "Words Learned",
                valueColor = BoluTeal,
                modifier = Modifier.weight(1f)
            )
            DashboardMiniStat(
                value = "${profile.testAverageScore}%",
                label = "Test Average",
                valueColor = BoluTeal,
                modifier = Modifier.weight(1f)
            )
            DashboardMiniStat(
                value = "$speakingScore",
                label = "Speaking Score",
                valueColor = BoluOrange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Learning Journey Card
        BoluCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Learning Journey",
                        style = MaterialTheme.typography.titleMedium,
                        color = BoluTextPrimary
                    )
                    Text(
                        text = "View Map",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = BoluTeal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenLearningMap() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("home_view_map_button")
                    )
                }
                Spacer(Modifier.height(12.dp))
                val completedPct = ((profile.completedModulesCount / 15f) * 100).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JourneyLevelPill(
                        title = "Foundation",
                        subtitle = "Sem 1 • ${if (level == EnglishLevel.FOUNDATION) "$completedPct%" else "Done"}",
                        active = level == EnglishLevel.FOUNDATION || level == EnglishLevel.UNASSIGNED,
                        locked = false,
                        modifier = Modifier.weight(1f)
                    )
                    JourneyLevelPill(
                        title = "Building",
                        subtitle = if (level == EnglishLevel.BUILDING) "Sem 2 • $completedPct%" else "Sem 2",
                        active = level == EnglishLevel.BUILDING,
                        locked = level == EnglishLevel.FOUNDATION || level == EnglishLevel.UNASSIGNED,
                        modifier = Modifier.weight(1f)
                    )
                    JourneyLevelPill(
                        title = "Professional",
                        subtitle = if (level == EnglishLevel.PROFESSIONAL) "Sem 3 • $completedPct%" else "Sem 3",
                        active = level == EnglishLevel.PROFESSIONAL,
                        locked = level != EnglishLevel.PROFESSIONAL,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Mentor Card
        BoluCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(BoluOrangeContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "PK",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = BoluOrange
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "YOUR ENGLISH MENTOR",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.6.sp,
                        color = BoluTextMuted
                    )
                    Text(
                        text = "Prof. Priya Kulkarni",
                        style = MaterialTheme.typography.titleSmall,
                        color = BoluTextPrimary
                    )
                }
                Surface(
                    onClick = { showMentorDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = BoluTealContainer,
                    modifier = Modifier.testTag("mentor_connect_button")
                ) {
                    Text(
                        text = "Connect",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = BoluTeal
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
    }

    if (showMentorDialog) {
        AlertDialog(
            onDismissRequest = { showMentorDialog = false },
            title = { Text("Mentor Guidance", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Your assigned mentor tracks your daily streak and weak skill areas. Practice a live scenario with Bolu AI Coach now to boost your Speaking score before your next review.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMentorDialog = false
                        onOpenSpeakingCoach()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BoluTeal)
                ) {
                    Text("Open AI Coach")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMentorDialog = false }) {
                    Text("Close", color = BoluTextSecondary)
                }
            }
        )
    }

    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = { Text("Daily Reminder", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Complete today's 20-minute session (${currentMod.title}) to keep your ${profile.dailyStreakDays}-day streak growing!",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showNotificationDialog = false }) {
                    Text("Got it", color = BoluTeal)
                }
            }
        )
    }
}

@Composable
private fun DashboardMiniStat(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    BoluCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = valueColor
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = BoluTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun JourneyLevelPill(
    title: String,
    subtitle: String,
    active: Boolean,
    locked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (active) BoluTealContainer else BoluFieldBg,
        border = BorderStroke(
            width = if (active) 1.5.dp else 1.dp,
            color = if (active) BoluTeal else BoluBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = if (active) BoluTeal else BoluTextMuted,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (locked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = BoluTextMuted,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                }
                Text(
                    text = subtitle,
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    color = if (active) BoluTeal else BoluTextMuted,
                    maxLines = 1
                )
            }
        }
    }
}
