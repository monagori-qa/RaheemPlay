package com.example.toddlerplay.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.toddlerplay.BalloonPop
import com.example.toddlerplay.ShapeSorter
import com.example.toddlerplay.Utensils
import com.example.toddlerplay.Xylophone
import com.example.toddlerplay.ReadingGame
import com.example.toddlerplay.theme.*
import kotlinx.coroutines.delay

@Composable
fun MenuScreen(
  onNavigateToGame: (NavKey) -> Unit,
  modifier: Modifier = Modifier
) {
  // Premium diagonal sky-gradient
  val skyGradient = Brush.linearGradient(
    colors = listOf(
      Color(0xFFE0F7FA), // Soft cyan
      Color(0xFFFFF9C4), // Soft cream yellow
      Color(0xFFFFF0F5)  // Soft lavender pink
    )
  )

  Box(
    modifier = modifier
      .background(skyGradient)
      .safeDrawingPadding()
  ) {
    CloudsBackground()

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp, vertical = 16.dp)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Top
    ) {
      Spacer(modifier = Modifier.height(28.dp))

      PulsatingTitle()

      Spacer(modifier = Modifier.height(36.dp))

      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Balloon Pop card with Pink-Pink gradient
        GameCard(
          title = "🎈 Balloon Pop",
          subtitle = "Learn Colors & Numbers",
          gradient = Brush.linearGradient(listOf(GradientPinkStart, GradientPinkEnd)),
          emoji = "🎈",
          onClick = { onNavigateToGame(BalloonPop) }
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Shape Matcher with Green-Green gradient
        GameCard(
          title = "🧩 Shape Matcher",
          subtitle = "Sort Shapes",
          gradient = Brush.linearGradient(listOf(GradientGreenStart, GradientGreenEnd)),
          emoji = "🧩",
          onClick = { onNavigateToGame(ShapeSorter) }
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Utensils Match with Teal-Teal gradient
        GameCard(
          title = "🍽️ Utensils Match",
          subtitle = "Match Kitchen Tools",
          gradient = Brush.linearGradient(listOf(GradientTealStart, GradientTealEnd)),
          emoji = "🍽️",
          onClick = { onNavigateToGame(Utensils) }
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Xylophone with Orange-Orange gradient
        GameCard(
          title = "🎹 Tiny Xylophone",
          subtitle = "Play Sounds & Music",
          gradient = Brush.linearGradient(listOf(GradientOrangeStart, GradientOrangeEnd)),
          emoji = "🎹",
          onClick = { onNavigateToGame(Xylophone) }
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Word Matcher with Purple-Purple gradient
        GameCard(
          title = "🔤 Word Matcher",
          subtitle = "Learn to Spell & Read",
          gradient = Brush.linearGradient(listOf(GradientPurpleStart, GradientPurpleEnd)),
          emoji = "🔤",
          onClick = { onNavigateToGame(ReadingGame) }
        )
      }

      Spacer(modifier = Modifier.height(32.dp))
    }
  }
}

@Composable
fun PulsatingTitle() {
  val infiniteTransition = rememberInfiniteTransition(label = "titleScale")
  val scale by infiniteTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(1800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "titleScale"
  )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.scale(scale)
  ) {
    Text(
      text = "RaheemPlay! 🌟",
      fontSize = 52.sp,
      fontWeight = FontWeight.Black,
      color = TextDark,
      textAlign = TextAlign.Center,
      style = androidx.compose.ui.text.TextStyle(
        shadow = androidx.compose.ui.graphics.Shadow(
          color = Color.White.copy(alpha = 0.8f),
          blurRadius = 12f
        )
      )
    )
  }
}

@Composable
fun CloudsBackground() {
  val infiniteTransition = rememberInfiniteTransition(label = "clouds")
  
  val cloud1Offset by infiniteTransition.animateFloat(
    initialValue = -120f,
    targetValue = 1100f,
    animationSpec = infiniteRepeatable(
      animation = tween(42000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "cloud1"
  )

  val cloud2Offset by infiniteTransition.animateFloat(
    initialValue = 1100f,
    targetValue = -120f,
    animationSpec = infiniteRepeatable(
      animation = tween(52000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "cloud2"
  )

  Box(modifier = Modifier.fillMaxSize()) {
    Box(
      modifier = Modifier
        .offset(x = cloud1Offset.dp, y = 80.dp)
        .size(width = 130.dp, height = 55.dp)
        .clip(RoundedCornerShape(28.dp))
        .background(Color.White.copy(alpha = 0.45f))
    )

    Box(
      modifier = Modifier
        .offset(x = cloud2Offset.dp, y = 240.dp)
        .size(width = 170.dp, height = 70.dp)
        .clip(RoundedCornerShape(35.dp))
        .background(Color.White.copy(alpha = 0.35f))
    )
  }
}

@Composable
fun GameCard(
  title: String,
  subtitle: String,
  gradient: Brush,
  emoji: String,
  onClick: () -> Unit
) {
  var isPressed by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.90f else 1.0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "cardScale"
  )

  LaunchedEffect(isPressed) {
    if (isPressed) {
      delay(120)
      isPressed = false
      onClick()
    }
  }

  ElevatedCard(
    shape = RoundedCornerShape(36.dp),
    elevation = CardDefaults.elevatedCardElevation(
      defaultElevation = 10.dp,
      pressedElevation = 2.dp
    ),
    modifier = Modifier
      .fillMaxWidth(0.92f)
      .height(115.dp)
      .scale(scale)
      .clickable { isPressed = true }
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(gradient)
        // Thin glowing border for premium visual texture
        .border(2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(36.dp))
        .padding(horizontal = 24.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Glowing circular badge with a semi-translucent glass effect
        Box(
          modifier = Modifier
            .size(64.dp)
            .background(Color.White.copy(alpha = 0.38f), shape = RoundedCornerShape(22.dp))
            .border(1.5.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(22.dp)),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = emoji,
            fontSize = 38.sp
          )
        }
        Spacer(modifier = Modifier.width(20.dp))
        Column {
          Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = Color.White, // White text pops beautifully on rich gradients
            style = MaterialTheme.typography.titleLarge
          )
          Text(
            text = subtitle,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.bodyMedium
          )
        }
      }
    }
  }
}
