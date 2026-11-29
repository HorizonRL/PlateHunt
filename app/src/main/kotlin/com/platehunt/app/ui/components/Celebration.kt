package com.platehunt.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.platehunt.app.data.Country
import com.platehunt.app.ui.theme.EuBlue
import com.platehunt.app.ui.theme.PlateBlueBright
import com.platehunt.app.ui.theme.PlateYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class Piece(
  val angle: Float, val speed: Float, val spin: Float, val color: Color,
  val w: Float, val h: Float, val drift: Float,
)

/**
 * Full-screen "new country unlocked" moment: confetti burst, bouncing flag, haptics.
 * Shown only when the plate is new across ALL of the user's trips.
 */
@Composable
fun CelebrationOverlay(country: Country, totalUnique: Int, onDone: () -> Unit) {
  val haptics = LocalHapticFeedback.current
  val progress = remember { Animatable(0f) }
  val flagScale = remember { Animatable(0.2f) }
  val textAlpha = remember { Animatable(0f) }
  val pieces = remember {
    val colors = listOf(PlateYellow, PlateYellow, PlateBlueBright, EuBlue, Color.White, Color(0xFFE5383B), Color(0xFF2BA84A))
    List(160) {
      Piece(
        angle = Random.nextFloat() * 360f,
        speed = 0.35f + Random.nextFloat() * 0.9f,
        spin = Random.nextFloat() * 720f - 360f,
        color = colors.random(),
        w = 8f + Random.nextFloat() * 10f,
        h = 5f + Random.nextFloat() * 8f,
        drift = Random.nextFloat() * 2f - 1f,
      )
    }
  }

  LaunchedEffect(country.code) {
    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    launch { progress.animateTo(1f, tween(2600, easing = LinearEasing)) }
    launch { flagScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow)) }
    launch { delay(250); textAlpha.animateTo(1f, tween(400)) }
    delay(180); haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    delay(3600)
    onDone()
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Color(0xFF0C0C0D).copy(alpha = 0.94f))
      .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onDone),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(Modifier.fillMaxSize()) {
      val p = progress.value
      val origin = Offset(size.width / 2, size.height * 0.42f)
      val maxR = size.maxDimension * 0.75f
      pieces.forEach { pc ->
        val rad = Math.toRadians(pc.angle.toDouble())
        val dist = maxR * pc.speed * (1 - (1 - p) * (1 - p)) // ease-out burst
        val gravity = size.height * 0.55f * p * p
        val x = origin.x + (cos(rad) * dist).toFloat() + pc.drift * 60f * p
        val y = origin.y + (sin(rad) * dist).toFloat() + gravity
        rotate(pc.spin * p, Offset(x, y)) {
          drawRect(pc.color.copy(alpha = (1.2f - p).coerceIn(0f, 1f)), Offset(x, y), Size(pc.w, pc.h))
        }
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
      Text(
        country.flag, fontSize = 120.sp,
        modifier = Modifier.graphicsLayer { scaleX = flagScale.value; scaleY = flagScale.value },
      )
      Spacer(Modifier.height(12.dp))
      Column(Modifier.graphicsLayer { alpha = textAlpha.value }, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("NEW COUNTRY!", style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp), color = PlateYellow)
        Text(
          country.name, color = Color.White, style = MaterialTheme.typography.headlineMedium,
          modifier = Modifier.padding(top = 4.dp),
        )
        Spacer(Modifier.height(20.dp))
        PlateBadge(country.code, country.flag, height = 56.dp)
        Spacer(Modifier.height(20.dp))
        Text(
          "That's #$totalUnique in your collection 🎉",
          color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        )
        Text(
          "Tap to keep hunting", color = Color.White.copy(alpha = 0.5f),
          style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 24.dp),
        )
      }
    }
  }
}
