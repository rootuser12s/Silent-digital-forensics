package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Note
import com.example.data.remote.GeminiClient
import com.example.ui.components.CyberCard
import com.example.viewmodel.ForensicsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteEditScreen(
    noteId: Int,
    viewModel: ForensicsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allNotes by viewModel.allNotes.collectAsState()
    val existingNote = remember(allNotes, noteId) { allNotes.find { it.id == noteId } }

    var title by remember { mutableStateOf("") }
    var folder by remember { mutableStateOf("OSINT") }
    var tags by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isFavorite by remember { mutableStateOf(false) }
    var isSummarizing by remember { mutableStateOf(false) }

    val folders = listOf("OSINT", "Network", "Malware", "Web Apps", "Digital Forensics", "General")

    LaunchedEffect(existingNote) {
        if (existingNote != null) {
            title = existingNote.title
            folder = existingNote.folder
            tags = existingNote.tags
            content = existingNote.content
            isFavorite = existingNote.isFavorite
        } else if (noteId == 0 && title.isEmpty()) {
            title = "New Forensics Observation #${System.currentTimeMillis() % 1000}"
            folder = "General"
        }
    }

    val onSave: () -> Unit = {
        if (title.isBlank() || content.isBlank()) {
            Toast.makeText(context, "Title and Content are required", Toast.LENGTH_SHORT).show()
        } else {
            val updated = Note(
                id = existingNote?.id ?: 0,
                title = title.trim(),
                folder = folder,
                tags = tags.trim(),
                content = content.trim(),
                isFavorite = isFavorite,
                lastModified = System.currentTimeMillis()
            )
            viewModel.saveNote(updated)
            Toast.makeText(context, "Lab note saved securely", Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    val onDelete: () -> Unit = {
        if (existingNote != null) {
            viewModel.deleteNote(existingNote)
            Toast.makeText(context, "Note deleted from vault", Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    val triggerAiSummary: () -> Unit = {
        if (content.isBlank()) {
            Toast.makeText(context, "Add content before generating AI triage summary", Toast.LENGTH_SHORT).show()
        } else {
            isSummarizing = true
            scope.launch {
                val prompt = "Summarize the following digital forensics lab note into clean bullet points with key IOCs and action items:\n\n$content"
                val summary = withContext(Dispatchers.IO) {
                    GeminiClient.generateContent(prompt)
                }
                content = "$content\n\n---\n$summary"
                isSummarizing = false
                Toast.makeText(context, "✨ AI Triage Summary appended to note", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (noteId == 0) "New Lab Note" else "Edit Note #${noteId}",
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
                    IconButton(onClick = { isFavorite = !isFavorite }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFFF1744) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (existingNote != null) {
                        IconButton(onClick = onDelete) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF1744))
                        }
                    }
                    IconButton(onClick = onSave) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save", tint = Color(0xFF00E676))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Folder Selector
            Text(
                text = "📁 Select Category Folder:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                folders.forEach { fld ->
                    val isSel = folder == fld
                    FilterChip(
                        selected = isSel,
                        onClick = { folder = fld },
                        label = { Text(fld) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Observation Title / Subject") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )

            // Tags Input
            OutlinedTextField(
                value = tags,
                onValueChange = { tags = it },
                label = { Text("Tags (comma separated, e.g. #wireshark, #recon, #ioc)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )

            // AI Action Button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = triggerAiSummary,
                    enabled = !isSummarizing && content.isNotBlank(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00E5FF))
                ) {
                    Icon(imageVector = Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSummarizing) "Generating Triage..." else "✨ AI Summarize / Triage")
                }
            }

            // Markdown Content Area
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Lab Notes & Markdown Evidence Log") },
                placeholder = {
                    Text(
                        text = "Write your observations, paste terminal output, or record IP addresses here...\n\nExample:\n- **Target Host**: 192.168.1.10\n- **Open Ports**: 22 (SSH), 80 (HTTP)\n- **Findings**: Anonymous FTP login enabled on vsftpd 2.3.4."
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = RoundedCornerShape(12.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
            )

            // Save / Cancel Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Note", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
