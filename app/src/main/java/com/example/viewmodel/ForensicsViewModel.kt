package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AppThemeMode
import com.example.data.model.FileItem
import com.example.data.model.GlobalSearchResult
import com.example.data.model.LearningTopic
import com.example.data.model.Note
import com.example.data.model.Project
import com.example.data.model.Report
import com.example.data.model.ToolItem
import com.example.data.remote.GeminiClient
import com.example.data.repository.ForensicsRepository
import com.example.util.ApkInfoItem
import com.example.util.ApkUtils
import com.example.util.EncodingUtils
import com.example.util.HashUtils
import com.example.util.HashVerificationResult
import com.example.util.NetworkUtils
import com.example.util.SecurityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ForensicsViewModel(
    private val repository: ForensicsRepository,
    private val application: Application
) : ViewModel() {

    // --- Core Data Streams ---
    val allProjects: StateFlow<List<Project>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotes: StateFlow<List<Note>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTopics: StateFlow<List<LearningTopic>> = repository.allTopics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTools: StateFlow<List<ToolItem>> = repository.allTools
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReports: StateFlow<List<Report>> = repository.allReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFiles: StateFlow<List<FileItem>> = repository.allFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookmarks: StateFlow<List<GlobalSearchResult>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Search Stream ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<GlobalSearchResult>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) flowOf(emptyList()) else repository.globalSearch(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Learning Hub Filters ---
    private val _selectedTopicCategory = MutableStateFlow("All")
    val selectedTopicCategory: StateFlow<String> = _selectedTopicCategory.asStateFlow()

    private val _selectedTopicDifficulty = MutableStateFlow("All")
    val selectedTopicDifficulty: StateFlow<String> = _selectedTopicDifficulty.asStateFlow()

    fun setTopicCategory(cat: String) { _selectedTopicCategory.value = cat }
    fun setTopicDifficulty(diff: String) { _selectedTopicDifficulty.value = diff }

    // --- AI Assistant Workspace ---
    private val _aiChatHistory = MutableStateFlow<List<Pair<String, String>>>(
        listOf(
            "AI Assistant" to "👋 Welcome to **Silent Forensics AI**! I am your personal cybersecurity workspace tutor and laboratory assistant.\n\nI can help you:\n- **Summarize notes** and triage findings\n- **Explain cybersecurity concepts** (OWASP, MITRE ATT&CK, Linux perms)\n- **Write Python automation scripts** for forensics\n- **Explain firewall & web server logs**\n- **Create 7-day study plans** & generate quiz questions\n\n*How can I assist your investigation today?*"
        )
    )
    val aiChatHistory: StateFlow<List<Pair<String, String>>> = _aiChatHistory.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    fun sendAiPrompt(prompt: String) {
        if (prompt.isBlank()) return
        val currentList = _aiChatHistory.value.toMutableList()
        currentList.add("You" to prompt)
        _aiChatHistory.value = currentList
        _isAiLoading.value = true

        viewModelScope.launch {
            val modelName = SecurityUtils.getAiModel(application)
            val response = GeminiClient.generateContent(prompt, modelName)
            val updated = _aiChatHistory.value.toMutableList()
            updated.add("AI Assistant ($modelName)" to response)
            _aiChatHistory.value = updated
            _isAiLoading.value = false
        }
    }

    fun clearAiChat() {
        _aiChatHistory.value = listOf(
            "AI Assistant" to "🔄 Chat session reset. Ready for new forensics inquiries or lab triage tasks!"
        )
    }

    // --- Hash Utilities ---
    private val _hashInput = MutableStateFlow("Silent Forensics Lab Evidence #042")
    val hashInput: StateFlow<String> = _hashInput.asStateFlow()

    private val _hashAlgo = MutableStateFlow("SHA-256")
    val hashAlgo: StateFlow<String> = _hashAlgo.asStateFlow()

    private val _hashOutput = MutableStateFlow("")
    val hashOutput: StateFlow<String> = _hashOutput.asStateFlow()

    private val _hashVerifyTarget = MutableStateFlow("")
    val hashVerifyTarget: StateFlow<String> = _hashVerifyTarget.asStateFlow()

    private val _hashVerifyResult = MutableStateFlow<HashVerificationResult?>(null)
    val hashVerifyResult: StateFlow<HashVerificationResult?> = _hashVerifyResult.asStateFlow()

    init {
        recalculateHash()
        loadApks()
    }

    fun updateHashInput(input: String) {
        _hashInput.value = input
        recalculateHash()
    }

    fun setHashAlgorithm(algo: String) {
        _hashAlgo.value = algo
        recalculateHash()
    }

    private fun recalculateHash() {
        _hashOutput.value = HashUtils.computeHash(_hashInput.value, _hashAlgo.value)
    }

    fun verifyHashTarget(target: String) {
        _hashVerifyTarget.value = target
        _hashVerifyResult.value = HashUtils.verifyHash(_hashInput.value, target)
    }

    // --- Encoding Utilities ---
    private val _encodeInput = MutableStateFlow("SELECT * FROM users WHERE username = 'admin' OR '1'='1';")
    val encodeInput: StateFlow<String> = _encodeInput.asStateFlow()

    private val _encodeMode = MutableStateFlow("Base64") // "Base64", "Hex", "URL", "Binary"
    val encodeMode: StateFlow<String> = _encodeMode.asStateFlow()

    private val _encodeOutput = MutableStateFlow("")
    val encodeOutput: StateFlow<String> = _encodeOutput.asStateFlow()

    fun updateEncodeInput(input: String) {
        _encodeInput.value = input
        performEncodeConversion()
    }

    fun setEncodeMode(mode: String) {
        _encodeMode.value = mode
        performEncodeConversion()
    }

    fun performEncodeConversion(isDecode: Boolean = false) {
        val input = _encodeInput.value
        _encodeOutput.value = when (_encodeMode.value) {
            "Base64" -> if (isDecode) EncodingUtils.decodeBase64(input) else EncodingUtils.encodeBase64(input)
            "Hex" -> if (isDecode) EncodingUtils.decodeHex(input) else EncodingUtils.encodeHex(input)
            "URL" -> if (isDecode) EncodingUtils.decodeUrl(input) else EncodingUtils.encodeUrl(input)
            "Binary" -> if (isDecode) EncodingUtils.decodeBinary(input) else EncodingUtils.encodeBinary(input)
            else -> ""
        }
    }

    // --- Network Utilities ---
    private val _networkTarget = MutableStateFlow("owasp.org")
    val networkTarget: StateFlow<String> = _networkTarget.asStateFlow()

    private val _networkTool = MutableStateFlow("DNS") // "DNS", "WHOIS", "SSL", "HEADERS", "PING"
    val networkTool: StateFlow<String> = _networkTool.asStateFlow()

    private val _networkOutput = MutableStateFlow("Select a diagnostic tool above and click 'Run Diagnostic' to analyze.")
    val networkOutput: StateFlow<String> = _networkOutput.asStateFlow()

    private val _isNetworkLoading = MutableStateFlow(false)
    val isNetworkLoading: StateFlow<Boolean> = _isNetworkLoading.asStateFlow()

    fun updateNetworkTarget(target: String) { _networkTarget.value = target }
    fun setNetworkTool(tool: String) { _networkTool.value = tool }

    fun runNetworkDiagnostic() {
        val target = _networkTarget.value
        if (target.isBlank()) return
        _isNetworkLoading.value = true
        _networkOutput.value = "📡 Executing ${_networkTool.value} diagnostic against '$target'..."

        viewModelScope.launch {
            val res = when (_networkTool.value) {
                "DNS" -> NetworkUtils.performDnsLookup(target)
                "WHOIS" -> NetworkUtils.performWhoisLookup(target)
                "SSL" -> NetworkUtils.fetchSslCertificate(target)
                "HEADERS" -> NetworkUtils.fetchHttpHeaders(target)
                "PING" -> NetworkUtils.performPingTraceroute(target)
                else -> "Unknown diagnostic tool selected."
            }
            _networkOutput.value = res
            _isNetworkLoading.value = false
        }
    }

    // --- APK Viewer ---
    private val _apkList = MutableStateFlow<List<ApkInfoItem>>(emptyList())
    val apkList: StateFlow<List<ApkInfoItem>> = _apkList.asStateFlow()

    private val _selectedApk = MutableStateFlow<ApkInfoItem?>(null)
    val selectedApk: StateFlow<ApkInfoItem?> = _selectedApk.asStateFlow()

    fun loadApks() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = ApkUtils.getInstalledApks(application)
            _apkList.value = list
            if (list.isNotEmpty() && _selectedApk.value == null) {
                _selectedApk.value = list[0]
            }
        }
    }

    fun selectApk(apk: ApkInfoItem) { _selectedApk.value = apk }

    // --- Settings & Security ---
    private val _themeMode = MutableStateFlow(SecurityUtils.getThemeMode(application))
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _accentHex = MutableStateFlow(SecurityUtils.getAccentHex(application))
    val accentHex: StateFlow<Long> = _accentHex.asStateFlow()

    private val _isAppUnlocked = MutableStateFlow(!SecurityUtils.isSecurityLockEnabled(application))
    val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()

    fun unlockApp() { _isAppUnlocked.value = true }
    fun lockApp() {
        if (SecurityUtils.isSecurityLockEnabled(application)) {
            _isAppUnlocked.value = false
        }
    }

    fun setThemeModeSetting(mode: AppThemeMode) {
        SecurityUtils.setThemeMode(application, mode)
        _themeMode.value = mode
    }

    fun setAccentHexSetting(hex: Long) {
        SecurityUtils.setAccentHex(application, hex)
        _accentHex.value = hex
    }

    // --- CRUD Operations ---
    fun saveProject(project: Project) = viewModelScope.launch(Dispatchers.IO) {
        if (project.id == 0) repository.insertProject(project) else repository.updateProject(project)
    }
    fun deleteProject(project: Project) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteProject(project)
    }

    fun saveNote(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        if (note.id == 0) repository.insertNote(note) else repository.updateNote(note)
    }
    fun deleteNote(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteNote(note)
    }

    fun toggleTopicBookmark(topic: LearningTopic) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateTopic(topic.copy(isBookmarked = !topic.isBookmarked))
    }
    fun toggleTopicCompleted(topic: LearningTopic) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateTopic(topic.copy(isCompleted = !topic.isCompleted))
    }
    fun saveTopicNotes(topic: LearningTopic, notes: String) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateTopic(topic.copy(notes = notes))
    }

    fun toggleToolBookmark(tool: ToolItem) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateTool(tool.copy(isBookmarked = !tool.isBookmarked))
    }

    fun saveReport(report: Report) = viewModelScope.launch(Dispatchers.IO) {
        if (report.id == 0) repository.insertReport(report) else repository.updateReport(report)
    }
    fun deleteReport(report: Report) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteReport(report)
    }

    fun saveFile(file: FileItem) = viewModelScope.launch(Dispatchers.IO) {
        if (file.id == 0) repository.insertFile(file) else repository.updateFile(file)
    }
    fun deleteFile(file: FileItem) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteFile(file)
    }
}

class ForensicsViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ForensicsViewModel::class.java)) {
            val db = AppDatabase.getDatabase(application)
            val repo = ForensicsRepository(
                db.projectDao(),
                db.noteDao(),
                db.learningDao(),
                db.toolDao(),
                db.reportDao(),
                db.fileDao()
            )
            @Suppress("UNCHECKED_CAST")
            return ForensicsViewModel(repo, application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
