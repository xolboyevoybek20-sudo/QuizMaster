package com.quizmaster.videomaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class OddOneOutLevel(
    val levelNumber: Int,
    val difficulty: String,
    val title: String,
    val normalEmoji: String,
    val oddEmoji: String,
    val cols: Int,
    val rows: Int,
    val oddIndex: Int,
    val bgColors: List<Color>,
    val answerHint: String
)

val alienQuizLevels = listOf(
    OddOneOutLevel(
        levelNumber = 1,
        difficulty = "OSON",
        title = "ORTIQCHASINI TOPING!",
        normalEmoji = "🐱",
        oddEmoji = "🐸",
        cols = 5,
        rows = 6,
        oddIndex = 13,
        bgColors = listOf(Color(0xFF4C1D95), Color(0xFF2563EB)),
        answerHint = "Yashil baqa!"
    ),
    OddOneOutLevel(
        levelNumber = 2,
        difficulty = "OSON",
        title = "ORTIQCHASINI TOPING!",
        normalEmoji = "😀",
        oddEmoji = "😈",
        cols = 5,
        rows = 6,
        oddIndex = 6,
        bgColors = listOf(Color(0xFF047857), Color(0xFF10B981)),
        answerHint = "Binafsha smaylik!"
    ),
    OddOneOutLevel(
        levelNumber = 3,
        difficulty = "OSON",
        title = "ORTIQCHASINI TOPING!",
        normalEmoji = "🍕",
        oddEmoji = "🍔",
        cols = 5,
        rows = 6,
        oddIndex = 22,
        bgColors = listOf(Color(0xFFBE185D), Color(0xFFEC4899)),
        answerHint = "Burger!"
    ),
    OddOneOutLevel(
        levelNumber = 4,
        difficulty = "O'RTA",
        title = "ORTIQCHASINI TOPING!",
        normalEmoji = "🚗",
        oddEmoji = "🚕",
        cols = 6,
        rows = 7,
        oddIndex = 18,
        bgColors = listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6)),
        answerHint = "Sariq taksi!"
    ),
    OddOneOutLevel(
        levelNumber = 5,
        difficulty = "O'RTA",
        title = "ORTIQCHASINI TOPING!",
        normalEmoji = "🍎",
        oddEmoji = "🍅",
        cols = 6,
        rows = 7,
        oddIndex = 31,
        bgColors = listOf(Color(0xFF6D28D9), Color(0xFF9333EA)),
        answerHint = "Pomidor!"
    ),
    OddOneOutLevel(
        levelNumber = 6,
        difficulty = "QIYIN",
        title = "ORTIQCHASINI TOPING!",
        normalEmoji = "⭐",
        oddEmoji = "🌟",
        cols = 6,
        rows = 7,
        oddIndex = 9,
        bgColors = listOf(Color(0xFF0F766E), Color(0xFF14B8A6)),
        answerHint = "Yaltiroq yulduz!"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AlienQuizStyleApp()
            }
        }
    }
}

@Composable
fun AlienQuizStyleApp() {
    var currentScreen by remember { mutableStateOf("home") } // home, play, result
    var levelIndex by remember { mutableStateOf(0) }
    var autoPlayMode by remember { mutableStateOf(true) }
    var score by remember { mutableStateOf(0) }

    when (currentScreen) {
        "home" -> AlienHomeScreen(
            autoPlayMode = autoPlayMode,
            onToggleAuto = { autoPlayMode = it },
            onStart = {
                levelIndex = 0
                score = 0
                currentScreen = "play"
            }
        )
        "play" -> AlienQuizGameScreen(
            level = alienQuizLevels[levelIndex],
            totalLevels = alienQuizLevels.size,
            autoPlayMode = autoPlayMode,
            onCorrect = { score++ },
            onNext = {
                if (levelIndex + 1 < alienQuizLevels.size) {
                    levelIndex++
                } else {
                    currentScreen = "result"
                }
            },
            onHome = { currentScreen = "home" }
        )
        "result" -> AlienResultScreen(
            score = score,
            total = alienQuizLevels.size,
            onRestart = {
                levelIndex = 0
                score = 0
                currentScreen = "play"
            },
            onHome = { currentScreen = "home" }
        )
    }
}

