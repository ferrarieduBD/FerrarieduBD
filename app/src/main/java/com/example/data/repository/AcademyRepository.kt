package com.example.data.repository

import com.example.data.database.AcademyDao
import com.example.data.database.LessonProgressEntity
import com.example.data.database.QuizRecordEntity
import com.example.data.database.UserStatsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AcademyRepository(private val dao: AcademyDao) {

    val lessonProgress: Flow<List<LessonProgressEntity>> = dao.getAllLessonProgress()
    val userStats: Flow<UserStatsEntity> = dao.getUserStatsFlow().map { it ?: UserStatsEntity() }
    val quizRecords: Flow<List<QuizRecordEntity>> = dao.getAllQuizRecords()

    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity? {
        return dao.getLessonProgress(lessonId)
    }

    suspend fun saveLessonProgress(lessonId: String, completed: Boolean, maxPages: Int) {
        val current = dao.getLessonProgress(lessonId)
        val isFirstTimeCompletion = completed && (current == null || !current.completed)

        val entity = LessonProgressEntity(
            lessonId = lessonId,
            completed = completed,
            completedPageCount = maxPages,
            lastAccessedTime = System.currentTimeMillis()
        )
        dao.insertLessonProgress(entity)

        if (isFirstTimeCompletion) {
            awardXp(100) // Award 100 XP for first-time completion
        }
        updateStreak()
    }

    suspend fun recordQuizScore(score: Int, total: Int) {
        val record = QuizRecordEntity(
            score = score,
            totalQuestions = total,
            timestamp = System.currentTimeMillis()
        )
        dao.insertQuizRecord(record)

        val xpGained = score * 20 // 20 XP per correct answer
        awardXp(xpGained, quizAddCompletion = true)
        updateStreak()
    }

    suspend fun awardXp(amount: Int, quizAddCompletion: Boolean = false) {
        val currentStats = dao.getUserStatsDirect() ?: UserStatsEntity()
        val updated = currentStats.copy(
            totalXp = currentStats.totalXp + amount,
            quizzesCompleted = currentStats.quizzesCompleted + if (quizAddCompletion) 1 else 0,
            lastActiveMillis = System.currentTimeMillis()
        )
        dao.insertUserStats(updated)
    }

    suspend fun awardSandboxXp() {
        val currentStats = dao.getUserStatsDirect() ?: UserStatsEntity()
        val updated = currentStats.copy(
            totalXp = currentStats.totalXp + 40,
            promptSuccessCount = currentStats.promptSuccessCount + 1,
            lastActiveMillis = System.currentTimeMillis()
        )
        dao.insertUserStats(updated)
        updateStreak()
    }

    suspend fun updateStreak() {
        val currentStats = dao.getUserStatsDirect() ?: UserStatsEntity()
        val now = System.currentTimeMillis()
        val lastActive = currentStats.lastActiveMillis

        if (lastActive == 0L) {
            val updated = currentStats.copy(dailyStreak = 1, lastActiveMillis = now)
            dao.insertUserStats(updated)
            return
        }

        val diffMillis = now - lastActive
        val oneDayMillis = 24 * 60 * 60 * 1000L

        // Simple day calculation:
        val lastDay = lastActive / oneDayMillis
        val currentDay = now / oneDayMillis

        val updatedStreak = when {
            currentDay == lastDay -> currentStats.dailyStreak // Same day, keep streak
            currentDay == lastDay + 1 -> currentStats.dailyStreak + 1 // Next day, increment
            else -> 1 // Streak lost, reset to 1
        }

        val updated = currentStats.copy(
            dailyStreak = if (updatedStreak > 0) updatedStreak else 1,
            lastActiveMillis = now
        )
        dao.insertUserStats(updated)
    }
}
