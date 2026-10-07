package dev.samandar.walletapp.wallet.presentation.ui.home.homeTopBar

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.topbars.topbarScreen.PremiumButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    onMenuClick: () -> Unit,
    navController: NavController,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(Strings.title_home),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 20.sp,
                modifier = Modifier.padding(start = 8.dp)
            )
        },
        navigationIcon = {
            PremiumButton(
                onClick = onMenuClick,
                icon = R.drawable.menu_icon2,
                color = Color.White,
                modifier = Modifier
            )
        },
        actions = {
            PremiumButton(
                onClick = { navController.navigate(Screen.BackUpScreen.route) },
                icon = R.drawable.backup_ic,
                color = Color.White,
                modifier = Modifier.padding(end = 12.dp)
            )
            PremiumButton(
                onClick = { navController.navigate(Screen.SettingScreen.route) },
                icon = R.drawable.setting_ic,
                color = Color.White,
                modifier = Modifier.padding(end = 16.dp)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = accentColor,
        )
    )
}
