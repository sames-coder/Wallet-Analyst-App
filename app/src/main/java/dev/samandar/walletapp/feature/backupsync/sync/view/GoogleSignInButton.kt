package dev.samandar.walletapp.feature.backupsync.sync.view

import android.annotation.SuppressLint
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun GoogleSignInButton(
    modifier: Modifier = Modifier,
    onSignInSuccess: (String) -> Unit,
    onSignInError: (String) -> Unit,
) {
    val context = LocalContext.current

    // 1. Google Sign-In Sozlamalari
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
    }

    val googleSignInClient = remember {
        GoogleSignIn.getClient(context, gso)
    }

    // 2. Activity Result Launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (idToken != null) {
                    onSignInSuccess(idToken)
                } else {
                    onSignInError("ID Token topilmadi")
                }
            } catch (e: ApiException) {
                onSignInError(e.localizedMessage ?: "Google tizimiga kirishda xato")
            }
        }
    }

    // 3. UI Button (Cyber-Organic uslubida qilishing mumkin)
    Button(
        onClick = {
            // Avvalgi sessiyani tozalab yuborish (har doim account tanlash oynasi chiqishi uchun)
            googleSignInClient.signOut().addOnCompleteListener {
                launcher.launch(googleSignInClient.signInIntent)
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
            contentColor = Color.Black
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Text(text = stringResource(Strings.continue_with_google), color = MaterialTheme.colorScheme.onTertiary.copy(0.8f))
    }
}