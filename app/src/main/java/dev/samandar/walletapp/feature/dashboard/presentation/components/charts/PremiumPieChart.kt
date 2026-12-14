package dev.samandar.walletapp.feature.dashboard.presentation.components.charts

import android.graphics.Typeface
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper.getSafeIconId
import dev.samandar.walletapp.core.common.formatAmountWithCurrency
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.CategoryData


@Composable
fun PremiumPieChart(
    data: List<CategoryData>,
    totalAmount: Double,
    accentColor: Color,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 200.dp,
) {
    if (data.isEmpty() || totalAmount <= 0.0) return

    val slices = remember(data, accentColor) {
        data.sortedByDescending { it.amount }
            .mapIndexed { index, category ->
                PieCategorySlice(
                    category = category,
                    color = accentColor.pieSliceColor(
                        rank = index,
                        totalCount = data.size,
                    ),
                )
            }
    }

    var selectedSlice by remember { mutableStateOf<PieCategorySlice?>(null) }

    LaunchedEffect(data, accentColor) { selectedSlice = null }

    val processedEntries = slices.map { slice ->
        val percentage = (slice.category.amount / totalAmount) * 100
        val translatedName = getTranslatedName(slice.category.categoryName).toString()
        val label = if (percentage > 1.0) "$translatedName\n%.1f%%".format(percentage) else ""

        PieEntry(slice.category.amount.toFloat(), label).apply {
            this.data = slice
        }
    }

    val labelColor = MaterialTheme.colorScheme.onTertiary.copy(0.6f).toArgb()

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().height(chartHeight),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PieChart(ctx).apply {
                        description.isEnabled = false
                        isRotationEnabled = true
                        isDrawHoleEnabled = false
                        legend.isEnabled = false

                        // BIR MARTA BOSGANDA ISHLASHINI TA'MINLASH
                        setTouchEnabled(true)
                        setHighlightPerTapEnabled(true)

                        // Animatsiya vaqtini biroz kamaytiramiz (tezroq javob berishi uchun)
                        setExtraOffsets(50f, 0f, 50f, 0f)

                        setOnChartValueSelectedListener(
                            object : com.github.mikephil.charting.listener.OnChartValueSelectedListener {
                                override fun onValueSelected(
                                    e: com.github.mikephil.charting.data.Entry?,
                                    h: com.github.mikephil.charting.highlight.Highlight?,
                                ) {
                                    // Entry ichidagi ma'lumotni darhol olyapmiz
                                    selectedSlice = e?.data as? PieCategorySlice
                                }

                                override fun onNothingSelected() {
                                    selectedSlice = null
                                }
                            }
                        )

                        setEntryLabelColor(labelColor)
                        setEntryLabelTextSize(10f)
                        setEntryLabelTypeface(Typeface.DEFAULT_BOLD)

                        // Factory ichida faqat bir marta animatsiya beramiz
                        animateY(800, Easing.EaseOutQuart)
                    }
                },
                update = { chart ->
                    val ds = PieDataSet(processedEntries, "").apply {
                        colors = slices.map { it.color.toArgb() }
                        sliceSpace = 2f

                        // Kattalashish effekti (Selection Shift)
                        selectionShift = 15f // Bo'lak sezilarli chiqishi uchun

                        yValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
                        xValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
                        valueLinePart1Length = 0.7f
                        valueLinePart2Length = 0.6f
                        valueLineColor = labelColor
                        isUsingSliceColorAsValueLineColor = true
                        setDrawValues(false)
                    }
                    chart.legend.isEnabled = false
                    chart.setExtraOffsets(45f, 0f, 45f, 0f)

                    if (chart.tag != slices) {
                        chart.data = PieData(ds)
                        chart.highlightValues(null)
                        chart.tag = slices
                    }
                    chart.invalidate()
                }
            )

            Box(
                modifier = Modifier.fillMaxSize().padding(top = 4.dp, end = 10.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                this@Column.AnimatedVisibility(
                    visible = selectedSlice != null,
                    enter = fadeIn() + scaleIn(initialScale = 0.8f),
                    exit = fadeOut() + scaleOut(targetScale = 0.8f)
                ) {
                    selectedSlice?.let { slice ->
                        CompactSelectionCard(
                            category = slice.category,
                            categoryColor = slice.color,
                            total = totalAmount,
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun CompactSelectionCard(
    category: CategoryData,
    categoryColor: Color,
    total: Double,
) {
    val context = LocalContext.current
    val safeIconResId = remember(context, category.iconResId) {
        getSafeIconId(context, category.iconResId ?: R.drawable.default_category)
    }
    val percentage = (category.amount / total * 100)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
        tonalElevation = 6.dp,
        border = BorderStroke(1.dp, categoryColor.copy(alpha = 0.4f)),
        modifier = Modifier.wrapContentWidth()
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(categoryColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = safeIconResId),
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = getTranslatedName(category.categoryName).toString(),
                    style = MaterialTheme.walletTypography.label,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                )
                Text(
                    text = formatAmountWithCurrency(category.amount),
                    style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onTertiary
                )
            }
            Text(
                text = "%.0f%%".format(percentage),
                style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Black),
                color = categoryColor
            )
        }
    }
}

private data class PieCategorySlice(
    val category: CategoryData,
    val color: Color,
)

/**
 * Pie ichida hamma kategoriya bitta accent oilasidan bo'ladi.
 * Eng katta ulush sof accent, qolganlari esa tartib bo'yicha ochroq tus oladi.
 */
private fun Color.pieSliceColor(
    rank: Int,
    totalCount: Int,
): Color {
    if (rank == 0 || totalCount <= 1) return this

    val rankProgress = rank.toFloat() / (totalCount - 1).toFloat()
    val lightness = 0.12f + (rankProgress * 0.42f)
    return lerp(this, Color.White, lightness)
}
