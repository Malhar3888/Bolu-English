package com.example.data.ai

import android.util.Log
import com.example.data.content.CurriculumData
import com.example.data.model.AiSentenceFeedback
import com.example.data.model.AiSpeakingTurnResult
import com.example.data.model.AssessmentResult
import com.example.data.model.ChatMessage
import com.example.data.model.EnglishLevel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "BoluAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class BoluAiService {

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "speakingScore" to Schema.integer(description = "Speaking score 0-100 evaluated strictly from the transcript"),
            "strengths" to Schema.array(items = Schema.string(), description = "2-3 concise strengths"),
            "weaknesses" to Schema.array(items = Schema.string(), description = "2-3 concise focus areas"),
            "recommendation" to Schema.string(description = "2-sentence personalized Marathi/Hindi-assisted English roadmap tip")
        )
    )

    private val speakingTurnSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(description = "Short natural tutor reply in English (1-3 sentences) keeping the role-play going"),
            "feedbackTitle" to Schema.string(description = "Short praise or tip headline, e.g., Great Sentence!"),
            "feedbackDetail" to Schema.string(description = "1-2 sentences of clear coaching feedback"),
            "grammarCorrection" to Schema.string(description = "Corrected sentence if needed, or empty string if already correct"),
            "pronunciationScore" to Schema.integer(description = "Estimated fluency/clarity score 40-98 based on transcript quality")
        )
    )

    private val sentenceFeedbackSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer(description = "0-100 score"),
            "isCorrect" to Schema.boolean(description = "Whether the sentence is grammatically sound"),
            "correctedSentence" to Schema.string(description = "Natural corrected version"),
            "feedback" to Schema.string(description = "Short English coaching note"),
            "marathiTip" to Schema.string(description = "Brief helpful Marathi/Hindi explanation tip")
        )
    )

    private fun buildJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val evalPrimary by lazy { buildJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, evaluationSchema) }
    private val evalFallback by lazy { buildJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, evaluationSchema) }

    private val speakingPrimary by lazy { buildJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, speakingTurnSchema) }
    private val speakingFallback by lazy { buildJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, speakingTurnSchema) }

    private val sentencePrimary by lazy { buildJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, sentenceFeedbackSchema) }
    private val sentenceFallback by lazy { buildJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sentenceFeedbackSchema) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Evaluates the calibrated 15-question diagnostic: objective scores are computed strictly
     * from answer keys; Q15 speaking response and qualitative coaching come from Gemini via Firebase AI Logic.
     */
    suspend fun evaluateDiagnostic(
        attemptId: String,
        answersMap: Map<String, Int>,
        speakingTranscript: String,
        studentName: String,
        motherTongue: String,
        onStepChanged: (Int) -> Unit
    ): Result<AssessmentResult> {
        return try {
            onStepChanged(0) // Vocabulary Analysis
            val questions = CurriculumData.diagnosticQuestions

            fun skillPercentage(skill: String): Int {
                val subset = questions.filter { it.skillKey == skill && it.options.isNotEmpty() }
                if (subset.isEmpty()) return 0
                val correct = subset.count { answersMap[it.id] == it.correctOptionIndex }
                return ((correct * 100f) / subset.size).toInt().coerceIn(0, 100)
            }

            val vocabScore = skillPercentage("vocabulary")
            onStepChanged(1) // Grammar Evaluation
            val grammarScore = skillPercentage("grammar")
            onStepChanged(2) // Reading Assessment
            val readingScore = skillPercentage("reading")
            onStepChanged(3) // Listening Analysis
            val listeningScore = skillPercentage("listening")
            onStepChanged(4) // Speaking Evaluation

            val prompt = """
                You are an expert English proficiency assessor for Indian college students.
                Student name: $studentName
                Mother tongue: $motherTongue
                Calibrated objective diagnostic scores (computed from actual answer keys):
                - Vocabulary: $vocabScore%
                - Grammar: $grammarScore%
                - Reading: $readingScore%
                - Listening: $listeningScore%
                Q15 Speaking prompt: "Introduce yourself in 2-4 English sentences (your name, college, course, and one goal)."
                Student speaking transcript: "${speakingTranscript.ifBlank { "(No speaking response provided)" }}"

                Score the student's speaking response realistically from 0 to 100 based solely on the transcript above.
                If no transcript was provided, return a speakingScore between 10 and 25.
                Return 2-3 specific strengths, 2-3 specific weaknesses/focus areas, and a concise 2-sentence recommendation mentioning $motherTongue-assisted practice.
            """.trimIndent()

            val jsonString = runWithFallback(evalPrimary, evalFallback) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) buffer.append(delta)
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI evaluation returned an empty response."))
            }

            onStepChanged(5) // Generating Learning Plan
            val json = JSONObject(jsonString)
            val speakingScore = json.optInt("speakingScore", 35).coerceIn(0, 100)
            val strengthsArr = json.optJSONArray("strengths")
            val strengths = buildList {
                if (strengthsArr != null) {
                    for (i in 0 until strengthsArr.length()) {
                        add(strengthsArr.optString(i))
                    }
                }
            }.filter { it.isNotBlank() }.ifEmpty { listOf("Completed diagnostic test") }

            val weaknessesArr = json.optJSONArray("weaknesses")
            val weaknesses = buildList {
                if (weaknessesArr != null) {
                    for (i in 0 until weaknessesArr.length()) {
                        add(weaknessesArr.optString(i))
                    }
                }
            }.filter { it.isNotBlank() }.ifEmpty { listOf("Daily speaking fluency") }

            val recommendation = json.optString(
                "recommendation",
                "Practice 20 minutes daily with $motherTongue explanations and short speaking drills."
            )

            // Calibrated weighted overall score across the 5 evaluated skills
            val overallScore = (
                vocabScore * 0.22 +
                    grammarScore * 0.28 +
                    readingScore * 0.18 +
                    listeningScore * 0.12 +
                    speakingScore * 0.20
                ).toInt().coerceIn(0, 100)

            val (level, cefr) = when {
                overallScore <= 42 -> EnglishLevel.FOUNDATION.name to "A1"
                overallScore <= 58 -> EnglishLevel.FOUNDATION.name to "A2"
                overallScore <= 78 -> EnglishLevel.BUILDING.name to "B1"
                else -> EnglishLevel.PROFESSIONAL.name to "B2"
            }

            Result.success(
                AssessmentResult(
                    attemptId = attemptId,
                    overallScore = overallScore,
                    level = level,
                    cefrLevel = cefr,
                    vocabularyScore = vocabScore,
                    grammarScore = grammarScore,
                    readingScore = readingScore,
                    listeningScore = listeningScore,
                    speakingScore = speakingScore,
                    strengths = strengths,
                    weaknesses = weaknesses,
                    recommendation = recommendation
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Assessment AI evaluation timed out", e)
            Result.failure(Exception("AI evaluation timed out. Your answers are saved—please tap Retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Assessment AI evaluation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI evaluation failed. Your answers are saved."))
        }
    }

    suspend fun evaluateSentenceCreation(
        topic: String,
        sentences: List<String>,
        motherTongue: String
    ): Result<AiSentenceFeedback> {
        return try {
            val joined = sentences.mapIndexed { idx, s -> "${idx + 1}. $s" }.joinToString("\n")
            val prompt = """
                You are an encouraging English teacher for Indian college students whose mother tongue is $motherTongue.
                Topic: $topic
                Student sentences:
                $joined

                Evaluate grammar, clarity, and naturalness. Provide an overall score (0-100), isCorrect boolean, one improved corrected example sentence, a short English feedback note, and a concise $motherTongue tip.
            """.trimIndent()

            val jsonString = runWithFallback(sentencePrimary, sentenceFallback) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) buffer.append(delta)
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Empty AI response."))
            }
            val json = JSONObject(jsonString)
            Result.success(
                AiSentenceFeedback(
                    score = json.optInt("score", 70).coerceIn(0, 100),
                    isCorrect = json.optBoolean("isCorrect", false),
                    correctedSentence = json.optString("correctedSentence", ""),
                    feedback = json.optString("feedback", "Good effort! Keep practicing clear sentences."),
                    marathiTip = json.optString("marathiTip", "")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Sentence evaluation timed out", e)
            Result.failure(Exception("AI feedback timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Sentence evaluation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Could not evaluate sentences right now."))
        }
    }

    suspend fun sendSpeakingTurn(
        scenario: String,
        studentLevel: EnglishLevel,
        motherTongue: String,
        history: List<ChatMessage>,
        userMessage: String
    ): Result<AiSpeakingTurnResult> {
        return try {
            val transcriptHistory = history.takeLast(8).joinToString("\n") { msg ->
                if (msg.isFromTutor) "Coach: ${msg.text}" else "Student: ${msg.text}"
            }

            val prompt = content("user") {
                text(
                    """
                    You are "Bolu AI Coach", a friendly spoken English tutor for Indian college students ($motherTongue speaker).
                    Student proficiency level: ${studentLevel.displayTitle} (${studentLevel.cefrBand}).
                    Active role-play scenario: $scenario.

                    Adapt difficulty:
                    - Foundation: short, simple everyday sentences and gentle coaching.
                    - Building: intermediate questions encouraging fuller sentences.
                    - Professional: interview/workplace tone with constructive polish.

                    Recent conversation:
                    $transcriptHistory

                    Latest student message: "$userMessage"

                    Respond with:
                    1. reply: Your next natural in-character English tutor message (1-3 short sentences).
                    2. feedbackTitle: Short encouraging badge (e.g., "Great Sentence!", "Nice Effort!", "Small Grammar Tip").
                    3. feedbackDetail: 1 concise sentence praising or guiding the student.
                    4. grammarCorrection: Corrected version if there is a mistake, else empty string.
                    5. pronunciationScore: Realistic fluency/clarity score (45-98) based on grammar, politeness, and completeness.
                    """.trimIndent()
                )
            }

            val jsonString = runWithFallback(speakingPrimary, speakingFallback) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) buffer.append(delta)
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI coach returned an empty reply."))
            }
            val json = JSONObject(jsonString)
            Result.success(
                AiSpeakingTurnResult(
                    reply = json.optString("reply", "Great! Can you tell me more?"),
                    feedbackTitle = json.optString("feedbackTitle", "Good Effort!"),
                    feedbackDetail = json.optString("feedbackDetail", "Keep speaking in full sentences."),
                    grammarCorrection = json.optString("grammarCorrection", ""),
                    pronunciationScore = json.optInt("pronunciationScore", 75).coerceIn(0, 100)
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Speaking coach timed out", e)
            Result.failure(Exception("AI Coach timed out. Please tap send or retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Speaking coach error", e)
            Result.failure(Exception(e.localizedMessage ?: "AI Coach is unavailable right now."))
        }
    }
}
