package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.database.TradeEntity
import java.text.SimpleDateFormat
import java.util.*

// Elegant Dark Theme Palette (matching Tailwind specs)
val CarbonBlack = Color(0xFF1A1C1E)        // bg-[#1A1C1E]
val SlateBackground = Color(0xFF1A1C1E)    // main background
val CardGray = Color(0xFF2E3033)           // bg-[#2E3033]
val ChartGreen = Color(0xFFB4F1BE)         // text-[#B4F1BE]
val ChartRed = Color(0xFFFFB4AB)           // text-[#FFB4AB]
val NeonBlue = Color(0xFFD1E4FF)           // text-[#D1E4FF]
val AccentOrange = Color(0xFFD1E4FF)       // interactives / icons
val SoftText = Color(0xFFC4C6D0)           // text-[#C4C6D0]
val DividerGray = Color(0xFF44474E)        // border-[#44474E]
val GreenBadgeBg = Color(0xFF224E31)       // Green badge background
val RedBadgeBg = Color(0xFF8C1D18)         // Red badge background
val SubCardBackground = Color(0xFF212327)  // bg-[#212327] for metrics and lists

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeDashboard(
    viewModel: TradeViewModel,
    modifier: Modifier = Modifier
) {
    val trades by viewModel.tradesState.collectAsStateWithLifecycle()
    val aiInsights by viewModel.aiInsights.collectAsStateWithLifecycle()
    val isGeneratingInsights by viewModel.isGeneratingInsights.collectAsStateWithLifecycle()

    var showLogForm by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.testTag("main_scaffold"),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "App Icon",
                            tint = ChartGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TRADING JOURNAL",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CarbonBlack,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(
                        onClick = { viewModel.getAiInsights() },
                        modifier = Modifier.testTag("sync_ai_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Trigger AI Coach",
                            tint = if (isGeneratingInsights) SoftText else AccentOrange
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showLogForm = true },
                containerColor = ChartGreen,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("add_trade_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Log Trade")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "NEW TRADE",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        },
        containerColor = CarbonBlack
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Metrics Header Card
            MetricsBannerCard(trades = trades)

            // Tabs Layout
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CarbonBlack,
                contentColor = NeonBlue,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = NeonBlue,
                        height = 3.dp
                    )
                },
                divider = { HorizontalDivider(color = DividerGray) }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selectedTab == 0) NeonBlue else SoftText
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "PERFORMANCE",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (selectedTab == 0) Color.White else SoftText
                            )
                        }
                    },
                    modifier = Modifier.testTag("tab_performance")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.List,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selectedTab == 1) NeonBlue else SoftText
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "LEDGER",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (selectedTab == 1) Color.White else SoftText
                            )
                        }
                    },
                    modifier = Modifier.testTag("tab_ledger")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selectedTab == 2) NeonBlue else SoftText
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "AI COACH",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (selectedTab == 2) Color.White else SoftText
                            )
                        }
                    },
                    modifier = Modifier.testTag("tab_ai_coach")
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SlateBackground)
            ) {
                when (selectedTab) {
                    0 -> PerformanceTab(trades = trades)
                    1 -> LedgerTab(
                        trades = trades,
                        onDeleteTrade = { trade -> viewModel.deleteTrade(trade) }
                    )
                    2 -> AiCoachTab(
                        insights = aiInsights,
                        isGenerating = isGeneratingInsights,
                        onGenerate = { viewModel.getAiInsights() }
                    )
                }
            }
        }

        if (showLogForm) {
            LogTradeDialog(
                onDismiss = { showLogForm = false },
                onSave = { symbol, side, status, entry, exit, qty, comm, sl, tp, setup, emotion, notes ->
                    viewModel.logTrade(
                        symbol = symbol,
                        side = side,
                        status = status,
                        entryPrice = entry,
                        exitPrice = exit,
                        quantity = qty,
                        commissions = comm,
                        stopLoss = sl,
                        takeProfit = tp,
                        setup = setup,
                        emotion = emotion,
                        notes = notes
                    )
                    showLogForm = false
                }
            )
        }
    }
}

