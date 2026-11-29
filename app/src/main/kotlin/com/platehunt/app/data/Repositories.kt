package com.platehunt.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.platehunt.app.BuildConfig
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val Context.dataStore by preferencesDataStore("settings")

class SettingsRepository(private val context: Context) {
  private val themeKey = stringPreferencesKey("theme")
  val theme: Flow<ThemeMode> = context.dataStore.data.map { p ->
    runCatching { ThemeMode.valueOf(p[themeKey] ?: "") }.getOrDefault(ThemeMode.SYSTEM)
  }
  suspend fun setTheme(mode: ThemeMode) { context.dataStore.edit { it[themeKey] = mode.name } }
}

object FirebaseSetup {
  val isConfigured: Boolean
    get() = BuildConfig.FIREBASE_PROJECT_ID.isNotBlank() && BuildConfig.FIREBASE_API_KEY.isNotBlank()

  fun init(context: Context): FirebaseApp =
    FirebaseApp.getApps(context).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
      ?: FirebaseApp.initializeApp(
        context.applicationContext,
        FirebaseOptions.Builder()
          .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
          .setApplicationId(BuildConfig.FIREBASE_APP_ID)
          .setApiKey(BuildConfig.FIREBASE_API_KEY)
          .build(),
      )
}

class AuthRepository(private val auth: FirebaseAuth) {
  val user: Flow<User?> = callbackFlow {
    val l = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.toUser()) }
    auth.addAuthStateListener(l)
    awaitClose { auth.removeAuthStateListener(l) }
  }

  val current: User? get() = auth.currentUser?.toUser()

  suspend fun signInWithGoogle(idToken: String) {
    auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
  }

  fun signOut() = auth.signOut()

  suspend fun deleteAccount() { auth.currentUser?.delete()?.await() }

  private fun com.google.firebase.auth.FirebaseUser.toUser() = User(
    uid = uid,
    name = displayName?.takeIf { it.isNotBlank() } ?: email?.substringBefore('@') ?: "Hunter",
    email = email.orEmpty(),
    photoUrl = photoUrl?.toString(),
  )
}

class JoinException(message: String) : Exception(message)

/**
 * Firestore layout:
 *  trips/{tripId}   name, ownerUid, memberUids[], memberNames{uid:name}, locationCode, inviteCode,
 *                   createdAt, plates{CODE:{by, byName, at}}
 *  invites/{CODE}   tripId  (lets a friend find the trip from the shared code)
 */
class TripRepository(private val db: FirebaseFirestore) {
  private val trips = db.collection("trips")
  private val invites = db.collection("invites")

  fun observeTrips(uid: String): Flow<List<Trip>> = callbackFlow {
    val reg = trips.whereArrayContains("memberUids", uid).addSnapshotListener { snap, err ->
      if (err != null) { close(err); return@addSnapshotListener }
      trySend(snap?.documents.orEmpty().mapNotNull(::toTrip).sortedByDescending { it.createdAt })
    }
    awaitClose { reg.remove() }
  }

  suspend fun createTrip(user: User, name: String, locationCode: String?): String {
    val doc = trips.document()
    val code = newInviteCode()
    val batch = db.batch()
    batch.set(doc, mapOf(
      "name" to name.trim(),
      "ownerUid" to user.uid,
      "memberUids" to listOf(user.uid),
      "memberNames" to mapOf(user.uid to user.name),
      "locationCode" to locationCode,
      "inviteCode" to code,
      "createdAt" to FieldValue.serverTimestamp(),
      "plates" to emptyMap<String, Any>(),
    ))
    batch.set(invites.document(code), mapOf("tripId" to doc.id, "ownerUid" to user.uid))
    batch.commit().await()
    return doc.id
  }

  suspend fun addPlate(tripId: String, user: User, code: String) {
    trips.document(tripId).update(
      FieldPath.of("plates", code),
      mapOf("by" to user.uid, "byName" to user.name, "at" to FieldValue.serverTimestamp()),
    ).await()
  }

  suspend fun removePlate(tripId: String, code: String) {
    trips.document(tripId).update(FieldPath.of("plates", code), FieldValue.delete()).await()
  }

  suspend fun updateTrip(tripId: String, name: String, locationCode: String?) {
    trips.document(tripId).update(mapOf("name" to name.trim(), "locationCode" to locationCode)).await()
  }

  /** Joins a friend's trip by invite code. Returns the trip id. */
  suspend fun joinTrip(user: User, rawCode: String): String {
    val code = rawCode.trim().uppercase()
    if (code.length < 4) throw JoinException("That code looks too short")
    val invite = runCatching { invites.document(code).get().await() }.getOrNull()
    val tripId = invite?.getString("tripId") ?: throw JoinException("No trip found for code $code")
    // The rules accept this update only when joinCode matches the trip's secret invite code.
    trips.document(tripId).set(
      mapOf(
        "memberUids" to FieldValue.arrayUnion(user.uid),
        "memberNames" to mapOf(user.uid to user.name),
        "joinCode" to code,
      ),
      SetOptions.merge(),
    ).await()
    return tripId
  }

  suspend fun leaveTrip(tripId: String, uid: String) {
    trips.document(tripId).update(
      FieldPath.of("memberUids"), FieldValue.arrayRemove(uid),
      FieldPath.of("memberNames", uid), FieldValue.delete(),
    ).await()
  }

  suspend fun deleteTrip(trip: Trip) {
    val batch = db.batch()
    batch.delete(trips.document(trip.id))
    batch.delete(invites.document(trip.inviteCode))
    batch.commit().await()
  }

  /** Removes everything that belongs to [uid]: owned trips are deleted, shared ones are left. */
  suspend fun deleteUserData(uid: String) {
    val mine = trips.whereArrayContains("memberUids", uid).get().await().documents.mapNotNull(::toTrip)
    for (t in mine) {
      if (t.ownerUid == uid) deleteTrip(t) else leaveTrip(t.id, uid)
    }
  }

  private fun newInviteCode(): String {
    val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // no 0/O/1/I confusion
    return (1..6).map { alphabet.random() }.joinToString("")
  }

  @Suppress("UNCHECKED_CAST")
  private fun toTrip(d: DocumentSnapshot): Trip? {
    val name = d.getString("name") ?: return null
    val names = d.get("memberNames") as? Map<String, String> ?: emptyMap()
    val uids = d.get("memberUids") as? List<String> ?: emptyList()
    val plates = (d.get("plates") as? Map<String, Map<String, Any?>> ?: emptyMap()).mapNotNull { (code, v) ->
      code to PlateFind(
        code = code,
        addedByUid = v["by"] as? String ?: "",
        addedByName = v["byName"] as? String ?: "",
        addedAt = (v["at"] as? Timestamp)?.toDate()?.time ?: System.currentTimeMillis(),
      )
    }.toMap()
    return Trip(
      id = d.id,
      name = name,
      ownerUid = d.getString("ownerUid").orEmpty(),
      members = uids.map { Member(it, names[it] ?: "Friend") },
      locationCode = d.getString("locationCode"),
      inviteCode = d.getString("inviteCode").orEmpty(),
      createdAt = d.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis(),
      plates = plates,
    )
  }
}
