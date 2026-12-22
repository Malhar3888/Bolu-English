package com.example.ui.profile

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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.BoluError
import com.example.ui.theme.BoluErrorContainer
import com.example.ui.theme.BoluErrorSoftBorder
import com.example.ui.theme.BoluOrange
import com.example.ui.theme.BoluOrangeContainer
import com.example.ui.theme.BoluTeal
import com.example.ui.theme.BoluTealContainer
import com.example.ui.theme.BoluTextPrimary
import com.example.ui.theme.BoluTextSecondary
import com.example.ui.theme.BoluWhite
import com.example.ui.theme.InterFamily
import com.example.ui.theme.PoppinsFamily

// SCREEN 15: Profile Screen + Language Picker + Mentor/Parent Report + Admin Syllabus Inspector
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    latestResult: AssessmentResult?,
    onEditProfile: () -> Unit,
    onRetakeAssessment: () -> Unit,
    onUpdateLanguage: (String, Int) -> Unit,
    onLogout: () -> Unit
) {
    val level = EnglishLevel.fromRaw(profile.assignedLevel)
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showReportSheet by remember { mutableStateOf(false) }
    var showAdminSheet by remember { mutableStateOf(false) }
    val earnedBadges = buildList {
        if (profile.onboardingCompleted) add("Profile Ready")
        if (latestResult != null) add("Assessed (${latestResult.cefrLevel})")
        if (profile.dailyStreakDays >= 1) add("${profile.dailyStreakDays}d Streak")
        if (profile.wordsLearnedCount >= 3) add("Word Builder")
        if (profile.speakingMinutesTotal >= 1) add("Active Speaker")
    }.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Profile Header Card (Screen 15)
        BoluCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(BoluTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initialsOf(profile.fullName),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = BoluWhite
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = profile.fullName.ifBlank { "Student" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = BoluTextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${profile.programType} in ${profile.department} • ${profile.semester}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BoluTextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BoluTealContainer
                ) {
                    Text(
                        text = if (level == EnglishLevel.UNASSIGNED) "Assessment Pending"
                        else "Level ${when (level) { EnglishLevel.FOUNDATION -> 1; EnglishLevel.BUILDING -> 2; else -> 3 }} – ${level.displayTitle}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = BoluTeal
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BoluCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Filled.EmojiEvents, null, tint = BoluOrange, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Certificates", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (profile.completedModulesCount >= 15) "1 Earned" else "1 In Progress",
                        style = MaterialTheme.typography.bodySmall,
                        color = BoluTextSecondary
                    )
                }
            }
            BoluCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Filled.LocalFireDepartment, null, tint = BoluOrange, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Achievements", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "$earnedBadges Badges Earned",
                        style = MaterialTheme.typography.bodySmall,
                        color = BoluTextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        BoluCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                ProfileRow(
                    icon = Icons.Filled.TrackChanges,
                    title = "Learning Goals",
                    trailing = profile.learningGoals.joinToString(", ").ifBlank { "Set goals" },
                    onClick = onEditProfile
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(BoluBorder.copy(alpha = 0.7f)))
                ProfileRow(
                    icon = Icons.Filled.Language,
                    title = "Language Preference",
                    trailing = profile.explanationLanguage,
                    trailingColor = BoluTeal,
                    onClick = { showLanguageDialog = true }
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(BoluBorder.copy(alpha = 0.7f)))
                ProfileRow(
                    icon = Icons.Filled.Settings,
                    title = "Account Settings & Reassess",
                    trailing = "→",
                    onClick = onRetakeAssessment
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(BoluBorder.copy(alpha = 0.7f)))
                ProfileRow(
                    icon = Icons.Filled.Assessment,
                    title = "Mentor & Parent Weekly Report",
                    trailing = "View",
                    trailingColor = BoluTeal,
                    onClick = { showReportSheet = true }
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(BoluBorder.copy(alpha = 0.7f)))
                ProfileRow(
                    icon = Icons.Filled.AdminPanelSettings,
                    title = "Syllabus & Question Bank",
                    trailing = "15 Qs",
                    trailingColor = BoluOrange,
                    onClick = { showAdminSheet = true }
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Surface(
            onClick = onLogout,
            shape = RoundedCornerShape(16.dp),
            color = BoluErrorContainer,
            border = BorderStroke(1.dp, BoluErrorSoftBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("logout_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "Logout",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BoluError
                )
            }
        }
        Spacer(Modifier.height(14.dp))
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Explanation Language", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurriculumData.languageOptions.forEach { (label, ratio) ->
                        val selected = profile.explanationLanguage == label
                        Surface(
                            onClick = {
                                onUpdateLanguage(label, ratio)
                                showLanguageDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) BoluTealContainer else BoluCream,
                            border = BorderStroke(1.dp, if (selected) BoluTeal else BoluBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(14.dp),
                                fontFamily = InterFamily,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) BoluTeal else BoluTextPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }

    if (showReportSheet) {
        ModalBottomSheet(onDismissRequest = { showReportSheet = false }, containerColor = BoluCream) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Mentor & Parent Weekly Summary", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                BoluCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Student: ${profile.fullName}", style = MaterialTheme.typography.titleSmall)
                        Text("College: ${profile.collegeName.ifBlank { "Not specified" }}", style = MaterialTheme.typography.bodySmall, color = BoluTextSecondary)
                        Text("Assigned Level: ${level.displayTitle} (${profile.cefrLevel})", style = MaterialTheme.typography.bodySmall, color = BoluTeal)
                        Text("Daily Streak: ${profile.dailyStreakDays} days • Total Study: ${profile.totalLearningMinutes} min", style = MaterialTheme.typography.bodySmall)
                        Text("Words Mastered: ${profile.wordsLearnedCount} • Speaking Time: ${profile.speakingMinutesTotal} min", style = MaterialTheme.typography.bodySmall)
                        if (latestResult != null) {
                            Text("Latest Focus Areas: ${latestResult.weaknesses.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = BoluOrange)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showAdminSheet) {
        ModalBottomSheet(onDismissRequest = { showAdminSheet = false }, containerColor = BoluCream) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("Diagnostic Question Bank & Curriculum", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "15 Calibrated Questions • 3 Levels × 15 Modules (45 total modules)",
                    style = MaterialTheme.typography.bodySmall,
                    color = BoluTextSecondary
                )
                Spacer(Modifier.height(12.dp))
                CurriculumData.diagnosticQuestions.forEach { q ->
                    BoluCard(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Q${q.number} • ${q.difficulty} • ${q.category}", fontFamily = PoppinsFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BoluTeal)
                            Text(q.prompt, style = MaterialTheme.typography.bodySmall, color = BoluTextPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    title: String,
    trailing: String,
    trailingColor: Color = BoluTextSecondary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = BoluOrange, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = BoluTextPrimary,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = trailing,
            fontFamily = InterFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = trailingColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}
