package com.bubuplayer.app.ui.screens.me

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubuplayer.app.ui.theme.LocalBubuColors
import com.bubuplayer.app.ui.theme.MxGreen

@Composable
fun MeScreen(
    onNavigate: (String) -> Unit
) {
    val colors = LocalBubuColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Me",
            color = colors.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 3x3 MX Shortcut Grid (Screenshot #11)
        Surface(
            color = colors.surfaceElevated,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 14.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    MeGridItem(Icons.Outlined.SwapHoriz, "File Transfer", Modifier.weight(1f)) { onNavigate("transfer") }
                    MeGridItem(Icons.Outlined.Lock, "Private Folder", Modifier.weight(1f)) { onNavigate("private") }
                    MeGridItem(Icons.Outlined.PlaylistPlay, "Video Playlists", Modifier.weight(1f)) { onNavigate("playlists") }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    MeGridItem(Icons.Outlined.FolderOpen, "Media Manager", Modifier.weight(1f)) { onNavigate("manager") }
                    MeGridItem(Icons.Outlined.Lan, "Local Network", Modifier.weight(1f)) { onNavigate("local_net") }
                    MeGridItem(Icons.Outlined.MusicNote, "Music Player", Modifier.weight(1f)) { onNavigate("music") }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    MeGridItem(Icons.Outlined.CloudQueue, "Cloud Drive", Modifier.weight(1f)) { onNavigate("cloud") }
                    MeGridItem(Icons.Outlined.DeleteOutline, "Recycle Bin", Modifier.weight(1f)) { onNavigate("recycle") }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Settings & Tools Menu List
        Surface(
            color = colors.surfaceElevated,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                MeListRow(Icons.Outlined.Download, "Status Saver", MxGreen) { onNavigate("status") }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 16.dp))
                MeListRow(Icons.Outlined.Palette, "App Theme", colors.textSecondary) { onNavigate("theme") }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 16.dp))
                MeListRow(Icons.Outlined.Settings, "Settings", colors.textSecondary) { onNavigate("settings") }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 16.dp))
                MeListRow(Icons.Outlined.PictureInPictureAlt, "Custom Pop-up Play", colors.textSecondary) { onNavigate("popup_settings") }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 16.dp))
                MeListRow(Icons.Outlined.Balance, "Legal", colors.textSecondary) { onNavigate("legal") }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 16.dp))
                MeListRow(Icons.Outlined.HelpOutline, "Help", colors.textSecondary) { onNavigate("help") }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MeGridItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = colors.accent, modifier = Modifier.size(26.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun MeListRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(label, color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(20.dp))
    }
}
