package com.serenade.ariaforge

import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.serenade.ariaforge.ui.MutedText
import com.termux.terminal.TerminalSession
import com.termux.terminal.TerminalSessionClient
import com.termux.view.TerminalView
import com.termux.view.TerminalViewClient

data class TermTheme(val bg: Color, val fg: Color, val cursor: Color, val dock: Color)

val termThemes = mapOf(
    "AriaForge" to TermTheme(Color(0xFF030406), Color(0xFFE6EBF2), Color(0xFF3B82F6), Color(0xFF0B0D12)),
    "Kali Dark" to TermTheme(Color(0xFF0D1117), Color(0xFFC9D1D9), Color(0xFF58A6FF), Color(0xFF161B22)),
    "Dracula" to TermTheme(Color(0xFF282A36), Color(0xFFF8F8F2), Color(0xFFFF79C6), Color(0xFF343746)),
    "Solarized" to TermTheme(Color(0xFF002B36), Color(0xFF839496), Color(0xFF2AA198), Color(0xFF073642)),
    "Matrix" to TermTheme(Color(0xFF000000), Color(0xFF00FF41), Color(0xFF00FF41), Color(0xFF031207))
)

fun extraKeyOrder(prefs: Prefs): List<String> {
    val saved = prefs.str("extra_keys")
    val all = listOf("ESC", "TAB", "CTRL", "ALT", "←", "↑", "↓", "→", "-", "/", "|")
    if (saved.isBlank()) return all
    val order = saved.split(",").filter { it in all }
    return order + all.filter { it !in order }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(state: AppState) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var ctrl by remember { mutableStateOf(false) }
    var alt by remember { mutableStateOf(false) }
    var prompt by remember { mutableStateOf("") }
    var renameOpen by remember { mutableStateOf(false) }
    var renameDraft by remember { mutableStateOf("") }
    var closeConfirm by remember { mutableStateOf(false) }
    val promptFocus = remember { FocusRequester() }
    val themeName = state.prefs.str("term_theme", "AriaForge")
    val theme = termThemes[themeName] ?: termThemes["AriaForge"]!!
    val fontSize = state.prefs.int("term_font", 12)

    // One real Termux session per tab, created lazily and kept alive.
    val realSessions = remember { mutableMapOf<Int, TerminalSession>() }
    fun realSession(index: Int): TerminalSession = realSessions.getOrPut(index) {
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
            override fun getTerminalCursorStyle(): Int? =
                if (state.prefs.bool("term_blink", true)) 0 else 2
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
                "HOME=" + context.filesDir.absolutePath, "TERM=xterm-256color",
                "PATH=/system/bin:/system/xbin",
                "USER=" + state.prefs.displayName.lowercase()
            ), 2000, client
        )
    }
    val active = state.activeSession.coerceIn(0, (state.sessions.size - 1).coerceAtLeast(0))
    val session = realSession(active)
    // Run a queued tool command when its session first opens.
    LaunchedEffect(active, state.sessions.getOrNull(active)?.command) {
        state.sessions.getOrNull(active)?.command?.let { cmd ->
            session.write(cmd); state.sessions[active].command = null
        }
    }
    fun sendPrompt() {
        if (prompt.isNotBlank()) { session.write(prompt + "\n"); prompt = "" }
    }
    fun sendKey(label: String) {
        when (label) {
            "ESC" -> session.write("\u001B")
            "TAB" -> session.write("\t")
            "CTRL" -> ctrl = !ctrl
            "ALT" -> alt = !alt
            "←" -> session.write("\u001B[D")
            "↑" -> session.write("\u001B[A")
            "↓" -> session.write("\u001B[B")
            "→" -> session.write("\u001B[C")
            else -> session.write(label)
        }
    }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().imePadding()
            .padding(horizontal = if (state.fullscreen) 0.dp else 16.dp, vertical = 10.dp)
            .navigationBarsPadding()
    ) {
        if (!state.fullscreen) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(state.t("sessions"))
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    state.sessions.add(SessionState("Session " + (state.sessions.size + 1)))
                    state.activeSession = state.sessions.lastIndex
                    state.persistSessions()
                }) { Icon(Icons.Outlined.Add, state.t("new_session"), tint = MutedText) }
                IconButton(onClick = {
                    renameDraft = state.sessions[active].name; renameOpen = true
                }) { Text("✎", color = MutedText, fontSize = 17.sp) }
                IconButton(onClick = { closeConfirm = true }) {
                    Icon(Icons.Outlined.Close, state.t("close_session"), tint = MutedText)
                }
                IconButton(onClick = {
                    state.fullscreen = true; state.pillVisible = false
                }) { Icon(Icons.Outlined.Fullscreen, state.t("fullscreen"), tint = MutedText) }
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.sessions.forEachIndexed { i, s ->
                    CompactChip(s.name, i == active) {
                        state.activeSession = i; state.persistSessions()
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Card(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(if (state.fullscreen) 0.dp else 16.dp)),
            colors = CardDefaults.cardColors(containerColor = theme.bg),
            shape = RoundedCornerShape(if (state.fullscreen) 0.dp else 16.dp)
        ) {
            Box(Modifier.fillMaxSize()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize().padding(6.dp),
                    factory = { ctx ->
                        TerminalView(ctx, null).apply {
                            setTerminalViewClient(object : TerminalViewClient {
                                override fun onScale(scale: Float): Float = scale
                                // Tap on empty terminal area toggles the pill only.
                                // It never opens the keyboard; only the prompt does.
                                override fun onSingleTapUp(e: MotionEvent) {
                                    if (state.fullscreen) state.fullscreen = false
                                    else state.pillVisible = !state.pillVisible
                                    focusManager.clearFocus()
                                }
                                override fun shouldBackButtonBeMappedToEscape() = false
                                override fun shouldEnforceCharBasedInput() = false
                                override fun shouldUseCtrlSpaceWorkaround() = false
                                override fun isTerminalViewSelected() = true
                                override fun copyModeChanged(copyMode: Boolean) {}
                                override fun onKeyDown(k: Int, e: KeyEvent, s: TerminalSession) = false
                                override fun onKeyUp(k: Int, e: KeyEvent) = false
                                override fun onLongPress(event: MotionEvent) = false
                                override fun readControlKey() = ctrl
                                override fun readAltKey() = alt
                                override fun readShiftKey() = false
                                override fun readFnKey() = false
                                override fun onCodePoint(c: Int, ctrlDown: Boolean, s: TerminalSession) = false
                                override fun onEmulatorSet() {}
                                override fun logError(tag: String, message: String) {}
                                override fun logWarn(tag: String, message: String) {}
                                override fun logInfo(tag: String, message: String) {}
                                override fun logDebug(tag: String, message: String) {}
                                override fun logVerbose(tag: String, message: String) {}
                                override fun logStackTraceWithMessage(tag: String, m: String, e: Exception) {}
                                override fun logStackTrace(tag: String, e: Exception) {}
                            })
                            isFocusable = false
                            isFocusableInTouchMode = false
                        }
                    },
                    update = { view ->
                        view.setTextSize(fontSize * 2 + 6)
                        view.setBackgroundColor(theme.bg.toArgb())
                        if (view.mTermSession != session) view.attachSession(session)
                        session.emulator?.let { emu ->
                            emu.mColors.mCurrentColors[256] = theme.fg.toArgb()
                            emu.mColors.mCurrentColors[257] = theme.bg.toArgb()
                            emu.mColors.mCurrentColors[258] = theme.cursor.toArgb()
                        }
                        view.invalidate()
                    }
                )
                if (state.fullscreen) IconButton(
                    onClick = { state.fullscreen = false; state.pillVisible = true },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Outlined.FullscreenExit, state.t("exit_fullscreen"),
                        tint = MutedText)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        // Suggestion chips, dismissible, above the dock.
        if (state.prefs.bool("show_suggestions", true) && !state.fullscreen) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("nmap -sV", "sqlmap --batch", "hydra -l admin", "ls -la", "apt update")
                    .forEach { cmd ->
                        CompactChip(cmd, false) { prompt = cmd }
                    }
                CompactChip("✕", false) { state.prefs.setBool("show_suggestions", false) }
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            extraKeyOrder(state.prefs).forEach { key ->
                CompactChip(key, (key == "CTRL" && ctrl) || (key == "ALT" && alt)) {
                    sendKey(key)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (state.sessions[active].name == "Installer") {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(theme.dock).padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    state.t("installer_footer"), color = MutedText, fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                CompactButton(state.t("queue"), filled = false) {
                    state.storeTab = "Queue"; state.destination = Destination.Store
                    state.pillVisible = true
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = prompt, onValueChange = { prompt = it },
                placeholder = {
                    Text(
                        state.prefs.displayName.lowercase() + "@ariaforge:~$",
                        fontSize = 13.sp, color = FaintText, fontFamily = FontFamily.Monospace
                    )
                },
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 14.sp, fontFamily = FontFamily.Monospace, color = theme.fg
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = BorderColor,
                    focusedBorderColor = theme.cursor,
                    unfocusedContainerColor = theme.dock,
                    focusedContainerColor = theme.dock
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendPrompt() }),
                modifier = Modifier.weight(1f).height(48.dp).focusRequester(promptFocus)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { sendPrompt() }, shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.width(72.dp).height(44.dp)
            ) { Text(state.t("send"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
        if (state.pillVisible && !state.fullscreen) Spacer(Modifier.height(76.dp))
    }

    if (renameOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { renameOpen = false }, sheetState = sheetState,
            containerColor = com.serenade.ariaforge.ui.CardSurfaceHigh
        ) {
            Column(
                Modifier.fillMaxWidth().imePadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(state.t("rename_session"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = renameDraft, onValueChange = { renameDraft = it },
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderColor,
                        focusedBorderColor = Color(0xFF3A4358)
                    ),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                )
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { renameOpen = false }, shape = RoundedCornerShape(50),
                        modifier = Modifier.height(44.dp)
                    ) { Text(state.t("cancel"), fontSize = 14.sp) }
                    Button(
                        onClick = {
                            if (renameDraft.isNotBlank()) {
                                state.sessions[active] =
                                    SessionState(renameDraft.trim()).also {
                                        it.command = state.sessions[active].command
                                    }
                                state.persistSessions()
                            }
                            renameOpen = false
                        },
                        shape = RoundedCornerShape(50), modifier = Modifier.height(44.dp)
                    ) { Text(state.t("save"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
    if (closeConfirm) ConfirmDialog(
        state.t("close_session") + "?", state.sessions[active].name,
        state.t("close"), state.t("cancel"),
        onDismiss = { closeConfirm = false }
    ) {
        closeConfirm = false
        if (state.sessions.size > 1) {
            realSessions.remove(active)?.finishIfRunning()
            state.sessions.removeAt(active)
            state.activeSession = 0
            state.persistSessions()
        } else state.snack = state.t("last_session")
    }
}
