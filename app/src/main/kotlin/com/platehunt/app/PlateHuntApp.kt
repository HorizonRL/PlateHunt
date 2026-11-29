package com.platehunt.app

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.platehunt.app.data.AuthRepository
import com.platehunt.app.data.FirebaseSetup
import com.platehunt.app.data.SettingsRepository
import com.platehunt.app.data.TripRepository

class AppContainer(app: Application) {
  private val firebase = FirebaseSetup.init(app)
  val auth = AuthRepository(FirebaseAuth.getInstance(firebase))
  val trips = TripRepository(FirebaseFirestore.getInstance(firebase)) // offline cache is on by default
  val settings = SettingsRepository(app)
}

class PlateHuntApp : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}
