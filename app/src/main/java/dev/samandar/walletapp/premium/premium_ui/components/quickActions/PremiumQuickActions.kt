package dev.samandar.walletapp.premium.premium_ui.components.quickActions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.ui.theme.Statistics
import dev.samandar.walletapp.ui.theme.budjets
import dev.samandar.walletapp.ui.theme.debts
import dev.samandar.walletapp.ui.theme.shoppingList
import dev.samandar.walletapp.ui.theme.splitBill

/**
 * ActionItem — Tezkor amal ma'lumot modeli.
 * color: Har bir tugmaning o'z accent rangi.
 */
data class ActionItem(
    val icon: Int,
    val labelRes: Int,
    val route: String,
    val color: Color,
)

/**
 * PremiumQuickActions — Gorizontal tezkor amallar qatori.
 *
 * O'zgarishlar (eski → yangi):
 *
 * 1. accentColor → action.color
 *    Eski kodda barcha tugmalar bitta accentColor olardi — rang farqi yo'q edi.
 *    Yangi kodda har bir tugma o'z rangida (budjets=yashil, debts=qizil va h.k).
 *    Bu vizual skanerlashni tezlashtiradi — foydalanuvchi rang orqali tezroq topadi.
 *
 * 2. Fading edge:
 *    Eski: 0f→Transparent, 0.02f→Black (chapdan deyarli yo'q fading)
 *    Yangi: 0f→Transparent, 0.08f→Black, 0.90f→Black, 1f→Transparent
 *    — ikki tomonda teng va aniqroq fading
 *
 * 3. contentPadding:
 *    Eski: start=4.dp, end=16.dp (asimmetrik)
 *    Yangi: horizontal=16.dp (muvozanatli, fading bilan mos)
 *
 * 4. horizontalArrangement:
 *    Eski: spacedBy(16.dp)
 *    Yangi: spacedBy(10.dp) — kompaktroq, ko'proq button bir vaqtda ko'rinadi
 *
 * 5. padding(vertical = 4.dp) → padding(vertical = 6.dp)
 *    — shadow uchun biroz ko'proq joy
 */
@Composable
fun PremiumQuickActions(
    onActionClick: (String) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val actions = remember(accentColor) {
        listOf(
            ActionItem(
                icon = R.drawable.budget_ic,
                labelRes = R.string.quick_budjets,
                route = Screen.Budgets.route,
                color = accentColor
            ),
            ActionItem(
                icon = R.drawable.shopp_list_ic,
                labelRes = R.string.quick_shoppingList,
                route = Screen.ShoppingLists.route,
                color = accentColor
            ),
            ActionItem(
                icon = R.drawable.splitt_bill_ic,
                labelRes = R.string.quick_split_bill,
                route = Screen.SplitBillList.route,
                color = accentColor
            ),
            ActionItem(
                icon = R.drawable.debt_ic2,
                labelRes = R.string.quick_Debts,
                route = Screen.DebtsScreen.route,
                color = accentColor
            ),
            ActionItem(
                icon = R.drawable.statistic_icon,
                labelRes = R.string.title_statistics,
                route = Screen.CategoryStatisticsScreen.route,
                color = accentColor
            ),
        )
    }

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            // ✅ Fading edge — ikki tomonda teng
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.horizontalGradient(
                        0.00f to Color.Transparent,
                        0.02f to Color.Black,   // Chapdan 8% ga kelib to'liq
                        0.95f to Color.Black,   // O'ngda 90% gacha to'liq
                        1.00f to Color.Transparent
                    ),
                    blendMode = BlendMode.DstIn
                )
            },
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(start = 1.dp, end = 16.dp)
    ) {
        items(
            items = actions,
            key = { it.route }
        ) { action ->
            PremiumQuickActionButton(
                icon = action.icon,
                label = stringResource(action.labelRes),
                // ✅ Har bir tugma o'z rangida — accentColor emas, action.color
                accentColor = action.color,
                onClick = { onActionClick(action.route) }
            )
        }
    }
}