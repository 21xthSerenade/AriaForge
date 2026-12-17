package com.serenade.ariaforge

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serenade.ariaforge.ui.CardSurfaceHigh
import com.serenade.ariaforge.ui.MutedText
import kotlinx.coroutines.delay

fun noteLabel(state: AppState, tool: Tool): String = when {
    state.rootGranted && tool.note != "Rootless" -> state.t("full_with_root")
    tool.note == "Rootless" -> state.t("rootless")
    tool.note == "Partial" -> state.t("partial")
    else -> state.t("root_features")
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ToolRow(
    state: AppState, tool: Tool, selected: Boolean = false, selecting: Boolean = false,
    onLong: () -> Unit = {}, onClick: () -> Unit = { state.detailTool = tool }
) {
    val installed = state.isInstalled(tool)
    CardBox {
        Row(
            Modifier.fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = onLong)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(CardSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                if (selecting && selected) Icon(
                    Icons.Outlined.Check, "Selected",
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)
                ) else Text(
                    tool.name.take(2).uppercase(), fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tool.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    if (installed) {
                        Spacer(Modifier.width(6.dp))
                        StatusChip(state.t("installed"), OkGreen)
                    }
                    if (installed && tool.updated) {
                        Spacer(Modifier.width(6.dp))
                        StatusChip(state.t("update"), WarnAmber)
                    }
                }
                Text(
                    tool.description, color = MutedText, fontSize = 12.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    tool.category + " · " + tool.subcategory + " · " + noteLabel(state, tool) +
                        " · " + tool.sizeMb + " MB",
                    color = FaintText, fontSize = 11.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            if (!selecting) CompactButton(
                state.t(if (installed) "open" else "install")
            ) {
                if (installed) openTool(state, tool) else state.enqueue(tool, "Install")
            }
        }
    }
}

fun openTool(state: AppState, tool: Tool) {
    val s = SessionState(tool.name)
    s.command = tool.command + "\n"
    state.sessions.add(s)
    state.activeSession = state.sessions.lastIndex
    state.persistSessions()
    state.destination = Destination.Sessions
    state.pillVisible = false
}

@Composable
fun StoreScreen(state: AppState) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(state.prefs.str("store_category", "All")) }
    var filterOpen by remember { mutableStateOf(false) }
    var filterInstalled by remember { mutableStateOf(state.prefs.str("filter_installed", "All")) }
    var filterIface by remember { mutableStateOf(state.prefs.str("filter_iface", "All")) }
    val selected = remember { mutableStateListOf<String>() }
    val tabs = listOf("Explore", "Categories", "Installed", "Updates", "Queue")
    val tabKeys = mapOf(
        "Explore" to "explore", "Categories" to "categories", "Installed" to "installed_tab",
        "Updates" to "updates_tab", "Queue" to "queue_tab"
    )
    // Queue simulation: one item at a time, like apt behind the Installer session.
    LaunchedEffect(state.queue.toList()) {
        val active = state.queue.firstOrNull { it.status == "Downloading" || it.status == "Installing" }
        val next = state.queue.firstOrNull { it.status == "Queued" }
        val item = active ?: next
        if (item != null) {
            val i = state.queue.indexOf(item)
            if (item.status == "Queued")
                state.queue[i] = item.copy(status = "Downloading", progress = 5)
            else {
                delay(350)
                val p = item.progress + 25
                when {
                    p >= 100 -> state.finishQueueItem(item)
                    p >= 60 -> state.queue[i] = item.copy(status = "Installing", progress = p)
                    else -> state.queue[i] = item.copy(progress = p)
                }
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            SectionTitle(state.t("store"))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { tab ->
                    CompactChip(state.t(tabKeys[tab]!!), state.storeTab == tab) {
                        state.storeTab = tab; state.prefs.setStr("store_tab", tab)
                    }
                }
            }
            when (state.storeTab) {
                "Explore" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = query, onValueChange = { query = it },
                            placeholder = {
                                Text(state.t("search_hint"), fontSize = 13.sp, color = FaintText)
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.Search, "Search",
                                    Modifier.size(20.dp), tint = MutedText)
                            },
                            singleLine = true, textStyle = TextStyle(fontSize = 13.5.sp),
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = BorderColor,
                                focusedBorderColor = Color(0xFF3A4358)
                            ),
                            modifier = Modifier.weight(1f).height(48.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = { filterOpen = true }) {
                            Icon(Icons.Outlined.Tune, state.t("filter"), tint = MutedText)
                        }
                    }
                    // Chip row keeps its scroll position when a right-side chip is picked.
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (listOf("All") + Catalog.categories.map { it.name }).forEach { cat ->
                            CompactChip(
                                if (cat == "All") state.t("all") else cat, category == cat
                            ) {
                                category = cat; state.prefs.setStr("store_category", cat)
                            }
                        }
                    }
                    if (query.isBlank() && category == "All") {
                        SectionTitle(state.t("popular"))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(Catalog.tools.filter { it.popular }) { tool ->
                                Card(
                                    modifier = Modifier.width(150.dp)
                                        .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                                        .clickable { state.detailTool = tool },
                                    colors = CardDefaults.cardColors(
                                        containerColor = com.serenade.ariaforge.ui.CardSurface
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(
                                        Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(tool.name.take(2).uppercase(), fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary)
                                        Text(tool.name, fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        Text(tool.category, color = MutedText,
                                            fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                        SectionTitle(state.t("recently_updated"))
                        Catalog.tools.filter { it.updated }.take(4).forEach { tool ->
                            ToolRow(state, tool, tool.pkg in selected, selected.isNotEmpty(),
                                onLong = { toggleSelect(selected, tool.pkg) }) {
                                if (selected.isNotEmpty()) toggleSelect(selected, tool.pkg)
                                else state.detailTool = tool
                            }
                        }
                        SectionTitle(state.t("all_tools"))
                    }
                    Catalog.tools.filter { tool ->
                        (category == "All" || tool.category == category) &&
                            (query.isBlank() || tool.name.contains(query, true) ||
                                tool.pkg.contains(query, true) ||
                                tool.description.contains(query, true)) &&
                            (filterInstalled == "All" ||
                                (filterInstalled == "Installed") == state.isInstalled(tool)) &&
                            (filterIface == "All" || tool.iface == filterIface)
                    }.forEach { tool ->
                        ToolRow(state, tool, tool.pkg in selected, selected.isNotEmpty(),
                            onLong = { toggleSelect(selected, tool.pkg) }) {
                            if (selected.isNotEmpty()) toggleSelect(selected, tool.pkg)
                            else state.detailTool = tool
                        }
                    }
                }
                "Categories" -> Catalog.categories.forEach { cat ->
                    var expanded by remember(cat.name) { mutableStateOf(false) }
                    val tools = Catalog.tools.filter { it.category == cat.name }
                    CardBox {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f).clickable { expanded = !expanded }) {
                                    Text(cat.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        tools.size.toString() + " " + state.t("tools") + " · " +
                                            tools.sumOf { it.sizeMb } + " MB · " + cat.metapackage,
                                        color = MutedText, fontSize = 12.sp
                                    )
                                }
                                CompactButton(state.t("install_all"), filled = false) {
                                    tools.filter { !state.isInstalled(it) }
                                        .forEach { state.enqueue(it, "Install") }
                                }
                            }
                            if (expanded) cat.subcategories.forEach { sub ->
                                val subTools = tools.filter { it.subcategory == sub }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(sub, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            subTools.size.toString() + " " + state.t("tools") +
                                                " · " + subTools.sumOf { it.sizeMb } + " MB",
                                            color = MutedText, fontSize = 11.5.sp
                                        )
                                    }
                                    CompactButton(state.t("install_sub"), filled = false) {
                                        subTools.filter { !state.isInstalled(it) }
                                            .forEach { state.enqueue(it, "Install") }
                                    }
                                }
                                subTools.forEach { tool -> ToolRow(state, tool) }
                            }
                        }
                    }
                }
                "Installed" -> {
                    val list = Catalog.tools.filter { state.isInstalled(it) }
                    Text(
                        list.size.toString() + " " + state.t("tools") + " · " +
                            list.sumOf { it.sizeMb } + " MB",
                        color = MutedText, fontSize = 12.5.sp
                    )
                    list.forEach { tool ->
                        ToolRow(state, tool, tool.pkg in selected, selected.isNotEmpty(),
                            onLong = { toggleSelect(selected, tool.pkg) }) {
                            if (selected.isNotEmpty()) toggleSelect(selected, tool.pkg)
                            else state.detailTool = tool
                        }
                    }
                }
                "Updates" -> {
                    val list = Catalog.tools.filter { state.isInstalled(it) && it.updated }
                    if (list.isEmpty()) Text(state.t("no_updates"), color = MutedText, fontSize = 13.sp)
                    list.forEach { tool ->
                        CardBox {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f).clickable { state.detailTool = tool }) {
                                    Text(tool.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        tool.version + " → " + tool.version + ".1 · " +
                                            tool.sizeMb + " MB",
                                        color = MutedText, fontSize = 12.sp
                                    )
                                }
                                CompactButton(state.t("update")) { state.enqueue(tool, "Update") }
                            }
                        }
                    }
                    if (list.isNotEmpty()) CompactButton(state.t("update_all")) {
                        list.forEach { state.enqueue(it, "Update") }
                    }
                }
                else -> {
                    if (state.queue.isEmpty())
                        Text(state.t("queue_empty"), color = MutedText, fontSize = 13.sp)
                    state.queue.forEachIndexed { i, item ->
                        CardBox {
                            Column(
                                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.tool, fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold)
                                        Text(
                                            item.action + " · " + item.pkg,
                                            color = MutedText, fontSize = 11.5.sp
                                        )
                                    }
                                    StatusChip(
                                        state.t("q_" + item.status.lowercase()),
                                        when (item.status) {
                                            "Done" -> OkGreen; "Failed" -> ErrRed
                                            "Paused" -> WarnAmber; else -> MutedText
                                        }
                                    )
                                }
                                if (item.status in listOf("Downloading", "Installing"))
                                    LinearProgressIndicator(
                                        progress = { item.progress / 100f },
                                        modifier = Modifier.fillMaxWidth().height(5.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    when (item.status) {
                                        "Queued", "Downloading", "Installing" -> {
                                            CompactButton(state.t("pause"), filled = false) {
                                                state.queue[i] = item.copy(status = "Paused")
                                            }
                                            CompactButton(state.t("cancel"), filled = false) {
                                                state.queue[i] = item.copy(status = "Cancelled")
                                            }
                                        }
                                        "Paused" -> CompactButton(state.t("resume"), filled = false) {
                                            state.queue[i] = item.copy(status = "Queued", progress = 0)
                                        }
                                        "Failed", "Cancelled" ->
                                            CompactButton(state.t("retry"), filled = false) {
                                                state.queue[i] =
                                                    item.copy(status = "Queued", progress = 0)
                                            }
                                    }
                                    CompactButton(state.t("open_installer"), filled = false) {
                                        val idx = state.sessions.indexOfFirst {
                                            it.name == "Installer"
                                        }
                                        if (idx >= 0) state.activeSession = idx
                                        state.destination = Destination.Sessions
                                        state.pillVisible = false
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Text(state.t("sample_note"), color = FaintText, fontSize = 11.5.sp)
        }
        if (selected.isNotEmpty()) Card(
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 84.dp).fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(18.dp)),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceHigh),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    selected.size.toString() + " " + state.t("selected"),
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                CompactButton(state.t("install")) {
                    Catalog.tools.filter { it.pkg in selected && !state.isInstalled(it) }
                        .forEach { state.enqueue(it, "Install") }
                    selected.clear()
                }
                CompactButton(state.t("uninstall"), filled = false) {
                    Catalog.tools.filter { it.pkg in selected && state.isInstalled(it) }
                        .forEach { state.enqueue(it, "Uninstall") }
                    selected.clear()
                }
                CompactButton(state.t("cancel"), filled = false) { selected.clear() }
            }
        }
    }
    if (filterOpen) AlertDialog(
        onDismissRequest = { filterOpen = false },
        title = { Text(state.t("filter"), fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(state.t("installed"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Installed", "Not installed").forEach { f ->
                        CompactChip(
                            when (f) {
                                "All" -> state.t("all"); "Installed" -> state.t("installed")
                                else -> state.t("not_installed")
                            }, filterInstalled == f
                        ) {
                            filterInstalled = f; state.prefs.setStr("filter_installed", f)
                        }
                    }
                }
                Text(state.t("interface"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "CLI", "GUI").forEach { f ->
                        CompactChip(if (f == "All") state.t("all") else f, filterIface == f) {
                            filterIface = f; state.prefs.setStr("filter_iface", f)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { filterOpen = false }) { Text("OK") } },
        containerColor = CardSurfaceHigh
    )
}

fun toggleSelect(selected: MutableList<String>, pkg: String) {
    if (pkg in selected) selected.remove(pkg) else selected.add(pkg)
}

/** Full tool detail: cover, info grid, About/Commands/Dependencies, sticky actions. */
@Composable
fun ToolDetailScreen(state: AppState, tool: Tool) {
    var tab by remember { mutableStateOf("About") }
    var confirmUninstall by remember { mutableStateOf(false) }
    val installed = state.isInstalled(tool)
    val queued = state.queue.any {
        it.pkg == tool.pkg && it.status in listOf("Queued", "Downloading", "Installing", "Paused")
    }
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { state.detailTool = null }) {
                    Icon(Icons.Outlined.ArrowBack, state.t("back"), tint = MutedText)
                }
                Text(tool.category + " · " + tool.subcategory, color = MutedText, fontSize = 12.sp)
            }
            CardBox {
                Column(
                    Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        Modifier.size(72.dp).clip(RoundedCornerShape(20.dp))
                            .background(CardSurfaceHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tool.name.take(2).uppercase(), fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(tool.name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(tool.description, color = MutedText, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusChip(tool.iface)
                        StatusChip("ARM64")
                        StatusChip(noteLabel(state, tool), OkGreen)
                        if (installed) StatusChip(state.t("installed"), OkGreen)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoCell(state.t("size"), tool.sizeMb.toString() + " MB", Modifier.weight(1f))
                InfoCell(state.t("version"), tool.version, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoCell(state.t("interface"), tool.iface + " · ARM64", Modifier.weight(1f))
                InfoCell(state.t("compatibility"), noteLabel(state, tool), Modifier.weight(1f))
            }
            Text(state.t("package") + ": " + tool.pkg, color = MutedText, fontSize = 12.5.sp)
            Text(
                state.t("command") + ": " + tool.command,
                fontFamily = FontFamily.Monospace, fontSize = 12.5.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("About" to "about_tab", "Commands" to "commands_tab",
                    "Dependencies" to "deps_tab").forEach { (id, key) ->
                    CompactChip(state.t(key), tab == id) { tab = id }
                }
            }
            when (tab) {
                "About" -> {
                    Text(tool.description, fontSize = 13.5.sp)
                    Text(state.t("about_note"), color = MutedText, fontSize = 12.5.sp)
                    if (tool.pkg == "metasploit-framework") CardBox {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(state.t("msf_db"), fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold)
                            Text(state.t("msf_db_sub"), color = MutedText, fontSize = 12.5.sp)
                            CompactButton(state.t("setup_db"), filled = false) {
                                state.enqueue(tool, "Install")
                                state.snack = state.t("install_queued") + ": PostgreSQL"
                            }
                        }
                    }
                }
                "Commands" -> tool.examples.forEach { ex ->
                    var open by remember(ex) { mutableStateOf(false) }
                    CardBox(onClick = { open = !open }) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                (if (open) "▾ " else "▸ ") + ex.substringBefore(" "),
                                fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                            )
                            if (open) Text(
                                ex, fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                                color = MutedText
                            )
                        }
                    }
                }
                else -> {
                    if (tool.deps.isEmpty())
                        Text(state.t("no_deps"), color = MutedText, fontSize = 13.sp)
                    tool.deps.forEach { dep ->
                        CardBox {
                            Text(
                                dep, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
            SectionTitle(state.t("related"))
            Catalog.tools.filter { it.category == tool.category && it.pkg != tool.pkg }
                .take(4).forEach { ToolRow(state, it) }
            Spacer(Modifier.height(64.dp))
        }
        Card(
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 84.dp).fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(18.dp)),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceHigh),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (queued) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(state.t("in_queue"), fontSize = 13.sp, modifier = Modifier.weight(1f))
                    CompactButton(state.t("open_installer"), filled = false) {
                        state.detailTool = null; state.storeTab = "Queue"
                        state.destination = Destination.Store
                    }
                } else if (!installed) {
                    CompactButton(state.t("install")) { state.enqueue(tool, "Install") }
                    Spacer(Modifier.weight(1f))
                    Text(tool.sizeMb.toString() + " MB", color = MutedText, fontSize = 12.sp)
                } else {
                    CompactButton(state.t("open")) { openTool(state, tool) }
                    CompactButton(state.t("uninstall"), filled = false) {
                        confirmUninstall = true
                    }
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
    if (confirmUninstall) ConfirmDialog(
        state.t("uninstall") + " " + tool.name + "?", state.t("uninstall_body"),
        state.t("uninstall"), state.t("cancel"),
        onDismiss = { confirmUninstall = false }
    ) {
        confirmUninstall = false; state.enqueue(tool, "Uninstall")
    }
}

@Composable
fun InfoCell(label: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier.border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = com.serenade.ariaforge.ui.CardSurface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = MutedText, fontSize = 11.sp, maxLines = 1)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}
