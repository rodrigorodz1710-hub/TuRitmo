package com.example.turitmo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turitmo.domain.model.DayOfWeek
import com.example.turitmo.ui.theme.BluePrimary
import com.example.turitmo.ui.theme.CardBorder
import com.example.turitmo.ui.theme.ErrorRed
import com.example.turitmo.ui.theme.TextPrimary
import com.example.turitmo.ui.theme.TextSecondary
import com.example.turitmo.ui.theme.WhiteCard

@Composable
fun DayMultiSelector(
    selectedDays: Set<DayOfWeek>,
    onDayToggle: (DayOfWeek) -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Repetir los días",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (errorText != null) ErrorRed else TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DayOfWeek.entries.forEach { day ->
                val isSelected = selectedDays.contains(day)
                val bgColor = if (isSelected) BluePrimary else WhiteCard
                val textColor = if (isSelected) WhiteCard else TextPrimary
                val borderColor = when {
                    isSelected -> BluePrimary
                    errorText != null -> ErrorRed
                    else -> CardBorder
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(bgColor)
                        .border(
                            width = 1.5.dp,
                            color = borderColor,
                            shape = CircleShape
                        )
                        .clickable { onDayToggle(day) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.shortName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                }
            }
        }

        if (errorText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorText,
                color = ErrorRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}