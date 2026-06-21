package com.example.toddlerplay.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toddlerplay.R
import com.example.toddlerplay.audio.SoundSynthesizer
import com.example.toddlerplay.theme.TextDark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  synthesizer: SoundSynthesizer,
  onSplashFinished: () -> Unit,
  modifier: Modifier = Modifier
) {
  val animationProgress = remember { Animatable(0f) }

  // Premium superhero sky sunburst gradient
  val skyGradient = Brush.verticalGradient(
    colors = listOf(
      Color(0xFF81D4FA), // Vibrant sky blue
      Color(0xFFE1F5FE), // Soft blue
      Color(0xFFFFF9C4)  // Warm sunburst yellow
    )
  )

  LaunchedEffect(Unit) {
    // 1. Play the heroic fanfare theme immediately
    synthesizer.playHeroicFanfare()

    // 2. Perform the spring overshoot fly-in animation
    animationProgress.animateTo(
      targetValue = 1f,
      animationSpec = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow
      )
    )

    // 3. Hold on screen for total of 3.5 seconds
    delay(2800)
    onSplashFinished()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(skyGradient),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .offset(y = ((1f - animationProgress.value) * 350f).dp) // Flies in upwards
        .scale(0.3f + 0.7f * animationProgress.value) // Zooms in
        .alpha(animationProgress.value) // Fades in
    ) {
      // Superhero Toddler Raheem Collectible Card
      ElevatedCard(
        shape = RoundedCornerShape(36.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 20.dp),
        modifier = Modifier
          .size(290.dp)
          .border(
            width = 5.dp,
            brush = Brush.linearGradient(
              colors = listOf(
                Color(0xFFFFD54F), // Gold border
                Color(0xFFFF8A65), // Sunset orange border
                Color(0xFF4FC3F7)  // Electric blue border
              )
            ),
            shape = RoundedCornerShape(36.dp)
          )
      ) {
        Image(
          painter = painterResource(id = R.drawable.superhero_raheem),
          contentDescription = "Superhero Toddler Raheem",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
      }

      Spacer(modifier = Modifier.height(28.dp))

      // Animated bold superhero game title
      Text(
        text = "Raheem Play! 🦸‍♂️",
        fontSize = 38.sp,
        fontWeight = FontWeight.Black,
        color = TextDark,
        style = MaterialTheme.typography.headlineLarge
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Fun secondary subtitle
      Text(
        text = "Super Toddler Adventures",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark.copy(alpha = 0.6f),
        style = MaterialTheme.typography.bodyMedium
      )
    }
  }
}
