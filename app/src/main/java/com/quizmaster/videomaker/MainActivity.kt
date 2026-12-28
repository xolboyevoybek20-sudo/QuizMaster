package com.quizmaster.videomaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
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

enum class QuizCategory(val title: String, val desc: String, val icon: String) {
    ORTIQCHASINI_TOP("ORTIQCHASINI TOP", "Kataklar ichidan farqli rasmni toping", "🔍"),
    HAYVONNI_TOP("HAYVONNI TOP", "Rasmga qarab hayvonni toping", "🦁"),
    TAOMNI_TOP("TAOMNI TOP", "Rasmga qarab taomni toping", "🍕"),
    FARQINI_TOP("FARQINI TOP", "Rasmlar orasidagi farqni toping", "🎯")
}

data class VisualQuestion(
    val title: String,
    val bigEmoji: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val gridItems: List<String> = emptyList(),
    val gridCols: Int = 3,
    val oddIndex: Int = 0
)

fun getQuestionsForCategory(category: QuizCategory): List<VisualQuestion> {
    return when (category) {
        QuizCategory.ORTIQCHASINI_TOP -> listOf(
            VisualQuestion(
                title = "Qaysi biri ortiqcha?",
                gridItems = listOf("🍎", "🍎", "🍎", "🍎", "🍐", "🍎", "🍎", "🍎", "🍎"),
                gridCols = 3,
                oddIndex = 4
            ),
            VisualQuestion(
                title = "Farqli hayvonni toping!",
                gridItems = listOf("🐶", "🐶", "🐶", "🐱", "🐶", "🐶", "🐶", "🐶", "🐶"),
                gridCols = 3,
                oddIndex = 3
            ),
            VisualQuestion(
                title = "Boshqacha yulduzni toping!",
                gridItems = listOf(
                    "⭐", "⭐", "⭐", "⭐",
                    "⭐", "⭐", "🌟", "⭐",
                    "⭐", "⭐", "⭐", "⭐",
                    "⭐", "⭐", "⭐", "⭐"
                ),
                gridCols = 4,
                oddIndex = 6
            ),
            VisualQuestion(
                title = "Qaysi mashina farqli?",
                gridItems = listOf(
                    "🚗", "🚗", "🚗", "🚗",
                    "🚗", "🚗", "🚗", "🚗",
                    "🚕", "🚗", "🚗", "🚗",
                    "🚗", "🚗", "🚗", "🚗"
                ),
                gridCols = 4,
                oddIndex = 8
            )
        )
        QuizCategory.HAYVONNI_TOP -> listOf(
            VisualQuestion("Bu qaysi hayvon?", "🦁", listOf("Arslon", "Yo'lbars", "Ayiq", "Bo'ri"), 0),
            VisualQuestion("Bu qaysi hayvon?", "🐘", listOf("Karkidon", "Fil", "Begemot", "Jirafa"), 1),
            VisualQuestion("Bu qaysi hayvon?", "🐧", listOf("O'rdak", "Qarg'a", "Pingvin", "Burgut"), 2),
            VisualQuestion("Bu qaysi hayvon?", "🦒", listOf("Zebra", "Ot", "Tuya", "Jirafa"), 3)
        )
        QuizCategory.TAOMNI_TOP -> listOf(
            VisualQuestion("Bu qaysi taom?", "🍕", listOf("Pizza", "Burger", "Lavash", "Sushi"), 0),
            VisualQuestion("Bu qaysi meva?", "🍉", listOf("Qovun", "Tarvuz", "Olma", "Anor"), 1),
            VisualQuestion("Bu qaysi taom?", "🍔", listOf("Hot-dog", "Somsa", "Burger", "Pitsa"), 2),
            VisualQuestion("Bu qaysi shirinlik?", "🍩", listOf("Tort", "Muzqaymoq", "Shokolad", "Pontchik"), 3)
        )
        QuizCategory.FARQINI_TOP -> listOf(
            VisualQuestion(
                title = "Qaysi belgi boshqacha?",
                gridItems = listOf("⚽", "⚽", "⚽", "⚽", "⚽", "🏀", "⚽", "⚽", "⚽"),
                gridCols = 3,
                oddIndex = 5
            ),
            VisualQuestion(
                title = "Farqli smaylikni toping!",
                gridItems = listOf(
                    "😀", "😀", "😀", "😀",
                    "😀", "😉", "😀", "😀",
                    "😀", "😀", "😀", "😀",
                    "😀", "😀", "😀", "😀"
                ),
                gridCols = 4,
                oddIndex = 5
            ),
            VisualQuestion(
                title = "Boshqacha gulni toping!",
                gridItems = listOf("🌸", "🌸", "🌹", "🌸", "🌸", "🌸", "🌸", "🌸", "🌸"),
                gridCols = 3,
                oddIndex = 2
            ),
            VisualQuestion(
                title = "Qaysi yurak boshqacha?",
                gridItems = listOf(
                    "❤️", "❤️", "❤️", "❤️",
                    "❤️", "❤️", "❤️", "❤️",
                    "❤️", "❤️", "❤️", "💙",
                    "❤️", "❤️", "❤️", "❤️"
                ),
                gridCols = 4,
                oddIndex = 11
            )
        )
    }
}

val bgBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                QuizMasterVisualApp()
            }
        }
    }
}

@Composable
fun QuizMasterVisualApp() {
    var currentScreen by remember { mutableStateOf("home") }
    var selectedCategory by remember { mutableStateOf(QuizCategory.ORTIQCHASINI_TOP) }
    var isLongVideo by remember { mutableStateOf(true) }
    var timerSeconds by remember { mutableStateOf(7) }
    var currentIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }

    val questions = remember(selectedCategory) { getQuestionsForCategory(selectedCategory) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        when (currentScreen) {
            "home" -> HomeScreen(onStartClick = { currentScreen = "categories" })
            "categories" -> CategorySelectionScreen(
                onCategorySelect = { category ->
                    selectedCategory = category
                    currentScreen = "config"
                },
                onBack = { currentScreen = "home" }
            )
            "config" -> ConfigScreen(
                category = selectedCategory,
                isLongVideo = isLongVideo,
                onFormatChange = { isLongVideo = it },
                timerSeconds = timerSeconds,
                onTimerChange = { timerSeconds = it },
                onStartGame = {
                    currentIndex = 0
                    score = 0
                    currentScreen = "quiz"
                },
                onBack = { currentScreen = "categories" }
            )
            "quiz" -> VisualQuizScreen(
                category = selectedCategory,
                question = questions[currentIndex],
                questionNumber = currentIndex + 1,
                totalQuestions = questions.size,
                timerSeconds = timerSeconds,
                onAnswerSelected = { isCorrect ->
                    if (isCorrect) score++
                },
                onNext = {
                    if (currentIndex + 1 < questions.size) {
                        currentIndex++
                    } else {
                        currentScreen = "result"
                    }
                }
            )
            "result" -> ResultScreen(
                score = score,
                total = questions.size,
                onRestart = {
                    currentIndex = 0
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
        Text(text = "🎯", fontSize = 64.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "QUIZ MASTER",
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF38BDF8),
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Rasmli Viktorina Video Studiyasi",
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
                .height(62.dp)
        ) {
            Text(
                text = "YANGI O'YIN BOSHLASH",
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
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "BO'LIMNI TANLANG",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(QuizCategory.entries.toTypedArray()) { category ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clickable { onCategorySelect(category) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = category.icon, fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = category.title,
                            color = Color(0xFF38BDF8),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = category.desc,
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onBack,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("ORQAGA", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun ConfigScreen(
    category: QuizCategory,
    isLongVideo: Boolean,
    onFormatChange: (Boolean) -> Unit,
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
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "${category.icon} ${category.title}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(28.dp))

            Text("1. VIDEO FORMATI", color = Color(0xFF94A3B8), fontSize = 13.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Button(
                    onClick = { onFormatChange(true) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLongVideo) Color(0xFF38BDF8) else Color(0xFF334155)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("16:9 ODDIY", color = if (isLongVideo) Color(0xFF0F172A) else Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onFormatChange(false) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isLongVideo) Color(0xFF38BDF8) else Color(0xFF334155)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("9:16 SHORTS", color = if (!isLongVideo) Color(0xFF0F172A) else Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text("2. TAYMER: $timerSeconds soniya", color = Color(0xFF94A3B8), fontSize = 13.sp)
            Slider(
                value = timerSeconds.toFloat(),
                onValueChange = { onTimerChange(it.toInt()) },
                valueRange = 5f..15f,
                colors = SliderDefaults.colors(thumbColor = Color(0xFF38BDF8))
            )
        }

        Column {
            Button(
                onClick = onStartGame,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {
                Text(
                    text = "O'YINNI BOSHLASH",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("ORQAGA", color = Color.White)
            }
        }
    }
}

@Composable
fun VisualQuizScreen(
    category: QuizCategory,
    question: VisualQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    timerSeconds: Int,
    onAnswerSelected: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    var selectedIndex by remember(questionNumber) { mutableStateOf<Int?>(null) }
    var timeLeft by remember(questionNumber) { mutableStateOf(timerSeconds) }

    LaunchedEffect(questionNumber, selectedIndex) {
        if (selectedIndex == null) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            if (timeLeft == 0 && selectedIndex == null) {
                selectedIndex = -1
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Ustki panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Savol $questionNumber / $totalQuestions",
                color = Color(0xFF94A3B8),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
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

        // Savol sarlavhasi
        Text(
            text = question.title,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Rasmli kataklar (Ortiqchasini top / Farqini top)
        if (question.gridItems.isNotEmpty()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(question.gridCols),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                itemsIndexed(question.gridItems) { index, emoji ->
                    val isAnswered = selectedIndex != null
                    val isOdd = index == question.oddIndex
                    val isClicked = index == selectedIndex

                    val bgColor = when {
                        !isAnswered -> Color(0xFF334155)
                        isOdd -> Color(0xFF22C55E)
                        isClicked && !isOdd -> Color(0xFFEF4444)
                        else -> Color(0xFF1E293B)
                    }

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .border(
                                width = if (isAnswered && isOdd) 3.dp else 0.dp,
                                color = Color.Yellow,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = !isAnswered) {
                                selectedIndex = index
                                onAnswerSelected(isOdd)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emoji,
                            fontSize = if (question.gridCols == 3) 40.sp else 30.sp
                        )
                    }
                }
            }
        } else {
            // Katta emoji + variantlar (Hayvonni top / Taomni top)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(text = question.bigEmoji, fontSize = 96.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEachIndexed { index, optionText ->
                    val isAnswered = selectedIndex != null
                    val isCorrect = index == question.correctIndex
                    val isClicked = index == selectedIndex

                    val targetColor = when {
                        !isAnswered -> Color(0xFF334155)
                        isCorrect -> Color(0xFF22C55E)
                        isClicked && !isCorrect -> Color(0xFFEF4444)
                        else -> Color(0xFF334155)
                    }
                    val bgColor by animateColorAsState(targetColor, label = "optColor")

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .clickable(enabled = !isAnswered) {
                                selectedIndex = index
                                onAnswerSelected(isCorrect)
                            }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = optionText,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Keyingisi tugmasi
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            contentAlignment = Alignment.Center
        ) {
            if (selectedIndex != null) {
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
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🏆", fontSize = 64.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "NATIJA",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF38BDF8)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "$score / $total",
            fontSize = 54.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(36.dp))
        Button(
            onClick = onRestart,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(54.dp)
        ) {
            Text("QAYTA O'YNASH", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onHome,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(54.dp)
        ) {
            Text("BOSH MENYU", fontSize = 16.sp, color = Color.White)
        }
    }
}
