package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LiveSessionLog
import com.example.ui.NewsViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: NewsViewModel,
    onNavigateBack: () -> Unit
) {
    val logsList by viewModel.sessionLogs.collectAsState()

    // Aggregates
    val totalBroadcasts = logsList.size
    val totalSubsGained = logsList.sumOf { it.subscribersGained }
    val totalLikes = logsList.sumOf { it.likesCount }
    val maxPeakViewers = logsList.maxOfOrNull { it.peakViewers } ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ANALYTICS & REPORTS",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Summary Cards Overview Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatsMiniCard(
                    title = "TELECASTS",
                    value = "$totalBroadcasts",
                    color = BrandDarkNeutral,
                    modifier = Modifier.weight(1f)
                )

                StatsMiniCard(
                    title = "NEW SUBS",
                    value = "+$totalSubsGained",
                    color = BrandRed,
                    modifier = Modifier.weight(1f)
                )

                StatsMiniCard(
                    title = "PEAK WATCH",
                    value = "$maxPeakViewers",
                    color = Color(0xFF3F51B5),
                    modifier = Modifier.weight(1f)
                )
            }

            // Gorgeous Live Peaks Trend graph using Jetpack Compose Native Canvas!
            Card(
                colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "BROADCASTER VISUAL PERFORMANCE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = BrandDarkNeutral
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Showing peak viewer numbers mapped over past 8 broadcast records",
                        fontSize = 11.sp,
                        color = BrandMutedText
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Draw the custom Canvas chart line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.dp, BrandDarkNeutral.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        if (logsList.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Schedule simulated live telecasts to populate graph logs!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandMutedText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            // Render Chart drawing
                            val samplePeaksList = logsList.map { it.peakViewers.toFloat() }.reversed().takeLast(8)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                if (samplePeaksList.size < 2) {
                                    // Single dot rendering
                                    drawCircle(
                                        color = BrandRed,
                                        radius = 6f,
                                        center = Offset(size.width / 2, size.height / 2)
                                    )
                                } else {
                                    val maxPeak = (samplePeaksList.maxOrNull() ?: 100f).coerceAtLeast(1f)
                                    val spacing = size.width / (samplePeaksList.size - 1)

                                    val path = Path()
                                    samplePeaksList.forEachIndexed { index, peak ->
                                        // Calculate inverted coordinates
                                        val x = index * spacing
                                        val y = size.height - (peak / maxPeak * (size.height * 0.8f))

                                        if (index == 0) {
                                            path.moveTo(x, y)
                                        } else {
                                            path.lineTo(x, y)
                                        }

                                        // Highlight coordinate dots
                                        drawCircle(
                                            color = BrandDarkNeutral,
                                            radius = 4f,
                                            center = Offset(x, y)
                                        )
                                    }

                                    // Draw line curves
                                    drawPath(
                                        path = path,
                                        color = BrandRed,
                                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Historical Columns
            Text(
                "COMPLETED LIVE LOGS & STATISTICS",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                ),
                color = BrandDarkNeutral
            )

            if (logsList.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No past stream schedules recorded. Go live to monitor logs!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandMutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Listpast results
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    logsList.forEach { log ->
                        HistoricLogCard(log = log, onDelete = { viewModel.deleteSessionLog(log.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun StatsMiniCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
        border = BorderStroke(1.dp, BrandDarkNeutral.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = BrandMutedText
            )
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
        }
    }
}

@Composable
fun HistoricLogCard(
    log: LiveSessionLog,
    onDelete: () -> Unit
) {
    val sdf = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
    val formattedDate = sdf.format(Date(log.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
        border = BorderStroke(1.dp, BrandDarkNeutral.copy(alpha = 0.06f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = log.title,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = BrandDarkNeutral,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formattedDate,
                        fontSize = 10.sp,
                        color = BrandMutedText
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Delete log",
                        tint = BrandRed.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats breakdown grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatsMiniIndicator(header = "Duration", dataValue = "${log.durationSeconds}s")
                StatsMiniIndicator(header = "Peak Watch", dataValue = "${log.peakViewers}")
                StatsMiniIndicator(header = "Gained", dataValue = "+${log.subscribersGained} sub")
                StatsMiniIndicator(header = "Retention", dataValue = String.format(Locale.US, "%.1f%%", log.avgRetention))
            }
        }
    }
}

@Composable
fun StatsMiniIndicator(
    header: String,
    dataValue: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(header.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = BrandMutedText)
        Spacer(modifier = Modifier.height(2.dp))
        Text(dataValue, fontSize = 12.sp, fontWeight = FontWeight.Black, color = BrandDarkNeutral)
    }
}
