package com.example.ui.assessment

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.core.AudioSpeechHelper
import com.example.data.content.CurriculumData
import com.example.data.model.AssessmentResult
import com.example.data.model.AsyncUiState
import com.example.data.model.EnglishLevel
import com.example.data.model.QuestionType
import com.example.ui.components.BoluBackButton
import com.example.ui.components.BoluCard
import com.example.ui.components.ScoreRingChart
import com.example.ui.components.SkillProgressBar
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
import com.example.ui.theme.BoluTealLight
import com.example.ui.theme.BoluTealSoftBg
import com.example.ui.theme.BoluTextMuted
import com.example.ui.theme.BoluTextPrimary
import com.example.ui.theme.BoluTextSecondary
import com.example.ui.theme.BoluWhite
import com.example.ui.theme.InterFamily
import com.example.ui.theme.PoppinsFamily

// SCREEN 05: Assessment Introduction
@Composable
fun AssessmentIntroScreen(
    hasResumableAttempt: Boolean,
    onBack: (() -> Unit)?,
    onStartFresh: () -> Unit,
    onResume: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                if (onBack != null) BoluBackButton(onClick = onBack)
                else Spacer(Modifier.size(48.dp))
            }

            Spacer(Modifier.height(16.dp))
            Image(
                painter = painterResource(id = R.drawable.assessment_intro_art_1797969037968),
                contentDescription = "Placement test illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(190.dp)
                    .clip(CircleShape)
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = "FREE PLACEMENT TEST",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = BoluOrange
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Let's Discover Your\nEnglish Level!",
                style = MaterialTheme.typography.headlineLarge,
                color = BoluTextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Take a calibrated 15-question test so our AI can build your exact 90-day learning roadmap.",
                style = MaterialTheme.typography.bodyMedium,
                color = BoluTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IntroStatCard("15", "Questions", BoluTeal, Modifier.weight(1f))
                IntroStatCard("10–15 min", "Duration", BoluOrange, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IntroStatCard("Basic → Adv", "Calibrated Level", BoluTeal, Modifier.weight(1f))
                IntroStatCard("AI Coach", "Smart Analysis", BoluTealLight, Modifier.weight(1f))
            }

            Spacer(Modifier.height(28.dp))
            if (hasResumableAttempt) {
                Button(
                    onClick = onResume,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("resume_assessment_button")
                ) {
                    Text("Resume Assessment", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onStartFresh,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BoluTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Start Fresh Test", color = BoluTeal, style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = onStartFresh,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_assessment_button")
                ) {
                    Text("Start Assessment", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun IntroStatCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    BoluCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = color
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = BoluTextSecondary
            )
        }
    }
}

