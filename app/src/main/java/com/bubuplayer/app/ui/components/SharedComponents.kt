package com.bubuplayer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bubuplayer.app.player.EqState
import com.bubuplayer.app.ui.theme.LocalBubuColors

data class QuickToolItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val bgColor: Color,
    val iconTint: Color = Color.White
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MxSlimSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier.height(28.dp),
        colors = SliderDefaults.colors(
            thumbColor = activeColor,
            activeTrackColor = activeColor,
            inactiveTrackColor = inactiveColor
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(activeColor)
            )
        },
        track = { sliderState ->
            val fraction = ((sliderState.value - valueRange.start) /
                (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f))
                .coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(inactiveColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(activeColor)
                )
            }
        }
    )
}

@Composable
fun QuickToolsCarousel(
    onToolClick: (String) -> Unit
) {
    val colors = LocalBubuColors.current
    val tools = listOf(
        QuickToolItem("music", "Music", Icons.Outlined.MusicNote, Color(0xFF4285F4)),
        QuickToolItem("transfer", "File Transfer", Icons.Outlined.SwapHoriz, Color(0xFF34A853)),
        QuickToolItem("status", "Status Saver", Icons.Outlined.Download, Color(0xFF25D366)),
        QuickToolItem("playlists", "My Playlists", Icons.Outlined.PlaylistPlay, Color(0xFF9C27B0)),
        QuickToolItem("cleaner", "Cleaner", Icons.Outlined.CleaningServices, Color(0xFFFFB300)),
        QuickToolItem("privacy", "Privacy", Icons.Outlined.Lock, Color(0xFF2196F3)),
        QuickToolItem("local_net", "Local Net", Icons.Outlined.Lan, Color(0xFF00ACC1)),
        QuickToolItem("stream", "URL Stream", Icons.Outlined.Link, Color(0xFFFF7043)),
        QuickToolItem("manager", "File Manager", Icons.Outlined.FolderOpen, Color(0xFF5C6BC0)),
        QuickToolItem("recycle", "Recycle Bin", Icons.Outlined.DeleteOutline, Color(0xFF78909C)),
        QuickToolItem("cloud", "Cloud Drive", Icons.Outlined.CloudQueue, Color(0xFF039BE5))
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        tools.forEach { tool ->
            Column(
                modifier = Modifier
                    .width(62.dp)
                    .clickable { onToolClick(tool.id) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(tool.bgColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = tool.label,
                        tint = tool.bgColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = tool.label,
                    color = colors.textSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun MiniMusicBar(
    title: String,
    artist: String,
    artUri: String?,
    isPlaying: Boolean,
    onBarClick: () -> Unit,
    onPlayPause: () -> Unit,
    onQueueClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Surface(
        color = colors.surfaceElevated,
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clickable { onBarClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (artUri != null) {
                    AsyncImage(
                        model = artUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(40.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.ifBlank { "Now Playing" },
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = artist,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onPlayPause, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = colors.textPrimary
                )
            }
            IconButton(onClick = onQueueClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Outlined.QueueMusic,
                    contentDescription = "Queue",
                    tint = colors.textPrimary
                )
            }
        }
    }
}

@Composable
fun EqualizerPanel(
    eqState: EqState,
    onUpdate: (EqState) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBubuColors.current
    val presets = mapOf(
        "Custom" to eqState.bandLevels,
        "Normal" to listOf(300, 0, 0, 0, 300),
        "Classical" to listOf(500, 300, -200, 400, 400),
        "Dance" to listOf(600, 0, 200, 400, 100),
        "Flat" to listOf(0, 0, 0, 0, 0)
    )
    val freqLabels = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")

    // Vertically scrollable so landscape never clips Bass Boost / Virtualizer
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Equalizer",
                color = colors.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (eqState.enabled) "On" else "Off",
                    color = colors.textSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = eqState.enabled,
                    onCheckedChange = { onUpdate(eqState.copy(enabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.accent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { (name, levels) ->
                val selected = eqState.presetName == name
                Button(
                    onClick = {
                        onUpdate(eqState.copy(enabled = true, presetName = name, bandLevels = levels))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) colors.accent else colors.surface,
                        contentColor = if (selected) Color.White else colors.textSecondary
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                ) {
                    Text(name, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        eqState.bandLevels.forEachIndexed { idx, level ->
            val db = level / 100
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = freqLabels.getOrElse(idx) { "" },
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.width(56.dp)
                )
                MxSlimSlider(
                    value = level.toFloat(),
                    onValueChange = { v ->
                        val next = eqState.bandLevels.toMutableList()
                        next[idx] = v.toInt()
                        onUpdate(eqState.copy(enabled = true, presetName = "Custom", bandLevels = next))
                    },
                    valueRange = -1500f..1500f,
                    activeColor = colors.accent,
                    inactiveColor = colors.divider,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${if (db > 0) "+" else ""}$db dB",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.width(46.dp),
                    textAlign = TextAlign.End
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bass Boost", color = colors.textSecondary, fontSize = 11.sp, modifier = Modifier.width(72.dp))
            MxSlimSlider(
                value = eqState.bassBoost.toFloat(),
                onValueChange = { onUpdate(eqState.copy(enabled = true, bassBoost = it.toInt())) },
                valueRange = 0f..1000f,
                activeColor = colors.accent,
                inactiveColor = colors.divider,
                modifier = Modifier.weight(1f)
            )
            Text("${eqState.bassBoost / 10}%", color = colors.textSecondary, fontSize = 11.sp, modifier = Modifier.width(40.dp), textAlign = TextAlign.End)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Virtualizer", color = colors.textSecondary, fontSize = 11.sp, modifier = Modifier.width(72.dp))
            MxSlimSlider(
                value = eqState.virtualizer.toFloat(),
                onValueChange = { onUpdate(eqState.copy(enabled = true, virtualizer = it.toInt())) },
                valueRange = 0f..1000f,
                activeColor = colors.accent,
                inactiveColor = colors.divider,
                modifier = Modifier.weight(1f)
            )
            Text("${eqState.virtualizer / 10}%", color = colors.textSecondary, fontSize = 11.sp, modifier = Modifier.width(40.dp), textAlign = TextAlign.End)
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}
