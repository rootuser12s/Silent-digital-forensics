package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberCard
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusTag
import com.example.ui.components.VoiceAssistantDialog
import com.example.viewmodel.ForensicsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ForensicsViewModel,
    onNavigate: (String) -> Unit
) {
    val projects by viewModel.allProjects.collectAsState()
    val notes by viewModel.allNotes.collectAsState()
    val topics by viewModel.allTopics.collectAsState()
    val tools by viewModel.allTools.collectAsState()
    val reports by viewModel.allReports.collectAsState()
    val files by viewModel.allFiles.collectAsState()

    var showVoiceDialog by remember { mutableStateOf(false) }
    var aiPromptInput by remember { mutableStateOf("") }

    if (showVoiceDialog) {
        VoiceAssistantDialog(
            onDismiss = { showVoiceDialog = false },
            onCommandExecuted = { result ->
                showVoiceDialog = false
                if (result.matchedRoute == "search") {
                    viewModel.updateSearchQuery(result.searchQuery)
                    onNavigate("search")
                } else {
                    onNavigate(result.matchedRoute)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero / Executive Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(20.dp)) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Security,
                                            contentDescription = "Shield",
                                            tint = Color.Black,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "SILENT FORENSICS",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Personal Cybersecurity & Forensics Workspace",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showVoiceDialog = true },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice Command",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "⚡ Authorized Educational Lab Environment",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676),
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Track investigations, study OSINT & forensics artifacts, analyze PCAP headers, and master defensive cybersecurity tactics.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Search Bar
        item {
            OutlinedTextField(
                value = aiPromptInput,
                onValueChange = { aiPromptInput = it },
                placeholder = { Text("Ask Silent Forensics AI or search lab docs...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = "AI",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    Row {
                        IconButton(onClick = {
                            if (aiPromptInput.isNotBlank()) {
                                viewModel.sendAiPrompt(aiPromptInput)
                                aiPromptInput = ""
                                onNavigate("ai_assistant")
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Ask AI",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = {
                            if (aiPromptInput.isNotBlank()) {
                                viewModel.updateSearchQuery(aiPromptInput)
                                onNavigate("search")
                            } else {
                                onNavigate("search")
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate("search") },
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                singleLine = true
            )
        }

        // Metrics Overview
        item {
            SectionTitle(title = "Workspace Metrics", icon = Icons.Default.Assignment)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val stats = listOf(
                    Triple("Learning Topics", "${topics.size} Modules", Icons.Default.School) to "learning_hub",
                    Triple("Tool Catalog", "${tools.size} Reference Tools", Icons.Default.Build) to "tools",
                    Triple("Active Projects", "${projects.size} Investigations", Icons.Default.FolderSpecial) to "projects",
                    Triple("Lab Notes", "${notes.size} Documentation", Icons.Default.Note) to "notes",
                    Triple("Evidence Files", "${files.size} Artifacts", Icons.Default.Folder) to "files",
                    Triple("Reports", "${reports.size} PTES Briefs", Icons.Default.BugReport) to "report_create"
                )
                items(stats) { (info, route) ->
                    val (title, count, icon) = info
                    CyberCard(
                        modifier = Modifier.width(160.dp),
                        onClick = { onNavigate(route) },
                        accentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Column {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = count,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Quick Launch Utilities
        item {
            SectionTitle(title = "Forensic & Security Workbench", icon = Icons.Default.Build)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val utils = listOf(
                    Triple("Hash Utility", "MD5 / SHA-256", "hash_utility"),
                    Triple("Encodings", "Base64 / Hex", "encoding_utility"),
                    Triple("Network Tools", "DNS / SSL / WHOIS", "network_utility"),
                    Triple("APK Inspector", "Permissions / Manifest", "apk_viewer")
                )
                utils.take(2).forEach { (name, sub, route) ->
                    CyberCard(
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(route) }
                    ) {
                        Column {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = sub,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val utils = listOf(
                    Triple("Network Tools", "DNS / SSL / WHOIS", "network_utility"),
                    Triple("APK Inspector", "Permissions / Manifest", "apk_viewer")
                )
                utils.forEach { (name, sub, route) ->
                    CyberCard(
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(route) }
                    ) {
                        Column {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = sub,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Daily Study Challenge & Recent Notes
        item {
            SectionTitle(
                title = "Recent Lab Notes",
                icon = Icons.Default.Note,
                trailingContent = {
                    Text(
                        text = "View All (${notes.size})",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigate("notes") }
                    )
                }
            )
        }

        val recentNotes = notes.take(3)
        if (recentNotes.isEmpty()) {
            item {
                CyberCard {
                    Text("No lab notes recorded yet. Click 'Notes' to start documenting.")
                }
            }
        } else {
            items(recentNotes) { note ->
                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigate("note_edit/${note.id}") }
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            StatusTag(status = note.folder)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (note.tags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "🏷️ ${note.tags}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Active Lab Projects
        item {
            SectionTitle(
                title = "Active Lab Investigations",
                icon = Icons.Default.FolderSpecial,
                trailingContent = {
                    Text(
                        text = "View All (${projects.size})",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigate("projects") }
                    )
                }
            )
        }

        val recentProjects = projects.take(2)
        if (recentProjects.isEmpty()) {
            item {
                CyberCard {
                    Text("No projects configured. Click 'Projects' to create a lab workspace.")
                }
            }
        } else {
            items(recentProjects) { proj ->
                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigate("project_detail/${proj.id}") },
                    accentColor = Color(0xFF00E676)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = proj.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusTag(status = proj.status)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = proj.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🎯 Target Scope: ${proj.targetScope}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "⏳ ${proj.deadline}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Footer Note
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "All forensic logs, hashes, and project notes are locally encrypted in your SQLite vault.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
