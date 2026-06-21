package com.example.toddlerplay.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toddlerplay.audio.SoundSynthesizer
import com.example.toddlerplay.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class Balloon(
  val id: Int,
  var x: Float,
  var y: Float,
  val size: Float,
  val speed: Float,
  val color: Color,
  val text: String,
  var isPopped: Boolean = false
)

data class BalloonParticle(
  var x: Float,
  var y: Float,
  val vx: Float,
  val vy: Float,
  val color: Color,
  val size: Float,
  var alpha: Float = 1.0f
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BalloonPopScreen(
  synthesizer: SoundSynthesizer,
  onBackToMenu: () -> Unit,
  modifier: Modifier = Modifier
) {
  val textMeasurer = rememberTextMeasurer()
  var score by remember { mutableStateOf(0) }

  val balloons = remember { mutableStateListOf<Balloon>() }
  val particles = remember { mutableStateListOf<BalloonParticle>() }

  // Premium linear sky-gradient
  val skyGradient = Brush.linearGradient(
    colors = listOf(
      Color(0xFFE0F7FA), // Soft cyan
      Color(0xFFE1F5FE), // Soft blue
      Color(0xFFFFF9C4)  // Soft yellow glow
    )
  )

  BoxWithConstraints(
    modifier = modifier
      .background(skyGradient)
      .safeDrawingPadding()
  ) {
    val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
    val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

    LaunchedEffect(widthPx, heightPx) {
      if (widthPx > 0 && balloons.isEmpty()) {
        for (i in 0 until 6) {
          balloons.add(
            Balloon(
              id = i,
              x = Random.nextFloat() * (widthPx - 200f) + 100f,
              y = heightPx + 100f + (i * 250f),
              size = Random.nextFloat() * 40f + 110f,
              speed = Random.nextFloat() * 3f + 3f,
              color = listOf(PastelRed, PastelOrange, PastelYellow, PastelGreen, PastelBlue, PastelPurple, PastelPink, PastelTeal).random(),
              text = if (Random.nextBoolean()) (1..9).random().toString() else ('A'..'Z').random().toString()
            )
          )
        }
      }
    }

    LaunchedEffect(widthPx, heightPx) {
      while (true) {
        if (widthPx > 0) {
          for (i in balloons.indices) {
            val b = balloons[i]
            if (!b.isPopped) {
              val newY = b.y - b.speed
              if (newY < -b.size) {
                balloons[i] = b.copy(
                  x = Random.nextFloat() * (widthPx - 200f) + 100f,
                  y = heightPx + 100f,
                  color = listOf(PastelRed, PastelOrange, PastelYellow, PastelGreen, PastelBlue, PastelPurple, PastelPink, PastelTeal).random(),
                  text = if (Random.nextBoolean()) (1..9).random().toString() else ('A'..'Z').random().toString(),
                  isPopped = false
                )
              } else {
                balloons[i] = b.copy(y = newY)
              }
            }
          }

          val iterator = particles.iterator()
          while (iterator.hasNext()) {
            val p = iterator.next()
            p.x += p.vx
            p.y += p.vy
            p.alpha -= 0.04f
            if (p.alpha <= 0f) {
              iterator.remove()
            }
          }
        }
        delay(16)
      }
    }

    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(widthPx, heightPx) {
          detectTapGestures { offset ->
            for (i in balloons.indices) {
              val b = balloons[i]
              if (!b.isPopped) {
                val dx = offset.x - b.x
                val dy = offset.y - b.y
                val distance = kotlin.math.sqrt(dx * dx + dy * dy)
                if (distance < b.size * 0.9f) {
                  balloons[i] = b.copy(isPopped = true)
                  synthesizer.playPop()
                  synthesizer.speak(b.text)
                  score++

                  for (k in 0 until 18) {
                    val angle = Random.nextFloat() * 2 * Math.PI
                    val speed = Random.nextFloat() * 10f + 4f
                    particles.add(
                      BalloonParticle(
                        x = b.x,
                        y = b.y,
                        vx = (cos(angle) * speed).toFloat(),
                        vy = (sin(angle) * speed).toFloat(),
                        color = b.color,
                        size = Random.nextFloat() * 16f + 10f,
                        alpha = 1.0f
                      )
                    )
                  }

                  val index = i
                  val targetB = balloons[index]
                  val resetX = Random.nextFloat() * (widthPx - 200f) + 100f
                  balloons[index] = targetB.copy(
                    x = resetX,
                    y = heightPx + 150f,
                    color = listOf(PastelRed, PastelOrange, PastelYellow, PastelGreen, PastelBlue, PastelPurple, PastelPink, PastelTeal).random(),
                    text = if (Random.nextBoolean()) (1..9).random().toString() else ('A'..'Z').random().toString(),
                    isPopped = false
                  )
                  break
                }
              }
            }
          }
        }
    ) {
      balloons.forEach { b ->
        if (!b.isPopped) {
          drawBalloon(b)

          val textLayoutResult = textMeasurer.measure(
            text = b.text,
            style = TextStyle(
              fontSize = 34.sp,
              fontWeight = FontWeight.Black,
              color = Color.White
            )
          )
          drawText(
            textMeasurer = textMeasurer,
            text = b.text,
            topLeft = Offset(
              x = b.x - textLayoutResult.size.width / 2f,
              y = b.y - textLayoutResult.size.height / 2f - (b.size * 0.12f)
            ),
            style = TextStyle(
              fontSize = 34.sp,
              fontWeight = FontWeight.Black,
              color = Color.White
            )
          )
        }
      }

      particles.forEach { p ->
        drawCircle(
          color = p.color.copy(alpha = p.alpha),
          radius = p.size,
          center = Offset(p.x, p.y)
        )
      }
    }

    // Material 3 Header Overlay
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Glassmorphic Menu Button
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

      // Premium Glassmorphic Scoreboard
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
            text = "🎈 Popped: $score",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = TextDark
          )
        }
      }
    }
  }
}

// 3D Glossy Sphere Draw Logic
private fun DrawScope.drawBalloon(b: Balloon) {
  val width = b.size
  val height = b.size * 1.25f

  val stringPath = Path().apply {
    moveTo(b.x, b.y + height / 2f)
    cubicTo(
      b.x - 15f, b.y + height / 2f + 30f,
      b.x + 15f, b.y + height / 2f + 60f,
      b.x, b.y + height / 2f + 90f
    )
  }
  drawPath(
    path = stringPath,
    color = Color.Gray.copy(alpha = 0.6f),
    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
  )

  // 3D radial gloss brush
  val radialBrush = Brush.radialGradient(
    colors = listOf(
      Color.White.copy(alpha = 0.6f), // specular highlight peak
      b.color,
      b.color.copy(alpha = 0.85f)      // shadow depth edge
    ),
    center = Offset(b.x - width * 0.15f, b.y - height * 0.15f),
    radius = width * 0.7f
  )

  drawOval(
    brush = radialBrush,
    topLeft = Offset(b.x - width / 2f, b.y - height / 2f),
    size = Size(width, height)
  )

  val tiePath = Path().apply {
    moveTo(b.x, b.y + height / 2f - 5f)
    lineTo(b.x - 12f, b.y + height / 2f + 10f)
    lineTo(b.x + 12f, b.y + height / 2f + 10f)
    close()
  }
  drawPath(
    path = tiePath,
    color = b.color
  )

  // Subtitle inner glossy specular bubble line
  drawCircle(
    color = Color.White.copy(alpha = 0.4f),
    radius = width * 0.15f,
    center = Offset(b.x - width * 0.22f, b.y - height * 0.22f)
  )
}
