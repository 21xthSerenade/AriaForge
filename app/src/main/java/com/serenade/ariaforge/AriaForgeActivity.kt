package com.serenade.ariaforge

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.serenade.ariaforge.ui.AriaForgeTheme
import kotlinx.coroutines.delay

class AriaForgeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7
            )
        }
        val prefs = Prefs(this)
        setContent { AriaForgeApp(prefs) }
    }
}

@Composable
fun AriaForgeApp(prefs: Prefs) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val state = remember { AppState(prefs, context) }
    var welcomed by remember { mutableStateOf(prefs.welcomed) }
    var profileTick by remember { mutableStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.snack) {
        state.snack?.let { msg ->
            snackbar.showSnackbar(msg)
            state.snack = null
        }
    }
    AriaForgeTheme(state.accent) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize()) {
                when {
                    !welcomed -> WelcomeScreen(state) {
                        prefs.welcomed = true; welcomed = true
                    }
                    !state.setupDone -> WizardScreen(state) {}
                    state.detailTool != null -> ToolDetailScreen(state, state.detailTool!!)
                    else -> {
                        AnimatedContent(
                            targetState = state.destination, label = "destination"
                        ) { dest ->
                            // profileTick forces Home/Settings refresh after profile save.
                            val tick = profileTick
                            when (dest) {
                                Destination.Home -> HomeScreen(state)
                                Destination.Store -> StoreScreen(state)
                                Destination.Sessions -> SessionsScreen(state)
                                Destination.Files -> FilesScreen(state)
                                Destination.Settings -> SettingsScreen(state) { profileTick++ }
                            }
                        }
                        val showPill = state.destination != Destination.Sessions ||
                            (state.pillVisible && !state.fullscreen)
                        if (showPill) FloatingPillNav(
                            state, Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
                SnackbarHost(
                    snackbar,
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 84.dp)
                ) { data ->
                    Snackbar(
                        containerColor = com.serenade.ariaforge.ui.CardSurfaceHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                    ) { Text(data.visuals.message) }
                }
            }
        }
    }
}
