package com.example.ui.learning

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.core.AudioSpeechHelper
import com.example.data.content.CurriculumData
import com.example.data.model.AiSentenceFeedback
import com.example.data.model.AsyncUiState
import com.example.data.model.EnglishLevel
import com.example.data.model.SessionProgress
import com.example.data.model.UserProfile
import com.example.ui.components.BoluBackButton
import com.example.ui.components.BoluCard
import com.example.ui.onboarding.boluTextFieldColors
import com.example.ui.theme.BoluBorder
import com.example.ui.theme.BoluCream
import com.example.ui.theme.BoluCreamAlt
import com.example.ui.theme.BoluError
import com.example.ui.theme.BoluErrorContainer
import com.example.ui.theme.BoluOrange
import com.example.ui.theme.BoluOrangeBorder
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

// SCREEN 09: Personalized Learning Plan (Timeline of 15 Modules)
@Composable
fun LearningPlanScreen(
    profile: UserProfile,
    onOpenModule: (Int) -> Unit
) {
    val level = EnglishLevel.fromRaw(profile.assignedLevel)
    val modules = CurriculumData.modulesForLevel(level)
    val activeModuleNum = profile.currentModuleIndex.coerceIn(1, 15)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(
            text = "Your Learning Plan",
            style = MaterialTheme.typography.headlineLarge,
            color = BoluTextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${level.displayTitle} (${level.cefrBand}) • ${profile.motherTongue}-Assisted",
            style = MaterialTheme.typography.bodyMedium,
            color = BoluTextSecondary
        )

        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = BoluTeal,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PlanMetric("90 Days", "Duration")
                Box(Modifier.width(1.dp).height(34.dp).background(BoluWhite.copy(alpha = 0.22f)))
                PlanMetric("15 Mods", "Syllabus")
                Box(Modifier.width(1.dp).height(34.dp).background(BoluWhite.copy(alpha = 0.22f)))
                PlanMetric("20 Min", "Daily")
            }
        }

        Spacer(Modifier.height(20.dp))
        modules.forEachIndexed { idx, mod ->
            val isCompleted = mod.number < activeModuleNum
            val isActive = mod.number == activeModuleNum

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Timeline marker
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(34.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCompleted -> BoluTeal
                                    isActive -> BoluOrange
                                    else -> BoluWhite
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isCompleted -> Icon(
                                Icons.Filled.Check,
                                null,
                                tint = BoluWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            isActive -> Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(BoluWhite)
                            )
                            else -> Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, BoluBorder),
                                color = Color.Transparent,
                                modifier = Modifier.size(24.dp)
                            ) {}
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenModule(mod.number) }
                        .testTag("module_card_${mod.number}"),
                    shape = RoundedCornerShape(16.dp),
                    color = BoluWhite,
                    border = BorderStroke(
                        width = if (isActive) 1.6.dp else 1.dp,
                        color = if (isActive) BoluOrangeBorder else BoluBorder.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MODULE ${mod.number.toString().padStart(2, '0')}",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                color = if (isActive) BoluOrange else BoluTextMuted
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = mod.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isActive || isCompleted) BoluTextPrimary else BoluTextSecondary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when {
                                    isCompleted -> "Completed • ${mod.focusTopic}"
                                    isActive -> "Day ${profile.currentSessionDay.coerceIn(1, 6)} of 6 • 20 min"
                                    else -> "Tap to preview • ${mod.subtitle}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = BoluTextSecondary
                            )
                        }
                        if (isActive) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BoluTeal
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Open",
                                        fontFamily = PoppinsFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = BoluWhite
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        null,
                                        tint = BoluWhite,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun PlanMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = BoluWhite
        )
        Text(
            text = label,
            fontFamily = InterFamily,
            fontSize = 11.sp,
            color = BoluWhite.copy(alpha = 0.8f)
        )
    }
}

