package com.example.android_clock.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val Bezel = Color(0xFF2C2C2E)
private val Numeral = Color(0xFF1C1C1C)
private val MajorTick = Color(0xFF2A2A2A)
private val MinorTick = Color(0xFF8A8F99)
private val Hand = Color(0xFF1A1A1A)
private val SecondHand = Color(0xFFE23B3B)

/**
 * Vector dial. 0° points at 12 and rotation is clockwise, so the angles from
 * [com.example.android_clock.domain.handAngles] pass straight to [rotate].
 * Numeral size is locked to the dial so a large system font does not push the
 * numbers onto the hands. The digital readout under the dial still uses sp.
 */
@Composable
fun AnalogClock(
    hourDegrees: Float,
    minuteDegrees: Float,
    secondDegrees: Float,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier) {
        val side = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = side / 2f
        val crownWidth = radius * 0.12f
        val crownHeight = radius * 0.14f

        drawRoundRect(
            color = Bezel,
            topLeft = Offset(center.x - crownWidth / 2f, center.y - radius - crownHeight * 0.55f),
            size = Size(crownWidth, crownHeight),
            cornerRadius = CornerRadius(crownWidth / 2f, crownWidth / 2f),
        )
        drawRoundRect(
            color = Bezel,
            topLeft = Offset(center.x - crownWidth / 2f, center.y + radius - crownHeight * 0.45f),
            size = Size(crownWidth, crownHeight),
            cornerRadius = CornerRadius(crownWidth / 2f, crownWidth / 2f),
        )

        drawCircle(color = Bezel, radius = radius * 0.98f, center = center)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFBFCFD), Color(0xFFE4E7ED), Color(0xFFC5CBD6)),
                center = center + Offset(-radius * 0.18f, -radius * 0.22f),
                radius = radius * 1.35f,
            ),
            radius = radius * 0.90f,
            center = center,
        )
        drawCircle(
            color = Color(0xFFB7BCC6),
            radius = radius * 0.90f,
            center = center,
            style = Stroke(width = radius * 0.012f),
        )

        for (index in 0 until 60) {
            val major = index % 5 == 0
            val angle = Math.toRadians(index * 6.0 - 90.0)
            val inner = radius * if (major) 0.74f else 0.82f
            val outer = radius * 0.88f
            val cosAngle = cos(angle).toFloat()
            val sinAngle = sin(angle).toFloat()
            drawLine(
                color = if (major) MajorTick else MinorTick,
                start = Offset(center.x + cosAngle * inner, center.y + sinAngle * inner),
                end = Offset(center.x + cosAngle * outer, center.y + sinAngle * outer),
                strokeWidth = if (major) radius * 0.018f else radius * 0.007f,
                cap = StrokeCap.Round,
            )
        }

        val numeralPx = radius * 0.15f
        val numeralStyle = TextStyle(
            color = Numeral,
            fontSize = (numeralPx / (density * fontScale)).sp,
            fontWeight = FontWeight.Medium,
        )
        listOf(0 to "12", 90 to "3", 180 to "6", 270 to "9").forEach { (degrees, label) ->
            val angle = Math.toRadians(degrees - 90.0)
            val point = Offset(
                center.x + cos(angle).toFloat() * radius * 0.60f,
                center.y + sin(angle).toFloat() * radius * 0.60f,
            )
            val layout = textMeasurer.measure(label, numeralStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    point.x - layout.size.width / 2f,
                    point.y - layout.size.height / 2f,
                ),
            )
        }

        fun drawHand(degrees: Float, length: Float, tail: Float, width: Float, color: Color) {
            rotate(degrees = degrees, pivot = center) {
                drawLine(
                    color = color,
                    start = Offset(center.x, center.y + tail),
                    end = Offset(center.x, center.y - length),
                    strokeWidth = width,
                    cap = StrokeCap.Round,
                )
            }
        }

        drawHand(hourDegrees, radius * 0.46f, radius * 0.08f, radius * 0.040f, Hand)
        drawHand(minuteDegrees, radius * 0.68f, radius * 0.10f, radius * 0.026f, Hand)
        drawHand(secondDegrees, radius * 0.74f, radius * 0.18f, radius * 0.010f, SecondHand)
        drawCircle(color = Hand, radius = radius * 0.040f, center = center)
        drawCircle(color = SecondHand, radius = radius * 0.018f, center = center)
    }
}
