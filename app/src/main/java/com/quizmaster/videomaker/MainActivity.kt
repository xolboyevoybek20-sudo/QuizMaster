package com.quizmaster.videomaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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

enum class QuizCategory(val title: String, val desc: String) {
    ODD_ONE_OUT("FIND THE ODD ONE OUT", "4x4 dan 8x8 gacha farqni toping"),
    ANIMAL_EMOJI("GUESS THE ANIMAL", "Emoji orqali hayvonni toping"),
    FOOD("GUESS THE FOOD", "Emoji orqali taomni toping"),
    SPOT_DIFF("SPOT THE DIFFERENCE", "Farqlarni toping")
}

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

val bgBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                QuizMasterBaseApp()
            }
        }
    }
}

@Composable
fun QuizMasterBaseApp() {
    var currentScreen by remember { mutableStateOf("home") } // home, categories, config, quiz, result
    var selectedCategory by remember { mutableStateOf<QuizCategory?>(null) }
    
    var isLongVideo by remember { mutableStateOf(true) }
    var totalQuestions by remember { mutableStateOf(4) }
    var timerSeconds by remember { mutableStateOf(7) }
    var score by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        when (currentScreen) {
            "home" -> HomeScreen(
                onStartClick = { currentScreen = "categories" }
            )
            "categories" -> CategorySelectionScreen(
                onCategorySelect = { category ->
                    selectedCategory = category
                    currentScreen = "config"
                },
                onBack = { currentScreen = "home" }
            )
            "config" -> ConfigScreen(
                category = selectedCategory!!,
                isLongVideo = isLongVideo,
                onFormatChange = { isLongVideo = it },
                totalQuestions = totalQuestions,
                onCountChange = { totalQuestions = it },
                timerSeconds = timerSeconds,
                onTimerChange = { timerSeconds = it },
                onStartGame = {
                    score = 0
                    currentScreen = "quiz"
                },
                onBack = { currentScreen = "categories" }
            )
            "quiz" -> QuizScreen(
                question = sampleQuestions[0],
                questionNumber = 1,
                totalQuestions = totalQuestions,
                timerSeconds = timerSeconds,
                onAnswerSelected = { isCorrect ->
                    if (isCorrect) score++
                },
                onNext = {
                    currentScreen = "result"
                }
            )
            "result" -> ResultScreen(
                score = score,
                total = totalQuestions,
                onRestart = {
                    score = 0
                    currentScreen = "quiz"
                },
                onHome = { currentScreen = "home" }
            )
        }
    }
}

@Composable
fun HomeScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "QUIZ MASTER",
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF38BDF8),
            letterSpacing = 3.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "YouTube Video Maker Pro",
            fontSize = 16.sp,
            color = Color(0xFF94A3B8)
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onStartClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(65.dp)
        ) {
            Text(
                text = "YANGI LOYIHA YARATISH",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun CategorySelectionScreen(
    onCategorySelect: (QuizCategory) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "VIKTORINA TURINI TANLANG",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(QuizCategory.entries.toTypedArray()) { category ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (category == QuizCategory.ODD_ONE_OUT)
                            Color(0xFF334155) else Color(0xFF1E293B)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(110.dp)
                        .clickable { onCategorySelect(category) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = category.title,
                            color = Color(0xFF38BDF8),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = category.desc,
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ORQAGA", color = Color.White)
        }
    }
}

@Composable
fun ConfigScreen(
    category: QuizCategory,
    isLongVideo: Boolean,
    onFormatChange: (Boolean) -> Unit,
    totalQuestions: Int,
    onCountChange: (Int) -> Unit,
    timerSeconds: Int,
    onTimerChange: (Int) -> Unit,
    onStartGame: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "SOZLAMALAR: ${category.title}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text("1. VIDEO FORMATI", color = Color(0xFF94A3B8), fontSize = 13.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Button(
                    onClick = { onFormatChange(true) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLongVideo) Color(0xFF38BDF8) else Color(0xFF334155)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("16:9 YOUTUBE", color = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onFormatChange(false) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isLongVideo) Color(0xFF38BDF8) else Color(0xFF334155)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("9:16 SHORTS", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("2. SAVOLLAR SONI: $totalQuestions", color = Color(0xFF94A3B8), fontSize = 13.sp)
            Slider(
                value = totalQuestions.toFloat(),
                onValueChange = { onCountChange(it.toInt()) },
                valueRange = 4f..10f,
                steps = 1
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("3. TAYMER (SONIYA): $timerSeconds s", color = Color(0xFF94A3B8), fontSize = 13.sp)
            Slider(
                value = timerSeconds.toFloat(),
                onValueChange = { onTimerChange(it.toInt()) },
                valueRange = 5f..15f
            )
        }

        Button(
            onClick = onStartGame,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text(
                text = "O'YINNI BOSHLASH",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun QuizScreen(
    question: QuizQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    timerSeconds: Int,
    onAnswerSelected: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var timeLeft by remember { mutableStateOf(timerSeconds) }

    LaunchedEffect(Unit) {
        while (timeLeft > 0 && selectedOption == null) {
            delay(1000L)
            timeLeft--
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Savol $questionNumber / $totalQuestions",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$timeLeft s",
                color = Color(0xFF38BDF8),
                fontWeight = FontWeight.Bold
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = question.question,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEachIndexed { index, optionText ->
                val isAnswered = selectedOption != null
                val isCorrect = index == question.correctIndex
                val isSelected = index == selectedOption

                val targetColor = when {
                    !isAnswered -> Color(0xFF334155)
                    isCorrect -> Color(0xFF22C55E)
                    isSelected && !isCorrect -> Color(0xFFEF4444)
                    else -> Color(0xFF334155)
                }
                val bgColor by animateColorAsState(targetColor, label = "optionColor")

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .clickable(enabled = !isAnswered) {
                            selectedOption = index
                            onAnswerSelected(isCorrect)
                        }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = optionText, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedOption != null) {
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text("KEYINGISI", fontWeight = FontWeight.Bold)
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
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "NATIJA",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF38BDF8)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "$score / $total",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("QAYTA O'YNASH")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("BOSH MENYU")
        }
    }
}
