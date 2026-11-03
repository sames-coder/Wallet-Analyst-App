package dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName


@Composable
fun InputFieldsSection(
    selectedCategory: Category?,
    onCategoryClick: () -> Unit,
    maxAmountInput: String,
    currencyCode: String,
    focusRequester: FocusRequester,
    onAmountChange: (String) -> Unit,
    accentColor: Color
) {
    val isCategorySelected = selectedCategory != null
    val categoryName = getTranslatedName(selectedCategory?.name ?: stringResource(R.string.category_label_placeholder))

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Surface(
            onClick = onCategoryClick,
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (isCategorySelected) Color(selectedCategory!!.colorArgb).copy(0.12f)
                            else accentColor.copy(0.10f),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(selectedCategory?.iconResId ?: R.drawable.ic_add),
                        contentDescription = null,
                        tint = if (isCategorySelected) Color(selectedCategory!!.colorArgb) else accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.category_label_title),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = categoryName.toString(),
                        style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                }

                Icon(
                    Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.input_label_max_amount),
                    style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = maxAmountInput,
                        onValueChange = { onAmountChange(BudgetAmountInput.sanitize(it)) },
                        modifier = Modifier.weight(1f).focusRequester(focusRequester),
                        textStyle = MaterialTheme.walletTypography.title.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        cursorBrush = SolidColor(accentColor),
                        visualTransformation = BudgetAmountVisualTransformation(),
                        decorationBox = { innerTextField ->
                            Box {
                                if (maxAmountInput.isEmpty()) {
                                    Text("0", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                                }
                                innerTextField()
                            }
                        }
                    )
                    Text(
                        text = currencyCode,
                        style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                }
            }
        }
    }
}
