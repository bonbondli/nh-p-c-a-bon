package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatHistory
import com.example.data.local.LessonProgress
import com.example.data.local.QuizHistory
import com.example.data.model.MathQuestion
import com.example.data.model.MathQuestionGenerator
import com.example.data.repository.MathRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MathViewModel(private val repository: MathRepository) : ViewModel() {

    // --- Database / App States ---
    val quizHistory: StateFlow<List<QuizHistory>> = repository.quizHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lessonProgress: StateFlow<List<LessonProgress>> = repository.lessonProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatHistory: StateFlow<List<ChatHistory>> = repository.chatHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Dashboard Aggregated Stats ---
    val totalXp: StateFlow<Int> = quizHistory.map { list ->
        list.sumOf { it.xpEarned }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val currentStreak: StateFlow<Int> = quizHistory.map { list ->
        if (list.isEmpty()) return@map 0
        // Calculate consecutive active days (simplified streak calculation)
        val sortedDays = list.map { 
            val date = java.util.Date(it.timestamp)
            // Format to Year-Month-Day
            val sdf = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault())
            sdf.format(date)
        }.distinct().sortedDescending()

        var streak = 0
        if (sortedDays.isNotEmpty()) {
            val sdf = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault())
            val todayStr = sdf.format(java.util.Date())
            val calendar = java.util.Calendar.getInstance()
            var checkStr = todayStr

            // Check if user was active today or yesterday to continue streak
            val wasActiveToday = sortedDays.contains(todayStr)
            calendar.add(java.util.Calendar.DAY_OF_YEAR, -1)
            val yesterdayStr = sdf.format(calendar.time)
            val wasActiveYesterday = sortedDays.contains(yesterdayStr)

            if (wasActiveToday || wasActiveYesterday) {
                var currentCheck = if (wasActiveToday) todayStr else yesterdayStr
                var checkIndex = sortedDays.indexOf(currentCheck)
                if (checkIndex != -1) {
                    streak = 1
                    calendar.time = sdf.parse(currentCheck) ?: java.util.Date()
                    while (true) {
                        calendar.add(java.util.Calendar.DAY_OF_YEAR, -1)
                        val prevDayStr = sdf.format(calendar.time)
                        if (sortedDays.contains(prevDayStr)) {
                            streak++
                        } else {
                            break
                        }
                    }
                }
            }
        }
        streak
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- Badges Status ---
    val badges: StateFlow<List<Badge>> = quizHistory.map { list ->
        val xp = list.sumOf { it.xpEarned }
        val correctTotal = list.sumOf { it.score }
        val distinctCategories = list.map { it.category }.distinct().size

        listOf(
            Badge("Thành viên mới", "Làm bài trắc nghiệm toán đầu tiên", "ic_badge_welcome", list.isNotEmpty()),
            Badge("Chuyên gia số học", "Đạt hơn 100 XP trong ứng dụng", "ic_badge_arithmetic", xp >= 100),
            Badge("Vua giải toán", "Giải đúng tổng cộng 20 câu hỏi", "ic_badge_king", correctTotal >= 20),
            Badge("Nhà toán học đa tài", "Hoàn thành bài trắc nghiệm ở 3 chủ đề khác nhau", "ic_badge_polymath", distinctCategories >= 3),
            Badge("Thần đồng tính nhẩm", "Đạt điểm tuyệt đối ở bất kỳ độ khó nào", "ic_badge_genius", list.any { it.score == it.totalQuestions })
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Quiz States ---
    private val _currentQuizQuestions = MutableStateFlow<List<MathQuestion>>(emptyList())
    val currentQuizQuestions: StateFlow<List<MathQuestion>> = _currentQuizQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _selectedAnswer = MutableStateFlow<String?>(null)
    val selectedAnswer: StateFlow<String?> = _selectedAnswer.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    private val _quizCategory = MutableStateFlow("")
    val quizCategory: StateFlow<String> = _quizCategory.asStateFlow()

    private val _quizDifficulty = MutableStateFlow("Dễ")
    val quizDifficulty: StateFlow<String> = _quizDifficulty.asStateFlow()

    private val _showExplanation = MutableStateFlow(false)
    val showExplanation: StateFlow<Boolean> = _showExplanation.asStateFlow()

    // --- AI Tutor State ---
    private val _aiMessageInput = MutableStateFlow("")
    val aiMessageInput: StateFlow<String> = _aiMessageInput.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    init {
        // Pre-populate lessons if empty
        viewModelScope.launch {
            repository.lessonProgress.first() // wait for initial load or wait for collection
            // We call it when the repository list is updated
            repository.lessonProgress.collectLatest { list ->
                repository.initDefaultLessonsIfEmpty(list)
            }
        }
    }

    // --- Actions ---

    fun startNewQuiz(category: String, difficulty: String, count: Int = 5) {
        _quizCategory.value = category
        _quizDifficulty.value = difficulty
        _currentQuizQuestions.value = MathQuestionGenerator.generateQuestions(category, difficulty, count)
        _currentQuestionIndex.value = 0
        _quizScore.value = 0
        _selectedAnswer.value = null
        _quizFinished.value = false
        _showExplanation.value = false
    }

    fun selectAnswer(answer: String) {
        if (_selectedAnswer.value != null) return // Already answered
        _selectedAnswer.value = answer
        val currentQuestion = _currentQuizQuestions.value.getOrNull(_currentQuestionIndex.value)
        if (currentQuestion != null && answer == currentQuestion.correctAnswer) {
            _quizScore.value += 1
        }
        _showExplanation.value = true
    }

    fun nextQuestion() {
        val nextIndex = _currentQuestionIndex.value + 1
        if (nextIndex < _currentQuizQuestions.value.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedAnswer.value = null
            _showExplanation.value = false
        } else {
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        _quizFinished.value = true
        val score = _quizScore.value
        val total = _currentQuizQuestions.value.size
        // Calculate XP: 10 XP per correct answer + 20 XP bonus for perfect score
        val xpEarned = (score * 10) + (if (score == total && total > 0) 20 else 0)

        viewModelScope.launch {
            repository.addQuizHistory(
                QuizHistory(
                    category = _quizCategory.value,
                    difficulty = _quizDifficulty.value,
                    score = score,
                    totalQuestions = total,
                    xpEarned = xpEarned
                )
            )
        }
    }

    // --- AI Tutor Actions ---

    fun updateAiMessageInput(text: String) {
        _aiMessageInput.value = text
    }

    fun sendAiMessage(message: String) {
        if (message.isBlank()) return
        val userMsg = message.trim()
        _aiMessageInput.value = ""
        _aiLoading.value = true

        viewModelScope.launch {
            // Save User message
            repository.addChat(ChatHistory(sender = "user", message = userMsg))
            
            // Get current history for context
            val currentHistory = repository.chatHistory.first()

            // Ask Gemini API
            val responseText = repository.askGeminiTutor(userMsg, currentHistory)

            // Save AI Response
            repository.addChat(ChatHistory(sender = "ai", message = responseText))
            _aiLoading.value = false
        }
    }

    fun sendQuickAiMessage(prompt: String) {
        sendAiMessage(prompt)
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearQuizHistory()
        }
    }
}

data class Badge(
    val name: String,
    val description: String,
    val iconId: String,
    val isUnlocked: Boolean
)

class MathViewModelFactory(private val repository: MathRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MathViewModel::class.java)) {
            return MathViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
