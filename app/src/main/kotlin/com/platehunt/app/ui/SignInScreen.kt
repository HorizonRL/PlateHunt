package com.platehunt.app.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.platehunt.app.BuildConfig
import com.platehunt.app.data.Countries
import com.platehunt.app.ui.components.GlowBackground
import com.platehunt.app.ui.components.GradientButton
import com.platehunt.app.ui.components.GradientText
import com.platehunt.app.ui.components.PlateBadge
import kotlinx.coroutines.launch

private suspend fun googleIdToken(context: Context): String {
  val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).build()
  val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
  val cred = CredentialManager.create(context).getCredential(context, request).credential
  if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
    return GoogleIdTokenCredential.createFrom(cred.data).idToken
  }
  error("Unexpected credential type")
}

@Composable
fun SignInScreen(vm: AppViewModel) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var busy by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }

  GlowBackground {
    Column(
      Modifier.fillMaxSize().safeDrawingPadding().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("D", "F", "I", "CH", "NL").forEach { code ->
          val c = Countries.byCode(code)!!
          PlateBadge(c.code, c.flag, height = 34.dp)
        }
      }
      Spacer(Modifier.height(36.dp))
      GradientText("PlateHunt", MaterialTheme.typography.displayLarge)
      Spacer(Modifier.height(10.dp))
      Text(
        "Spot plates from other countries on the road.\nCollect them all.",
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(48.dp))
      GradientButton(
        text = if (busy) "Signing in…" else "Continue with Google",
        enabled = !busy,
        modifier = Modifier.fillMaxWidth(),
        leading = {
          if (busy) CircularProgressIndicator(Modifier.padding(end = 12.dp).width(20.dp).height(20.dp), color = Color.White, strokeWidth = 2.dp)
          else Text("G", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.padding(end = 12.dp))
        },
      ) {
        error = null
        busy = true
        scope.launch {
          runCatching { googleIdToken(context) }
            .onSuccess { token -> vm.signInWithGoogle(token) { e -> busy = false; error = e?.message } }
            .onFailure { e ->
              busy = false
              if (e !is GetCredentialCancellationException) error = e.message ?: e.javaClass.simpleName
            }
        }
      }
      error?.let {
        Text(
          "Sign-in failed: $it", color = MaterialTheme.colorScheme.error,
          textAlign = TextAlign.Center, modifier = Modifier.padding(top = 14.dp),
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      Spacer(Modifier.height(20.dp))
      Text(
        "Your trips sync across devices and can be shared with friends.",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}