@Composable
fun MetricsBannerCard(trades: List<TradeEntity>) {
    val closedTrades = trades.filter { it.status == "Closed" }
    val totalTrades = trades.size
    val totalPnL = closedTrades.sumOf { it.pnl }
    val winningTrades = closedTrades.filter { it.pnl > 0 }
    val winRate = if (closedTrades.isNotEmpty()) {
        (winningTrades.size.toDouble() / closedTrades.size.toDouble()) * 100
    } else {
        0.0
    }

    val totalWins = winningTrades.sumOf { it.pnl }
    val totalLosses = Math.abs(closedTrades.filter { it.pnl < 0 }.sumOf { it.pnl })
    val profitFactor = if (totalLosses > 0) totalWins / totalLosses else if (totalWins > 0) Double.POSITIVE_INFINITY else 1.0

    // Compute dynamic percentage based on a benchmark entry account size of $10,000
    val initialBalance = 10000.00
    val percentChange = (totalPnL / initialBalance) * 100.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardGray),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PORTFOLIO NET P&L",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            ),
                            color = SoftText
                        )
                        
                        val badgeText = if (percentChange >= 0) "+${String.format(Locale.US, "%.1f", percentChange)}%" else "${String.format(Locale.US, "%.1f", percentChange)}%"
                        val badgeTextColor = if (percentChange >= 0) ChartGreen else ChartRed
                        val badgeBgColor = if (percentChange >= 0) GreenBadgeBg else RedBadgeBg
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(badgeBgColor)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = badgeTextColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrency(totalPnL),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = if (totalPnL >= 0) ChartGreen else ChartRed,
                        modifier = Modifier.testTag("net_pnl_text")
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = DividerGray,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = if (winRate >= 50.0) ChartGreen else AccentOrange,
                                startAngle = -90f,
                                sweepAngle = (winRate * 3.6).toFloat(),
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "${winRate.toInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "WIN RATE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                        color = SoftText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = DividerGray)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricMiniItem(
                    label = "PROFIT FACTOR",
                    value = if (profitFactor.isInfinite()) "∞" else String.format(Locale.US, "%.2f", profitFactor),
                    valueColor = if (profitFactor >= 1.5) ChartGreen else if (profitFactor >= 1.0) Color.White else ChartRed
                )
                MetricMiniItem(
                    label = "TOTAL TRADES",
                    value = totalTrades.toString(),
                    valueColor = Color.White
                )
                MetricMiniItem(
                    label = "ACTIVE OPEN",
                    value = trades.filter { it.status == "Open" }.size.toString(),
                    valueColor = NeonBlue
                )
            }
        }
    }
}

@Composable
fun MetricMiniItem(label: String, value: String, valueColor: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
            color = SoftText
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            ),
            color = valueColor
        )
    }
}

