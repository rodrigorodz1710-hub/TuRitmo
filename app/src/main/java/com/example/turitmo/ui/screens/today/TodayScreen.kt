package com.example.turitmo.ui.screens.today

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turitmo.R
import com.example.turitmo.ui.components.EmptyDayScheduledState
import com.example.turitmo.ui.components.EmptyTodayState
import com.example.turitmo.ui.components.RitmoBottomNavigation
import com.example.turitmo.ui.components.RitmoTopBar
import com.example.turitmo.ui.components.RoutineCard
import com.example.turitmo.ui.components.WeeklyDaySelector
import com.example.turitmo.ui.navigation.Screen
import com.example.turitmo.ui.theme.BgGeneral
import com.example.turitmo.ui.theme.BlueLight
import com.example.turitmo.ui.theme.BluePrimary
import com.example.turitmo.ui.theme.TextPrimary
import com.example.turitmo.ui.theme.TextSecondary
import com.example.turitmo.ui.theme.WhiteCard

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onAddRoutineClick: () -> Unit,
    onEditRoutineClick: (Long) -> Unit,
    onNavigateToRoute: (String) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    val progressValue = if (state.scheduledCount > 0) {
        state.completedCount.toFloat() / state.scheduledCount.toFloat()
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(targetValue = progressValue, label = "Progress")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgGeneral,
        topBar = {
            RitmoTopBar(
                onLogoutClick = { viewModel.logout(onLogoutClick) },
                userEmail = state.userEmail
            )
        },
        bottomBar = {
            RitmoBottomNavigation(
                currentRoute = Screen.Today.route,
                onNavigateToRoute = onNavigateToRoute
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddRoutineClick,
                containerColor = BluePrimary,
                contentColor = WhiteCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Añadir rutina"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Weekly Selector
            WeeklyDaySelector(
                selectedDate = state.selectedDate,
                onDateSelected = viewModel::onDateSelected
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.title_your_routines),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    if (state.scheduledCount > 0) {
                        Text(
                            text = stringResource(
                                R.string.routines_completed_format,
                                state.completedCount,
                                state.scheduledCount
                            ),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                }

                if (state.scheduledCount > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = BluePrimary,
                        trackColor = BlueLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // List or Empty States
            when {
                state.totalUserRoutinesCount == 0 -> {
                    EmptyTodayState(
                        onAddRoutineClick = onAddRoutineClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                state.scheduledCount == 0 -> {
                    EmptyDayScheduledState(
                        modifier = Modifier.weight(1f)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.scheduledRoutines,
                            key = { it.id }
                        ) { routine ->
                            RoutineCard(
                                routine = routine,
                                onToggleCompletion = {
                                    viewModel.toggleCompletion(routine)
                                },
                                onCardClick = {
                                    onEditRoutineClick(routine.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}