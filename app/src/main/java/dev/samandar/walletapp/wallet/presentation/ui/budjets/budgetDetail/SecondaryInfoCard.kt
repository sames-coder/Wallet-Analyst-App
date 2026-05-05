package dev.samandar.walletapp.wallet.presentation.ui.budjets.budgetDetail

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.wallet.domain.model.BudgetStatus
import dev.samandar.walletapp.wallet.presentation.ui.budjets.addBudget.toLocalizedString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun SecondaryInfoCard(status: BudgetStatus,accentColor: androidx.compose.ui.graphics.Color) {
    Surface(
        modifier = Modifier.fillMaxWidth()
            .drawBehind {
                val shadowBlur = 8.dp.toPx() // Soya kengligi
                val shadowOffset = 4.dp.toPx() // Pastga siljishi (Y-offset)
                val cornerRadius = 16.dp.toPx() // Surface burchagi bilan bir xil bo'lishi shart

                drawIntoCanvas { canvas ->
                    val paint = Paint().apply {
                        color = accentColor.copy(alpha = 0.08f) // Bir oz yorqinroq, chunki yarmi qirqiladi
                        asFrameworkPaint().maskFilter = android.graphics.BlurMaskFilter(
                            shadowBlur,
                            android.graphics.BlurMaskFilter.Blur.NORMAL
                        )
                    }

                    // 1. Surface shaklini (Path) yaratib olamiz
                    val outerPath = androidx.compose.ui.graphics.Path().apply {
                        addRoundRect(
                            androidx.compose.ui.geometry.RoundRect(
                                rect = androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius)
                            )
                        )
                    }

                    canvas.save()

                    // 2. MUHIM QISM: "Difference" operatsiyasi orqali Surface ichini soya chizishdan cheklaymiz
                    // Ya'ni: "Soya faqat ushbu shakldan tashqarida ko'rinsin"
                    canvas.clipPath(outerPath, androidx.compose.ui.graphics.ClipOp.Difference)

                    // 3. Soyani chizamiz
                    canvas.drawRoundRect(
                        left = -2.dp.toPx(), // Yonlarga biroz kengaytiramiz (ixtiyoriy)
                        top = shadowOffset,
                        right = size.width + 2.dp.toPx(),
                        bottom = size.height + shadowOffset,
                        radiusX = cornerRadius,
                        radiusY = cornerRadius,
                        paint = paint
                    )

                    canvas.restore()
                }
            }
            .border(
                width = 0.5.dp,
                color = accentColor.copy(0.25f),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f),
        tonalElevation = 2.dp
    ){
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BudgetInfoSection(status)
        }
    }
}

@Composable
private fun BudgetInfoSection(status: BudgetStatus) {
    val budget = status.budget
    val dateFormatter = remember { SimpleDateFormat("d-MMM, HH:mm", Locale.getDefault()) }

    DetailRowItem(
        label = stringResource(R.string.budget_detail_label_period),
        value = budget.period.toLocalizedString().uppercase(),
    )
    DetailRowItem(
        label = stringResource(R.string.budget_detail_label_start_date),
        value = dateFormatter.format(Date(budget.startDate)),
    )
    budget.endDate?.let { endDate ->
        DetailRowItem(
            label = stringResource(R.string.budget_detail_label_end_date),
            value = dateFormatter.format(Date(endDate)),
        )
    }
    DetailRowItem(
        label = stringResource(R.string.budget_detail_label_status),
        value = if (budget.isActive) stringResource(R.string.budget_detail_status_active) else stringResource(R.string.budget_detail_status_inactive),
    )
    DetailRowItem(
        label = stringResource(R.string.budget_detail_label_remaining_days),
        value = stringResource(R.string.budget_detail_days_unit, status.daysRemaining),
    )
}
