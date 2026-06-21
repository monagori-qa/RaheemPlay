package com.example.toddlerplay.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toddlerplay.R
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.toddlerplay.audio.SoundSynthesizer
import com.example.toddlerplay.theme.*
import com.example.toddlerplay.ui.components.ConfettiCelebration
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue
import kotlin.random.Random

data class WordItem(
  val word: String,
  val emoji: String
)

data class DraggableWordCard(
  val word: String,
  val emoji: String,
  val gradientColors: List<Color>,
  val originalX: Float,
  val originalY: Float,
  val currentX: Float,
  val currentY: Float,
  val isMatched: Boolean = false
)

data class WordTargetSlot(
  val word: String,
  val outlineColor: Color,
  val x: Float,
  val y: Float
)

val wordPool = listOf(
  WordItem("DOG", "🐶"),
  WordItem("CAT", "🐱"),
  WordItem("SUN", "☀️"),
  WordItem("CAR", "🚗"),
  WordItem("HAT", "🎩"),
  WordItem("PIG", "🐷"),
  WordItem("FOX", "🦊"),
  WordItem("BOX", "📦"),
  WordItem("BUS", "🚌"),
  WordItem("CUP", "🥛"),
  WordItem("BEE", "🐝"),
  WordItem("OWL", "🦉")
)