@Composable
fun PerformanceTab(trades: List<TradeEntity>) {
    val closedTrades = trades.filter { it.status == "Closed" }.sortedBy { it.entryDate }

    if (closedTrades.isEmpty()) {
        EmptyStateView(
            icon = Icons.Filled.Info,
            title = "No closed trades recorded",
            subtitle = "Once you complete and close trades, dynamic performance metrics, equity growth curves, setup metrics, and emotional leak correlation insights will automatically populate here."
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Equity Growth Curve
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "CUMULATIVE P&L GROWTH CURVE ($)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = SoftText
                )
                Spacer(modifier = Modifier.height(16.dp))
                AnimatedCumulativePnLChart(closedTrades = closedTrades)
            }
        }

        // Setup performance analysis
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "SETUP STRATEGY PERFORMANCE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = SoftText
                )
                Spacer(modifier = Modifier.height(10.dp))

                val setupGroups = closedTrades.groupBy { it.setup }
                setupGroups.forEach { (setup, list) ->
                    val avgPnL = list.sumOf { it.pnl } / list.size
                    val setupWins = list.filter { it.pnl > 0 }.size
                    val setupWinRate = (setupWins.toDouble() / list.size) * 100

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = setup,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "${list.size} Trades | ${setupWinRate.toInt()}% Win Rate",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftText
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrency(list.sumOf { it.pnl }),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = if (list.sumOf { it.pnl } >= 0) ChartGreen else ChartRed
                            )
                            Text(
                                text = "Avg: " + formatCurrency(avgPnL),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = SoftText
                            )
                        }
                    }
                    HorizontalDivider(color = DividerGray)
                }
            }
        }

        // Psychological leak identification
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "EMOTION & PERFORMANCE COHESION LINK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = SoftText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tracks trading outcome based on emotional state during logging.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = SoftText
                )
                Spacer(modifier = Modifier.height(12.dp))

                val emotionalGroups = closedTrades.groupBy { it.emotion }
                emotionalGroups.forEach { (emotion, list) ->
                    val totalEmotionPnL = list.sumOf { it.pnl }
                    val avgEmotionPnL = totalEmotionPnL / list.size

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (emotion) {
                                            "FOMO", "FOMO (Entry)", "FOMO (Exit)" -> ChartRed
                                            "Greedy" -> AccentOrange
                                            "Fearful (Anxious)", "Anxious", "Impatient" -> Color.Yellow
                                            "Disciplined", "Calm & Patient" -> ChartGreen
                                            else -> SoftText
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = emotion,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val count = list.size
                            Text(
                                text = "$count ${if (count == 1) "trade" else "trades"} (Avg ${formatCurrency(avgEmotionPnL)})",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                color = if (totalEmotionPnL >= 0) ChartGreen else ChartRed
                            )
                        }
                    }
                    HorizontalDivider(color = DividerGray)
                }
            }
        }

        // Win Loss Calendar List
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 56.dp),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "CHRONOLOGICAL P&L OUTCOMES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = SoftText
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(closedTrades.takeLast(14)) { trade ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (trade.pnl >= 0) ChartGreen.copy(alpha = 0.2f) else ChartRed.copy(alpha = 0.2f))
                                    .border(
                                        width = 1.dp,
                                        color = if (trade.pnl >= 0) ChartGreen else ChartRed,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (trade.pnl >= 0) "W" else "L",
                                    fontWeight = FontWeight.Bold,
                                    color = if (trade.pnl >= 0) ChartGreen else ChartRed,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = trade.symbol,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                color = SoftText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedCumulativePnLChart(closedTrades: List<TradeEntity>) {
    val points = remember(closedTrades) {
        val list = mutableListOf<Double>()
        var currentSum = 0.0
        list.add(0.0)
        closedTrades.forEach {
            currentSum += it.pnl
            list.add(currentSum)
        }
        list
    }

    val maxPnl = points.maxOrNull() ?: 1.0
    val minPnl = points.minOrNull() ?: 0.0
    val pnlRange = (maxPnl - minPnl).let { if (it == 0.0) 100.0 else it }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val width = size.width
        val height = size.height
        val paddingLeft = 10f
        val paddingRight = 10f
        val paddingTop = 20f
        val paddingBottom = 20f

        val usableWidth = width - (paddingLeft + paddingRight)
        val usableHeight = height - (paddingTop + paddingBottom)

        if (points.size > 1) {
            val stepX = usableWidth / (points.size - 1)
            val path = Path()
            val fillPath = Path()

            val startX = paddingLeft
            val startY = height - paddingBottom - (((points[0] - minPnl) / pnlRange) * usableHeight).toFloat()
            path.moveTo(startX, startY)
            fillPath.moveTo(startX, height - paddingBottom)
            fillPath.lineTo(startX, startY)

            for (i in 1 until points.size) {
                val pX = paddingLeft + i * stepX
                val pY = height - paddingBottom - (((points[i] - minPnl) / pnlRange) * usableHeight).toFloat()
                path.lineTo(pX, pY)
                fillPath.lineTo(pX, pY)
            }

            fillPath.lineTo(paddingLeft + (points.size - 1) * stepX, height - paddingBottom)
            fillPath.close()

            val fillBrush = Brush.verticalGradient(
                colors = listOf(
                    (if (points.last() >= 0.0) ChartGreen else ChartRed).copy(alpha = 0.35f),
                    Color.Transparent
                )
            )
            drawPath(path = fillPath, brush = fillBrush)

            drawPath(
                path = path,
                color = if (points.last() >= 0.0) ChartGreen else ChartRed,
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )

            for (i in points.indices) {
                val nodeX = paddingLeft + i * stepX
                val nodeY = height - paddingBottom - (((points[i] - minPnl) / pnlRange) * usableHeight).toFloat()
                drawCircle(
                    color = Color.White,
                    radius = 6f,
                    center = Offset(nodeX, nodeY)
                )
                drawCircle(
                    color = if (points[i] >= 0.0) ChartGreen else ChartRed,
                    radius = 4f,
                    center = Offset(nodeX, nodeY)
                )
            }
        }

        if (minPnl < 0.0 && maxPnl > 0.0) {
            val zeroY = height - paddingBottom - (((0.0 - minPnl) / pnlRange) * usableHeight).toFloat()
            drawLine(
                color = DividerGray,
                start = Offset(paddingLeft, zeroY),
                end = Offset(width - paddingRight, zeroY),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun LedgerTab(
    trades: List<TradeEntity>,
    onDeleteTrade: (TradeEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("ALL") }

    val filteredTrades = trades.filter { trade ->
        val matchesQuery = trade.symbol.contains(searchQuery, ignoreCase = true) ||
                trade.setup.contains(searchQuery, ignoreCase = true) ||
                trade.notes.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (filterType) {
            "OPEN" -> trade.status == "Open"
            "CLOSED" -> trade.status == "Closed"
            "BUY" -> trade.side == "Long"
            "SELL" -> trade.side == "Short"
            else -> true
        }

        matchesQuery && matchesFilter
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CarbonBlack)
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Symbol, Setup, Notes...", color = SoftText) },
                leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = SoftText) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = ChartGreen,
                    unfocusedBorderColor = DividerGray,
                    focusedContainerColor = SlateBackground,
                    unfocusedContainerColor = SlateBackground
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ledger_search_field")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("ALL", "OPEN", "CLOSED", "BUY", "SELL").forEach { label ->
                    val isSelected = filterType == label
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) ChartGreen else SlateBackground)
                            .clickable { filterType = label }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) Color.Black else SoftText,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        if (filteredTrades.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.Info,
                title = "No matching trades found",
                subtitle = "Try altering your key search string or selecting another ledger status tab filter."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("ledger_trade_list")
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(filteredTrades, key = { it.id }) { trade ->
                    TradeCard(trade = trade, onDelete = { onDeleteTrade(trade) })
                }
            }
        }
    }
}

