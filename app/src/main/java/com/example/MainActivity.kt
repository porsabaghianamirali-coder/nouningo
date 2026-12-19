package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.CurriculumData
import com.example.data.NouningoRepository
import com.example.data.SpeechAudioManager
import com.example.data.ThemePreferences
import com.example.data.UiState
import com.example.ui.components.NouningoTopHeader
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.BooksScreen
import com.example.ui.screens.CommunityChatScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.LandingLearningScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.UserPanelScreen
import com.example.ui.theme.NouningoTheme
import com.example.viewmodel.NouningoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.DEBUG) {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        }
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val themePrefs = remember(context) { ThemePreferences(context) }
            val isDarkTheme by themePrefs.isDarkTheme.collectAsStateWithLifecycle(initialValue = false)

            LaunchedEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    }
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NouningoTheme(darkTheme = isDarkTheme) {
                    NouningoRootApp(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            scope.launch { themePrefs.setDarkTheme(!isDarkTheme) }
                        }
                    )
                }
            }
        }
    }
}

private data class NavDestination(
    val index: Int,
    val labelFa: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val nouningoTabs = listOf(
    NavDestination(0, "خانه", Icons.Rounded.Home, Icons.Outlined.Home, "nav_tab_home"),
    NavDestination(1, "دیکشنری", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_tab_dictionary"),
    NavDestination(2, "کتاب‌ها", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_tab_books"),
    NavDestination(3, "پروفایل", Icons.Rounded.Person, Icons.Outlined.Person, "nav_tab_profile"),
    NavDestination(4, "انجمن", Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_tab_chat"),
    NavDestination(5, "معلم AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tab_ai_tutor")
)

@Composable
private fun NouningoRootApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = currentUser!!.uid
        val googleEmail = currentUser!!.email
        key(uid) {
            AuthenticatedNouningoShell(
                currentUserId = uid,
                googleEmail = googleEmail,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme
            )
        }
    }
}

@Composable
private fun AuthenticatedNouningoShell(
    currentUserId: String,
    googleEmail: String?,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: NouningoViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                NouningoViewModel(NouningoRepository(context))
            }
        }
    )

    val audioManager = remember(context) { SpeechAudioManager(context) }
    DisposableEffect(audioManager) {
        onDispose { audioManager.release() }
    }

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val savedWordsState by viewModel.savedWordsState.collectAsStateWithLifecycle()
    val studyChatState by viewModel.studyChatState.collectAsStateWithLifecycle()
    val freeChatState by viewModel.freeChatState.collectAsStateWithLifecycle()
    val dictState by viewModel.dictionaryState.collectAsStateWithLifecycle()
    val chatWarning by viewModel.chatWarning.collectAsStateWithLifecycle()
    val isSavingProfile by viewModel.isSavingProfile.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeLessonId by rememberSaveable { mutableStateOf<String?>(null) }

    val profile = (profileState as? UiState.Success)?.data
    val savedWordsCount = (savedWordsState as? UiState.Success)?.data?.size ?: 0
    val activeLesson = activeLessonId?.let { CurriculumData.findLessonById(it) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.navigationBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                NouningoTopHeader(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme
                )
            },
            bottomBar = {
                if (!useNavRail && activeLesson == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        nouningoTabs.forEach { tab ->
                            val selected = selectedTab == tab.index
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    activeLessonId = null
                                    selectedTab = tab.index
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelFa
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelFa,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(tab.tag)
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        nouningoTabs.forEach { tab ->
                            val selected = selectedTab == tab.index && activeLesson == null
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    activeLessonId = null
                                    selectedTab = tab.index
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelFa
                                    )
                                },
                                label = { Text(tab.labelFa, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (activeLesson != null) {
                        LessonDetailScreen(
                            lesson = activeLesson,
                            isCompleted = activeLesson.id in (profile?.completedLessonIds ?: emptyList()),
                            audioManager = audioManager,
                            onCompleteLesson = { viewModel.completeLesson(it) },
                            onBack = { activeLessonId = null }
                        )
                    } else {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                            },
                            label = "nouningoPageTransition"
                        ) { tab ->
                            when (tab) {
                                0 -> LandingLearningScreen(
                                    profile = profile,
                                    savedWordsCount = savedWordsCount,
                                    onOpenLesson = { lesson -> activeLessonId = lesson.id },
                                    onNavigateTab = { target -> selectedTab = target }
                                )
                                1 -> DictionaryScreen(
                                    dictState = dictState,
                                    savedWordsState = savedWordsState,
                                    audioManager = audioManager,
                                    onQueryChange = viewModel::onDictionaryQueryChanged,
                                    onImmediateSearch = viewModel::triggerImmediateOnlineSearch,
                                    onToggleBookmark = viewModel::toggleBookmarkWord,
                                    onDeleteSavedWord = viewModel::deleteSavedWordById,
                                    onNavigateTab = { target -> selectedTab = target }
                                )
                                2 -> BooksScreen(
                                    savedBookIds = profile?.savedBookIds ?: emptyList(),
                                    onToggleSaveBook = viewModel::toggleBookSaved,
                                    onNavigateTab = { target -> selectedTab = target }
                                )
                                3 -> UserPanelScreen(
                                    profileState = profileState,
                                    savedWordsCount = savedWordsCount,
                                    googleEmail = googleEmail,
                                    isSaving = isSavingProfile,
                                    onSaveProfile = viewModel::saveProfile,
                                    onSignOut = {
                                        signOutUser(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    },
                                    onNavigateTab = { target -> selectedTab = target }
                                )
                                4 -> CommunityChatScreen(
                                    currentUserId = currentUserId,
                                    studyChatState = studyChatState,
                                    freeChatState = freeChatState,
                                    chatWarning = chatWarning,
                                    onClearWarning = viewModel::clearChatWarning,
                                    onSendMessage = viewModel::sendCommunityMessage,
                                    onDeleteMessage = viewModel::deleteCommunityMessage
                                )
                                5 -> AiTutorScreen(userLevel = profile?.englishLevel ?: "A2")
                            }
                        }
                    }
                }
            }
        }
    }
}
