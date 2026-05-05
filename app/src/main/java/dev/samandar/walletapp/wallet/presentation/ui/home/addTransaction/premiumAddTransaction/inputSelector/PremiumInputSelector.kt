package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.inputSelector

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.domain.model.Category
import dev.samandar.walletapp.wallet.domain.model.account.Account
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.calculator.getFlagEmoji
import dev.samandar.walletapp.wallet.presentation.utils.AmountFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun PremiumInputSelector(
    label: String,
    title: String,
    subtitle: String? = null,
    icon: Any? = null, // Ikonka ixtiyoriy qilindi
    iconTint: Color = Color(0xFF7D848D),
    iconBackground: Color = Color(0xFFF7F8FA),
    isSelected: Boolean = false, // Border uchun holat
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.98f else 1f, label = "scale")

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .fillMaxWidth()
            .height(60.dp)
            .border(
                width = 0.5.dp,
                color = if (isSelected) accentColor else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .background(
                MaterialTheme.colorScheme.onTertiary.copy(0.03f),
                RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, // Effektni o'chiradi
                enabled = true,
                onClick = onClick
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) iconBackground else MaterialTheme.colorScheme.onTertiary.copy(
                                0.05f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when (icon) {
                        is Int -> Icon(
                            painter = painterResource(id = icon),
                            contentDescription = null,
                            tint = if (isSelected) iconTint else MaterialTheme.colorScheme.onTertiary.copy(
                                0.4f
                            ),
                            modifier = Modifier.size(18.dp)
                        )

                        is ImageVector -> Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) iconTint else MaterialTheme.colorScheme.onTertiary.copy(
                                0.4f
                            ),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. LABEL VA TITLE (Ichkariga olib kirildi)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isSelected) accentColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onTertiary.copy(
                            0.3f
                        )
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) MaterialTheme.colorScheme.onTertiary.copy(0.8f) else MaterialTheme.colorScheme.onTertiary.copy(
                            0.3f
                        )
                    )
                )
            }

            // 3. O'NG TOMONDAGI STRELKA
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiary.copy(0.2f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}


@Composable
fun PremiumAmountInput(
    amount: String,
    localCurrency: String,
    accentColor: Color,
    onAmountClick: () -> Unit,
    onCurrencyClick: () -> Unit,
) {
    val isEntered = amount != "0" && amount.isNotEmpty()

    // Ikkala maydonni bitta umumiy containerga olamiz (Border uchun)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp) // Balandlik ixchamlashtirildi
            .border(
                width = 0.5.dp,
                color = if (isEntered) accentColor else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .background(
                MaterialTheme.colorScheme.onTertiary.copy(0.03f),
                RoundedCornerShape(20.dp)
            ),
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                .clickable { onAmountClick() }
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxHeight()
            ) {
                Text(
                    text = "Amount *",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isEntered) accentColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onTertiary.copy(
                            0.3f
                        )
                    )
                )

                val amountDouble = amount.toDoubleOrNull() ?: 0.0
                Text(
                    text = if (!isEntered) "- 0" else AmountFormat(
                        amountDouble,
                        amount.contains(".")
                    ),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!isEntered) MaterialTheme.colorScheme.onTertiary.copy(0.3f) else MaterialTheme.colorScheme.onTertiary.copy(
                            0.8f
                        )
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight(0.6f) // To'liq emas, markazroqda turadi
                .align(Alignment.CenterVertically)
                .background(MaterialTheme.colorScheme.onTertiary.copy(0.3f))
        )
        Row(
            modifier = Modifier
                .width(105.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
                .clickable { onCurrencyClick() }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = getFlagEmoji(localCurrency),
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = localCurrency,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                )
            )

            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiary.copy(0.3f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransactionFormInputs(
    amount: String,
    localCurrency: String,
    selectedCategory: Category?,
    selectedAccount: Account?,
    selectedDate: LocalDateTime,
    note: String,
    accentColor: Color,
    onAmountClick: () -> Unit,
    onCurrencyClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onAccountClick: () -> Unit,
    onDateClick: () -> Unit,
    onNoteClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp) // Rasmda masofalar juda zich
    ) {
        // 1. AMOUNT INPUT (Sening eng oxirgi optimal varianting)
        PremiumAmountInput(
            amount = amount,
            localCurrency = localCurrency,
            accentColor = accentColor,
            onAmountClick = onAmountClick,
            onCurrencyClick = onCurrencyClick
        )

        // 3. CATEGORY SELECTOR (Ikonka bilan)
        PremiumInputSelector(
            label = stringResource(Strings.category),
            title = selectedCategory?.name ?: stringResource(Strings.dialog_label_select_category),
            icon = selectedCategory?.iconResId ?: R.drawable.default_category,
            isSelected = selectedCategory != null,
            accentColor = accentColor,
            iconTint = if (selectedCategory != null) accentColor else MaterialTheme.colorScheme.onTertiary.copy(
                0.4f
            ),
            iconBackground = if (selectedCategory != null) accentColor.copy(0.1f) else MaterialTheme.colorScheme.onTertiary.copy(0.05f),
            onClick = onCategoryClick
        )

        // 2. ACCOUNT SELECTOR (Ikonka bilan)
        PremiumInputSelector(
            label = stringResource(Strings.account),
            title = selectedAccount?.name ?: stringResource(Strings.dialog_label_select_account),
            icon = R.drawable.account_icon, // Sening resurslaringdan
            isSelected = selectedAccount != null,
            accentColor = accentColor,
            iconTint = if (selectedAccount != null) accentColor else MaterialTheme.colorScheme.onTertiary.copy(
                0.4f
            ),
            iconBackground = if (selectedAccount != null) accentColor.copy(0.1f) else MaterialTheme.colorScheme.onTertiary.copy(
                0.05f
            ),
            onClick = onAccountClick
        )



        // 4. DATE SELECTOR (Ikonkasiz - Rasmga 100% mos)
        val formattedDate = remember(selectedDate) {
            val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy, HH:mm")
            selectedDate.format(formatter)
        }

        PremiumInputSelector(
            label = stringResource(Strings.label_date),
            title = formattedDate,
            icon = null, // Ikonka olib tashlandi
            isSelected = true, // Sana doim bor
            accentColor = accentColor,
            onClick = onDateClick
        )

        // 5. DESCRIPTION / NOTE (Ikonkasiz - Rasmga 100% mos)
        PremiumInputSelector(
            label = stringResource(Strings.label_description),
            title = if (note.isEmpty()) stringResource(Strings.label_comment) else note,
            icon = null, // Ikonka olib tashlandi
            isSelected = note.isNotEmpty(),
            accentColor = accentColor,
            onClick = onNoteClick
        )
    }
}