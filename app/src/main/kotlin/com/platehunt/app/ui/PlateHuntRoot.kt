package com.platehunt.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.platehunt.app.data.ThemeMode
import com.platehunt.app.data.User
import com.platehunt.app.ui.components.Avatar
import com.platehunt.app.ui.components.CelebrationOverlay
import com.platehunt.app.ui.components.GlowBackground
import com.platehunt.app.ui.components.SectionLabel
import com.platehunt.app.ui.theme.AccentGradient
import com.platehunt.app.ui.theme.LocalGlass

private enum class Tab(val label: String, val icon: ImageVector) {
  TRIPS("Trips", Icons.Rounded.DirectionsCar),
  SUMMARY("Summary", Icons.Rounded.AutoAwesome),
}

const val PRIVACY_URL = "https://platehunt-game.web.app/privacy"
const val DELETE_ACCOUNT_URL = "https://platehunt-game.web.app/delete-account"

@Composable
fun PlateHuntRoot(vm: AppViewModel, pendingJoinCode: String?, onJoinCodeConsumed: () -> Unit) {
  val auth by vm.auth.collectAsState()
  val celebration by vm.celebration.collectAsState()
  val message by vm.message.collectAsState()
  val snackbar = remember { SnackbarHostState() }

  LaunchedEffect(message) {
    message?.let { snackbar.showSnackbar(it); vm.consumeMessage() }
  }

  Box(Modifier.fillMaxSize()) {
    when (val a = auth) {
      AuthState.Loading -> GlowBackground { CircularProgressIndicator(Modifier.align(Alignment.Center)) }
      AuthState.SignedOut -> SignInScreen(vm)
      is AuthState.SignedIn -> SignedInApp(vm, a.user, pendingJoinCode, onJoinCodeConsumed)
    }
    celebration?.let { CelebrationOverlay(it.country, it.totalUnique, vm::dismissCelebration) }
    SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 96.dp)) {
      Snackbar(it, shape = CircleShape)
    }
  }
}

@Composable
private fun SignedInApp(vm: AppViewModel, user: User, pendingJoinCode: String?, onJoinCodeConsumed: () -> Unit) {
  val trips by vm.trips.collectAsState()
  var tab by rememberSaveable { mutableStateOf(Tab.TRIPS) }
  var openTripId by rememberSaveable { mutableStateOf<String?>(null) }
  var showProfile by remember { mutableStateOf(false) }
  val openTrip = trips?.firstOrNull { it.id == openTripId }

  if (pendingJoinCode != null) {
    JoinDialog(pendingJoinCode, onDismiss = onJoinCodeConsumed) { code ->
      onJoinCodeConsumed()
      vm.joinTrip(code) { openTripId = it }
    }
  }

  BackHandler(enabled = openTripId != null) { openTripId = null }

  AnimatedContent(
    targetState = openTrip != null,
    transitionSpec = {
      if (targetState) (slideInHorizontally { it / 3 } + fadeIn()) togetherWith fadeOut()
      else fadeIn() togetherWith (slideOutHorizontally { it / 3 } + fadeOut())
    },
    label = "nav",
  ) { inTrip ->
    if (inTrip && openTrip != null) {
      TripDetailScreen(openTrip, user, vm) { openTripId = null }
    } else {
      GlowBackground {
        val padding = PaddingValues(top = 0.dp, bottom = 96.dp)
        Box(Modifier.fillMaxSize().statusBarsPadding()) {
          AnimatedContent(tab, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "tab") { t ->
            when (t) {
              Tab.TRIPS -> TripsScreen(
                user, trips, padding,
                onOpen = { openTripId = it.id },
                onCreate = { n, l -> vm.createTrip(n, l) { id -> openTripId = id } },
                onJoin = { code -> vm.joinTrip(code) { id -> openTripId = id } },
                onProfile = { showProfile = true },
              )
              Tab.SUMMARY -> SummaryScreen(trips.orEmpty(), padding)
            }
          }
        }
        FloatingTabBar(tab, { tab = it }, Modifier.align(Alignment.BottomCenter))
      }
    }
  }

  if (showProfile) ProfileSheet(vm, user) { showProfile = false }
}

/** iOS-style floating glass pill tab bar. */
@Composable
private fun FloatingTabBar(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
  val glass = LocalGlass.current
  Row(
    modifier
      .navigationBarsPadding()
      .padding(bottom = 16.dp)
      .clip(CircleShape)
      .background(if (glass.isDark) Color(0xFF16161F).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.94f))
      .border(1.dp, glass.cardBorder, CircleShape)
      .padding(6.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Tab.entries.forEach { t ->
      val on = t == selected
      Row(
        Modifier
          .clip(CircleShape)
          .then(if (on) Modifier.background(AccentGradient) else Modifier)
          .clickable { onSelect(t) }
          .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(t.icon, null, tint = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.padding(start = 8.dp))
        Text(
          t.label, style = MaterialTheme.typography.labelLarge,
          color = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileSheet(vm: AppViewModel, user: User, onDismiss: () -> Unit) {
  val theme by vm.theme.collectAsState()
  val context = LocalContext.current
  var confirmDelete by remember { mutableStateOf(false) }
  ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(user.name, 52.dp)
        Column(Modifier.padding(start = 14.dp)) {
          Text(user.name, style = MaterialTheme.typography.titleLarge)
          Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      SectionLabel("Appearance")
      SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        val modes = listOf(ThemeMode.SYSTEM to "Auto", ThemeMode.LIGHT to "Light", ThemeMode.DARK to "Dark")
        modes.forEachIndexed { i, (m, label) ->
          SegmentedButton(
            selected = theme == m, onClick = { vm.setTheme(m) },
            shape = SegmentedButtonDefaults.itemShape(i, modes.size),
          ) { Text(label) }
        }
      }
      Spacer(Modifier.height(4.dp))
      TextButton(onClick = { onDismiss(); vm.signOut() }) { Text("Sign out", fontWeight = FontWeight.SemiBold) }
      TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))) }) { Text("Privacy policy") }
      TextButton(onClick = { confirmDelete = true }) {
        Text("Delete account", color = MaterialTheme.colorScheme.error)
      }
    }
  }
  if (confirmDelete) AlertDialog(
    onDismissRequest = { confirmDelete = false },
    title = { Text("Delete your account?") },
    text = { Text("Your trips are deleted, you're removed from shared trips, and your sign-in is erased. This can't be undone.") },
    confirmButton = {
      TextButton(onClick = {
        confirmDelete = false
        vm.deleteAccount { e -> if (e == null) onDismiss() else vm.toast(e.message ?: "Couldn't delete account") }
      }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
    },
    dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
  )
}
