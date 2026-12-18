package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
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
import com.example.data.firebase.UserProfileRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOut
import com.example.data.local.AppDatabase
import com.example.data.local.AppThemeMode
import com.example.data.model.JlptLevel
import com.example.data.remote.PremiumContentRepository
import com.example.data.repository.JapaneseLearningRepository
import com.example.ui.NavRoutes
import com.example.ui.NihongoUiState
import com.example.ui.NihongoViewModel
import com.example.ui.ProfileUiState
import com.example.ui.UserProfileViewModel
import com.example.ui.components.PlayfulBackground
import com.example.ui.components.ToyCard
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChoukaiScreen
import com.example.ui.screens.DailyExamScreen
import com.example.ui.screens.FlashcardScreen
import com.example.ui.screens.HafalanScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JapaneseExamScreen
import com.example.ui.screens.KanaScreen
import com.example.ui.screens.KanjiWriteTestScreen
import com.example.ui.screens.LevelWorkspaceScreen
import com.example.ui.screens.NicknameSetupScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoryScreen
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.NihongoCeriaTheme
import com.example.util.TtsHelper
import com.example.util.TtsSegment
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class BottomNavDest(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val primaryNavDestinations =
  listOf(
    BottomNavDest(
      route = NavRoutes.HOME,
      labelRes = R.string.nav_home,
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_home",
    ),
    BottomNavDest(
      route = NavRoutes.HAFALAN,
      labelRes = R.string.nav_hafalan,
      selectedIcon = Icons.Rounded.Psychology,
      unselectedIcon = Icons.Outlined.Psychology,
      testTag = "nav_hafalan",
    ),
    BottomNavDest(
      route = NavRoutes.DAILY_EXAM,
      labelRes = R.string.nav_daily_exam,
      selectedIcon = Icons.Rounded.LocalFireDepartment,
      unselectedIcon = Icons.Outlined.LocalFireDepartment,
      testTag = "nav_daily_exam",
    ),
    BottomNavDest(
      route = NavRoutes.SETTINGS,
      labelRes = R.string.nav_settings,
      selectedIcon = Icons.Rounded.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      testTag = "nav_settings",
    ),
  )

private val primaryTabRoutes = primaryNavDestinations.map { it.route }.toSet()

class MainActivity : ComponentActivity() {
  private lateinit var ttsHelper: TtsHelper

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    ttsHelper = TtsHelper(applicationContext)
    val dao = AppDatabase.getInstance(applicationContext).studyDao()
    val premiumContentRepository = PremiumContentRepository(applicationContext)
    val repository = JapaneseLearningRepository(dao, premiumContentRepository)

    setContent {
      val viewModel: NihongoViewModel =
        viewModel(factory = NihongoViewModel.Factory(repository))
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      val themeMode =
        runCatching { AppThemeMode.valueOf(uiState.stats.themeMode) }
          .getOrDefault(AppThemeMode.SYSTEM)
      val useDarkTheme =
        when (themeMode) {
          AppThemeMode.SYSTEM -> isSystemInDarkTheme()
          AppThemeMode.LIGHT -> false
          AppThemeMode.DARK -> true
        }

      NihongoCeriaTheme(darkTheme = useDarkTheme) {
        AuthenticatedAppGate(
          viewModel = viewModel,
          uiState = uiState,
          ttsHelper = ttsHelper,
        )
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    if (::ttsHelper.isInitialized) {
      ttsHelper.shutdown()
    }
  }
}

@Composable
private fun AuthenticatedAppGate(
  viewModel: NihongoViewModel,
  uiState: NihongoUiState,
  ttsHelper: TtsHelper,
) {
  val auth = Firebase.auth
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = {})
  } else {
    val uid = user.uid
    key(uid) {
      val profileViewModel: UserProfileViewModel =
        viewModel(
          key = uid,
          factory =
            viewModelFactory {
              initializer {
                val app =
                  checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                  }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                UserProfileViewModel(UserProfileRepository(db), uid)
              }
            },
        )
      val profileState by profileViewModel.profileState.collectAsStateWithLifecycle()
      val isSavingNickname by profileViewModel.isSaving.collectAsStateWithLifecycle()
      val saveError by profileViewModel.saveError.collectAsStateWithLifecycle()

      val performSignOut: () -> Unit = {
        signOut(credentialManager = credentialManager, scope = scope)
      }

      when (val state = profileState) {
        ProfileUiState.Loading -> {
          PlayfulBackground(modifier = Modifier.fillMaxSize()) {
            Box(
              modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
              ) {
                CircularProgressIndicator(color = CoralPrimary)
                Text(
                  text = "Memuat profil belajarmu...",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onBackground,
                )
              }
            }
          }
        }

        is ProfileUiState.Error -> {
          PlayfulBackground(modifier = Modifier.fillMaxSize()) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .windowInsetsPadding(WindowInsets.safeDrawing)
                  .padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              ToyCard(
                containerColor = MaterialTheme.colorScheme.surface,
                lipColor = CrimsonLight,
                cornerRadius = 24.dp,
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                ) {
                  Text(
                    text = "Profil Tidak Dapat Dimuat",
                    style = MaterialTheme.typography.titleLarge,
                    color = CrimsonDark,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                  Button(
                    onClick = performSignOut,
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = CoralPrimary,
                        contentColor = Color.White,
                      ),
                  ) {
                    Text("Keluar & Masuk Ulang")
                  }
                }
              }
            }
          }
        }

        ProfileUiState.NeedsNickname -> {
          NicknameSetupScreen(
            userEmail = user.email,
            isSaving = isSavingNickname,
            errorMessage = saveError,
            onSaveNickname = { entered ->
              profileViewModel.saveNickname(nickname = entered, email = user.email)
            },
            onClearError = profileViewModel::clearSaveError,
            onSignOut = performSignOut,
          )
        }

        is ProfileUiState.Ready -> {
          NihongoCeriaApp(
            viewModel = viewModel,
            uiState = uiState,
            ttsHelper = ttsHelper,
            nickname = state.profile.nickname,
            isPremium = state.profile.isPremium,
            userEmail = user.email ?: state.profile.email,
            isSavingNickname = isSavingNickname,
            nicknameSaveError = saveError,
            onUpdateNickname = { newNickname, onSuccess ->
              profileViewModel.saveNickname(
                nickname = newNickname,
                email = user.email ?: state.profile.email,
                onSuccess = onSuccess,
              )
            },
            onClearNicknameError = profileViewModel::clearSaveError,
            onSignOut = performSignOut,
          )
        }
      }
    }
  }
}

