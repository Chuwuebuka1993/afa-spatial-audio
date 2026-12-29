package com.afa.spatialaudio

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*

private enum class Workspace(val title: String, val state: String, val inCurrentScreen: Boolean = false) {
    Player("Music player", "Not implemented"),
    Sound("Sound studio", "Calibration tone and EQ only. Music files are not processed.", true),
    Dj("DJ and beat lab", "Not implemented"),
    Recording("Recording", "Not implemented"),
    Worship("AI worship studio", "Not implemented"),
    Interpreter("Work interpreter", "Text translation, not device-verified", true),
    Settings("Settings", "Not implemented")
}

private val StudioColors = darkColorScheme(
    primary = Color(0xFF4C8DFF), onPrimary = Color(0xFF04132E),
    secondary = Color(0xFF5FD4E6), background = Color(0xFF0A1020),
    surface = Color(0xFF0A1020), surfaceVariant = Color(0xFF1A2236),
    onBackground = Color(0xFFE8EDF7), onSurface = Color(0xFFE8EDF7),
    onSurfaceVariant = Color(0xFFB7C1D6)
)

class StudioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(0), SystemBarStyle.dark(0))
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = StudioColors) { StudioApp() } }
    }

    @Composable
    private fun StudioApp() {
        val nav = rememberNavController()
        NavHost(nav, startDestination = "home") {
            composable("home") {
                Page("AFA Spatial Audio") {
                    Workspace.entries.forEach { w ->
                        Card(onClick = { nav.navigate(w.name) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(w.title, style = MaterialTheme.typography.titleMedium)
                                Text(w.state, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            Workspace.entries.forEach { w ->
                composable(w.name) {
                    Page(w.title) {
                        Text(w.state)
                        if (w.inCurrentScreen) Button(onClick = {
                            startActivity(Intent(this@StudioActivity, MainActivity::class.java))
                        }) { Text("Open current studio screen") }
                        OutlinedButton(onClick = { nav.popBackStack() }) { Text("Back to home") }
                    }
                }
            }
        }
    }

    @Composable
    private fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                content()
            }
        }
    }
}
