package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.BoluAiService
import com.example.data.content.CurriculumData
import com.example.data.model.AiSentenceFeedback
import com.example.data.model.AssessmentResult
import com.example.data.model.AsyncUiState
import com.example.data.model.ChatMessage
import com.example.data.model.EnglishLevel
import com.example.data.model.LearnedWord
import com.example.data.model.SessionProgress
import com.example.data.model.SpeakingSession
import com.example.data.model.UserProfile
import com.example.data.repository.BoluRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class BoluViewModel(
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String,
    private val repository: BoluRepository,
    private val aiService: BoluAiService = BoluAiService()
) : ViewModel() {

    val profileState: StateFlow<AsyncUiState<UserProfile?>> =
        repository.observeProfile(currentUserId)
            .map<UserProfile?, AsyncUiState<UserProfile?>> { AsyncUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(AsyncUiState.Error((fsError ?: error).message ?: "Failed to load profile"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AsyncUiState.Loading)

    val latestResultState: StateFlow<AsyncUiState<AssessmentResult?>> =
        repository.observeLatestAssessmentResult(currentUserId)
            .map<AssessmentResult?, AsyncUiState<AssessmentResult?>> { AsyncUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(AsyncUiState.Error((fsError ?: error).message ?: "Failed to load assessment result"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AsyncUiState.Loading)

    val learnedWordsState: StateFlow<AsyncUiState<List<LearnedWord>>> =
        repository.observeLearnedWords(currentUserId)
            .map<List<LearnedWord>, AsyncUiState<List<LearnedWord>>> { AsyncUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(AsyncUiState.Error((fsError ?: error).message ?: "Failed to load vocabulary"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AsyncUiState.Loading)

    val speakingSessionsState: StateFlow<AsyncUiState<List<SpeakingSession>>> =
        repository.observeSpeakingSessions(currentUserId)
            .map<List<SpeakingSession>, AsyncUiState<List<SpeakingSession>>> { AsyncUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(AsyncUiState.Error((fsError ?: error).message ?: "Failed to load speaking logs"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AsyncUiState.Loading)

    private val activeSessionKey = MutableStateFlow(1 to 1)
    @Suppress("OPT_IN_USAGE")
    val sessionProgressState: StateFlow<SessionProgress?> =
        activeSessionKey.flatMapLatest { (mod, day) ->
            repository.observeSessionProgress(currentUserId, mod, day)
        }.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    // UI action feedback / banner message
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Assessment state
    private var activeAttemptId: String = "att_${UUID.randomUUID().toString().replace("-", "").take(12)}"
    private val _questionIndex = MutableStateFlow(0)
    val questionIndex: StateFlow<Int> = _questionIndex.asStateFlow()

    private val _answersMap = MutableStateFlow<Map<String, Int>>(emptyMap())
    val answersMap: StateFlow<Map<String, Int>> = _answersMap.asStateFlow()

    private val _speakingTranscript = MutableStateFlow("")
    val speakingTranscript: StateFlow<String> = _speakingTranscript.asStateFlow()

    private val _hasResumableAttempt = MutableStateFlow(false)
    val hasResumableAttempt: StateFlow<Boolean> = _hasResumableAttempt.asStateFlow()

    private val _analysisStep = MutableStateFlow(0)
    val analysisStep: StateFlow<Int> = _analysisStep.asStateFlow()

    private val _evaluationState = MutableStateFlow<AsyncUiState<AssessmentResult>>(AsyncUiState.Idle)
    val evaluationState: StateFlow<AsyncUiState<AssessmentResult>> = _evaluationState.asStateFlow()

    // Sentence Creation & Describe & Speak AI feedback
    private val _sentenceFeedbackState = MutableStateFlow<AsyncUiState<AiSentenceFeedback>>(AsyncUiState.Idle)
    val sentenceFeedbackState: StateFlow<AsyncUiState<AiSentenceFeedback>> = _sentenceFeedbackState.asStateFlow()

    private val _describeFeedbackState = MutableStateFlow<AsyncUiState<AiSentenceFeedback>>(AsyncUiState.Idle)
    val describeFeedbackState: StateFlow<AsyncUiState<AiSentenceFeedback>> = _describeFeedbackState.asStateFlow()

    // AI Speaking Coach state
    private val _activeScenario = MutableStateFlow(CurriculumData.speakingScenarios.first())
    val activeScenario = _activeScenario.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isCoachThinking = MutableStateFlow(false)
    val isCoachThinking: StateFlow<Boolean> = _isCoachThinking.asStateFlow()

    private val _coachError = MutableStateFlow<String?>(null)
    val coachError: StateFlow<String?> = _coachError.asStateFlow()

    private val _coachScores = MutableStateFlow<List<Int>>(emptyList())
    private var coachSessionStartMs: Long = 0L

    init {
        viewModelScope.launch {
            repository.ensureInitialProfile(userDisplayName, userEmail)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to sync profile" }
            val existing = repository.loadInProgressAttempt(currentUserId)
            if (existing != null) {
                activeAttemptId = existing.id.ifBlank { activeAttemptId }
                _questionIndex.value = existing.currentQuestionIndex.coerceIn(0, 14)
                _answersMap.value = existing.answersMap
                _speakingTranscript.value = existing.speakingTranscript
                _hasResumableAttempt.value = existing.answersMap.isNotEmpty()
            }
        }
        resetCoachForScenario(CurriculumData.speakingScenarios.first().id)
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun currentProfile(): UserProfile? =
        (profileState.value as? AsyncUiState.Success)?.data

    fun saveOnboarding(
        fullName: String,
        mobileNumber: String,
        collegeName: String,
        department: String,
        programType: String,
        semester: String,
        motherTongue: String,
        explanationLanguage: String,
        explanationRatio: Int,
        learningGoals: List<String>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveOnboardingProfile(
                fullName, mobileNumber, collegeName, department, programType,
                semester, motherTongue, explanationLanguage, explanationRatio, learningGoals
            ).onSuccess {
                onSuccess()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Could not save profile."
            }
        }
    }

    fun updateLanguagePreference(label: String, ratio: Int) {
        viewModelScope.launch {
            repository.updateLanguagePreference(label, ratio)
                .onSuccess { _toastMessage.value = "Language preference updated to $label" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update language" }
        }
    }

    fun updateLearningGoals(goals: List<String>) {
        viewModelScope.launch {
            repository.updateLearningGoals(goals)
                .onSuccess { _toastMessage.value = "Learning goals saved" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update goals" }
        }
    }

    fun startFreshAssessment() {
        activeAttemptId = "att_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        _questionIndex.value = 0
        _answersMap.value = emptyMap()
        _speakingTranscript.value = ""
        _evaluationState.value = AsyncUiState.Idle
        _hasResumableAttempt.value = false
    }

    fun selectAnswer(questionId: String, optionIndex: Int) {
        val updated = _answersMap.value.toMutableMap()
        updated[questionId] = optionIndex
        _answersMap.value = updated
        persistAttemptInBackground()
    }

    fun updateSpeakingTranscript(transcript: String) {
        _speakingTranscript.value = transcript
        persistAttemptInBackground()
    }

    fun goToQuestion(index: Int) {
        val clamped = index.coerceIn(0, CurriculumData.diagnosticQuestions.lastIndex)
        _questionIndex.value = clamped
        persistAttemptInBackground()
    }

    private fun persistAttemptInBackground() {
        val idx = _questionIndex.value
        val ans = _answersMap.value
        val sp = _speakingTranscript.value
        viewModelScope.launch {
            repository.saveActiveAttempt(activeAttemptId, idx, ans, sp)
        }
    }

    fun submitAssessmentForAiEvaluation() {
        val profile = currentProfile()
        val name = profile?.fullName?.ifBlank { "Student" } ?: "Student"
        val motherTongue = profile?.motherTongue?.ifBlank { "Marathi" } ?: "Marathi"
        val answers = _answersMap.value
        val transcript = _speakingTranscript.value

        _evaluationState.value = AsyncUiState.Loading
        _analysisStep.value = 0

        viewModelScope.launch {
            repository.saveActiveAttempt(activeAttemptId, 14, answers, transcript, status = "SUBMITTED")
            aiService.evaluateDiagnostic(
                attemptId = activeAttemptId,
                answersMap = answers,
                speakingTranscript = transcript,
                studentName = name,
                motherTongue = motherTongue,
                onStepChanged = { step -> _analysisStep.value = step }
            ).onSuccess { result ->
                repository.saveAssessmentResult(activeAttemptId, result)
                    .onSuccess {
                        _hasResumableAttempt.value = false
                        _evaluationState.value = AsyncUiState.Success(result)
                    }
                    .onFailure { saveErr ->
                        _evaluationState.value = AsyncUiState.Error(
                            saveErr.localizedMessage ?: "Evaluated, but failed to save result."
                        )
                    }
            }.onFailure { err ->
                _evaluationState.value = AsyncUiState.Error(
                    err.localizedMessage ?: "AI evaluation failed. Your answers are saved."
                )
            }
        }
    }

    fun openModuleSession(moduleNumber: Int, dayNumber: Int) {
        activeSessionKey.value = moduleNumber to dayNumber
        viewModelScope.launch {
            repository.selectActiveModule(moduleNumber)
        }
    }

    fun completeSessionStep(
        moduleNumber: Int,
        dayNumber: Int,
        stepId: String,
        grammarScore: Int? = null,
        speakingScore: Int? = null
    ) {
        viewModelScope.launch {
            repository.markSessionStepComplete(
                moduleNumber = moduleNumber,
                dayNumber = dayNumber,
                stepId = stepId,
                grammarScore = grammarScore,
                speakingScore = speakingScore,
                currentProfile = currentProfile()
            ).onFailure {
                _toastMessage.value = it.localizedMessage ?: "Could not save session progress."
            }
        }
    }

    fun markWordLearned(wordId: String, word: String, phonetic: String, marathiMeaning: String, example: String) {
        viewModelScope.launch {
            repository.saveLearnedWord(wordId, word, phonetic, marathiMeaning, example, currentProfile())
                .onSuccess { _toastMessage.value = "\"$word\" saved to your vocabulary!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save word." }
        }
    }

    fun evaluateSentences(topic: String, sentences: List<String>, moduleNumber: Int, dayNumber: Int) {
        val motherTongue = currentProfile()?.motherTongue ?: "Marathi"
        _sentenceFeedbackState.value = AsyncUiState.Loading
        viewModelScope.launch {
            aiService.evaluateSentenceCreation(topic, sentences, motherTongue)
                .onSuccess { fb ->
                    _sentenceFeedbackState.value = AsyncUiState.Success(fb)
                    completeSessionStep(moduleNumber, dayNumber, "sentence", grammarScore = fb.score)
                }
                .onFailure { err ->
                    _sentenceFeedbackState.value = AsyncUiState.Error(err.localizedMessage ?: "Evaluation failed")
                }
        }
    }

    fun evaluateDescribeSpeak(description: String, moduleNumber: Int, dayNumber: Int) {
        val motherTongue = currentProfile()?.motherTongue ?: "Marathi"
        _describeFeedbackState.value = AsyncUiState.Loading
        viewModelScope.launch {
            aiService.evaluateSentenceCreation(
                topic = "Describe a railway station scene clearly in English",
                sentences = listOf(description),
                motherTongue = motherTongue
            ).onSuccess { fb ->
                _describeFeedbackState.value = AsyncUiState.Success(fb)
                completeSessionStep(moduleNumber, dayNumber, "describe", speakingScore = fb.score)
            }.onFailure { err ->
                _describeFeedbackState.value = AsyncUiState.Error(err.localizedMessage ?: "Evaluation failed")
            }
        }
    }

    fun resetCoachForScenario(scenarioId: String) {
        val scenario = CurriculumData.speakingScenarios.firstOrNull { it.id == scenarioId }
            ?: CurriculumData.speakingScenarios.first()
        _activeScenario.value = scenario
        val studentName = currentProfile()?.fullName?.substringBefore(" ")?.ifBlank { "there" } ?: "there"
        val opener = when (scenario.id) {
            "railway" -> "Hello $studentName! Imagine you are at a railway station. Ask me where the Pune train stops."
            "interview" -> "Welcome $studentName! Please introduce yourself in 2–3 sentences as if this is a campus interview."
            "viva" -> "Good morning $studentName. Tell me briefly about your favorite college project and what it does."
            "gd" -> "Hi $studentName! Our GD topic is: Will AI help students learn faster? Share your opening opinion."
            "canteen" -> "Hey $studentName! Welcome to the college canteen. What would you like to order today?"
            "email" -> "Hi $studentName! Tell me why you need leave so we can draft a polite email to your HOD together."
            else -> "Hello $studentName! Let's practice English together. Tell me about your day."
        }
        _chatMessages.value = listOf(
            ChatMessage(id = UUID.randomUUID().toString(), isFromTutor = true, text = opener)
        )
        _coachError.value = null
        _coachScores.value = emptyList()
        coachSessionStartMs = System.currentTimeMillis()
    }

    fun sendCoachMessage(text: String, onTutorReply: (String) -> Unit = {}) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isCoachThinking.value) return
        val historySnapshot = _chatMessages.value
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), isFromTutor = false, text = trimmed)
        _chatMessages.value = historySnapshot + userMsg
        _isCoachThinking.value = true
        _coachError.value = null

        val profile = currentProfile()
        val level = EnglishLevel.fromRaw(profile?.assignedLevel)
        val motherTongue = profile?.motherTongue ?: "Marathi"

        viewModelScope.launch {
            aiService.sendSpeakingTurn(
                scenario = _activeScenario.value.title,
                studentLevel = level,
                motherTongue = motherTongue,
                history = historySnapshot,
                userMessage = trimmed
            ).onSuccess { turn ->
                val coachMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isFromTutor = true,
                    text = turn.reply,
                    feedbackBadge = "${turn.feedbackTitle} Pronunciation: ${turn.pronunciationScore}%",
                    feedbackDetail = buildString {
                        append(turn.feedbackDetail)
                        if (turn.grammarCorrection.isNotBlank() && !turn.grammarCorrection.equals(trimmed, ignoreCase = true)) {
                            append("\nBetter: \"${turn.grammarCorrection}\"")
                        }
                    },
                    pronunciationScore = turn.pronunciationScore
                )
                _chatMessages.value = _chatMessages.value + coachMsg
                _coachScores.value = _coachScores.value + turn.pronunciationScore
                _isCoachThinking.value = false
                onTutorReply(turn.reply)
            }.onFailure { err ->
                _isCoachThinking.value = false
                _coachError.value = err.localizedMessage ?: "AI Coach could not respond. Please retry."
            }
        }
    }

    fun endAndSaveCoachSession() {
        val messages = _chatMessages.value
        val userTurns = messages.filter { !it.isFromTutor }
        if (userTurns.isEmpty()) {
            _toastMessage.value = "Session ended."
            return
        }
        val scores = _coachScores.value
        val avgScore = if (scores.isEmpty()) 0 else scores.average().toInt()
        val durationSec = ((System.currentTimeMillis() - coachSessionStartMs) / 1000L).toInt().coerceAtLeast(30)
        val lastFeedback = messages.lastOrNull { it.feedbackDetail != null }?.feedbackDetail.orEmpty()

        viewModelScope.launch {
            repository.saveSpeakingSession(
                scenario = _activeScenario.value.title,
                durationSeconds = durationSec,
                messageCount = messages.size,
                lastTranscript = userTurns.last().text,
                lastFeedback = lastFeedback,
                averageScore = avgScore,
                currentProfile = currentProfile()
            ).onSuccess {
                _toastMessage.value = "Speaking session saved! Avg fluency: $avgScore%"
                resetCoachForScenario(_activeScenario.value.id)
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Could not save speaking session."
            }
        }
    }
}
