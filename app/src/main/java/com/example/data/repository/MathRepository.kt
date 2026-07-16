package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.*
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class MathRepository(private val appDao: AppDao) {

    val quizHistory: Flow<List<QuizHistory>> = appDao.getAllQuizHistory()
    val lessonProgress: Flow<List<LessonProgress>> = appDao.getAllLessonProgress()
    val chatHistory: Flow<List<ChatHistory>> = appDao.getAllChatHistory()

    suspend fun addQuizHistory(history: QuizHistory) {
        appDao.insertQuizHistory(history)
        // Check if there is a corresponding lesson progress to update
        val lessonId = getLessonIdByCategory(history.category)
        if (lessonId != null) {
            val isCompleted = history.score >= (history.totalQuestions * 0.7) // 70% to pass
            appDao.insertLessonProgress(
                LessonProgress(
                    id = lessonId,
                    title = getLessonTitleById(lessonId),
                    category = history.category,
                    isCompleted = isCompleted,
                    highScore = history.score,
                    unlocked = true
                )
            )
            // Unlock next lesson if completed!
            val nextLessonId = getNextLessonId(lessonId)
            if (nextLessonId != null && isCompleted) {
                appDao.insertLessonProgress(
                    LessonProgress(
                        id = nextLessonId,
                        title = getLessonTitleById(nextLessonId),
                        category = getCategoryByLessonId(nextLessonId),
                        isCompleted = false,
                        highScore = 0,
                        unlocked = true
                    )
                )
            }
        }
    }

    suspend fun clearQuizHistory() {
        appDao.clearQuizHistory()
    }

    suspend fun addChat(chat: ChatHistory) {
        appDao.insertChat(chat)
    }

    suspend fun clearChatHistory() {
        appDao.clearChatHistory()
    }

    suspend fun initDefaultLessonsIfEmpty(currentList: List<LessonProgress>) {
        if (currentList.isEmpty()) {
            val defaultLessons = listOf(
                LessonProgress("arithmetic_add", "Phép cộng trong phạm vi 100", "Phép cộng", false, 0, true),
                LessonProgress("arithmetic_sub", "Phép trừ trong phạm vi 100", "Phép trừ", false, 0, false),
                LessonProgress("arithmetic_mul", "Phép nhân & Bảng cửu chương", "Phép nhân", false, 0, false),
                LessonProgress("arithmetic_div", "Phép chia & Số dư", "Phép chia", false, 0, false),
                LessonProgress("fractions_basic", "Khái niệm & Đọc phân số", "Phân số", false, 0, false),
                LessonProgress("geometry_rect", "Chu vi & Diện tích Hình phẳng", "Hình học", false, 0, false),
                LessonProgress("equation_x", "Tìm X - Phương trình đơn giản", "Tìm ẩn số X", false, 0, false)
            )
            appDao.insertAllLessonProgress(defaultLessons)
        }
    }

    suspend fun askGeminiTutor(prompt: String, contextHistory: List<ChatHistory>): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Xin chào! Hiện tại khoá API Key của Gemini chưa được cấu hình đầy đủ. Hãy thiết lập API Key trong bảng điều khiển Secrets của AI Studio để mở khoá toàn bộ tính năng gia sư toán nhé! Dưới đây là giải đáp ngắn bằng logic của ứng dụng: Vui lòng tự giải toán!"
        }

        // Build contents including chat history for context
        val apiContents = mutableListOf<Content>()
        
        // Add a few turns of history to prevent token explosion
        contextHistory.takeLast(10).forEach { chat ->
            val role = if (chat.sender == "user") "user" else "model"
            // Note: direct REST requires contents with parts
            // But we'll just format history into a single combined prompt or keep standard contents
            // For standard conversational api:
            // Retrofit needs Contents list where each turn has parts. Let's build that.
        }

        // To make it simple and extremely robust, we can pass the history combined into a clear tutor prompt:
        val historyFormatted = contextHistory.takeLast(8).joinToString("\n") {
            "${if (it.sender == "user") "Học sinh" else "Gia sư AI"}: ${it.message}"
        }

        val fullPrompt = if (historyFormatted.isNotEmpty()) {
            "Lịch sử trò chuyện:\n$historyFormatted\n\nHọc sinh hỏi câu mới: $prompt\n\nHãy giải thích chi tiết, từng bước một, dễ hiểu và truyền cảm hứng học tập bằng tiếng Việt."
        } else {
            prompt
        }

        val systemPrompt = "Bạn là một gia sư toán tiểu học và trung học cơ sở thân thiện, tận tâm bằng tiếng Việt. Hãy giải thích các bài toán từng bước một (step-by-step), sử dụng cách ví von thực tế, dễ hiểu, trình bày đẹp mắt, rõ ràng."

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = fullPrompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt))),
            generationConfig = GenerationConfig(temperature = 0.7)
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Gia sư AI bận một chút, vui lòng thử lại sau!"
        } catch (e: Exception) {
            "Có lỗi xảy ra khi kết nối với Gia sư AI: ${e.localizedMessage}. Vui lòng kiểm tra lại API Key hoặc kết nối mạng."
        }
    }

    // Helpers
    private fun getLessonIdByCategory(category: String): String? {
        return when (category) {
            "Phép cộng" -> "arithmetic_add"
            "Phép trừ" -> "arithmetic_sub"
            "Phép nhân" -> "arithmetic_mul"
            "Phép chia" -> "arithmetic_div"
            "Phân số" -> "fractions_basic"
            "Hình học" -> "geometry_rect"
            "Tìm ẩn số X" -> "equation_x"
            else -> null
        }
    }

    private fun getCategoryByLessonId(id: String): String {
        return when (id) {
            "arithmetic_add" -> "Phép cộng"
            "arithmetic_sub" -> "Phép trừ"
            "arithmetic_mul" -> "Phép nhân"
            "arithmetic_div" -> "Phép chia"
            "fractions_basic" -> "Phân số"
            "geometry_rect" -> "Hình học"
            "equation_x" -> "Tìm ẩn số X"
            else -> "Toán học"
        }
    }

    private fun getLessonTitleById(id: String): String {
        return when (id) {
            "arithmetic_add" -> "Phép cộng trong phạm vi 100"
            "arithmetic_sub" -> "Phép trừ trong phạm vi 100"
            "arithmetic_mul" -> "Phép nhân & Bảng cửu chương"
            "arithmetic_div" -> "Phép chia & Số dư"
            "fractions_basic" -> "Khái niệm & Đọc phân số"
            "geometry_rect" -> "Chu vi & Diện tích Hình phẳng"
            "equation_x" -> "Tìm X - Phương trình đơn giản"
            else -> "Toán học"
        }
    }

    private fun getNextLessonId(id: String): String? {
        return when (id) {
            "arithmetic_add" -> "arithmetic_sub"
            "arithmetic_sub" -> "arithmetic_mul"
            "arithmetic_mul" -> "arithmetic_div"
            "arithmetic_div" -> "fractions_basic"
            "fractions_basic" -> "geometry_rect"
            "geometry_rect" -> "equation_x"
            else -> null
        }
    }
}
