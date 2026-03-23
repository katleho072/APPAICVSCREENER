package com.example.airesumescreener.navHost

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.airesumescreener.screens.AuthScreen
import com.example.airesumescreener.screens.CreateJobScreen
import com.example.airesumescreener.screens.JobsScreen
import com.example.airesumescreener.screens.ProfileScreen
import com.example.airesumescreener.screens.ResultsScreen
import com.example.airesumescreener.screens.SplashScreen
import com.example.airesumescreener.screens.UploadScreen
import com.example.airesumescreener.viewModel.AuthViewModel
import com.example.airesumescreener.viewModel.ResumeViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    ResumeScreenerApp()
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun ResumeScreenerApp() {
    val navController                    = rememberNavController()
    val resumeViewModel: ResumeViewModel = viewModel()
    val authViewModel:   AuthViewModel   = viewModel()

    NavHost(navController = navController, startDestination = "splash") {

        // 1 — Splash
        composable("splash") {
            SplashScreen(
                onFinished = {
                    navController.navigate("auth") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        // 2 — Auth
        composable("auth") {
            AuthScreen(
                viewModel       = authViewModel,
                onAuthenticated = {
                    navController.navigate("jobs") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        // 3 — Jobs list
        composable("jobs") {
            JobsScreen(
                viewModel   = resumeViewModel,
                onCreateJob = { navController.navigate("create_job") },
                onOpenJob   = { jobId -> navController.navigate("upload/$jobId") },
                onProfile   = { navController.navigate("profile") }
            )
        }

        // 4 — Create job
        composable("create_job") {
            CreateJobScreen(
                viewModel    = resumeViewModel,
                onJobCreated = { jobId ->
                    navController.navigate("upload/$jobId") {
                        popUpTo("jobs")
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 5 — Upload CVs
        composable(
            route     = "upload/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: return@composable
            UploadScreen(
                viewModel = resumeViewModel,
                jobId     = jobId,
                onAnalyze = { navController.navigate("results") },
                onBack    = { navController.popBackStack() }
            )
        }

        // 6 — Results (no jobId needed — reads from ViewModel state)
        composable("results") {
            ResultsScreen(
                viewModel = resumeViewModel,
                onBack    = {
                    resumeViewModel.resetState()
                    navController.popBackStack()

                }
            )
        }

        // 7 — Profile
        composable("profile") {
            ProfileScreen(
                authViewModel   = authViewModel,
                resumeViewModel = resumeViewModel,
                onLogout = {
                    navController.navigate("auth") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}


/*

@Composable
fun ResumeScreenerApp() {
    val navController = rememberNavController()
    val viewModel: ResumeViewModel = viewModel()

    NavHost(navController = navController, startDestination = "jobs") {

        composable("jobs") {
            JobsScreen(
                viewModel    = viewModel,
                onCreateJob  = { navController.navigate("create_job") },
                onOpenJob    = { jobId -> navController.navigate("upload/$jobId") }
            )
        }

        composable("create_job") {
            CreateJobScreen(
                viewModel = viewModel,
                onJobCreated = { jobId ->
                    navController.navigate("upload/$jobId") {
                        popUpTo("jobs")
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "upload/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: return@composable
            UploadScreen(
                viewModel   = viewModel,
                jobId       = jobId,
                onAnalyze   = { navController.navigate("results/$jobId") },
                onBack      = { navController.popBackStack() }
            )
        }

        composable(
            route = "results/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: return@composable
            ResultsScreen(
                viewModel = viewModel,
                jobId     = jobId,
                onBack    = { navController.popBackStack() }
            )
        }
    }
}

*/
