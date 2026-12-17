package com.serenade.ariaforge

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serenade.ariaforge.ui.AriaForgeTheme
import com.serenade.ariaforge.ui.CardSurface
import com.serenade.ariaforge.ui.CardSurfaceHigh
import com.serenade.ariaforge.ui.MutedText
import com.serenade.ariaforge.ui.accentColor
import com.termux.R
import androidx.compose.ui.viewinterop.AndroidView
import com.termux.terminal.TerminalSession
import com.termux.terminal.TerminalSessionClient
import com.termux.view.TerminalView
import com.termux.view.TerminalViewClient
import android.view.KeyEvent
import android.view.MotionEvent

class AriaForgeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = Prefs(this)
        setContent { AriaForgeApp(prefs) }
    }
}

enum class Destination(val label: String, val filled: ImageVector, val outlined: ImageVector) {
    Home("Home", Icons.Filled.Home, Icons.Outlined.Home),
    Store("Store", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    Sessions("Sessions", Icons.Filled.Terminal, Icons.Outlined.Terminal),
    Files("Files", Icons.Filled.Folder, Icons.Outlined.Folder),
    Settings("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun AriaForgeApp(prefs: Prefs) {
    var accent by remember { mutableStateOf(prefs.accent) }
    var welcomed by remember { mutableStateOf(prefs.welcomed) }
    AriaForgeTheme(accent) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (!welcomed) {
                WelcomeScreen(prefs) {
                    prefs.welcomed = true
                    welcomed = true
                }
            } else {
                MainShell(prefs, accent) { choice ->
                    accent = choice
                    prefs.accent = choice
                }
            }
        }
    }
}

/** LilyBloom-style welcome: icon, round profile photo, username only. No password, no login. */
@Composable
fun WelcomeScreen(prefs: Prefs, onDone: () -> Unit) {
    val context = LocalContext.current
    var username by remember { mutableStateOf(prefs.username) }
    var photoUri by remember { mutableStateOf(prefs.photoUri) }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            photoUri = uri.toString()
            prefs.photoUri = photoUri
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(36.dp))
        AnimatedVisibility(
            visible = !imeVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.app_icon),
                    contentDescription = "AriaForge icon",
                    modifier = Modifier.size(132.dp).clip(RoundedCornerShape(30.dp))
                )
                Spacer(Modifier.height(16.dp))
                Text("AriaForge", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("Kali tools for Android", color = MutedText)
                Spacer(Modifier.height(28.dp))
            }
        }
        Text(
            "Welcome",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(18.dp))
        ProfilePhoto(photoUri, 96.dp) {
            picker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        Text("Add profile photo", color = MutedText, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = {
                    prefs.username = ""
                    onDone()
                },
                shape = RoundedCornerShape(50)
            ) { Text("Skip") }
            Button(
                onClick = {
                    prefs.username = username.trim()
                    onDone()
                },
                shape = RoundedCornerShape(50)
            ) { Text("Next") }
        }
    }
}

@Composable
fun ProfilePhoto(photoUri: String, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember(photoUri) {
        if (photoUri.isBlank()) null else runCatching {
            context.contentResolver.openInputStream(Uri.parse(photoUri))?.use {
                BitmapFactory.decodeStream(it)
            }
        }.getOrNull()
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(CardSurfaceHigh)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(R.drawable.app_icon),
                contentDescription = "Default profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun MainShell(prefs: Prefs, accent: AccentChoice, onAccent: (AccentChoice) -> Unit) {
    var destination by remember { mutableStateOf(Destination.Home) }
    var name by remember { mutableStateOf(prefs.displayName) }
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(targetState = destination, label = "destination") { dest ->
            when (dest) {
                Destination.Home -> HomeScreen(name, prefs) { destination = it }
                Destination.Store -> StoreScreen()
                Destination.Sessions -> SessionsScreen(name)
                Destination.Files -> FilesScreen()
                Destination.Settings -> SettingsScreen(prefs, accent, onAccent) {
                    name = prefs.displayName
                }
            }
        }
        FloatingPillNav(
            destination = destination,
            accent = accent,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) { destination = it }
    }
}

