package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CommandBlock
import com.example.ui.components.CyberCard
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusTag
import com.example.viewmodel.ForensicsViewModel
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailScreen(
    topicId: Int,
    viewModel: ForensicsViewModel,
    onBack: () -> Unit
) {
    val topics by viewModel.allTopics.collectAsState()
    val topic = topics.find { it.id == topicId }

    if (topic == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Module #$topicId not found in lab vault.")
        }
        return
    }

    var personalNotes by remember(topic.notes) { mutableStateOf(topic.notes) }
    var notesSaved by remember { mutableStateOf(false) }

    // Parse Practice Exercises JSON
    val exercises = remember(topic.practiceExercises) {
        val list = mutableStateListOf<Pair<String, Boolean>>()
        try {
            if (topic.practiceExercises.startsWith("[")) {
                val arr = JSONArray(topic.practiceExercises)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    list.add(obj.optString("text", "Exercise $i") to obj.optBoolean("isChecked", false))
                }
            } else if (topic.practiceExercises.isNotBlank()) {
                list.add(topic.practiceExercises to false)
            }
        } catch (e: Exception) {
            list.add("Complete lab review and verify command output." to false)
        }
        list
    }

    // Parse Interview Questions JSON
    val qaList = remember(topic.interviewQuestions) {
        val list = mutableListOf<Pair<String, String>>()
        try {
            if (topic.interviewQuestions.startsWith("[")) {
                val arr = JSONArray(topic.interviewQuestions)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    list.add(obj.optString("question", "Question?") to obj.optString("answer", "Answer details here."))
                }
            } else if (topic.interviewQuestions.isNotBlank()) {
                list.add("What is the core takeaway of this module?" to topic.interviewQuestions)
            }
        } catch (e: Exception) {
            list.add("How does this apply to real SOC triage?" to "It enables systematic verification of evidence integrity.")
        }
        list
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = topic.category,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleTopicBookmark(topic) }) {
                        Icon(
                            imageVector = if (topic.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (topic.isBookmarked) Color(0xFFFF9100) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title & Status Card
            item {
                CyberCard(accentColor = MaterialTheme.colorScheme.primary) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusTag(status = topic.difficultyLevel)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (topic.isCompleted) Color(0xFF00E676).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { viewModel.toggleTopicCompleted(topic) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (topic.isCompleted) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                        contentDescription = null,
                                        tint = if (topic.isCompleted) Color(0xFF00E676) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (topic.isCompleted) "Module Completed" else "Mark as Completed",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (topic.isCompleted) Color(0xFF00E676) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = topic.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Why It Exists & Where Used
            item {
                SectionTitle(title = "Forensic & Security Context", icon = Icons.Default.Info)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CyberCard(modifier = Modifier.weight(1f)) {
                        Column {
                            Text(
                                text = "❓ Why It Exists",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = topic.whyItExists.ifBlank { "Core defense mechanism." },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    CyberCard(modifier = Modifier.weight(1f)) {
                        Column {
                            Text(
                                text = "📍 Where Used",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF00E676)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = topic.whereUsed.ifBlank { "SOC operations & auditing." },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Real-World Examples
            if (topic.examples.isNotBlank()) {
                item {
                    SectionTitle(title = "Real-World Lab Application", icon = Icons.Default.LibraryBooks)
                    CyberCard {
                        Text(
                            text = topic.examples,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Interactive Command Block
            if (topic.commonCommands.isNotBlank()) {
                item {
                    SectionTitle(title = "Reference Terminal Commands", icon = Icons.Default.Terminal)
                    CommandBlock(commandText = topic.commonCommands, label = "Forensic / CLI Syntax")
                }
            }

            // Practice Exercises Checklist
            if (exercises.isNotEmpty()) {
                item {
                    SectionTitle(title = "Lab Practice Exercises", icon = Icons.Default.School)
                    CyberCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            exercises.forEachIndexed { idx, pair ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            exercises[idx] = pair.first to !pair.second
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (pair.second) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                        contentDescription = null,
                                        tint = if (pair.second) Color(0xFF00E676) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = pair.first,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (pair.second) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (pair.second) FontWeight.Normal else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interview & Technical Assessment Q&A
            if (qaList.isNotEmpty()) {
                item {
                    SectionTitle(title = "Technical Assessment Q&A", icon = Icons.Default.HelpOutline)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        qaList.forEachIndexed { index, (q, a) ->
                            var expanded by remember { mutableStateOf(index == 0) }
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = !expanded }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "❓ Q: $q",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    AnimatedVisibility(visible = expanded) {
                                        Column {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.surface)
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = "💡 Answer: $a",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFF00E5FF),
                                                    lineHeight = 18.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Private Study Notes Section
            item {
                SectionTitle(title = "Private Lab Notes for this Module", icon = Icons.Default.Note)
                CyberCard {
                    Column {
                        OutlinedTextField(
                            value = personalNotes,
                            onValueChange = {
                                personalNotes = it
                                notesSaved = false
                            },
                            placeholder = { Text("Write personal observations, custom filters, or command flags here...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (notesSaved) "✅ Notes saved to database" else "Unsaved edits",
                                fontSize = 12.sp,
                                color = if (notesSaved) Color(0xFF00E676) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    viewModel.saveTopicNotes(topic, personalNotes)
                                    notesSaved = true
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Notes")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}
