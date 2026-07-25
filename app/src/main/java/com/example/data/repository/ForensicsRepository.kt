package com.example.data.repository

import com.example.data.local.FileDao
import com.example.data.local.LearningDao
import com.example.data.local.NoteDao
import com.example.data.local.ProjectDao
import com.example.data.local.ReportDao
import com.example.data.local.ToolDao
import com.example.data.model.FileItem
import com.example.data.model.GlobalSearchResult
import com.example.data.model.LearningTopic
import com.example.data.model.Note
import com.example.data.model.Project
import com.example.data.model.Report
import com.example.data.model.ToolItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class ForensicsRepository(
    private val projectDao: ProjectDao,
    private val noteDao: NoteDao,
    private val learningDao: LearningDao,
    private val toolDao: ToolDao,
    private val reportDao: ReportDao,
    private val fileDao: FileDao
) {
    // Projects
    val allProjects: Flow<List<Project>> = projectDao.getAllProjects()
    suspend fun getProjectById(id: Int): Project? = projectDao.getProjectById(id)
    suspend fun insertProject(project: Project): Long = projectDao.insertProject(project)
    suspend fun updateProject(project: Project) = projectDao.updateProject(project)
    suspend fun deleteProject(project: Project) = projectDao.deleteProject(project)

    // Notes
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun getNoteById(id: Int): Note? = noteDao.getNoteById(id)
    suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)
    suspend fun updateNote(note: Note) = noteDao.updateNote(note)
    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)

    // Learning
    val allTopics: Flow<List<LearningTopic>> = learningDao.getAllTopics()
    suspend fun getTopicById(id: Int): LearningTopic? = learningDao.getTopicById(id)
    suspend fun insertTopic(topic: LearningTopic): Long = learningDao.insertTopic(topic)
    suspend fun updateTopic(topic: LearningTopic) = learningDao.updateTopic(topic)

    // Tools
    val allTools: Flow<List<ToolItem>> = toolDao.getAllTools()
    suspend fun getToolById(id: Int): ToolItem? = toolDao.getToolById(id)
    suspend fun insertTool(tool: ToolItem): Long = toolDao.insertTool(tool)
    suspend fun updateTool(tool: ToolItem) = toolDao.updateTool(tool)

    // Reports
    val allReports: Flow<List<Report>> = reportDao.getAllReports()
    suspend fun getReportById(id: Int): Report? = reportDao.getReportById(id)
    suspend fun insertReport(report: Report): Long = reportDao.insertReport(report)
    suspend fun updateReport(report: Report) = reportDao.updateReport(report)
    suspend fun deleteReport(report: Report) = reportDao.deleteReport(report)

    // Files
    val allFiles: Flow<List<FileItem>> = fileDao.getAllFiles()
    suspend fun getFileById(id: Int): FileItem? = fileDao.getFileById(id)
    suspend fun insertFile(file: FileItem): Long = fileDao.insertFile(file)
    suspend fun updateFile(file: FileItem) = fileDao.updateFile(file)
    suspend fun deleteFile(file: FileItem) = fileDao.deleteFile(file)

    // Global Search across all entities
    fun globalSearch(query: String): Flow<List<GlobalSearchResult>> {
        val q = query.trim().lowercase()
        return combine(
            listOf(allProjects, allNotes, allTopics, allTools, allReports, allFiles)
        ) { array ->
            if (q.isEmpty()) return@combine emptyList()
            val projects = array[0] as List<Project>
            val notes = array[1] as List<Note>
            val topics = array[2] as List<LearningTopic>
            val tools = array[3] as List<ToolItem>
            val reports = array[4] as List<Report>
            val files = array[5] as List<FileItem>
            val results = mutableListOf<GlobalSearchResult>()

            projects.filter {
                it.title.lowercase().contains(q) || it.description.lowercase().contains(q) || it.notes.lowercase().contains(q)
            }.forEach {
                results.add(GlobalSearchResult(it.id, it.title, "Project (${it.status})", "PROJECT", "project_detail/${it.id}"))
            }

            notes.filter {
                it.title.lowercase().contains(q) || it.content.lowercase().contains(q) || it.tags.lowercase().contains(q)
            }.forEach {
                results.add(GlobalSearchResult(it.id, it.title, "Note [${it.folder}]", "NOTE", "note_edit/${it.id}"))
            }

            topics.filter {
                it.title.lowercase().contains(q) || it.category.lowercase().contains(q) || it.description.lowercase().contains(q)
            }.forEach {
                results.add(GlobalSearchResult(it.id, it.title, "Learning Topic (${it.category})", "LEARNING", "topic_detail/${it.id}"))
            }

            tools.filter {
                it.name.lowercase().contains(q) || it.purpose.lowercase().contains(q) || it.category.lowercase().contains(q)
            }.forEach {
                results.add(GlobalSearchResult(it.id, it.name, "Tool (${it.category})", "TOOL", "tool_detail/${it.id}"))
            }

            reports.filter {
                it.title.lowercase().contains(q) || it.summary.lowercase().contains(q) || it.observations.lowercase().contains(q)
            }.forEach {
                results.add(GlobalSearchResult(it.id, it.title, "Report by ${it.author}", "REPORT", "reports"))
            }

            files.filter {
                it.fileName.lowercase().contains(q) || it.tags.lowercase().contains(q) || it.contentPreview.lowercase().contains(q)
            }.forEach {
                results.add(GlobalSearchResult(it.id, it.fileName, "File [${it.fileType}] - ${it.fileSize}", "FILE", "files"))
            }

            results
        }
    }

    // Bookmarks combined stream
    val allBookmarks: Flow<List<GlobalSearchResult>> = combine(
        allProjects,
        allNotes,
        allTopics,
        allTools,
        allFiles
    ) { projects, notes, topics, tools, files ->
        val results = mutableListOf<GlobalSearchResult>()
        projects.filter { it.isFavorite }.forEach {
            results.add(GlobalSearchResult(it.id, it.title, "Favorite Project", "PROJECT", "project_detail/${it.id}"))
        }
        notes.filter { it.isFavorite }.forEach {
            results.add(GlobalSearchResult(it.id, it.title, "Favorite Note (${it.folder})", "NOTE", "note_edit/${it.id}"))
        }
        topics.filter { it.isBookmarked }.forEach {
            results.add(GlobalSearchResult(it.id, it.title, "Bookmarked Topic (${it.category})", "LEARNING", "topic_detail/${it.id}"))
        }
        tools.filter { it.isBookmarked }.forEach {
            results.add(GlobalSearchResult(it.id, it.name, "Bookmarked Tool (${it.category})", "TOOL", "tool_detail/${it.id}"))
        }
        files.filter { it.isBookmarked }.forEach {
            results.add(GlobalSearchResult(it.id, it.fileName, "Bookmarked File (${it.fileType})", "FILE", "files"))
        }
        results
    }
}