/**
 * LilyBloom-style floating pill: the pill itself is solid, everything behind
 * and around it stays transparent so content scrolls visibly behind it.
 * The active indicator slides to the new destination.
 */
@Composable
fun FloatingPillNav(
    destination: Destination,
    accent: AccentChoice,
    modifier: Modifier = Modifier,
    onSelect: (Destination) -> Unit
) {
    val entries = Destination.entries
    BoxWithConstraints(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF151A23))
            .border(1.dp, Color(0xFF26303F), RoundedCornerShape(50))
    ) {
        val itemWidth = maxWidth / entries.size
        val indicatorOffset by animateDpAsState(
            targetValue = itemWidth * destination.ordinal,
            label = "pillIndicator"
        )
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(itemWidth)
                .height(68.dp)
                .padding(6.dp)
                .clip(RoundedCornerShape(50))
                .background(accentColor(accent).copy(alpha = 0.22f))
        )
        Row(modifier = Modifier.fillMaxSize()) {
            entries.forEach { entry ->
                val active = entry == destination
                Column(
                    modifier = Modifier
                        .width(itemWidth)
                        .fillMaxSize()
                        .clickable { onSelect(entry) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (active) entry.filled else entry.outlined,
                        contentDescription = entry.label,
                        tint = if (active) accentColor(accent) else MutedText
                    )
                    Text(
                        entry.label,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = if (active) accentColor(accent) else MutedText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenColumn(content: @Composable () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { content() }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(name: String, prefs: Prefs, go: (Destination) -> Unit) {
    val services = remember { mutableStateListOf(*SampleData.services.toTypedArray()) }
    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfilePhoto(prefs.photoUri, 48.dp) {}
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("ARIAFORGE · ROOTLESS", color = MutedText, fontSize = 11.sp)
                    Text("Hello, $name", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kali ready", color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                    Text("proot environment active", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Storage 16 GB · 2.8 GB used", color = MutedText)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Installed", "18", "tools ready", Modifier.weight(1f))
                StatCard("Active sessions", "2", "of 3 sessions", Modifier.weight(1f))
                StatCard("Updates", "3", "waiting", Modifier.weight(1f))
            }
            SectionTitle("Services")
            Text(
                "Installed on this device, from the Store or carried in by another tool. Run them right here.",
                color = MutedText, fontSize = 13.sp
            )
            services.forEachIndexed { index, service ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${service.name}  :${service.port}", fontWeight = FontWeight.Bold)
                            Text(
                                "${if (service.running) "Running" else "Stopped"} · ${service.detail}",
                                color = MutedText, fontSize = 13.sp
                            )
                        }
                        Button(
                            onClick = {
                                services[index] = service.copy(running = !service.running)
                            },
                            shape = RoundedCornerShape(50)
                        ) { Text(if (service.running) "Stop" else "Start") }
                    }
                }
            }
            OutlinedButton(onClick = { go(Destination.Store) }, shape = RoundedCornerShape(50)) {
                Text("Install tools")
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StatCard(label: String, value: String, sub: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(118.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                label,
                color = MutedText,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.basicMarquee()
            )
            Text(value, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = MutedText, fontSize = 12.sp, maxLines = 1)
        }
    }
}

@Composable
fun StoreScreen() {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    val tools = SampleData.tools.filter {
        (category == "All" || it.category == category) &&
            (query.isBlank() || it.name.contains(query, ignoreCase = true))
    }
    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle("Store")
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Kali tools or apt packages") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All") + SampleData.categories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }
            tools.forEach { tool ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                                .background(CardSurfaceHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                tool.name.take(2).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tool.name, fontWeight = FontWeight.Bold)
                            Text(tool.description, color = MutedText, fontSize = 13.sp)
                            Text("${tool.category} · ${tool.note}", color = MutedText, fontSize = 12.sp)
                        }
                        Button(onClick = {}, shape = RoundedCornerShape(50)) {
                            Text(if (tool.installed) "Open" else "Install")
                        }
                    }
                }
            }
            Text(
                "Sample catalog for stage 1. The full Kali catalog syncs in a later stage. " +
                    "Compatibility notes are information only and never block installation.",
                color = MutedText, fontSize = 12.sp
            )
        }
    }
}