@Composable
fun AlienHomeScreen(
    autoPlayMode: Boolean,
    onToggleAuto: (Boolean) -> Unit,
    onStart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF4C1D95), Color(0xFF1E1B4B))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "🎉", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ALIEN QUIZ",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFDE047),
                letterSpacing = 2.sp
            )
            Text(
                text = "Ortiqchasini Top — Video Maker",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(36.dp))

            // Video rejimi (Avto-o'tish) tugmasi
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable { onToggleAuto(!autoPlayMode) }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Checkbox(
                    checked = autoPlayMode,
                    onCheckedChange = onToggleAuto,
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF22C55E))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "YouTube Avto-o'tish rejimi",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(64.dp)
                    .border(3.dp, Color(0xFFFDE047), RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = "O'YINNI BOSHLASH",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AlienQuizGameScreen(
    level: OddOneOutLevel,
    totalLevels: Int,
    autoPlayMode: Boolean,
    onCorrect: () -> Unit,
    onNext: () -> Unit,
    onHome: () -> Unit
) {
    val totalTime = 10
    var timeLeft by remember(level.levelNumber) { mutableStateOf(totalTime) }
    var isRevealed by remember(level.levelNumber) { mutableStateOf(false) }
    var clickedIndex by remember(level.levelNumber) { mutableStateOf<Int?>(null) }

    val totalCells = level.cols * level.rows
    val items = remember(level.levelNumber) {
        List(totalCells) { idx ->
            if (idx == level.oddIndex) level.oddEmoji else level.normalEmoji
        }
    }

    LaunchedEffect(level.levelNumber, isRevealed) {
        if (!isRevealed) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            if (timeLeft == 0) {
                isRevealed = true
            }
        } else if (autoPlayMode) {
            delay(2500L)
            onNext()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = level.bgColors))
            .padding(horizontal = 12.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Ustki panel: Raund raqami + Sarlavha + Chiqish
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFDE047))
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${level.levelNumber}",
                        color = Color(0xFF4C1D95),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isRevealed) "VAQT TUGADI!" else level.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (isRevealed) level.answerHint else "${level.difficulty} • $level.levelNumber / $totalLevels",
                        color = Color(0xFFFDE047),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable { onHome() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = "🏠", fontSize = 18.sp)
                }
            }

            // O'yin ramkasi (Alien Quiz uslubidagi sariq-oq ramka)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFFFFBEB))
                    .border(
                        width = 5.dp,
                        color = Color(0xFFFDE047),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(level.cols),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(items) { index, emoji ->
                        val isOdd = index == level.oddIndex
                        val cellScale by animateFloatAsState(
                            targetValue = if (isRevealed && isOdd) 1.35f else 1f,
                            animationSpec = tween(400),
                            label = "oddScale"
                        )
                        val cellAlpha = if (isRevealed && !isOdd) 0.2f else 1f

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .scale(cellScale)
                                .alpha(cellAlpha)
                                .clip(CircleShape)
                                .then(
                                    if (isRevealed && isOdd) {
                                        Modifier
                                            .background(Color.White)
                                            .border(
                                                width = 4.dp,
                                                brush = Brush.sweepGradient(
                                                    listOf(
                                                        Color.Red,
                                                        Color.Yellow,
                                                        Color.Green,
                                                        Color.Cyan,
                                                        Color.Magenta,
                                                        Color.Red
                                                    )
                                                ),
                                                shape = CircleShape
                                            )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable(enabled = !isRevealed) {
                                    clickedIndex = index
                                    isRevealed = true
                                    if (isOdd) onCorrect()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = emoji,
                                fontSize = if (level.cols == 5) 34.sp else 28.sp
                            )
                        }
                    }
                }
            }

            // Pastki progress-bar taymer (Alien Quiz uslubida)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                        .border(2.dp, Color.White, RoundedCornerShape(17.dp)),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val progress = timeLeft.toFloat() / totalTime.toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .clip(RoundedCornerShape(17.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (timeLeft <= 3) {
                                        listOf(Color(0xFFEF4444), Color(0xFFF97316))
                                    } else {
                                        listOf(Color(0xFFF472B6), Color(0xFFFDE047), Color(0xFF22C55E))
                                    }
                                )
                            )
                    )
                    Text(
                        text = if (isRevealed) "✨ ${level.answerHint} ✨" else "⏱ $timeLeft s",
                        color = Color(0xFF1E1B4B),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                if (isRevealed && !autoPlayMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDE047)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (level.levelNumber == totalLevels) "NATIJANI KO'RISH" else "KEYINGI RAUND",
                            color = Color(0xFF4C1D95),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlienResultScreen(
    score: Int,
    total: Int,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF4C1D95), Color(0xFF2563EB))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🏆", fontSize = 72.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "AJOYIB NATIJA!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFDE047)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "$score / $total",
                fontSize = 56.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(36.dp))
            Button(
                onClick = onRestart,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(56.dp)
            ) {
                Text("QAYTA O'YNASH", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onHome,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(56.dp)
            ) {
                Text("BOSH MENYU", fontSize = 16.sp, color = Color.White)
            }
        }
    }
}
