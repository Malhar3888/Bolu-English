package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AssessmentAttempt
import com.example.data.model.AssessmentResult
import com.example.data.model.EnglishLevel
import com.example.data.model.LearnedWord
import com.example.data.model.SessionProgress
import com.example.data.model.SpeakingSession
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class BoluRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLatestAssessmentResult(uid: String): Flow<AssessmentResult?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid/assessmentResults"
        emitAll(
            userDoc(uid).collection("assessmentResults")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(1)
                .snapshots()
                .map { snap ->
                    snap.documents.firstOrNull()?.toObject(
                        AssessmentResult::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSessionProgress(uid: String, moduleNumber: Int, dayNumber: Int): Flow<SessionProgress?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val docId = "m${moduleNumber}_d${dayNumber}"
        val path = "users/$uid/sessionProgress/$docId"
        emitAll(
            userDoc(uid).collection("sessionProgress").document(docId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(
                        SessionProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLearnedWords(uid: String): Flow<List<LearnedWord>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/learnedWords"
        emitAll(
            userDoc(uid).collection("learnedWords")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        LearnedWord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSpeakingSessions(uid: String): Flow<List<SpeakingSession>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/speakingSessions"
        emitAll(
            userDoc(uid).collection("speakingSessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SpeakingSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureInitialProfile(
        displayName: String,
        email: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "users/$uid"
        return try {
            val docRef = userDoc(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.ifBlank { email.substringBefore("@").ifBlank { "Student" } }.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to safeName,
                    "email" to email.take(200),
                    "role" to "STUDENT",
                    "onboardingCompleted" to false,
                    "assignedLevel" to EnglishLevel.UNASSIGNED.name,
                    "cefrLevel" to "A1",
                    "overallScore" to 0,
                    "currentModuleIndex" to 1,
                    "currentSessionDay" to 1,
                    "dailyStreakDays" to 1,
                    "wordsLearnedCount" to 0,
                    "speakingMinutesTotal" to 0,
                    "totalLearningMinutes" to 0,
                    "testAverageScore" to 0,
                    "completedModulesCount" to 0,
                    "weeklyMinutes" to listOf(0, 0, 0, 0, 0, 0, 0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveOnboardingProfile(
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
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val validName = fullName.trim().take(120)
            require(validName.isNotEmpty()) { "Full name is required." }

            val updates = mapOf(
                "fullName" to validName,
                "mobileNumber" to mobileNumber.trim().take(30),
                "collegeName" to collegeName.trim().take(180),
                "department" to department.trim().take(100),
                "programType" to if (programType in listOf("Diploma", "Engineering", "Other")) programType else "Diploma",
                "semester" to semester.trim().take(40),
                "motherTongue" to if (motherTongue in listOf("Marathi", "Hindi", "Other")) motherTongue else "Marathi",
                "explanationLanguage" to explanationLanguage.trim().take(60),
                "explanationRatio" to explanationRatio.coerceIn(0, 100),
                "learningGoals" to learningGoals.take(10),
                "onboardingCompleted" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLanguagePreference(languageLabel: String, ratio: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            userDoc(uid).update(
                mapOf(
                    "explanationLanguage" to languageLabel.take(60),
                    "explanationRatio" to ratio.coerceIn(0, 100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLearningGoals(goals: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            userDoc(uid).update(
                mapOf(
                    "learningGoals" to goals.take(10),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveActiveAttempt(
        attemptId: String,
        currentQuestionIndex: Int,
        answersMap: Map<String, Int>,
        speakingTranscript: String,
        status: String = "IN_PROGRESS"
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/assessmentAttempts/$attemptId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("assessmentAttempts").document(attemptId)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "status" to status,
                    "currentQuestionIndex" to currentQuestionIndex.coerceIn(0, 14),
                    "answersMap" to answersMap,
                    "speakingTranscript" to speakingTranscript.take(4000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else if (snap.getString("status") != "EVALUATED") {
                val updates = mapOf(
                    "status" to status,
                    "currentQuestionIndex" to currentQuestionIndex.coerceIn(0, 14),
                    "answersMap" to answersMap,
                    "speakingTranscript" to speakingTranscript.take(4000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun loadInProgressAttempt(uid: String): AssessmentAttempt? {
        return try {
            val snap = userDoc(uid).collection("assessmentAttempts")
                .whereEqualTo("status", "IN_PROGRESS")
                .limit(1)
                .get()
                .await()
            snap.documents.firstOrNull()?.toObject(
                AssessmentAttempt::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/$uid/assessmentAttempts")
            null
        }
    }

    suspend fun saveAssessmentResult(
        attemptId: String,
        result: AssessmentResult
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/assessmentResults"
        return try {
            val uid = requireUserId()
            val resRef = userDoc(uid).collection("assessmentResults").document()
            docPath = resRef.path
            val payload = mapOf(
                "userId" to uid,
                "attemptId" to attemptId,
                "overallScore" to result.overallScore.coerceIn(0, 100),
                "level" to result.level,
                "cefrLevel" to result.cefrLevel.take(16),
                "vocabularyScore" to result.vocabularyScore.coerceIn(0, 100),
                "grammarScore" to result.grammarScore.coerceIn(0, 100),
                "readingScore" to result.readingScore.coerceIn(0, 100),
                "listeningScore" to result.listeningScore.coerceIn(0, 100),
                "speakingScore" to result.speakingScore.coerceIn(0, 100),
                "strengths" to result.strengths.take(10),
                "weaknesses" to result.weaknesses.take(10),
                "recommendation" to result.recommendation.take(1500),
                "createdAt" to FieldValue.serverTimestamp()
            )
            resRef.set(payload).await()

            // Mark attempt evaluated
            val attemptRef = userDoc(uid).collection("assessmentAttempts").document(attemptId)
            val attemptSnap = attemptRef.get().await()
            if (attemptSnap.exists() && attemptSnap.getString("status") != "EVALUATED") {
                attemptRef.update(
                    mapOf(
                        "status" to "EVALUATED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Update profile with assigned level & initial score
            val recommendedModule = when (result.level) {
                EnglishLevel.FOUNDATION.name -> 1
                EnglishLevel.BUILDING.name -> 1
                else -> 1
            }
            userDoc(uid).update(
                mapOf(
                    "assignedLevel" to result.level,
                    "cefrLevel" to result.cefrLevel.take(16),
                    "overallScore" to result.overallScore.coerceIn(0, 100),
                    "testAverageScore" to result.overallScore.coerceIn(0, 100),
                    "currentModuleIndex" to recommendedModule,
                    "currentSessionDay" to 1,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markSessionStepComplete(
        moduleNumber: Int,
        dayNumber: Int,
        stepId: String,
        grammarScore: Int? = null,
        speakingScore: Int? = null,
        currentProfile: UserProfile?
    ): Result<Unit> {
        val docId = "m${moduleNumber}_d${dayNumber}"
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/sessionProgress/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("sessionProgress").document(docId)
            docPath = ref.path
            val snap = ref.get().await()

            val existingSteps = (snap.get("completedSteps") as? List<*>)
                ?.filterIsInstance<String>()
                ?.toMutableSet() ?: mutableSetOf()
            val wasAlreadyDone = existingSteps.contains(stepId)
            existingSteps.add(stepId)
            val allDone = existingSteps.size >= 6

            if (!snap.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "moduleNumber" to moduleNumber.coerceIn(1, 15),
                    "dayNumber" to dayNumber.coerceIn(1, 6),
                    "completedSteps" to existingSteps.toList().take(6),
                    "sessionCompleted" to allDone,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (grammarScore != null) payload["grammarScore"] = grammarScore.coerceIn(0, 100)
                if (speakingScore != null) payload["speakingScore"] = speakingScore.coerceIn(0, 100)
                ref.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "completedSteps" to existingSteps.toList().take(6),
                    "sessionCompleted" to allDone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (grammarScore != null) updates["grammarScore"] = grammarScore.coerceIn(0, 100)
                if (speakingScore != null) updates["speakingScore"] = speakingScore.coerceIn(0, 100)
                ref.update(updates).await()
            }

            if (!wasAlreadyDone && currentProfile != null) {
                val addedMinutes = 3
                val weekly = currentProfile.weeklyMinutes.toMutableList()
                while (weekly.size < 7) weekly.add(0)
                val todayIdx = todayMondayIndex()
                weekly[todayIdx] = (weekly[todayIdx] + addedMinutes).coerceAtMost(600)

                val profileUpdates = mutableMapOf<String, Any>(
                    "totalLearningMinutes" to (currentProfile.totalLearningMinutes + addedMinutes),
                    "weeklyMinutes" to weekly.take(7),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (allDone) {
                    val nextDay = if (dayNumber < 6) dayNumber + 1 else 1
                    val nextMod = if (dayNumber >= 6 && moduleNumber < 15) moduleNumber + 1 else moduleNumber
                    profileUpdates["currentSessionDay"] = nextDay
                    profileUpdates["currentModuleIndex"] = nextMod
                    if (dayNumber >= 6) {
                        profileUpdates["completedModulesCount"] =
                            maxOf(currentProfile.completedModulesCount, moduleNumber).coerceAtMost(15)
                    }
                    profileUpdates["dailyStreakDays"] = maxOf(1, currentProfile.dailyStreakDays + 1)
                }
                if (grammarScore != null) {
                    val newAvg = if (currentProfile.testAverageScore == 0) grammarScore
                    else ((currentProfile.testAverageScore + grammarScore) / 2)
                    profileUpdates["testAverageScore"] = newAvg.coerceIn(0, 100)
                }
                userDoc(uid).update(profileUpdates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveLearnedWord(
        wordId: String,
        word: String,
        phonetic: String,
        marathiMeaning: String,
        exampleSentence: String,
        currentProfile: UserProfile?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/learnedWords/$wordId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("learnedWords").document(wordId)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "word" to word.take(80),
                        "phonetic" to phonetic.take(120),
                        "marathiMeaning" to marathiMeaning.take(200),
                        "exampleSentence" to exampleSentence.take(400),
                        "mastered" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                if (currentProfile != null) {
                    userDoc(uid).update(
                        mapOf(
                            "wordsLearnedCount" to (currentProfile.wordsLearnedCount + 1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveSpeakingSession(
        scenario: String,
        durationSeconds: Int,
        messageCount: Int,
        lastTranscript: String,
        lastFeedback: String,
        averageScore: Int,
        currentProfile: UserProfile?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/speakingSessions"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("speakingSessions").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "scenario" to scenario.take(120),
                    "durationSeconds" to durationSeconds.coerceIn(0, 14400),
                    "messageCount" to messageCount.coerceIn(0, 500),
                    "lastTranscript" to lastTranscript.take(2000),
                    "lastFeedback" to lastFeedback.take(2000),
                    "averageScore" to averageScore.coerceIn(0, 100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (currentProfile != null) {
                val addedMins = maxOf(1, (durationSeconds + 59) / 60)
                val weekly = currentProfile.weeklyMinutes.toMutableList()
                while (weekly.size < 7) weekly.add(0)
                val todayIdx = todayMondayIndex()
                weekly[todayIdx] = (weekly[todayIdx] + addedMins).coerceAtMost(600)

                userDoc(uid).update(
                    mapOf(
                        "speakingMinutesTotal" to (currentProfile.speakingMinutesTotal + addedMins),
                        "totalLearningMinutes" to (currentProfile.totalLearningMinutes + addedMins),
                        "weeklyMinutes" to weekly.take(7),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun selectActiveModule(moduleNumber: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            userDoc(uid).update(
                mapOf(
                    "currentModuleIndex" to moduleNumber.coerceIn(1, 15),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun todayMondayIndex(): Int {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }
}
