package com.example.toddlerplay.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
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

enum class ShapeType {
  CIRCLE, SQUARE, TRIANGLE, STAR, HEART, PENTAGON, DIAMOND, OVAL
}

data class DraggableShape(
  val type: ShapeType,
  val color: Color,
  val gradientColors: List<Color>,
  val originalX: Float,
  val originalY: Float,
  val currentX: Float,
  val currentY: Float,
  val isMatched: Boolean = false
)

data class ShapeTarget(
  val type: ShapeType,
  val outlineColor: Color,
  val x: Float,
  val y: Float
)

@Composable
fun ShapeSorterScreen(
  synthesizer: SoundSynthesizer,
  onBackToMenu: () -> Unit,
  modifier: Modifier = Modifier
) {
  val shapes = remember { mutableStateListOf<DraggableShape>() }
  val targets = remember { mutableStateListOf<ShapeTarget>() }
  var draggedIndex by remember { mutableStateOf(-1) }
  var dragStartOffset by remember { mutableStateOf(Offset.Zero) }
  var successActive by remember { mutableStateOf(false) }
  var showVictoryDialog by remember { mutableStateOf(false) }

  // Premium background gradient
  val bgGradient = Brush.linearGradient(
    colors = listOf(
      Color(0xFFE8F5E9), // Mint green
      Color(0xFFE0F2F1), // Soft teal
      Color(0xFFC8E6C9)
    )
  )

  fun getShapeName(type: ShapeType): String {
    return when (type) {
      ShapeType.CIRCLE -> "Circle"
      ShapeType.SQUARE -> "Square"
      ShapeType.TRIANGLE -> "Triangle"
      ShapeType.STAR -> "Star"
      ShapeType.HEART -> "Heart"
      ShapeType.PENTAGON -> "Pentagon"
      ShapeType.DIAMOND -> "Diamond"
      ShapeType.OVAL -> "Oval"
    }
  }

  fun getGradientColors(type: ShapeType): List<Color> {
    return when (type) {
      ShapeType.CIRCLE -> listOf(GradientRedStart, GradientRedEnd)
      ShapeType.SQUARE -> listOf(GradientBlueStart, GradientBlueEnd)
      ShapeType.TRIANGLE -> listOf(GradientOrangeStart, GradientOrangeEnd)
      ShapeType.STAR -> listOf(GradientPurpleStart, GradientPurpleEnd)
      ShapeType.HEART -> listOf(GradientPinkStart, GradientPinkEnd)
      ShapeType.PENTAGON -> listOf(GradientGreenStart, GradientGreenEnd)
      ShapeType.DIAMOND -> listOf(GradientTealStart, GradientTealEnd)
      ShapeType.OVAL -> listOf(GradientYellowStart, GradientYellowEnd)
    }
  }

  BoxWithConstraints(
    modifier = modifier
      .background(bgGradient)
      .safeDrawingPadding()
  ) {
    val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
    val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
    val shapeRadius = with(LocalDensity.current) { 45.dp.toPx() }

    fun initGame() {
      shapes.clear()
      targets.clear()
      successActive = false
      showVictoryDialog = false
      if (widthPx > 0) {
        val types = ShapeType.values().toList().shuffled().take(5)
        val targetTypes = types.shuffled()

        val startLeft = widthPx * 0.22f
        val intervalY = heightPx * 0.15f
        val startY = heightPx * 0.16f

        types.forEachIndexed { i, type ->
          val posX = startLeft
          val posY = startY + (i * intervalY)
          shapes.add(
            DraggableShape(
              type = type,
              color = when (type) {
                ShapeType.CIRCLE -> PastelRed
                ShapeType.SQUARE -> PastelBlue
                ShapeType.TRIANGLE -> PastelOrange
                ShapeType.STAR -> PastelPurple
                ShapeType.HEART -> PastelPink
                ShapeType.PENTAGON -> PastelGreen
                ShapeType.DIAMOND -> PastelTeal
                ShapeType.OVAL -> PastelYellow
              },
              gradientColors = getGradientColors(type),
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
          // Resolve outline color matching the shape type
          val shapeColor = when (type) {
            ShapeType.CIRCLE -> PastelRed
            ShapeType.SQUARE -> PastelBlue
            ShapeType.TRIANGLE -> PastelOrange
            ShapeType.STAR -> PastelPurple
            ShapeType.HEART -> PastelPink
            ShapeType.PENTAGON -> PastelGreen
            ShapeType.DIAMOND -> PastelTeal
            ShapeType.OVAL -> PastelYellow
          }
          targets.add(
            ShapeTarget(
              type = type,
              outlineColor = shapeColor.copy(alpha = 0.75f),
              x = targetLeft,
              y = posY
            )
          )
        }
      }
    }

    LaunchedEffect(widthPx, heightPx) {
      if (widthPx > 0 && shapes.isEmpty()) {
        initGame()
      }
    }

    val isAllMatched = shapes.isNotEmpty() && shapes.all { it.isMatched }
    LaunchedEffect(isAllMatched) {
      if (isAllMatched) {
        // Wait 2.0s for the final item's matching TTS to finish!
        delay(2000)
        successActive = true
        showVictoryDialog = true
        synthesizer.speak("Victory! Awesome job!")
        synthesizer.playTone(523.25, 120)
        delay(120)
        synthesizer.playTone(659.25, 120)
        delay(120)
        synthesizer.playTone(783.99, 120)
        delay(120)
        synthesizer.playTone(1046.50, 350)
      }
    }

    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(widthPx, heightPx) {
          detectDragGestures(
            onDragStart = { touchOffset ->
              for (i in shapes.indices) {
                val s = shapes[i]
                if (!s.isMatched) {
                  val dx = touchOffset.x - s.currentX
                  val dy = touchOffset.y - s.currentY
                  if (kotlin.math.sqrt(dx * dx + dy * dy) < shapeRadius) {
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
                val s = shapes[draggedIndex]
                shapes[draggedIndex] = s.copy(
                  currentX = change.position.x - dragStartOffset.x,
                  currentY = change.position.y - dragStartOffset.y
                )
              }
            },
            onDragEnd = {
              if (draggedIndex != -1) {
                val s = shapes[draggedIndex]
                val t = targets.firstOrNull { it.type == s.type }
                if (t != null) {
                  val dx = s.currentX - t.x
                  val dy = s.currentY - t.y
                  val distance = kotlin.math.sqrt(dx * dx + dy * dy)

                  if (distance < shapeRadius * 1.5f) {
                    shapes[draggedIndex] = s.copy(
                      currentX = t.x,
                      currentY = t.y,
                      isMatched = true
                    )
                    synthesizer.playTone(659.25, 150)
                    synthesizer.speak(getShapeName(s.type))
                  } else {
                    shapes[draggedIndex] = s.copy(
                      currentX = s.originalX,
                      currentY = s.originalY
                    )
                  }
                }
                draggedIndex = -1
              }
            },
            onDragCancel = {
              if (draggedIndex != -1) {
                val s = shapes[draggedIndex]
                shapes[draggedIndex] = s.copy(
                  currentX = s.originalX,
                  currentY = s.originalY
                )
                draggedIndex = -1
              }
            }
          )
        }
    ) {
      // 1. Draw Target Silhouettes (White container with glowing outline)
      targets.forEach { t ->
        drawShapeOutline(t.type, t.outlineColor, Offset(t.x, t.y), shapeRadius)
      }

      // 2. Draw Draggable Shapes (Gradient filled)
      shapes.forEachIndexed { i, s ->
        if (i != draggedIndex) {
          drawCustomShape(s.type, s.gradientColors, Offset(s.currentX, s.currentY), shapeRadius, s.isMatched)
        }
      }
      if (draggedIndex != -1) {
        val s = shapes[draggedIndex]
        drawCustomShape(s.type, s.gradientColors, Offset(s.currentX, s.currentY), shapeRadius * 1.15f, false)
      }
    }

    // Material 3 Top Toolbar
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
            text = "Match the Shapes! 🧩",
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
              text = "Awesome!",
              fontSize = 32.sp,
              fontWeight = FontWeight.Black,
              color = TextDark,
              style = MaterialTheme.typography.headlineLarge,
              textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
              text = "You sorted all the shapes!",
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
                  .background(Brush.linearGradient(listOf(GradientGreenStart, GradientGreenEnd)))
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

// 3D Linear Gradient Shape Draw Logic
private fun DrawScope.drawCustomShape(
  type: ShapeType,
  gradientColors: List<Color>,
  center: Offset,
  radius: Float,
  isMatched: Boolean
) {
  val alpha = if (isMatched) 0.8f else 1.0f
  val brush = Brush.linearGradient(
    colors = gradientColors.map { it.copy(alpha = alpha) },
    start = Offset(center.x - radius, center.y - radius),
    end = Offset(center.x + radius, center.y + radius)
  )

  when (type) {
    ShapeType.CIRCLE -> {
      drawCircle(brush = brush, radius = radius, center = center)
      drawCircle(
        color = Color.White.copy(alpha = 0.35f),
        radius = radius * 0.25f,
        center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f)
      )
    }
    ShapeType.SQUARE -> {
      drawRect(
        brush = brush,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2)
      )
      drawRect(
        color = Color.White.copy(alpha = 0.35f),
        topLeft = Offset(center.x - radius * 0.8f, center.y - radius * 0.8f),
        size = Size(radius * 0.5f, radius * 0.5f)
      )
    }
    ShapeType.TRIANGLE -> {
      val path = createTrianglePath(center, radius * 2)
      drawPath(path = path, brush = brush)
    }
    ShapeType.STAR -> {
      val path = createStarPath(center, radius * 1.15f)
      drawPath(path = path, brush = brush)
    }
    ShapeType.HEART -> {
      val path = createHeartPath(center, radius * 2.2f)
      drawPath(path = path, brush = brush)
    }
    ShapeType.PENTAGON -> {
      val path = createPentagonPath(center, radius * 1.1f)
      drawPath(path = path, brush = brush)
    }
    ShapeType.DIAMOND -> {
      val path = createDiamondPath(center, radius * 1.15f)
      drawPath(path = path, brush = brush)
    }
    ShapeType.OVAL -> {
      drawOval(
        brush = brush,
        topLeft = Offset(center.x - radius * 1.3f, center.y - radius * 0.75f),
        size = Size(radius * 2.6f, radius * 1.5f)
      )
    }
  }
}

// White Target Container with colored outline matching the shape's color
private fun DrawScope.drawShapeOutline(
  type: ShapeType,
  outlineColor: Color,
  center: Offset,
  radius: Float
) {
  val strokeWidth = 8f
  val shadowColor = Color.White // Solid white backgrounds (consistent with comments)

  when (type) {
    ShapeType.CIRCLE -> {
      drawCircle(color = shadowColor, radius = radius, center = center)
      drawCircle(color = outlineColor, radius = radius, center = center, style = Stroke(width = strokeWidth))
    }
    ShapeType.SQUARE -> {
      drawRect(color = shadowColor, topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2))
      drawRect(color = outlineColor, topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2), style = Stroke(width = strokeWidth))
    }
    ShapeType.TRIANGLE -> {
      val path = createTrianglePath(center, radius * 2)
      drawPath(path = path, color = shadowColor)
      drawPath(path = path, color = outlineColor, style = Stroke(width = strokeWidth))
    }
    ShapeType.STAR -> {
      val path = createStarPath(center, radius * 1.15f)
      drawPath(path = path, color = shadowColor)
      drawPath(path = path, color = outlineColor, style = Stroke(width = strokeWidth))
    }
    ShapeType.HEART -> {
      val path = createHeartPath(center, radius * 2.2f)
      drawPath(path = path, color = shadowColor)
      drawPath(path = path, color = outlineColor, style = Stroke(width = strokeWidth))
    }
    ShapeType.PENTAGON -> {
      val path = createPentagonPath(center, radius * 1.1f)
      drawPath(path = path, color = shadowColor)
      drawPath(path = path, color = outlineColor, style = Stroke(width = strokeWidth))
    }
    ShapeType.DIAMOND -> {
      val path = createDiamondPath(center, radius * 1.15f)
      drawPath(path = path, color = shadowColor)
      drawPath(path = path, color = outlineColor, style = Stroke(width = strokeWidth))
    }
    ShapeType.OVAL -> {
      drawOval(
        color = shadowColor,
        topLeft = Offset(center.x - radius * 1.3f, center.y - radius * 0.75f),
        size = Size(radius * 2.6f, radius * 1.5f)
      )
      drawOval(
        color = outlineColor,
        topLeft = Offset(center.x - radius * 1.3f, center.y - radius * 0.75f),
        size = Size(radius * 2.6f, radius * 1.5f),
        style = Stroke(width = strokeWidth)
      )
    }
  }
}

private fun createTrianglePath(center: Offset, size: Float): Path {
  return Path().apply {
    moveTo(center.x, center.y - size * 0.55f)
    lineTo(center.x - size * 0.55f, center.y + size * 0.45f)
    lineTo(center.x + size * 0.55f, center.y + size * 0.45f)
    close()
  }
}

private fun createStarPath(center: Offset, radius: Float): Path {
  val path = Path()
  val points = 5
  val doublePoints = points * 2
  val outerRadius = radius
  val innerRadius = radius * 0.45f
  for (i in 0 until doublePoints) {
    val r = if (i % 2 == 0) outerRadius else innerRadius
    val angle = i * Math.PI / points - Math.PI / 2
    val x = (center.x + r * cos(angle)).toFloat()
    val y = (center.y + r * sin(angle)).toFloat()
    if (i == 0) {
      path.moveTo(x, y)
    } else {
      path.lineTo(x, y)
    }
  }
  path.close()
  return path
}

private fun createHeartPath(center: Offset, size: Float): Path {
  return Path().apply {
    val width = size
    val height = size
    val x = center.x - width / 2
    val y = center.y - height / 2 + (height * 0.1f)
    moveTo(x + width / 2, y + height * 0.20f)
    cubicTo(
      x + width * 0.15f, y,
      x, y + height * 0.35f,
      x + width / 2, y + height * 0.90f
    )
    cubicTo(
      x + width, y + height * 0.35f,
      x + width * 0.85f, y,
      x + width / 2, y + height * 0.20f
    )
    close()
  }
}

private fun createPentagonPath(center: Offset, radius: Float): Path {
  return Path().apply {
    for (i in 0 until 5) {
      val angle = i * 2.0 * Math.PI / 5 - Math.PI / 2
      val px = (center.x + radius * cos(angle)).toFloat()
      val py = (center.y + radius * sin(angle)).toFloat()
      if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
  }
}

private fun createDiamondPath(center: Offset, size: Float): Path {
  return Path().apply {
    moveTo(center.x, center.y - size)
    lineTo(center.x + size * 0.8f, center.y)
    lineTo(center.x, center.y + size)
    lineTo(center.x - size * 0.8f, center.y)
    close()
  }
}