@Composable
fun SessionsScreen(name: String) {
    val context = LocalContext.current
    var ctrl by remember { mutableStateOf(false) }
    var alt by remember { mutableStateOf(false) }
    val session = remember {
        val client = object : TerminalSessionClient {
            override fun onTextChanged(changedSession: TerminalSession) {}
            override fun onTitleChanged(changedSession: TerminalSession) {}
            override fun onSessionFinished(finishedSession: TerminalSession) {}
            override fun onCopyTextToClipboard(session: TerminalSession, text: String) {}
            override fun onPasteTextFromClipboard(session: TerminalSession?) {}
            override fun onBell(session: TerminalSession) {}
            override fun onColorsChanged(session: TerminalSession) {}
            override fun onTerminalCursorStateChange(state: Boolean) {}
            override fun setTerminalShellPid(session: TerminalSession, pid: Int) {}
            override fun getTerminalCursorStyle(): Int? = null
            override fun logError(tag: String, message: String) {}
            override fun logWarn(tag: String, message: String) {}
            override fun logInfo(tag: String, message: String) {}
            override fun logDebug(tag: String, message: String) {}
            override fun logVerbose(tag: String, message: String) {}
            override fun logStackTraceWithMessage(tag: String, message: String, e: Exception) {}
            override fun logStackTrace(tag: String, e: Exception) {}
            override fun hasLogLevelDebug(): Boolean = false
        }
        // Stage 2 embeds the real upstream TerminalView. The shell is the
        // Android system shell until the Kali rootfs wizard lands; the
        // upstream bootstrap binaries hardcode the com.termux prefix, so a
        // custom-prefix bootstrap is required before apt can run here.
        TerminalSession(
            "/system/bin/sh",
            context.filesDir.absolutePath,
            arrayOf("sh"),
            arrayOf(
                "HOME=" + context.filesDir.absolutePath,
                "TERM=xterm-256color",
                "PATH=/system/bin:/system/xbin"
            ),
            2000,
            client
        )
    }
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)
            .padding(bottom = 96.dp)
    ) {
        SectionTitle("Sessions")
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Main", "Installer", "Recon")) { tab ->
                FilterChip(selected = tab == "Main", onClick = {}, label = { Text(tab) })
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF05070B)),
            shape = RoundedCornerShape(20.dp)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                factory = { ctx ->
                    TerminalView(ctx, null).apply {
                        setTextSize(36)
                        setTerminalViewClient(object : TerminalViewClient {
                            override fun onScale(scale: Float): Float = scale
                            override fun onSingleTapUp(e: MotionEvent) { requestFocus() }
                            override fun shouldBackButtonBeMappedToEscape(): Boolean = false
                            override fun shouldEnforceCharBasedInput(): Boolean = false
                            override fun shouldUseCtrlSpaceWorkaround(): Boolean = false
                            override fun isTerminalViewSelected(): Boolean = true
                            override fun copyModeChanged(copyMode: Boolean) {}
                            override fun onKeyDown(keyCode: Int, e: KeyEvent, s: TerminalSession): Boolean = false
                            override fun onKeyUp(keyCode: Int, e: KeyEvent): Boolean = false
                            override fun onLongPress(event: MotionEvent): Boolean = false
                            override fun readControlKey(): Boolean = ctrl
                            override fun readAltKey(): Boolean = alt
                            override fun readShiftKey(): Boolean = false
                            override fun readFnKey(): Boolean = false
                            override fun onCodePoint(codePoint: Int, ctrlDown: Boolean, s: TerminalSession): Boolean = false
                            override fun onEmulatorSet() {}
                            override fun logError(tag: String, message: String) {}
                            override fun logWarn(tag: String, message: String) {}
                            override fun logInfo(tag: String, message: String) {}
                            override fun logDebug(tag: String, message: String) {}
                            override fun logVerbose(tag: String, message: String) {}
                            override fun logStackTraceWithMessage(tag: String, message: String, e: Exception) {}
                            override fun logStackTrace(tag: String, e: Exception) {}
                            override fun hasLogLevelDebug(): Boolean = false
                        })
                        attachSession(session)
                        isFocusable = true
                        isFocusableInTouchMode = true
                    }
                }
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                OutlinedButton(onClick = { session.write("\u001B") }, shape = RoundedCornerShape(12.dp)) { Text("ESC") }
            }
            item {
                OutlinedButton(onClick = { session.write("\t") }, shape = RoundedCornerShape(12.dp)) { Text("TAB") }
            }
            item {
                FilterChip(selected = ctrl, onClick = { ctrl = !ctrl }, label = { Text("CTRL") })
            }
            item {
                FilterChip(selected = alt, onClick = { alt = !alt }, label = { Text("ALT") })
            }
            items(listOf("\u001B[D" to "←", "\u001B[A" to "↑", "\u001B[B" to "↓", "\u001B[C" to "→")) { (seq, label) ->
                OutlinedButton(onClick = { session.write(seq) }, shape = RoundedCornerShape(12.dp)) { Text(label) }
            }
        }
        Text(
            "Real Termux terminal view. Kali rootfs wizard lands next; " +
                "the upstream bootstrap needs a custom-prefix rebuild for " +
                "com.serenade.ariaforge before apt can run.",
            color = MutedText, fontSize = 12.sp
        )
    }
}

