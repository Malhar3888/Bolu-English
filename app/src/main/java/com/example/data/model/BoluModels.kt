package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EnglishLevel(val displayTitle: String, val badgeText: String, val cefrBand: String) {
    UNASSIGNED("Unassigned", "Not Assessed", "—"),
    FOUNDATION("Foundation", "LEVEL 1 – FOUNDATION", "A1–A2"),
    BUILDING("Building", "LEVEL 2 – BUILDING", "A2–B1"),
    PROFESSIONAL("Professional", "LEVEL 3 – PROFESSIONAL", "B1–B2");

    companion object {
        fun fromRaw(raw: String?): EnglishLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FOUNDATION
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val collegeName: String = "",
    val department: String = "Computer",
    val programType: String = "Diploma",
    val semester: String = "Semester 1",
    val motherTongue: String = "Marathi",
    val explanationLanguage: String = "Marathi (70%)",
    val explanationRatio: Int = 70,
    val learningGoals: List<String> = listOf("Interviews", "Daily Speaking"),
    val role: String = "STUDENT",
    val onboardingCompleted: Boolean = false,
    val assignedLevel: String = EnglishLevel.UNASSIGNED.name,
    val cefrLevel: String = "A1",
    val overallScore: Int = 0,
    val currentModuleIndex: Int = 1,
    val currentSessionDay: Int = 1,
    val dailyStreakDays: Int = 0,
    val wordsLearnedCount: Int = 0,
    val speakingMinutesTotal: Int = 0,
    val totalLearningMinutes: Int = 0,
    val testAverageScore: Int = 0,
    val completedModulesCount: Int = 0,
    val weeklyMinutes: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssessmentAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val status: String = "IN_PROGRESS",
    val currentQuestionIndex: Int = 0,
    val answersMap: Map<String, Int> = emptyMap(),
    val speakingTranscript: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssessmentResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val attemptId: String = "",
    val overallScore: Int = 0,
    val level: String = EnglishLevel.FOUNDATION.name,
    val cefrLevel: String = "A2",
    val vocabularyScore: Int = 0,
    val grammarScore: Int = 0,
    val readingScore: Int = 0,
    val listeningScore: Int = 0,
    val speakingScore: Int = 0,
    val strengths: List<String> = emptyList(),
    val weaknesses: List<String> = emptyList(),
    val recommendation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SessionProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val moduleNumber: Int = 1,
    val dayNumber: Int = 1,
    val completedSteps: List<String> = emptyList(),
    val grammarScore: Int = 0,
    val speakingScore: Int = 0,
    val sessionCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SpeakingSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val scenario: String = "",
    val durationSeconds: Int = 0,
    val messageCount: Int = 0,
    val lastTranscript: String = "",
    val lastFeedback: String = "",
    val averageScore: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearnedWord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val word: String = "",
    val phonetic: String = "",
    val marathiMeaning: String = "",
    val exampleSentence: String = "",
    val mastered: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Static curriculum & interactive session models
enum class QuestionType { MCQ, READING, LISTENING, SPEAKING }

data class DiagnosticQuestion(
    val id: String,
    val number: Int,
    val difficulty: String,
    val category: String,
    val skillKey: String,
    val prompt: String,
    val highlightedWord: String? = null,
    val passageOrAudioText: String? = null,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val type: QuestionType = QuestionType.MCQ
)

data class CurriculumModule(
    val number: Int,
    val title: String,
    val subtitle: String,
    val focusTopic: String,
    val marathiFocus: String,
    val scenario: String
)

data class VocabItem(
    val id: String,
    val word: String,
    val phonetic: String,
    val marathiMeaning: String,
    val hindiMeaning: String,
    val exampleSentence: String,
    val usesStationArt: Boolean = false
)

data class GrammarQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GrammarLesson(
    val title: String,
    val ruleSummary: String,
    val marathiComparison: String,
    val examples: List<String>,
    val quiz: List<GrammarQuestion>
)

data class PracticeModuleInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val scenarioPrompt: String,
    val badge: String
)

data class ChatMessage(
    val id: String,
    val isFromTutor: Boolean,
    val text: String,
    val feedbackBadge: String? = null,
    val feedbackDetail: String? = null,
    val pronunciationScore: Int? = null
)

data class AiSpeakingTurnResult(
    val reply: String,
    val feedbackTitle: String,
    val feedbackDetail: String,
    val grammarCorrection: String,
    val pronunciationScore: Int
)

data class AiSentenceFeedback(
    val score: Int,
    val isCorrect: Boolean,
    val correctedSentence: String,
    val feedback: String,
    val marathiTip: String
)

sealed interface AsyncUiState<out T> {
    data object Idle : AsyncUiState<Nothing>
    data object Loading : AsyncUiState<Nothing>
    data class Success<T>(val data: T) : AsyncUiState<T>
    data class Error(val message: String) : AsyncUiState<Nothing>
}
