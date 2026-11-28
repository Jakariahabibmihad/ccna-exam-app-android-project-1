package com.habib.android1.data.repository

import com.habib.android1.data.local.dao.*
import com.habib.android1.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyRepository @Inject constructor(
    private val domainDao: DomainDao,
    private val topicDao: TopicDao,
    private val flashcardDao: FlashcardDao,
    private val commandDao: CommandDao,
    private val labDao: LabDao,
    private val questionDao: QuestionDao,
    private val sessionDao: SessionDao,
    private val attemptDao: AttemptDao,
    private val activityDao: ActivityDao
) {
    val domains = domainDao.getAllDomains()
    val topics = topicDao.getAllTopics()
    val flashcards = flashcardDao.getAllFlashcards()
    val commands = commandDao.getAllCommands()
    val labs = labDao.getAllLabs()
    val questions = questionDao.getAllQuestions()
    val recentSessions = sessionDao.getRecentSessions()

    fun getDueFlashcardsCount(today: String): Flow<Int> = flashcardDao.getDueFlashcardsCount(today)

    suspend fun getDueFlashcards(today: String): List<FlashcardEntity> = flashcardDao.getDueFlashcards(today)

    suspend fun updateFlashcardReview(flashcard: FlashcardEntity, rating: String) {
        val todayStr = LocalDate.now().toString()
        val box = flashcard.box
        val (newBox, intervalDays) = when (rating) {
            "Again" -> 1 to 1
            "Hard" -> box to 1
            "Good" -> minOf(6, box + 1) to when(box) {
                1 -> 2; 2 -> 4; 3 -> 8; 4 -> 16; 5 -> 32; else -> 32
            }
            "Easy" -> minOf(6, box + 2) to when(box) {
                1 -> 4; 2 -> 8; 3 -> 16; else -> 32
            }
            else -> box to 1
        }
        val nextReviewDate = LocalDate.now().plusDays(intervalDays.toLong()).toString()
        val updated = flashcard.copy(
            box = newBox,
            nextReview = nextReviewDate,
            timesCorrect = if (rating == "Good" || rating == "Easy") flashcard.timesCorrect + 1 else flashcard.timesCorrect,
            timesWrong = if (rating == "Again") flashcard.timesWrong + 1 else flashcard.timesWrong,
            lastReviewed = todayStr
        )
        flashcardDao.updateFlashcard(updated)
        recordActivity(todayStr, "flashcard")
    }

    suspend fun updateLabStatus(lab: LabEntity, newStatus: String) {
        val updated = lab.copy(
            status = newStatus,
            completedAt = if (newStatus == "Completed") LocalDate.now().toString() else lab.completedAt
        )
        labDao.updateLab(updated)
        if (newStatus == "Completed") {
            recordActivity(LocalDate.now().toString(), "lab")
        }
    }

    suspend fun recordSession(kind: String, startedAt: Long, finishedAt: Long, total: Int, correct: Int, durationSec: Int, domainId: Int? = null, attempts: List<AttemptEntity>): Long {
        val session = SessionEntity(
            kind = kind,
            startedAt = startedAt,
            finishedAt = finishedAt,
            total = total,
            correct = correct,
            durationSec = durationSec,
            domainId = domainId
        )
        val sessionId = sessionDao.insertSession(session)
        val attemptsWithId = attempts.map { it.copy(sessionId = sessionId) }
        attemptDao.insertAttempts(attemptsWithId)
        recordActivity(LocalDate.now().toString(), kind)
        return sessionId
    }

    suspend fun recordActivity(day: String, kind: String) {
        val existing = activityDao.getActivityForDay(day).find { it.kind == kind }
        val newN = (existing?.n ?: 0) + 1
        activityDao.upsertActivity(ActivityEntity(day = day, kind = kind, n = newN))
    }

    suspend fun calculateStreak(): Int {
        val activities = activityDao.getAllActivity().first()
        val days = activities.map { it.day }.distinct().sortedDescending()
        if (days.isEmpty()) return 0
        var streak = 0
        var expected = LocalDate.now()
        for (d in days) {
            val date = try { LocalDate.parse(d) } catch (e: Exception) { continue }
            if (date == expected || date == expected.minusDays(1)) {
                streak++
                expected = date.minusDays(1)
            } else if (date.isBefore(expected)) {
                break
            }
        }
        return streak
    }

    suspend fun getQuestionsAnsweredToday(): Int {
        val today = LocalDate.now().toString()
        val activities = activityDao.getActivityForDay(today)
        return activities.filter { it.kind == "practice" || it.kind == "exam" }.sumOf { it.n }
    }
}