@Composable
fun ReadingScreen(
  synthesizer: SoundSynthesizer,
  onBackToMenu: () -> Unit,
  modifier: Modifier = Modifier
) {
  val wordCards = remember { mutableStateListOf<DraggableWordCard>() }
  val targetSlots = remember { mutableStateListOf<WordTargetSlot>() }
  var draggedIndex by remember { mutableStateOf(-1) }
  var dragStartOffset by remember { mutableStateOf(Offset.Zero) }
  var successActive by remember { mutableStateOf(false) }
  var showVictoryDialog by remember { mutableStateOf(false) }

  // Premium background gradient (soft sunset pastel)
  val bgGradient = Brush.linearGradient(
    colors = listOf(
      Color(0xFFFFF0F5), // Lavender blush
      Color(0xFFE8EAF6), // Soft indigo
      Color(0xFFEDE7F6)  // Soft purple
    )
  )

  fun getGradientColors(word: String): List<Color> {
    val hash = word.hashCode().absoluteValue
    val index = hash % 6
    return when (index) {
      0 -> listOf(GradientTealStart, GradientTealEnd)
      1 -> listOf(GradientOrangeStart, GradientOrangeEnd)
      2 -> listOf(GradientRedStart, GradientRedEnd)
      3 -> listOf(GradientGreenStart, GradientGreenEnd)
      4 -> listOf(GradientPinkStart, GradientPinkEnd)
      else -> listOf(GradientBlueStart, GradientBlueEnd)
    }
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(bgGradient)
      .safeDrawingPadding()
  ) {
    val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
    val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

    val cardSizeDp = 92.dp
    val cardSizePx = with(LocalDensity.current) { cardSizeDp.toPx() }
    val touchRadiusPx = cardSizePx * 0.9f
    val snapRadiusPx = cardSizePx * 1.5f

    fun initGame() {
      wordCards.clear()
      targetSlots.clear()
      successActive = false
      showVictoryDialog = false
      if (widthPx > 0) {
        val selectedWords = wordPool.shuffled().take(3)
        val targetWords = selectedWords.shuffled()

        val startLeft = widthPx * 0.22f
        val intervalY = heightPx * 0.22f
        val startY = heightPx * 0.24f

        selectedWords.forEachIndexed { i, item ->
          val posX = startLeft
          val posY = startY + (i * intervalY)
          val colors = getGradientColors(item.word)
          wordCards.add(
            DraggableWordCard(
              word = item.word,
              emoji = item.emoji,
              gradientColors = colors,
              originalX = posX,
              originalY = posY,
              currentX = posX,
              currentY = posY
            )
          )
        }

        val targetLeft = widthPx * 0.75f
        targetWords.forEachIndexed { i, item ->
          val posY = startY + (i * intervalY)
          val baseColors = getGradientColors(item.word)
          targetSlots.add(
            WordTargetSlot(
              word = item.word,
              outlineColor = baseColors.first().copy(alpha = 0.8f),
              x = targetLeft,
              y = posY
            )
          )
        }
      }
    }

    LaunchedEffect(widthPx, heightPx) {
      if (widthPx > 0 && wordCards.isEmpty()) {
        initGame()
      }
    }

    val isAllMatched = wordCards.isNotEmpty() && wordCards.all { it.isMatched }
    LaunchedEffect(isAllMatched) {
      if (isAllMatched) {
        // Wait 2.5s for the final word's letters spelling TTS to complete!
        delay(2500)
        successActive = true
        showVictoryDialog = true
        synthesizer.speak("Fantastic! You spelled all the words!")
        synthesizer.playTone(523.25, 120)
        delay(120)
        synthesizer.playTone(659.25, 120)
        delay(120)
        synthesizer.playTone(783.99, 120)
        delay(120)
        synthesizer.playTone(1046.50, 350)
      }
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(widthPx, heightPx) {
          detectDragGestures(
            onDragStart = { offset ->
              for (i in wordCards.indices) {
                val card = wordCards[i]
                if (!card.isMatched) {
                  val dx = offset.x - card.currentX
                  val dy = offset.y - card.currentY
                  if (kotlin.math.sqrt(dx * dx + dy * dy) < touchRadiusPx) {
                    draggedIndex = i
                    dragStartOffset = Offset(dx, dy)
                    break
                  }
                }
              }
            },
            onDrag = { change, dragAmount ->
              if (draggedIndex != -1) {
                change.consume()
                val card = wordCards[draggedIndex]
                wordCards[draggedIndex] = card.copy(
                  currentX = change.position.x - dragStartOffset.x,
                  currentY = change.position.y - dragStartOffset.y
                )
              }
            },
            onDragEnd = {
              if (draggedIndex != -1) {
                val card = wordCards[draggedIndex]
                val t = targetSlots.firstOrNull { it.word == card.word }
                if (t != null) {
                  val dx = card.currentX - t.x
                  val dy = card.currentY - t.y
                  val distance = kotlin.math.sqrt(dx * dx + dy * dy)

                  if (distance < snapRadiusPx) {
                    wordCards[draggedIndex] = card.copy(
                      currentX = t.x,
                      currentY = t.y,
                      isMatched = true
                    )
                    synthesizer.playTone(659.25, 150)
                    
                    // Spell out letters: e.g. "D, O, G... Dog!"
                    val spelling = card.word.map { it.toString() }.joinToString(", ")
                    synthesizer.speak("$spelling... ${card.word.lowercase()}!")
                  } else {
                    wordCards[draggedIndex] = card.copy(
                      currentX = card.originalX,
                      currentY = card.originalY
                    )
                  }
                }
                draggedIndex = -1
              }
            },
            onDragCancel = {
              if (draggedIndex != -1) {
                val card = wordCards[draggedIndex]
                wordCards[draggedIndex] = card.copy(
                  currentX = card.originalX,
                  currentY = card.originalY
                )
                draggedIndex = -1
              }
            }
          )
        }
    ) {
      // 1. Draw Target Slots
      targetSlots.forEach { target ->
        WordTargetSlotCard(target = target, sizeDp = cardSizeDp, sizePx = cardSizePx)
      }

      // 2. Draw Draggable Word Cards
      wordCards.forEachIndexed { i, card ->
        if (i != draggedIndex) {
          WordDraggableCard(card = card, sizeDp = cardSizeDp, sizePx = cardSizePx)
        }
      }

      // 3. Draw active dragged card on top
      if (draggedIndex != -1) {
        WordDraggableCard(
          card = wordCards[draggedIndex],
          sizeDp = cardSizeDp,
          sizePx = cardSizePx,
          isDragging = true
        )
      }
    }

    // Material 3 Toolbar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      FilledTonalButton(
        onClick = onBackToMenu,
        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
          .height(54.dp)
          .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
      ) {
        Text(
          text = "⬅️ Menu",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark
        )
      }

      OutlinedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White.copy(alpha = 0.5f)),
        border = CardDefaults.outlinedCardBorder().copy(
          width = 2.dp,
          brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.8f), Color.White.copy(alpha = 0.4f)))
        ),
        modifier = Modifier.height(54.dp)
      ) {
        Box(
          modifier = Modifier.fillMaxHeight().padding(horizontal = 20.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "Word Matcher! 🔤",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = TextDark
          )
        }
      }
    }

    ConfettiCelebration(
      isActive = successActive,
      onFinished = { successActive = false }
    )

    if (showVictoryDialog) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.25f)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        ElevatedCard(
          shape = RoundedCornerShape(32.dp),
          colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(alpha = 0.92f)),
          elevation = CardDefaults.elevatedCardElevation(defaultElevation = 16.dp),
          modifier = Modifier
            .fillMaxWidth(0.85f)
            .padding(16.dp)
            .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(32.dp))
        ) {
          Column(
            modifier = Modifier.padding(vertical = 24.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Card(
              shape = RoundedCornerShape(24.dp),
              modifier = Modifier
                .size(150.dp)
                .border(
                  width = 4.dp,
                  brush = Brush.linearGradient(
                    colors = listOf(
                      Color(0xFFFFD54F), // Gold border
                      Color(0xFFFF8A65), // Sunset orange
                      Color(0xFF4FC3F7)  // Electric blue
                    )
                  ),
                  shape = RoundedCornerShape(24.dp)
                )
            ) {
              Image(
                painter = painterResource(id = R.drawable.superhero_raheem),
                contentDescription = "Superhero Toddler Raheem",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = "Brilliant!",
              fontSize = 32.sp,
              fontWeight = FontWeight.Black,
              color = TextDark,
              style = MaterialTheme.typography.headlineLarge,
              textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
              text = "You matched all the words!",
              fontSize = 18.sp,
              fontWeight = FontWeight.Medium,
              color = TextDark.copy(alpha = 0.75f),
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(vertical = 12.dp),
              textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
              onClick = { initGame() },
              colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
              contentPadding = PaddingValues(),
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier
                .fillMaxWidth(0.70f)
                .height(54.dp)
            ) {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(Brush.linearGradient(listOf(GradientPurpleStart, GradientPurpleEnd)))
                  .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "Play Again",
                  fontSize = 20.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun WordTargetSlotCard(
  target: WordTargetSlot,
  sizeDp: Dp,
  sizePx: Float
) {
  Box(
    modifier = Modifier
      .offset {
        IntOffset(
          x = (target.x - (sizePx * 1.5f) / 2f).toInt(),
          y = (target.y - sizePx / 2f).toInt()
        )
      }
      .size(width = sizeDp * 1.5f, height = sizeDp)
  ) {
    OutlinedCard(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
      border = CardDefaults.outlinedCardBorder().copy(
        width = 3.dp,
        brush = Brush.linearGradient(listOf(target.outlineColor, target.outlineColor.copy(alpha = 0.4f)))
      ),
      modifier = Modifier.fillMaxSize()
    ) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = target.word,
          fontSize = 28.sp,
          fontWeight = FontWeight.ExtraBold,
          color = TextDark.copy(alpha = 0.85f),
          letterSpacing = 2.sp
        )
      }
    }
  }
}

@Composable
fun WordDraggableCard(
  card: DraggableWordCard,
  sizeDp: Dp,
  sizePx: Float,
  isDragging: Boolean = false
) {
  val scale by animateFloatAsState(
    targetValue = if (isDragging) 1.15f else 1.0f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "wordCardScale"
  )

  val cardGradient = Brush.linearGradient(
    colors = card.gradientColors.map { if (card.isMatched) it.copy(alpha = 0.8f) else it },
    start = Offset(0f, 0f),
    end = Offset(sizePx, sizePx)
  )

  Box(
    modifier = Modifier
      .offset {
        IntOffset(
          x = (card.currentX - (if (card.isMatched) sizePx * 1.5f else sizePx) / 2f).toInt(),
          y = (card.currentY - sizePx / 2f).toInt()
        )
      }
      .size(width = if (card.isMatched) sizeDp * 1.5f else sizeDp, height = sizeDp)
      .scale(scale)
  ) {
    ElevatedCard(
      shape = RoundedCornerShape(22.dp),
      elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (card.isMatched) 2.dp else 8.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(cardGradient)
          .border(2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = card.emoji,
          fontSize = 42.sp
        )
      }
    }
  }
}
