package com.platehunt.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.platehunt.app.data.Countries
import com.platehunt.app.data.Stats
import com.platehunt.app.data.Trip
import com.platehunt.app.ui.components.FlagCircle
import com.platehunt.app.ui.components.GlassCard
import com.platehunt.app.ui.components.GradientText
import com.platehunt.app.ui.components.SectionLabel
import com.platehunt.app.ui.theme.AccentGradientSoft
import com.platehunt.app.ui.theme.LocalGlass
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryScreen(trips: List<Trip>, contentPadding: PaddingValues) {
  val s = Stats.summarize(trips)
  val europeFound = Countries.europe.count { it.code in s.foundCodes }
  val beyond = Countries.all.filter { it.code in s.foundCodes && it !in Countries.europe }

  LazyColumn(
    Modifier.fillMaxSize(),
    contentPadding = PaddingValues(
      start = 20.dp, end = 20.dp,
      top = contentPadding.calculateTopPadding() + 12.dp,
      bottom = contentPadding.calculateBottomPadding() + 24.dp,
    ),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column {
        SectionLabel("All trips")
        GradientText("Summary", MaterialTheme.typography.headlineLarge)
      }
    }
    item {
      GlassCard(Modifier.fillMaxWidth()) {
        SectionLabel("Unique countries")
        GradientText("${s.uniqueCountries}", MaterialTheme.typography.displayLarge)
        Text(
          "$europeFound of ${Countries.europe.size} in Europe",
          style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        val glass = LocalGlass.current
        Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(glass.subtle)) {
          Box(
            Modifier.fillMaxWidth(europeFound / Countries.europe.size.toFloat()).height(10.dp)
              .clip(CircleShape).background(AccentGradientSoft),
          )
        }
      }
    }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        StatTile("Total trips", "${s.totalTrips}", Modifier.weight(1f))
        StatTile("Avg per trip", String.format(Locale.getDefault(), "%.1f", s.averagePerTrip), Modifier.weight(1f))
      }
    }
    item {
      GlassCard(Modifier.fillMaxWidth()) {
        SectionLabel("Best trip 🏆")
        if (s.bestTripName == null) {
          Text("Log a plate to crown a winner", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        } else {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
            Text(
              s.bestTripName, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f),
              maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            GradientText("${s.bestTripCount}", MaterialTheme.typography.headlineLarge)
          }
          Text(
            if (s.bestTripCount == 1) "country" else "countries",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.End),
          )
        }
      }
    }
    s.farthest?.let { (country, km) ->
      item {
        GlassCard(Modifier.fillMaxWidth()) {
          SectionLabel("Farthest traveller 🛣️")
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
            FlagCircle(country.flag, 44.dp)
            Text(country.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).padding(start = 12.dp))
            Text("${NumberFormat.getIntegerInstance().format(km)} km", style = MaterialTheme.typography.titleLarge)
          }
        }
      }
    }
    item {
      GlassCard(Modifier.fillMaxWidth()) {
        SectionLabel("Europe collection")
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Countries.europe.sortedBy { if (it.code in s.foundCodes) 0 else 1 }.forEach {
            FlagCircle(it.flag, 40.dp, dimmed = it.code !in s.foundCodes)
          }
        }
        if (beyond.isNotEmpty()) {
          Spacer(Modifier.height(16.dp))
          SectionLabel("Beyond Europe")
          Spacer(Modifier.height(8.dp))
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { beyond.forEach { FlagCircle(it.flag, 40.dp) } }
        }
      }
    }
  }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
  GlassCard(modifier) {
    SectionLabel(label)
    GradientText(value, MaterialTheme.typography.displayMedium, Modifier.padding(top = 4.dp))
  }
}