// SCREEN 11: Daily 20-Minute Session
@Composable
fun DailySessionScreen(
    moduleNumber: Int,
    dayNumber: Int,
    sessionProgress: SessionProgress?,
    onBack: () -> Unit,
    onOpenStep: (String) -> Unit
) {
    BackHandler { onBack() }

    val completedSteps = sessionProgress?.completedSteps?.toSet() ?: emptySet()
    val doneCount = completedSteps.size.coerceIn(0, 6)
    val steps = listOf(
        Triple("warmup", "Warm-up & Revision", "2 min"),
        Triple("vocab", "Vocabulary Builder", "4 min"),
        Triple("read_speak", "Read & Speak", "3 min"),
        Triple("grammar", "Grammar Bite", "4 min"),
        Triple("sentence", "Sentence Creation", "3 min"),
        Triple("describe", "Describe & Speak", "4 min")
    )
    val nextStepId = steps.firstOrNull { !completedSteps.contains(it.first) }?.first

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoluBackButton(onClick = onBack)
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Module ${moduleNumber.toString().padStart(2, '0')} • Day $dayNumber",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = BoluTeal
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "Daily 20-Min Session",
            style = MaterialTheme.typography.headlineMedium,
            color = BoluTextPrimary
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Session Progress",
                style = MaterialTheme.typography.bodySmall,
                color = BoluTextSecondary
            )
            Text(
                text = "$doneCount / 6 Done",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = BoluTeal
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(BoluCreamAlt)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((doneCount / 6f).coerceAtLeast(0.06f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(BoluTeal)
            )
        }

        Spacer(Modifier.height(20.dp))
        steps.forEachIndexed { idx, (id, title, duration) ->
            val isDone = completedSteps.contains(id)
            val isNext = id == nextStepId
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onOpenStep(id) }
                    .testTag("session_step_$id"),
                shape = RoundedCornerShape(16.dp),
                color = BoluWhite,
                border = BorderStroke(
                    width = if (isNext) 1.6.dp else 1.dp,
                    color = if (isNext) BoluOrangeBorder else BoluBorder.copy(alpha = 0.7f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                when {
                                    isDone -> BoluTeal
                                    isNext -> BoluOrange
                                    else -> BoluCream
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(Icons.Filled.Check, null, tint = BoluWhite, modifier = Modifier.size(18.dp))
                        } else {
                            Text(
                                text = "${idx + 1}",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isNext) BoluWhite else BoluTextPrimary
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = BoluTextPrimary
                        )
                        Text(
                            text = duration,
                            style = MaterialTheme.typography.bodySmall,
                            color = BoluTextSecondary
                        )
                    }
                    Text(
                        text = when {
                            isDone -> "Done"
                            isNext -> "Start →"
                            else -> "→"
                        },
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = when {
                            isDone -> BoluTextSecondary
                            isNext -> BoluOrange
                            else -> BoluTextMuted
                        }
                    )
                }
            }
        }
    }
}

// SCREEN 12: Vocabulary Builder
@Composable
fun VocabularyBuilderScreen(
    audioHelper: AudioSpeechHelper,
    onWordMastered: (id: String, word: String, phonetic: String, marathi: String, example: String) -> Unit,
    onCompleteStep: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val words = CurriculumData.vocabularyBank
    var wordIndex by remember { mutableIntStateOf(0) }
    val item = words[wordIndex]
    var spokenAttempt by remember(wordIndex) { mutableStateOf("") }
    var feedbackMsg by remember(wordIndex) { mutableStateOf<String?>(null) }
    var isListening by remember { mutableStateOf(false) }

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isListening = true
            feedbackMsg = "Listening... say \"${item.word}\""
            audioHelper.startListening(
                onFinalResult = { text ->
                    isListening = false
                    spokenAttempt = text
                    feedbackMsg = if (text.contains(item.word, ignoreCase = true)) {
                        "✓ Great pronunciation! You said \"$text\"."
                    } else {
                        "You said \"$text\". Try stressing \"${item.word}\" clearly."
                    }
                },
                onError = { err ->
                    isListening = false
                    feedbackMsg = err
                }
            )
        } else {
            feedbackMsg = "Microphone permission denied. Tap Play Audio to listen and practice."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoluBackButton(onClick = onBack)
            Text(
                text = "Word ${wordIndex + 1} of ${words.size}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = BoluTeal
            )
            Spacer(Modifier.size(48.dp))
        }

        Spacer(Modifier.height(16.dp))
        BoluCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            elevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (item.usesStationArt) {
                    Image(
                        painter = painterResource(id = R.drawable.vocab_station_card_1797969038141),
                        contentDescription = "Illustration for ${item.word}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BoluTealContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = BoluTeal,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = item.hindiMeaning,
                                fontFamily = InterFamily,
                                fontSize = 14.sp,
                                color = BoluTealDark
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = item.word,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = BoluTeal
                )
                Text(
                    text = item.phonetic,
                    fontFamily = InterFamily,
                    fontSize = 14.sp,
                    color = BoluTextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = item.marathiMeaning,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = BoluOrange
                )

                Spacer(Modifier.height(14.dp))
                Surface(
                    onClick = { audioHelper.speak("${item.word}. ${item.exampleSentence}") },
                    shape = RoundedCornerShape(20.dp),
                    color = BoluTealContainer,
                    modifier = Modifier.testTag("vocab_play_audio_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Play audio",
                            tint = BoluTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Play Audio",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = BoluTeal
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BoluBorder)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "EXAMPLE SENTENCE",
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    color = BoluTextMuted,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "\"${item.exampleSentence}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BoluTextPrimary,
                    modifier = Modifier.fillMaxWidth()
                )

                if (feedbackMsg != null) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (spokenAttempt.contains(item.word, ignoreCase = true)) BoluTealContainer else BoluOrangeContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = feedbackMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (spokenAttempt.contains(item.word, ignoreCase = true)) BoluTealDark else BoluOrange,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                if (isListening) {
                    audioHelper.stopListening()
                    isListening = false
                } else {
                    val granted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        isListening = true
                        feedbackMsg = "Listening... say \"${item.word}\""
                        audioHelper.startListening(
                            onFinalResult = { text ->
                                isListening = false
                                spokenAttempt = text
                                feedbackMsg = if (text.contains(item.word, ignoreCase = true)) {
                                    "✓ Great pronunciation! You said \"$text\"."
                                } else {
                                    "You said \"$text\". Try saying \"${item.word}\" once more."
                                }
                            },
                            onError = { err ->
                                isListening = false
                                feedbackMsg = err
                            }
                        )
                    } else {
                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (isListening) BoluError else BoluOrange),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("vocab_repeat_button")
        ) {
            Icon(if (isListening) Icons.Filled.Stop else Icons.Filled.Mic, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isListening) "Stop Listening" else "Listen & Repeat",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                onWordMastered(item.id, item.word, item.phonetic, item.marathiMeaning, item.exampleSentence)
                if (wordIndex < words.lastIndex) {
                    wordIndex++
                } else {
                    onCompleteStep()
                    onBack()
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("vocab_next_button")
        ) {
            Text(
                text = if (wordIndex < words.lastIndex) "Next Word" else "Finish Vocabulary",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(14.dp))
    }
}

