package com.example.turitmo.ui.screens.routine

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.example.turitmo.ui.components.DayMultiSelector
import com.example.turitmo.ui.components.IconAndColorPicker
import com.example.turitmo.ui.components.RitmoPrimaryButton
import com.example.turitmo.ui.components.RitmoSecondaryButton
import com.example.turitmo.ui.components.RitmoTextField
import com.example.turitmo.ui.theme.BgGeneral
import com.example.turitmo.ui.theme.BluePrimary
import com.example.turitmo.ui.theme.CardBorder
import com.example.turitmo.ui.theme.ErrorRed
import com.example.turitmo.ui.theme.TextPrimary
import com.example.turitmo.ui.theme.TextSecondary
import com.example.turitmo.ui.theme.WhiteCard
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineFormScreen(
    viewModel: RoutineFormViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.isSaveSuccess) {
        if (state.isSaveSuccess) {
            onBackClick()
        }
    }

    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgGeneral,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (state.isEditing) R.string.title_edit_routine else R.string.title_add_routine
                        ),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgGeneral)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Name Field
                RitmoTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChanged,
                    label = stringResource(R.string.label_routine_name),
                    placeholder = stringResource(R.string.placeholder_routine_name),
                    errorText = state.nameError
                )

                // Description Field
                RitmoTextField(
                    value = state.description,
                    onValueChange = viewModel::onDescriptionChanged,
                    label = stringResource(R.string.label_routine_desc),
                    placeholder = stringResource(R.string.placeholder_routine_desc),
                    singleLine = false
                )

                // Icon and Color Picker
                IconAndColorPicker(
                    selectedIcon = state.iconName,
                    onIconSelected = viewModel::onIconSelected,
                    selectedColorHex = state.colorHex,
                    onColorSelected = viewModel::onColorSelected
                )

                // Repeat Days
                DayMultiSelector(
                    selectedDays = state.selectedDays,
                    onDayToggle = viewModel::onDayToggle,
                    errorText = state.daysError
                )

                // Time Selector Card
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.label_time),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(WhiteCard)
                            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                            .clickable {
                                val dialog = TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        viewModel.onTimeChanged(hourOfDay, minute)
                                    },
                                    state.time.hour,
                                    state.time.minute,
                                    true
                                )
                                dialog.show()
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.time.format(timeFormatter),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Seleccionar hora",
                                tint = TextSecondary
                            )
                        }
                    }
                }

                // Reminder Switch Row
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WhiteCard)
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_reminder),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.subtitle_reminder),
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = state.reminderEnabled,
                            onCheckedChange = viewModel::onReminderToggle,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = WhiteCard,
                                checkedTrackColor = BluePrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons
                RitmoPrimaryButton(
                    text = stringResource(R.string.btn_save),
                    onClick = viewModel::saveRoutine,
                    isLoading = state.isLoading
                )

                RitmoSecondaryButton(
                    text = stringResource(R.string.btn_cancel),
                    onClick = onBackClick
                )

                if (state.isEditing) {
                    RitmoSecondaryButton(
                        text = stringResource(R.string.btn_delete),
                        onClick = { viewModel.showDeleteDialog(true) },
                        isDestructive = true
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Delete Confirmation Dialog
    if (state.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showDeleteDialog(false) },
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_delete_message),
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::deleteRoutine
                ) {
                    Text(
                        text = stringResource(R.string.dialog_confirm_delete),
                        color = ErrorRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.showDeleteDialog(false) }
                ) {
                    Text(
                        text = stringResource(R.string.btn_cancel),
                        color = TextSecondary
                    )
                }
            },
            containerColor = WhiteCard,
            shape = RoundedCornerShape(16.dp)
        )
    }
}