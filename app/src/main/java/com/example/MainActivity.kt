package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AudioSpeechHelper
import com.example.core.configureAppCheck
import com.example.data.model.AsyncUiState
import com.example.data.model.UserProfile
import com.example.data.repository.BoluRepository
import com.example.ui.BoluViewModel
import com.example.ui.assessment.AiAnalysisLoadingScreen
import com.example.ui.assessment.AssessmentIntroScreen
import com.example.ui.assessment.AssessmentQuestionScreen
import com.example.ui.assessment.AssessmentResultScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.SplashScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOutFromBolu
import com.example.ui.components.BoluBottomNavBar
import com.example.ui.components.MainTab
import com.example.ui.home.HomeDashboardScreen
import com.example.ui.learning.DailySessionScreen
import com.example.ui.learning.InteractiveSessionStepScreen
import com.example.ui.learning.LearningPlanScreen
import com.example.ui.learning.VocabularyBuilderScreen
import com.example.ui.onboarding.ProfileSetupScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.progress.ProgressScreen
import com.example.ui.speaking.SpeakingCoachScreen
import com.example.ui.theme.BoluCream
import com.example.ui.theme.BoluEnglishTheme
import com.example.ui.theme.BoluTeal
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class AppFlow {
    MAIN_TABS,
    EDIT_PROFILE,
    ASSESSMENT_INTRO,
    ASSESSMENT_QUESTION,
    ASSESSMENT_LOADING,
    ASSESSMENT_RESULT,
    DAILY_SESSION,
    VOCAB_BUILDER,
    INTERACTIVE_STEP
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            BoluEnglishTheme {
                BoluRootApp()
            }
        }
    }
}

