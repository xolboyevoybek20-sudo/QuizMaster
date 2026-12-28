package com.quizmaster.videomaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

val sampleQuestions = listOf(
    QuizQuestion(
        question = "Dunyodagi eng baland cho'qqi qaysi?",
        options = listOf("K2", "Everest", "Kilimanjaro", "Elbrus"),
        correctIndex = 1
    ),
    QuizQuestion(
        question = "Quyosh tizimidagi eng katta sayyora qaysi?",
        options = listOf("Mars", "Venera", "Yupiter", "Saturn"),
        correctIndex = 2
    ),
    QuizQuestion(
        question = "O'zbekiston poytaxti qaysi shahar?",
        options = listOf("Samarqand", "Buxoro", "Xiva", "Toshkent"),
        correctIndex = 3
    ),
    QuizQuestion(
        question = "Suvning kimyoviy formulasi qaysi?",
        options = listOf("H2O", "CO2", "O2", "NaCl"),
        correctIndex = 0
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuizMasterApp()
        }
    }
}

@Composable
fun QuizMasterApp() {
    var screen by remember { mutableStateOf("home") } // home, quiz, result
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }

    val bgBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        when (screen) {
            "home" -> HomeScreen(
                onStartClick = {
                    currentQuestionIndex = 0
                    score = 0
                    screen = "quiz"
                }
            )
            "quiz" -> QuizScreen(
                question = sampleQuestions[currentQuestionIndex],
                questionNumber = currentQuestionIndex + 1,
                totalQuestions = sampleQuestions.size,
                onAnswerSelected = { isCorrect ->
                    if (isCorrect) score++
                },
                onNext = {
                    if (currentQuestionIndex + 1 < sampleQuestions.size) {
                        currentQuestionIndex++
                    } else {
                        screen = "result"
                    }
                }
            )
            "result" -> ResultScreen(
                score = score,
                total = sampleQuestions.size,
                onRestart = {
                    currentQuestionIndex = 0
                    score = 0
                    screen = "quiz"
                },
                onHome = { screen = "home" }
            )
        }
    }
}

@Composable
fun HomeScreen(onStartClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "QUIZ MASTER",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF38BDF8),
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Video Maker — 2-bosqich",
            fontSize = 18.sp,
            color = Color(0xFF94A3B8)
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onStartClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(60.dp)
        ) {
            Text(
                text = "YANGI QUIZ BOSHLASH",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
        }
    }
}

@Composable
fun QuizScreen(
    question: QuizQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    onAnswerSelected: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    var selectedOption by remember(questionNumber) { mutableStateOf<Int?>(null) }
    var timeLeft by remember(questionNumber) { mutableStateOf(10) }

    LaunchedEffect(questionNumber, selectedOption) {
        if (selectedOption == null) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            if (timeLeft == 0 && selectedOption == null) {
                selectedOption = -1 // vaqt tugadi
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Tepada savol raqami va taymer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Savol $questionNumber / $totalQuestions",
                color = Color(0xFF94A3B8),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (timeLeft <= 3) Color(0xFFEF4444) else Color(0xFF334155))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$timeLeft s",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Savol kartasi
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Text(
                text = question.question,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }

        // Variantlar (A, B, C, D)
        val labels = listOf("A", "B", "C", "D")
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            question.options.forEachIndexed { index, optionText ->
                val isAnswered = selectedOption != null
                val isCorrect = index == question.correctIndex
                val isSelected = index == selectedOption

                val targetColor = when {
                    !isAnswered -> Color(0xFF334155)
                    isCorrect -> Color(0xFF22C55E) // Yashil
                    isSelected && !isCorrect -> Color(0xFFEF4444) // Qizil
                    else -> Color(0xFF334155)
                }
                val bgColor by animateColorAsState(targetColor, label = "optionColor")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor)
                        .clickable(enabled = !isAnswered) {
                            selectedOption = index
                            onAnswerSelected(isCorrect)
                        }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F172A).copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labels[index],
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = optionText,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Keyingi savol tugmasi
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            contentAlignment = Alignment.Center
        ) {
            if (selectedOption != null) {
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (questionNumber == totalQuestions) "NATIJANI KO'RISH" else "KEYINGI SAVOL",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }
            }
        }
    }
}

@Composable
fun ResultScreen(
    score: Int,
    total: Int,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "NATIJA",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF38BDF8)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "$score / $total",
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (score == total) "Ajoyib natija!" else "Yana urinib ko'ring!",
            fontSize = 18.sp,
            color = Color(0xFF94A3B8)
        )
        Spacer(modifier = Modifier.height(40.dp))
        Button(
            onClick = onRestart,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(54.dp)
        ) {
            Text(
                text = "QAYTA O'YNASH",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onHome,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(54.dp)
        ) {
            Text(
                text = "BOSH MENYU",
                fontSize = 16.sp,
                color = Color.White
            )
        }
    }
}
