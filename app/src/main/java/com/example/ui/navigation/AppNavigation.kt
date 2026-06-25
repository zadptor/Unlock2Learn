package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.ChildDashboardScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.RoleSelectionScreen
import com.example.viewmodel.MainViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // Shared ViewModel tied to the activity
    val sharedViewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        sharedViewModel.loadPrefs(context)
    }

    NavHost(navController = navController, startDestination = "role_selection") {
        composable("role_selection") {
            RoleSelectionScreen(
                onParentSelected = { navController.navigate("parent_dashboard") },
                onChildSelected = { navController.navigate("child_dashboard") }
            )
        }
        composable("parent_dashboard") {
            ParentDashboardScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCustomQuestions = { navController.navigate("custom_questions") }
            )
        }
        composable("custom_questions") {
            com.example.ui.screens.CustomQuestionScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("child_dashboard") {
            val config = sharedViewModel.appConfig.collectAsState().value
            ChildDashboardScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() },
                onStartQuiz = { 
                    if (config.useAiTutor && config.isPremiumActivated) {
                        sharedViewModel.startTutorSession()
                        navController.navigate("ai_tutor")
                    } else {
                        navController.navigate("quiz") 
                    }
                }
            )
        }
        composable("quiz") {
            QuizScreen(
                viewModel = sharedViewModel,
                onQuizComplete = { navController.popBackStack() },
                onClose = { navController.popBackStack() }
            )
        }
        composable("ai_tutor") {
            AiTutorScreen(
                viewModel = sharedViewModel,
                onSessionComplete = { navController.popBackStack() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
