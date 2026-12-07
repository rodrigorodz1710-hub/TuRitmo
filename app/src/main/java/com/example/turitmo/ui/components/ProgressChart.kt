package com.example.turitmo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turitmo.domain.model.DailyCompliance
import com.example.turitmo.ui.theme.CardBorder
import com.example.turitmo.ui.theme.GreenCompleted
import com.example.turitmo.ui.theme.TextPrimary
import com.example.turitmo.ui.theme.TextSecondary
import com.example.turitmo.ui.theme.WhiteCard

val LightGreenBar = Color(0xFFA7F3D0) // Light green for past days
val DarkGreenBar = GreenCompleted      // Darker green for current day
val EmptyBarColor = Color(0xFFE2E8F0)

@Composable
fun ProgressChartCard(
    dateRangeText: String,
    dailyList: List<DailyCompliance>,
    modifier: Modifier = Modifier
) {
    val accessibleDescription = dailyList.joinToString("; ") { daily ->
        val pctStr = if (daily.percentage != null) "${daily.percentage}%" else "sin rutinas"
        "${daily.dayOfWeek.fullName}: $pctStr"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Gráfico de cumplimiento diario: $accessibleDescription" },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cumplimiento diario",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = dateRangeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Chart area with scale labels (100%, 50%, 0%) and bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                // Y-Axis Scale
                Column(
                    modifier = Modifier.height(140.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("100%", fontSize = 10.sp, color = TextSecondary)
                    Text("50%", fontSize = 10.sp, color = TextSecondary)
                    Text("0%", fontSize = 10.sp, color = TextSecondary)
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Canvas Bar Chart
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(140.dp)
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val itemCount = dailyList.size.coerceAtLeast(1)
                    val barWidth = (canvasWidth / itemCount) * 0.45f
                    val stepX = canvasWidth / itemCount

                    // Draw reference dashed lines
                    val line100Y = 0f
                    val line50Y = canvasHeight / 2f
                    val line0Y = canvasHeight

                    drawLine(
                        color = EmptyBarColor,
                        start = Offset(0f, line100Y),
                        end = Offset(canvasWidth, line100Y),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = EmptyBarColor,
                        start = Offset(0f, line50Y),
                        end = Offset(canvasWidth, line50Y),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = CardBorder,
                        start = Offset(0f, line0Y),
                        end = Offset(canvasWidth, line0Y),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    dailyList.forEachIndexed { index, daily ->
                        val centerX = stepX * index + stepX / 2f
                        val leftX = centerX - barWidth / 2f
                        val pct = daily.percentage ?: 0
                        val barHeight = (canvasHeight * (pct / 100f)).coerceAtLeast(0f)
                        val topY = canvasHeight - barHeight

                        val barColor = when {
                            pct == 0 -> Color.Transparent
                            daily.isToday -> DarkGreenBar
                            else -> LightGreenBar
                        }

                        // Background pillar
                        drawRoundRect(
                            color = EmptyBarColor.copy(alpha = 0.4f),
                            topLeft = Offset(leftX, 0f),
                            size = Size(barWidth, canvasHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )

                        // Actual progress bar
                        if (pct > 0) {
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(leftX, topY),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // X-Axis Day Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 36.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dailyList.forEach { daily ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = daily.dayOfWeek.shortName,
                            fontSize = 12.sp,
                            fontWeight = if (daily.isToday) FontWeight.Bold else FontWeight.Medium,
                            color = if (daily.isToday) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }
    }
}