package com.platehunt.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.platehunt.app.data.Country
import com.platehunt.app.data.Trip
import com.platehunt.app.data.User
import com.platehunt.app.ui.components.Avatar
import com.platehunt.app.ui.components.Chip
import com.platehunt.app.ui.components.EmptyState
import com.platehunt.app.ui.components.GlassCard
import com.platehunt.app.ui.components.GradientButton
import com.platehunt.app.ui.components.GradientText
import com.platehunt.app.ui.components.SectionLabel

@Composable
fun TripsScreen(
  user: User,
  trips: List<Trip>?,
  contentPadding: PaddingValues,
  onOpen: (Trip) -> Unit,
  onCreate: (name: String, location: String?) -> Unit,
  onJoin: (code: String) -> Unit,
  onProfile: () -> Unit,
) {
  var showNew by remember { mutableStateOf(false) }
  var showJoin by remember { mutableStateOf(false) }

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
      Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
          SectionLabel("Hey ${user.name.substringBefore(' ')} 👋")
          GradientText("Your trips", MaterialTheme.typography.headlineLarge)
        }
        Box(Modifier.size(44.dp)) {
          androidx.compose.material3.IconButton(onClick = onProfile) { Avatar(user.name, 40.dp) }
        }
      }
    }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GradientButton(
          "New trip", Modifier.weight(1f),
          leading = { Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.padding(end = 6.dp)) },
        ) { showNew = true }
        GlassCard(Modifier.weight(1f).height(56.dp), radius = 28.dp, onClick = { showJoin = true }) {
          Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(Icons.Rounded.Login, null, modifier = Modifier.padding(end = 6.dp))
            Text("Join with code", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
    when {
      trips == null -> item {
        Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
      }
      trips.isEmpty() -> item {
        EmptyState("🚗", "No trips yet", "Start a trip before you hit the road, then log every foreign plate you spot.")
      }
      else -> items(trips, key = { it.id }) { TripCard(it, user) { onOpen(it) } }
    }
  }

  if (showNew) NewTripDialog(onDismiss = { showNew = false }) { n, l -> showNew = false; onCreate(n, l) }
  if (showJoin) JoinDialog(onDismiss = { showJoin = false }) { showJoin = false; onJoin(it) }
}

@Composable
private fun TripCard(trip: Trip, me: User, onClick: () -> Unit) {
  GlassCard(Modifier.fillMaxWidth(), onClick = onClick) {
    Row(verticalAlignment = Alignment.Top) {
      Column(Modifier.weight(1f)) {
        Text(trip.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
          trip.location?.let {
            Icon(Icons.Rounded.Place, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(" ${it.flag} ${it.name}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(10.dp))
          }
          if (trip.members.size > 1) {
            Icon(Icons.Rounded.Group, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              " ${trip.members.size} hunters", style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Column(horizontalAlignment = Alignment.End) {
        GradientText("${trip.count}", MaterialTheme.typography.headlineLarge)
        Text(if (trip.count == 1) "country" else "countries", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
    if (trip.plates.isNotEmpty()) {
      Spacer(Modifier.height(12.dp))
      val flags = trip.platesRecentFirst().mapNotNull { it.country?.flag }
      Text(
        flags.take(14).joinToString(" ") + if (flags.size > 14) "  +${flags.size - 14}" else "",
        fontSize = 22.sp, maxLines = 1, overflow = TextOverflow.Clip,
      )
    }
  }
}

@Composable
fun NewTripDialog(
  title: String = "New trip",
  initialName: String = "",
  initialLocation: Country? = null,
  confirm: String = "Start hunting",
  onDismiss: () -> Unit,
  onConfirm: (String, String?) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var location by remember { mutableStateOf(initialLocation) }
  var query by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassTextField(name, { name = it.take(80) }, "Trip name, e.g. Alps road trip")
        SectionLabel("Where are you travelling? (optional)")
        if (location != null) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Chip("${location!!.flag} ${location!!.name}")
            TextButton(onClick = { location = null }) { Text("Change") }
          }
        } else {
          GlassTextField(query, { query = it }, "Country or plate code", leadingSearch = true, capitalization = KeyboardCapitalization.Words)
          CountrySuggestions(query, onPick = { location = it; query = "" })
          Text(
            "Set it to see how far each plate travelled to meet you.",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    confirmButton = {
      TextButton(enabled = name.isNotBlank(), onClick = { onConfirm(name.trim(), location?.code) }) { Text(confirm) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun JoinDialog(initial: String = "", onDismiss: () -> Unit, onJoin: (String) -> Unit) {
  var code by remember { mutableStateOf(initial) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Join a trip", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Ask your travel buddy for their 6-letter trip code.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        GlassTextField(
          code, { code = it.uppercase().filter(Char::isLetterOrDigit).take(6) }, "ABC123",
          capitalization = KeyboardCapitalization.Characters, onDone = { if (code.length == 6) onJoin(code) },
        )
      }
    },
    confirmButton = { TextButton(enabled = code.length == 6, onClick = { onJoin(code) }) { Text("Join") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
