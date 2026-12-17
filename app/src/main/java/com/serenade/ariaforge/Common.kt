package com.serenade.ariaforge

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serenade.ariaforge.ui.RoundedIcons
import com.serenade.ariaforge.ui.CardSurface
import com.serenade.ariaforge.ui.CardSurfaceHigh
import com.serenade.ariaforge.ui.MutedText
import com.serenade.ariaforge.ui.accentColor
import com.termux.R

val BorderColor = Color(0xFF1E2330)
val FaintText = Color(0xFF667085)
val OkGreen = Color(0xFF34D399)
val WarnAmber = Color(0xFFF59E0B)
val ErrRed = Color(0xFFF87171)

enum class Destination(val key: String, val filled: ImageVector, val outlined: ImageVector) {
    Home("home", RoundedIcons.HomeFill, RoundedIcons.Home),
    Store("store", RoundedIcons.StorefrontFill, RoundedIcons.Storefront),
    Sessions("sessions", RoundedIcons.TerminalFill, RoundedIcons.Terminal),
    Files("files", RoundedIcons.FolderFill, RoundedIcons.Folder),
    Settings("settings", RoundedIcons.SettingsFill, RoundedIcons.Settings)
}

@Composable
fun CompactButton(text: String, filled: Boolean = true, enabled: Boolean = true, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val click = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() }
    if (filled) Button(
        onClick = click, enabled = enabled, shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        modifier = Modifier.height(30.dp)
    ) { Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
    else OutlinedButton(
        onClick = click, enabled = enabled, shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        modifier = Modifier.height(30.dp)
    ) { Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
}

@Composable
fun CompactChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.height(30.dp).clip(RoundedCornerShape(50))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .border(1.dp, if (selected) Color(0xFF2D3547) else BorderColor, RoundedCornerShape(50))
            .clickable { onClick() }.padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, fontSize = 12.sp, maxLines = 1,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MutedText
        )
    }
}

@Composable
fun CardBox(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    var m = modifier.fillMaxWidth().border(1.dp, BorderColor, RoundedCornerShape(18.dp))
    if (onClick != null) m = m.clickable { onClick() }
    Card(
        modifier = m, colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(18.dp)
    ) { content() }
}

@Composable fun SectionTitle(text: String) =
    Text(
        text.uppercase(), fontSize = 12.sp, lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold, color = MutedText,
        letterSpacing = 0.6.sp, modifier = Modifier.padding(horizontal = 2.dp)
    )

@Composable
fun StatusChip(text: String, color: Color = MutedText) {
    Box(
        Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) { Text(text, fontSize = 10.sp, color = color, fontWeight = FontWeight.Medium, maxLines = 1) }
}

@Composable
fun ProfilePhoto(photoUri: String, size: Dp, onClick: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember(photoUri) {
        if (photoUri.isBlank()) null else runCatching {
            context.contentResolver.openInputStream(Uri.parse(photoUri))?.use {
                BitmapFactory.decodeStream(it)
            }
        }.getOrNull()
    }
    Box(
        Modifier.size(size).clip(CircleShape).background(CardSurfaceHigh)
            .border(1.dp, BorderColor, CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) Image(
            bitmap.asImageBitmap(), "Profile photo", Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        ) else Image(
            painterResource(R.drawable.app_icon), "Default profile photo",
            Modifier.fillMaxSize(), contentScale = ContentScale.Crop
        )
    }
}

/** LilyBloom floating pill: solid pill, transparent behind, sliding indicator. */
@Composable
fun FloatingPillNav(state: AppState, modifier: Modifier = Modifier) {
    val entries = Destination.entries
    val reduce = state.prefs.bool("a11y_motion")
    BoxWithConstraints(
        modifier.navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)
            .fillMaxWidth().height(60.dp).clip(RoundedCornerShape(50))
            .background(Color(0xFF14171F)).border(1.dp, BorderColor, RoundedCornerShape(50))
    ) {
        val itemWidth = maxWidth / entries.size
        val target = itemWidth * state.destination.ordinal
        val offset by animateDpAsState(target, label = "pill")
        Box(
            Modifier.offset(x = if (reduce) target else offset).width(itemWidth).height(60.dp)
                .padding(horizontal = 4.dp, vertical = 5.dp).clip(RoundedCornerShape(50))
                .background(com.serenade.ariaforge.ui.accentSoft(state.accent))
        )
        Row(Modifier.fillMaxSize()) {
            entries.forEach { entry ->
                val active = entry == state.destination
                Column(
                    Modifier.width(itemWidth).fillMaxSize().clickable {
                        state.destination = entry; state.pillVisible = true; state.fullscreen = false
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        if (active) entry.filled else entry.outlined, state.t(entry.key),
                        tint = if (active) accentColor(state.accent) else MutedText,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        state.t(entry.key), fontSize = 10.5.sp, maxLines = 1,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) accentColor(state.accent) else MutedText
                    )
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String, body: String, confirm: String, cancel: String,
    onDismiss: () -> Unit, onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title, fontSize = 16.sp) },
        text = { Text(body, fontSize = 13.sp, color = MutedText) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancel) } },
        containerColor = CardSurfaceHigh
    )
}
