package com.example.uassist.ui.screens.routes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import com.example.uassist.ui.components.MainTopBar
import com.example.uassist.ui.screens.AidScreen
import com.example.uassist.ui.screens.City
import com.example.uassist.ui.screens.EmailSentScreen
import com.example.uassist.ui.screens.ForgotPasswordScreen
import com.example.uassist.ui.screens.LoginScreen
import com.example.uassist.ui.screens.MapScreen
import com.example.uassist.ui.screens.NewsDetailScreen
import com.example.uassist.ui.screens.NewsScreen
import com.example.uassist.ui.screens.NotificationScreen
import com.example.uassist.ui.screens.ProfileScreen
import com.example.uassist.ui.screens.RegisterScreen
import com.example.uassist.ui.screens.ServicesScreen
import com.example.uassist.ui.views.MainViewModel
import com.example.uassist.ui.views.NewsViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun NavApp(startDestination: String, name: String?, hasNotification: Boolean) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route


    val bottomTabRoutes = listOf(
        Screen.News.route,
        Screen.Services.route,
        Screen.Aid.route,
        Screen.Profile.route
    )
    val showBottomBar = currentRoute in bottomTabRoutes

    CompositionLocalProvider(LocalNavController provides navController) {
        Scaffold(
            topBar = {
                if (showBottomBar) {
                    MainTopBar(
                        hasNotifications = hasNotification,
                        onNotificationClick = {navController.navigate(Screen.Notification.route)},
                        onProfileClick = { navController.navigate(Screen.Profile.route){
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        } },
                        userName = name
                    )
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    UAssistBottomBar(currentRoute)
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier
            ) {

                composable(Screen.Login.route) { LoginScreen() }
                composable(Screen.Register.route) { RegisterScreen() }
                composable(Screen.ForgotPassword.route) { ForgotPasswordScreen() }
                composable(Screen.EmailSent.route) { EmailSentScreen() }

                composable(Screen.City.route) {
                    val previousRoute = navController.previousBackStackEntry?.destination?.route
                    City(
                        onNavigateAfterSelect = {
                            if (previousRoute == Screen.Profile.route) {
                                navController.popBackStack()
                            } else {
                                navController.navigate(Screen.News.route) { popUpTo(0) }
                            }
                        }
                    )
                }

                composable(Screen.News.route) {
                    val newsViewModel: NewsViewModel = hiltViewModel()

                    NewsScreen(
                        modifier = Modifier.padding(paddingValues),
                        viewModel = newsViewModel,
                        onNewsClick = { newsId ->
                            navController.navigate(Screen.NewsDetail.createRoute(newsId))
                        }
                    ) }
                composable(Screen.Notification.route) {
                    NotificationScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Screen.Services.route) {
                    ServicesScreen(
                        modifier = Modifier.padding(paddingValues),
                        onCategoryClick =
                            {
                                navController.navigate(MapRoute(it))
                            })
                }
                composable(Screen.Aid.route) { AidScreen(modifier = Modifier.padding(paddingValues)) }
                composable(Screen.Profile.route) {
                    ProfileScreen(modifier = Modifier.padding(paddingValues),
                        onLogout = { FirebaseAuth.getInstance().signOut()
                            navController.navigate(Screen.Login.route) { popUpTo(0) } },
                        onNavigateToChangeCity = { navController.navigate(Screen.City.route)})}
                composable<MapRoute> { backStackEntry ->
                            val route: MapRoute = backStackEntry.toRoute()

                            MapScreen(type = route.type)
                        }



                composable(
                    route = Screen.NewsDetail.route,
                    arguments = listOf(navArgument("newsId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val newsId = backStackEntry.arguments?.getLong("newsId") ?: 0L

                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(Screen.News.route)
                    }
                    val newsViewModel: NewsViewModel = hiltViewModel(parentEntry)

                    NewsDetailScreen(
                        newsId = newsId,
                        viewModel = newsViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                }
            }
        }
    }
