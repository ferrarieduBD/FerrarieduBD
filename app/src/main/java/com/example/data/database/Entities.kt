package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean,
    val completedPageCount: Int,
    val lastAccessedTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1, // Singleton row
    val totalXp: Int = 0,
    val dailyStreak: Int = 0,
    val quizzesCompleted: Int = 0,
    val promptSuccessCount: Int = 0,
    val lastActiveMillis: Long = 0L
)

@Entity(tableName = "quiz_record")
data class QuizRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long = System.currentTimeMillis()
)
