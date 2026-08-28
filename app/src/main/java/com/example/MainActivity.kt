package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.navigation.ExploreRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.NearbyRoute
import com.example.ui.navigation.OnboardingRoute
import com.example.ui.navigation.SaarthiRoute
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.home.HomeScreen
import com.example.ui.saarthi.SaarthiScreen
import com.example.ui.explore.ExploreScreen
import com.example.ui.nearby.NearbyScreen
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    val prefs = getSharedPreferences("crash_prefs", Context.MODE_PRIVATE)
    val lastCrash = prefs.getString("last_crash", null)
    
    if (lastCrash != null) {
        prefs.edit().remove("last_crash").commit()
        setContent {
            MyApplicationTheme {
                Surface(color = Color.Red, modifier = Modifier.fillMaxSize()) {
                    LazyColumn(modifier = Modifier.padding(16.dp).windowInsetsPadding(WindowInsets.navigationBars)) {
                        item {
                            Text(text = "FATAL CRASH DETECTED:\n\n$lastCrash", color = Color.White)
                        }
                    }
                }
            }
        }
        return
    }

    val oldHandler = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
        prefs.edit().putString("last_crash", throwable.stackTraceToString()).commit()
        oldHandler?.uncaughtException(thread, throwable)
    }

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val userState by viewModel.userState.collectAsStateWithLifecycle()
        
        when (val state = userState) {
            is com.example.ui.UserState.Loading -> {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            }
            is com.example.ui.UserState.Success -> {
                val user = state.user
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination

                val showBottomNav = currentDestination?.route?.contains("OnboardingRoute") == false && user?.isOnboarded == true

                Scaffold(
                  modifier = Modifier.fillMaxSize(),
                  bottomBar = {
                    if (showBottomNav) {
                        NavigationBar {
                            val items = listOf(
                                BottomNavItem("Home", HomeRoute, Icons.Filled.Home, Icons.Outlined.Home),
                                BottomNavItem("Explore", ExploreRoute, Icons.Filled.Explore, Icons.Outlined.Explore),
                                BottomNavItem("Saarthi", SaarthiRoute, Icons.Filled.Chat, Icons.Outlined.Chat),
                                BottomNavItem("Nearby", NearbyRoute, Icons.Filled.LocationOn, Icons.Outlined.LocationOn)
                            )
                            items.forEach { item ->
                                val selected = currentDestination?.hierarchy?.any { it.route?.contains(item.route::class.simpleName!!) == true } == true
                                NavigationBarItem(
                                    icon = { Icon(if (selected) item.selectedIcon else item.unselectedIcon, contentDescription = item.name) },
                                    label = { Text(item.name) },
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(item.route) {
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
                    
                    val startDest = if (user?.isOnboarded == true) HomeRoute else OnboardingRoute
                    
                    NavHost(
                        navController = navController,
                        startDestination = startDest,
                        modifier = Modifier.padding(innerPadding).fillMaxSize()
                    ) {
                        composable<OnboardingRoute> {
                            OnboardingScreen(onComplete = { u ->
                                viewModel.completeOnboarding(u)
                                navController.navigate(HomeRoute) {
                                    popUpTo(0) // Clear backstack
                                }
                            })
                        }
                        composable<HomeRoute> {
                            HomeScreen(viewModel = viewModel)
                        }
                        composable<ExploreRoute> {
                            ExploreScreen(viewModel = viewModel)
                        }
                        composable<SaarthiRoute> {
                            SaarthiScreen(userContext = user.toString())
                        }
                        composable<NearbyRoute> {
                            NearbyScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
      }
    }
  }
}

data class BottomNavItem(
    val name: String,
    val route: Any,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
