package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NewsViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeScreen(
    viewModel: NewsViewModel,
    onNavigateBack: () -> Unit
) {
    var brandName by remember { mutableStateOf(viewModel.channelName) }
    var reporterList by remember { mutableStateOf(viewModel.channelAnchors) }
    var baseSubs by remember { mutableStateOf(viewModel.baseSubscribersCount.toString()) }

    var showSavedAlert by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "STUDIO PREFERENCES",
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
            // Profile banner avatar
            Card(
                colors = CardDefaults.cardColors(containerColor = BrandDarkNeutral),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(BrandRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Adjust,
                            contentDescription = "Logo Profile",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Column {
                        Text(
                            text = brandName.uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            lineHeight = 22.sp
                        )
                        Text(
                            text = "Original Broadcasting License Studio",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Edit Properties
            Text(
                "IDENTITY CONFIGURATOR",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                ),
                color = BrandDarkNeutral
            )

            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("Channel Brand Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brand_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandRed,
                    focusedLabelColor = BrandRed
                )
            )

            OutlinedTextField(
                value = reporterList,
                onValueChange = { reporterList = it },
                label = { Text("Anchor & Reporter Initials (Comma separated)") },
                placeholder = { Text("E.g. RJ, AK, SP, TR") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandRed,
                    focusedLabelColor = BrandRed
                )
            )

            OutlinedTextField(
                value = baseSubs,
                onValueChange = { baseSubs = it },
                label = { Text("Baseline Subscriber Count") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandRed,
                    focusedLabelColor = BrandRed
                )
            )

            // Save confirmation action
            Button(
                onClick = {
                    viewModel.channelName = brandName.ifBlank { "BHARAT NEWS" }
                    viewModel.channelAnchors = reporterList.ifBlank { "RJ, AK" }
                    viewModel.baseSubscribersCount = baseSubs.toIntOrNull() ?: 14200
                    showSavedAlert = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_me_preferences"),
                colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("SAVE PROFILE DETAILS", fontWeight = FontWeight.Black)
            }

            if (showSavedAlert) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BrandAccentBlue),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Saved", tint = BrandDarkNeutral)
                        Text(
                            "Channel Identity updated successfully across all dashboards!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = BrandDarkNeutral
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // AI Studio Secrets Guide warning
            Card(
                colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
                border = BorderStroke(1.dp, BrandDarkNeutral.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Security Guide",
                            tint = BrandRed
                        )
                        Text(
                            "API KEY SECURITY COMPLIANCE",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = BrandDarkNeutral
                        )
                    }

                    Text(
                        text = "This application integrates Direct REST API calls to the Google Gemini-3.5 Generative model on first-party devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandMutedText
                    )
                    Text(
                        text = "To authorize Gemini, input your GEMINI_API_KEY inside the Secrets panel of Google AI Studio. Note that we store credentials in local storage configurations securely inside build runtime configurations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandDarkNeutral,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Standard caution regarding extraction
                    Text(
                        text = "*Security Warning: I have included your API keys in the generated APK file for this prototype. Please be aware that Android APKs can be easily decompiled, and these keys can be extracted by anyone who has access to the file. Do not share this APK file publicly or with unauthorized individuals to prevent potential misuse.",
                        fontSize = 9.sp,
                        color = BrandMutedText,
                        lineHeight = 12.sp
                    )
                }
            }
        }
    }
}
