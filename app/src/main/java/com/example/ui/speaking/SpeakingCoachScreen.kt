package com.example.ui.speaking

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.AudioSpeechHelper
import com.example.data.content.CurriculumData
import com.example.data.model.ChatMessage
import com.example.data.model.PracticeModuleInfo
import com.example.ui.components.BoluCard
import com.example.ui.onboarding.boluTextFieldColors
import com.example.ui.theme.BoluBorder
import com.example.ui.theme.BoluCream
import com.example.ui.theme.BoluError
import com.example.ui.theme.BoluErrorContainer
import com.example.ui.theme.BoluOrange
import com.example.ui.theme.BoluTeal
import com.example.ui.theme.BoluTealContainer
import com.example.ui.theme.BoluTealDark
import com.example.ui.theme.BoluTealLight
import com.example.ui.theme.BoluTextPrimary
import com.example.ui.theme.BoluTextSecondary
import com.example.ui.theme.BoluWhite
import com.example.ui.theme.InterFamily
import com.example.ui.theme.PoppinsFamily
import kotlinx.coroutines.delay

// SCREEN 13: AI Speaking Coach + Practice Hub (8 independent practice modules)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeakingCoachScreen(
    activeScenario: PracticeModuleInfo,
    messages: List<ChatMessage>,
    isThinking: Boolean,
    errorMsg: String?,
    audioHelper: AudioSpeechHelper,
    onSelectScenario: (String) -> Unit,
    onSendMessage: (String, (String) -> Unit) -> Unit,
    onEndSession: () -> Unit,
    onOpenVocabBuilder: () -> Unit,
    onOpenGrammarSession: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var composerText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    var showPracticeHub by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (isRecording) {
                delay(1000L)
                recordingSeconds++
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isRecording = true
            voiceStatus = null
            audioHelper.startListening(
                onPartialResult = { composerText = it },
                onFinalResult = { spoken ->
                    isRecording = false
                    composerText = ""
                    onSendMessage(spoken) { reply -> audioHelper.speak(reply) }
                },
                onError = { err ->
                    isRecording = false
                    voiceStatus = err
                }
            )
        } else {
            voiceStatus = "Microphone permission is needed for voice speaking. You can also type below."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BoluCream)
    ) {
        // Coach Header (matching Screen 13)
        Surface(
            color = BoluWhite,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(BoluTeal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = BoluOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bolu AI Coach",
                            style = MaterialTheme.typography.titleMedium,
                            color = BoluTextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(BoluTealLight)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Online • ${activeScenario.title}",
                                fontFamily = InterFamily,
                                fontSize = 11.sp,
                                color = BoluTeal
                            )
                        }
                    }

                    Surface(
                        onClick = onEndSession,
                        shape = RoundedCornerShape(12.dp),
                        color = BoluErrorContainer,
                        modifier = Modifier.testTag("coach_end_button")
                    ) {
                        Text(
                            text = "End",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = BoluError
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { showPracticeHub = true },
                        shape = RoundedCornerShape(16.dp),
                        color = BoluOrange,
                        modifier = Modifier.testTag("practice_hub_button")
                    ) {
                        Text(
                            text = "8 Modules",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = BoluWhite
                        )
                    }
                    CurriculumData.speakingScenarios.forEach { scenario ->
                        val selected = scenario.id == activeScenario.id
                        Surface(
                            onClick = { onSelectScenario(scenario.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) BoluTealContainer else BoluCream,
                            border = BorderStroke(1.dp, if (selected) BoluTeal else BoluBorder)
                        ) {
                            Text(
                                text = scenario.title,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontFamily = InterFamily,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 12.sp,
                                color = if (selected) BoluTeal else BoluTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Chat List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isFromTutor) Alignment.Start else Alignment.End
                ) {
                    if (msg.feedbackBadge != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BoluTealContainer,
                            border = BorderStroke(1.dp, BoluTeal.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "✓ ${msg.feedbackBadge}",
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = BoluTeal
                                )
                                if (!msg.feedbackDetail.isNullOrBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = msg.feedbackDetail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BoluTealDark
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isFromTutor) 4.dp else 16.dp,
                            bottomEnd = if (msg.isFromTutor) 16.dp else 4.dp
                        ),
                        color = if (msg.isFromTutor) BoluWhite else BoluTeal,
                        shadowElevation = 1.dp,
                        border = if (msg.isFromTutor) BorderStroke(1.dp, BoluBorder) else null,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (msg.isFromTutor) "AI Tutor" else "You",
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = if (msg.isFromTutor) BoluTeal else BoluWhite.copy(alpha = 0.8f)
                                )
                                if (msg.isFromTutor) {
                                    Spacer(Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { audioHelper.speak(msg.text) },
                                        modifier = Modifier.testTag("coach_tts_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Speak tutor message",
                                            tint = BoluTeal,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isFromTutor) BoluTextPrimary else BoluWhite
                            )
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(16.dp), color = BoluTeal, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Bolu AI Coach is thinking...", style = MaterialTheme.typography.bodySmall, color = BoluTextSecondary)
                    }
                }
            }

            if (errorMsg != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BoluErrorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(errorMsg, color = BoluError, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }

        // Bottom Recording & Text Dock (matching Screen 13)
        Surface(
            color = BoluWhite,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, BoluBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isRecording) {
                    val mins = (recordingSeconds / 60).toString().padStart(2, '0')
                    val secs = (recordingSeconds % 60).toString().padStart(2, '0')
                    Text(
                        text = "● Recording... $mins:$secs",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = BoluOrange
                    )
                    Spacer(Modifier.height(6.dp))
                    AudioWaveformBars()
                    Spacer(Modifier.height(8.dp))
                } else if (voiceStatus != null) {
                    Text(
                        text = voiceStatus.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = BoluOrange,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = composerText,
                        onValueChange = { composerText = it },
                        placeholder = { Text("Speak or type your reply...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = boluTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("coach_text_input")
                    )

                    if (composerText.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = BoluTeal,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val msg = composerText
                                    composerText = ""
                                    onSendMessage(msg) { reply -> audioHelper.speak(reply) }
                                },
                                modifier = Modifier.testTag("coach_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = BoluWhite, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (isRecording) BoluError else BoluOrange,
                        modifier = Modifier.size(50.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (isRecording) {
                                    audioHelper.stopListening()
                                    isRecording = false
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        isRecording = true
                                        voiceStatus = null
                                        audioHelper.startListening(
                                            onPartialResult = { composerText = it },
                                            onFinalResult = { spoken ->
                                                isRecording = false
                                                composerText = ""
                                                onSendMessage(spoken) { reply -> audioHelper.speak(reply) }
                                            },
                                            onError = { err ->
                                                isRecording = false
                                                voiceStatus = err
                                            }
                                        )
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("coach_mic_button")
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = if (isRecording) "Stop recording" else "Speak",
                                tint = BoluWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPracticeHub) {
        ModalBottomSheet(
            onDismissRequest = { showPracticeHub = false },
            containerColor = BoluCream
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "8 Practice Modules",
                    style = MaterialTheme.typography.titleLarge,
                    color = BoluTextPrimary
                )
                Spacer(Modifier.height(12.dp))
                CurriculumData.practiceHubModules.forEach { mod ->
                    BoluCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable {
                                showPracticeHub = false
                                when (mod.id) {
                                    "vocab" -> onOpenVocabBuilder()
                                    "grammar" -> onOpenGrammarSession()
                                    else -> onSelectScenario(mod.scenarioPrompt)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mod.title, style = MaterialTheme.typography.titleSmall)
                                Text(mod.subtitle, style = MaterialTheme.typography.bodySmall, color = BoluTextSecondary)
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = BoluTealContainer) {
                                Text(
                                    mod.badge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontFamily = PoppinsFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BoluTeal
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AudioWaveformBars() {
    val transition = rememberInfiniteTransition(label = "wave")
    val barMultipliers = listOf(0.45f, 0.9f, 0.6f, 1.0f, 0.7f, 0.95f, 0.5f, 0.8f, 0.4f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(26.dp)
    ) {
        barMultipliers.forEachIndexed { idx, base ->
            val anim by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = base,
                animationSpec = infiniteRepeatable(
                    animation = tween(380 + idx * 60),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "wave_bar_$idx"
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((24.dp * anim).coerceAtLeast(6.dp))
                    .clip(RoundedCornerShape(3.dp))
                    .background(BoluTeal)
            )
        }
    }
}
