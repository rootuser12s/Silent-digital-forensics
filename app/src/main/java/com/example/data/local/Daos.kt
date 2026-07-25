package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.FileItem
import com.example.data.model.LearningTopic
import com.example.data.model.Note
import com.example.data.model.Project
import com.example.data.model.Report
import com.example.data.model.ToolItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY lastModified DESC")
    fun getAllProjects(): Flow<List<Project>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Int): Project?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project): Long

    @Update
    suspend fun updateProject(project: Project)

    @Delete
    suspend fun deleteProject(project: Project)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY lastModified DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Int): Note?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)
}

@Dao
interface LearningDao {
    @Query("SELECT * FROM learning_topics ORDER BY id ASC")
    fun getAllTopics(): Flow<List<LearningTopic>>

    @Query("SELECT * FROM learning_topics WHERE id = :id")
    suspend fun getTopicById(id: Int): LearningTopic?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: LearningTopic): Long

    @Update
    suspend fun updateTopic(topic: LearningTopic)
}

@Dao
interface ToolDao {
    @Query("SELECT * FROM tools ORDER BY name ASC")
    fun getAllTools(): Flow<List<ToolItem>>

    @Query("SELECT * FROM tools WHERE id = :id")
    suspend fun getToolById(id: Int): ToolItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTool(tool: ToolItem): Long

    @Update
    suspend fun updateTool(tool: ToolItem)
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY lastModified DESC")
    fun getAllReports(): Flow<List<Report>>

    @Query("SELECT * FROM reports WHERE id = :id")
    suspend fun getReportById(id: Int): Report?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: Report): Long

    @Update
    suspend fun updateReport(report: Report)

    @Delete
    suspend fun deleteReport(report: Report)
}

@Dao
interface FileDao {
    @Query("SELECT * FROM files ORDER BY id DESC")
    fun getAllFiles(): Flow<List<FileItem>>

    @Query("SELECT * FROM files WHERE id = :id")
    suspend fun getFileById(id: Int): FileItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: FileItem): Long

    @Update
    suspend fun updateFile(file: FileItem)

    @Delete
    suspend fun deleteFile(file: FileItem)
}
