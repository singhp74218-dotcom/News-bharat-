package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NewsViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeleprompterScreen(
    scriptId: Int,
    viewModel: NewsViewModel,
    onNavigateBack: () -> Unit
) {
    val scriptsList by viewModel.scripts.collectAsState()
    val activeScript = scriptsList.find { it.id == scriptId }
    val scope = rememberCoroutineScope()

    val scrollState = rememberScrollState()
    var isAutoScrolling by remember { mutableStateOf(false) }
    var scrollSpeed by remember { mutableStateOf(4) } // arbitrary speed multiplier (1 to 10)
    var textFontSize by remember { mutableStateOf(viewModel.teleprompterFontSizeSps) }

    // Auto-scroll logic loop
    LaunchedEffect(isAutoScrolling, scrollSpeed) {
        if (isAutoScrolling) {
            while (isActive) {
                val delayTime = when (scrollSpeed) {
                    1 -> 150L
                    2 -> 110L
                    3 -> 80L
                    4 -> 60L
                    5 -> 45L
                    6 -> 32L
                    7 -> 22L
                    8 -> 15L
                    9 -> 10L
                    10 -> 6L
                    else -> 60L
                }
                delay(delayTime)

                if (scrollState.value < scrollState.maxValue) {
                    scrollState.scrollTo(scrollState.value + 1)
                } else {
                    isAutoScrolling = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TELEPROMPTER GLASS",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                        Text(
                            text = activeScript?.title ?: "No Script Loaded",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.LightGray)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandDarkNeutral
                )
            )
        },
        containerColor = Color(0xFF0C0C0E) // Distraction-free pitch black/dark mode
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (activeScript == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Script not found. Please back out and retry.",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Script typography window
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                                .padding(vertical = 40.dp)
                        ) {
                            // Clear instructions header
                            Text(
                                text = "=== TELEPROMPTER READ VIEW (FOCUS) ===",
                                color = BrandRed,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 11.sp,
                                    letterSpacing = 2.sp
                                ),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                                textAlign = TextAlign.Center
                            )

                            // Raw parsed block
                            Text(
                                text = activeScript.body,
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = textFontSize.sp,
                                    lineHeight = (textFontSize * 1.45).sp,
                                    color = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(180.dp)) // generous trailing spacing so the text scroll can peak at top
                        }

                        // Top & Bottom gradient shadows to simulate teleprompter glass reflection limits
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                        colors = listOf(Color(0xFF0C0C0E), Color.Transparent)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xFF0C0C0E))
                                    )
                                )
                        )
                    }

                    // Bottom Floating Glass Controllers
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                        colors = CardDefaults.cardColors(containerColor = BrandDarkNeutral),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Text Size & Auto Scroll Speed sliders
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Text Size Controller
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("TEXT SIZE", style = TextStyle_ControlHeader, color = Color.LightGray)
                                        Text("${textFontSize.toInt()} SP", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        IconButton(onClick = { textFontSize = (textFontSize - 2f).coerceAtLeast(14f) }) {
                                            Icon(imageVector = Icons.Default.TextFormat, contentDescription = "Smaller", tint = Color.White)
                                        }
                                        Slider(
                                            value = textFontSize,
                                            onValueChange = { textFontSize = it },
                                            valueRange = 14f..48f,
                                            modifier = Modifier.weight(1f),
                                            colors = SliderDefaults.colors(
                                                thumbColor = BrandRed,
                                                activeTrackColor = BrandRed,
                                                inactiveTrackColor = Color.DarkGray
                                            )
                                        )
                                        IconButton(onClick = { textFontSize = (textFontSize + 2f).coerceAtMost(48f) }) {
                                            Icon(imageVector = Icons.Default.TextFields, contentDescription = "Bigger", tint = Color.White)
                                        }
                                    }
                                }

                                // Scroll Speed Controller
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("SCROLL SPEED", style = TextStyle_ControlHeader, color = Color.LightGray)
                                        Text("LVL $scrollSpeed", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        IconButton(onClick = { scrollSpeed = (scrollSpeed - 1).coerceAtLeast(1) }) {
                                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Slower", tint = Color.White)
                                        }
                                        Slider(
                                            value = scrollSpeed.toFloat(),
                                            onValueChange = { scrollSpeed = it.toInt() },
                                            valueRange = 1f..10f,
                                            modifier = Modifier.weight(1f),
                                            colors = SliderDefaults.colors(
                                                thumbColor = BrandRed,
                                                activeTrackColor = BrandRed,
                                                inactiveTrackColor = Color.DarkGray
                                            )
                                        )
                                        IconButton(onClick = { scrollSpeed = (scrollSpeed + 1).coerceAtMost(10) }) {
                                            Icon(imageVector = Icons.Default.Add, contentDescription = "Faster", tint = Color.White)
                                        }
                                    }
                                }
                            }

                            Divider(color = Color.DarkGray, thickness = 1.dp)

                            // Main Play/Pause Actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Manual scrolling indicators
                                TextButton(
                                    onClick = {
                                        isAutoScrolling = false
                                        viewModel.teleprompterFontSizeSps = textFontSize // Cache sizing
                                    }
                                ) {
                                    Text("PAUSE SCROLL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }

                                // PLAY BUTTON
                                Button(
                                    onClick = { isAutoScrolling = !isAutoScrolling },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isAutoScrolling) Color.White else BrandRed,
                                        contentColor = if (isAutoScrolling) BrandDarkNeutral else Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .width(180.dp)
                                        .testTag("prompter_play_pause")
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isAutoScrolling) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Trigger playback",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (isAutoScrolling) "PAUSE SPEED" else "START SCROLL",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        )
                                    }
                                }

                                // Reset to top trigger
                                IconButton(
                                    onClick = {
                                        isAutoScrolling = false
                                        scope.launch {
                                            scrollState.scrollTo(0)
                                        }
                                    },
                                    modifier = Modifier.clip(CircleShape).background(Color.DarkGray).size(36.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.VerticalAlignTop, contentDescription = "Scroll to top", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val TextStyle_ControlHeader = androidx.compose.ui.text.TextStyle(
    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 11.sp,
    letterSpacing = 1.sp
)
