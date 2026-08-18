package dev.imka.forumsaintek.ui.navigation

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
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    object Home : BottomNavTab(
        route = "tab_home",
        title = "Feed",
        selectedIcon = androidx.compose.material.icons.Icons.Filled.Home,
        unselectedIcon = androidx.compose.material.icons.Icons.Outlined.Home
    )

    object Subforums : BottomNavTab(
        route = "tab_subforums",
        title = "Subforum",
        selectedIcon = androidx.compose.material.icons.Icons.Filled.Category,
        unselectedIcon = androidx.compose.material.icons.Icons.Outlined.Category
    )

    object Saintekfess : BottomNavTab(
        route = "tab_saintekfess",
        title = "Saintekfess",
        selectedIcon = androidx.compose.material.icons.Icons.Filled.Lock,
        unselectedIcon = androidx.compose.material.icons.Icons.Outlined.Lock
    )

    object Profile : BottomNavTab(
        route = "tab_profile",
        title = "Profil",
        selectedIcon = androidx.compose.material.icons.Icons.Filled.Person,
        unselectedIcon = androidx.compose.material.icons.Icons.Outlined.Person
    )
}
