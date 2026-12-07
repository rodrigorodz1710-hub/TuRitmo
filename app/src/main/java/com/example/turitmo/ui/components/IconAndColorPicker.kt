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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turitmo.ui.theme.BluePrimary
import com.example.turitmo.ui.theme.CardBorder
import com.example.turitmo.ui.theme.TextPrimary
import com.example.turitmo.ui.theme.WhiteCard

val AvailableIcons = listOf(
    "fitness" to Icons.Default.FitnessCenter,
    "water" to Icons.Default.LocalDrink,
    "book" to Icons.Default.Book,
    "meditation" to Icons.Default.SelfImprovement,
    "rest" to Icons.Default.Bed,
    "star" to Icons.Default.Star
)

val AvailableColors = listOf(
    "#2864E8", // Blue
    "#22865B", // Green
    "#E53935", // Red
    "#F59E0B", // Amber
    "#8B5CF6", // Purple
    "#EC4899"  // Pink
)

@Composable
fun IconAndColorPicker(
    selectedIcon: String,
    onIconSelected: (String) -> Unit,
    selectedColorHex: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Icono y color",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Icons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AvailableIcons.forEach { (name, iconVector) ->
                val isSelected = selectedIcon.equals(name, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) BluePrimary.copy(alpha = 0.15f) else WhiteCard)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) BluePrimary else CardBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onIconSelected(name) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = name,
                        tint = if (isSelected) BluePrimary else CardBorder,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Colors Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AvailableColors.forEach { hex ->
                val isSelected = selectedColorHex.equals(hex, ignoreCase = true)
                val color = parseColorHex(hex)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) TextPrimary else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(hex) }
                )
            }
        }
    }
}