@Composable
fun NihongoCeriaApp(
  viewModel: NihongoViewModel,
  uiState: NihongoUiState,
  ttsHelper: TtsHelper,
  nickname: String,
  isPremium: Boolean,
  userEmail: String?,
  isSavingNickname: Boolean,
  nicknameSaveError: String?,
  onUpdateNickname: (String, onSuccess: () -> Unit) -> Unit,
  onClearNicknameError: () -> Unit,
  onSignOut: () -> Unit,
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val currentRoute = currentDestination?.route
  val isPrimaryTab = currentRoute == null || currentRoute in primaryTabRoutes

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var hasShownTtsWarning by remember { mutableStateOf(false) }
  val ttsUnavailableMsg = stringResource(R.string.tts_unavailable)

  androidx.compose.runtime.LaunchedEffect(isPremium) {
    if (isPremium) {
      viewModel.refreshPremiumContent(force = true)
    } else {
      viewModel.clearPremiumContent()
    }
  }

  val noticeMessage by viewModel.noticeMessage.collectAsStateWithLifecycle()
  androidx.compose.runtime.LaunchedEffect(noticeMessage) {
    val message = noticeMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(message)
    viewModel.clearNoticeMessage()
  }

  val speak: (String) -> Unit = { text ->
    val played = ttsHelper.speak(text)
    if (!played && !hasShownTtsWarning) {
      hasShownTtsWarning = true
      scope.launch { snackbarHostState.showSnackbar(ttsUnavailableMsg) }
    }
  }

  val playSegments: (List<TtsSegment>) -> Unit = { segments ->
    val played = ttsHelper.playSequence(segments)
    if (!played && !hasShownTtsWarning) {
      hasShownTtsWarning = true
      scope.launch { snackbarHostState.showSnackbar(ttsUnavailableMsg) }
    }
  }

  val isAudioPlaying by ttsHelper.isPlaying.collectAsStateWithLifecycle()
  val activeAudioSegment by ttsHelper.activeSegmentTag.collectAsStateWithLifecycle()
  val speechRate by ttsHelper.speechRate.collectAsStateWithLifecycle()

  val navigateToPrimaryTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val openHomeSubRoute: (String) -> Unit = { route ->
    navController.navigate(route) { launchSingleTop = true }
  }

  val totalCurriculumItems =
    viewModel.hiraganaList.size +
      viewModel.katakanaList.size +
      viewModel.allKanji.size +
      viewModel.allVocab.size +
      viewModel.allParticles.size +
      viewModel.allStories.size

  val n5KanjiCount = viewModel.allKanji.count { it.level == JlptLevel.N5 }
  val n4KanjiCount = viewModel.allKanji.count { it.level == JlptLevel.N4 }
  val n3KanjiCount = viewModel.allKanji.count { it.level == JlptLevel.N3 }
  val n2KanjiCount = viewModel.allKanji.count { it.level == JlptLevel.N2 }
  val n1KanjiCount = viewModel.allKanji.count { it.level == JlptLevel.N1 }

  val n5Count = n5KanjiCount + viewModel.allVocab.count { it.level == JlptLevel.N5 }
  val n4Count = n4KanjiCount + viewModel.allVocab.count { it.level == JlptLevel.N4 }
  val n3Count = n3KanjiCount + viewModel.allVocab.count { it.level == JlptLevel.N3 }
  val n2Count = n2KanjiCount + viewModel.allVocab.count { it.level == JlptLevel.N2 }
  val n1Count = n1KanjiCount + viewModel.allVocab.count { it.level == JlptLevel.N1 }

  val masteredCount = uiState.progressMap.values.count { it.isMastered }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavigationRail && isPrimaryTab) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            primaryNavDestinations.forEach { dest ->
              val selected =
                currentDestination?.hierarchy?.any { it.route == dest.route } == true
              val label = stringResource(dest.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToPrimaryTab(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = CoralPrimary,
                    selectedTextColor = CoralPrimary,
                    indicatorColor = CoralLight,
                  ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      PlayfulBackground(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        Row(modifier = Modifier.fillMaxSize()) {
          if (useNavigationRail && isPrimaryTab) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars),
            ) {
              primaryNavDestinations.forEach { dest ->
                val selected =
                  currentDestination?.hierarchy?.any { it.route == dest.route } == true
                val label = stringResource(dest.labelRes)
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateToPrimaryTab(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = label,
                    )
                  },
                  label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                  colors =
                    NavigationRailItemDefaults.colors(
                      selectedIconColor = CoralPrimary,
                      selectedTextColor = CoralPrimary,
                      indicatorColor = CoralLight,
                    ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }

          Column(modifier = Modifier.weight(1f).fillMaxSize()) {
            // Back bar for Home sub-screens (hidden inside Story Reader, Level Workspace, and Full-JP Exam)
            val showSubScreenBackBar =
              !isPrimaryTab &&
                currentRoute != NavRoutes.LEVEL_WORKSPACE &&
                currentRoute != NavRoutes.EXAM &&
                currentRoute != NavRoutes.CHOUKAI &&
                currentRoute != NavRoutes.KANJI_WRITE_TEST &&
                !(currentRoute == NavRoutes.STORY && uiState.story.activeStoryId != null)

            if (showSubScreenBackBar) {
              val subTitle =
                when (currentRoute) {
                  NavRoutes.KANA -> "Huruf Kana"
                  NavRoutes.STORY -> "Buku Cerita Dongeng"
                  NavRoutes.FLASHCARD -> "Flashcard"
                  NavRoutes.QUIZ -> "Kuis Latihan"
                  else -> "Kembali"
                }
              SubScreenTopBar(
                title = subTitle,
                onBack = { navController.popBackStack() },
              )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
              NavHost(
                navController = navController,
                startDestination = NavRoutes.HOME,
                modifier = Modifier.fillMaxSize(),
              ) {
                composable(NavRoutes.HOME) {
                  HomeScreen(
                    uiState = uiState,
                    nickname = nickname,
                    isPremium = isPremium,
                    totalCurriculumItems = totalCurriculumItems,
                    hiraganaCount = viewModel.hiraganaList.size,
                    katakanaCount = viewModel.katakanaList.size,
                    n5Count = n5Count,
                    n4Count = n4Count,
                    n3Count = n3Count,
                    n2Count = n2Count,
                    n1Count = n1Count,
                    storyCount = viewModel.allStories.size,
                    onOpenKana = { type ->
                      viewModel.setKanaType(type)
                      openHomeSubRoute(NavRoutes.KANA)
                    },
                    onOpenJlpt = { level ->
                      if (level != JlptLevel.N5 && !isPremium) {
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            "Level ${level.badgeText} adalah materi Premium. Minta admin mengaktifkan akunmu."
                          )
                        }
                      } else {
                        viewModel.openLevelWorkspace(level)
                        openHomeSubRoute(NavRoutes.LEVEL_WORKSPACE)
                      }
                    },
                    onOpenStories = { openHomeSubRoute(NavRoutes.STORY) },
                    onOpenFlashcards = { deckType, levelFilter ->
                      viewModel.updateFlashcardFilter(
                        deckType = deckType,
                        levelFilter = levelFilter,
                      )
                      openHomeSubRoute(NavRoutes.FLASHCARD)
                    },
                    onOpenQuiz = { openHomeSubRoute(NavRoutes.QUIZ) },
                    onOpenExam = { openHomeSubRoute(NavRoutes.EXAM) },
                    onOpenChoukai = { openHomeSubRoute(NavRoutes.CHOUKAI) },
                    onOpenKanjiWriteTest = { openHomeSubRoute(NavRoutes.KANJI_WRITE_TEST) },
                  )
                }

                composable(NavRoutes.HAFALAN) {
                  HafalanScreen(
                    state = uiState.hafalan,
                    allKanji = viewModel.allKanji,
                    allVocab = viewModel.allVocab,
                    allParticles = viewModel.allParticles,
                    progressMap = uiState.progressMap,
                    onSelectLevel = viewModel::selectHafalanLevel,
                    onOpenChecklist = viewModel::openHafalanChecklist,
                    onStartSession = viewModel::startHafalanSession,
                    onSelectOption = viewModel::selectHafalanOption,
                    onNextQuestion = viewModel::nextHafalanQuestion,
                    onContinueRound = viewModel::continueHafalanRound,
                    onExitSession = viewModel::exitHafalanSession,
                    onToggleMastered = viewModel::toggleMastery,
                    onSpeak = speak,
                  )
                }

                composable(NavRoutes.DAILY_EXAM) {
                  DailyExamScreen(
                    state = uiState.dailyExam,
                    nickname = nickname,
                    isPremium = isPremium,
                    availableQuestions = viewModel.dailyExamQuestionCount(uiState.dailyExam.selectedLevel),
                    streakDays = uiState.stats.dailyStreak,
                    lastScore = uiState.stats.lastDailyQuizScore,
                    isDoneToday = uiState.stats.lastDailyQuizDate == uiState.dailyExam.todayDate,
                    onSelectLevel = viewModel::setDailyExamLevel,
                    onStartExam = { viewModel.startDailyExam() },
                    onSelectOption = viewModel::selectDailyExamOption,
                    onGoToQuestion = viewModel::goToDailyExamQuestion,
                    onStepQuestion = viewModel::stepDailyExamQuestion,
                    onFinishSession = viewModel::finishDailyExamSession,
                    onSkipBreak = viewModel::skipDailyExamBreak,
                    onExitExam = viewModel::exitDailyExam,
                    onPlayListeningFull = { q ->
                      val segments = buildList {
                        if (q.situationJp.isNotBlank()) {
                          add(
                            TtsSegment(
                              tag = "intro",
                              text = q.situationJp,
                              pitch = 1.0f,
                              pauseAfterMs = 550L,
                            )
                          )
                        }
                        q.turns.forEachIndexed { idx, turn ->
                          add(
                            TtsSegment(
                              tag = "turn_$idx",
                              text = turn.textJp,
                              pitch = turn.speaker.pitch,
                              pauseAfterMs = 380L,
                            )
                          )
                        }
                        add(
                          TtsSegment(
                            tag = "question",
                            text = "質問です。${q.promptJp}",
                            pitch = 1.0f,
                            pauseAfterMs = 550L,
                          )
                        )
                        q.options.forEachIndexed { optIdx, optText ->
                          add(
                            TtsSegment(
                              tag = "option_$optIdx",
                              text = "${optIdx + 1}番。$optText",
                              pitch = 1.0f,
                              pauseAfterMs = 450L,
                            )
                          )
                        }
                      }
                      playSegments(segments)
                    },
                    onPlayListeningQuestion = { q ->
                      playSegments(
                        listOf(
                          TtsSegment(
                            tag = "question",
                            text = "質問です。${q.promptJp}",
                            pitch = 1.0f,
                            pauseAfterMs = 200L,
                          )
                        )
                      )
                    },
                    onPlayListeningOption = { q, optIdx ->
                      val optText = q.options.getOrNull(optIdx)
                      if (!optText.isNullOrBlank()) {
                        playSegments(
                          listOf(
                            TtsSegment(
                              tag = "option_$optIdx",
                              text = "${optIdx + 1}番。$optText",
                              pitch = 1.0f,
                              pauseAfterMs = 150L,
                            )
                          )
                        )
                      }
                    },
                  )
                }

                composable(NavRoutes.SETTINGS) {
                  SettingsScreen(
                    stats = uiState.stats,
                    nickname = nickname,
                    isPremium = isPremium,
                    userEmail = userEmail,
                    isSavingNickname = isSavingNickname,
                    nicknameSaveError = nicknameSaveError,
                    masteredCount = masteredCount,
                    hiraganaCount = viewModel.hiraganaList.size,
                    katakanaCount = viewModel.katakanaList.size,
                    n5KanjiCount = n5KanjiCount,
                    n4KanjiCount = n4KanjiCount,
                    n3KanjiCount = n3KanjiCount,
                    n2KanjiCount = n2KanjiCount,
                    n1KanjiCount = n1KanjiCount,
                    vocabCount = viewModel.allVocab.size,
                    particleCount = viewModel.allParticles.size,
                    storyCount = viewModel.allStories.size,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onUpdateNickname = onUpdateNickname,
                    onClearNicknameError = onClearNicknameError,
                    onSignOut = onSignOut,
                  )
                }

                composable(NavRoutes.KANA) {
                  KanaScreen(
                    selectedType = uiState.selectedKanaType,
                    selectedGroup = uiState.selectedKanaGroup,
                    hiraganaList = viewModel.hiraganaList,
                    katakanaList = viewModel.katakanaList,
                    progressMap = uiState.progressMap,
                    onSelectType = viewModel::setKanaType,
                    onSelectGroup = viewModel::setKanaGroup,
                    onToggleMastered = viewModel::toggleMastery,
                    onSpeak = speak,
                  )
                }

                composable(NavRoutes.LEVEL_WORKSPACE) {
                  LevelWorkspaceScreen(
                    workspaceState = uiState.levelWorkspace,
                    allKanji = viewModel.allKanji,
                    allVocab = viewModel.allVocab,
                    allParticles = viewModel.allParticles,
                    progressMap = uiState.progressMap,
                    onBackToHome = { navController.popBackStack() },
                    onSelectTab = viewModel::setLevelWorkspaceTab,
                    onSearchChange = viewModel::setLevelSearchQuery,
                    onSelectVocabCategory = viewModel::setLevelVocabCategory,
                    onSelectKanjiChapter = viewModel::selectLevelKanjiChapter,
                    onToggleMastered = viewModel::toggleMastery,
                    onSelectWriteKanjiIndex = viewModel::selectWriteKanjiIndex,
                    onStepWriteKanji = viewModel::stepWriteKanji,
                    onSelectFlashcardDeck = { deck ->
                      viewModel.updateLevelFlashcardFilter(deckType = deck)
                    },
                    onToggleFlashcardUnmastered = {
                      viewModel.updateLevelFlashcardFilter(
                        onlyUnmastered = !uiState.levelWorkspace.flashcardOnlyUnmastered
                      )
                    },
                    onFlipFlashcard = viewModel::flipLevelFlashcard,
                    onAnswerFlashcard = viewModel::answerLevelFlashcard,
                    onRestartFlashcard = viewModel::restartLevelFlashcard,
                    onSpeak = speak,
                  )
                }

                composable(NavRoutes.STORY) {
                  StoryScreen(
                    storyState = uiState.story,
                    allStories = viewModel.allStories,
                    progressMap = uiState.progressMap,
                    onSelectLevelFilter = viewModel::setStoryLevelFilter,
                    onOpenStory = viewModel::openStory,
                    onSelectChapter = viewModel::selectStoryChapter,
                    onCloseStory = viewModel::closeStory,
                    onToggleTranslation = viewModel::toggleStoryTranslation,
                    onToggleFurigana = viewModel::toggleStoryFurigana,
                    onCompleteStory = viewModel::completeStory,
                    onSpeak = speak,
                  )
                }

                composable(NavRoutes.FLASHCARD) {
                  FlashcardScreen(
                    state = uiState.flashcard,
                    onSelectDeckType = { deck ->
                      viewModel.updateFlashcardFilter(deckType = deck)
                    },
                    onSelectLevelFilter = { level ->
                      viewModel.updateFlashcardFilter(levelFilter = level)
                    },
                    onToggleUnmasteredOnly = {
                      viewModel.updateFlashcardFilter(
                        onlyUnmastered = !uiState.flashcard.onlyUnmastered
                      )
                    },
                    onShuffle = { viewModel.restartFlashcardDeck(shuffle = true) },
                    onFlip = viewModel::flipFlashcard,
                    onAnswer = viewModel::answerFlashcard,
                    onRestart = viewModel::restartFlashcardDeck,
                    onSpeak = speak,
                  )
                }

                composable(NavRoutes.QUIZ) {
                  QuizScreen(
                    quizState = uiState.quiz,
                    stats = uiState.stats,
                    onStartQuiz = viewModel::startQuiz,
                    onSelectOption = viewModel::selectQuizOption,
                    onNextQuestion = viewModel::nextQuizQuestion,
                    onExitQuiz = viewModel::exitQuiz,
                    onSpeak = speak,
                  )
                }

                composable(NavRoutes.EXAM) {
                  JapaneseExamScreen(
                    state = uiState.exam,
                    onBackToHome = {
                      viewModel.exitExamToLobby()
                      navController.popBackStack()
                    },
                    onSelectLevel = viewModel::setExamLevel,
                    onSelectCategory = viewModel::setExamCategory,
                    onToggleTimer = viewModel::setExamTimerEnabled,
                    onStartExam = viewModel::startExam,
                    onSelectOption = viewModel::selectExamOption,
                    onGoToQuestion = viewModel::goToExamQuestion,
                    onStepQuestion = viewModel::stepExamQuestion,
                    onFinishExam = { viewModel.finishExam(timedOut = false) },
                    onExitToLobby = viewModel::exitExamToLobby,
                    onSpeak = speak,
                  )
                }

                composable(NavRoutes.CHOUKAI) {
                  ChoukaiScreen(
                    state = uiState.choukai,
                    isAudioPlaying = isAudioPlaying,
                    activeSegmentTag = activeAudioSegment,
                    speechRate = speechRate,
                    onBackToHome = {
                      ttsHelper.stop()
                      viewModel.exitChoukaiToLobby()
                      navController.popBackStack()
                    },
                    onSelectLevel = viewModel::setChoukaiLevel,
                    onSelectMode = viewModel::setChoukaiMode,
                    onToggleTimer = viewModel::setChoukaiTimerEnabled,
                    onStartChoukai = viewModel::startChoukai,
                    onSelectOption = viewModel::selectChoukaiOption,
                    onGoToQuestion = viewModel::goToChoukaiQuestion,
                    onStepQuestion = viewModel::stepChoukaiQuestion,
                    onFinishChoukai = viewModel::finishChoukai,
                    onExitToLobby = viewModel::exitChoukaiToLobby,
                    onPlayFullQuestion = { q ->
                      val segments = buildList {
                        add(
                          TtsSegment(
                            tag = "intro",
                            text = q.situationJp,
                            pitch = 1.0f,
                            pauseAfterMs = 550L,
                          )
                        )
                        q.turns.forEachIndexed { idx, turn ->
                          add(
                            TtsSegment(
                              tag = "turn_$idx",
                              text = turn.textJp,
                              pitch = turn.speaker.pitch,
                              pauseAfterMs = 380L,
                            )
                          )
                        }
                        add(
                          TtsSegment(
                            tag = "question",
                            text = "質問です。${q.questionJp}",
                            pitch = 1.0f,
                            pauseAfterMs = 550L,
                          )
                        )
                        q.options.forEachIndexed { optIdx, optText ->
                          add(
                            TtsSegment(
                              tag = "option_$optIdx",
                              text = "${optIdx + 1}番。$optText",
                              pitch = 1.0f,
                              pauseAfterMs = 450L,
                            )
                          )
                        }
                      }
                      playSegments(segments)
                    },
                    onPlayQuestionOnly = { q ->
                      playSegments(
                        listOf(
                          TtsSegment(
                            tag = "question",
                            text = "質問です。${q.questionJp}",
                            pitch = 1.0f,
                            pauseAfterMs = 200L,
                          )
                        )
                      )
                    },
                    onPlaySingleChoice = { q, optIdx ->
                      val optText = q.options.getOrNull(optIdx)
                      if (!optText.isNullOrBlank()) {
                        playSegments(
                          listOf(
                            TtsSegment(
                              tag = "option_$optIdx",
                              text = "${optIdx + 1}番。$optText",
                              pitch = 1.0f,
                              pauseAfterMs = 150L,
                            )
                          )
                        )
                      }
                    },
                    onStopAudio = { ttsHelper.stop() },
                    onChangeSpeed = { rate -> ttsHelper.setSpeechRate(rate) },
                  )
                }

                composable(NavRoutes.KANJI_WRITE_TEST) {
                  KanjiWriteTestScreen(
                    state = uiState.kanjiWriteTest,
                    allKanji = viewModel.allKanji,
                    onBackToHome = {
                      viewModel.exitKanjiWriteTest()
                      navController.popBackStack()
                    },
                    onStartLevel = viewModel::startKanjiWriteTest,
                    onSubmitAttempt = viewModel::submitKanjiWriteAttempt,
                    onToggleOverlay = viewModel::toggleKanjiWriteOverlay,
                    onNextQuestion = viewModel::nextKanjiWriteQuestion,
                    onExitSession = viewModel::exitKanjiWriteTest,
                    onSpeak = speak,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SubScreenTopBar(
  title: String,
  onBack: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("subscreen_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Kembali ke Beranda",
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
