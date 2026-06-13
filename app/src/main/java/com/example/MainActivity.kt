package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AcademyViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {

    private val viewModel: AcademyViewModel by viewModels { AcademyViewModel.Factory }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                val selectedLesson by viewModel.selectedLesson.collectAsState()
                val quizActive by viewModel.quizActive.collectAsState()

                // Register native Android back handler to intercept roadmap deep routing navigation states
                BackHandler {
                    val handled = viewModel.handleBackNavigation()
                    if (!handled) {
                        finish()
                    }
                }

                // If active tutorial is running, render full-bleed, hidden-nav details
                val showBottomNav = selectedLesson == null && !quizActive

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomNav) {
                            AcademyBottomBar(
                                currentScreen = currentScreen,
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                        }
                    },
                    contentWindowInsets = WindowInsets.navigationBars
                ) { innerPadding ->
                    // Animated Crossfade Transitions between navigation menu nodes
                    AnimatedContent(
                        targetState = if (selectedLesson != null) {
                            "lesson"
                        } else if (quizActive) {
                            "quiz"
                        } else {
                            currentScreen.name
                        },
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "MainScreenAnim",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (showBottomNav) innerPadding else PaddingValues())
                    ) { targetState ->
                        when (targetState) {
                            "lesson" -> ActiveLessonScreen(viewModel = viewModel)
                            "quiz" -> PracticeScreen(viewModel = viewModel)
                            Screen.Home.name -> HomeScreen(viewModel = viewModel)
                            Screen.Lessons.name -> LessonsScreen(viewModel = viewModel)
                            Screen.Practice.name -> PracticeScreen(viewModel = viewModel)
                            Screen.Stats.name -> StatsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AcademyBottomBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit
) {
    NavigationBar(
        modifier = Modifier.testTag("main_bottom_nav")
    ) {
        NavigationBarItem(
            selected = currentScreen == Screen.Home,
            onClick = { onNavigate(Screen.Home) },
            label = { Text("Home") },
            icon = {
                Icon(
                    imageVector = if (currentScreen == Screen.Home) Icons.Default.Home else Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            modifier = Modifier.testTag("nav_home")
        )

        NavigationBarItem(
            selected = currentScreen == Screen.Lessons,
            onClick = { onNavigate(Screen.Lessons) },
            label = { Text("Lessons") },
            icon = {
                Icon(
                    imageVector = if (currentScreen == Screen.Lessons) Icons.Default.MenuBook else Icons.Outlined.MenuBook,
                    contentDescription = "Lessons"
                )
            },
            modifier = Modifier.testTag("nav_lessons")
        )

        NavigationBarItem(
            selected = currentScreen == Screen.Practice,
            onClick = { onNavigate(Screen.Practice) },
            label = { Text("Practice") },
            icon = {
                Icon(
                    imageVector = if (currentScreen == Screen.Practice) Icons.Default.Science else Icons.Outlined.Science,
                    contentDescription = "Practice"
                )
            },
            modifier = Modifier.testTag("nav_practice")
        )

        NavigationBarItem(
            selected = currentScreen == Screen.Stats,
            onClick = { onNavigate(Screen.Stats) },
            label = { Text("Stats") },
            icon = {
                Icon(
                    imageVector = if (currentScreen == Screen.Stats) Icons.Default.BarChart else Icons.Outlined.BarChart,
                    contentDescription = "Stats"
                )
            },
            modifier = Modifier.testTag("nav_stats")
        )
    }
}
