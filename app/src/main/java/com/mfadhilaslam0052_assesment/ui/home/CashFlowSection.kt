package com.mfadhilaslam0052_assesment.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mfadhilaslam0052_assesment.R
import com.mfadhilaslam0052_assesment.domain.model.TransactionType
import com.mfadhilaslam0052_assesment.ui.HomeUiState
import com.mfadhilaslam0052_assesment.ui.currentLocale
import com.mfadhilaslam0052_assesment.ui.formatCurrency
import com.mfadhilaslam0052_assesment.ui.localizedName
import com.mfadhilaslam0052_assesment.ui.theme.Coral
import com.mfadhilaslam0052_assesment.ui.theme.Mint
import kotlinx.coroutines.launch

// Fungsi ini menampilkan konten Dashboard Cash Flow (Paten / Non-Scrollable) dengan kartu bank dan grafik cashflow data asli.
@Composable
fun CashFlowContent(
    modifier: Modifier,
    uiState: HomeUiState,
    onToggleBalance: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OverviewSection(
            uiState = uiState,
            onToggleBalance = onToggleBalance,
        )
        MonthlyCashFlowChart(
            uiState = uiState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

// Fungsi ini menampilkan grafik Cash Flow data asli berbasis transaksi pengguna di database.
@Composable
private fun MonthlyCashFlowChart(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    val currency = uiState.preferences.currency

    val now = remember { System.currentTimeMillis() }
    val calendar = remember { java.util.Calendar.getInstance().apply { timeInMillis = now } }
    val currentMonth = calendar.get(java.util.Calendar.MONTH)
    val currentYear = calendar.get(java.util.Calendar.YEAR)

    val activeMonthTxs = remember(uiState.transactions) {
        val calTx = java.util.Calendar.getInstance()
        uiState.transactions.filter { tx ->
            calTx.timeInMillis = tx.transactionDate
            calTx.get(java.util.Calendar.MONTH) == currentMonth && calTx.get(java.util.Calendar.YEAR) == currentYear
        }.ifEmpty { uiState.transactions }
    }

    val realWeeklyData = remember(activeMonthTxs) {
        val calTx = java.util.Calendar.getInstance()
        var inc1 = 0f; var exp1 = 0f
        var inc2 = 0f; var exp2 = 0f
        var inc3 = 0f; var exp3 = 0f
        var inc4 = 0f; var exp4 = 0f

        for (tx in activeMonthTxs) {
            calTx.timeInMillis = tx.transactionDate
            val day = calTx.get(java.util.Calendar.DAY_OF_MONTH)
            val amt = tx.amount.toFloat()
            if (tx.type == TransactionType.INCOME) {
                when (day) {
                    in 1..7 -> inc1 += amt
                    in 8..14 -> inc2 += amt
                    in 15..21 -> inc3 += amt
                    else -> inc4 += amt
                }
            } else {
                when (day) {
                    in 1..7 -> exp1 += amt
                    in 8..14 -> exp2 += amt
                    in 15..21 -> exp3 += amt
                    else -> exp4 += amt
                }
            }
        }
        listOf(inc1 to exp1, inc2 to exp2, inc3 to exp3, inc4 to exp4)
    }

    val peakVal = remember(realWeeklyData) {
        val maxVal = realWeeklyData.flatMap { listOf(it.first, it.second) }.maxOrNull() ?: 1f
        if (maxVal <= 0f) 1f else maxVal
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Chart Title & Legend Header (Rata Tengah)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.cashflow_this_month),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Mint))
                        Text(stringResource(R.string.income), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Coral))
                        Text(stringResource(R.string.expense), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val padX = 20.dp.toPx()
                    val usableW = w - (padX * 2)
                    val usableH = h * 0.70f
                    val basePaddingY = 8.dp.toPx()

                    val incPoints = realWeeklyData.mapIndexed { idx, (incVal, _) ->
                        val x = padX + idx * (usableW / 3f)
                        val ratio = (incVal / peakVal).coerceIn(0f, 1f)
                        val y = h - (ratio * usableH + basePaddingY)
                        Offset(x, y)
                    }

                    val expPoints = realWeeklyData.mapIndexed { idx, (_, expVal) ->
                        val x = padX + idx * (usableW / 3f)
                        val ratio = (expVal / peakVal).coerceIn(0f, 1f)
                        val y = h - (ratio * usableH + basePaddingY)
                        Offset(x, y)
                    }

                    fun buildLinearPath(pts: List<Offset>): Path {
                        val path = Path()
                        if (pts.isEmpty()) return path
                        path.moveTo(pts[0].x, pts[0].y)
                        for (i in 1 until pts.size) {
                            path.lineTo(pts[i].x, pts[i].y)
                        }
                        return path
                    }

                    val incLinePath = buildLinearPath(incPoints)
                    val incFillPath = Path().apply {
                        addPath(incLinePath)
                        lineTo(incPoints.last().x, h)
                        lineTo(incPoints.first().x, h)
                        close()
                    }

                    drawPath(
                        path = incFillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Mint.copy(alpha = 0.20f), Color.Transparent),
                            startY = 0f,
                            endY = h,
                        ),
                    )

                    drawPath(
                        path = incLinePath,
                        color = Mint,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                    )

                    val expLinePath = buildLinearPath(expPoints)
                    val expFillPath = Path().apply {
                        addPath(expLinePath)
                        lineTo(expPoints.last().x, h)
                        lineTo(expPoints.first().x, h)
                        close()
                    }

                    drawPath(
                        path = expFillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Coral.copy(alpha = 0.18f), Color.Transparent),
                            startY = 0f,
                            endY = h,
                        ),
                    )

                    drawPath(
                        path = expLinePath,
                        color = Coral,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                    )

                    incPoints.forEach { pt ->
                        drawCircle(color = Mint, radius = 4.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                    }

                    expPoints.forEach { pt ->
                        drawCircle(color = Coral, radius = 4.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.expense_distribution),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )

                val expensesByCategory = activeMonthTxs
                    .filter { it.type == TransactionType.EXPENSE }
                    .groupBy { it.category }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }

                val totalExpense = uiState.expense.coerceAtLeast(1)

                if (expensesByCategory.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_expenses_this_month),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    expensesByCategory.entries.take(2).forEach { (cat, catAmount) ->
                        val ratio = (catAmount.toFloat() / totalExpense).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(cat.localizedName(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold)
                                Text(formatCurrency(catAmount, locale, currency), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(Coral),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class CardMotifType {
    WAVE_CONCENTRIC,
    EMERALD_CRYSTAL,
    CARBON_HEX,
}

private data class CardInfo(
    val titleRes: Int,
    val cardType: String,
    val cardNumber: String,
    val cardHolder: String,
    val expiry: String,
    val gradient: List<Color>,
    val lightGradient: List<Color>,
    val chipColor: Color,
    val motifType: CardMotifType,
    val textColor: Color,
    val getAmount: (HomeUiState) -> Long,
)

private val bankCards = listOf(
    CardInfo(
        titleRes = R.string.net_balance,
        cardType = "MY MONEY",
        cardNumber = "•••• •••• •••• 4052",
        cardHolder = "PRIMARY ACCOUNT",
        expiry = "12/28",
        gradient = listOf(Color(0xFFEAB308), Color(0xFFEAB308)),
        lightGradient = listOf(Color(0xFFEAB308), Color(0xFFEAB308)),
        chipColor = Color(0xFF94A3B8),
        motifType = CardMotifType.CARBON_HEX,
        textColor = Color(0xFF0F172A),
        getAmount = { it.balance },
    ),
)

// Fungsi ini merangkum saldo bersih utama dan metrik pemasukan/pengeluaran dalam 1 kartu bank bersih.
@Composable
private fun OverviewSection(
    uiState: HomeUiState,
    onToggleBalance: () -> Unit,
) {
    val primaryCard = remember { bankCards[0] }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BankCard(
            cardInfo = primaryCard,
            amount = primaryCard.getAmount(uiState),
            hidden = uiState.preferences.hideBalance,
            currency = uiState.preferences.currency,
            onToggleBalance = onToggleBalance,
            onNextCard = {},
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                title = stringResource(R.string.income),
                amount = uiState.income,
                icon = Icons.Rounded.ArrowDownward,
                accent = Mint,
                currency = uiState.preferences.currency,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = stringResource(R.string.expense),
                amount = uiState.expense,
                icon = Icons.Rounded.ArrowUpward,
                accent = Coral,
                currency = uiState.preferences.currency,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// Fungsi ini menampilkan kartu bank realistis dengan efek 3D Push / Touch Tilt saat disentuh, tumpu di tengah.
@Composable
private fun BankCard(
    cardInfo: CardInfo,
    amount: Long,
    hidden: Boolean,
    currency: String,
    onToggleBalance: () -> Unit,
    onNextCard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    var isPressed by remember { mutableStateOf(false) }

    val rotXAnim = remember { Animatable(0f) }
    val rotYAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(1f) }

    Card(
        modifier = modifier
            .height(175.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    val sizeW = size.width.toFloat()
                    val sizeH = size.height.toFloat()

                    val normX = ((down.position.x - sizeW / 2f) / (sizeW / 2f)).coerceIn(-1f, 1f)
                    val normY = ((down.position.y - sizeH / 2f) / (sizeH / 2f)).coerceIn(-1f, 1f)

                    val targetRotY = normX * 16f
                    val targetRotX = -normY * 16f

                    coroutineScope.launch {
                        rotXAnim.animateTo(targetRotX, spring(stiffness = Spring.StiffnessMediumLow))
                    }
                    coroutineScope.launch {
                        rotYAnim.animateTo(targetRotY, spring(stiffness = Spring.StiffnessMediumLow))
                    }
                    coroutineScope.launch {
                        scaleAnim.animateTo(0.96f, spring(stiffness = Spring.StiffnessMediumLow))
                    }

                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull()
                        if (change != null && change.pressed) {
                            val currentNormX = ((change.position.x - sizeW / 2f) / (sizeW / 2f)).coerceIn(-1f, 1f)
                            val currentNormY = ((change.position.y - sizeH / 2f) / (sizeH / 2f)).coerceIn(-1f, 1f)

                            coroutineScope.launch {
                                rotXAnim.snapTo(-currentNormY * 16f)
                            }
                            coroutineScope.launch {
                                rotYAnim.snapTo(currentNormX * 16f)
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    isPressed = false
                    coroutineScope.launch {
                        rotXAnim.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                    }
                    coroutineScope.launch {
                        rotYAnim.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                    }
                    coroutineScope.launch {
                        scaleAnim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                    }

                    onNextCard()
                }
            }
            .graphicsLayer {
                rotationX = rotXAnim.value
                rotationY = rotYAnim.value
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
                transformOrigin = TransformOrigin(0.5f, 0.5f)
                cameraDistance = 16f * density.density
            }
            .clip(RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPressed) 3.dp else (if (MaterialTheme.colorScheme.background.red < 0.5f) 6.dp else 10.dp)),
    ) {
        val isDark = MaterialTheme.colorScheme.background.red < 0.5f
        val activeGradient = if (isDark) cardInfo.gradient else cardInfo.lightGradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = activeGradient,
                        start = Offset.Zero,
                        end = Offset(800f, 800f),
                    ),
                )
                .padding(20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = cardInfo.cardType,
                        color = cardInfo.textColor.copy(alpha = 0.95f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                    )
                    ContactlessSymbol(tint = cardInfo.textColor)
                }

                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = stringResource(cardInfo.titleRes).uppercase(),
                        color = cardInfo.textColor.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (hidden) stringResource(R.string.balance_hidden)
                            else formatCurrency(amount, locale, currency),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = cardInfo.textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        IconButton(
                            onClick = onToggleBalance,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = if (hidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = cardInfo.textColor.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = cardInfo.cardHolder,
                        color = cardInfo.textColor.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = cardInfo.expiry,
                        color = cardInfo.textColor.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MetallicEmvChip(chipColor: Color) {
    Box(
        modifier = Modifier
            .size(height = 24.dp, width = 34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xFF64748B)),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val lineColor = Color.Black.copy(alpha = 0.5f)

            drawRoundRect(
                color = Color.Black.copy(alpha = 0.15f),
                topLeft = Offset(w * 0.18f, h * 0.22f),
                size = Size(w * 0.64f, h * 0.56f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
                style = Stroke(width = 1.5f),
            )

            drawLine(color = lineColor, start = Offset(w * 0.35f, 0f), end = Offset(w * 0.35f, h), strokeWidth = 1.5f)
            drawLine(color = lineColor, start = Offset(w * 0.65f, 0f), end = Offset(w * 0.65f, h), strokeWidth = 1.5f)
            drawLine(color = lineColor, start = Offset(0f, h * 0.5f), end = Offset(w, h * 0.5f), strokeWidth = 1.5f)
            drawLine(color = lineColor, start = Offset(w * 0.35f, h * 0.3f), end = Offset(w * 0.65f, h * 0.3f), strokeWidth = 1.2f)
            drawLine(color = lineColor, start = Offset(w * 0.35f, h * 0.7f), end = Offset(w * 0.65f, h * 0.7f), strokeWidth = 1.2f)
        }
    }
}

@Composable
private fun ContactlessSymbol(tint: Color = Color.White) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val stroke = 3.5f
        val color = tint.copy(alpha = 0.85f)
        val centerOffset = Offset(size.width * 0.2f, size.height * 0.5f)
        drawArc(
            color = color,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(centerOffset.x - 8f, centerOffset.y - 8f),
            size = Size(16f, 16f),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = color,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(centerOffset.x - 16f, centerOffset.y - 16f),
            size = Size(32f, 32f),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}

// Fungsi ini menampilkan kartu metrik Pemasukan dan Pengeluaran dengan tata letak Rata Tengah (Center Aligned) & adaptif Mode Terang / Gelap.
@Composable
private fun MetricCard(
    title: String,
    amount: Long,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    currency: String,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    val isIncome = accent == Mint
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    val bgGradient = if (isDark) {
        if (isIncome) listOf(Color(0xFF0D2421), Color(0xFF10332C), Color(0xFF144037))
        else listOf(Color(0xFF261219), Color(0xFF331620), Color(0xFF401A27))
    } else {
        if (isIncome) listOf(Color(0xFFF4FBF8), Color(0xFFE9F8F2), Color(0xFFDCF4EB))
        else listOf(Color(0xFFFFF6F7), Color(0xFFFFEEF0), Color(0xFFFFE4E7))
    }

    val glowColor = if (isDark) {
        if (isIncome) Color(0xFF6EE7B7).copy(alpha = 0.7f) else Color(0xFFFCA5A5).copy(alpha = 0.7f)
    } else {
        if (isIncome) Color(0xFF059669) else Color(0xFFE11D48)
    }

    val textAmountColor = if (isDark) Color.White else (if (isIncome) Color(0xFF064E3B) else Color(0xFF881337))
    val textTitleColor = if (isDark) Color.White.copy(alpha = 0.85f) else (if (isIncome) Color(0xFF047857) else Color(0xFF9F1239))

    Surface(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(22.dp)),
        color = Color.Transparent,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, glowColor.copy(alpha = 0.20f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = bgGradient,
                        start = Offset(0f, 0f),
                        end = Offset(400f, 400f),
                    )
                )
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.3f),
                        radius = w * 0.7f,
                    ),
                    radius = w * 0.7f,
                    center = Offset(w * 0.5f, h * 0.3f),
                )

                val wavePath = Path().apply {
                    moveTo(-w * 0.2f, h * 0.90f)
                    cubicTo(w * 0.3f, h * 0.65f, w * 0.7f, h * 1.15f, w * 1.2f, h * 0.85f)
                    lineTo(w * 1.2f, h * 1.4f)
                    lineTo(-w * 0.2f, h * 1.4f)
                    close()
                }
                drawPath(wavePath, glowColor.copy(alpha = 0.12f))
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = glowColor.copy(alpha = 0.22f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, glowColor.copy(alpha = 0.4f)),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = glowColor,
                            modifier = Modifier.padding(6.dp).size(16.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = textTitleColor,
                    )
                }

                Text(
                    text = formatCurrency(amount, locale, currency),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = textAmountColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