@Composable
private fun BoluRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showSplash by remember { mutableStateOf(currentUser == null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    showSplash = false
                },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    if (currentUser == null) {
        if (showSplash) {
            SplashScreen(onContinue = { showSplash = false })
        } else {
            LoginScreen(
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    showSplash = false
                }
            )
        }
    } else {
        val user = currentUser!!
        val uid = user.uid
        key(uid) {
            val repository = remember(uid) { BoluRepository(context) }
            val vm: BoluViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        BoluViewModel(
                            currentUserId = uid,
                            userDisplayName = user.displayName.orEmpty(),
                            userEmail = user.email.orEmpty(),
                            repository = repository
                        )
                    }
                }
            )
            AuthenticatedBoluApp(
                viewModel = vm,
                onLogout = {
                    signOutFromBolu(credentialManager, scope) {
                        currentUser = null
                        showSplash = false
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedBoluApp(
    viewModel: BoluViewModel,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val audioHelper = remember { AudioSpeechHelper(context) }
    DisposableEffect(Unit) {
        onDispose { audioHelper.release() }
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val latestResultState by viewModel.latestResultState.collectAsStateWithLifecycle()
    val speakingSessionsState by viewModel.speakingSessionsState.collectAsStateWithLifecycle()
    val sessionProgress by viewModel.sessionProgressState.collectAsStateWithLifecycle()

    val questionIndex by viewModel.questionIndex.collectAsStateWithLifecycle()
    val answersMap by viewModel.answersMap.collectAsStateWithLifecycle()
    val speakingTranscript by viewModel.speakingTranscript.collectAsStateWithLifecycle()
    val hasResumableAttempt by viewModel.hasResumableAttempt.collectAsStateWithLifecycle()
    val analysisStep by viewModel.analysisStep.collectAsStateWithLifecycle()
    val evaluationState by viewModel.evaluationState.collectAsStateWithLifecycle()
    val sentenceFeedbackState by viewModel.sentenceFeedbackState.collectAsStateWithLifecycle()
    val describeFeedbackState by viewModel.describeFeedbackState.collectAsStateWithLifecycle()

    val activeScenario by viewModel.activeScenario.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isCoachThinking by viewModel.isCoachThinking.collectAsStateWithLifecycle()
    val coachError by viewModel.coachError.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val profile = (profileState as? AsyncUiState.Success)?.data
    val latestResult = (latestResultState as? AsyncUiState.Success)?.data
    val speakingSessions = (speakingSessionsState as? AsyncUiState.Success)?.data.orEmpty()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var appFlow by remember { mutableStateOf(AppFlow.MAIN_TABS) }
    var activeModule by remember { mutableIntStateOf(1) }
    var activeDay by remember { mutableIntStateOf(1) }
    var activeStepId by remember { mutableStateOf("warmup") }

    if (profileState is AsyncUiState.Loading || profile == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BoluCream),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = BoluTeal)
        }
        return
    }

    // First-time onboarding redirect
    if (!profile.onboardingCompleted) {
        ProfileSetupScreen(
            existingProfile = profile,
            isEditing = false,
            onBack = null,
            onSave = { name, mobile, college, dept, program, sem, tongue, explLang, ratio, goals ->
                viewModel.saveOnboarding(
                    name, mobile, college, dept, program, sem, tongue, explLang, ratio, goals
                ) {
                    appFlow = AppFlow.ASSESSMENT_INTRO
                }
            }
        )
        return
    }

    val showBottomBar = appFlow in setOf(
        AppFlow.MAIN_TABS,
        AppFlow.DAILY_SESSION,
        AppFlow.VOCAB_BUILDER
    )

    Scaffold(
        containerColor = BoluCream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                BoluBottomNavBar(
                    currentTab = currentTab,
                    onTabSelected = { tab ->
                        currentTab = tab
                        appFlow = AppFlow.MAIN_TABS
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (appFlow) {
                AppFlow.EDIT_PROFILE -> {
                    androidx.activity.compose.BackHandler { appFlow = AppFlow.MAIN_TABS }
                    ProfileSetupScreen(
                        existingProfile = profile,
                        isEditing = true,
                        onBack = { appFlow = AppFlow.MAIN_TABS },
                        onSave = { name, mobile, college, dept, program, sem, tongue, explLang, ratio, goals ->
                            viewModel.saveOnboarding(
                                name, mobile, college, dept, program, sem, tongue, explLang, ratio, goals
                            ) {
                                appFlow = AppFlow.MAIN_TABS
                            }
                        }
                    )
                }

                AppFlow.ASSESSMENT_INTRO -> {
                    androidx.activity.compose.BackHandler { appFlow = AppFlow.MAIN_TABS }
                    AssessmentIntroScreen(
                        hasResumableAttempt = hasResumableAttempt,
                        onBack = { appFlow = AppFlow.MAIN_TABS },
                        onStartFresh = {
                            viewModel.startFreshAssessment()
                            appFlow = AppFlow.ASSESSMENT_QUESTION
                        },
                        onResume = {
                            appFlow = AppFlow.ASSESSMENT_QUESTION
                        }
                    )
                }

                AppFlow.ASSESSMENT_QUESTION -> {
                    androidx.activity.compose.BackHandler { appFlow = AppFlow.MAIN_TABS }
                    AssessmentQuestionScreen(
                        questionIndex = questionIndex,
                        answersMap = answersMap,
                        speakingTranscript = speakingTranscript,
                        audioHelper = audioHelper,
                        onSelectAnswer = viewModel::selectAnswer,
                        onSpeakingTranscriptChange = viewModel::updateSpeakingTranscript,
                        onPrevious = { viewModel.goToQuestion(questionIndex - 1) },
                        onNext = { viewModel.goToQuestion(questionIndex + 1) },
                        onSubmit = {
                            appFlow = AppFlow.ASSESSMENT_LOADING
                            viewModel.submitAssessmentForAiEvaluation()
                        },
                        onExit = { appFlow = AppFlow.MAIN_TABS }
                    )
                }

                AppFlow.ASSESSMENT_LOADING -> AiAnalysisLoadingScreen(
                    activeStepIndex = analysisStep,
                    evaluationState = evaluationState,
                    onRetry = { viewModel.submitAssessmentForAiEvaluation() },
                    onViewResults = { appFlow = AppFlow.ASSESSMENT_RESULT }
                )

                AppFlow.ASSESSMENT_RESULT -> {
                    val resultToDisplay = (evaluationState as? AsyncUiState.Success)?.data ?: latestResult
                    if (resultToDisplay != null) {
                        AssessmentResultScreen(
                            firstName = profile.fullName.substringBefore(" "),
                            motherTongue = profile.motherTongue,
                            result = resultToDisplay,
                            onViewPlan = {
                                currentTab = MainTab.LEARN
                                appFlow = AppFlow.MAIN_TABS
                            }
                        )
                    } else {
                        appFlow = AppFlow.MAIN_TABS
                    }
                }

                AppFlow.DAILY_SESSION -> DailySessionScreen(
                    moduleNumber = activeModule,
                    dayNumber = activeDay,
                    sessionProgress = sessionProgress,
                    onBack = { appFlow = AppFlow.MAIN_TABS },
                    onOpenStep = { stepId ->
                        activeStepId = stepId
                        appFlow = if (stepId == "vocab") AppFlow.VOCAB_BUILDER else AppFlow.INTERACTIVE_STEP
                    }
                )

                AppFlow.VOCAB_BUILDER -> VocabularyBuilderScreen(
                    audioHelper = audioHelper,
                    onWordMastered = viewModel::markWordLearned,
                    onCompleteStep = {
                        viewModel.completeSessionStep(activeModule, activeDay, "vocab")
                    },
                    onBack = { appFlow = AppFlow.DAILY_SESSION }
                )

                AppFlow.INTERACTIVE_STEP -> InteractiveSessionStepScreen(
                    stepId = activeStepId,
                    audioHelper = audioHelper,
                    sentenceFeedbackState = sentenceFeedbackState,
                    describeFeedbackState = describeFeedbackState,
                    onEvaluateSentences = { topic, list ->
                        viewModel.evaluateSentences(topic, list, activeModule, activeDay)
                    },
                    onEvaluateDescribe = { desc ->
                        viewModel.evaluateDescribeSpeak(desc, activeModule, activeDay)
                    },
                    onMarkDone = { score ->
                        viewModel.completeSessionStep(activeModule, activeDay, activeStepId, grammarScore = score)
                    },
                    onBack = { appFlow = AppFlow.DAILY_SESSION }
                )

                AppFlow.MAIN_TABS -> when (currentTab) {
                    MainTab.HOME -> HomeDashboardScreen(
                        profile = profile,
                        latestResult = latestResult,
                        onStartTodaySession = { mod, day ->
                            activeModule = mod
                            activeDay = day
                            viewModel.openModuleSession(mod, day)
                            appFlow = AppFlow.DAILY_SESSION
                        },
                        onOpenLearningMap = {
                            currentTab = MainTab.LEARN
                        },
                        onOpenAssessment = {
                            appFlow = AppFlow.ASSESSMENT_INTRO
                        },
                        onOpenSpeakingCoach = {
                            currentTab = MainTab.PRACTICE
                        }
                    )

                    MainTab.LEARN -> LearningPlanScreen(
                        profile = profile,
                        onOpenModule = { modNum ->
                            activeModule = modNum
                            activeDay = profile.currentSessionDay.coerceIn(1, 6)
                            viewModel.openModuleSession(activeModule, activeDay)
                            appFlow = AppFlow.DAILY_SESSION
                        }
                    )

                    MainTab.PRACTICE -> SpeakingCoachScreen(
                        activeScenario = activeScenario,
                        messages = chatMessages,
                        isThinking = isCoachThinking,
                        errorMsg = coachError,
                        audioHelper = audioHelper,
                        onSelectScenario = viewModel::resetCoachForScenario,
                        onSendMessage = viewModel::sendCoachMessage,
                        onEndSession = viewModel::endAndSaveCoachSession,
                        onOpenVocabBuilder = { appFlow = AppFlow.VOCAB_BUILDER },
                        onOpenGrammarSession = {
                            activeStepId = "grammar"
                            appFlow = AppFlow.INTERACTIVE_STEP
                        }
                    )

                    MainTab.PROGRESS -> ProgressScreen(
                        profile = profile,
                        latestResult = latestResult,
                        speakingSessions = speakingSessions
                    )

                    MainTab.PROFILE -> ProfileScreen(
                        profile = profile,
                        latestResult = latestResult,
                        onEditProfile = { appFlow = AppFlow.EDIT_PROFILE },
                        onRetakeAssessment = { appFlow = AppFlow.ASSESSMENT_INTRO },
                        onUpdateLanguage = viewModel::updateLanguagePreference,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
