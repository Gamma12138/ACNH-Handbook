package com.devil.acnhandbook.feature.islanders

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.domain.ZodiacSign

/**
 * Compact pill displaying a crisp vector zodiac glyph paired with its Chinese sign label.
 */
@Composable
internal fun ZodiacBadge(
    sign: ZodiacSign,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ZodiacIcon(
                sign = sign,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                size = 14.dp,
            )
            Text(
                text = stringResource(sign.labelRes()),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

/**
 * Crisp 24x24 astronomical zodiac line glyph rendered via Compose Canvas so it stays sharp at any
 * DPI and adapts cleanly to light and dark Material color roles.
 */
@Composable
internal fun ZodiacIcon(
    sign: ZodiacSign,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val scaleX = this.size.width / 24f
        val scaleY = this.size.height / 24f
        val stroke = Stroke(
            width = 1.9f * minOf(scaleX, scaleY),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        fun x(v: Float) = v * scaleX
        fun y(v: Float) = v * scaleY
        fun pt(vx: Float, vy: Float) = Offset(x(vx), y(vy))

        when (sign) {
            ZodiacSign.Aries -> {
                val p = Path().apply {
                    moveTo(12f * scaleX, 20f * scaleY)
                    lineTo(12f * scaleX, 9f * scaleY)
                    cubicTo(12f * scaleX, 4f * scaleY, 4.5f * scaleX, 3.5f * scaleY, 4.5f * scaleX, 8f * scaleY)
                    cubicTo(4.5f * scaleX, 10.2f * scaleY, 6.2f * scaleX, 11.2f * scaleY, 7.6f * scaleX, 10.6f * scaleY)
                    moveTo(12f * scaleX, 9f * scaleY)
                    cubicTo(12f * scaleX, 4f * scaleY, 19.5f * scaleX, 3.5f * scaleY, 19.5f * scaleX, 8f * scaleY)
                    cubicTo(19.5f * scaleX, 10.2f * scaleY, 17.8f * scaleX, 11.2f * scaleY, 16.4f * scaleX, 10.6f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Taurus -> {
                drawCircleAt(tint, x(12f), y(14.5f), 5f * minOf(scaleX, scaleY), stroke)
                val horns = Path().apply {
                    moveTo(6f * scaleX, 4.5f * scaleY)
                    cubicTo(6.5f * scaleX, 9f * scaleY, 17.5f * scaleX, 9f * scaleY, 18f * scaleX, 4.5f * scaleY)
                }
                drawPath(horns, color = tint, style = stroke)
            }

            ZodiacSign.Gemini -> {
                val p = Path().apply {
                    moveTo(5.5f * scaleX, 5f * scaleY)
                    quadraticTo(12f * scaleX, 7.5f * scaleY, 18.5f * scaleX, 5f * scaleY)
                    moveTo(5.5f * scaleX, 19f * scaleY)
                    quadraticTo(12f * scaleX, 16.5f * scaleY, 18.5f * scaleX, 19f * scaleY)
                    moveTo(9f * scaleX, 6.2f * scaleY)
                    lineTo(9f * scaleX, 17.8f * scaleY)
                    moveTo(15f * scaleX, 6.2f * scaleY)
                    lineTo(15f * scaleX, 17.8f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Cancer -> {
                val r = 2.8f * minOf(scaleX, scaleY)
                drawCircleAt(tint, x(7.5f), y(9f), r, stroke)
                drawCircleAt(tint, x(16.5f), y(15f), r, stroke)
                val p = Path().apply {
                    moveTo(7.5f * scaleX, 6.2f * scaleY)
                    cubicTo(12f * scaleX, 4.5f * scaleY, 17.5f * scaleX, 6f * scaleY, 19.5f * scaleX, 9.5f * scaleY)
                    moveTo(16.5f * scaleX, 17.8f * scaleY)
                    cubicTo(12f * scaleX, 19.5f * scaleY, 6.5f * scaleX, 18f * scaleY, 4.5f * scaleX, 14.5f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Leo -> {
                drawCircleAt(tint, x(7.5f), y(15.5f), 2.8f * minOf(scaleX, scaleY), stroke)
                val p = Path().apply {
                    moveTo(9.8f * scaleX, 13.8f * scaleY)
                    cubicTo(10f * scaleX, 5.5f * scaleY, 16.8f * scaleX, 4.5f * scaleY, 16.5f * scaleX, 11.5f * scaleY)
                    cubicTo(16.2f * scaleX, 16.5f * scaleY, 14.5f * scaleX, 19f * scaleY, 17.8f * scaleX, 19f * scaleY)
                    cubicTo(19.2f * scaleX, 19f * scaleY, 19.8f * scaleX, 18f * scaleY, 19.8f * scaleX, 16.8f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Virgo -> {
                val p = Path().apply {
                    moveTo(4.5f * scaleX, 7f * scaleY)
                    lineTo(4.5f * scaleX, 17f * scaleY)
                    moveTo(4.5f * scaleX, 9.5f * scaleY)
                    cubicTo(4.5f * scaleX, 6.5f * scaleY, 9.5f * scaleX, 6.5f * scaleY, 9.5f * scaleX, 9.5f * scaleY)
                    lineTo(9.5f * scaleX, 17f * scaleY)
                    moveTo(9.5f * scaleX, 9.5f * scaleY)
                    cubicTo(9.5f * scaleX, 6.5f * scaleY, 14.5f * scaleX, 6.5f * scaleY, 14.5f * scaleX, 9.5f * scaleY)
                    lineTo(14.5f * scaleX, 19f * scaleY)
                    moveTo(14.5f * scaleX, 10.5f * scaleY)
                    cubicTo(19f * scaleX, 9f * scaleY, 20.5f * scaleX, 13.5f * scaleY, 15.5f * scaleX, 16.5f * scaleY)
                    lineTo(12f * scaleX, 18.5f * scaleY)
                    moveTo(14.5f * scaleX, 15f * scaleY)
                    lineTo(19f * scaleX, 19f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Libra -> {
                val p = Path().apply {
                    moveTo(4.5f * scaleX, 18f * scaleY)
                    lineTo(19.5f * scaleX, 18f * scaleY)
                    moveTo(4.5f * scaleX, 14f * scaleY)
                    lineTo(8.5f * scaleX, 14f * scaleY)
                    moveTo(15.5f * scaleX, 14f * scaleY)
                    lineTo(19.5f * scaleX, 14f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = pt(8.5f, 7f),
                    size = Size(7f * scaleX, 14f * scaleY),
                    style = stroke,
                )
            }

            ZodiacSign.Scorpio -> {
                val p = Path().apply {
                    moveTo(4.5f * scaleX, 7f * scaleY)
                    lineTo(4.5f * scaleX, 16.5f * scaleY)
                    moveTo(4.5f * scaleX, 9.5f * scaleY)
                    cubicTo(4.5f * scaleX, 6.5f * scaleY, 9.5f * scaleX, 6.5f * scaleY, 9.5f * scaleX, 9.5f * scaleY)
                    lineTo(9.5f * scaleX, 16.5f * scaleY)
                    moveTo(9.5f * scaleX, 9.5f * scaleY)
                    cubicTo(9.5f * scaleX, 6.5f * scaleY, 14.5f * scaleX, 6.5f * scaleY, 14.5f * scaleX, 9.5f * scaleY)
                    lineTo(14.5f * scaleX, 16f * scaleY)
                    cubicTo(14.5f * scaleX, 18.8f * scaleY, 17.5f * scaleX, 19f * scaleY, 19.5f * scaleX, 16.5f * scaleY)
                    moveTo(16.8f * scaleX, 16f * scaleY)
                    lineTo(19.8f * scaleX, 16.2f * scaleY)
                    lineTo(19f * scaleX, 19.2f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Sagittarius -> {
                val p = Path().apply {
                    moveTo(5.5f * scaleX, 18.5f * scaleY)
                    lineTo(18.5f * scaleX, 5.5f * scaleY)
                    moveTo(12.5f * scaleX, 5.5f * scaleY)
                    lineTo(18.5f * scaleX, 5.5f * scaleY)
                    lineTo(18.5f * scaleX, 11.5f * scaleY)
                    moveTo(7.5f * scaleX, 11.5f * scaleY)
                    lineTo(12.5f * scaleX, 16.5f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Capricorn -> {
                val p = Path().apply {
                    moveTo(5f * scaleX, 6f * scaleY)
                    lineTo(8.5f * scaleX, 16f * scaleY)
                    lineTo(12f * scaleX, 7.5f * scaleY)
                    cubicTo(12.5f * scaleX, 6f * scaleY, 14.5f * scaleX, 6f * scaleY, 15f * scaleX, 8f * scaleY)
                    lineTo(15f * scaleX, 16f * scaleY)
                    cubicTo(15f * scaleX, 19.5f * scaleY, 19f * scaleX, 19.5f * scaleY, 19.5f * scaleX, 16.2f * scaleY)
                    cubicTo(20f * scaleX, 13.5f * scaleY, 16.5f * scaleX, 12.8f * scaleY, 15f * scaleX, 15.2f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Aquarius -> {
                val p = Path().apply {
                    moveTo(4.5f * scaleX, 9.5f * scaleY)
                    lineTo(7.5f * scaleX, 6.5f * scaleY)
                    lineTo(10.5f * scaleX, 9.5f * scaleY)
                    lineTo(13.5f * scaleX, 6.5f * scaleY)
                    lineTo(16.5f * scaleX, 9.5f * scaleY)
                    lineTo(19.5f * scaleX, 6.5f * scaleY)
                    moveTo(4.5f * scaleX, 16.5f * scaleY)
                    lineTo(7.5f * scaleX, 13.5f * scaleY)
                    lineTo(10.5f * scaleX, 16.5f * scaleY)
                    lineTo(13.5f * scaleX, 13.5f * scaleY)
                    lineTo(16.5f * scaleX, 16.5f * scaleY)
                    lineTo(19.5f * scaleX, 13.5f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }

            ZodiacSign.Pisces -> {
                val p = Path().apply {
                    moveTo(6.5f * scaleX, 5f * scaleY)
                    cubicTo(9.8f * scaleX, 9f * scaleY, 9.8f * scaleX, 15f * scaleY, 6.5f * scaleX, 19f * scaleY)
                    moveTo(17.5f * scaleX, 5f * scaleY)
                    cubicTo(14.2f * scaleX, 9f * scaleY, 14.2f * scaleX, 15f * scaleY, 17.5f * scaleX, 19f * scaleY)
                    moveTo(5f * scaleX, 12f * scaleY)
                    lineTo(19f * scaleX, 12f * scaleY)
                }
                drawPath(p, color = tint, style = stroke)
            }
        }
    }
}

private fun DrawScope.drawCircleAt(
    color: Color,
    cx: Float,
    cy: Float,
    radius: Float,
    stroke: Stroke,
) {
    drawCircle(
        color = color,
        radius = radius,
        center = Offset(cx, cy),
        style = stroke,
    )
}
