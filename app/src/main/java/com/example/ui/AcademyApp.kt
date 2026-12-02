package com.example.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.core.authStateFlow
import com.example.core.signOutUser
import com.example.data.AcademyRepository
import com.example.model.UiState
import com.example.ui.components.ThemeToggleButton
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CurrentAffairsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MockTestScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PyqScreen
import com.example.ui.screens.StudyMaterialsScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.AcademyViewModel
import com.example.viewmodel.AiTutorViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object AppRoutes {
    const val HOME = "home"
    const val STUDY = "study"
    const val MOCKS = "mocks"
    const val TUTOR = "tutor"
    const val DASHBOARD = "dashboard"
    const val CURRENT_AFFAIRS = "current_affairs"
    const val PYQ = "pyq"
    const val PLANNER = "planner"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN = "admin"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topNavItems = listOf(
    TopNavItem(AppRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopNavItem(AppRoutes.STUDY, "Study", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    TopNavItem(AppRoutes.MOCKS, "Mocks", Icons.Filled.Quiz, Icons.Outlined.Quiz),
    TopNavItem(AppRoutes.TUTOR, "AI Tutor", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    TopNavItem(AppRoutes.DASHBOARD, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
)

private val topRouteOrder = topNavItems.map { it.route }

private fun navSlideDirection(fromRoute: String?, toRoute: String?): AnimatedContentTransitionScope.SlideDirection {
    val fromIdx = topRouteOrder.indexOf(fromRoute)
    val toIdx = topRouteOrder.indexOf(toRoute)
    return if (fromIdx >= 0 && toIdx >= 0) {
        if (toIdx >= fromIdx) AnimatedContentTransitionScope.SlideDirection.Left
        else AnimatedContentTransitionScope.SlideDirection.Right
    } else {
        AnimatedContentTransitionScope.SlideDirection.Left
    }
}

@Composable
fun AppNavigation(
    themeMode: ThemeMode,
    onToggleTheme: (ThemeMode) -> Unit,
    auth: FirebaseAuth = Firebase.auth
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedAcademyShell(
                currentUser = user,
                themeMode = themeMode,
                onToggleTheme = onToggleTheme
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAcademyShell(
    currentUser: FirebaseUser,
    themeMode: ThemeMode,
    onToggleTheme: (ThemeMode) -> Unit
) {
    val uid = currentUser.uid
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val academyViewModel: AcademyViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AcademyViewModel(AcademyRepository(db), uid, currentUser)
            }
        }
    )

    val aiTutorViewModel: AiTutorViewModel = viewModel(
        key = "tutor_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AiTutorViewModel(
                    academyRepository = AcademyRepository(db),
                    userId = uid
                )
            }
        }
    )

    val profileState by academyViewModel.userProfile.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val exams by academyViewModel.exams.collectAsStateWithLifecycle()
    val materials by academyViewModel.studyMaterials.collectAsStateWithLifecycle()
    val mockTests by academyViewModel.mockTests.collectAsStateWithLifecycle()
    val questions by academyViewModel.questions.collectAsStateWithLifecycle()
    val currentAffairs by academyViewModel.currentAffairs.collectAsStateWithLifecycle()
    val notifications by academyViewModel.notifications.collectAsStateWithLifecycle()
    val testAttempts by academyViewModel.testAttempts.collectAsStateWithLifecycle()
    val bookmarks by academyViewModel.bookmarks.collectAsStateWithLifecycle()
    val studyTasks by academyViewModel.studyTasks.collectAsStateWithLifecycle()
    val lessonProgress by academyViewModel.lessonProgress.collectAsStateWithLifecycle()
    val isAdmin by academyViewModel.isAdmin.collectAsStateWithLifecycle()
    val adminUsers by academyViewModel.adminUsers.collectAsStateWithLifecycle()
    val activeMock by academyViewModel.activeMock.collectAsStateWithLifecycle()
    val lastMockResult by academyViewModel.lastMockResult.collectAsStateWithLifecycle()
    val feedback by academyViewModel.actionFeedback.collectAsStateWithLifecycle()

    val tutorMessages by aiTutorViewModel.messages.collectAsStateWithLifecycle()
    val tutorSavedChats by aiTutorViewModel.savedChats.collectAsStateWithLifecycle()
    val tutorActiveChat by aiTutorViewModel.activeChat.collectAsStateWithLifecycle()
    val tutorState by aiTutorViewModel.tutorState.collectAsStateWithLifecycle()
    val tutorLanguage by aiTutorViewModel.language.collectAsStateWithLifecycle()
    val tutorSpeedMode by aiTutorViewModel.speedMode.collectAsStateWithLifecycle()
    val tutorMasteryLevel by aiTutorViewModel.masteryLevel.collectAsStateWithLifecycle()
    val tutorQuizDifficulty by aiTutorViewModel.quizDifficulty.collectAsStateWithLifecycle()
    val weakSubjects = remember(testAttempts) {
        testAttempts.mapNotNull { it.weakSubject.takeIf { s -> s.isNotBlank() } }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(3)
    }
    val strongSubjects = remember(testAttempts, weakSubjects) {
        testAttempts.filter { it.accuracyPercent >= 75.0 }
            .map { it.examCategory }
            .distinct()
            .filterNot { it in weakSubjects }
            .take(3)
    }
    val avgAccuracy = profile?.averageAccuracy ?: 0.0
    val completedLessons = profile?.totalLessonsCompleted ?: lessonProgress.count { it.completed }.toLong()
    val testsTaken = profile?.totalTestsTaken ?: testAttempts.size.toLong()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route ?: AppRoutes.HOME

    var pendingStudySubject by remember { mutableStateOf<String?>(null) }
    var pendingTutorPrompt by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        if (!feedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedback!!)
            academyViewModel.clearFeedback()
        }
    }

    fun navigateTop(route: String, preserveStudyFilter: Boolean = false) {
        if (route == AppRoutes.STUDY && !preserveStudyFilter) {
            pendingStudySubject = null
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun askAiTutor(prompt: String?) {
        pendingTutorPrompt = prompt
        navigateTop(AppRoutes.TUTOR)
    }

    val isSecondaryScreen = currentRoute !in topNavItems.map { it.route }
    val topBarTitle = when (currentRoute) {
        AppRoutes.HOME -> "GovtExam Academy"
        AppRoutes.STUDY -> "Study Materials"
        AppRoutes.MOCKS -> "Online Mock Tests"
        AppRoutes.TUTOR -> "AI Personal Tutor"
        AppRoutes.DASHBOARD -> "Student Dashboard"
        AppRoutes.CURRENT_AFFAIRS -> "Daily Current Affairs"
        AppRoutes.PYQ -> "Previous Year Papers"
        AppRoutes.PLANNER -> "Smart Study Planner"
        AppRoutes.NOTIFICATIONS -> "Exam Notifications"
        AppRoutes.ADMIN -> "Admin Console"
        else -> "GovtExam Academy"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!isSecondaryScreen) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.School,
                                                contentDescription = null,
                                                tint = androidx.compose.ui.graphics.Color(0xFFFBBF24),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column {
                                    Text(
                                        text = topBarTitle,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    if (!isSecondaryScreen) {
                                        Text(
                                            text = profile?.targetExam ?: "Competitive Exam Platform",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        },
                        navigationIcon = {
                            if (isSecondaryScreen) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("top_bar_back_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Navigate back"
                                    )
                                }
                            }
                        },
                        actions = {
                            ThemeToggleButton(themeMode = themeMode, onToggle = onToggleTheme)
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                }
            },
            bottomBar = {
                if (!useRail && !isSecondaryScreen) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isSecondaryScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .size(40.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.School,
                                        contentDescription = "GovtExam Academy",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("rail_${item.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.HOME,
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxSize(),
                        enterTransition = {
                            val dir = navSlideDirection(initialState.destination.route, targetState.destination.route)
                            val isTopSwitch = initialState.destination.route in topRouteOrder &&
                                targetState.destination.route in topRouteOrder
                            val divisor = if (isTopSwitch) 5 else 3
                            slideIntoContainer(
                                towards = dir,
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                                initialOffset = { it / divisor }
                            ) + fadeIn(animationSpec = tween(220))
                        },
                        exitTransition = {
                            val dir = navSlideDirection(initialState.destination.route, targetState.destination.route)
                            val isTopSwitch = initialState.destination.route in topRouteOrder &&
                                targetState.destination.route in topRouteOrder
                            val divisor = if (isTopSwitch) 5 else 3
                            slideOutOfContainer(
                                towards = dir,
                                animationSpec = tween(240, easing = FastOutSlowInEasing),
                                targetOffset = { it / divisor }
                            ) + fadeOut(animationSpec = tween(180))
                        },
                        popEnterTransition = {
                            slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                                initialOffset = { it / 3 }
                            ) + fadeIn(animationSpec = tween(220))
                        },
                        popExitTransition = {
                            slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(240, easing = FastOutSlowInEasing),
                                targetOffset = { it / 3 }
                            ) + fadeOut(animationSpec = tween(180))
                        }
                    ) {
                        composable(AppRoutes.HOME) {
                            HomeScreen(
                                profile = profile,
                                exams = exams,
                                materials = materials,
                                mockTests = mockTests,
                                questions = questions,
                                currentAffairs = currentAffairs,
                                notifications = notifications,
                                isAdmin = isAdmin,
                                onNavigateToStudy = { subject ->
                                    pendingStudySubject = subject
                                    navigateTop(AppRoutes.STUDY, preserveStudyFilter = true)
                                },
                                onNavigateToMocks = { navigateTop(AppRoutes.MOCKS) },
                                onStartMockTest = { test ->
                                    academyViewModel.startMockTest(test)
                                    navigateTop(AppRoutes.MOCKS)
                                },
                                onNavigateToTutor = { prompt -> askAiTutor(prompt) },
                                onNavigateToCurrentAffairs = { navController.navigate(AppRoutes.CURRENT_AFFAIRS) },
                                onNavigateToPyq = { navController.navigate(AppRoutes.PYQ) },
                                onNavigateToPlanner = { navController.navigate(AppRoutes.PLANNER) },
                                onNavigateToNotifications = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                                onNavigateToAdmin = { navController.navigate(AppRoutes.ADMIN) }
                            )
                        }

                        composable(AppRoutes.STUDY) {
                            StudyMaterialsScreen(
                                materials = materials,
                                lessonProgress = lessonProgress,
                                initialSubject = pendingStudySubject,
                                onToggleLessonComplete = academyViewModel::toggleLessonComplete,
                                onOpenPyqs = { navController.navigate(AppRoutes.PYQ) },
                                onOpenCurrentAffairs = { navController.navigate(AppRoutes.CURRENT_AFFAIRS) },
                                onAskAiTutor = { prompt -> askAiTutor(prompt) }
                            )
                        }

                        composable(AppRoutes.MOCKS) {
                            MockTestScreen(
                                mockTests = mockTests,
                                activeSession = activeMock,
                                lastResult = lastMockResult,
                                bookmarks = bookmarks,
                                onStartTest = academyViewModel::startMockTest,
                                onSelectAnswer = academyViewModel::selectAnswer,
                                onClearAnswer = academyViewModel::clearAnswer,
                                onToggleReview = academyViewModel::toggleMarkForReview,
                                onJumpToQuestion = academyViewModel::navigateToQuestion,
                                onSubmitTest = academyViewModel::submitActiveMockTest,
                                onExitResult = academyViewModel::exitMockResult,
                                onToggleBookmark = academyViewModel::toggleBookmark,
                                onAskAiTutor = { prompt -> askAiTutor(prompt) }
                            )
                        }

                        composable(AppRoutes.TUTOR) {
                            val targetExam = profile?.targetExam ?: "UPSC Civil Services"
                            AiTutorScreen(
                                messages = tutorMessages,
                                savedChats = tutorSavedChats,
                                activeChat = tutorActiveChat,
                                tutorState = tutorState,
                                language = tutorLanguage,
                                speedMode = tutorSpeedMode,
                                masteryLevel = tutorMasteryLevel,
                                quizDifficulty = tutorQuizDifficulty,
                                targetExam = targetExam,
                                weakSubjects = weakSubjects,
                                initialPrompt = pendingTutorPrompt,
                                onConsumeInitialPrompt = { pendingTutorPrompt = null },
                                onLanguageChange = aiTutorViewModel::setLanguage,
                                onSpeedModeChange = aiTutorViewModel::setSpeedMode,
                                onMasteryLevelChange = aiTutorViewModel::setMasteryLevel,
                                onQuizDifficultyChange = aiTutorViewModel::setQuizDifficulty,
                                onSendPrompt = { prompt ->
                                    aiTutorViewModel.sendPrompt(
                                        prompt = prompt,
                                        targetExam = targetExam,
                                        weakSubjects = weakSubjects,
                                        strongSubjects = strongSubjects,
                                        averageAccuracy = avgAccuracy,
                                        completedLessonsCount = completedLessons,
                                        totalTestsTaken = testsTaken
                                    )
                                },
                                onGenerateQuiz = aiTutorViewModel::generatePracticeQuiz,
                                onStopGeneration = aiTutorViewModel::stopGeneration,
                                onRetryLast = {
                                    aiTutorViewModel.retryLastPrompt(
                                        targetExam = targetExam,
                                        weakSubjects = weakSubjects,
                                        strongSubjects = strongSubjects,
                                        averageAccuracy = avgAccuracy,
                                        completedLessonsCount = completedLessons,
                                        totalTestsTaken = testsTaken
                                    )
                                },
                                onNewChat = aiTutorViewModel::startNewChat,
                                onSelectChat = aiTutorViewModel::selectChat,
                                onTogglePinCurrentChat = aiTutorViewModel::togglePinCurrentChat,
                                onTogglePinChat = aiTutorViewModel::togglePinChat,
                                onDeleteChat = aiTutorViewModel::deleteChat,
                                onDismissError = aiTutorViewModel::clearError
                            )
                        }

                        composable(AppRoutes.DASHBOARD) {
                            DashboardScreen(
                                profile = profile,
                                attempts = testAttempts,
                                bookmarks = bookmarks,
                                lessonProgress = lessonProgress,
                                studyTasks = studyTasks,
                                totalChaptersCount = materials.size,
                                isAdmin = isAdmin,
                                onUpdateTarget = academyViewModel::updatePreferences,
                                onRemoveBookmark = academyViewModel::toggleBookmark,
                                onOpenStudyMaterials = { navigateTop(AppRoutes.STUDY) },
                                onOpenMockTests = { navigateTop(AppRoutes.MOCKS) },
                                onOpenAiTutor = { navigateTop(AppRoutes.TUTOR) },
                                onOpenPlanner = { navController.navigate(AppRoutes.PLANNER) },
                                onOpenAdmin = { navController.navigate(AppRoutes.ADMIN) },
                                onSignOut = { signOutUser(credentialManager, scope) }
                            )
                        }

                        composable(AppRoutes.CURRENT_AFFAIRS) {
                            CurrentAffairsScreen(
                                items = currentAffairs,
                                onAskAiTutor = { prompt -> askAiTutor(prompt) }
                            )
                        }

                        composable(AppRoutes.PYQ) {
                            PyqScreen(
                                questions = questions,
                                bookmarks = bookmarks,
                                onToggleBookmark = academyViewModel::toggleBookmark,
                                onAskAiTutor = { prompt -> askAiTutor(prompt) },
                                onShowMessage = { msg ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                        }

                        composable(AppRoutes.PLANNER) {
                            StudyPlannerScreen(
                                profile = profile,
                                tasks = studyTasks,
                                attempts = testAttempts,
                                onUpdateTarget = academyViewModel::updatePreferences,
                                onAddTask = academyViewModel::addStudyTask,
                                onToggleTask = academyViewModel::toggleStudyTask,
                                onDeleteTask = academyViewModel::deleteStudyTask,
                                onAskAiForPlan = { prompt -> askAiTutor(prompt) }
                            )
                        }

                        composable(AppRoutes.NOTIFICATIONS) {
                            NotificationsScreen(notifications = notifications)
                        }

                        composable(AppRoutes.ADMIN) {
                            AdminScreen(
                                isAdmin = isAdmin,
                                users = adminUsers,
                                exams = exams,
                                mockTests = mockTests,
                                onAddExam = academyViewModel::adminAddExam,
                                onAddStudyMaterial = academyViewModel::adminAddStudyMaterial,
                                onAddMockTest = academyViewModel::adminAddMockTest,
                                onAddQuestion = academyViewModel::adminAddQuestion,
                                onPublishCurrentAffair = academyViewModel::adminPublishCurrentAffair,
                                onPublishNotification = academyViewModel::adminPublishNotification
                            )
                        }
                    }
                }
            }
        }
    }
}