@Composable
fun TradeCard(trade: TradeEntity, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp))
            .testTag("trade_card_${trade.id}"),
        colors = CardDefaults.cardColors(containerColor = CardGray),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = trade.symbol,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (trade.side == "Long") NeonBlue.copy(alpha = 0.2f) else AccentOrange.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = trade.side,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = if (trade.side == "Long") NeonBlue else AccentOrange
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Opened " + SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(trade.entryDate)),
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftText
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (trade.status == "Open") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonBlue.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "ACTIVE OPEN",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                color = NeonBlue
                            )
                        }
                    } else {
                        Text(
                            text = formatCurrency(trade.pnl),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = if (trade.pnl >= 0) ChartGreen else ChartRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .border(width = 0.8.dp, color = DividerGray, shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "🎯 Setup: ${trade.setup}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .border(width = 0.8.dp, color = DividerGray, shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "🧠 Emotion: ${trade.emotion}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = SoftText
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = DividerGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            LabelValueRow(label = "Entry Price:", value = formatPrice(trade.entryPrice))
                            LabelValueRow(label = "Exit Price:", value = trade.exitPrice?.let { formatPrice(it) } ?: "N/A")
                            LabelValueRow(label = "Quantity:", value = trade.quantity.toString())
                            LabelValueRow(label = "Fees & Comm:", value = formatCurrency(-trade.commissions))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            LabelValueRow(label = "Stop Loss:", value = trade.stopLoss?.let { formatPrice(it) } ?: "None")
                            LabelValueRow(label = "Take Profit:", value = trade.takeProfit?.let { formatPrice(it) } ?: "None")
                            LabelValueRow(label = "Planned R:R:", value = String.format(Locale.US, "%.2f", trade.targetRiskReward))
                            LabelValueRow(label = "Actual R-Mult:", value = String.format(Locale.US, "%.2f", trade.actualRMultiple))
                        }
                    }

                    if (trade.notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateBackground, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "TRADING THESIS / NOTES:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SoftText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = trade.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_trade_${trade.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete Log",
                                tint = ChartRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LabelValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = SoftText)
        Text(text = value, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

@Composable
fun AiCoachTab(
    insights: String,
    isGenerating: Boolean,
    onGenerate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Mindset Coach",
                    tint = AccentOrange,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "AI BEHAVIORAL RISK MINDSET AUDIT",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Uses Gemini to audit emotional leak points, identify setup synergies, and prescribe psychological exercises.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onGenerate,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_insights_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            "RUN QUANT PERFORMANCE AUDIT",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = Color.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (insights.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 60.dp),
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "COGNITIVE PERFORMANCE FEEDBACK",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                            color = AccentOrange
                        )
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "AI Powered",
                            tint = AccentOrange,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = insights,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = Color.LightGray
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "🧠 Professional Psychological Hacks",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PsychologyTipItem(
                        title = "Eliminate FOMO with Execution Checklists:",
                        body = "Never enter a trade unless all 4 criteria of your playbook are met in writing first."
                    )
                    PsychologyTipItem(
                        title = "The 2-R Loss Threshold Shield:",
                        body = "If you realize more than 2 full R-multiple unit losses in a single day, lock your execution terminal entirely for 12 hours."
                    )
                    PsychologyTipItem(
                        title = "Cognitive Breathing Buffer:",
                        body = "Take 3 physiological sighs (double inhale, long exhale) before checking chart ticks immediately post-exit."
                    )
                }
            }
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun PsychologyTipItem(title: String, body: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(text = title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentOrange)
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = SoftText)
    }
}

