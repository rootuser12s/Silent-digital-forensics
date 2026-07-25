package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable
import org.json.JSONArray

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val notes: String,
    val status: String = "Active", // "Active", "In Progress", "Completed", "Archived"
    val timelineDate: String = "",
    val checklistJson: String = "[]", // JSON string of List<ChecklistItem>
    val attachmentsCount: Int = 0,
    val reportsCount: Int = 0,
    val isFavorite: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
) : Serializable {
    val targetScope: String
        get() = notes.lines().firstOrNull() ?: "General Lab Scope"
    val deadline: String
        get() = if (timelineDate.isNotBlank()) timelineDate else "Ongoing"
    val progress: Int
        get() {
            if (status == "Completed") return 100
            if (checklistJson.isNotBlank() && checklistJson != "[]") {
                try {
                    val arr = JSONArray(checklistJson)
                    if (arr.length() > 0) {
                        var checked = 0
                        for (i in 0 until arr.length()) {
                            if (arr.getJSONObject(i).optBoolean("isChecked", false)) checked++
                        }
                        return (checked * 100) / arr.length()
                    }
                } catch (e: Exception) {
                    // ignore
                }
            }
            return if (status == "In Progress") 50 else 20
        }
}

data class ChecklistItem(
    val id: String,
    val text: String,
    val isChecked: Boolean
) : Serializable

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String, // Markdown supported
    val folder: String = "General", // e.g. "General", "Linux", "Forensics", "Web Security", "Python"
    val tags: String = "", // comma-separated
    val isFavorite: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
) : Serializable {
    val updatedAt: Long
        get() = lastModified
    val createdAt: Long
        get() = lastModified
}

@Entity(tableName = "learning_topics")
data class LearningTopic(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // e.g., "Networking", "Linux", "Windows Security", "Python", "Bash", "PowerShell", "Digital Forensics", "Mobile Forensics", "Web Security", "Cloud Security", "Active Directory", "Cryptography", "Malware Analysis Concepts", "Reverse Engineering Concepts", "Incident Response", "Threat Intelligence", "Security Operations", "Vulnerability Assessment Concepts", "Penetration Testing Methodology", "OWASP Top 10", "MITRE ATT&CK", "CVE", "CWE", "NIST", "Cyber Kill Chain"
    val description: String,
    val whyItExists: String,
    val whereUsed: String,
    val examples: String,
    val commonCommands: String,
    val practiceExercises: String, // JSON or formatted bullet points
    val interviewQuestions: String, // JSON string of List<QuestionAnswer>
    val notes: String = "",
    val isBookmarked: Boolean = false,
    val difficultyLevel: String = "Beginner", // "Beginner", "Intermediate", "Advanced"
    val isCompleted: Boolean = false
) : Serializable

data class QuestionAnswer(
    val question: String,
    val answer: String
) : Serializable

@Entity(tableName = "tools")
data class ToolItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // e.g. "Reconnaissance", "Scanning", "Web Analysis", "Forensics", "Cryptography"
    val purpose: String,
    val installation: String,
    val supportedOS: String, // e.g. "Linux, Windows, macOS"
    val examples: String,
    val advantages: String,
    val limitations: String,
    val docLink: String,
    val learningResources: String,
    val commonCommands: String, // formatted command strings
    val isBookmarked: Boolean = false
) : Serializable {
    val platform: String
        get() = supportedOS
    val officialUrl: String
        get() = docLink
    val useCases: String
        get() = if (examples.isNotBlank()) examples else purpose
    val commands: String
        get() = commonCommands
}

@Entity(tableName = "reports")
data class Report(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val date: String,
    val author: String,
    val summary: String,
    val observations: String,
    val evidence: String,
    val notes: String,
    val recommendations: String,
    val format: String = "Markdown", // "Markdown", "PDF", "Plain Text"
    val projectId: Int = 0,
    val lastModified: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "files")
data class FileItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val fileType: String, // "PDF", "DOCX", "TXT", "CSV", "JSON", "ZIP", "IMAGE"
    val fileSize: String = "12 KB",
    val dateAdded: String = "Today",
    val contentPreview: String = "",
    val tags: String = "lab, evidence",
    val isBookmarked: Boolean = false
) : Serializable

data class GlobalSearchResult(
    val id: Int,
    val title: String,
    val subtitle: String,
    val type: String, // "PROJECT", "NOTE", "LEARNING", "TOOL", "REPORT", "FILE"
    val route: String
) : Serializable

enum class AppThemeMode {
    DARK, LIGHT, AMOLED
}

enum class AccentColor(val hex: Long, val label: String) {
    CYBER_CYAN(0xFF00E5FF, "Cyber Cyan"),
    NEON_GREEN(0xFF00E676, "Neon Green"),
    VIOLET_PULSE(0xFFD500F9, "Violet Pulse"),
    FORENSIC_BLUE(0xFF2979FF, "Forensic Blue"),
    AMBER_ALERT(0xFFFFAB00, "Amber Alert")
}
