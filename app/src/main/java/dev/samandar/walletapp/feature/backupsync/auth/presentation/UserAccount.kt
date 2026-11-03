package dev.samandar.walletapp.feature.backupsync.auth.presentation


import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import dev.samandar.walletapp.core.common.Strings
import kotlinx.coroutines.launch

@Composable
fun UserAccountHeader(
    isLoggedIn: Boolean,
    userName: String,
    userEmail: String,
    userPhoto: String?,
    onLogoutClick: () -> Unit,
    viewModel: AuthViewModel,
    accentColor: Color,
) {
    // 1. Google Login uchun Launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            if (account != null) {
                // ✅ Firebase token emas, Account-ni yuboramiz
                viewModel.onSignInSuccess(account)
            }
        } catch (e: ApiException) {
            // Xatolikni ko'rsatish (Toast yoki Log)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp) // Bir oz ko'proq joy yaxshi
    ) {
        // --- AVATAR SECTION ---
        Box(
            modifier = Modifier
                .size(100.dp)
                .border(2.dp, accentColor.copy(0.2f), CircleShape)
                .padding(6.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.03f)
            ) {
                // userPhoto String? bo'lgani uchun AsyncImage uni o'zi tekshiradi
                if (isLoggedIn && !userPhoto.isNullOrEmpty()) {
                    AsyncImage(
                        model = userPhoto,
                        contentDescription = "Profile",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        tint = accentColor.copy(alpha = 0.6f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- TEXT INFO ---
        Text(
            text = userName,
            style = MaterialTheme.walletTypography.title.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onTertiary
        )

        Text(
            text = userEmail,
            style = MaterialTheme.walletTypography.body,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- BUTTONS SECTION ---
        if (isLoggedIn) {
            Button(
                onClick = onLogoutClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                    contentColor = MaterialTheme.colorScheme.error
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Icon(
                    Icons.Default.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Strings.logout_title))
            }
        } else {
            // ✅ Launcher-ni ishga tushirish
            Button(
                onClick = { launcher.launch(viewModel.getSignInIntent()) },
                modifier = Modifier.width(220.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                )
            ) {
                // Google Icon (agar asset bo'lsa qo'shishing mumkin)
                Text("Google orqali ulanish")
            }
        }
    }
}