import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.zIndex
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.TabItem

@Composable
fun PremiumTabRow(
    selectedTabIndex: Int,
    tabs: List<TabItem>,
    onTabSelected: (Int) -> Unit,
    accentColor: Color // Masalan, hamyon rangi yoki asosiy ko'k/yashil
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .height(48.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.onTertiary.copy(0.03f), // Juda nozik fon
    ) {
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Color.Transparent,
            contentColor = Color.White,
            divider = {},
            indicator = { tabPositions ->
                if (selectedTabIndex < tabPositions.size) {
                    Box(
                        Modifier
                            .tabIndicatorOffset(tabPositions[selectedTabIndex])
                            .fillMaxHeight()
                            .padding(4.dp)
                            .background(
                                color = accentColor.copy(0.15f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .zIndex(-1f)
                    )
                }
            }
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedTabIndex == index

                // Matn rangi animatsiyasi
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) accentColor else  MaterialTheme.colorScheme.onTertiary.copy(0.3f),
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "textColor"
                )

                Tab(
                    selected = isSelected,
                    onClick = { onTabSelected(index) },
                    interactionSource = remember { MutableInteractionSource() },
                    selectedContentColor = accentColor,
                    unselectedContentColor = MaterialTheme.colorScheme.onTertiary.copy(0.3f),
                    modifier = Modifier.clip(RoundedCornerShape(20.dp)),
                    text = {
                        Text(
                            text = stringResource(tab.titleResId),
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            ),
                            color = textColor
                        )
                    }
                )
            }
        }
    }
}