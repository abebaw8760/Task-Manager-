package com.example.taskmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.taskmanager.network.NetworkModule
import com.example.taskmanager.repository.TaskRepository
import com.example.taskmanager.ui.GoalTasksScreen
import com.example.taskmanager.ui.GoalsListScreen
import com.example.taskmanager.ui.TaskDetailScreen
import com.example.taskmanager.ui.TaskGeneratorScreen
import com.example.taskmanager.ui.theme.TaskManagerTheme
import com.example.taskmanager.viewmodel.TaskViewModel
import com.example.taskmanager.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {
    
    private val viewModel: TaskViewModel by viewModels {
        TaskViewModelFactory(
            TaskRepository(
                dao = MyApp.database.taskDao(),
                ai = NetworkModule.aiService
            )
        )
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            TaskManagerTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Only show bottom bar on main screens
                        if (currentRoute == "generator" || currentRoute == "goals") {
                            NavigationBar {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Add, contentDescription = "Generate") },
                                    label = { Text("Generate") },
                                    selected = currentRoute == "generator",
                                    onClick = {
                                        navController.navigate("generator") {
                                            popUpTo("generator") { inclusive = true }
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.List, contentDescription = "Goals") },
                                    label = { Text("Goals") },
                                    selected = currentRoute == "goals",
                                    onClick = {
                                        navController.navigate("goals") {
                                            popUpTo("generator")
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "generator",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("generator") {
                            TaskGeneratorScreen(vm = viewModel)
                        }
                        
                        composable("goals") {
                            GoalsListScreen(
                                viewModel = viewModel,
                                onGoalClick = { goal ->
                                    navController.navigate("goal/${goal}")
                                }
                            )
                        }
                        
                        composable("goal/{goalName}") { backStackEntry ->
                            val goalName = backStackEntry.arguments?.getString("goalName") ?: ""
                            GoalTasksScreen(
                                goal = goalName,
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onTaskClick = { taskId ->
                                    navController.navigate("detail/$taskId")
                                }
                            )
                        }
                        
                        composable(
                            route = "detail/{taskId}",
                            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val taskId = backStackEntry.arguments?.getLong("taskId") ?: 0L
                            TaskDetailScreen(
                                taskId = taskId,
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}