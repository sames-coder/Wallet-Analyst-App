package dev.samandar.walletapp.premium.premium_ui.components.statisticCard


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.premium.premium_ui.components.PremiumGlassCard
import dev.samandar.walletapp.premium.premium_ui.components.cashFlow.PremiumCashFlowFilterMenu
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.premium.premium_ui.theme.PremiumGold
import dev.samandar.walletapp.ui.theme.expenseColor
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.categories.getTranslatedName
import dev.samandar.walletapp.wallet.presentation.ui.home.cardStatistics.PeriodSelectionMenu
import dev.samandar.walletapp.wallet.presentation.ui.home.cardStatistics.StatisticsViewModel
import dev.samandar.walletapp.wallet.presentation.utils.formatAmountWithCurrency
import dev.samandar.walletapp.wallet.presentation.viewmodel.chartViewmodel.CategoryData
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ExpenseStatisticCardPremiumCard(
    viewModel: StatisticsViewModel = hiltViewModel(),
    accentColor: Color,
    onMoreClick: () -> Unit = {}
) {
    val expenseData by viewModel.expenseStatistics.collectAsStateWithLifecycle()
    val totalAmount by viewModel.totalExpense.collectAsStateWithLifecycle()
    val selectedPeriodLabelResId by viewModel.selectedPeriodLabelResId.collectAsStateWithLifecycle()
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()

    val premiumTheme = LocalPremiumColors.current

    val infiniteTransition = rememberInfiniteTransition(label = "CashFlowMesh")
    val meshOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Reverse),
        label = "MeshOffset"
    )


    var showPeriodMenu by remember { mutableStateOf(false) }

    PremiumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        accentColor = accentColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .matchParentSize() // fillMaxSize o'rniga matchParentSize ishlatish xavfsizroq
                    .blur(50.dp)
            ) {
                // Fonni biroz qorong'ulashtirish (Nurni yaxshiroq ko'rsatish uchun)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            premiumTheme.surface.copy(alpha = 0.5f),
                            premiumTheme.background.copy(alpha = 0.8f)
                        )
                    )
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(
                            size.width * meshOffset,
                            size.height * (1 - meshOffset)
                        )
                    ),
                    radius = size.maxDimension * 0.7f
                )
            }
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1.2f)) {
                        Text(
                            text = stringResource(Strings.title_expense_statistics).uppercase(),
                            style = TextStyle(
                                letterSpacing = 1.5.sp,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                            )
                        )

                        // Period Selector (Sarlavha tagida va har doim mavjud)
                        Surface(
                            onClick = { showPeriodMenu = true },
                            shape = RoundedCornerShape(10.dp),
                            color = premiumTheme.onSurface.copy(0.03f),
                            border = BorderStroke(0.5.dp, accentColor.copy(alpha = 0.3f)),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(modifier = Modifier.size(5.dp).background(accentColor, CircleShape))
                                Text(
                                    text = stringResource(selectedPeriodLabelResId),
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(12.dp), MaterialTheme.colorScheme.onTertiary.copy(0.5f))
                            }
                        }
                    }

                    // More Button
                    Box(
                        modifier = Modifier
                            .background(premiumTheme.onSurface.copy(alpha = 0.03f), CircleShape)
                            .border(1.dp, accentColor.copy(alpha = 0.3f), CircleShape)
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable { onMoreClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(R.drawable.arrow_right_ic), null, tint = accentColor,
                            modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(24.dp))

                // --- 2. DYNAMIC CONTENT ---
                if (expenseData.isNotEmpty() && totalAmount > 0.0) {
                    Column {
                        // TOTAL SPENT (Endi aniq ko'rinadi)
                        Text(
                            text = stringResource(Strings.total_expense),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = formatAmountWithCurrency(totalAmount),
                            style = TextStyle(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                                letterSpacing = (-1).sp
                            )
                        )

                        Spacer(Modifier.height(24.dp))

                        val top4Data = remember(expenseData) { expenseData.take(4) }
                        val top4Sum = remember(top4Data) { top4Data.sumOf { it.amount } }

                        // SIDE-BY-SIDE DATA
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Box(modifier = Modifier.weight(1.1f), contentAlignment = Alignment.Center) {
                                PremiumDoughnutChart(
                                    data = top4Data, // Faqat 4 ta
                                    totalAmount = top4Sum, // <--- MUHIM: Jami summa emas, top 4 yig'indisi!
                                    modifier = Modifier.size(175.dp),
                                    selectedFilter = stringResource(selectedPeriodLabelResId),
                                    chartThickness = 28.dp
                                )
                            }

                            // RIGHT: List
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                top4Data.forEachIndexed { index, data ->
                                    ProCategoryProgressRow(data, totalAmount, index)
                                }
                            }
                        }
                    }
                } else {
                    EmptyStateView(modifier = Modifier.fillMaxWidth().height(200.dp), accentColor = accentColor)
                }
            }
        }

    }
    PremiumCashFlowFilterMenu(
        isExpanded = showPeriodMenu,
        onDismiss = { showPeriodMenu = false },
        selectedFilter = selectedPeriod.key,
        onFilterSelected = {  key -> viewModel.changePeriodByKey(key) },
        accentColor = accentColor
    )
}

