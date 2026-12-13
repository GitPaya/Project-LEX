package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "game_saves")
data class GameSaveEntity(
    @PrimaryKey val slotId: String,
    val saveName: String,
    val summaryText: String,
    val jsonPayload: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val disciplineId: String,
    val title: String,
    val content: String,
    val generatedQuestionsJson: String,
    val createdAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class UserStudyQuestion(
    val prompt: String,
    val expectedAnswer: String,
    val options: List<String>,
    val correctIndex: Int
)
