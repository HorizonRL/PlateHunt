# Firestore data is mapped by hand (no reflection), so no model keep rules are needed.
-keep class com.google.android.libraries.identity.googleid.** { *; }
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }
