package dev.imka.forumsaintek

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.imka.forumsaintek.ui.navigation.AppNavGraph
import dev.imka.forumsaintek.ui.theme.ForumSaintekTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ForumSaintekTheme {
                AppNavGraph()
            }
        }
    }
}
