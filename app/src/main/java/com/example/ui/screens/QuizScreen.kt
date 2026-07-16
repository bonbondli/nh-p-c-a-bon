package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MathQuestion
import com.example.ui.theme.MathIndigo
import com.example.ui.viewmodel.MathViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: MathViewModel,
    onNavigateToAiTutor: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questions by viewModel.currentQuizQuestions.collectAsStateWithLifecycle()
    val currentIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val score by viewModel.quizScore.collectAsStateWithLifecycle()
    val selectedAnswer by viewModel.selectedAnswer.collectAsStateWithLifecycle()
    val showExplanation by viewModel.showExplanation.collectAsStateWithLifecycle()
    val finished by viewModel.quizFinished.collectAsStateWithLifecycle()
    val category by viewModel.quizCategory.collectAsStateWithLifecycle()
    val difficulty by viewModel.quizDifficulty.collectAsStateWithLifecycle()

    val currentQuestion = questions.getOrNull(currentIndex)

    // Scratchpad canvas states
    var showScratchpad by remember { mutableStateOf(false) }
    val paths = remember { mutableStateListOf<StrokePath>() }
    val currentPathState = remember { mutableStateOf<StrokePath?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$category - Mức $difficulty", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("quiz_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (!finished && currentQuestion != null) {
                        IconButton(
                            onClick = { showScratchpad = !showScratchpad },
                            modifier = Modifier.testTag("toggle_scratchpad")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Create,
                                contentDescription = "Bảng nháp",
                                tint = if (showScratchpad) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (finished) {
                // --- Finish / Result Screen ---
                QuizResultView(
                    score = score,
                    total = questions.size,
                    category = category,
                    difficulty = difficulty,
                    onReturnHome = onNavigateBack
                )
            } else if (currentQuestion == null) {
                // Empty state loading
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                // --- Active Quiz View ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Progress Indicator
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Câu hỏi ${currentIndex + 1} / ${questions.size}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Đúng: $score",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / questions.size },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }

                    // Scratchpad drawing canvas
                    AnimatedVisibility(
                        visible = showScratchpad,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .shadow(2.dp, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Background Grid lines
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val gridColor = Color.LightGray.copy(alpha = 0.3f)
                                    val step = 20.dp.toPx()
                                    // Draw horizontal grid lines
                                    for (y in 0..size.height.toInt() step step.toInt()) {
                                        drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth = 1f)
                                    }
                                    // Draw vertical grid lines
                                    for (x in 0..size.width.toInt() step step.toInt()) {
                                        drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth = 1f)
                                    }
                                }

                                // Interactive canvas
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(Unit) {
                                            detectDragGestures(
                                                onDragStart = { offset ->
                                                    val path = Path().apply { moveTo(offset.x, offset.y) }
                                                    val stroke = StrokePath(path, offset)
                                                    currentPathState.value = stroke
                                                    paths.add(stroke)
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    val activePath = currentPathState.value
                                                    if (activePath != null) {
                                                        val last = activePath.lastPoint + dragAmount
                                                        activePath.path.lineTo(last.x, last.y)
                                                        activePath.lastPoint = last
                                                        // Force update canvas
                                                        val index = paths.indexOf(activePath)
                                                        if (index != -1) {
                                                            paths[index] = activePath.copy(lastPoint = last)
                                                        }
                                                    }
                                                },
                                                onDragEnd = {
                                                    currentPathState.value = null
                                                }
                                            )
                                        }
                                ) {
                                    paths.forEach { strokePath ->
                                        drawPath(
                                            path = strokePath.path,
                                            color = MathIndigo,
                                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }

                                // Title and action buttons over canvas
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp)
                                        .align(Alignment.BottomEnd),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Bảng viết nháp",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IconButton(
                                            onClick = { paths.clear() },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Xóa nháp",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { showScratchpad = false },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Đóng nháp",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Main Scrollable Quiz Container
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Question Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(2.dp, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = currentQuestion.question,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Answer Options Grid/List
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            currentQuestion.options.forEach { option ->
                                val isSelected = selectedAnswer == option
                                val isCorrect = option == currentQuestion.correctAnswer
                                val hasAnswered = selectedAnswer != null

                                val buttonColor = when {
                                    isSelected && isCorrect -> Color(0xFF10B981) // Green
                                    isSelected && !isCorrect -> Color(0xFFEF4444) // Red
                                    hasAnswered && isCorrect -> Color(0xFF10B981).copy(alpha = 0.8f) // Highlight correct
                                    else -> MaterialTheme.colorScheme.surface
                                }

                                val textColor = when {
                                    isSelected || (hasAnswered && isCorrect) -> Color.White
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = when {
                                                isSelected && isCorrect -> Color(0xFF10B981)
                                                isSelected && !isCorrect -> Color(0xFFEF4444)
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !hasAnswered) {
                                            viewModel.selectAnswer(option)
                                        }
                                        .shadow(1.dp),
                                    colors = CardDefaults.cardColors(containerColor = buttonColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = option,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (hasAnswered) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                contentDescription = null,
                                                tint = textColor
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Explanation and AI Button Card
                        AnimatedVisibility(
                            visible = showExplanation,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(1.dp, RoundedCornerShape(14.dp)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            "Lời Giải Chi Tiết",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = currentQuestion.explanation,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Interactive Context-Aware Ask AI Button
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.sendQuickAiMessage(
                                                "Chào gia sư AI, em vừa làm bài toán này: \"${currentQuestion.question}\". " +
                                                "Đáp án đúng là ${currentQuestion.correctAnswer}. " +
                                                "Anh/chị gia sư có thể giảng giải chi tiết hơn cách tư duy để giải bài toán này và cho em một ví dụ tương tự được không?"
                                            )
                                            onNavigateToAiTutor()
                                        }
                                        .shadow(3.dp, RoundedCornerShape(14.dp)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Chat,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onTertiary
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Nhờ Gia Sư AI Giảng Lại",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                            Text(
                                                "Bấm để gửi bài toán này cho gia sư AI giải thích thêm",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                                            )
                                        }
                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(48.dp))
                    }

                    // Next/Done Button Bar at the bottom
                    if (selectedAnswer != null) {
                        Button(
                            onClick = { viewModel.nextQuestion() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(4.dp, RoundedCornerShape(12.dp))
                                .testTag("next_question_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (currentIndex + 1 < questions.size) "Câu Tiếp Theo" else "Hoàn Thành",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun QuizResultView(
    score: Int,
    total: Int,
    category: String,
    difficulty: String,
    onReturnHome: () -> Unit
) {
    val xpEarned = (score * 10) + (if (score == total && total > 0) 20 else 0)
    val percentage = if (total > 0) (score.toFloat() / total * 100).toInt() else 0

    val congratsMessage = when {
        percentage == 100 -> "Xuất sắc! Thần đồng toán học!"
        percentage >= 70 -> "Tốt lắm! Bạn đã vượt qua bài học!"
        else -> "Cố gắng lên nhé! Luyện tập nhiều hơn để nâng điểm nhé!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (percentage >= 70) Icons.Default.EmojiEvents else Icons.Default.School,
                contentDescription = null,
                tint = if (percentage >= 70) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(64.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Kết Quả Luyện Tập",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = congratsMessage,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ResultRow(label = "Chủ đề:", value = category)
                ResultRow(label = "Mức độ:", value = difficulty)
                ResultRow(label = "Số câu đúng:", value = "$score / $total")
                ResultRow(label = "Điểm số đạt được:", value = "$percentage%")
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                ResultRow(
                    label = "Điểm kinh nghiệm thưởng:",
                    value = "+$xpEarned XP",
                    valueColor = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onReturnHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("result_home_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Trở Về Trang Chủ", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ResultRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Text(value, fontSize = 14.sp, fontWeight = fontWeight, color = valueColor)
    }
}

// Data class for drawing on canvas
data class StrokePath(
    val path: Path,
    var lastPoint: Offset
)
