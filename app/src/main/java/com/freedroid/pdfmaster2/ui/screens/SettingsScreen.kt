package com.freedroid.pdfmaster2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedroid.pdfmaster2.data.model.LaserColor
import com.freedroid.pdfmaster2.data.prefs.AppPreferences
import com.freedroid.pdfmaster2.data.prefs.AutoAdvanceInterval
import com.freedroid.pdfmaster2.data.prefs.PageTransition
import com.freedroid.pdfmaster2.ui.theme.CharcoalBorder
import com.freedroid.pdfmaster2.ui.theme.CharcoalCard
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary
import com.freedroid.pdfmaster2.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    onBack: () -> Unit,
    onToggleKeepAwake: (Boolean) -> Unit,
    onToggleVolumeNav: (Boolean) -> Unit,
    onToggleAutoHide: (Boolean) -> Unit,
    onSelectLaserColor: (LaserColor) -> Unit,
    onSelectTransition: (PageTransition) -> Unit,
    onSelectAutoAdvance: (AutoAdvanceInterval) -> Unit,
    onToggleInvertColors: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Top Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CharcoalCard,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Text(
                        text = "Settings & Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                contentPadding = PaddingValues(vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section: Presentation Mode Settings
                item {
                    Text(
                        text = "PRESENTATION CONTROLS",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        letterSpacing = 0.8.sp
                    )
                }

                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, CharcoalBorder, RoundedCornerShape(16.dp)),
                        color = CharcoalCard
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Keep Awake
                            SettingSwitchRow(
                                title = "Keep Screen Awake",
                                subtitle = "Prevent screen dimming and sleeping while presenting",
                                checked = preferences.keepScreenAwake,
                                onCheckedChange = onToggleKeepAwake
                            )

                            // Volume / Remote Navigation
                            SettingSwitchRow(
                                title = "Hardware Clicker & Volume Keys",
                                subtitle = "Navigate slides with Volume Up/Down, DPAD, and clicker keys",
                                checked = preferences.volumeNavigation,
                                onCheckedChange = onToggleVolumeNav
                            )

                            // Auto-Hide Controls
                            SettingSwitchRow(
                                title = "Auto-Hide Controls",
                                subtitle = "Fade out HUD after 3 seconds of inactivity",
                                checked = preferences.autoHideControls,
                                onCheckedChange = onToggleAutoHide
                            )

                            // Invert Colors (Dark Room)
                            SettingSwitchRow(
                                title = "Dark Room Color Inversion",
                                subtitle = "Invert white slides to black to protect audience eyes",
                                checked = preferences.invertColors,
                                onCheckedChange = onToggleInvertColors
                            )

                            // Laser Pointer Color
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Laser Pointer Color", fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 14.sp)
                                    Text("Color of the on-screen laser pointer dot", color = TextMuted, fontSize = 11.sp)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LaserColor.entries.forEach { color ->
                                        val isSelected = preferences.laserColor == color
                                        Surface(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .border(
                                                    if (isSelected) 2.dp else 1.dp,
                                                    if (isSelected) Color.White else Color.Transparent,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { onSelectLaserColor(color) },
                                            color = Color(color.colorLong)
                                        ) {}
                                    }
                                }
                            }
                        }
                    }
                }

                // Section: App & Privacy
                item {
                    Text(
                        text = "PRIVACY & ABOUT",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        letterSpacing = 0.8.sp
                    )
                }

                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, CharcoalBorder, RoundedCornerShape(16.dp)),
                        color = CharcoalCard
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Security,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("100% Offline Application", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                                    Text("Zero network permissions. No analytics, tracking, or cloud logins.", color = TextMuted, fontSize = 11.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("PDF Master 2 (SlideView Edition)", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                                    Text("Version 2.0.0 • FreeDroid Studio • GPL v3", color = TextMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 14.sp)
            Text(subtitle, color = TextMuted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureBlack,
                checkedTrackColor = EmeraldPrimary
            )
        )
    }
}