@Composable
fun FilesScreen() {
    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle("Files")
            Text(
                "Automatic folders per tool. Saved output and session logs land here.",
                color = MutedText, fontSize = 13.sp
            )
            SampleData.folders.forEach { folder ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Folder,
                            contentDescription = folder.tool,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(folder.tool, fontWeight = FontWeight.Bold)
                            Text(
                                "${folder.files} files · ${folder.size} · ${folder.lastUsed}",
                                color = MutedText, fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: Prefs,
    accent: AccentChoice,
    onAccent: (AccentChoice) -> Unit,
    onProfileSaved: () -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf(prefs.username) }
    var photoUri by remember { mutableStateOf(prefs.photoUri) }
    var glass by remember { mutableStateOf(prefs.glass) }
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            photoUri = uri.toString()
        }
    }

    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionTitle("Settings")
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!editing) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text(
                                "Edit",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    draftName = prefs.username
                                    editing = true
                                }
                            )
                        }
                        ProfilePhoto(photoUri, 88.dp) {}
                        Text(prefs.displayName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    } else {
                        ProfilePhoto(photoUri, 88.dp) {
                            picker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                        Text("Tap photo to change", color = MutedText, fontSize = 13.sp)
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            label = { Text("Username") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                prefs.username = draftName.trim()
                                prefs.photoUri = photoUri
                                editing = false
                                onProfileSaved()
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Save") }
                    }
                }
            }

            SectionTitle("Appearance")
            Text("Accent", color = MutedText, fontSize = 13.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AccentChoice.entries) { choice ->
                    FilterChip(
                        selected = accent == choice,
                        onClick = { onAccent(choice) },
                        label = { Text(choice.name) }
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Glassmorphism", fontWeight = FontWeight.Bold)
                    Text("Off by default", color = MutedText, fontSize = 13.sp)
                }
                Switch(
                    checked = glass,
                    onCheckedChange = {
                        glass = it
                        prefs.glass = it
                    }
                )
            }

            SectionTitle("About")
            Text("AriaForge · Kali tools for Android", fontWeight = FontWeight.Bold)
            Text(
                "Version 0.1.0. Forked from Termux, GPLv3. Universal app: every tool in the " +
                    "Kali catalog stays available, with compatibility shown as information only.",
                color = MutedText, fontSize = 13.sp
            )
        }
    }
}
