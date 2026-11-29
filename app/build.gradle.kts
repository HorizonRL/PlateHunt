import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
}

fun props(name: String) = Properties().apply {
  val f = rootProject.file(name)
  if (f.exists()) f.inputStream().use { load(it) }
}

// Firebase client config (not secret; ships inside every APK). See firebase.properties.
val firebase = props("firebase.properties")
// Upload key for Google Play. Never commit keystore.properties or the .jks file.
val keystore = props("keystore.properties")

android {
  namespace = "com.platehunt.app"
  compileSdk = 36
  defaultConfig {
    applicationId = "com.platehunt.app"
    minSdk = 26
    targetSdk = 36
    versionCode = 1
    versionName = "1.0.0"

    buildConfigField("String", "FIREBASE_PROJECT_ID", "\"${firebase.getProperty("projectId", "")}\"")
    buildConfigField("String", "FIREBASE_APP_ID", "\"${firebase.getProperty("appId", "")}\"")
    buildConfigField("String", "FIREBASE_API_KEY", "\"${firebase.getProperty("apiKey", "")}\"")
    buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"${firebase.getProperty("webClientId", "")}\"")
  }

  signingConfigs {
    if (keystore.getProperty("storeFile") != null) {
      create("upload") {
        storeFile = rootProject.file(keystore.getProperty("storeFile"))
        storePassword = keystore.getProperty("storePassword")
        keyAlias = keystore.getProperty("keyAlias")
        keyPassword = keystore.getProperty("keyPassword")
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.findByName("upload") ?: signingConfigs.getByName("debug")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  packaging {
    resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
  }
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.core.splashscreen)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  debugImplementation(libs.androidx.compose.ui.tooling)

  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.auth)
  implementation(libs.firebase.firestore)
  implementation(libs.kotlinx.coroutines.play.services)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play)
  implementation(libs.googleid)

  testImplementation(libs.junit)
}
