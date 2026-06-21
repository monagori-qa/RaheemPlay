package com.example.toddlerplay.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import com.example.toddlerplay.theme.*
import kotlin.random.Random

data class ConfettiParticle(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val color: Color,
  val size: Float,
  val rotation: Float,
  val rotationSpeed: Float
)

@Composable
fun ConfettiCelebration(
  isActive: Boolean,
  onFinished: () -> Unit,
  modifier: Modifier = Modifier
) {
  if (!isActive) return

  val colors = listOf(PastelRed, PastelOrange, PastelYellow, PastelGreen, PastelBlue, PastelPurple, PastelPink, PastelTeal)
  val particles = remember {
    mutableStateListOf<ConfettiParticle>().apply {
      for (i in 0 until 100) {
        add(
          ConfettiParticle(
            x = Random.nextFloat() * 1080f, // assume standard screen width scale
            y = -50f,
            vx = Random.nextFloat() * 8f - 4f,
            vy = Random.nextFloat() * 12f + 8f,
            color = colors.random(),
            size = Random.nextFloat() * 25f + 15f,
            rotation = Random.nextFloat() * 360f,
            rotationSpeed = Random.nextFloat() * 12f - 6f
          )
        )
      }
    }
  }

  // Drive animation ticks using transitions
  val infiniteTransition = rememberInfiniteTransition(label = "confetti")
  val frameTime by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(16, easing = LinearEasing), // ticks roughly every 16ms
      repeatMode = RepeatMode.Restart
    ),
    label = "frameTime"
  )

  // Side-effect to check if all particles went off-screen
  var particlesActive by remember { mutableStateOf(true) }

  if (!particlesActive) {
    LaunchedEffect(Unit) {
      onFinished()
    }
    return
  }

  Canvas(modifier = modifier.fillMaxSize()) {
    val width = size.width
    val height = size.height

    var stillActive = false
    // Force evaluation by reading frameTime
    val tick = frameTime 

    for (i in particles.indices) {
      val p = particles[i]
      if (p.y > height + 50f) continue

      stillActive = true
      // Update position (warp side edges to keep screen filled during fall)
      val newX = (p.x + p.vx + width) % width
      val newY = p.y + p.vy
      val newRot = p.rotation + p.rotationSpeed
      
      particles[i] = p.copy(x = newX, y = newY, rotation = newRot)

      drawContext.canvas.save()
      drawContext.canvas.translate(newX, newY)
      drawContext.canvas.rotate(newRot)
      drawRect(
        color = p.color,
        size = androidx.compose.ui.geometry.Size(p.size, p.size * 0.6f)
      )
      drawContext.canvas.restore()
    }

    if (!stillActive) {
      particlesActive = false
    }
  }
}
