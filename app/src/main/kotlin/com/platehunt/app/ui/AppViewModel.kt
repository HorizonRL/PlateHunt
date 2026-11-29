package com.platehunt.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.platehunt.app.PlateHuntApp
import com.platehunt.app.data.Countries
import com.platehunt.app.data.Country
import com.platehunt.app.data.Stats
import com.platehunt.app.data.ThemeMode
import com.platehunt.app.data.Trip
import com.platehunt.app.data.User
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthState {
  data object Loading : AuthState
  data object SignedOut : AuthState
  data class SignedIn(val user: User) : AuthState
}

data class Celebration(val country: Country, val totalUnique: Int)

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(app: Application) : AndroidViewModel(app) {
  private val c = (app as PlateHuntApp).container

  val theme: StateFlow<ThemeMode> = c.settings.theme.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

  val auth: StateFlow<AuthState> = c.auth.user
    .map { if (it == null) AuthState.SignedOut else AuthState.SignedIn(it) }
    .stateIn(viewModelScope, SharingStarted.Eagerly, AuthState.Loading)

  /** null while the first snapshot is loading. */
  val trips: StateFlow<List<Trip>?> = c.auth.user
    .flatMapLatest { u -> if (u == null) flowOf(emptyList()) else c.trips.observeTrips(u.uid).catch { e -> toast(e.friendly()); emit(emptyList()) } }
    .stateIn(viewModelScope, SharingStarted.Eagerly, null)

  private val _celebration = MutableStateFlow<Celebration?>(null)
  val celebration = _celebration.asStateFlow()

  private val _message = MutableStateFlow<String?>(null)
  val message = _message.asStateFlow()

  private val user: User? get() = (auth.value as? AuthState.SignedIn)?.user

  fun toast(text: String) { _message.value = text }
  fun consumeMessage() { _message.value = null }
  fun dismissCelebration() { _celebration.value = null }

  fun setTheme(mode: ThemeMode) = viewModelScope.launch { c.settings.setTheme(mode) }

  fun signInWithGoogle(idToken: String, onDone: (Throwable?) -> Unit) = viewModelScope.launch {
    onDone(runCatching { c.auth.signInWithGoogle(idToken) }.exceptionOrNull())
  }

  fun signOut() = c.auth.signOut()

  fun deleteAccount(onDone: (Throwable?) -> Unit) = viewModelScope.launch {
    val u = user ?: return@launch
    val err = runCatching {
      c.trips.deleteUserData(u.uid)
      c.auth.deleteAccount()
    }.exceptionOrNull()
    onDone(err)
  }

  fun createTrip(name: String, locationCode: String?, onCreated: (String) -> Unit) = viewModelScope.launch {
    val u = user ?: return@launch
    runCatching { c.trips.createTrip(u, name, locationCode) }
      .onSuccess(onCreated)
      .onFailure { toast(it.friendly()) }
  }

  fun joinTrip(code: String, onJoined: (String) -> Unit) = viewModelScope.launch {
    val u = user ?: return@launch
    runCatching { c.trips.joinTrip(u, code) }
      .onSuccess { toast("You're in! Happy hunting 🚗"); onJoined(it) }
      .onFailure { toast(it.friendly()) }
  }

  /** Adds a plate. Celebrates when it's the user's first ever plate from that country. */
  fun addPlate(tripId: String, country: Country) {
    val u = user ?: return
    // Always check against the latest snapshot, never a copy captured by the UI.
    val trip = trips.value?.firstOrNull { it.id == tripId } ?: return
    if (country.code in trip.plates) { toast("${country.flag} ${country.name} is already in this trip"); return }
    val all = trips.value.orEmpty()
    val isNew = Stats.isNewForUser(country.code, all)
    if (isNew) {
      val unique = all.flatMap { it.plates.keys }.toSet().size + 1
      _celebration.value = Celebration(country, unique)
    } else {
      toast("${country.flag} ${country.name} added")
    }
    // Writes are applied locally right away and synced when online, so we don't block on the result.
    viewModelScope.launch {
      runCatching { c.trips.addPlate(trip.id, u, country.code) }.onFailure { toast(it.friendly()) }
    }
  }

  fun removePlate(trip: Trip, code: String) = viewModelScope.launch {
    runCatching { c.trips.removePlate(trip.id, code) }.onFailure { toast(it.friendly()) }
  }

  fun updateTrip(trip: Trip, name: String, locationCode: String?) = viewModelScope.launch {
    runCatching { c.trips.updateTrip(trip.id, name, locationCode) }.onFailure { toast(it.friendly()) }
  }

  fun leaveOrDelete(trip: Trip, onDone: () -> Unit) = viewModelScope.launch {
    val u = user ?: return@launch
    runCatching { if (trip.ownerUid == u.uid) c.trips.deleteTrip(trip) else c.trips.leaveTrip(trip.id, u.uid) }
      .onSuccess { onDone() }
      .onFailure { toast(it.friendly()) }
  }

  fun countryByCode(code: String?) = Countries.byCode(code)

  private fun Throwable.friendly(): String = when {
    this is com.platehunt.app.data.JoinException -> message ?: "Couldn't join"
    message?.contains("PERMISSION_DENIED") == true -> "You don't have access to that trip"
    message?.contains("RECENT_LOGIN", ignoreCase = true) == true || javaClass.simpleName.contains("RecentLogin") ->
      "For safety, sign out and in again, then retry"
    else -> message ?: "Something went wrong"
  }
}
