package com.example.toddlerplay.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

data class XyloKey(
  val note: String,
  val frequency: Double,
  val gradientColors: List<Color>,
  val widthFraction: Float // wide at bottom, narrow at top
)

data class MusicNoteParticle(
  val id: Long,
  val text: String,
  var x: Float,
  var y: Float,
  val speedY: Float,
  val amplitude: Float,
  val frequency: Float,
  val color: Color,
  var alpha: Float = 1.0f,
  var scale: Float = 0.5f,
  val birthTime: Long
)

@Composable
fun XylophoneScreen(
  synthesizer: SoundSynthesizer,
  onBackToMenu: () -> Unit,
  modifier: Modifier = Modifier
) {
  val textMeasurer = rememberTextMeasurer()
  val scope = rememberCoroutineScope()
  val particles = remember { mutableStateListOf<MusicNoteParticle>() }

  val keys = remember {
    listOf(
      XyloKey("C", 523.25, listOf(GradientPinkStart, GradientPinkEnd), 0.70f),    // High C
      XyloKey("B", 493.88, listOf(GradientPurpleStart, GradientPurpleEnd), 0.74f),
      XyloKey("A", 440.00, listOf(GradientBlueStart, GradientBlueEnd), 0.78f),
      XyloKey("G", 392.00, listOf(GradientTealStart, GradientTealEnd), 0.82f),
      XyloKey("F", 349.23, listOf(GradientGreenStart, GradientGreenEnd), 0.86f),
      XyloKey("E", 329.63, listOf(GradientYellowStart, GradientYellowEnd), 0.90f),
      XyloKey("D", 293.66, listOf(GradientOrangeStart, GradientOrangeEnd), 0.94f),
      XyloKey("C", 261.63, listOf(GradientRedStart, GradientRedEnd), 0.98f)      // Low C
    )
  }

  // Premium vertical gradient for screen background
  val bgGradient = Brush.verticalGradient(
    colors = listOf(
      Color(0xFFFFF3E0), // Soft cream
      Color(0xFFFFE0B2)  // Soft apricot
    )
  )

  // Walnut cherry wood horizontal gradient for vertical frame bars
  val woodGradient = Brush.horizontalGradient(
    colors = listOf(
      Color(0xFF3E2723), // Dark cocoa edge shadow
      Color(0xFF5D4037), // Shadow brown
      Color(0xFF8D6E63), // Warm cherry brown
      Color(0xFF5D4037), // Depth shadow
      Color(0xFF3E2723)  // Dark shadow
    )
  )

  BoxWithConstraints(
    modifier = modifier
      .background(bgGradient)
      .safeDrawingPadding()
  ) {
    val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
    val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

    // Particle updater loop
    LaunchedEffect(Unit) {
      while (true) {
        val now = System.currentTimeMillis()
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
          val p = iterator.next()
          val age = now - p.birthTime
          if (age > 2000) {
            iterator.remove()
          } else {
            // Drift up
            p.y -= p.speedY
            // Sway left and right
            p.x += sin(age.toFloat() * 0.005f * p.frequency) * p.amplitude * 0.05f
            p.alpha = 1.0f - (age.toFloat() / 2000f)
            p.scale = 0.5f + (age.toFloat() / 2000f) * 1.2f
          }
        }
        // Force state update to trigger recompose
        if (particles.isNotEmpty()) {
          val temp = particles.toList()
          particles.clear()
          particles.addAll(temp)
        }
        delay(16)
      }
    }

    // Wood frame & Keys Layout
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(start = 16.dp, end = 16.dp, top = 86.dp, bottom = 16.dp)
    ) {
      // Wood frame left
      Box(
        modifier = Modifier
          .fillMaxHeight()
          .width(22.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(woodGradient)
          .border(1.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
      )

      // Active keys stack
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        keys.forEach { key ->
          XylophoneKeyButton(
            keyInfo = key,
            onPress = {
              synthesizer.playTone(key.frequency, 350)
              
              // Spawn musical note particle
              val noteEmojis = listOf("🎵", "🎶", "✨", "🔔")
              val spawnX = widthPx / 2f + (Random.nextFloat() * 150f - 75f)
              // Calculate screen Y based on key index
              val keyIndex = keys.indexOf(key)
              val keyHeight = heightPx / 10f
              val spawnY = (keyIndex + 1) * keyHeight + 40f

              particles.add(
                MusicNoteParticle(
                  id = Random.nextLong(),
                  text = noteEmojis.random(),
                  x = spawnX,
                  y = spawnY,
                  speedY = Random.nextFloat() * 2f + 2f,
                  amplitude = Random.nextFloat() * 30f + 20f,
                  frequency = Random.nextFloat() * 2f + 1f,
                  color = key.gradientColors.first(),
                  birthTime = System.currentTimeMillis()
                )
              )
            }
          )
        }
      }

      // Wood frame right
      Box(
        modifier = Modifier
          .fillMaxHeight()
          .width(22.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(woodGradient)
          .border(1.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
      )
    }

    // Draw Particles on top
    Canvas(modifier = Modifier.fillMaxSize()) {
      particles.forEach { p ->
        val textLayoutResult = textMeasurer.measure(
          text = p.text,
          style = TextStyle(
            fontSize = (24 * p.scale).sp,
            color = p.color.copy(alpha = p.alpha)
          )
        )
        drawText(
          textMeasurer = textMeasurer,
          text = p.text,
          topLeft = Offset(p.x - textLayoutResult.size.width / 2f, p.y - textLayoutResult.size.height / 2f),
          style = TextStyle(
            fontSize = (24 * p.scale).sp,
            color = p.color.copy(alpha = p.alpha)
          )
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
            text = "Tiny Xylophone! 🎶",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = TextDark
          )
        }
      }
    }
  }
}

@Composable
fun XylophoneKeyButton(
  keyInfo: XyloKey,
  onPress: () -> Unit
) {
  var isPressed by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.92f else 1.0f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "keyScale"
  )

  LaunchedEffect(isPressed) {
    if (isPressed) {
      delay(120)
      isPressed = false
    }
  }

  val keyGradient = Brush.verticalGradient(
    colors = keyInfo.gradientColors
  )

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isPressed) 2.dp else 8.dp),
    modifier = Modifier
      .fillMaxWidth(keyInfo.widthFraction)
      .height(54.dp)
      .scale(scale)
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(keyGradient)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null
        ) {
          isPressed = true
          onPress()
        }
        .border(2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
      contentAlignment = Alignment.Center
    ) {
      // Small metallic rivets on sides (realistic touch!)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(
              Brush.radialGradient(
                colors = listOf(Color(0xFFE0E0E0), Color(0xFF9E9E9E), Color(0xFF616161))
              )
            )
            .border(1.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(5.dp))
        )
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(
              Brush.radialGradient(
                colors = listOf(Color(0xFFE0E0E0), Color(0xFF9E9E9E), Color(0xFF616161))
              )
            )
            .border(1.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(5.dp))
        )
      }

      // Display the Note Letter in bold contrast
      Text(
        text = keyInfo.note,
        fontSize = 24.sp,
        fontWeight = FontWeight.Black,
        color = TextDark
      )
    }
  }
}
