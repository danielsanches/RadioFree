package com.radiofree.wave.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.exp
import kotlin.math.max

private val SpectrumBackground = listOf(
    Color(0xFF0B1220),
    Color(0xFF111A2A),
    Color(0xFF0D1422),
)

private val BarPurple = Color(0xFF7C63FF)
private val BarOrange = Color(0xFFFF8A3D)

@Composable
fun SpectrumDisplay(
    stationName: String,
    stationSubtitle: String,
    modifier: Modifier = Modifier,
    bands: FloatArray = FloatArray(0),
    isPlaying: Boolean = false,
    liveLabel: String = "AO VIVO",
) {
    val shape = RoundedCornerShape(20.dp)
    val purple = MaterialTheme.colorScheme.secondary
    val orange = MaterialTheme.colorScheme.primary
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = TextStyle(
        color = Color(0xFF8295B0),
        fontSize = 9.sp,
        fontWeight = FontWeight.Medium,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(196.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(SpectrumBackground))
            .border(1.dp, Color(0xFF6C7C92), shape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseline = h * 0.915f

            // grade e rotulos de frequencia
            val labels = listOf("88", "92", "96", "100", "104", "108")
            labels.forEachIndexed { index, label ->
                val x = w * (0.075f + 0.85f * index / 5f)
                drawLine(
                    color = Color(0x33A0B8E0),
                    start = Offset(x, 24.dp.toPx()),
                    end = Offset(x, h - 18.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
                val measured = textMeasurer.measure(label, axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(x - measured.size.width / 2f, 5.dp.toPx()),
                )
            }
            listOf(0.27f, 0.44f, 0.61f, 0.78f).forEach { fy ->
                drawLine(
                    color = Color(0x14A0B8E0),
                    start = Offset(0f, h * fy),
                    end = Offset(w, h * fy),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            // silhueta de espectro ao fundo
            val jagged = Path()
            jagged.moveTo(0f, baseline)
            val steps = 120
            for (i in 0..steps) {
                val t = i / steps.toFloat()
                val base = 0.10f + 0.55f * kotlin.math.abs(kotlin.math.sin(t * 5.3f + 0.4f)) *
                    (0.35f + 0.65f * kotlin.math.abs(kotlin.math.sin(t * 11.7f + 1.1f)))
                val jag = 0.55f + 0.45f * kotlin.math.abs(kotlin.math.sin(t * 43.1f + 0.7f))
                val peak = (base * jag * 0.9f + 0.07f).coerceIn(0.06f, 0.80f)
                jagged.lineTo(w * t, h * 0.93f - peak * (h - 58.dp.toPx()))
            }
            jagged.lineTo(w, baseline)
            jagged.close()
            drawPath(jagged, color = Color(0x2E607496))

            if (isPlaying) {
                // espectro real: barras alimentadas pelo PCM decodificado
                val count = bands.size.coerceAtLeast(1)
                val plotLeft = 16.dp.toPx()
                val plotRight = w - 16.dp.toPx()
                val plotWidth = plotRight - plotLeft
                val barsBaseline = h - 54.dp.toPx()
                val maxBarHeight = barsBaseline - 52.dp.toPx()
                val step = plotWidth / count
                val barW = max(2.dp.toPx(), step * 0.62f)

                for (i in 0 until count) {
                    val value = if (i < bands.size) bands[i].coerceIn(0f, 1f) else 0f
                    val barH = max(3.dp.toPx(), value * maxBarHeight)
                    val x = plotLeft + i * step + (step - barW) / 2f
                    val top = barsBaseline - barH
                    val fraction = if (count > 1) i / (count - 1f) else 0f
                    val barColor = lerp(BarPurple, BarOrange, fraction)
                    // halo
                    drawRoundRect(
                        color = barColor.copy(alpha = 0.20f),
                        topLeft = Offset(x - 1.5.dp.toPx(), top - 1.5.dp.toPx()),
                        size = Size(barW + 3.dp.toPx(), barH + 1.5.dp.toPx()),
                        cornerRadius = CornerRadius(barW / 2f + 1.5.dp.toPx()),
                    )
                    // barra
                    drawRoundRect(
                        color = barColor.copy(alpha = 0.94f),
                        topLeft = Offset(x, top),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f),
                    )
                    // topo mais claro
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.55f),
                        topLeft = Offset(x + barW * 0.18f, top + 1.dp.toPx()),
                        size = Size(barW * 0.64f, 2.dp.toPx()),
                        cornerRadius = CornerRadius(1.dp.toPx()),
                    )
                }

                // linha base em gradiente
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(BarPurple, BarOrange),
                        startX = plotLeft,
                        endX = plotRight,
                    ),
                    topLeft = Offset(plotLeft, barsBaseline + 2.dp.toPx()),
                    size = Size(plotWidth, 2.dp.toPx()),
                    cornerRadius = CornerRadius(1.dp.toPx()),
                )
            } else {
                // repouso/pausado: curvas suaves decorativas
                fun bellPath(center: Float, sigma: Float, heightFraction: Float): Path {
                    val path = Path()
                    val peakH = (h - 56.dp.toPx()) * heightFraction
                    path.moveTo(0f, baseline)
                    val samples = 100
                    for (i in 1..samples) {
                        val t = i / samples.toFloat()
                        val g = exp(-((t - center) * (t - center)) / (2f * sigma * sigma))
                        path.lineTo(w * t, baseline - peakH * g)
                    }
                    path.lineTo(w, baseline)
                    path.close()
                    return path
                }

                val purplePath = bellPath(0.33f, 0.115f, 0.80f)
                val orangePath = bellPath(0.52f, 0.150f, 0.64f)

                drawPath(
                    path = purplePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xE67C63FF), Color(0xC7BBA4FF)),
                        startY = baseline - (h - 56.dp.toPx()) * 0.80f,
                        endY = baseline,
                    ),
                )
                drawPath(
                    path = orangePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xEBFFB26B), Color(0xD1FF5F86)),
                        startY = baseline - (h - 56.dp.toPx()) * 0.64f,
                        endY = baseline,
                    ),
                )
                drawPath(path = purplePath, color = Color(0x55C8B8FF), style = Stroke(width = 1.2.dp.toPx()))
                drawPath(path = orangePath, color = Color(0x55FFD8B8), style = Stroke(width = 1.2.dp.toPx()))
            }
        }

        // marca
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "RADIOFREE",
                color = Color(0xFF8C9AB0),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
            )
            Spacer(modifier = Modifier.width(5.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(4.dp)
                        .background(orange, RoundedCornerShape(1.dp)),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(4.dp)
                        .background(orange, RoundedCornerShape(1.dp)),
                )
            }
        }

        // faixa escura de rodape para leitura sobre o grafico
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(52.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.40f to Color(0xE60B1220),
                        1f to Color(0xFF0B1220),
                    ),
                ),
        )

        // informacao da estacao + LED ao vivo
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, bottom = 9.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stationName,
                    color = Color(0xFFF2F7FD),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (stationSubtitle.isNotBlank()) {
                    Text(
                        text = stationSubtitle,
                        color = Color(0xFFB9C6D8),
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LedDot(color = orange, size = 6.dp)
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = liveLabel,
                    color = Color(0xFFC6D2E2),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                )
            }
        }

        // linha de destaque inferior
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.42f)
                .height(2.dp)
                .background(Brush.horizontalGradient(listOf(purple, orange))),
        )
    }
}
