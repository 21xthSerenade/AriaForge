package com.serenade.ariaforge

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.serenade.ariaforge.ui.AriaForgeTheme
import com.serenade.ariaforge.ui.CardSurface
import com.serenade.ariaforge.ui.CardSurfaceHigh
import com.serenade.ariaforge.ui.MutedText
import com.serenade.ariaforge.ui.accentColor
import com.termux.R
import com.termux.terminal.TerminalSession
import com.termux.terminal.TerminalSessionClient
import com.termux.view.TerminalView
import com.termux.view.TerminalViewClient
import java.io.File

// Visual tokens mirror the Ruang mockup: compact 11-14sp text, 18dp cards,
// #0b0d12 surfaces on AMOLED black, 1dp #1e2330 borders.
val BorderColor = Color(0xFF1E2330)
val FaintText = Color(0xFF667085)
val OkGreen = Color(0xFF34D399)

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

@Composable
fun CompactButton(text: String, filled: Boolean = true, onClick: () -> Unit) {
    if (filled) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            modifier = Modifier.height(36.dp)
        ) { Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            modifier = Modifier.height(36.dp)
        ) { Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
fun CompactChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) Color(0xFF2A3040) else Color.Transparent)
            .border(1.dp, if (selected) Color(0xFF3A4358) else BorderColor, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color(0xFFF3F5F8) else MutedText, maxLines = 1
        )
    }
}

