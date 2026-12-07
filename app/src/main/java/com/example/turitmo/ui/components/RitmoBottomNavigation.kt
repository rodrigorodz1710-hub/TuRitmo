package com.example.turitmo.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turitmo.R
import com.example.turitmo.ui.navigation.Screen
import com.example.turitmo.ui.theme.BluePrimary
import com.example.turitmo.ui.theme.TextPrimary
import com.example.turitmo.ui.theme.TextSecondary
import com.example.turitmo.ui.theme.WhiteCard

@Composable
fun RitmoBottomNavigation(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = WhiteCard,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentRoute == Screen.Today.route,
            onClick = { onNavigateToRoute(Screen.Today.route) },
            icon = {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = stringResource(R.string.nav_today)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_today),
                    fontSize = 12.sp,
                    fontWeight = if (currentRoute == Screen.Today.route) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BluePrimary,
                selectedTextColor = BluePrimary,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = WhiteCard
            )
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Progress.route,
            onClick = { onNavigateToRoute(Screen.Progress.route) },
            icon = {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = stringResource(R.string.nav_progress)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_progress),
                    fontSize = 12.sp,
                    fontWeight = if (currentRoute == Screen.Progress.route) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BluePrimary,
                selectedTextColor = BluePrimary,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = WhiteCard
            )
        )
    }
}