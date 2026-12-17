package com.serenade.ariaforge

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serenade.ariaforge.ui.CardSurface
import com.serenade.ariaforge.ui.MutedText
import com.termux.R
import kotlinx.coroutines.delay

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp)
    ) { item { Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = content) } }
}

/** Welcome: icon + name hide with keyboard, Welcome title stays, form hugs keyboard. */
@Composable
fun WelcomeScreen(state: AppState, onDone: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var username by remember { mutableStateOf(state.prefs.username) }
    var photoUri by remember { mutableStateOf(state.prefs.photoUri) }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            photoUri = uri.toString(); state.prefs.photoUri = photoUri
        }
    }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().imePadding().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(28.dp))
        AnimatedVisibility(
            visible = !imeVisible,
            enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painterResource(R.drawable.app_icon), "AriaForge icon",
                    Modifier.size(104.dp).clip(RoundedCornerShape(24.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text("AriaForge", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Kali tools for Android", color = MutedText, fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))
            }
        }
        Text(
            state.t("welcome"), fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(14.dp))
        ProfilePhoto(photoUri, 84.dp) {
            picker.launch(
                androidx.activity.result.PickVisualMediaRequest(
                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(state.t("add_photo"), color = MutedText, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = username, onValueChange = { username = it },
            placeholder = { Text(state.t("username"), fontSize = 14.sp, color = FaintText) },
            singleLine = true, textStyle = TextStyle(fontSize = 14.sp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = BorderColor,
                focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF3A4358)
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        )
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = { state.prefs.username = ""; onDone() },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                modifier = Modifier.height(44.dp)
            ) { Text(state.t("skip"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
            Button(
                onClick = { state.prefs.username = username.trim(); onDone() },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                modifier = Modifier.height(44.dp)
            ) { Text(state.t("next"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

/** Kali install wizard: steps, progress, visible log, pause/resume, resumable state. */
@Composable
fun WizardScreen(state: AppState, onDone: () -> Unit) {
    var progress by remember { mutableStateOf(state.prefs.int("wizard_progress", 0)) }
    var paused by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(true) }
    val steps = listOf("wizard_step1", "wizard_step2", "wizard_step3", "wizard_step4", "wizard_step5")
    LaunchedEffect(paused) {
        while (!paused && progress < 100) {
            delay(90); progress += 1
            state.prefs.setInt("wizard_progress", progress)
        }
    }
    val stepIndex = (progress * steps.size / 101).coerceIn(0, steps.lastIndex)
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painterResource(R.drawable.app_icon), "AriaForge",
            Modifier.size(64.dp).clip(RoundedCornerShape(16.dp))
        )
        Text(state.t("wizard_title"), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(state.t("wizard_sub"), color = MutedText, fontSize = 13.sp)
        LinearProgressIndicator(
            progress = { progress / 100f }, modifier = Modifier.fillMaxWidth().height(6.dp)
                .clip(RoundedCornerShape(50))
        )
        Text("$progress% · " + state.t(steps[stepIndex]), fontSize = 13.sp, color = MutedText)
        steps.forEachIndexed { i, key ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when { progress >= (i + 1) * 20 -> "✓"; i == stepIndex -> "●"; else -> "○" },
                    color = if (i <= stepIndex) OkGreen else FaintText, fontSize = 13.sp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    state.t(key), fontSize = 13.sp,
                    color = if (i <= stepIndex) MaterialTheme.colorScheme.onBackground else MutedText
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompactChip(state.t("wizard_log"), showLog) { showLog = !showLog }
            if (progress < 100) CompactButton(
                state.t(if (paused) "resume" else "pause"), filled = false
            ) { paused = !paused }
        }
        if (showLog) CardBox(Modifier.weight(1f)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                listOf(
                    "$ proot-distro install kali",
                    "Downloading Kali rootfs (arm64)... $progress%",
                    "Extracting rootfs...",
                    "Configuring apt sources...",
                    "Creating user " + state.prefs.displayName.lowercase() + "..."
                ).take(stepIndex + 2).forEach {
                    Text(it, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, color = MutedText)
                }
            }
        } else Spacer(Modifier.weight(1f))
        Button(
            onClick = {
                state.prefs.setBool("setup_done", true); state.setupDone = true; onDone()
            },
            enabled = progress >= 100, shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(
                state.t(if (progress >= 100) "wizard_finish" else "wizard_wait"),
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StatCard(state: AppState, label: String, value: String, sub: String, modifier: Modifier) {
    Card(
        modifier = modifier.height(88.dp).border(1.dp, BorderColor, RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                label, color = MutedText, fontSize = 11.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (state.prefs.bool("a11y_motion")) Modifier else Modifier.basicMarquee()
            )
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(sub, color = MutedText, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
fun HomeScreen(state: AppState) {
    var notifOpen by remember { mutableStateOf(false) }
    var serviceDetail by remember { mutableStateOf<Int?>(null) }
    val updates = Catalog.tools.count { it.updated && state.isInstalled(it) }
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfilePhoto(state.prefs.photoUri, 40.dp) { state.destination = Destination.Settings }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (state.rootGranted) "ARIAFORGE · ROOT" else "ARIAFORGE · ROOTLESS",
                    color = FaintText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold
                )
                Text(
                    state.t("hello") + ", " + state.prefs.displayName,
                    fontSize = 19.sp, fontWeight = FontWeight.SemiBold, maxLines = 1
                )
            }
            Box {
                Icon(
                    Icons.Outlined.Notifications, state.t("notifications"),
                    tint = MutedText,
                    modifier = Modifier.size(24.dp).clickable { notifOpen = true }
                )
                if (updates > 0) Box(
                    Modifier.align(Alignment.TopEnd).size(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ErrRed)
                )
            }
        }
        CardBox {
            Column(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    state.t(if (state.rootGranted) "root_active" else "kali_ready"),
                    color = OkGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                )
                Text(
                    state.t(if (state.rootGranted) "full_env" else "proot_active"),
                    fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                )
                Text(
                    state.t("storage") + " 16 GB · 2.8 GB " + state.t("used"),
                    color = MutedText, fontSize = 12.5.sp
                )
                LinearProgressIndicator(
                    progress = { 2.8f / 16f },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50))
                )
            }
        }
        if (state.rootGranted) CardBox {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(state.t("root_caps"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(state.t("root_caps_sub"), color = MutedText, fontSize = 12.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(state, state.t("installed"), state.installed.size.toString(),
                state.t("tools_ready"), Modifier.weight(1f))
            StatCard(state, state.t("active_sessions"), state.sessions.size.toString(),
                state.t("of_sessions"), Modifier.weight(1f))
            StatCard(state, state.t("updates"), updates.toString(),
                state.t("waiting"), Modifier.weight(1f))
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactChip(state.t("install_tools"), false) {
                state.storeTab = "Explore"; state.destination = Destination.Store
            }
            CompactChip(state.t("updates"), false) {
                state.storeTab = "Updates"; state.destination = Destination.Store
            }
            CompactChip(state.t("terminal"), false) { state.destination = Destination.Sessions }
            CompactChip(state.t("queue"), false) {
                state.storeTab = "Queue"; state.destination = Destination.Store
            }
        }
        SectionTitle(state.t("categories"))
        Catalog.categories.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { cat ->
                    Card(
                        modifier = Modifier.weight(1f).height(72.dp)
                            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                            .clickable {
                                state.storeTab = "Categories"; state.destination = Destination.Store
                            },
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                cat.name.take(2).uppercase(), fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                cat.name, fontSize = 10.5.sp, color = MutedText, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        SectionTitle(state.t("active_sessions"))
        state.sessions.forEachIndexed { i, s ->
            CardBox(onClick = {
                state.activeSession = i; state.destination = Destination.Sessions
            }) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f))
                    StatusChip(state.t("running"), OkGreen)
                }
            }
        }
        SectionTitle(state.t("services"))
        Text(state.t("services_sub"), color = MutedText, fontSize = 12.5.sp)
        if (state.services.isEmpty()) CardBox {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(state.t("no_services"), color = MutedText, fontSize = 12.5.sp,
                    modifier = Modifier.weight(1f))
                CompactButton(state.t("install_tools")) {
                    state.storeTab = "Categories"; state.destination = Destination.Store
                }
            }
        }
        state.services.forEachIndexed { index, ss ->
            CardBox(onClick = { serviceDetail = index }) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Row {
                            Text(ss.service.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("  :${ss.service.port}", color = FaintText, fontSize = 12.5.sp)
                        }
                        Text(
                            (if (ss.running) state.t("running") else state.t("stopped")) +
                                " · " + ss.service.detail,
                            color = MutedText, fontSize = 12.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    CompactButton(state.t(if (ss.running) "stop" else "start")) {
                        toggleService(state, index)
                    }
                }
            }
        }
    }
    if (notifOpen) AlertDialog(
        onDismissRequest = { notifOpen = false },
        title = { Text(state.t("notifications"), fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("$updates " + state.t("updates_waiting"), fontSize = 13.sp)
                state.queue.filter { it.status == "Done" }.take(3).forEach {
                    Text(state.t("install_finished") + ": " + it.tool, fontSize = 13.sp)
                }
                if (updates == 0 && state.queue.none { it.status == "Done" })
                    Text(state.t("no_notifications"), color = MutedText, fontSize = 13.sp)
            }
        },
        confirmButton = { TextButton(onClick = { notifOpen = false }) { Text("OK") } },
        containerColor = com.serenade.ariaforge.ui.CardSurfaceHigh
    )
    serviceDetail?.let { index ->
        val ss = state.services[index]
        AlertDialog(
            onDismissRequest = { serviceDetail = null },
            title = { Text(ss.service.name + " :" + ss.service.port, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusChip(
                        state.t(if (ss.running) "running" else "stopped"),
                        if (ss.running) OkGreen else WarnAmber
                    )
                    Text(ss.service.detail, color = MutedText, fontSize = 12.5.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(state.t("start_on_launch"), fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Switch(checked = ss.startOnLaunch, onCheckedChange = { v ->
                            state.services[index] = ss.copy(startOnLaunch = v)
                            state.prefs.setBool("svc_launch_" + ss.service.name, v)
                        })
                    }
                    Text(state.t("service_log"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    ss.log.forEach {
                        Text(it, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = MutedText)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactButton(state.t(if (ss.running) "stop" else "start")) {
                            toggleService(state, index)
                        }
                        CompactButton(state.t("restart"), filled = false) {
                            state.services[index] = ss.copy(
                                running = true,
                                log = ss.log + "restarted at " + java.time.LocalTime.now().withNano(0).toString()
                            )
                            state.prefs.setBool("svc_run_" + ss.service.name, true)
                            state.snack = ss.service.name + " " + state.t("restarted")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { serviceDetail = null }) { Text("OK") } },
            containerColor = com.serenade.ariaforge.ui.CardSurfaceHigh
        )
    }
}

fun toggleService(state: AppState, index: Int) {
    val ss = state.services[index]
    val now = !ss.running
    state.services[index] = ss.copy(
        running = now,
        log = ss.log + (if (now) "started" else "stopped") + " " +
            java.time.LocalTime.now().withNano(0).toString()
    )
    state.prefs.setBool("svc_run_" + ss.service.name, now)
    if (!now && state.prefs.bool("notif_service", true))
        state.notify(state.t("service_stopped"), ss.service.name)
}
