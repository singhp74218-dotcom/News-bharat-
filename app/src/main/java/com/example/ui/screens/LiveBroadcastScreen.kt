package com.example.ui.screens

import java.util.Locale
import kotlin.random.Random
import com.example.ui.CommentItem
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NewsScript
import com.example.ui.NewsViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveBroadcastScreen(
    viewModel: NewsViewModel,
    onNavigateToScripts: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val scriptsList by viewModel.scripts.collectAsState()
    val commentsFeed by viewModel.liveCommentsFeed

    var selectedScriptId by remember { mutableStateOf<Int?>(viewModel.selectedStreamScript?.id) }
    var streamTopicInput by remember { mutableStateOf("") }
    var flashHeadlineInput by remember { mutableStateOf("") }

    // Synchronize selecting script
    val selectedScript = scriptsList.find { it.id == selectedScriptId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "STUDIO CONTROL DECK",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = BrandDarkNeutral
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = BrandDarkNeutral)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandPaperBg
                )
            )
        },
        containerColor = BrandPaperBg
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (!viewModel.isLiveOnAir) {
                // PRE-STREAM CONFIGURATION SETUP
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "CONFIGURE BROADCAST",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = BrandDarkNeutral
                    )

                    // Topic Input
                    OutlinedTextField(
                        value = streamTopicInput,
                        onValueChange = { streamTopicInput = it },
                        label = { Text("Simulated Broadcaster Title / Subject") },
                        placeholder = { Text("E.g. SANSANI KHABAR: Double Market Rise LIVE") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandRed,
                            focusedLabelColor = BrandRed
                        )
                    )

                    // Select Script
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "ATTACH DRAFT SCRIPT",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandDarkNeutral
                            )
                            TextButton(onClick = onNavigateToScripts) {
                                Text("+ WRITE NEW", color = BrandRed, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (scriptsList.isEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BrandDarkNeutral.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No scripts written yet! Write outline using Gemini First to maximize simulated retention.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BrandMutedText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            // Dropdown selections list
                            var expanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { expanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandDarkNeutral),
                                    border = BorderStroke(1.5.dp, BrandDarkNeutral),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedScript?.title ?: "--- Select Script To Broadcast ---",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(Icons.Default.ArrowDropDown, "Dropdown")
                                    }
                                }

                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.fillMaxWidth(0.9f)
                                ) {
                                    scriptsList.forEach { script ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(script.title, fontWeight = FontWeight.Bold)
                                                    Text(script.category, fontSize = 10.sp, color = BrandRed)
                                                }
                                            },
                                            onClick = {
                                                selectedScriptId = script.id
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Hardware simulated parameters card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("STREAM ENHANCEMENTS", fontWeight = FontWeight.Bold, color = BrandDarkNeutral)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.Mic, contentDescription = "Mic Settings")
                                    Column {
                                        Text("Microphone Quality Booster", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        Text("Enhances low-latency audio capture", fontSize = 11.sp, color = BrandMutedText)
                                    }
                                }
                                Switch(
                                    checked = !viewModel.isMicMuted,
                                    onCheckedChange = { viewModel.isMicMuted = !it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = BrandRed,
                                        checkedTrackColor = BrandRed.copy(alpha = 0.3f)
                                    )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.FilterFrames, contentDescription = "Fidelity filter")
                                    Column {
                                        Text("Telecast High-Fidelity Filter", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        Text("Imbues classic retro red studio color filter", fontSize = 11.sp, color = BrandMutedText)
                                    }
                                }
                                Switch(
                                    checked = viewModel.isCameraEnabled,
                                    onCheckedChange = { viewModel.isCameraEnabled = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = BrandRed,
                                        checkedTrackColor = BrandRed.copy(alpha = 0.3f)
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // START ON AIR ACTION
                    Button(
                        onClick = {
                            viewModel.startLiveStream(
                                title = streamTopicInput.ifBlank { selectedScript?.title ?: "Live Segment Broadcaster" },
                                newsScript = selectedScript
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("submit_onair_start_stream"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandRed,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Podcasts, contentDescription = "ON AIR TRIGGER")
                            Text(
                                "START BROADCAST (GO ON AIR)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }
            } else {
                // ACTIVE BROADCAST ON-AIR LIVE STUDIO MOCK
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. LIVE STUDIO VIEWPORT SCREEN
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.Black)
                            .border(2.dp, BrandRed, RoundedCornerShape(24.dp))
                    ) {
                        // Simulated Camera Feed Graphics background
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (viewModel.isCameraEnabled) Color(0xFF1B0707) else Color(0xFF111115)
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Video Overlays headers
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Red flashing "ON AIR" badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BrandRed)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(Color.White)
                                        )
                                        Text(
                                            "ON AIR LIVE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White
                                            )
                                        )
                                    }
                                }

                                // Viewers Density count
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = "Viewers",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            "${viewModel.currentViewersCount} WATCHING",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                    }
                                }
                            }

                            // Middle audio waveform or flash alerts
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (viewModel.flashAlertMessage != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(BrandRed, RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            "🚨 FLASH HEADLINE: ${viewModel.flashAlertMessage}",
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else {
                                    // Animated looking equalizer waves
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        repeat(12) { ind ->
                                            val waveHeight = if (viewModel.isMicMuted) 4.dp else {
                                                (2.dp + (15.dp * (ind % 4 + 1) * (Random.nextFloat() + 0.3f)))
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height(waveHeight)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(if (viewModel.isMicMuted) Color.Gray else BrandRed)
                                            )
                                        }
                                    }
                                }
                            }

                            // Footer tickers or bottom layout overlays
                            Column {
                                Text(
                                    text = viewModel.liveStreamTitle.uppercase(),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${viewModel.channelName} • Anchor Team",
                                        fontSize = 10.sp,
                                        color = Color.LightGray
                                    )
                                    // Timer formatted MM:SS
                                    val minutes = viewModel.liveDurationSeconds / 60
                                    val seconds = viewModel.liveDurationSeconds % 60
                                    Text(
                                        text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // 2. LIVE METRICS SPEEDOMETERS DECK
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabelMetricBadge(
                            label = "Gained",
                            value = "+${viewModel.subscribersGainedSession} SUB",
                            bg = BrandAccentBlue,
                            modifier = Modifier.weight(1f)
                        )
                        LabelMetricBadge(
                            label = "Likes",
                            value = "${viewModel.likesCountSession}",
                            bg = BrandAccentPurple,
                            modifier = Modifier.weight(1f)
                        )
                        LabelMetricBadge(
                            label = "Comments",
                            value = "${viewModel.commentsCountSession}",
                            bg = BrandLightMuted,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 3. FLASH INTERACTIVE HEADLINE ALERTER
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
                        border = BorderStroke(1.dp, BrandDarkNeutral.copy(alpha = 0.08f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = flashHeadlineInput,
                                onValueChange = { flashHeadlineInput = it },
                                placeholder = { Text("Alert breaking news ticker text...", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandRed,
                                    focusedLabelColor = BrandRed,
                                    unfocusedContainerColor = BrandWhite,
                                    focusedContainerColor = BrandWhite
                                )
                            )

                            Button(
                                onClick = {
                                    if (flashHeadlineInput.isNotBlank()) {
                                        viewModel.triggerLiveFlashAlert(flashHeadlineInput)
                                        flashHeadlineInput = ""
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("flash_headline_trigger")
                            ) {
                                Text("FLASH ALERT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // 4. LIVE ENGAGEMENT CHAT BUFFER FEED
                    Text(
                        "LIVE CHAT ENGAGEMENT STREAM",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = BrandDarkNeutral
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(BrandLightMuted, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        reverseLayout = true // Chat logs display most recent at bottom
                    ) {
                        if (commentsFeed.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillParentMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Stream has started. Waiting for public audience flow...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BrandMutedText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(commentsFeed, key = { it.id }) { comment ->
                                ChatRowItem(comment = comment)
                            }
                        }
                    }

                    // 5. RAPID CLOSE / MUTING ACTIONS ROW
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.isMicMuted = !viewModel.isMicMuted },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (viewModel.isMicMuted) BrandLightMuted else BrandAccentBlue)
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (viewModel.isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Mic toggle",
                                tint = BrandDarkNeutral
                            )
                        }

                        IconButton(
                            onClick = { viewModel.isCameraEnabled = !viewModel.isCameraEnabled },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (viewModel.isCameraEnabled) BrandAccentPurple else BrandLightMuted)
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (viewModel.isCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                                contentDescription = "Filter toggle",
                                tint = BrandDarkNeutral
                            )
                        }

                        // Big Close Button
                        Button(
                            onClick = { viewModel.endLiveStream() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("submit_onair_end_stream"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandDarkNeutral),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.StopCircle, contentDescription = "End")
                                Text("END LIVE TELECAST", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LabelMetricBadge(
    label: String,
    value: String,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(label.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BrandDarkNeutral.copy(alpha = 0.6f))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = BrandDarkNeutral)
        }
    }
}

@Composable
fun ChatRowItem(comment: CommentItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Simple avatar icon circle
        val avatarColor = when (comment.colors) {
            0 -> Color(0xFFE57373)
            1 -> Color(0xFF81C784)
            2 -> Color(0xFF64B5F6)
            3 -> Color(0xFFFFD54F)
            4 -> Color(0xFFBA68C8)
            else -> BrandMutedText
        }

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(avatarColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                comment.sender.take(1).uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = comment.sender,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = BrandDarkNeutral
                )
                Text(
                    text = comment.timestamp,
                    fontSize = 9.sp,
                    color = BrandMutedText
                )
            }
            Text(
                text = comment.message,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = BrandDarkNeutral.copy(alpha = 0.85f),
                    lineHeight = 15.sp
                )
            )
        }
    }
}
