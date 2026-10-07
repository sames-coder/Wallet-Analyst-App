package dev.samandar.walletapp.premium.premium_ui.dashboard.statTabRow

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallMade
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.utils.FilterKeys
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.home.totalBalanceCardPremium.ChartPoint
import dev.samandar.walletapp.wallet.presentation.ui.home.totalBalanceCardPremium.TotalBalanceUiStatePremium
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt
import android.graphics.Path as NativePath
import android.graphics.PathMeasure as NativePathMeasure

@Composable
fun StaggeredIn(
    index: Int,
    stepDelayMs: Long = 40L,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        // Long cascades in a LazyColumn make content feel delayed while scrolling.
        // Cap the stagger so the entrance remains subtle and never blocks reading.
        delay(index.coerceAtMost(5) * stepDelayMs)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                slideInVertically(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    initialOffsetY = { it / 8 }
                )
    ) {
        content()
    }
}




@Composable
fun animatedAmount(target: Double, durationMs: Int = 500): Double {
    val animated by animateFloatAsState(
        targetValue = target.toFloat(),
        animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
        label = "animated_amount"
    )
    return animated.toDouble()
}




@SuppressLint("UnusedContentLambdaTargetStateParameter")
@Composable
fun StatisticsTabContent(
    state: TotalBalanceUiStatePremium,
    accentColor: Color,
    isBalanceHidden: Boolean,
    onFilterChange: (String) -> Unit,
) {
    val currency = state.accountCards.firstOrNull()?.currencySymbol ?: "UZS"
    val cardBgColor = MaterialTheme.colorScheme.primaryContainer
    val daromadColor = Color(0xFF00C853)
    val chiqimColor = Color(0xFFFF3D00)

    val animatedIncome = animatedAmount(state.totalIncome)
    val animatedExpense = animatedAmount(state.totalExpense)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "tbc_chart_card") {
            StaggeredIn(index = 0) {
                AnimatedContent(
                    targetState = state.selectedFilter,
                    label = "chart_filter_transition",
                    transitionSpec = {
                        (fadeIn(tween(280)) + slideInHorizontally(tween(280)) { it / 6 }) togetherWith
                                (fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { -it / 6 })
                    }
                ) {
                    TbcLineChartCard(
                        chartPoints = state.chartPoints,
                        periodLabel = state.periodLabel,
                        selectedFilter = state.selectedFilter,
                        currency = currency,
                        accentColor = accentColor,
                        backgroundColor = cardBgColor,
                        onFilterSelected = onFilterChange,
                        isBalanceHidden = isBalanceHidden,
                        isChartHidden = isBalanceHidden
                    )
                }
            }
        }

        item(key = "tbc_income_expense_grid") {
            StaggeredIn(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TbcGridCard(
                        modifier = Modifier.weight(1f),
                        subtitle = stringResource(Strings.title_income),
                        amount = animatedIncome,
                        currency = currency,
                        icon = Icons.Rounded.CallReceived,
                        iconTint = daromadColor,
                        backgroundColor = daromadColor.copy(0.2f)
                    )

                    TbcGridCard(
                        modifier = Modifier.weight(1f),
                        subtitle = stringResource(Strings.title_expense),
                        amount = animatedExpense,
                        currency = currency,
                        icon = Icons.Rounded.CallMade,
                        iconTint = chiqimColor,
                        backgroundColor = chiqimColor.copy(0.2f)
                    )
                }
            }
        }
    }
}



@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TbcGridCard(
    modifier: Modifier = Modifier,
    subtitle: String,
    amount: Double,
    currency: String,
    icon: ImageVector,
    iconTint: Color,
    backgroundColor: Color,
) {
    Surface(
        modifier = modifier.height(145.dp),
        shape = RoundedCornerShape(36.dp),
        color = backgroundColor,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = formatMoney(amount, currency),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .basicMarquee(
                        iterations = Int.MAX_VALUE,
                        repeatDelayMillis = 1200,
                        initialDelayMillis = 800,
                        velocity = 30.dp
                    )
            )
        }
    }
}



private fun computeLabelIndices(size: Int, maxLabels: Int = 4): List<Int> {
    if (size <= 0) return emptyList()
    if (size <= maxLabels) return (0 until size).toList()
    val step = (size - 1).toFloat() / (maxLabels - 1)
    return (0 until maxLabels)
        .map { (it * step).roundToInt().coerceIn(0, size - 1) }
        .distinct()
}

