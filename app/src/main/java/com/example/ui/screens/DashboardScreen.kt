package com.example.ui.screens

import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NewsViewModel
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: NewsViewModel,
    onNavigateToScripts: () -> Unit,
    onNavigateToLive: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToMe: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp) // Leave negative space for nav bar if handled at root
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // --- HEADER ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(BrandRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Studio Live Logo",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "LIVE STUDIO",
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = BrandDarkNeutral
                    )
                }

                IconButton(
                    onClick = onNavigateToMe,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .testTag("settings_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Channel Settings",
                        tint = BrandDarkNeutral
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- BOLD TYPOGRAPHY HERO HEADER AREA ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = viewModel.channelName.split(" ").firstOrNull()?.uppercase() ?: "BHARAT",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 58.sp,
                        color = BrandDarkNeutral
                    )
                )
                Text(
                    text = viewModel.channelName.split(" ").getOrNull(1)?.uppercase() ?: "NEWS",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 58.sp,
                        color = BrandRed
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(BrandDarkNeutral)
                    )
                    Text(
                        text = "ORIGINAL NETWORK",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp
                        ),
                        color = BrandDarkNeutral
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- LIVE AIR STATS CARD (MATCHING HTML DESIGN) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(BrandLightMuted)
                    .padding(24.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "CURRENT STATUS",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = BrandMutedText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (viewModel.isLiveOnAir) "ON AIR" else "OFF AIR",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = if (viewModel.isLiveOnAir) BrandRed else BrandDarkNeutral
                                )
                            )
                        }

                        // Status Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(BrandWhite)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (viewModel.isLiveOnAir) BrandRed else Color.Gray)
                                )
                                Text(
                                    text = if (viewModel.isLiveOnAir) "LIVE" else "STBY",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    ),
                                    color = BrandDarkNeutral
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Anchors Avatar List
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((-8).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val anchors = viewModel.channelAnchors.split(",")
                            anchors.take(3).forEachIndexed { index, name ->
                                val bg = when (index % 3) {
                                    0 -> BrandAccentBlue
                                    1 -> BrandAccentPurple
                                    else -> Color(0xFFFFDAD6)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(bg)
                                        .background(Color.White.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = name.trim().take(2).uppercase(),
                                        style = TextStyle_SmallBoldText
                                    )
                                }
                            }
                            if (anchors.size > 3) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(BrandAccentPurple),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+${anchors.size - 3}",
                                        style = TextStyle_SmallBoldText
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (viewModel.isLiveOnAir) "Broadcasting Now" else "Team is ready to broadcast",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = BrandMutedText
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- TWO AXIS STATISTICS GRID ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // BOX 1: SUBSCRIBERS
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1.1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(BrandAccentBlue)
                        .padding(18.dp)
                        .clickable { onNavigateToStats() }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = "Subscriber Icon",
                            tint = BrandDarkNeutral,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            val formattedCount = if (viewModel.baseSubscribersCount >= 1000) {
                                String.format(Locale.US, "%.1fK", viewModel.baseSubscribersCount / 1000.0)
                            } else {
                                viewModel.baseSubscribersCount.toString()
                            }
                            Text(
                                text = formattedCount,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 28.sp,
                                    letterSpacing = (-1).sp
                                ),
                                color = BrandDarkNeutral
                            )
                            Text(
                                text = "SUBSCRIBERS",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandDarkNeutral.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }

                // BOX 2: RETENTION
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1.1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(BrandAccentPurple)
                        .padding(18.dp)
                        .clickable { onNavigateToStats() }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Retention Icon",
                            tint = BrandDarkNeutral,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            val activeRetention = if (viewModel.isLiveOnAir) {
                                String.format(Locale.US, "%.0f%%", viewModel.averageRetentionRate)
                            } else "85%"
                            
                            Text(
                                text = activeRetention,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 28.sp,
                                    letterSpacing = (-1).sp
                                ),
                                color = BrandDarkNeutral
                            )
                            Text(
                                text = "RETENTION",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandDarkNeutral.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // --- PRIMARY CALL TO ACTION BUTTON ---
            Button(
                onClick = {
                    if (viewModel.isLiveOnAir) {
                        onNavigateToLive()
                    } else {
                        onNavigateToLive()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("action_live_stream_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandDarkNeutral,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (viewModel.isLiveOnAir) Icons.Default.Podcasts else Icons.Default.Videocam,
                        contentDescription = "Start Stream",
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (viewModel.isLiveOnAir) "VIEW ACTIVE LIVE BROADCAST" else "START SIMULATED BROADCAST",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // QUICK SHORTCUT SECONDARY CAPABILITY
            OutlinedButton(
                onClick = onNavigateToScripts,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("action_quick_scripts_button"),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = BrandDarkNeutral
                ),
                border = BorderStroke(2.dp, BrandDarkNeutral),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Script Room Launcher",
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "OPEN SCRIPT ENGINE",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                }
            }
        }
    }
}

private val TextStyle_SmallBoldText = androidx.compose.ui.text.TextStyle(
    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 10.sp,
    color = BrandDarkNeutral
)

