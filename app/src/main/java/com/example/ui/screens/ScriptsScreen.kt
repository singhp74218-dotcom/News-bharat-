package com.example.ui.screens

import java.util.Date
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NewsScript
import com.example.ui.NewsViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptsScreen(
    viewModel: NewsViewModel,
    onNavigateToTeleprompter: (scriptId: Int) -> Unit,
    onNavigateToLiveWithScript: (scriptId: Int) -> Unit
) {
    var showCreatorDialog by remember { mutableStateOf(false) }
    var showGeminiCreatorDialog by remember { mutableStateOf(false) }

    val scriptsList by viewModel.scripts.collectAsState()

    var manualTitle by remember { mutableStateOf("") }
    var manualBody by remember { mutableStateOf("") }
    var manualCategory by remember { mutableStateOf("BREAKING") }
    var manualLanguage by remember { mutableStateOf("Hinglish") }

    var geminiTopic by remember { mutableStateOf("") }
    var geminiCategory by remember { mutableStateOf("BREAKING") }
    var geminiLanguage by remember { mutableStateOf("Hinglish") }
    var geminiDirectives by remember { mutableStateOf("Anchor script, keep it dramatic and loud!") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SCRIPTING ROOM",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = BrandDarkNeutral
                    )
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
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Creators Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gemini Editor
                Button(
                    onClick = { showGeminiCreatorDialog = true },
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp)
                        .testTag("gemini_creator_trigger"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Gemini",
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "AI SCRIPT GENERATOR",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Manual Draft
                OutlinedButton(
                    onClick = {
                        manualTitle = ""
                        manualBody = ""
                        showCreatorDialog = true
                    },
                    modifier = Modifier
                        .weight(0.8f)
                        .height(52.dp)
                        .testTag("manual_creator_trigger"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = BrandDarkNeutral
                    ),
                    border = BorderStroke(2.dp, BrandDarkNeutral),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Write draft",
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "DRAFT SCRIPT",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            // Scripts Feed Display
            if (scriptsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Empty Scripts",
                            tint = BrandDarkNeutral.copy(alpha = 0.3f),
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            "No news scripts found",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = BrandDarkNeutral.copy(alpha = 0.7f)
                            )
                        )
                        Text(
                            "Tap AI SCRIPT GENERATOR to get instant stories in Hindi or English, or write a custom live outline manually!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandMutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(scriptsList, key = { it.id }) { script ->
                        ScriptItemCard(
                            script = script,
                            onTeleprompterClick = { onNavigateToTeleprompter(script.id) },
                            onLiveClick = { onNavigateToLiveWithScript(script.id) },
                            onDeleteClick = { viewModel.deleteScript(script.id) }
                        )
                    }
                }
            }
        }

        // --- MANUALLY WRITE SCRIPT SHEET/DIALOG ---
        if (showCreatorDialog) {
            AlertDialog(
                onDismissRequest = { showCreatorDialog = false },
                containerColor = BrandPaperBg,
                textContentColor = BrandDarkNeutral,
                title = {
                    Text(
                        "DRAFT CHANNELS SCRIPT",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black)
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = manualTitle,
                            onValueChange = { manualTitle = it },
                            label = { Text("Script Title / Headline") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandRed,
                                focusedLabelColor = BrandRed
                            )
                        )

                        // Lang & Category Selectors
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            var showCatDropdown by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { showCatDropdown = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Vibe: $manualCategory")
                                }
                                DropdownMenu(
                                    expanded = showCatDropdown,
                                    onDismissRequest = { showCatDropdown = false }
                                ) {
                                    listOf("BREAKING", "POLITICS", "BUSINESS", "SPORTS", "ENTERTAINMENT").forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat) },
                                            onClick = {
                                                manualCategory = cat
                                                showCatDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            var showLangDropdown by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { showLangDropdown = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Lang: $manualLanguage")
                                }
                                DropdownMenu(
                                    expanded = showLangDropdown,
                                    onDismissRequest = { showLangDropdown = false }
                                ) {
                                    listOf("Hindi", "English", "Hinglish").forEach { lang ->
                                        DropdownMenuItem(
                                            text = { Text(lang) },
                                            onClick = {
                                                manualLanguage = lang
                                                showLangDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = manualBody,
                            onValueChange = { manualBody = it },
                            label = { Text("Script / News Outline Content") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            maxLines = 15,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandRed,
                                focusedLabelColor = BrandRed
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (manualTitle.isNotBlank()) {
                                viewModel.saveScript(
                                    title = manualTitle,
                                    body = manualBody,
                                    category = manualCategory,
                                    language = manualLanguage
                                )
                                showCreatorDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandDarkNeutral)
                    ) {
                        Text("SAVE SCRIPT")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreatorDialog = false }) {
                        Text("CANCEL", color = BrandRed)
                    }
                }
            )
        }

        // --- GEMINI SCRIPT WRITING GENERATOR DIALOG ---
        if (showGeminiCreatorDialog) {
            AlertDialog(
                onDismissRequest = { showGeminiCreatorDialog = false },
                containerColor = BrandPaperBg,
                textContentColor = BrandDarkNeutral,
                title = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Gemini", tint = BrandRed)
                        Text(
                            "GEMINI AI EDITOR",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (viewModel.isGeneratingScript) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(color = BrandRed)
                                    Text(
                                        "Generative Engine: Writing script...",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        } else if (viewModel.lastError.isNotEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEEBEE)),
                                modifier = Modifier.fillMaxWidth().padding(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "Generation Error",
                                        fontWeight = FontWeight.Bold,
                                        color = BrandRed,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        viewModel.lastError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandDarkNeutral
                                    )
                                }
                            }
                        }

                        if (!viewModel.isGeneratingScript && viewModel.generatedScriptResult.isNotEmpty()) {
                            Text(
                                "Generated Script:",
                                fontWeight = FontWeight.Bold,
                                color = BrandRed
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .background(BrandLightMuted, shape = RoundedCornerShape(8.dp))
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                Text(
                                    viewModel.generatedScriptResult,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        if (!viewModel.isGeneratingScript) {
                            OutlinedTextField(
                                value = geminiTopic,
                                onValueChange = { geminiTopic = it },
                                label = { Text("Topic of news / Brief pointers") },
                                placeholder = { Text("E.g. Lunar landing by ISRO, local tech startup funding boom") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandRed,
                                    focusedLabelColor = BrandRed
                                )
                            )

                            // Dual selectors
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                var showGemCatDropdown by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { showGemCatDropdown = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Vibe: $geminiCategory")
                                    }
                                    DropdownMenu(
                                        expanded = showGemCatDropdown,
                                        onDismissRequest = { showGemCatDropdown = false }
                                    ) {
                                        listOf("BREAKING", "POLITICS", "BUSINESS", "SPORTS", "ENTERTAINMENT").forEach { cat ->
                                            DropdownMenuItem(
                                                text = { Text(cat) },
                                                onClick = {
                                                    geminiCategory = cat
                                                    showGemCatDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }

                                var showGemLangDropdown by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { showGemLangDropdown = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Lang: $geminiLanguage")
                                    }
                                    DropdownMenu(
                                        expanded = showGemLangDropdown,
                                        onDismissRequest = { showGemLangDropdown = false }
                                    ) {
                                        listOf("Hindi", "English", "Hinglish").forEach { lang ->
                                            DropdownMenuItem(
                                                text = { Text(lang) },
                                                onClick = {
                                                    geminiLanguage = lang
                                                    showGemLangDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = geminiDirectives,
                                onValueChange = { geminiDirectives = it },
                                label = { Text("Special Directives (Anchor Tone/Vibe)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandRed,
                                    focusedLabelColor = BrandRed
                                )
                            )
                        }
                    }
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!viewModel.isGeneratingScript && viewModel.generatedScriptResult.isNotEmpty()) {
                            Button(
                                onClick = {
                                    viewModel.saveScript(
                                        title = geminiTopic.ifBlank { "Gemini Story - ${Date().time / 1000}" },
                                        body = viewModel.generatedScriptResult,
                                        category = geminiCategory,
                                        language = geminiLanguage
                                    )
                                    viewModel.generatedScriptResult = ""
                                    geminiTopic = ""
                                    showGeminiCreatorDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                            ) {
                                Text("SAVE TO SCRIPTS")
                            }
                        }

                        if (!viewModel.isGeneratingScript) {
                            Button(
                                onClick = {
                                    if (geminiTopic.isNotBlank()) {
                                        viewModel.requestScriptFromGemini(
                                            topic = geminiTopic,
                                            category = geminiCategory,
                                            language = geminiLanguage,
                                            extraDirectives = geminiDirectives
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandDarkNeutral)
                            ) {
                                Text(if (viewModel.generatedScriptResult.isNotEmpty()) "RE-GENERATE AI" else "WRITE WITH AI")
                            }
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            viewModel.generatedScriptResult = ""
                            showGeminiCreatorDialog = false
                        }
                    ) {
                        Text("CLOSE", color = BrandRed)
                    }
                }
            )
        }
    }
}

@Composable
fun ScriptItemCard(
    script: NewsScript,
    onTeleprompterClick: () -> Unit,
    onLiveClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BrandLightMuted),
        border = BorderStroke(1.dp, BrandDarkNeutral.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Label & Language Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Highlight
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (script.category.uppercase()) {
                                "BREAKING" -> BrandRed
                                "POLITICS" -> Color(0xFF3F51B5)
                                "BUSINESS" -> Color(0xFF009688)
                                "SPORTS" -> Color(0xFF4CAF50)
                                else -> BrandDarkNeutral
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = script.category.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            color = Color.White
                        )
                    )
                }

                Text(
                    text = script.language.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = BrandMutedText
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = script.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandDarkNeutral
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Body snippet
            Text(
                text = script.body,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = BrandDarkNeutral.copy(alpha = 0.7f),
                    lineHeight = 18.sp
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(18.dp))

            Divider(color = BrandDarkNeutral.copy(alpha = 0.08f), thickness = 1.dp)

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Deck Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Actions
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onTeleprompterClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandDarkNeutral,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Slideshow, contentDescription = "Teleprompter", modifier = Modifier.size(14.dp))
                            Text(
                                "PROMPTER",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onLiveClick,
                        border = BorderStroke(1.5.dp, BrandRed),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRed),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = "Go Live", modifier = Modifier.size(14.dp))
                            Text(
                                "GO LIVE",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp, fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }

                // Delete Icon Trigger
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Script",
                        tint = BrandRed.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
