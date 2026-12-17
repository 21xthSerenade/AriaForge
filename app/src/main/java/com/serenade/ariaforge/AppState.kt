package com.serenade.ariaforge

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat

/** Central UI state. Sample catalog data, real interactions, persisted locally. */
class AppState(val prefs: Prefs, private val context: Context) {
    var lang by mutableStateOf(
        runCatching { Lang.valueOf(prefs.str("lang", "EN")) }.getOrDefault(Lang.EN)
    )
    var accent by mutableStateOf(prefs.accent)
    var destination by mutableStateOf(Destination.Home)
    var storeTab by mutableStateOf(prefs.str("store_tab", "Explore"))
    var snack by mutableStateOf<String?>(null)
    var detailTool by mutableStateOf<Tool?>(null)
    var rootGranted by mutableStateOf(prefs.bool("root_granted"))
    var setupDone by mutableStateOf(prefs.bool("setup_done"))
    var fullscreen by mutableStateOf(false)
    var pillVisible by mutableStateOf(true)

    val installed = mutableStateListOf<String>().apply {
        val saved = prefs.str("installed")
        if (saved.isBlank()) addAll(Catalog.tools.filter { it.installed }.map { it.pkg })
        else addAll(saved.split(",").filter { it.isNotBlank() })
    }
    val queue = mutableStateListOf<QueueItem>()
    val services = mutableStateListOf<ServiceState>().apply {
        Catalog.services.forEach { s ->
            add(
                ServiceState(
                    s, running = prefs.bool("svc_run_" + s.name, s.name == "OpenSSH"),
                    startOnLaunch = prefs.bool("svc_launch_" + s.name),
                    log = listOf("${s.name} service log", "port ${s.port}", "ready")
                )
            )
        }
    }
    val sessions = mutableStateListOf<SessionState>().apply {
        val saved = prefs.str("session_names")
        val names = if (saved.isBlank()) listOf("Main", "Installer", "Recon")
        else saved.split("|").filter { it.isNotBlank() }
        names.forEach { add(SessionState(it)) }
    }
    var activeSession by mutableStateOf(
        prefs.int("active_session", 0).coerceIn(0, (sessions.size - 1).coerceAtLeast(0))
    )
    val files = mutableStateListOf<FileItem>().apply {
        val deleted = prefs.str("deleted_files").split("|").toSet()
        val renamed = prefs.str("renamed_files").split("|").mapNotNull {
            val p = it.split("="); if (p.size == 2) p[0] to p[1] else null
        }.toMap()
        Catalog.files.filter { (it.folder + "/" + it.name) !in deleted }.forEach { f ->
            add(f.copy(name = renamed[f.folder + "/" + f.name] ?: f.name))
        }
    }

    fun t(key: String): String = tr(lang, key)
    fun isInstalled(tool: Tool) = tool.pkg in installed

    fun persistInstalled() = prefs.setStr("installed", installed.joinToString(","))
    fun persistSessions() {
        prefs.setStr("session_names", sessions.joinToString("|") { it.name })
        prefs.setInt("active_session", activeSession)
    }

    fun enqueue(tool: Tool, action: String) {
        if (queue.any { it.pkg == tool.pkg && it.status in listOf("Queued", "Downloading", "Installing") }) {
            snack = t("already_queued"); return
        }
        queue.add(QueueItem(tool.name, tool.pkg, action, "Queued", 0))
        snack = t("install_queued") + ": " + tool.name
    }

    fun finishQueueItem(item: QueueItem) {
        val i = queue.indexOf(item); if (i < 0) return
        queue[i] = item.copy(status = "Done", progress = 100)
        when (item.action) {
            "Install", "Update" -> if (item.pkg !in installed) installed.add(item.pkg)
            "Uninstall" -> installed.remove(item.pkg)
        }
        persistInstalled()
        snack = t("install_finished") + ": " + item.tool
        if (prefs.bool("notif_install", true)) notify(t("install_finished"), item.tool)
        // Automatic per-tool Files folder with an Installer log entry.
        files.add(
            0, FileItem(
                "Installer", item.pkg + "-" + item.action.lowercase() + ".log",
                4, t("today"), "apt " + item.action.lowercase() + " " + item.pkg + "\nDone."
            )
        )
    }

    fun notify(title: String, body: String) {
        runCatching {
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel("ariaforge", "AriaForge", NotificationManager.IMPORTANCE_DEFAULT)
            )
            val n = NotificationCompat.Builder(context, "ariaforge")
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(title).setContentText(body).setAutoCancel(true).build()
            nm.notify((System.currentTimeMillis() % 100000).toInt(), n)
        }
    }
}

data class ServiceState(
    val service: ServiceItem, val running: Boolean,
    val startOnLaunch: Boolean, val log: List<String>
)

class SessionState(var name: String) {
    var command by mutableStateOf<String?>(null)
}
