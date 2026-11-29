package com.platehunt.app.ui

import android.content.Intent
import android.text.format.DateUtils
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.platehunt.app.data.Countries
import com.platehunt.app.data.Country
import com.platehunt.app.data.PlateFind
import com.platehunt.app.data.Trip
import com.platehunt.app.data.User
import com.platehunt.app.ui.components.Avatar
import com.platehunt.app.ui.components.Chip
import com.platehunt.app.ui.components.EmptyState
import com.platehunt.app.ui.components.GlassCard
import com.platehunt.app.ui.components.GlowBackground
import com.platehunt.app.ui.components.GradientButton
import com.platehunt.app.ui.components.GradientText
import com.platehunt.app.ui.components.PlateBadge
import com.platehunt.app.ui.components.SectionLabel
import java.text.NumberFormat

private enum class Sort { RECENT, FARTHEST, NAME }

private fun relativeTime(at: Long): String =
  if (System.currentTimeMillis() - at < 60_000) "just now"
  else DateUtils.getRelativeTimeSpanString(at, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TripDetailScreen(trip: Trip, me: User, vm: AppViewModel, onBack: () -> Unit) {
  var query by remember { mutableStateOf("") }
  var sort by remember { mutableStateOf(Sort.RECENT) }
  var menu by remember { mutableStateOf(false) }
  var showShare by remember { mutableStateOf(false) }
  var showEdit by remember { mutableStateOf(false) }
  var confirmLeave by remember { mutableStateOf(false) }
  var removing by remember { mutableStateOf<PlateFind?>(null) }
  val focus = LocalFocusManager.current
  val home = trip.location
  val isOwner = trip.ownerUid == me.uid
  val nf = remember { NumberFormat.getIntegerInstance() }

  val tripId = trip.id
  val add: (Country) -> Unit = { c -> vm.addPlate(tripId, c); query = ""; focus.clearFocus() }
  fun distance(c: Country?): Int? = if (home != null && c != null) Countries.distanceKm(home, c) else null

  val plates = trip.plates.values.let { list ->
    when (sort) {
      Sort.RECENT -> list.sortedByDescending { it.addedAt }
      Sort.FARTHEST -> list.sortedByDescending { distance(it.country) ?: -1 }
      Sort.NAME -> list.sortedBy { it.country?.name ?: it.code }
    }
  }

  GlowBackground {
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
      // Top bar
      Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = { showShare = true }) { Icon(Icons.Rounded.IosShare, "Share trip") }
        IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreHoriz, "More") }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
          DropdownMenuItem(
            text = { Text("Edit trip") }, leadingIcon = { Icon(Icons.Rounded.Edit, null) },
            onClick = { menu = false; showEdit = true },
          )
          DropdownMenuItem(
            text = { Text(if (isOwner) "Delete trip" else "Leave trip") },
            leadingIcon = { Icon(if (isOwner) Icons.Rounded.Delete else Icons.Rounded.Logout, null) },
            onClick = { menu = false; confirmLeave = true },
          )
        }
      }

      LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Column {
            Text(trip.name, style = MaterialTheme.typography.headlineLarge)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
              if (home != null) Chip("📍 ${home.flag} ${home.name}") { showEdit = true }
              else Chip("📍 Set trip country") { showEdit = true }
              Spacer(Modifier.width(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                trip.members.take(5).forEach { Avatar(it.name, 26.dp) }
              }
            }
          }
        }
        item {
          GlassCard(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
              GradientText("${trip.count}", MaterialTheme.typography.displayLarge)
              Text(
                if (trip.count == 1) " country found" else " countries found",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 14.dp),
              )
            }
            val europeLeft = Countries.europe.count { it.code !in trip.plates }
            Text(
              "$europeLeft European countries still out there",
              style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        item {
          Column(Modifier.animateContentSize().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextField(
              query, { query = it.take(40) }, "Spotted a plate? Type D, NL, Italy…",
              leadingSearch = true, capitalization = KeyboardCapitalization.Characters,
              onDone = { Countries.search(query).firstOrNull()?.let(add) },
            )
            CountrySuggestions(
              query, onPick = add, found = trip.plates.keys,
              trailing = { c -> distance(c)?.let { "${nf.format(it)} km" } },
            )
          }
        }
        if (plates.isNotEmpty()) item {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            SectionLabel("Collected", Modifier.weight(1f))
            Sort.entries.filter { it != Sort.FARTHEST || home != null }.forEach { s ->
              val label = when (s) { Sort.RECENT -> "Recent"; Sort.FARTHEST -> "Farthest"; Sort.NAME -> "A–Z" }
              Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (s == sort) FontWeight.Bold else FontWeight.Normal,
                color = if (s == sort) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { sort = s }.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
        if (plates.isEmpty() && query.isBlank()) item {
          EmptyState("🔭", "Eyes on the road", "Type the letters on a plate's blue band (or the country name) to log it.")
        }
        items(plates, key = { it.code }) { p ->
          val c = p.country
          GlassCard(
            Modifier.fillMaxWidth().animateItem()
              .clip(RoundedCornerShape(24.dp))
              .combinedClickable(onClick = {}, onLongClick = { removing = p }),
            radius = 24.dp,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              PlateBadge(p.code, c?.flag ?: "🏳️", height = 44.dp)
              Spacer(Modifier.width(14.dp))
              Column(Modifier.weight(1f)) {
                Text(c?.name ?: p.code, style = MaterialTheme.typography.titleMedium)
                val who = if (p.addedByUid == me.uid) "you" else p.addedByName.substringBefore(' ')
                Text(
                  "by $who · ${relativeTime(p.addedAt)}",
                  style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              distance(c)?.let { km ->
                Column(horizontalAlignment = Alignment.End) {
                  Text(nf.format(km), style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Monospace)
                  Text("km away", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
          }
        }
        if (plates.isNotEmpty()) item {
          Text(
            "Long-press a plate to remove it." + if (home != null) " Distances are capital to capital." else "",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
          )
        }
      }
    }
  }

  if (showShare) ShareDialog(trip) { showShare = false }
  if (showEdit) NewTripDialog(
    title = "Edit trip", initialName = trip.name, initialLocation = home, confirm = "Save",
    onDismiss = { showEdit = false },
  ) { n, l -> showEdit = false; vm.updateTrip(trip, n, l) }
  removing?.let { p ->
    AlertDialog(
      onDismissRequest = { removing = null },
      title = { Text("Remove ${p.country?.name ?: p.code}?") },
      text = { Text("It will be removed from this trip for everyone.") },
      confirmButton = { TextButton(onClick = { vm.removePlate(trip, p.code); removing = null }) { Text("Remove") } },
      dismissButton = { TextButton(onClick = { removing = null }) { Text("Cancel") } },
    )
  }
  if (confirmLeave) AlertDialog(
    onDismissRequest = { confirmLeave = false },
    title = { Text(if (isOwner) "Delete “${trip.name}”?" else "Leave “${trip.name}”?") },
    text = {
      Text(
        if (isOwner) "This deletes the trip and its plates for everyone it's shared with. This can't be undone."
        else "You'll stop seeing this trip. You can rejoin with its code.",
      )
    },
    confirmButton = {
      TextButton(onClick = { confirmLeave = false; vm.leaveOrDelete(trip, onBack) }) { Text(if (isOwner) "Delete" else "Leave") }
    },
    dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Cancel") } },
  )
}

@Composable
private fun ShareDialog(trip: Trip, onDismiss: () -> Unit) {
  val context = LocalContext.current
  @Suppress("DEPRECATION") val clipboard = LocalClipboardManager.current
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Hunt together", fontWeight = FontWeight.Bold) },
    text = {
      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
          "Friends who join can see this trip and add plates too.",
          color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        GradientText(
          trip.inviteCode.chunked(3).joinToString(" "),
          MaterialTheme.typography.displayMedium.copy(fontFamily = FontFamily.Monospace, letterSpacing = 4.sp),
          Modifier.clickable { clipboard.setText(AnnotatedString(trip.inviteCode)) },
        )
        Text("Tap the code to copy", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))
        GradientButton("Share invite", Modifier.fillMaxWidth()) {
          val text = "Join my PlateHunt trip “${trip.name}” 🚗\n\nOpen PlateHunt → Join with code → ${trip.inviteCode}\n" +
            "or tap: platehunt://join/${trip.inviteCode}"
          val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
          context.startActivity(Intent.createChooser(send, "Share trip"))
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
  )
}