// Interactive Step Views for Warm-up, Read & Speak, Grammar Bite, Sentence Creation AI, Describe & Speak AI
@Composable
fun InteractiveSessionStepScreen(
    stepId: String,
    audioHelper: AudioSpeechHelper,
    sentenceFeedbackState: AsyncUiState<AiSentenceFeedback>,
    describeFeedbackState: AsyncUiState<AiSentenceFeedback>,
    onEvaluateSentences: (String, List<String>) -> Unit,
    onEvaluateDescribe: (String) -> Unit,
    onMarkDone: (grammarScore: Int?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BoluBackButton(onClick = onBack)
            Spacer(Modifier.width(12.dp))
            Text(
                text = when (stepId) {
                    "warmup" -> "Warm-up & Revision"
                    "read_speak" -> "Read & Speak"
                    "grammar" -> "Grammar Bite"
                    "sentence" -> "Sentence Creation (AI)"
                    else -> "Describe & Speak (AI)"
                },
                style = MaterialTheme.typography.titleLarge,
                color = BoluTextPrimary
            )
        }
        Spacer(Modifier.height(16.dp))

        when (stepId) {
            "warmup" -> QuizStepContent(
                questions = CurriculumData.dailyWarmupQuiz,
                onFinish = { score ->
                    onMarkDone(score)
                    onBack()
                }
            )

            "grammar" -> {
                val lesson = CurriculumData.dailyGrammarLesson
                BoluCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = BoluTeal)
                        Spacer(Modifier.height(8.dp))
                        Text(lesson.ruleSummary, style = MaterialTheme.typography.bodyMedium, color = BoluTextPrimary)
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BoluOrangeContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = lesson.marathiComparison,
                                style = MaterialTheme.typography.bodySmall,
                                color = BoluOrange,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        lesson.examples.forEach { ex ->
                            Text("• $ex", style = MaterialTheme.typography.bodySmall, color = BoluTextPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                QuizStepContent(
                    questions = lesson.quiz,
                    onFinish = { score ->
                        onMarkDone(score)
                        onBack()
                    }
                )
            }

            "read_speak" -> {
                val passage = CurriculumData.dailyReadingPassage
                BoluCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("READ ALOUD", fontFamily = InterFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BoluOrange)
                        Spacer(Modifier.height(8.dp))
                        Text(passage, style = MaterialTheme.typography.bodyLarge, color = BoluTextPrimary)
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = { audioHelper.speak(passage) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BoluTeal),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = BoluTeal)
                            Spacer(Modifier.width(8.dp))
                            Text("Listen to Model Reading", color = BoluTeal)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        onMarkDone(null)
                        onBack()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Mark Reading Complete", style = MaterialTheme.typography.labelLarge)
                }
            }

            "sentence" -> {
                var s1 by remember { mutableStateOf("") }
                var s2 by remember { mutableStateOf("") }
                var s3 by remember { mutableStateOf("") }
                BoluCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Create 3 Polite Questions", style = MaterialTheme.typography.titleMedium, color = BoluTeal)
                        Spacer(Modifier.height(4.dp))
                        Text("Our AI Coach will check your grammar and give a Marathi tip.", style = MaterialTheme.typography.bodySmall, color = BoluTextSecondary)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = s1, onValueChange = { s1 = it }, label = { Text("Sentence 1 (Platform)") }, colors = boluTextFieldColors(), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = s2, onValueChange = { s2 = it }, label = { Text("Sentence 2 (Train time)") }, colors = boluTextFieldColors(), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = s3, onValueChange = { s3 = it }, label = { Text("Sentence 3 (Ticket fare)") }, colors = boluTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        val list = listOf(s1, s2, s3).map { it.trim() }.filter { it.isNotEmpty() }
                        if (list.isNotEmpty()) {
                            onEvaluateSentences("Asking polite questions at a railway station", list)
                        }
                    },
                    enabled = listOf(s1, s2, s3).any { it.isNotBlank() } && sentenceFeedbackState !is AsyncUiState.Loading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (sentenceFeedbackState is AsyncUiState.Loading) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = BoluWhite, strokeWidth = 2.dp)
                    } else {
                        Text("Get AI Grammar Feedback", style = MaterialTheme.typography.labelLarge)
                    }
                }
                AiFeedbackCard(sentenceFeedbackState)
            }

            else -> {
                var desc by remember { mutableStateOf("") }
                BoluCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.vocab_station_card_1797969038141),
                            contentDescription = "Scene to describe",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Describe this railway station scene in 2–3 English sentences:", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            placeholder = { Text("I can see a green train stopping at the station...") },
                            minLines = 3,
                            colors = boluTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { if (desc.isNotBlank()) onEvaluateDescribe(desc.trim()) },
                    enabled = desc.isNotBlank() && describeFeedbackState !is AsyncUiState.Loading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoluOrange),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (describeFeedbackState is AsyncUiState.Loading) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = BoluWhite, strokeWidth = 2.dp)
                    } else {
                        Text("Evaluate Description with AI", style = MaterialTheme.typography.labelLarge)
                    }
                }
                AiFeedbackCard(describeFeedbackState)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun QuizStepContent(
    questions: List<com.example.data.model.GrammarQuestion>,
    onFinish: (Int) -> Unit
) {
    var selected by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var submitted by remember { mutableStateOf(false) }

    questions.forEachIndexed { qIdx, q ->
        BoluCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("${qIdx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                q.options.forEachIndexed { oIdx, opt ->
                    val chosen = selected[qIdx] == oIdx
                    val isRight = oIdx == q.correctIndex
                    Surface(
                        onClick = {
                            if (!submitted) {
                                selected = selected + (qIdx to oIdx)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            submitted && isRight -> BoluTealContainer
                            submitted && chosen && !isRight -> BoluErrorContainer
                            chosen -> BoluOrangeContainer
                            else -> BoluCream
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                submitted && isRight -> BoluTeal
                                chosen -> BoluOrange
                                else -> BoluBorder
                            }
                        ),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                            color = BoluTextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (submitted) {
                    Spacer(Modifier.height(4.dp))
                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = BoluTealDark)
                }
            }
        }
    }

    if (!submitted) {
        Button(
            onClick = { submitted = true },
            enabled = selected.size == questions.size,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Check Answers", style = MaterialTheme.typography.labelLarge)
        }
    } else {
        val correct = questions.indices.count { selected[it] == questions[it].correctIndex }
        val pct = ((correct * 100f) / questions.size).toInt()
        Button(
            onClick = { onFinish(pct) },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Complete Step ($pct%)", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AiFeedbackCard(state: AsyncUiState<AiSentenceFeedback>) {
    when (state) {
        is AsyncUiState.Success -> {
            val fb = state.data
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BoluTealContainer,
                border = BorderStroke(1.dp, BoluTeal.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "✓ Score: ${fb.score}/100  •  ${if (fb.isCorrect) "Well Done!" else "Good Effort!"}",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = BoluTeal
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(fb.feedback, style = MaterialTheme.typography.bodySmall, color = BoluTextPrimary)
                    if (fb.correctedSentence.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Polished: \"${fb.correctedSentence}\"",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = BoluTealDark
                        )
                    }
                    if (fb.marathiTip.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(fb.marathiTip, style = MaterialTheme.typography.bodySmall, color = BoluOrange)
                    }
                }
            }
        }
        is AsyncUiState.Error -> {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BoluErrorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(state.message, color = BoluError, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
            }
        }
        else -> {}
    }
}
