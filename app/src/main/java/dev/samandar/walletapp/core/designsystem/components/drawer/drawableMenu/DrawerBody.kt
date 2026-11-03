package dev.samandar.walletapp.core.designsystem.components.drawer.drawableMenu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.designsystem.theme.LocalPremiumColors
import dev.samandar.walletapp.core.designsystem.theme.Home
import dev.samandar.walletapp.core.designsystem.theme.Records
import dev.samandar.walletapp.core.designsystem.theme.Settings
import dev.samandar.walletapp.core.designsystem.theme.Statistics
import dev.samandar.walletapp.core.designsystem.theme.budjets
import dev.samandar.walletapp.core.designsystem.theme.debts
import dev.samandar.walletapp.core.designsystem.theme.shoppingList
import dev.samandar.walletapp.core.designsystem.theme.splitBill
import dev.samandar.walletapp.core.common.Strings


data class NavItem(
    val icon: Int,
    val labelRes: Int,
    val color: Color,
    val route: String? = null,
    val isDialog: Boolean = false,
)

@Composable
fun DrawerBody(
    currentRoute: String?,
    onDrawerClose: () -> Unit,
    onNavigate: (String) -> Unit,
    accentColor: Color
) {
    val scrollState = rememberScrollState()
    var showCurrencyDialog by remember { mutableStateOf(false) }

    val menuGroups = remember {
        listOf(
            listOf(
                NavItem(
                    R.drawable.home_icon,
                    Strings.drawer_menu_title_home,
                    accentColor,
                    Screen.Home.route
                ),
                NavItem(
                    R.drawable.ic_account,
                    Strings.title_account,
                    accentColor,
                    Screen.Wallet.route
                ),
                NavItem(
                    R.drawable.ic_chart,
                    Strings.title_statistics,
                    accentColor,
                    Screen.CategoryStatisticsScreen.route
                )
            ),
            listOf(
                NavItem(R.drawable.ic_budget, Strings.title_budgets, accentColor, Screen.Budgets.route),
                NavItem(
                    R.drawable.ic_shoppinglist,
                    Strings.title_shopping_lists,
                    accentColor,
                    Screen.ShoppingLists.route
                ),
                NavItem(
                    R.drawable.ic_splitbill,
                    Strings.quick_split_bill,
                    accentColor,
                    Screen.SplitBillList.route
                ),
                NavItem(R.drawable.ic_debt, Strings.title_debts, accentColor, Screen.DebtsScreen.route),
            ),
            listOf(
                NavItem(
                    R.drawable.ic_setting,
                    Strings.title_settings,
                    accentColor,
                    Screen.SettingScreen.route
                )
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.onPrimaryContainer)
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        DrawerHeader(accentColor = accentColor)

        menuGroups.forEachIndexed { index, group ->
            Column(modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp)) {
                group.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val isLocked = item.labelRes == Strings.title_currency_rates // Locked logikasi

                    DrawerMenuItem(
                        item = item,
                        isSelected = isSelected,
                        isLocked = isLocked,
                        onClick = {
                            if (!isLocked) {
                                if (item.isDialog) {
                                    showCurrencyDialog = true
                                } else {
                                    item.route?.let { onNavigate(it) }
                                }
                                onDrawerClose()
                            }
                        }
                    )
                }
            }
            if (index < menuGroups.size - 1) {
                Divider(
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.1f)
                )
            }
        }
    }
}

@Composable
fun DrawerMenuItem(
    item: NavItem,
    isSelected: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,

) {
    val premiumTheme = LocalPremiumColors.current // Dark/Light holati uchun


    Surface(
        onClick = onClick,
        enabled = !isLocked,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) premiumTheme.onSurface.copy(0.04f) else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(item.color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ){
                Icon(
                    painter = painterResource(item.icon),
                    contentDescription = null,
                    tint = item.color,
                    modifier = Modifier
                        .size(20.dp)
                        .alpha(if (isLocked) 0.4f else 1f)
                )
            }

            Spacer(Modifier.width(16.dp))

            Text(
                text = stringResource(item.labelRes),
                style = MaterialTheme.walletTypography.body.copy(
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = if (isSelected) MaterialTheme.colorScheme.onTertiary
                else MaterialTheme.colorScheme.onTertiary.copy(if (isLocked) 0.3f else 0.8f),
                modifier = Modifier.weight(1f)
            )

            if (isLocked) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(Strings.coming_soon),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}
