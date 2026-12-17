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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    // Direct mockup translation: the mockup frame is 412 CSS px wide and CSS px
    // ignore the system font scale. Scale density so 412 design units span the
    // screen and pin fontScale to 1 (unless larger-text accessibility is on),
    // so every dp/sp value in the code renders at mockup proportion.
    val configuration = LocalConfiguration.current
    val baseDensity = LocalDensity.current
    val designDensity = remember(configuration.screenWidthDp, prefs.bool("a11y_text")) {
        val factor = configuration.screenWidthDp / 412f
        Density(
            density = baseDensity.density * factor,
            fontScale = if (prefs.bool("a11y_text")) 1.15f else 1f
        )
    }
    CompositionLocalProvider(LocalDensity provides designDensity) {
    AriaForgeTheme(state.accent) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            // .amoled-ambient: four corner radial glows over true black.
            Box(
                Modifier.fillMaxSize().background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x293B82F6), Color.Transparent),
                        center = Offset(0f, 0f), radius = 900f
                    )
                ).background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x1C6366F1), Color.Transparent),
                        center = Offset(2400f, 120f), radius = 1800f
                    )
                )
            ) {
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
}
