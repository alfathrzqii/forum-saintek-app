package dev.imka.forumsaintek.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Main : Screen("main")
    object SubforumDetail : Screen("subforum/{slug}") {
        fun createRoute(slug: String) = "subforum/$slug"
    }
    object ThreadDetail : Screen("thread/{threadId}") {
        fun createRoute(threadId: String) = "thread/$threadId"
    }
    object CreateThread : Screen("create_thread?subforum={subforum}") {
        fun createRoute(subforum: String? = null) = if (subforum != null) "create_thread?subforum=$subforum" else "create_thread"
    }
    object Settings : Screen("settings")
}

sealed class BottomNavTab(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : BottomNavTab(
        route = "tab_home",
        title = "Feed",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    object Subforums : BottomNavTab(
        route = "tab_subforums",
        title = "Subforum",
        selectedIcon = Icons.Filled.Category,
        unselectedIcon = Icons.Outlined.Category
    )

    object Saintekfess : BottomNavTab(
        route = "tab_saintekfess",
        title = "Saintekfess",
        selectedIcon = Icons.Filled.Lock,
        unselectedIcon = Icons.Outlined.Lock
    )

    object Profile : BottomNavTab(
        route = "tab_profile",
        title = "Profil",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}
