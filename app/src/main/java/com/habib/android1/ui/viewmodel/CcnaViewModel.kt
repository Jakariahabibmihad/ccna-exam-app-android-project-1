package com.habib.android1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habib.android1.data.ai.AiTutorClient
import com.habib.android1.data.ai.Message
import com.habib.android1.data.local.entity.AttemptEntity
import com.habib.android1.data.local.entity.FlashcardEntity
import com.habib.android1.data.local.entity.LabEntity
import com.habib.android1.data.local.entity.QuestionEntity
import com.habib.android1.data.repository.SettingsRepository
import com.habib.android1.data.repository.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.int
import java.time.LocalDate
import javax.inject.Inject

data class QuestionState(
    val question: QuestionEntity,
    val options: List<String>,
    val correctAnswers: List<Int>,
    val selectedIndices: List<Int> = emptyList(),
    val isSubmitted: Boolean = false,
    val isCorrect: Boolean = false
)

data class QuizState(
    val isActive: Boolean = false,
    val kind: String = "practice",
    val domainId: Int? = null,
    val questions: List<QuestionState> = emptyList(),
    val currentIndex: Int = 0,
    val startTime: Long = 0,
    val isFinished: Boolean = false,
    val correctCount: Int = 0
)

@HiltViewModel
class CcnaViewModel @Inject constructor(
    val studyRepository: StudyRepository,
    val settingsRepository: SettingsRepository,
    private val aiTutorClient: AiTutorClient
) : ViewModel() {

    val examVersion = settingsRepository.examVersion.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "v2.0")
    val examDate = settingsRepository.examDate.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val darkTheme = settingsRepository.darkTheme.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val aiBaseUrl = settingsRepository.aiBaseUrl.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "http://10.0.2.2:11434/v1")
    val aiModel = settingsRepository.aiModel.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "llama3")
    val aiApiKey = settingsRepository.aiApiKey.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val domains = studyRepository.domains.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val topics = studyRepository.topics.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val flashcards = studyRepository.flashcards.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val commands = studyRepository.commands.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val labs = studyRepository.labs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val questions = studyRepository.questions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val recentSessions = studyRepository.recentSessions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dueFlashcardsCount = studyRepository.getDueFlashcardsCount(LocalDate.now().toString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _streak = MutableStateFlow(0)
    val streak: StateFlow<Int> = _streak

    private val _questionsToday = MutableStateFlow(0)
    val questionsToday: StateFlow<Int> = _questionsToday

    private val _chatMessages = MutableStateFlow<List<Message>>(emptyList())
    val chatMessages: StateFlow<List<Message>> = _chatMessages

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating

    // Quiz / Practice State
    private val _quizState = MutableStateFlow(QuizState())
    val quizState: StateFlow<QuizState> = _quizState

    // Flashcard Review State
    private val _flashcardFlipped = MutableStateFlow(false)
    val flashcardFlipped: StateFlow<Boolean> = _flashcardFlipped

    private val _currentFlashcardIndex = MutableStateFlow(0)
    val currentFlashcardIndex: StateFlow<Int> = _currentFlashcardIndex

    init {
        refreshDashboardStats()
    }

    fun refreshDashboardStats() {
        viewModelScope.launch {
            _streak.value = studyRepository.calculateStreak()
            _questionsToday.value = studyRepository.getQuestionsAnsweredToday()
        }
    }

    // --- Quiz & Practice Operations ---
    fun startQuizSession(count: Int = 15, domainId: Int? = null, kind: String = "practice") {
        viewModelScope.launch {
            val allQ = questions.value
            val filtered = if (domainId != null) allQ.filter { it.domainId == domainId } else allQ
            if (filtered.isEmpty()) return@launch

            val selectedQ = filtered.shuffled().take(count)
            val questionStates = selectedQ.map { q ->
                val opts = parseJsonList(q.optionsJson)
                val ans = parseJsonIntList(q.answerJson)
                QuestionState(question = q, options = opts, correctAnswers = ans)
            }

            _quizState.value = QuizState(
                isActive = true,
                kind = kind,
                domainId = domainId,
                questions = questionStates,
                currentIndex = 0,
                startTime = System.currentTimeMillis(),
                isFinished = false,
                correctCount = 0
            )
        }
    }

    fun toggleOptionSelection(optionIndex: Int) {
        val state = _quizState.value
        if (!state.isActive || state.isFinished || state.questions.isEmpty()) return
        val currentQ = state.questions[state.currentIndex]
        if (currentQ.isSubmitted) return

        val isMultiChoice = currentQ.correctAnswers.size > 1
        val newSelections = if (isMultiChoice) {
            if (currentQ.selectedIndices.contains(optionIndex)) {
                currentQ.selectedIndices - optionIndex
            } else {
                currentQ.selectedIndices + optionIndex
            }
        } else {
            listOf(optionIndex)
        }

        val updatedQuestions = state.questions.toMutableList()
        updatedQuestions[state.currentIndex] = currentQ.copy(selectedIndices = newSelections)
        _quizState.value = state.copy(questions = updatedQuestions)
    }

    fun submitCurrentQuestion() {
        val state = _quizState.value
        if (!state.isActive || state.questions.isEmpty()) return
        val currentQ = state.questions[state.currentIndex]
        if (currentQ.isSubmitted || currentQ.selectedIndices.isEmpty()) return

        val isCorrect = currentQ.selectedIndices.sorted() == currentQ.correctAnswers.sorted()
        val updatedQ = currentQ.copy(isSubmitted = true, isCorrect = isCorrect)

        val updatedQuestions = state.questions.toMutableList()
        updatedQuestions[state.currentIndex] = updatedQ

        val newCorrectCount = if (isCorrect) state.correctCount + 1 else state.correctCount
        _quizState.value = state.copy(questions = updatedQuestions, correctCount = newCorrectCount)
    }

    fun nextQuestion() {
        val state = _quizState.value
        if (!state.isActive) return
        if (state.currentIndex < state.questions.size - 1) {
            _quizState.value = state.copy(currentIndex = state.currentIndex + 1)
        } else {
            finishQuizSession()
        }
    }

    fun finishQuizSession() {
        val state = _quizState.value
        if (!state.isActive || state.isFinished) return
        val finishedAt = System.currentTimeMillis()
        val durationSec = ((finishedAt - state.startTime) / 1000).toInt()

        viewModelScope.launch {
            val attempts = state.questions.map { q ->
                AttemptEntity(
                    sessionId = 0,
                    questionId = q.question.id,
                    chosenJson = Json.encodeToString(q.selectedIndices),
                    correct = q.isCorrect,
                    seconds = 10,
                    at = finishedAt
                )
            }
            studyRepository.recordSession(
                kind = state.kind,
                startedAt = state.startTime,
                finishedAt = finishedAt,
                total = state.questions.size,
                correct = state.correctCount,
                durationSec = durationSec,
                domainId = state.domainId,
                attempts = attempts
            )
            refreshDashboardStats()
        }

        _quizState.value = state.copy(isFinished = true)
    }

    fun exitQuizSession() {
        _quizState.value = QuizState()
    }

    // --- Flashcard Operations ---
    fun toggleFlashcardFlip() {
        _flashcardFlipped.value = !_flashcardFlipped.value
    }

    fun rateFlashcard(card: FlashcardEntity, rating: String) {
        viewModelScope.launch {
            studyRepository.updateFlashcardReview(card, rating)
            _flashcardFlipped.value = false
            if (_currentFlashcardIndex.value >= flashcards.value.size - 1) {
                _currentFlashcardIndex.value = 0
            }
            refreshDashboardStats()
        }
    }

    fun nextFlashcard() {
        _flashcardFlipped.value = false
        if (flashcards.value.isNotEmpty()) {
            _currentFlashcardIndex.value = (_currentFlashcardIndex.value + 1) % flashcards.value.size
        }
    }

    fun previousFlashcard() {
        _flashcardFlipped.value = false
        if (flashcards.value.isNotEmpty()) {
            val size = flashcards.value.size
            _currentFlashcardIndex.value = (_currentFlashcardIndex.value - 1 + size) % size
        }
    }

    // --- Lab Operations ---
    fun updateLabStatus(lab: LabEntity, status: String) {
        viewModelScope.launch {
            studyRepository.updateLabStatus(lab, status)
            refreshDashboardStats()
        }
    }

    // --- Settings Operations ---
    fun setExamVersion(version: String) {
        viewModelScope.launch {
            settingsRepository.setExamVersion(version)
        }
    }

    fun setExamDate(date: String?) {
        viewModelScope.launch {
            if (date != null) settingsRepository.setExamDate(date)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDarkTheme(enabled)
        }
    }

    fun setAiSettings(baseUrl: String, model: String, apiKey: String) {
        viewModelScope.launch {
            settingsRepository.setAiSettings(baseUrl, model, apiKey)
        }
    }

    // --- AI Operations ---
    fun sendAiMessage(prompt: String) {
        if (prompt.isBlank() || _isGenerating.value) return
        val userMsg = Message("user", prompt)
        _chatMessages.value = _chatMessages.value + userMsg
        _isGenerating.value = true

        viewModelScope.launch {
            val history = _chatMessages.value
            val assistantMsgHolder = Message("assistant", "")
            _chatMessages.value = _chatMessages.value + assistantMsgHolder

            try {
                aiTutorClient.streamChat(
                    baseUrl = aiBaseUrl.value,
                    model = aiModel.value,
                    apiKey = aiApiKey.value,
                    history = history
                ).collect { chunk ->
                    val currentList = _chatMessages.value.toMutableList()
                    if (currentList.isNotEmpty()) {
                        val last = currentList.last()
                        currentList[currentList.size - 1] = last.copy(content = last.content + chunk)
                        _chatMessages.value = currentList
                    }
                }
            } catch (e: Exception) {
                val currentList = _chatMessages.value.toMutableList()
                if (currentList.isNotEmpty()) {
                    val last = currentList.last()
                    currentList[currentList.size - 1] = last.copy(content = last.content + "\n[Error: ${e.localizedMessage}]")
                    _chatMessages.value = currentList
                }
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = emptyList()
    }

    private fun parseJsonList(jsonStr: String): List<String> {
        return try {
            val parsed = Json.parseToJsonElement(jsonStr).jsonArray
            parsed.map { it.jsonPrimitive.content }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun parseJsonIntList(jsonStr: String): List<Int> {
        return try {
            val parsed = Json.parseToJsonElement(jsonStr).jsonArray
            parsed.map { it.jsonPrimitive.int }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
