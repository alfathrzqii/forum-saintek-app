package dev.imka.forumsaintek.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.imka.forumsaintek.ForumSaintekApp
import dev.imka.forumsaintek.ui.screens.auth.AuthViewModel
import dev.imka.forumsaintek.ui.screens.auth.LoginScreen
import dev.imka.forumsaintek.ui.screens.auth.RegisterScreen
import dev.imka.forumsaintek.ui.screens.home.HomeScreen
import dev.imka.forumsaintek.ui.screens.home.HomeViewModel
import dev.imka.forumsaintek.ui.screens.profile.ProfileScreen
import dev.imka.forumsaintek.ui.screens.profile.ProfileViewModel
import dev.imka.forumsaintek.ui.screens.saintekfess.SaintekfessScreen
import dev.imka.forumsaintek.ui.screens.settings.SettingsScreen
import dev.imka.forumsaintek.ui.screens.subforum.SubforumDetailScreen
import dev.imka.forumsaintek.ui.screens.subforum.SubforumListScreen
import dev.imka.forumsaintek.ui.screens.subforum.SubforumViewModel
import dev.imka.forumsaintek.ui.screens.thread.CreateThreadScreen
import dev.imka.forumsaintek.ui.screens.thread.ThreadDetailScreen
import dev.imka.forumsaintek.ui.screens.thread.ThreadViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    app: ForumSaintekApp = ForumSaintekApp.instance
) {
    val authViewModel = remember { AuthViewModel(app.authRepository) }
    val homeViewModel = remember { HomeViewModel(app.threadRepository, app.subforumRepository, app.voteRepository) }
    val subforumViewModel = remember { SubforumViewModel(app.subforumRepository, app.threadRepository, app.voteRepository) }
    val threadViewModel = remember { ThreadViewModel(app.threadRepository, app.commentRepository, app.subforumRepository, app.voteRepository, app.sessionManager) }
    val profileViewModel = remember { ProfileViewModel(app.authRepository, app.sessionManager) }

    val tokenState by app.sessionManager.accessTokenFlow.collectAsState(initial = null)
    val isLoggedIn = !tokenState.isNullOrBlank()

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        // Main App Screen with Bottom Navigation
        composable(Screen.Main.route) {
            MainContainerScreen(
                isLoggedIn = isLoggedIn,
                homeViewModel = homeViewModel,
                subforumViewModel = subforumViewModel,
                profileViewModel = profileViewModel,
                onNavigateToThread = { threadId ->
                    navController.navigate(Screen.ThreadDetail.createRoute(threadId))
                },
                onNavigateToSubforum = { slug ->
                    navController.navigate(Screen.SubforumDetail.createRoute(slug))
                },
                onNavigateToCreateThread = { subforum ->
                    if (isLoggedIn) {
                        navController.navigate(Screen.CreateThread.createRoute(subforum))
                    } else {
                        navController.navigate(Screen.Login.route)
                    }
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route)
                },
                onLoggedOut = {
                    profileViewModel.fetchProfile()
                }
            )
        }

        // Auth Destinations
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    profileViewModel.fetchProfile()
                    homeViewModel.refreshFeed()
                    navController.popBackStack()
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Subforum Detail
        composable(
            route = Screen.SubforumDetail.route,
            arguments = listOf(navArgument("slug") { type = NavType.StringType })
        ) { backStackEntry ->
            val slug = backStackEntry.arguments?.getString("slug") ?: ""
            SubforumDetailScreen(
                slug = slug,
                viewModel = subforumViewModel,
                onBackClick = { navController.popBackStack() },
                onThreadClick = { threadId ->
                    navController.navigate(Screen.ThreadDetail.createRoute(threadId))
                }
            )
        }

        // Thread Detail
        composable(
            route = Screen.ThreadDetail.route,
            arguments = listOf(navArgument("threadId") { type = NavType.StringType })
        ) { backStackEntry ->
            val threadId = backStackEntry.arguments?.getString("threadId") ?: ""
            ThreadDetailScreen(
                threadId = threadId,
                viewModel = threadViewModel,
                onBackClick = { navController.popBackStack() },
                onSubforumClick = { slug ->
                    navController.navigate(Screen.SubforumDetail.createRoute(slug))
                }
            )
        }

        // Create Thread Screen
        composable(
            route = Screen.CreateThread.route,
            arguments = listOf(
                navArgument("subforum") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val subforum = backStackEntry.arguments?.getString("subforum")
            CreateThreadScreen(
                viewModel = threadViewModel,
                prefilledSubforumSlug = subforum,
                onBackClick = { navController.popBackStack() },
                onThreadCreated = { newThreadId ->
                    homeViewModel.refreshFeed()
                    navController.popBackStack()
                    navController.navigate(Screen.ThreadDetail.createRoute(newThreadId))
                }
            )
        }

        // Settings Screen
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = profileViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun MainContainerScreen(
    isLoggedIn: Boolean,
    homeViewModel: HomeViewModel,
    subforumViewModel: SubforumViewModel,
    profileViewModel: ProfileViewModel,
    onNavigateToThread: (String) -> Unit,
    onNavigateToSubforum: (String) -> Unit,
    onNavigateToCreateThread: (String?) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onLoggedOut: () -> Unit
) {
    var currentTab by remember { mutableStateOf<BottomNavTab>(BottomNavTab.Home) }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentRoute = currentTab.route,
                onTabSelected = { tab -> currentTab = tab }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = currentTab != BottomNavTab.Profile,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                FloatingActionButton(
                    onClick = {
                        val prefill = if (currentTab == BottomNavTab.Saintekfess) "saintekfess" else null
                        onNavigateToCreateThread(prefill)
                    },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Buat Thread"
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentTab) {
                BottomNavTab.Home -> {
                    HomeScreen(
                        viewModel = homeViewModel,
                        onThreadClick = onNavigateToThread,
                        onSubforumClick = onNavigateToSubforum
                    )
                }
                BottomNavTab.Subforums -> {
                    SubforumListScreen(
                        viewModel = subforumViewModel,
                        onSubforumClick = onNavigateToSubforum
                    )
                }
                BottomNavTab.Saintekfess -> {
                    SaintekfessScreen(
                        viewModel = homeViewModel,
                        onThreadClick = onNavigateToThread,
                        onSubforumClick = onNavigateToSubforum
                    )
                }
                BottomNavTab.Profile -> {
                    ProfileScreen(
                        viewModel = profileViewModel,
                        onNavigateToSettings = onNavigateToSettings,
                        onNavigateToLogin = onNavigateToLogin,
                        onLoggedOut = onLoggedOut
                    )
                }
            }
        }
    }
}
