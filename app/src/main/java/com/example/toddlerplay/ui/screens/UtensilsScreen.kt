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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class UtensilType {
  SPOON, FORK, KNIFE, PAN, CUP, PLATE
}

data class DraggableUtensil(
  val type: UtensilType,
  val gradientColors: List<Color>,
  val emoji: String,
  val originalX: Float,
  val originalY: Float,
  val currentX: Float,
  val currentY: Float,
  val isMatched: Boolean = false
)

data class UtensilTarget(
  val type: UtensilType,
  val outlineColor: Color,
  val emoji: String,
  val x: Float,
  val y: Float
)

@Composable
fun UtensilsScreen(
  synthesizer: SoundSynthesizer,
  onBackToMenu: () -> Unit,
  modifier: Modifier = Modifier
) {
  val utensils = remember { mutableStateListOf<DraggableUtensil>() }
  val targets = remember { mutableStateListOf<UtensilTarget>() }
  var draggedIndex by remember { mutableStateOf(-1) }
  var dragStartOffset by remember { mutableStateOf(Offset.Zero) }
  var successActive by remember { mutableStateOf(false) }
  var showVictoryDialog by remember { mutableStateOf(false) }

  // Premium background gradient
  val bgGradient = Brush.linearGradient(
    colors = listOf(
      Color(0xFFE0F2F1), // Soft teal
      Color(0xFFE0F7FA), // Soft cyan
      Color(0xFFB2DFDB)
    )
  )

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(bgGradient)
      .safeDrawingPadding()
  ) {
    val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
    val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

    val cardSizeDp = 80.dp
    val cardSizePx = with(LocalDensity.current) { cardSizeDp.toPx() }
    val touchRadiusPx = cardSizePx * 0.9f
    val snapRadiusPx = cardSizePx * 1.5f

    fun getUtensilName(type: UtensilType): String {
      return when (type) {
        UtensilType.SPOON -> "Spoon"
        UtensilType.FORK -> "Fork"
        UtensilType.KNIFE -> "Knife"
        UtensilType.PAN -> "Pan"
        UtensilType.CUP -> "Cup"
        UtensilType.PLATE -> "Plate"
      }
    }

    fun getUtensilEmoji(type: UtensilType): String {
      return when (type) {
        UtensilType.SPOON -> "Spoon" // Wait, emoji!
        else -> ""
      }
    }

    fun getUtensilEmojiText(type: UtensilType): String {
      return when (type) {
        UtensilType.SPOON -> "🥄"
        UtensilType.FORK -> "🍴"
        UtensilType.KNIFE -> "🔪"
        UtensilType.PAN -> "🍳"
        UtensilType.CUP -> "☕"
        UtensilType.PLATE -> "🍽️"
      }
    }

    fun getGradientColors(type: UtensilType): List<Color> {
      return when (type) {
        UtensilType.SPOON -> listOf(GradientTealStart, GradientTealEnd)
        UtensilType.FORK -> listOf(GradientOrangeStart, GradientOrangeEnd)
        UtensilType.KNIFE -> listOf(GradientRedStart, GradientRedEnd)
        UtensilType.PAN -> listOf(GradientGreenStart, GradientGreenEnd)
        UtensilType.CUP -> listOf(GradientPinkStart, GradientPinkEnd)
        UtensilType.PLATE -> listOf(GradientBlueStart, GradientBlueEnd)
      }
    }

    fun initGame() {
      utensils.clear()
      targets.clear()
      successActive = false
      showVictoryDialog = false
      if (widthPx > 0) {
        val selectedTypes = UtensilType.values().toList().shuffled().take(4)
        val targetTypes = selectedTypes.shuffled()

        val startLeft = widthPx * 0.22f
        val intervalY = heightPx * 0.17f
        val startY = heightPx * 0.20f

        selectedTypes.forEachIndexed { i, type ->
          val posX = startLeft
          val posY = startY + (i * intervalY)
          utensils.add(
            DraggableUtensil(
              type = type,
              gradientColors = getGradientColors(type),
              emoji = getUtensilEmojiText(type),
              originalX = posX,
              originalY = posY,
              currentX = posX,
              currentY = posY
            )
          )
        }

        val targetLeft = widthPx * 0.75f
        targetTypes.forEachIndexed { i, type ->
          val posY = startY + (i * intervalY)
          // Find matching color to use as glowing border
          val baseColors = getGradientColors(type)
          targets.add(
            UtensilTarget(
              type = type,
              outlineColor = baseColors.first().copy(alpha = 0.8f),
              emoji = getUtensilEmojiText(type),
              x = targetLeft,
              y = posY
            )
          )
        }
      }
    }

    LaunchedEffect(widthPx, heightPx) {
      if (widthPx > 0 && utensils.isEmpty()) {
        initGame()
      }
    }

    val isAllMatched = utensils.isNotEmpty() && utensils.all { it.isMatched }
    LaunchedEffect(isAllMatched) {
      if (isAllMatched) {
        // Wait 2.0s for the final item's matching TTS to finish!
        delay(2000)
        successActive = true
        showVictoryDialog = true
        synthesizer.speak("Perfect! You matched the kitchen tools!")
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
              for (i in utensils.indices) {
                val u = utensils[i]
                if (!u.isMatched) {
                  val dx = offset.x - u.currentX
                  val dy = offset.y - u.currentY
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
                val u = utensils[draggedIndex]
                utensils[draggedIndex] = u.copy(
                  currentX = change.position.x - dragStartOffset.x,
                  currentY = change.position.y - dragStartOffset.y
                )
              }
            },
            onDragEnd = {
              if (draggedIndex != -1) {
                val u = utensils[draggedIndex]
                val t = targets.firstOrNull { it.type == u.type }
                if (t != null) {
                  val dx = u.currentX - t.x
                  val dy = u.currentY - t.y
                  val distance = kotlin.math.sqrt(dx * dx + dy * dy)

                  if (distance < snapRadiusPx) {
                    utensils[draggedIndex] = u.copy(
                      currentX = t.x,
                      currentY = t.y,
                      isMatched = true
                    )
                    synthesizer.playTone(659.25, 150)
                    synthesizer.speak(getUtensilName(u.type))
                  } else {
                    utensils[draggedIndex] = u.copy(
                      currentX = u.originalX,
                      currentY = u.originalY
                    )
                  }
                }
                draggedIndex = -1
              }
            },
            onDragCancel = {
              if (draggedIndex != -1) {
                val u = utensils[draggedIndex]
                utensils[draggedIndex] = u.copy(
                  currentX = u.originalX,
                  currentY = u.originalY
                )
                draggedIndex = -1
              }
            }
          )
        }
    ) {
      // 1. Draw Target Slots
      targets.forEach { target ->
        UtensilTargetSlot(target = target, sizeDp = cardSizeDp, sizePx = cardSizePx)
      }

      // 2. Draw Draggable Utensils
      utensils.forEachIndexed { i, u ->
        if (i != draggedIndex) {
          UtensilDraggableCard(utensil = u, sizeDp = cardSizeDp, sizePx = cardSizePx)
        }
      }

      // 3. Draw active dragged card on top
      if (draggedIndex != -1) {
        UtensilDraggableCard(
          utensil = utensils[draggedIndex],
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
            text = "Match Kitchen Tools! 🍽️",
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
              text = "You sorted all the kitchen tools!",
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
                  .background(Brush.linearGradient(listOf(GradientTealStart, GradientTealEnd)))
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
fun UtensilTargetSlot(
  target: UtensilTarget,
  sizeDp: Dp,
  sizePx: Float
) {
  Box(
    modifier = Modifier
      .offset {
        IntOffset(
          x = (target.x - sizePx / 2f).toInt(),
          y = (target.y - sizePx / 2f).toInt()
        )
      }
      .size(sizeDp)
  ) {
    // White background slots (consistent with comment specifications)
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
          text = target.emoji,
          fontSize = 38.sp,
          color = Color.LightGray.copy(alpha = 0.35f)
        )
      }
    }
  }
}

@Composable
fun UtensilDraggableCard(
  utensil: DraggableUtensil,
  sizeDp: Dp,
  sizePx: Float,
  isDragging: Boolean = false
) {
  val scale by animateFloatAsState(
    targetValue = if (isDragging) 1.15f else 1.0f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "utensilScale"
  )

  val cardGradient = Brush.linearGradient(
    colors = utensil.gradientColors.map { if (utensil.isMatched) it.copy(alpha = 0.8f) else it },
    start = Offset(0f, 0f),
    end = Offset(sizePx, sizePx)
  )

  Box(
    modifier = Modifier
      .offset {
        IntOffset(
          x = (utensil.currentX - sizePx / 2f).toInt(),
          y = (utensil.currentY - sizePx / 2f).toInt()
        )
      }
      .size(sizeDp)
      .scale(scale)
  ) {
    ElevatedCard(
      shape = RoundedCornerShape(22.dp),
      elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (utensil.isMatched) 2.dp else 8.dp),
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
          text = utensil.emoji,
          fontSize = 38.sp
        )
      }
    }
  }
}
