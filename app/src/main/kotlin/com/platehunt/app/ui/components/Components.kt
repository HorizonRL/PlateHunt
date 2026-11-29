package com.platehunt.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.platehunt.app.ui.theme.AccentGradient
import com.platehunt.app.ui.theme.EuBlue
import com.platehunt.app.ui.theme.EuYellow
import com.platehunt.app.ui.theme.LocalGlass
import kotlin.math.cos
import kotlin.math.sin

/** Soft drifting neon glows behind every screen. */
@Composable
fun GlowBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
  val glass = LocalGlass.current
  val t by rememberInfiniteTransition(label = "glow").animateFloat(
    0f, (2 * Math.PI).toFloat(),
    infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart), label = "t",
  )
  Box(modifier.fillMaxSize().background(glass.background)) {
    Canvas(Modifier.fillMaxSize()) {
      val r = size.minDimension * 0.75f
      val a = Offset(size.width * (0.2f + 0.1f * cos(t)), size.height * (0.12f + 0.05f * sin(t)))
      val b = Offset(size.width * (0.9f + 0.08f * sin(t)), size.height * (0.55f + 0.06f * cos(t)))
      drawCircle(Brush.radialGradient(listOf(glass.glowA, Color.Transparent), a, r), r, a)
      drawCircle(Brush.radialGradient(listOf(glass.glowB, Color.Transparent), b, r), r, b)
    }
    content()
  }
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  radius: Dp = 24.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = LocalGlass.current
  val shape = RoundedCornerShape(radius)
  Column(
    modifier
      .clip(shape)
      .background(glass.card)
      .border(1.dp, glass.cardBorder, shape)
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(18.dp),
    content = content,
  )
}

/** Pill button filled with the signature violet→pink→cyan gradient. */
@Composable
fun GradientButton(
  text: String,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leading: @Composable (RowScope.() -> Unit)? = null,
  onClick: () -> Unit,
) {
  Row(
    modifier
      .height(56.dp)
      .clip(CircleShape)
      .background(AccentGradient)
      .alpha(if (enabled) 1f else 0.5f)
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 24.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    leading?.invoke(this)
    Text(text, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
  }
}

/** A mini EU-style licence plate: blue band with the code, white plate with the flag. */
@Composable
fun PlateBadge(code: String, flag: String, modifier: Modifier = Modifier, height: Dp = 44.dp) {
  val shape = RoundedCornerShape(height * 0.18f)
  Row(
    modifier
      .height(height)
      .clip(shape)
      .background(Color.White)
      .border(2.dp, Color(0xFF111111), shape),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      Modifier.fillMaxHeight().width(height * 0.62f).background(EuBlue),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text("★", color = EuYellow, fontSize = (height.value * 0.22f).sp, lineHeight = (height.value * 0.24f).sp)
      Text(
        code, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
        fontSize = (height.value * (if (code.length > 2) 0.2f else 0.28f)).sp, lineHeight = (height.value * 0.3f).sp,
      )
    }
    Text(
      flag, fontSize = (height.value * 0.5f).sp,
      modifier = Modifier.padding(horizontal = height * 0.22f),
    )
  }
}

@Composable
fun FlagCircle(flag: String, size: Dp = 40.dp, dimmed: Boolean = false) {
  val glass = LocalGlass.current
  Box(
    Modifier.size(size).clip(CircleShape).background(glass.subtle).border(1.dp, glass.cardBorder, CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(flag, fontSize = (size.value * 0.52f).sp, modifier = Modifier.alpha(if (dimmed) 0.25f else 1f))
  }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
  Text(
    text.uppercase(), modifier = modifier,
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    letterSpacing = 1.4.sp,
  )
}

/** Text painted with the accent gradient. */
@Composable
fun GradientText(text: String, style: androidx.compose.ui.text.TextStyle, modifier: Modifier = Modifier) {
  Text(text, modifier = modifier, style = style.copy(brush = AccentGradient))
}

@Composable
fun Chip(text: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
  val glass = LocalGlass.current
  Text(
    text,
    modifier
      .clip(CircleShape)
      .background(glass.subtle)
      .border(1.dp, glass.cardBorder, CircleShape)
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(horizontal = 12.dp, vertical = 6.dp),
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.onSurface,
  )
}

@Composable
fun Avatar(name: String, size: Dp = 28.dp) {
  Box(
    Modifier.size(size).clip(CircleShape).background(AccentGradient),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      name.trim().take(1).uppercase().ifEmpty { "?" },
      color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.45f).sp,
      fontFamily = FontFamily.SansSerif,
    )
  }
}

@Composable
fun EmptyState(emoji: String, title: String, body: String, modifier: Modifier = Modifier) {
  Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Text(emoji, fontSize = 56.sp)
    Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp), textAlign = TextAlign.Center)
    Text(
      body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp),
    )
  }
}
