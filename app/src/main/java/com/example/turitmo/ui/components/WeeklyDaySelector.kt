package com.example.turitmo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turitmo.domain.model.DayOfWeek
import com.example.turitmo.ui.theme.BlueLight
import com.example.turitmo.ui.theme.BluePrimary
import com.example.turitmo.ui.theme.TextPrimary
import com.example.turitmo.ui.theme.TextSecondary
import com.example.turitmo.ui.theme.WhiteCard
import java.time.LocalDate

@Composable
fun WeeklyDaySelector(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    // Find Monday of the week of selectedDate
    val monday = selectedDate.minusDays((selectedDate.dayOfWeek.value - 1).toLong())
    val weekDays = (0..6).map { monday.plusDays(it.toLong()) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        weekDays.forEach { date ->
            val isSelected = date == selectedDate
            val dayOfWeek = DayOfWeek.fromJavaDayOfWeek(date.dayOfWeek)

            val bgColor = if (isSelected) BluePrimary else BlueLight.copy(alpha = 0.5f)
            val textColor = if (isSelected) WhiteCard else TextPrimary
            val subTextColor = if (isSelected) WhiteCard.copy(alpha = 0.8f) else TextSecondary

            Column(
                modifier = Modifier
                    .width(42.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor)
                    .clickable { onDateSelected(date) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = dayOfWeek.shortName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = subTextColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = date.dayOfMonth.toString(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }
    }
}