@Composable
fun CardBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth().border(1.dp, BorderColor, RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(18.dp)
    ) { content() }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun ScreenColumn(content: @Composable () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) { item { content() } }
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
        modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(28.dp))
        AnimatedVisibility(
            visible = !imeVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.app_icon),
                    contentDescription = "AriaForge icon",
                    modifier = Modifier.size(104.dp).clip(RoundedCornerShape(24.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text("AriaForge", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Kali tools for Android", color = MutedText, fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))
            }
        }
        Text(
            "Welcome", fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(14.dp))
        ProfilePhoto(photoUri, 84.dp) {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        Spacer(Modifier.height(6.dp))
        Text("Add profile photo", color = MutedText, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            placeholder = { Text("Username", fontSize = 14.sp, color = FaintText) },
            singleLine = true,
            textStyle = TextStyle(fontSize = 14.sp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = BorderColor, focusedBorderColor = Color(0xFF3A4358)
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        )
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = { prefs.username = ""; onDone() },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                modifier = Modifier.height(44.dp)
            ) { Text("Skip", fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
            Button(
                onClick = { prefs.username = username.trim(); onDone() },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                modifier = Modifier.height(44.dp)
            ) { Text("Next", fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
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
        modifier = Modifier.size(size).clip(CircleShape).background(CardSurfaceHigh)
            .border(1.dp, BorderColor, CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(bitmap.asImageBitmap(), "Profile photo", Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop)
        } else {
            Image(painterResource(R.drawable.app_icon), "Default profile photo",
                Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Composable
fun MainShell(prefs: Prefs, accent: AccentChoice, onAccent: (AccentChoice) -> Unit) {
    var destination by remember { mutableStateOf(Destination.Home) }
    var name by remember { mutableStateOf(prefs.displayName) }
    var pillVisible by remember { mutableStateOf(true) }
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(targetState = destination, label = "destination") { dest ->
            when (dest) {
                Destination.Home -> HomeScreen(name, prefs) { destination = it }
                Destination.Store -> StoreScreen(prefs)
                Destination.Sessions -> SessionsScreen(prefs) { pillVisible = !pillVisible }
                Destination.Files -> FilesScreen()
                Destination.Settings -> SettingsScreen(prefs, accent, onAccent) {
                    name = prefs.displayName
                }
            }
        }
        // Pill auto-hides in the terminal; the Sessions header toggles it back.
        if (destination != Destination.Sessions || pillVisible) {
            FloatingPillNav(destination, accent, Modifier.align(Alignment.BottomCenter)) {
                destination = it
                pillVisible = true
            }
        }
    }
}

/** LilyBloom-style floating pill: solid pill, transparent behind it, sliding indicator. */
@Composable
fun FloatingPillNav(
    destination: Destination, accent: AccentChoice,
    modifier: Modifier = Modifier, onSelect: (Destination) -> Unit
) {
    val entries = Destination.entries
    BoxWithConstraints(
        modifier = modifier.navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .fillMaxWidth().height(60.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF14171F))
            .border(1.dp, BorderColor, RoundedCornerShape(50))
    ) {
        val itemWidth = maxWidth / entries.size
        val indicatorOffset by animateDpAsState(itemWidth * destination.ordinal, label = "pill")
        Box(
            Modifier.offset(x = indicatorOffset).width(itemWidth).height(60.dp)
                .padding(horizontal = 4.dp, vertical = 5.dp)
                .clip(RoundedCornerShape(50))
                .background(accentColor(accent).copy(alpha = 0.20f))
        )
        Row(Modifier.fillMaxSize()) {
            entries.forEach { entry ->
                val active = entry == destination
                Column(
                    Modifier.width(itemWidth).fillMaxSize().clickable { onSelect(entry) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        if (active) entry.filled else entry.outlined, entry.label,
                        tint = if (active) accentColor(accent) else MutedText,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        entry.label, fontSize = 10.5.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) accentColor(accent) else MutedText, maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(name: String, prefs: Prefs, go: (Destination) -> Unit) {
    val services = remember { mutableStateListOf(*SampleData.services.toTypedArray()) }
    val root = prefs.bool("root_granted")
    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfilePhoto(prefs.photoUri, 40.dp) {}
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        if (root) "ARIAFORGE · ROOT" else "ARIAFORGE · ROOTLESS",
                        color = FaintText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text("Hello, $name", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            CardBox {
                Column(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        if (root) "Root environment active" else "Kali ready",
                        color = OkGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (root) "Full Kali environment" else "proot environment active",
                        fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text("Storage 16 GB · 2.8 GB used", color = MutedText, fontSize = 12.5.sp)
                }
            }
            if (root) {
                CardBox {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Root capabilities", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Wi-Fi monitor mode · packet injection · raw network scans · USB & Bluetooth",
                            color = MutedText, fontSize = 12.sp
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Installed", "18", "tools ready", Modifier.weight(1f))
                StatCard("Active sessions", "2", "of 3 sessions", Modifier.weight(1f))
                StatCard("Updates", "3", "waiting", Modifier.weight(1f))
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactChip("Install tools", false) { go(Destination.Store) }
                CompactChip("Updates", false) { go(Destination.Store) }
                CompactChip("Terminal", false) { go(Destination.Sessions) }
                CompactChip("Queue", false) { go(Destination.Store) }
            }
            SectionTitle("Services")
            Text(
                "Installed on this device, from the Store or carried in by another tool. Run them right here.",
                color = MutedText, fontSize = 12.5.sp
            )
            services.forEachIndexed { index, service ->
                CardBox {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row {
                                Text(service.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("  :${service.port}", color = FaintText, fontSize = 12.5.sp)
                            }
                            Text(
                                "${if (service.running) "Running" else "Stopped"} · ${service.detail}",
                                color = MutedText, fontSize = 12.sp, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        CompactButton(if (service.running) "Stop" else "Start") {
                            services[index] = service.copy(running = !service.running)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StatCard(label: String, value: String, sub: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(88.dp).border(1.dp, BorderColor, RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                label, color = MutedText, fontSize = 11.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.basicMarquee()
            )
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text(sub, color = MutedText, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
fun ToolRow(tool: SampleTool, root: Boolean, action: String) {
    CardBox {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(CardSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tool.name.take(2).uppercase(), fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(tool.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(
                    tool.description, color = MutedText, fontSize = 12.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${tool.category} · ${if (root && tool.note != "Rootless") "Full with root" else tool.note}",
                    color = FaintText, fontSize = 11.sp, maxLines = 1
                )
            }
            Spacer(Modifier.width(10.dp))
            CompactButton(action) {}
        }
    }
}

@Composable
fun StoreScreen(prefs: Prefs) {
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Explore") }
    var category by remember { mutableStateOf("All") }
    val root = prefs.bool("root_granted")
    val tabs = listOf("Explore", "Categories", "Installed", "Updates", "Queue")
    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Store")
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { t -> CompactChip(t, tab == t) { tab = t } }
            }
            when (tab) {
                "Explore" -> {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        placeholder = {
                            Text("Search Kali tools or apt packages", fontSize = 13.sp, color = FaintText)
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, "Search", Modifier.size(20.dp), tint = MutedText)
                        },
                        singleLine = true, textStyle = TextStyle(fontSize = 13.5.sp),
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = BorderColor,
                            focusedBorderColor = Color(0xFF3A4358)
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    )
                    // Scroll position is kept when a right-side chip is selected.
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (listOf("All") + SampleData.categories).forEach { cat ->
                            CompactChip(cat, category == cat) { category = cat }
                        }
                    }
                    SampleData.tools.filter {
                        (category == "All" || it.category == category) &&
                            (query.isBlank() || it.name.contains(query, ignoreCase = true))
                    }.forEach { tool ->
                        ToolRow(tool, root, if (tool.installed) "Open" else "Install")
                    }
                }
                "Categories" -> {
                    SampleData.categories.forEach { cat ->
                        CardBox {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(cat, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${SampleData.tools.count { it.category == cat }} tools in sample catalog",
                                        color = MutedText, fontSize = 12.sp
                                    )
                                }
                                CompactButton("Install all", filled = false) {}
                            }
                        }
                    }
                }
                "Installed" -> {
                    SampleData.tools.filter { it.installed }.forEach { ToolRow(it, root, "Open") }
                }
                "Updates" -> {
                    SampleData.tools.filter { it.installed }.forEach { ToolRow(it, root, "Update") }
                    CompactButton("Update all") {}
                }
                else -> {
                    listOf(
                        "Hydra" to "Queued", "Nuclei" to "Downloading",
                        "Subfinder" to "Installing", "John the Ripper" to "Done"
                    ).forEach { (name, status) ->
                        CardBox {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(status, color = MutedText, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            Text(
                "Sample catalog for now. The full Kali catalog syncs in a later stage. " +
                    "Compatibility notes are information only and never block installation.",
                color = FaintText, fontSize = 11.5.sp
            )
        }
    }
}

@Composable
fun SessionsScreen(prefs: Prefs, onTogglePill: () -> Unit) {
    val context = LocalContext.current
    var ctrl by remember { mutableStateOf(false) }
    var alt by remember { mutableStateOf(false) }
    var prompt by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Main") }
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
            override fun hasLogLevelVerbose(): Boolean = false
        }
        TerminalSession(
            "/system/bin/sh", context.filesDir.absolutePath, arrayOf("sh"),
            arrayOf(
                "HOME=" + context.filesDir.absolutePath,
                "TERM=xterm-256color", "PATH=/system/bin:/system/xbin"
            ),
            2000, client
        )
    }
    fun sendPrompt() {
        if (prompt.isNotBlank()) {
            session.write(prompt + "\n")
            prompt = ""
        }
    }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().imePadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .navigationBarsPadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Sessions")
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Outlined.Menu, "Toggle navigation",
                tint = MutedText, modifier = Modifier.size(22.dp).clickable { onTogglePill() }
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Main", "Installer", "Recon").forEach { t ->
                CompactChip(t, tab == t) { tab = t }
            }
        }
        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF030406)),
            shape = RoundedCornerShape(16.dp)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize().padding(6.dp),
                factory = { ctx ->
                    TerminalView(ctx, null).apply {
                        setTextSize(30)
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
                        })
                        attachSession(session)
                        isFocusable = true
                        isFocusableInTouchMode = true
                    }
                }
            )
        }
        Spacer(Modifier.height(8.dp))
        // Extra keys: direct send, no popup. CTRL/ALT lock as toggles.
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CompactChip("ESC", false) { session.write("\u001B") }
            CompactChip("TAB", false) { session.write("\t") }
            CompactChip("CTRL", ctrl) { ctrl = !ctrl }
            CompactChip("ALT", alt) { alt = !alt }
            listOf("\u001B[D" to "←", "\u001B[A" to "↑", "\u001B[B" to "↓", "\u001B[C" to "→")
                .forEach { (seq, label) -> CompactChip(label, false) { session.write(seq) } }
        }
        Spacer(Modifier.height(8.dp))
        // Prompt dock from the mockup, balanced size: 44dp field, 72x40 Send.
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = prompt, onValueChange = { prompt = it },
                placeholder = {
                    Text(
                        "${prefs.displayName.lowercase()}@ariaforge:~$",
                        fontSize = 13.sp, color = FaintText, fontFamily = FontFamily.Monospace
                    )
                },
                singleLine = true,
                textStyle = TextStyle(fontSize = 14.sp, fontFamily = FontFamily.Monospace),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = BorderColor, focusedBorderColor = Color(0xFF3A4358)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendPrompt() }),
                modifier = Modifier.weight(1f).height(48.dp)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { sendPrompt() },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.width(72.dp).height(44.dp)
            ) { Text("Send", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
fun FilesScreen() {
    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle("Files")
            Text(
                "Automatic folders per tool. Saved output and session logs land here.",
                color = MutedText, fontSize = 12.5.sp
            )
            SampleData.folders.forEach { folder ->
                CardBox {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Folder, folder.tool,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(folder.tool, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${folder.files} files · ${folder.size} · ${folder.lastUsed}",
                                color = MutedText, fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (sub.isNotBlank()) Text(sub, color = MutedText, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun SettingsScreen(
    prefs: Prefs, accent: AccentChoice,
    onAccent: (AccentChoice) -> Unit, onProfileSaved: () -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf(prefs.username) }
    var photoUri by remember { mutableStateOf(prefs.photoUri) }
    var glass by remember { mutableStateOf(prefs.glass) }
    var fontSize by remember { mutableStateOf(prefs.int("term_font", 12).toFloat()) }
    var termTheme by remember { mutableStateOf(prefs.str("term_theme", "AriaForge")) }
    var language by remember { mutableStateOf(prefs.str("language", "English")) }
    var rootGranted by remember { mutableStateOf(prefs.bool("root_granted")) }
    var rootNote by remember { mutableStateOf("") }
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
    val rootDetected = remember {
        listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/data/adb/magisk")
            .any { File(it).exists() }
    }

    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle("Settings")
            CardBox {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!editing) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text(
                                "Edit", color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable {
                                    draftName = prefs.username; editing = true
                                }
                            )
                        }
                        ProfilePhoto(photoUri, 76.dp) {}
                        Text(prefs.displayName, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        ProfilePhoto(photoUri, 76.dp) {
                            picker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                        Text("Tap photo to change", color = MutedText, fontSize = 12.sp)
                        OutlinedTextField(
                            value = draftName, onValueChange = { draftName = it },
                            placeholder = { Text("Username", fontSize = 14.sp, color = FaintText) },
                            singleLine = true, textStyle = TextStyle(fontSize = 14.sp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = BorderColor,
                                focusedBorderColor = Color(0xFF3A4358)
                            ),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        )
                        Button(
                            onClick = {
                                prefs.username = draftName.trim()
                                prefs.photoUri = photoUri
                                editing = false
                                onProfileSaved()
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) { Text("Save", fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }

            SectionTitle("Appearance")
            Text("Accent", color = MutedText, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentChoice.entries.forEach { choice ->
                    CompactChip(choice.name, accent == choice) { onAccent(choice) }
                }
            }
            SettingToggle("Glassmorphism", "Off by default", glass) {
                glass = it; prefs.glass = it
            }

            SectionTitle("Root access")
            Text(
                when {
                    rootGranted -> "Root granted. Full environment active."
                    rootDetected -> "Root detected. Permission not granted yet."
                    else -> "No root detected. Running Rootless via proot."
                },
                color = MutedText, fontSize = 12.5.sp
            )
            if (rootNote.isNotBlank()) Text(rootNote, color = FaintText, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!rootGranted) {
                    CompactButton("Request root access") {
                        rootNote = "Requesting..."
                        Thread {
                            val ok = runCatching {
                                val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
                                p.waitFor() == 0
                            }.getOrDefault(false)
                            rootGranted = ok
                            prefs.setBool("root_granted", ok)
                            rootNote = if (ok) "" else "Permission denied. Staying Rootless."
                        }.start()
                    }
                } else {
                    CompactButton("Revoke", filled = false) {
                        rootGranted = false
                        prefs.setBool("root_granted", false)
                    }
                }
            }

            SectionTitle("Terminal")
            Text("Font size ${fontSize.toInt()}", color = MutedText, fontSize = 12.sp)
            Slider(
                value = fontSize, onValueChange = {
                    fontSize = it; prefs.setInt("term_font", it.toInt())
                },
                valueRange = 9f..18f, steps = 8
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("AriaForge", "Kali Dark", "Dracula", "Solarized", "Matrix").forEach { t ->
                    CompactChip(t, termTheme == t) {
                        termTheme = t; prefs.setStr("term_theme", t)
                    }
                }
            }
            var blink by remember { mutableStateOf(prefs.bool("term_blink", true)) }
            SettingToggle("Blinking cursor", "", blink) {
                blink = it; prefs.setBool("term_blink", it)
            }
            var reopen by remember { mutableStateOf(prefs.bool("term_reopen", true)) }
            SettingToggle("Reopen last session", "", reopen) {
                reopen = it; prefs.setBool("term_reopen", it)
            }

            SectionTitle("Storage manager")
            Text("Kali rootfs 2.8 GB of 16 GB", color = MutedText, fontSize = 12.5.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactButton("Clean APT cache", filled = false) {}
                CompactButton("Clean old logs", filled = false) {}
            }

            SectionTitle("Backup & Restore")
            Text(
                "Export profile, installed tools list, and settings to one file.",
                color = MutedText, fontSize = 12.5.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactButton("Export backup", filled = false) {}
                CompactButton("Import backup", filled = false) {}
            }

            SectionTitle("Notifications")
            var nInstall by remember { mutableStateOf(prefs.bool("notif_install", true)) }
            SettingToggle("Install finished", "", nInstall) {
                nInstall = it; prefs.setBool("notif_install", it)
            }
            var nService by remember { mutableStateOf(prefs.bool("notif_service", true)) }
            SettingToggle("Service stopped by itself", "", nService) {
                nService = it; prefs.setBool("notif_service", it)
            }
            var nUpdate by remember { mutableStateOf(prefs.bool("notif_update", true)) }
            SettingToggle("Tool updates available", "", nUpdate) {
                nUpdate = it; prefs.setBool("notif_update", it)
            }

            SectionTitle("Language")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("English", "Indonesia", "日本語").forEach { lang ->
                    CompactChip(lang, language == lang) {
                        language = lang; prefs.setStr("language", lang)
                    }
                }
            }

            SectionTitle("Accessibility")
            var reduceMotion by remember { mutableStateOf(prefs.bool("a11y_motion")) }
            SettingToggle("Reduce animation", "", reduceMotion) {
                reduceMotion = it; prefs.setBool("a11y_motion", it)
            }
            var vibration by remember { mutableStateOf(prefs.bool("a11y_vibrate", true)) }
            SettingToggle("Button vibration", "", vibration) {
                vibration = it; prefs.setBool("a11y_vibrate", it)
            }
            var largerText by remember { mutableStateOf(prefs.bool("a11y_text")) }
            SettingToggle("Larger text", "", largerText) {
                largerText = it; prefs.setBool("a11y_text", it)
            }

            SectionTitle("About")
            Text(
                "AriaForge · Kali tools for Android",
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold
            )
            Text(
                "Version 0.1.0. Forked from Termux, GPLv3. Universal app: every tool in the " +
                    "Kali catalog stays available, with compatibility shown as information only.",
                color = MutedText, fontSize = 12.5.sp
            )
        }
    }
}
