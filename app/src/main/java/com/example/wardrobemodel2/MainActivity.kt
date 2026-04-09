package com.example.wardrobemodel2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.wardrobemodel2.ui.Screen
import com.example.wardrobemodel2.ui.navItems
import com.example.wardrobemodel2.ui.screens.AddItemScreen
import com.example.wardrobemodel2.ui.screens.LaundryScreen
import com.example.wardrobemodel2.ui.screens.PlannerScreen
import com.example.wardrobemodel2.ui.screens.WardrobeScreen
import com.example.wardrobemodel2.ui.theme.WardrobeModel2Theme
import com.example.wardrobemodel2.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val app = context.applicationContext as WardrobeApplication
            
            val wardrobeViewModel: WardrobeViewModel = viewModel(factory = WardrobeViewModelFactory(app.repository))
            val laundryViewModel: LaundryViewModel = viewModel(factory = LaundryViewModelFactory(app.repository))
            val plannerViewModel: PlannerViewModel = viewModel(factory = PlannerViewModelFactory(app.repository))

            WardrobeModel2Theme {
                MainScreen(wardrobeViewModel, laundryViewModel, plannerViewModel)
            }
        }
    }
}

@Composable
fun MainScreen(
    wardrobeViewModel: WardrobeViewModel,
    laundryViewModel: LaundryViewModel,
    plannerViewModel: PlannerViewModel
) {
    val navController = rememberNavController()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            if (navItems.any { it.route == currentDestination?.route }) {
                NavigationBar {
                    navItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Wardrobe.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Wardrobe.route) { 
                WardrobeScreen(
                    viewModel = wardrobeViewModel,
                    onAddItemClick = { navController.navigate("add_item") }
                ) 
            }
            composable(Screen.Laundry.route) { LaundryScreen(laundryViewModel) }
            composable(Screen.Planner.route) { PlannerScreen(plannerViewModel) }
            composable("add_item") { 
                AddItemScreen(
                    viewModel = wardrobeViewModel,
                    onBack = { navController.popBackStack() }
                ) 
            }
        }
    }
}