@Composable
fun ProCategoryProgressRow(
    data: CategoryData,
    totalAmount: Double,
    index: Int
) {
    val percentage = (data.amount / totalAmount).toFloat()
    val animProgress = remember { Animatable(0f) }
    val itemAlpha = remember { Animatable(0f) }

    LaunchedEffect(data) {
        // Ketma-ket (cascade) paydo bo'lish effekti
        launch {
            delay(index * 100L)
            itemAlpha.animateTo(1f, tween(500))
        }
        launch {
            delay(index * 120L)
            animProgress.animateTo(percentage, spring(0.8f, Spring.StiffnessLow))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .graphicsLayer { alpha = itemAlpha.value } // Silliq paydo bo'lish
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Chap tomon: Kategoriya nomi + Kichik nuqta (Indicator)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(data.color, CircleShape)
                        // Kichik neon nuri
                        .blur(1.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = getTranslatedName(data.categoryName).toString(),
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                        letterSpacing = 0.5.sp
                    )
                )
            }

            // O'ng tomon: Foiz (Minimalistik)
            Text(
                text = "${(percentage * 100).toInt()}%",
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = data.color.copy(0.8f)
                )
            )
        }

        Spacer(Modifier.height(6.dp))

        // --- PREMIUM PROGRESS BAR (Glass & Liquid) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp) // Ixchamroq balandlik
                .background(Color.White.copy(0.03f), CircleShape) // Ultra-shaffof fon
                .border(0.5.dp, Color.White.copy(0.05f), CircleShape) // Shisha hoshiyasi
        ) {
            // Progress qismi
            Box(
                modifier = Modifier
                    .fillMaxWidth(animProgress.value)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                data.color.copy(0.7f),
                                data.color,
                                data.color.copy(0.9f)
                            )
                        )
                    )
            ) {
                // Ichki "Yaltiroq" nur (Reflection layer)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .padding(horizontal = 6.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(0.25f), Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                )
            }

            // Bar oxiridagi kichik "Glow" (Yorug'lik nuqtasi)
            if (animProgress.value > 0.02f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animProgress.value)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .blur(4.dp)
                            .background(data.color.copy(0.5f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumDoughnutChart(
    data: List<CategoryData>,
    totalAmount: Double,
    selectedFilter: String,
    modifier: Modifier = Modifier,
    // Chartni "semiz" qilish uchun thickness miqdori oshirildi
    chartThickness: Dp = 20.dp
) {
    val animatedProgress = remember { Animatable(0f) }
    val scaleAlpha = remember { Animatable(0.85f) }

    LaunchedEffect(data, selectedFilter) {
        launch {
            animatedProgress.snapTo(0f)
            animatedProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000, easing = EaseOutQuart)
            )
        }
        launch {
            scaleAlpha.snapTo(0.85f)
            scaleAlpha.animateTo(1f, spring(Spring.DampingRatioMediumBouncy))
        }
    }

    val filterDisplay = remember(selectedFilter) {
        selectedFilter.replaceFirstChar { it.uppercase() }
    }

    Box(
        modifier = modifier
            .size(300.dp) // --- KATTAROQ O'LCHAM ---
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scaleAlpha.value
                scaleY = scaleAlpha.value
                alpha = scaleAlpha.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) { // Padding kamaytirildi (kattaroq ko'rinishi uchun)
            val thicknessPx = chartThickness.toPx()
            val diameter = size.minDimension - thicknessPx
            val rectSize = Size(diameter, diameter)
            val topLeft = Offset(
                (size.width - rectSize.width) / 2,
                (size.height - rectSize.height) / 2
            )

            // 1. FONDAGI "TRACK" (Mayin fon halqasi)
            drawCircle(
                color = Color.White.copy(alpha = 0.04f),
                radius = rectSize.width / 2,
                style = Stroke(width = thicknessPx)
            )

            var startAngle = -90f

            data.forEach { item ->
                val sweepAngle = if (totalAmount > 0) {
                    (item.amount / totalAmount).toFloat() * 360f
                } else 0f

                if (sweepAngle > 0.1f) {
                    val animatedSweep = sweepAngle * animatedProgress.value

                    // 2. SOFT NEON AMBIENT (Tumanli yorug'lik effekti)
                    drawArc(
                        color = item.color.copy(alpha = 0.09f),
                        startAngle = startAngle,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = rectSize,
                        style = Stroke(width = thicknessPx * 1.2f, cap = StrokeCap.Round)
                    )

                    // 3. MAIN ARC (Asosiy rangli qatlam)
                    drawArc(
                        color = item.color,
                        startAngle = startAngle,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = rectSize,
                        style = Stroke(width = thicknessPx, cap = StrokeCap.Round)
                    )
                }
                startAngle += sweepAngle
            }
        }

        // --- MARKAZIY MATN (Minimalist & Premium) ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = filterDisplay.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp, // Premium trenddagi keng oraliq
                    fontSize = 11.sp
                ),
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f)
            )

            Spacer(Modifier.height(8.dp))

            // Markaziy ajratuvchi chiziq (Modern UI detal)
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.1f))
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(Strings.statistics).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun EmptyStateView(
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    // Pulsatsiya animatsiyasi (Yumshoq yonib-o'chish)
    val infiniteTransition = rememberInfiniteTransition(label = "EmptyGlow")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ), label = "scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp), // Dashboard kartasi ichiga mos tushishi uchun
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Orqa fondagi tumanli "Glow" (Neon nuri)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    // pivotX va pivotY xatosini oldini olish uchun scale = scale deb yozamiz
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        // Agar API 31+ bo'lsa, blur shu yerda ham ishlaydi
                    }
                    // Agar Modifier.blur hali ham qizil bo'lsa, importni tekshir
                    .blur(40.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            // Asosiy Ikonka (Premium uslubda)
            Icon(
                painter = painterResource(R.drawable.statistic_icon), // O'zingdagi mos ikonka
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier
                    .size(48.dp)
                    .padding(8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Matnli xabar
        Text(
            text = stringResource(Strings.empty_expenses),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            letterSpacing = 0.5.sp
        )
    }
}