package com.serenade.ariaforge

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serenade.ariaforge.ui.MutedText
import org.json.JSONObject
import java.io.File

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
fun SettingsScreen(state: AppState, onProfileSaved: () -> Unit) {
    val context = LocalContext.current
    var editing by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf(state.prefs.username) }
    var photoUri by remember { mutableStateOf(state.prefs.photoUri) }
    var glass by remember { mutableStateOf(state.prefs.glass) }
    var fontSize by remember { mutableStateOf(state.prefs.int("term_font", 12).toFloat()) }
    var termTheme by remember { mutableStateOf(state.prefs.str("term_theme", "AriaForge")) }
    var rootNote by remember { mutableStateOf("") }
    var cleanConfirm by remember { mutableStateOf<String?>(null) }
    var aptCache by remember { mutableStateOf(state.prefs.int("apt_cache_mb", 412)) }
    var oldLogs by remember { mutableStateOf(state.prefs.int("old_logs_mb", 96)) }
    var keyOrder by remember { mutableStateOf(extraKeyOrder(state.prefs)) }
    var importSummary by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<JSONObject?>(null) }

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
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) runCatching {
            val json = JSONObject()
                .put("username", state.prefs.username)
                .put("photoUri", state.prefs.photoUri)
                .put("accent", state.accent.name)
                .put("language", state.lang.name)
                .put("installed", state.installed.joinToString(","))
                .put("termTheme", termTheme)
                .put("termFont", fontSize.toInt())
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(json.toString(2).toByteArray())
            }
            state.snack = state.t("backup_exported")
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) runCatching {
            val text = context.contentResolver.openInputStream(uri)
                ?.bufferedReader()?.readText() ?: ""
            val json = JSONObject(text)
            pendingImport = json
            importSummary = state.t("import_summary") + ": " +
                json.optString("username", "-") + ", " +
                json.optString("installed").split(",").count { it.isNotBlank() } +
                " " + state.t("tools")
        }.onFailure { state.snack = state.t("import_failed") }
    }
    val rootDetected = remember {
        listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/data/adb/magisk")
            .any { File(it).exists() }
    }

    ScreenColumn {
        SectionTitle(state.t("settings"))
        CardBox {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!editing) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Text(
                            state.t("edit"), color = MaterialTheme.colorScheme.primary,
                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                draftName = state.prefs.username; editing = true
                            }
                        )
                    }
                    ProfilePhoto(photoUri, 76.dp) {}
                    Text(state.prefs.displayName, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                } else {
                    ProfilePhoto(photoUri, 76.dp) {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    Text(state.t("tap_photo"), color = MutedText, fontSize = 12.sp)
                    OutlinedTextField(
                        value = draftName, onValueChange = { draftName = it },
                        placeholder = { Text(state.t("username"), fontSize = 14.sp, color = FaintText) },
                        singleLine = true, textStyle = TextStyle(fontSize = 14.sp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = BorderColor,
                            focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF3A4358)
                        ),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactButton(state.t("cancel"), filled = false) {
                            editing = false; photoUri = state.prefs.photoUri
                        }
                        CompactButton(state.t("save")) {
                            state.prefs.username = draftName.trim()
                            state.prefs.photoUri = photoUri
                            editing = false
                            state.snack = state.t("profile_saved")
                            onProfileSaved()
                        }
                    }
                }
            }
        }

        SectionTitle(state.t("appearance"))
        Text(state.t("accent"), color = MutedText, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentChoice.entries.forEach { choice ->
                CompactChip(choice.name, state.accent == choice) {
                    state.accent = choice; state.prefs.accent = choice
                }
            }
        }
        SettingToggle(state.t("glass"), state.t("glass_sub"), glass) {
            glass = it; state.prefs.glass = it
        }

        SectionTitle(state.t("root_access"))
        Text(
            state.t(
                when {
                    state.rootGranted -> "root_granted"
                    rootDetected -> "root_detected"
                    else -> "root_none"
                }
            ), color = MutedText, fontSize = 12.5.sp
        )
        if (rootNote.isNotBlank()) Text(rootNote, color = FaintText, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!state.rootGranted) CompactButton(state.t("request_root")) {
                rootNote = state.t("requesting")
                Thread {
                    val ok = runCatching {
                        Runtime.getRuntime().exec(arrayOf("su", "-c", "id")).waitFor() == 0
                    }.getOrDefault(false)
                    state.rootGranted = ok
                    state.prefs.setBool("root_granted", ok)
                    rootNote = if (ok) "" else state.t("root_denied")
                }.start()
            } else CompactButton(state.t("revoke"), filled = false) {
                state.rootGranted = false
                state.prefs.setBool("root_granted", false)
            }
        }

        SectionTitle(state.t("terminal_settings"))
        Text(state.t("font_size") + " " + fontSize.toInt(), color = MutedText, fontSize = 12.sp)
        Slider(
            value = fontSize,
            onValueChange = { fontSize = it; state.prefs.setInt("term_font", it.toInt()) },
            valueRange = 9f..18f, steps = 8
        )
        Text(state.t("term_theme"), color = MutedText, fontSize = 12.sp)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            termThemes.keys.forEach { name ->
                CompactChip(name, termTheme == name) {
                    termTheme = name; state.prefs.setStr("term_theme", name)
                    state.snack = state.t("theme_applied") + ": " + name
                }
            }
        }
        var blink by remember { mutableStateOf(state.prefs.bool("term_blink", true)) }
        SettingToggle(state.t("blink_cursor"), "", blink) {
            blink = it; state.prefs.setBool("term_blink", it)
        }
        var reopen by remember { mutableStateOf(state.prefs.bool("term_reopen", true)) }
        SettingToggle(state.t("reopen_session"), "", reopen) {
            reopen = it; state.prefs.setBool("term_reopen", it)
        }
        Text(state.t("extra_key_order"), color = MutedText, fontSize = 12.sp)
        Text(state.t("extra_key_sub"), color = FaintText, fontSize = 11.5.sp)
        keyOrder.forEachIndexed { i, key ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(key, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f))
                CompactButton("↑", filled = false) {
                    if (i > 0) {
                        val list = keyOrder.toMutableList()
                        list[i] = list[i - 1].also { list[i - 1] = key }
                        keyOrder = list
                        state.prefs.setStr("extra_keys", list.joinToString(","))
                    }
                }
                Spacer(Modifier.width(6.dp))
                CompactButton("↓", filled = false) {
                    if (i < keyOrder.lastIndex) {
                        val list = keyOrder.toMutableList()
                        list[i] = list[i + 1].also { list[i + 1] = key }
                        keyOrder = list
                        state.prefs.setStr("extra_keys", list.joinToString(","))
                    }
                }
            }
        }
        var autoLog by remember { mutableStateOf(state.prefs.bool("auto_log", true)) }
        SettingToggle(state.t("auto_log_setting"), state.t("auto_log_sub"), autoLog) {
            autoLog = it; state.prefs.setBool("auto_log", it)
        }
        var logLimit by remember { mutableStateOf(state.prefs.int("log_limit_mb", 10).toFloat()) }
        Text(state.t("log_limit") + " " + logLimit.toInt() + " MB",
            color = MutedText, fontSize = 12.sp)
        Slider(
            value = logLimit,
            onValueChange = { logLimit = it; state.prefs.setInt("log_limit_mb", it.toInt()) },
            valueRange = 1f..50f, steps = 48
        )

        SectionTitle(state.t("storage_manager"))
        Text(state.t("storage") + " 16 GB · 2.8 GB " + state.t("used"),
            color = MutedText, fontSize = 12.5.sp)
        LinearProgressIndicator(
            progress = { 2.8f / 16f },
            modifier = Modifier.fillMaxWidth().height(5.dp)
                
        )
        Text(state.t("largest_tools"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Catalog.tools.filter { state.isInstalled(it) }.sortedByDescending { it.sizeMb }
            .take(3).forEach {
                Text(it.name + " · " + it.sizeMb + " MB", color = MutedText, fontSize = 12.5.sp)
            }
        Text(state.t("largest_folders"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        state.files.groupBy { it.folder }.entries
            .sortedByDescending { e -> e.value.sumOf { it.sizeKb } }.take(3).forEach { (f, items) ->
                Text(f + " · " + items.sumOf { it.sizeKb } + " KB",
                    color = MutedText, fontSize = 12.5.sp)
            }
        Text(
            "APT cache " + aptCache + " MB · " + state.t("old_logs") + " " + oldLogs + " MB",
            color = MutedText, fontSize = 12.5.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompactButton(state.t("clean_apt"), filled = false) { cleanConfirm = "apt" }
            CompactButton(state.t("clean_logs"), filled = false) { cleanConfirm = "logs" }
        }

        SectionTitle(state.t("backup"))
        Text(state.t("backup_sub"), color = MutedText, fontSize = 12.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompactButton(state.t("export_backup"), filled = false) {
                exportLauncher.launch("ariaforge-backup.json")
            }
            CompactButton(state.t("import_backup"), filled = false) {
                importLauncher.launch(arrayOf("application/json", "text/plain"))
            }
        }

        SectionTitle(state.t("notifications"))
        var nInstall by remember { mutableStateOf(state.prefs.bool("notif_install", true)) }
        SettingToggle(state.t("notif_install"), "", nInstall) {
            nInstall = it; state.prefs.setBool("notif_install", it)
        }
        var nService by remember { mutableStateOf(state.prefs.bool("notif_service", true)) }
        SettingToggle(state.t("notif_service"), "", nService) {
            nService = it; state.prefs.setBool("notif_service", it)
        }
        var nUpdate by remember { mutableStateOf(state.prefs.bool("notif_update", true)) }
        SettingToggle(state.t("notif_update"), "", nUpdate) {
            nUpdate = it; state.prefs.setBool("notif_update", it)
        }

        SectionTitle(state.t("language"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(Lang.EN to "English", Lang.ID to "Indonesia", Lang.JA to "日本語")
                .forEach { (lang, label) ->
                    CompactChip(label, state.lang == lang) {
                        state.lang = lang; state.prefs.setStr("lang", lang.name)
                    }
                }
        }

        SectionTitle(state.t("accessibility"))
        var reduceMotion by remember { mutableStateOf(state.prefs.bool("a11y_motion")) }
        SettingToggle(state.t("reduce_motion"), "", reduceMotion) {
            reduceMotion = it; state.prefs.setBool("a11y_motion", it)
        }
        var vibration by remember { mutableStateOf(state.prefs.bool("a11y_vibrate", true)) }
        SettingToggle(state.t("vibration"), "", vibration) {
            vibration = it; state.prefs.setBool("a11y_vibrate", it)
        }
        var largerText by remember { mutableStateOf(state.prefs.bool("a11y_text")) }
        SettingToggle(state.t("larger_text"), state.t("larger_text_sub"), largerText) {
            largerText = it; state.prefs.setBool("a11y_text", it)
            state.snack = state.t("restart_note")
        }

        SectionTitle(state.t("about"))
        Text("AriaForge · Kali tools for Android", fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold)
        Text(state.t("about_body"), color = MutedText, fontSize = 12.5.sp)
    }

    cleanConfirm?.let { kind ->
        ConfirmDialog(
            state.t(if (kind == "apt") "clean_apt" else "clean_logs") + "?",
            state.t("clean_body"), state.t("clean"), state.t("cancel"),
            onDismiss = { cleanConfirm = null }
        ) {
            if (kind == "apt") {
                aptCache = 0; state.prefs.setInt("apt_cache_mb", 0)
            } else {
                oldLogs = 0; state.prefs.setInt("old_logs_mb", 0)
            }
            state.snack = state.t("cleaned")
            cleanConfirm = null
        }
    }
    importSummary?.let { summary ->
        ConfirmDialog(
            state.t("import_backup"), summary, state.t("import_backup"), state.t("cancel"),
            onDismiss = { importSummary = null; pendingImport = null }
        ) {
            pendingImport?.let { json ->
                state.prefs.username = json.optString("username", state.prefs.username)
                state.prefs.photoUri = json.optString("photoUri", state.prefs.photoUri)
                runCatching {
                    state.accent = AccentChoice.valueOf(json.optString("accent", "Blue"))
                    state.prefs.accent = state.accent
                    state.lang = Lang.valueOf(json.optString("language", "EN"))
                    state.prefs.setStr("lang", state.lang.name)
                }
                val pkgs = json.optString("installed").split(",").filter { it.isNotBlank() }
                state.installed.clear(); state.installed.addAll(pkgs)
                state.persistInstalled()
                termTheme = json.optString("termTheme", termTheme)
                state.prefs.setStr("term_theme", termTheme)
                onProfileSaved()
                state.snack = state.t("backup_imported")
            }
            importSummary = null; pendingImport = null
        }
    }
}

