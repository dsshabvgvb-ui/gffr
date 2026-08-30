package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier
) {
    var defaultEndingWatermark by remember { mutableStateOf(false) }
    var hardwareAcceleration by remember { mutableStateOf(true) }
    var autoCloudBackup by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CapCutBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 80.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Me & Settings", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = {}) {
                Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Color.White)
            }
        }

        // Profile Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CapCutSurface,
            border = BorderStroke(1.dp, CapCutBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_capcut_logo),
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.dp, CapCutCyan, CircleShape)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("CapCut Creator", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Surface(color = CapCutCyan, shape = RoundedCornerShape(4.dp)) {
                            Text("PRO", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                    }
                    Text("CapCut ID: 98234710 • Level 8", color = CapCutTextSecondary, fontSize = 12.sp)
                }
            }
        }

        // Cloud Space Usage
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CapCutSurface,
            border = BorderStroke(1.dp, CapCutBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Cloud, contentDescription = null, tint = CapCutCyan)
                        Text("CapCut Cloud Space", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("3.4 GB / 10 GB", color = CapCutCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { 0.34f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = CapCutCyan,
                    trackColor = CapCutSurfaceLight
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Video Editing Preferences",
            color = CapCutTextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CapCutSurface,
            border = BorderStroke(1.dp, CapCutBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column {
                SettingsSwitchRow(
                    icon = Icons.Outlined.Movie,
                    title = "Add Default Ending Watermark",
                    subtitle = "Automatically append CapCut outro to exported clips",
                    checked = defaultEndingWatermark,
                    onCheckedChange = { defaultEndingWatermark = it }
                )
                Divider(color = CapCutBorder)
                SettingsSwitchRow(
                    icon = Icons.Outlined.Bolt,
                    title = "GPU Hardware Acceleration",
                    subtitle = "Faster 4K 60FPS multi-track timeline preview",
                    checked = hardwareAcceleration,
                    onCheckedChange = { hardwareAcceleration = it }
                )
                Divider(color = CapCutBorder)
                SettingsSwitchRow(
                    icon = Icons.Outlined.CloudUpload,
                    title = "Auto Cloud Project Sync",
                    subtitle = "Keep video drafts backed up securely",
                    checked = autoCloudBackup,
                    onCheckedChange = { autoCloudBackup = it }
                )
            }
        }
    }
}

@Composable
fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = CapCutCyan, modifier = Modifier.size(22.dp))
            Column {
                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = CapCutTextSecondary, fontSize = 10.sp)
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = CapCutCyan, checkedTrackColor = CapCutCyan.copy(alpha = 0.5f))
        )
    }
}