@Composable
fun EmptyStateView(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DividerGray,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = SoftText,
            textAlign = TextAlign.Center
        )
    }
}

// Log dialog with form fields to prevent jumping layouts
@Composable
fun LogTradeDialog(
    onDismiss: () -> Unit,
    onSave: (
        symbol: String,
        side: String,
        status: String,
        entryPrice: Double,
        exitPrice: Double?,
        quantity: Double,
        commissions: Double,
        stopLoss: Double?,
        takeProfit: Double?,
        setup: String,
        emotion: String,
        notes: String
    ) -> Unit
) {
    var symbol by remember { mutableStateOf("") }
    var side by remember { mutableStateOf("Long") }
    var status by remember { mutableStateOf("Closed") }
    var entryPrice by remember { mutableStateOf("") }
    var exitPrice by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var commissions by remember { mutableStateOf("") }
    var stopLoss by remember { mutableStateOf("") }
    var takeProfit by remember { mutableStateOf("") }
    var setup by remember { mutableStateOf("Support Bounce") }
    var emotion by remember { mutableStateOf("Disciplined") }
    var notes by remember { mutableStateOf("") }

    var errors by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardGray,
        confirmButton = {
            Button(
                onClick = {
                    if (symbol.isEmpty()) {
                        errors = "Ticker Symbol cannot be empty."
                        return@Button
                    }
                    val ep = entryPrice.toDoubleOrNull()
                    if (ep == null || ep <= 0) {
                        errors = "Valid positive Entry Price is required."
                        return@Button
                    }
                    val qty = quantity.toDoubleOrNull()
                    if (qty == null || qty <= 0) {
                        errors = "Valid positive Position Quantity is required."
                        return@Button
                    }
                    val comm = commissions.toDoubleOrNull() ?: 0.0

                    var xp: Double? = null
                    if (status == "Closed") {
                        val parsedXp = exitPrice.toDoubleOrNull()
                        if (parsedXp == null || parsedXp <= 0) {
                            errors = "Exit Price is required for Closed trades."
                            return@Button
                        }
                        xp = parsedXp
                    }

                    val sl = stopLoss.toDoubleOrNull()
                    val tp = takeProfit.toDoubleOrNull()

                    onSave(
                        symbol, side, status, ep, xp, qty, comm, sl, tp, setup, emotion, notes
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChartGreen),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("dialog_save_button")
            ) {
                Text("SAVE TRANSACTION", fontWeight = FontWeight.Bold, color = Color.Black, fontFamily = FontFamily.Monospace)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = SoftText, fontFamily = FontFamily.Monospace)
            }
        },
        title = {
            Text(
                "LOG TRANSACTION LOG",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                color = Color.White
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errors != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ChartRed.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .border(width = 1.dp, color = ChartRed, shape = RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    ) {
                        Text(text = errors!!, style = MaterialTheme.typography.bodySmall, color = ChartRed)
                    }
                }

                OutlinedTextField(
                    value = symbol,
                    onValueChange = { symbol = it },
                    label = { Text("Ticker Symbol (e.g. BTCUSD, AAPL)") },
                    singleLine = true,
                    colors = dialogTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("add_trade_symbol_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Long", "Short").forEach { option ->
                        val isSel = side == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSel) {
                                        if (option == "Long") NeonBlue else AccentOrange
                                    } else DividerGray
                                )
                                .clickable { side = option }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.Black else SoftText,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Closed", "Open").forEach { option ->
                        val isSel = status == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) ChartGreen else DividerGray)
                                .clickable { status = option }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.Black else SoftText,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = entryPrice,
                        onValueChange = { entryPrice = it },
                        label = { Text("Entry Price ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = dialogTextFieldColors(),
                        modifier = Modifier.weight(1f).testTag("add_trade_entry_price_input")
                    )
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = dialogTextFieldColors(),
                        modifier = Modifier.weight(1f).testTag("add_trade_qty_input")
                    )
                }

                if (status == "Closed") {
                    OutlinedTextField(
                        value = exitPrice,
                        onValueChange = { exitPrice = it },
                        label = { Text("Exit Price ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = dialogTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("add_trade_exit_price_input")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stopLoss,
                        onValueChange = { stopLoss = it },
                        label = { Text("Stop Loss ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = dialogTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = takeProfit,
                        onValueChange = { takeProfit = it },
                        label = { Text("Take Profit ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = dialogTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = commissions,
                    onValueChange = { commissions = it },
                    label = { Text("Commissions & Broker Fees ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = dialogTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("🎯 Select Playbook Setup Strategist:", style = MaterialTheme.typography.labelSmall, color = SoftText)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("Support Bounce", "Bull Flag", "Resistance Breakout", "EMA Crossover", "Mean Reversion", "Impulse Chase").forEach { setupOption ->
                        val isSel = setup == setupOption
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSel) ChartGreen else DividerGray)
                                .clickable { setup = setupOption }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = setupOption, style = MaterialTheme.typography.labelSmall, color = if (isSel) Color.Black else SoftText)
                        }
                    }
                }

                Text("🧠 Select Logging Psych Emotion State:", style = MaterialTheme.typography.labelSmall, color = SoftText)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("Disciplined", "FOMO", "Greedy", "Anxious", "Impatient", "Calm & Patient").forEach { emotionOption ->
                        val isSel = emotion == emotionOption
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSel) AccentOrange else DividerGray)
                                .clickable { emotion = emotionOption }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = emotionOption, style = MaterialTheme.typography.labelSmall, color = if (isSel) Color.Black else SoftText)
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Trading Thesis & Reminders") },
                    colors = dialogTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().height(80.dp)
                )
            }
        }
    )
}

@Composable
fun dialogTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedLabelColor = ChartGreen,
    unfocusedLabelColor = SoftText,
    focusedBorderColor = ChartGreen,
    unfocusedBorderColor = DividerGray,
    focusedContainerColor = SlateBackground,
    unfocusedContainerColor = SlateBackground
)

// Currency formatted calculations
fun formatCurrency(amount: Double): String {
    val formatter = java.text.NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(amount)
}

fun formatPrice(amount: Double): String {
    return String.format(Locale.US, "$%.2f", amount)
}
