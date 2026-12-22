package com.example.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.CurriculumData
import com.example.data.model.UserProfile
import com.example.ui.components.BoluBackButton
import com.example.ui.components.BoluCard
import com.example.ui.theme.BoluBorder
import com.example.ui.theme.BoluCream
import com.example.ui.theme.BoluCreamAlt
import com.example.ui.theme.BoluFieldBg
import com.example.ui.theme.BoluOrange
import com.example.ui.theme.BoluOrangeBorder
import com.example.ui.theme.BoluOrangeContainer
import com.example.ui.theme.BoluTeal
import com.example.ui.theme.BoluTextPrimary
import com.example.ui.theme.BoluTextSecondary
import com.example.ui.theme.BoluWhite
import com.example.ui.theme.InterFamily
import com.example.ui.theme.PoppinsFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
    existingProfile: UserProfile?,
    isEditing: Boolean = false,
    onBack: (() -> Unit)? = null,
    onSave: (
        fullName: String,
        mobileNumber: String,
        collegeName: String,
        department: String,
        programType: String,
        semester: String,
        motherTongue: String,
        explanationLanguage: String,
        explanationRatio: Int,
        learningGoals: List<String>
    ) -> Unit
) {
    var fullName by remember(existingProfile?.fullName) { mutableStateOf(existingProfile?.fullName.orEmpty()) }
    var mobile by remember(existingProfile?.mobileNumber) { mutableStateOf(existingProfile?.mobileNumber.orEmpty()) }
    var college by remember(existingProfile?.collegeName) { mutableStateOf(existingProfile?.collegeName.orEmpty()) }
    var department by remember(existingProfile?.department) {
        mutableStateOf(existingProfile?.department?.ifBlank { "Computer" } ?: "Computer")
    }
    var programType by remember(existingProfile?.programType) {
        mutableStateOf(existingProfile?.programType?.ifBlank { "Diploma" } ?: "Diploma")
    }
    var semester by remember(existingProfile?.semester) {
        mutableStateOf(existingProfile?.semester?.ifBlank { "Semester 1" } ?: "Semester 1")
    }
    var motherTongue by remember(existingProfile?.motherTongue) {
        mutableStateOf(existingProfile?.motherTongue?.ifBlank { "Marathi" } ?: "Marathi")
    }
    var selectedGoals by remember(existingProfile?.learningGoals) {
        mutableStateOf(existingProfile?.learningGoals?.ifEmpty { listOf("Interviews", "Daily Speaking") }
            ?: listOf("Interviews", "Daily Speaking"))
    }
    var deptExpanded by remember { mutableStateOf(false) }
    var semExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    BoluBackButton(onClick = onBack)
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                Text(
                    text = if (isEditing) "Edit Profile" else "Step 2 of 3",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = BoluTeal
                )
            }

            if (!isEditing) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BoluCreamAlt)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.66f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(BoluTeal)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = "Tell Us About Yourself",
                style = MaterialTheme.typography.headlineMedium,
                color = BoluTextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "We personalize your lessons & $motherTongue support based on your profile.",
                style = MaterialTheme.typography.bodyMedium,
                color = BoluTextSecondary
            )

            Spacer(Modifier.height(20.dp))
            BoluCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "EDUCATION DETAILS",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = BoluOrange
                    )
                    Spacer(Modifier.height(12.dp))

                    FieldLabel("Full Name")
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; validationError = null },
                        placeholder = { Text("Enter your full name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = boluTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    Spacer(Modifier.height(12.dp))
                    FieldLabel("College Name")
                    OutlinedTextField(
                        value = college,
                        onValueChange = { college = it },
                        placeholder = { Text("e.g., Government Polytechnic, Ichalkaranji") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = boluTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_college_input")
                    )

                    Spacer(Modifier.height(12.dp))
                    FieldLabel("Mobile Number (Optional)")
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        placeholder = { Text("+91 98765 43210") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = boluTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Column {
                                FieldLabel("Department")
                                DropdownSelector(
                                    value = department,
                                    onClick = { deptExpanded = true }
                                )
                            }
                            DropdownMenu(
                                expanded = deptExpanded,
                                onDismissRequest = { deptExpanded = false }
                            ) {
                                CurriculumData.departments.forEach { dept ->
                                    DropdownMenuItem(
                                        text = { Text(dept) },
                                        onClick = {
                                            department = dept
                                            deptExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            Column {
                                FieldLabel("Semester")
                                DropdownSelector(
                                    value = semester,
                                    onClick = { semExpanded = true }
                                )
                            }
                            DropdownMenu(
                                expanded = semExpanded,
                                onDismissRequest = { semExpanded = false }
                            ) {
                                CurriculumData.semesters.forEach { sem ->
                                    DropdownMenuItem(
                                        text = { Text(sem) },
                                        onClick = {
                                            semester = sem
                                            semExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FieldLabel("Program")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CurriculumData.programTypes.forEach { type ->
                            val selected = programType == type
                            Surface(
                                onClick = { programType = type },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) BoluTeal else BoluFieldBg,
                                border = BorderStroke(1.dp, if (selected) BoluTeal else BoluBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = type,
                                        fontFamily = InterFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) BoluWhite else BoluTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            FieldLabel("Mother Tongue")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CurriculumData.motherTongues.forEach { lang ->
                    val selected = motherTongue == lang
                    Surface(
                        onClick = { motherTongue = lang },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) BoluTeal else BoluWhite,
                        border = BorderStroke(1.dp, if (selected) BoluTeal else BoluBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mother_tongue_$lang")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = lang,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = if (selected) BoluWhite else BoluTextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            FieldLabel("English Learning Goals")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CurriculumData.availableGoals.forEach { goal ->
                    val selected = selectedGoals.contains(goal)
                    Surface(
                        onClick = {
                            selectedGoals = if (selected) {
                                if (selectedGoals.size > 1) selectedGoals - goal else selectedGoals
                            } else {
                                selectedGoals + goal
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) BoluOrangeContainer else BoluWhite,
                        border = BorderStroke(1.dp, if (selected) BoluOrangeBorder else BoluBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = BoluOrange,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                            }
                            Text(
                                text = goal,
                                fontFamily = InterFamily,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) BoluOrange else BoluTextPrimary
                            )
                        }
                    }
                }
            }

            if (validationError != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = validationError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(26.dp))
            Button(
                onClick = {
                    if (fullName.trim().isEmpty()) {
                        validationError = "Please enter your full name."
                        return@Button
                    }
                    val explLabel = when (motherTongue) {
                        "Hindi" -> "Hindi (70%)"
                        "Other" -> "English Only (0%)"
                        else -> "Marathi (70%)"
                    }
                    val ratio = if (motherTongue == "Other") 0 else 70
                    onSave(
                        fullName.trim(),
                        mobile.trim(),
                        college.trim(),
                        department,
                        programType,
                        semester,
                        motherTongue,
                        explLabel,
                        ratio,
                        selectedGoals
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BoluTeal,
                    contentColor = BoluWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("profile_save_button")
            ) {
                Text(
                    text = if (isEditing) "Save Changes" else "Continue",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontFamily = InterFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        color = BoluTextPrimary,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun DropdownSelector(value: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = BoluFieldBg,
        border = BorderStroke(1.dp, BoluBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                fontFamily = InterFamily,
                fontSize = 13.sp,
                color = BoluTextPrimary,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = BoluTextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun boluTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = BoluFieldBg,
    unfocusedContainerColor = BoluFieldBg,
    focusedBorderColor = BoluTeal,
    unfocusedBorderColor = BoluBorder,
    focusedTextColor = BoluTextPrimary,
    unfocusedTextColor = BoluTextPrimary
)
