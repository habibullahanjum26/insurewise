package com.insurewise.app.core.database.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "insurance_documents",
    indices = [Index(value = ["documentType"]), Index(value = ["expiryDateMillis"])]
)
data class InsuranceDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val documentType: String,
    val title: String,
    val insurerName: String,
    val encryptedPolicyNumber: String,
    val issueDateMillis: Long?,
    val expiryDateMillis: Long?,
    val reminderEnabled: Boolean = false,
    val reminderId: Long? = null,
    val attachmentUri: String = "",
    val attachmentName: String = "",
    val encryptedNotes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["triggerAtMillis"]), Index(value = ["status"])]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val reminderType: String,
    val title: String,
    val notes: String,
    val triggerAtMillis: Long,
    val recurrenceIntervalDays: Int? = null,
    val status: String = "ACTIVE",
    val linkedDocumentId: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chapter_progress")
data class ChapterProgressEntity(
    @PrimaryKey val chapterId: Int,
    val isCompleted: Boolean = false,
    val quizScorePercent: Int = 0,
    val lastScrollPosition: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["chapterId"])]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val chapterId: Int,
    val sectionTitle: String,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "glossary_bookmarks")
data class GlossaryBookmarkEntity(
    @PrimaryKey val termId: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
