package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TradeEntity
import com.example.ui.theme.*

data class CandleData(
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long = 120
)

@OptIn(ExperimentalTextApi::class)
@Composable
fun CandlestickChart(
    candles: List<CandleData>,
    symbol: String,
    currentPrice: Double,
    openTrades: List<TradeEntity>,
    showEma: Boolean = true,
    showRsi: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (candles.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(DarkSurface, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ElectricCyan)
        }
        return
    }

    val textMeasurer = rememberTextMeasurer()
    var selectedCandle by remember { mutableStateOf<CandleData?>(null) }
    var touchX by remember { mutableStateOf<Float?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground, RoundedCornerShape(24.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
            .padding(12.dp)
    ) {
        // Top Info Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val inspectCandle = selectedCandle ?: candles.lastOrNull()
            if (inspectCandle != null) {
                val isUp = inspectCandle.close >= inspectCandle.open
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = symbol,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "O: ${String.format("%.2f", inspectCandle.open)}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "H: ${String.format("%.2f", inspectCandle.high)}",
                        fontSize = 11.sp,
                        color = EmeraldBull
                    )
                    Text(
                        text = "L: ${String.format("%.2f", inspectCandle.low)}",
                        fontSize = 11.sp,
                        color = CrimsonBear
                    )
                    Text(
                        text = "C: ${String.format("%.2f", inspectCandle.close)}",
                        fontSize = 11.sp,
                        color = if (isUp) EmeraldBull else CrimsonBear
                    )
                }
            }

            Box(
                modifier = Modifier
                    .background(
                        if (currentPrice >= (candles.lastOrNull()?.open ?: 0.0)) EmeraldBull.copy(alpha = 0.2f)
                        else CrimsonBear.copy(alpha = 0.2f),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = String.format("%.2f", currentPrice),
                    fontSize = 12.sp,
                    color = if (currentPrice >= (candles.lastOrNull()?.open ?: 0.0)) EmeraldBull else CrimsonBear,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Canvas Chart Drawing
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(candles) {
                    detectTapGestures(
                        onTap = { offset ->
                            val width = size.width - 120f
                            val candleWidth = width / candles.size
                            val index = (offset.x / candleWidth).toInt().coerceIn(0, candles.size - 1)
                            selectedCandle = candles[index]
                            touchX = offset.x
                        }
                    )
                }
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Right Price Axis Width & Bottom RSI Pane Height
            val rightAxisWidth = 110f
            val rsiHeight = if (showRsi) canvasHeight * 0.22f else 0f
            val mainChartHeight = canvasHeight - rsiHeight - 30f
            val chartWidth = canvasWidth - rightAxisWidth

            // Calculate min / max prices in view
            val minPrice = candles.minOf { it.low } * 0.999
            val maxPrice = candles.maxOf { it.high } * 1.001
            val priceRange = (maxPrice - minPrice).coerceAtLeast(0.0001)

            fun priceToY(price: Double): Float {
                return (mainChartHeight - ((price - minPrice) / priceRange * mainChartHeight)).toFloat()
            }

            // Draw Price Grid Lines
            val gridSteps = 5
            val priceStep = priceRange / gridSteps
            val dashedEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

            for (i in 0..gridSteps) {
                val gridPrice = minPrice + i * priceStep
                val y = priceToY(gridPrice)

                // Grid line
                drawLine(
                    color = DarkBorder.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(chartWidth, y),
                    strokeWidth = 1f,
                    pathEffect = dashedEffect
                )

                // Price label on right
                drawText(
                    textMeasurer = textMeasurer,
                    text = String.format("%.2f", gridPrice),
                    style = TextStyle(color = TextMuted, fontSize = 10.sp),
                    topLeft = Offset(chartWidth + 10f, y - 14f)
                )
            }

            // Draw Candlesticks
            val candleCount = candles.size
            val slotWidth = chartWidth / candleCount
            val candleBodyWidth = (slotWidth * 0.65f).coerceAtLeast(4f)

            val emaPoints = mutableListOf<Offset>()

            // Calculate EMA 20
            var ema = candles.first().close
            val k = 2.0 / (20 + 1)

            candles.forEachIndexed { index, candle ->
                val xCenter = index * slotWidth + slotWidth / 2f

                // EMA 20 calculation
                ema = candle.close * k + ema * (1 - k)
                val emaY = priceToY(ema)
                emaPoints.add(Offset(xCenter, emaY))

                val isBullish = candle.close >= candle.open
                val candleColor = if (isBullish) EmeraldBull else CrimsonBear

                val highY = priceToY(candle.high)
                val lowY = priceToY(candle.low)
                val openY = priceToY(candle.open)
                val closeY = priceToY(candle.close)

                // High-Low Wick
                drawLine(
                    color = candleColor,
                    start = Offset(xCenter, highY),
                    end = Offset(xCenter, lowY),
                    strokeWidth = 2f
                )

                // Body Rectangle
                val topY = Math.min(openY, closeY)
                val bodyHeight = Math.abs(openY - closeY).coerceAtLeast(3f)

                drawRect(
                    color = candleColor,
                    topLeft = Offset(xCenter - candleBodyWidth / 2, topY),
                    size = Size(candleBodyWidth, bodyHeight)
                )
            }

            // Draw EMA 20 line
            if (showEma && emaPoints.size > 1) {
                val path = Path()
                path.moveTo(emaPoints.first().x, emaPoints.first().y)
                for (i in 1 until emaPoints.size) {
                    path.lineTo(emaPoints[i].x, emaPoints[i].y)
                }
                drawPath(
                    path = path,
                    color = ElectricCyan,
                    style = Stroke(width = 3f)
                )
            }

            // Draw Open Order Horizontal Lines
            openTrades.filter { it.symbol == symbol }.forEach { trade ->
                val orderY = priceToY(trade.openPrice)
                val lineColor = if (trade.orderType == "BUY") EmeraldBull else CrimsonBear

                drawLine(
                    color = lineColor,
                    start = Offset(0f, orderY),
                    end = Offset(chartWidth, orderY),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                )

                // Badge
                drawRect(
                    color = lineColor,
                    topLeft = Offset(chartWidth - 100f, orderY - 18f),
                    size = Size(90f, 32f)
                )
                drawText(
                    textMeasurer = textMeasurer,
                    text = "${trade.orderType} ${trade.lotSize}",
                    style = TextStyle(color = Color.White, fontSize = 10.sp),
                    topLeft = Offset(chartWidth - 95f, orderY - 14f)
                )
            }

            // Draw RSI Sub-pane if enabled
            if (showRsi) {
                val rsiTop = mainChartHeight + 20f
                val rsiPaneHeight = rsiHeight - 20f

                // RSI Pane Divider
                drawLine(
                    color = DarkBorder,
                    start = Offset(0f, rsiTop),
                    end = Offset(canvasWidth, rsiTop),
                    strokeWidth = 2f
                )

                // RSI 70 overbought & 30 oversold
                val y70 = rsiTop + rsiPaneHeight * 0.3f
                val y30 = rsiTop + rsiPaneHeight * 0.7f

                drawLine(
                    color = CrimsonBear.copy(alpha = 0.5f),
                    start = Offset(0f, y70),
                    end = Offset(chartWidth, y70),
                    strokeWidth = 1f,
                    pathEffect = dashedEffect
                )
                drawLine(
                    color = EmeraldBull.copy(alpha = 0.5f),
                    start = Offset(0f, y30),
                    end = Offset(chartWidth, y30),
                    strokeWidth = 1f,
                    pathEffect = dashedEffect
                )

                drawText(
                    textMeasurer = textMeasurer,
                    text = "RSI(14): 62.4",
                    style = TextStyle(color = PurpleAI, fontSize = 10.sp),
                    topLeft = Offset(10f, rsiTop + 4f)
                )

                // RSI Curve calculation simulation
                val rsiPath = Path()
                candles.forEachIndexed { i, c ->
                    val x = i * slotWidth + slotWidth / 2f
                    // Mock RSI oscillation between 20 and 80 based on candle trend
                    val mockRsiVal = 50.0 + (c.close - c.open) / (c.high - c.low + 0.001) * 35.0
                    val rsiY = rsiTop + rsiPaneHeight - (mockRsiVal.toFloat() / 100f * rsiPaneHeight)

                    if (i == 0) rsiPath.moveTo(x, rsiY.toFloat())
                    else rsiPath.lineTo(x, rsiY.toFloat())
                }

                drawPath(
                    path = rsiPath,
                    color = PurpleAI,
                    style = Stroke(width = 2.5f)
                )
            }

            // Draw Crosshair Overlay if touched
            touchX?.let { x ->
                if (x <= chartWidth) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.6f),
                        start = Offset(x, 0f),
                        end = Offset(x, canvasHeight),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )
                }
            }
        }
    }
}