@Composable
fun TbcLineChartCard(
    chartPoints: List<ChartPoint>,
    periodLabel: String,
    selectedFilter: String,
    currency: String,
    isBalanceHidden: Boolean,
    accentColor: Color,
    backgroundColor: Color,
    onFilterSelected: (String) -> Unit,
    isChartHidden: Boolean
) {
    var selectedIndex by remember(chartPoints) { mutableStateOf<Int?>(null) }

    val safeIndex = remember(chartPoints, selectedIndex) {
        if (chartPoints.isEmpty()) 0
        else (selectedIndex ?: chartPoints.lastIndex).coerceIn(0, chartPoints.lastIndex)
    }
    val activePoint = chartPoints.getOrNull(safeIndex)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = backgroundColor,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = periodLabel.ifEmpty { "Umumiy tahlil" },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiary
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf(
                            FilterKeys.WEEK to stringResource(Strings.filter_week),
                            FilterKeys.MONTH to stringResource(Strings.filter_month),
                            FilterKeys.YEAR to stringResource(Strings.filter_year)
                        ).forEach { (key, label) ->
                            val isSelected = selectedFilter == key
                            val segmentColor by animateColorAsState(
                                targetValue = if (isSelected) accentColor else Color.Transparent,
                                animationSpec = tween(220),
                                label = "segment_bg"
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(segmentColor)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        selectedIndex = null
                                        onFilterSelected(key)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            if (activePoint != null) {
                Column {
                    Text(
                        text = activePoint.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    if (isBalanceHidden) {
                        Text(
                            text = "••••••••",
                            style = TextStyle(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        )
                    }else{
                        AnimatedContent(
                            targetState = activePoint.value,
                            transitionSpec = {
                                (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 2 }) togetherWith
                                        (fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 2 })
                            },
                            label = "chart_val_anim"
                        ) { valNum ->
                            Text(
                                text = formatMoney(valNum, currency),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }

                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            PremiumLineChart(
                points = chartPoints,
                accentColor = accentColor,
                selectedIndex = safeIndex,
                currency = currency,
                onPointSelected = { index -> selectedIndex = index },
                isBalanceHidden = isBalanceHidden,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            )
        }
    }
}





@RequiresApi(Build.VERSION_CODES.Q)
@Composable
private fun PremiumLineChart(
    points: List<ChartPoint>,
    accentColor: Color,
    selectedIndex: Int,
    currency: String,
    onPointSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isBalanceHidden: Boolean
) {
    if (points.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Ma'lumot mavjud emas",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
        return
    }

    val context = LocalContext.current
    val density = LocalDensity.current

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    val triggerHaptic = remember {
        {
            if (vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(12)
                }
            }
        }
    }

    LaunchedEffect(selectedIndex) {
        triggerHaptic()
    }

    val drawProgress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        drawProgress.snapTo(0f)
        drawProgress.animateTo(
            1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    val dotScale = remember { Animatable(1f) }
    LaunchedEffect(selectedIndex) {
        dotScale.snapTo(1.35f)
        dotScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val maxVal = points.maxOf { it.value }.let { if (it == 0.0) 1.0 else it }
    val minVal = points.minOf { it.value }
    val range = (maxVal - minVal).let { if (it == 0.0) 1.0 else it }

    val activeIndex = selectedIndex.coerceIn(0, points.lastIndex)
    val gridLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.07f)
    val textLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)

    var activePointOffset by remember { mutableStateOf(Offset.Zero) }

    val labelIndices = remember(points) { computeLabelIndices(points.size) }

    val animatedTooltipX by animateFloatAsState(
        targetValue = activePointOffset.x,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tooltip_x"
    )
    val animatedTooltipY by animateFloatAsState(
        targetValue = activePointOffset.y,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tooltip_y"
    )

    Box(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                            val idx = (offset.x / stepX).roundToInt().coerceIn(0, points.lastIndex)
                            onPointSelected(idx)
                        }
                    }
                    .pointerInput(points) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                            val idx = (change.position.x / stepX).roundToInt()
                                .coerceIn(0, points.lastIndex)
                            onPointSelected(idx)
                        }
                    }
            ) {
                val width = size.width
                val height = size.height
                val stepX = width / (points.size - 1).coerceAtLeast(1)

                repeat(2) { i ->
                    val y = height * (i + 1) / 3f
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )
                }

                val coordinates = points.mapIndexed { index, point ->
                    val x = index * stepX
                    val normalized = ((point.value - minVal) / range).toFloat()
                    val y = height - (normalized * (height - 20.dp.toPx())) - 10.dp.toPx()
                    Offset(x, y)
                }

                if (coordinates.isNotEmpty() && activeIndex in coordinates.indices) {
                    activePointOffset = coordinates[activeIndex]
                }

                val linePath = Path().apply {
                    coordinates.forEachIndexed { index, offset ->
                        if (index == 0) {
                            moveTo(offset.x, offset.y)
                        } else {
                            val prev = coordinates[index - 1]
                            val midX = (prev.x + offset.x) / 2f
                            cubicTo(midX, prev.y, midX, offset.y, offset.x, offset.y)
                        }
                    }
                }

                val progress = drawProgress.value
                val visibleLinePath = if (progress >= 1f) {
                    linePath
                } else {
                    val androidPath = linePath.asAndroidPath()
                    val measure = NativePathMeasure(androidPath, false)
                    val trimmed = NativePath()
                    measure.getSegment(0f, measure.length * progress, trimmed, true)
                    trimmed.asComposePath()
                }

                val fillPath = Path().apply {
                    addPath(visibleLinePath)
                    val lastVisibleCoordinate =
                        coordinates[(coordinates.lastIndex * progress).roundToInt()
                            .coerceIn(0, coordinates.lastIndex)]
                    lineTo(lastVisibleCoordinate.x, height)
                    lineTo(coordinates.first().x, height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.22f * progress),
                            accentColor.copy(alpha = 0.0f)
                        )
                    )
                )

                drawPath(
                    path = visibleLinePath,
                    color = accentColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                if (coordinates.isNotEmpty() && activeIndex in coordinates.indices) {
                    val activeOffset = coordinates[activeIndex]

                    drawLine(
                        color = accentColor.copy(alpha = 0.3f),
                        start = Offset(activeOffset.x, 0f),
                        end = Offset(activeOffset.x, height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )

                    val scale = dotScale.value

                    drawCircle(
                        color = accentColor.copy(alpha = 0.2f),
                        radius = 8.dp.toPx() * scale,
                        center = activeOffset
                    )
                    drawCircle(
                        color = accentColor,
                        radius = 4.5.dp.toPx() * scale,
                        center = activeOffset
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx() * scale,
                        center = activeOffset
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Layout(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp),
                content = {
                    labelIndices.forEach { idx ->
                        Text(
                            text = points[idx].label,
                            fontSize = 9.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = if (idx == activeIndex) FontWeight.Bold else FontWeight.Medium,
                            color = if (idx == activeIndex) accentColor else textLabelColor
                        )
                    }
                }
            ) { measurables, constraints ->
                val placeables = measurables.map { it.measure(Constraints()) }
                val maxHeight = placeables.maxOfOrNull { it.height } ?: 0
                layout(constraints.maxWidth, maxHeight) {
                    placeables.forEachIndexed { i, placeable ->
                        val idx = labelIndices.getOrElse(i) { 0 }
                        val fraction =
                            if (points.size <= 1) 0f else idx / (points.size - 1).toFloat()
                        val centerX = (fraction * constraints.maxWidth).roundToInt()
                        val x = (centerX - placeable.width / 2)
                            .coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0))
                        placeable.placeRelative(x, 0)
                    }
                }
            }
        }
        if (activePointOffset != Offset.Zero && points.isNotEmpty()) {
            val activePoint = points[activeIndex]
            Layout(
                modifier = Modifier.matchParentSize(),
                content = {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        shadowElevation = 4.dp
                    ) {
                        if (isBalanceHidden){
                            Text(
                                text = "••••••••",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiary,

                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }else{
                            Text(
                                text = formatMoney(activePoint.value, currency),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiary,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            ) { measurables, constraints ->
                val placeable = measurables.first().measure(Constraints())
                val marginPx = with(density) { 10.dp.toPx() }
                val targetX = (animatedTooltipX - placeable.width / 2f)
                    .coerceIn(
                        0f,
                        (constraints.maxWidth - placeable.width).toFloat().coerceAtLeast(0f)
                    )
                val targetY = (animatedTooltipY - placeable.height - marginPx).coerceAtLeast(0f)
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.placeRelative(targetX.roundToInt(), targetY.roundToInt())
                }
            }
        }
    }
}

private fun formatMoney(amount: Double, currencySymbol: String): String {
    return String.format(Locale.getDefault(), "%,.0f %s", amount, currencySymbol)
}
