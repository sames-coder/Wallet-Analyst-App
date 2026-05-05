package dev.samandar.walletapp.premium.premium_ui.components.account

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.premium.premium_ui.components.PremiumGlassCard
import dev.samandar.walletapp.premium.premium_ui.components.statisticCard.EmptyStateView
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.domain.model.account.Account
import dev.samandar.walletapp.wallet.presentation.ui.account.accountDetail.AccountDetailBottomSheet
import dev.samandar.walletapp.wallet.presentation.viewmodel.AccountViewModel


@Composable
fun AccountCardPremium(
    viewModel: AccountViewModel = hiltViewModel(),
    navController: NavController,
    accentColor: Color,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedAccount by remember { mutableStateOf<Account?>(null) }
    val premiumTheme = LocalPremiumColors.current

    // 🚀 MESH ANIMATION (Background uchun)
    val infiniteTransition = rememberInfiniteTransition(label = "AccountsMesh")
    val meshOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Reverse),
        label = "Mesh"
    )

    PremiumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        accentColor = accentColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 🎨 1. DYNAMIC BACKGROUND
            Canvas(modifier = Modifier
                .matchParentSize()
                .blur(50.dp)) {
                drawRect(color = premiumTheme.background.copy(alpha = 0.6f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.2f), Color.Transparent),
                        center = Offset(size.width * (1 - meshOffset), size.height * meshOffset)
                    ),
                    radius = size.maxDimension * 0.8f
                )
            }

            // 📝 2. CONTENT LAYER
            Column(modifier = Modifier.padding(20.dp)) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(Strings.title_account).uppercase(),
                            style = TextStyle(
                                letterSpacing = 1.5.sp,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                            )
                        )
                        // Kichik indikator (nechta hisob borligi)
                        Text(
                            text = stringResource(R.string.label_active_accounts_count, state.accounts.size),
                            fontSize = 10.sp,
                            color = accentColor.copy(0.6f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(premiumTheme.onSurface.copy(alpha = 0.03f), CircleShape)
                            .border(1.dp, accentColor.copy(alpha = 0.3f), CircleShape)
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable { navController.navigate(Screen.Wallet.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(R.drawable.arrow_right_ic), null, tint = accentColor,
                            modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (state.isLoading) {
                    AccountCardSkeletonPremium()
                } else if (state.accounts.isEmpty()) {
                    EmptyStateView(modifier = Modifier.height(100.dp), accentColor = accentColor)
                } else {
                    // Optimized Grid
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.accounts.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { account ->
                                    PremiumAccountItem(
                                        account = account,
                                        modifier = Modifier.weight(1f),
                                        onClick = { selectedAccount = account },
                                        accentColor = accentColor
                                    )
                                }
                                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // BottomSheet Logic remains same
    selectedAccount?.let { account ->
        AccountDetailBottomSheet(
            account = account,
            onDismiss = { selectedAccount = null },
            onUpdate = { acc ->
                selectedAccount = null
                navController.navigate(Screen.editAccount.route + "/${acc.id}")
            },
            onDelete = { acc ->
                viewModel.deleteAccount(acc)
                selectedAccount = null
            },
            navController = navController,
        )
    }
}