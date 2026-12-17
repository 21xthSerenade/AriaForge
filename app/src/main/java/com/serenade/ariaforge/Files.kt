package com.serenade.ariaforge

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serenade.ariaforge.ui.CardSurfaceHigh
import com.serenade.ariaforge.ui.MutedText
import java.io.File

@Composable
fun FilesScreen(state: AppState) {
    val context = LocalContext.current
    var openFolder by remember { mutableStateOf<String?>(null) }
    var openFile by remember { mutableStateOf<FileItem?>(null) }
    var renameFile by remember { mutableStateOf<FileItem?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var deleteFile by remember { mutableStateOf<FileItem?>(null) }
    val folders = state.files.groupBy { it.folder }
    ScreenColumn {
        if (openFolder == null) {
            SectionTitle(state.t("files"))
            Text(state.t("files_sub"), color = MutedText, fontSize = 12.5.sp)
            if (folders.isEmpty()) Text(state.t("files_empty"), color = MutedText, fontSize = 13.sp)
            folders.entries.sortedBy { it.key }.forEach { (folder, items) ->
                CardBox(onClick = { openFolder = folder }) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Folder, folder,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(folder, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                items.size.toString() + " " + state.t("files_count") + " · " +
                                    items.sumOf { it.sizeKb } + " KB · " +
                                    items.first().modified,
                                color = MutedText, fontSize = 12.sp
                            )
                        }
                        Text("›", color = FaintText, fontSize = 18.sp)
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { openFolder = null }) {
                    Icon(Icons.Outlined.ArrowBack, state.t("back"), tint = MutedText)
                }
                SectionTitle(openFolder!!)
            }
            Text(
                "~/AriaForge/Files/" + openFolder, color = FaintText,
                fontFamily = FontFamily.Monospace, fontSize = 11.5.sp
            )
            folders[openFolder].orEmpty().forEach { file ->
                CardBox {
                    Column(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.Description, file.name,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(file.name, fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold)
                                Text(
                                    file.sizeKb.toString() + " KB · " + file.modified + " · " +
                                        if (file.name.contains("session") || file.name.endsWith(".log"))
                                            state.t("auto_log") else state.t("saved_by_tool"),
                                    color = MutedText, fontSize = 11.5.sp
                                )
                            }
                        }
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompactButton(state.t("open"), filled = false) { openFile = file }
                            CompactButton(state.t("share"), filled = false) {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, file.name)
                                    putExtra(Intent.EXTRA_TEXT, file.content)
                                }
                                context.startActivity(
                                    Intent.createChooser(send, file.name)
                                )
                            }
                            CompactButton(state.t("rename"), filled = false) {
                                renameFile = file; renameDraft = file.name
                            }
                            CompactButton(state.t("delete"), filled = false) {
                                deleteFile = file
                            }
                        }
                    }
                }
            }
        }
    }
    openFile?.let { file ->
        AlertDialog(
            onDismissRequest = { openFile = null },
            title = { Text(file.name, fontSize = 15.sp) },
            text = {
                Text(
                    file.content, fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                    color = MutedText
                )
            },
            confirmButton = { TextButton(onClick = { openFile = null }) { Text("OK") } },
            containerColor = CardSurfaceHigh
        )
    }
    renameFile?.let { file ->
        AlertDialog(
            onDismissRequest = { renameFile = null },
            title = { Text(state.t("rename"), fontSize = 16.sp) },
            text = {
                OutlinedTextField(
                    value = renameDraft, onValueChange = { renameDraft = it },
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderColor,
                        focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF3A4358)
                    ),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val i = state.files.indexOf(file)
                    if (i >= 0 && renameDraft.isNotBlank()) {
                        val old = file.folder + "/" + file.name
                        state.files[i] = file.copy(name = renameDraft.trim())
                        val map = state.prefs.str("renamed_files")
                        state.prefs.setStr(
                            "renamed_files",
                            (if (map.isBlank()) "" else map + "|") + old + "=" + renameDraft.trim()
                        )
                        // Keep a real copy on disk too.
                        runCatching {
                            val dir = File(context.filesDir, "AriaForge/Files/" + file.folder)
                            dir.mkdirs()
                            File(dir, renameDraft.trim()).writeText(file.content)
                        }
                        state.snack = state.t("renamed")
                    }
                    renameFile = null
                }) { Text(state.t("save")) }
            },
            dismissButton = {
                TextButton(onClick = { renameFile = null }) { Text(state.t("cancel")) }
            },
            containerColor = CardSurfaceHigh
        )
    }
    deleteFile?.let { file ->
        ConfirmDialog(
            state.t("delete") + " " + file.name + "?", state.t("delete_body"),
            state.t("delete"), state.t("cancel"),
            onDismiss = { deleteFile = null }
        ) {
            state.files.remove(file)
            val gone = state.prefs.str("deleted_files")
            state.prefs.setStr(
                "deleted_files",
                (if (gone.isBlank()) "" else gone + "|") + file.folder + "/" + file.name
            )
            state.snack = state.t("deleted")
            deleteFile = null
        }
    }
}
