package com.example.util

data class VoiceCommandResult(
    val matchedRoute: String,
    val searchQuery: String = "",
    val feedbackMessage: String
)

object VoiceUtils {
    fun processVoiceCommand(commandText: String): VoiceCommandResult {
        val clean = commandText.trim().lowercase()

        return when {
            clean.contains("open note") || clean.contains("notes") || clean.contains("my notes") -> {
                VoiceCommandResult("notes", "", "🎙️ Opening Personal Notes module...")
            }
            clean.contains("create project") || clean.contains("new project") || clean.contains("add project") -> {
                VoiceCommandResult("project_edit/0", "", "🎙️ Launching New Project Builder...")
            }
            clean.contains("learning") || clean.contains("open learning hub") || clean.contains("hub") || clean.contains("study") -> {
                VoiceCommandResult("learning_hub", "", "🎙️ Opening Cybersecurity Learning Hub...")
            }
            clean.contains("tool") || clean.contains("encyclopedia") || clean.contains("wireshark") || clean.contains("nmap") || clean.contains("burp") -> {
                VoiceCommandResult("tools", "", "🎙️ Opening Tool Encyclopedia...")
            }
            clean.contains("ai") || clean.contains("assistant") || clean.contains("gemini") || clean.contains("help") -> {
                VoiceCommandResult("ai_assistant", "", "🎙️ Connecting to Silent Forensics AI Assistant...")
            }
            clean.contains("generate report") || clean.contains("create report") || clean.contains("report") -> {
                VoiceCommandResult("report_create", "", "🎙️ Launching Professional Report Generator...")
            }
            clean.contains("file") || clean.contains("manager") || clean.contains("documents") || clean.contains("evidence") -> {
                VoiceCommandResult("files", "", "🎙️ Opening Lab File Manager...")
            }
            clean.contains("apk") || clean.contains("viewer") || clean.contains("inspector") || clean.contains("package") -> {
                VoiceCommandResult("apk_viewer", "", "🎙️ Opening APK Information Viewer...")
            }
            clean.contains("hash") || clean.contains("md5") || clean.contains("sha") -> {
                VoiceCommandResult("hash_utility", "", "🎙️ Opening Hash Calculation Utility...")
            }
            clean.contains("encode") || clean.contains("decode") || clean.contains("base64") || clean.contains("hex") -> {
                VoiceCommandResult("encoding_utility", "", "🎙️ Opening Encoding & Conversion Utilities...")
            }
            clean.contains("network") || clean.contains("dns") || clean.contains("whois") || clean.contains("ssl") || clean.contains("header") || clean.contains("ping") -> {
                VoiceCommandResult("network_utility", "", "🎙️ Opening Network Diagnostic Utilities...")
            }
            clean.contains("search python") -> {
                VoiceCommandResult("search", "python", "🎙️ Searching global workspace for 'python'...")
            }
            clean.contains("search owasp") -> {
                VoiceCommandResult("search", "owasp", "🎙️ Searching global workspace for 'owasp'...")
            }
            clean.contains("search") -> {
                val query = clean.replace("search for", "").replace("search", "").trim()
                VoiceCommandResult("search", query, "🎙️ Searching global workspace for '$query'...")
            }
            clean.contains("task") || clean.contains("today") || clean.contains("home") || clean.contains("dashboard") -> {
                VoiceCommandResult("dashboard", "", "🎙️ Returning to Executive Dashboard...")
            }
            clean.contains("settings") || clean.contains("lock") || clean.contains("theme") -> {
                VoiceCommandResult("settings", "", "🎙️ Opening Settings & Security...")
            }
            else -> {
                VoiceCommandResult("search", clean, "🎙️ Command unrecognized. Performing global search for '$commandText'...")
            }
        }
    }

    val sampleVoicePrompts = listOf(
        "Open Notes",
        "Create Project",
        "Open Learning Hub",
        "Search Python",
        "Generate Report",
        "Open AI Assistant",
        "Search OWASP",
        "Show today's tasks",
        "Open Tool Encyclopedia",
        "Open Hash Utility"
    )
}