// SCREEN 06: One Assessment Question Per Screen
@Composable
fun AssessmentQuestionScreen(
    questionIndex: Int,
    answersMap: Map<String, Int>,
    speakingTranscript: String,
    audioHelper: AudioSpeechHelper,
    onSelectAnswer: (String, Int) -> Unit,
    onSpeakingTranscriptChange: (String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val questions = CurriculumData.diagnosticQuestions
    val q = questions[questionIndex.coerceIn(0, questions.lastIndex)]
    val selectedOption = answersMap[q.id]
    val progress = (questionIndex + 1f) / questions.size.toFloat()

    var isListening by remember { mutableStateOf(false) }
    var voiceNotice by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isListening = true
            voiceNotice = "Listening... speak clearly in English."
            audioHelper.startListening(
                onPartialResult = { partial -> onSpeakingTranscriptChange(partial) },
                onFinalResult = { text ->
                    isListening = false
                    voiceNotice = "Recorded!"
                    onSpeakingTranscriptChange(text)
                },
                onError = { err ->
                    isListening = false
                    voiceNotice = err
                }
            )
        } else {
            voiceNotice = "Microphone permission denied. You can type your introduction below."
        }
    }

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
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BoluBackButton(onClick = onExit, contentDescription = "Exit assessment")
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "English Assessment",
                        style = MaterialTheme.typography.titleMedium,
                        color = BoluTextPrimary
                    )
                    Text(
                        text = "Question ${q.number.toString().padStart(2, '0')} / ${questions.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BoluTextSecondary
                    )
                }
                Spacer(Modifier.size(48.dp))
            }

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(BoluCreamAlt)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BoluTeal)
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BoluTealContainer
                ) {
                    Text(
                        text = "• ${q.difficulty}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = BoluTeal
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = q.category,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = BoluOrange
                )
            }

            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Question card
                BoluCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = if (q.type == QuestionType.SPEAKING) "SPEAK OR TYPE" else "SELECT ONE ANSWER",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            color = BoluTextMuted
                        )
                        Spacer(Modifier.height(10.dp))

                        val annotated = buildAnnotatedString {
                            append(q.prompt)
                            if (q.highlightedWord != null) {
                                append(" ")
                                withStyle(
                                    SpanStyle(
                                        color = BoluTeal,
                                        textDecoration = TextDecoration.Underline,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(q.highlightedWord)
                                }
                                append(".")
                            }
                        }
                        Text(
                            text = annotated,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 28.sp,
                            color = BoluTextPrimary
                        )

                        if (q.type == QuestionType.READING && q.passageOrAudioText != null) {
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BoluCream,
                                border = BorderStroke(1.dp, BoluBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = q.passageOrAudioText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BoluTextPrimary,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        if (q.type == QuestionType.LISTENING && q.passageOrAudioText != null) {
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                onClick = { audioHelper.speak(q.passageOrAudioText) },
                                shape = RoundedCornerShape(14.dp),
                                color = BoluTealContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("listen_audio_button")
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Play audio prompt",
                                        tint = BoluTeal
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Play Listening Announcement",
                                        fontFamily = PoppinsFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = BoluTeal
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (q.type == QuestionType.SPEAKING) {
                    BoluCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = q.passageOrAudioText.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = BoluTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(14.dp))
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
                                            voiceNotice = "Listening... speak clearly in English."
                                            audioHelper.startListening(
                                                onPartialResult = { onSpeakingTranscriptChange(it) },
                                                onFinalResult = {
                                                    isListening = false
                                                    voiceNotice = "Voice captured!"
                                                    onSpeakingTranscriptChange(it)
                                                },
                                                onError = {
                                                    isListening = false
                                                    voiceNotice = it
                                                }
                                            )
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isListening) BoluError else BoluOrange
                                ),
                                modifier = Modifier
                                    .size(72.dp)
                                    .testTag("assessment_mic_button")
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                    contentDescription = if (isListening) "Stop recording" else "Start recording",
                                    modifier = Modifier.size(30.dp),
                                    tint = BoluWhite
                                )
                            }
                            if (voiceNotice != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = voiceNotice.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BoluOrange
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(
                                value = speakingTranscript,
                                onValueChange = onSpeakingTranscriptChange,
                                placeholder = { Text("Your spoken response will appear here, or type it directly...") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                colors = boluTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("speaking_transcript_input")
                            )
                        }
                    }
                } else {
                    val letters = listOf("A", "B", "C", "D")
                    q.options.forEachIndexed { idx, opt ->
                        val isSelected = selectedOption == idx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clickable { onSelectAnswer(q.id, idx) }
                                .testTag("option_${q.id}_$idx"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) BoluTealSoftBg else BoluWhite,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) BoluTeal else BoluBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) BoluTeal else BoluCream,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = letters.getOrElse(idx) { "${idx + 1}" },
                                            fontFamily = PoppinsFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (isSelected) BoluWhite else BoluTextPrimary
                                        )
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = opt,
                                    fontFamily = InterFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 15.sp,
                                    color = if (isSelected) BoluTeal else BoluTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) BoluTeal else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(BoluWhite)
                                        )
                                    } else {
                                        Surface(
                                            shape = CircleShape,
                                            border = BorderStroke(1.5.dp, BoluBorder),
                                            color = Color.Transparent,
                                            modifier = Modifier.size(20.dp)
                                        ) {}
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = questionIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (questionIndex > 0) BoluBorder else BoluBorder.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("assessment_prev_button")
                ) {
                    Text(
                        text = "Previous",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = if (questionIndex > 0) BoluTextPrimary else BoluTextMuted
                    )
                }

                val isLast = questionIndex == questions.lastIndex
                val canAdvance = if (q.type == QuestionType.SPEAKING) true else selectedOption != null
                Button(
                    onClick = { if (isLast) onSubmit() else onNext() },
                    enabled = canAdvance,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(52.dp)
                        .testTag(if (isLast) "assessment_submit_button" else "assessment_next_button")
                ) {
                    Text(
                        text = if (isLast) "Analyse Skills" else "Next Question",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// SCREEN 07: AI Analysis Loading
@Composable
fun AiAnalysisLoadingScreen(
    activeStepIndex: Int,
    evaluationState: AsyncUiState<AssessmentResult>,
    onRetry: () -> Unit,
    onViewResults: () -> Unit
) {
    val steps = listOf(
        "Vocabulary Analysis",
        "Grammar Evaluation",
        "Reading Assessment",
        "Listening Analysis",
        "Speaking Evaluation",
        "Generating Learning Plan"
    )
    val transition = rememberInfiniteTransition(label = "ai_ring")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_angle"
    )
    val isDone = evaluationState is AsyncUiState.Success
    val errorMsg = (evaluationState as? AsyncUiState.Error)?.message

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                Canvas(
                    modifier = Modifier
                        .size(116.dp)
                        .rotate(if (isDone) 0f else angle)
                ) {
                    val strokePx = 6.dp.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    drawArc(
                        color = BoluCreamAlt,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(strokePx, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = BoluTeal,
                        startAngle = -90f,
                        sweepAngle = if (isDone) 360f else 150f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(strokePx, cap = StrokeCap.Round)
                    )
                    if (!isDone) {
                        drawArc(
                            color = BoluOrange,
                            startAngle = 90f,
                            sweepAngle = 80f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(BoluTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = BoluWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = if (isDone) "Analysis Complete!" else "Analysing Your\nEnglish Skills...",
                style = MaterialTheme.typography.headlineMedium,
                color = BoluTextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Our AI is preparing your personalized 90-day Marathi-assisted plan.",
                style = MaterialTheme.typography.bodyMedium,
                color = BoluTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))
            steps.forEachIndexed { idx, label ->
                val completed = isDone || idx < activeStepIndex
                val active = !isDone && errorMsg == null && idx == activeStepIndex
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = BoluWhite,
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) BoluTeal else BoluBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            fontFamily = InterFamily,
                            fontWeight = if (active || completed) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 14.sp,
                            color = if (active || completed) BoluTextPrimary else BoluTextMuted
                        )
                        when {
                            completed -> Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(BoluTeal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Check, null, tint = BoluWhite, modifier = Modifier.size(14.dp))
                            }
                            active -> CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = BoluTeal,
                                strokeWidth = 2.dp
                            )
                            else -> Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, BoluBorder),
                                color = Color.Transparent,
                                modifier = Modifier.size(22.dp)
                            ) {}
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BoluErrorContainer,
                    border = BorderStroke(1.dp, BoluError.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = BoluError
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoluOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("retry_evaluation_button")
                ) {
                    Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Retry AI Evaluation", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onViewResults,
                    enabled = isDone,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("view_results_button")
                ) {
                    Text("View My Results", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// SCREEN 08: Assessment Result
@Composable
fun AssessmentResultScreen(
    firstName: String,
    motherTongue: String,
    result: AssessmentResult,
    onViewPlan: () -> Unit
) {
    val level = EnglishLevel.fromRaw(result.level)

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
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ASSESSMENT COMPLETE",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = BoluOrange
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Congratulations, ${firstName.ifBlank { "Student" }}!",
                style = MaterialTheme.typography.headlineMedium,
                color = BoluTextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BoluTeal
            ) {
                Text(
                    text = "${level.badgeText}  •  ${result.cefrLevel}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = BoluWhite
                )
            }

            Spacer(Modifier.height(20.dp))
            BoluCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScoreRingChart(scorePercent = result.overallScore, label = "Overall")
                    Spacer(Modifier.width(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Great Starting Point!",
                            style = MaterialTheme.typography.titleMedium,
                            color = BoluTextPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = result.recommendation.ifBlank {
                                "You'll start ${level.displayTitle} with $motherTongue guidance and daily speaking drills."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = BoluTextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            BoluCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "5-Skill Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        color = BoluTextPrimary
                    )
                    Spacer(Modifier.height(14.dp))
                    val skills = listOf(
                        "Vocabulary" to result.vocabularyScore,
                        "Grammar" to result.grammarScore,
                        "Reading" to result.readingScore,
                        "Listening" to result.listeningScore,
                        "Speaking" to result.speakingScore
                    )
                    skills.forEachIndexed { idx, (label, score) ->
                        SkillProgressBar(
                            label = label,
                            percent = score,
                            color = if (score >= 52) BoluTeal else BoluOrange
                        )
                        if (idx < skills.lastIndex) Spacer(Modifier.height(12.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BoluTealContainer,
                    border = BorderStroke(1.dp, BoluTeal.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "✓ Strengths",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BoluTeal
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = result.strengths.joinToString("\n• ", prefix = "• "),
                            style = MaterialTheme.typography.bodySmall,
                            color = BoluTextPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BoluOrangeContainer,
                    border = BorderStroke(1.dp, BoluOrangeBorder.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "↗ Focus Areas",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BoluOrange
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = result.weaknesses.joinToString("\n• ", prefix = "• "),
                            style = MaterialTheme.typography.bodySmall,
                            color = BoluTextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onViewPlan,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BoluTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("view_learning_plan_button")
            ) {
                Text("View My Learning Plan", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
