package com.example.my_uz_android.ui.screens.calendar.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.my_uz_android.R
import com.example.my_uz_android.ui.components.AppDropdownMenu
import com.example.my_uz_android.ui.components.AppFieldShape
import com.example.my_uz_android.ui.components.ClickableFieldRow
import com.example.my_uz_android.ui.components.DatePicker
import com.example.my_uz_android.ui.components.FormCard
import com.example.my_uz_android.ui.components.SaveActionButton
import com.example.my_uz_android.ui.components.SheetSurface
import com.example.my_uz_android.ui.components.SwitchRow
import com.example.my_uz_android.ui.components.TimePicker
import com.example.my_uz_android.ui.components.appOutlinedTextFieldColors
import com.example.my_uz_android.util.ClassTypeUtils
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.util.*

@Composable
fun TaskAddEditScreenRoute(
    viewModel: TaskAddEditViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()

    LaunchedEffect(isSaved) {
        if (isSaved) onNavigateBack()
    }

    val dateMillis = uiState.startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val reminderDateMillis = uiState.reminderDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    var selectedQuickType by remember { mutableStateOf("") }

    val subjectsList = uiState.availableSubjects.map { it.first }
    val classTypesList = uiState.availableSubjects.find { it.first == uiState.classSubject }?.second ?: emptyList()

    TaskAddEditScreen(
        isEditMode = uiState.taskId > 0,
        selectedQuickType = selectedQuickType,
        onQuickTypeSelect = { type ->
            selectedQuickType = type
            viewModel.updateTitle(type)
        },
        title = uiState.title,
        onTitleChange = { viewModel.updateTitle(it) },

        isAllDay = uiState.isAllDay,
        onAllDayChange = { viewModel.updateIsAllDay(it) },

        selectedDateMillis = dateMillis,
        onDateChange = { millis ->
            val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
            viewModel.updateStartDate(date)
            viewModel.updateEndDate(date)
        },

        selectedHour = uiState.startTime.hour,
        selectedMinute = uiState.startTime.minute,
        onTimeChange = { h, m ->
            viewModel.updateStartTime(LocalTime.of(h, m))
        },

        hasReminder = uiState.hasReminder,
        onHasReminderChange = { viewModel.updateHasReminder(it) },
        reminderDateMillis = reminderDateMillis,
        onReminderDateChange = { millis ->
            val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
            viewModel.updateReminderDate(date)
        },
        reminderHour = uiState.reminderTime.hour,
        reminderMinute = uiState.reminderTime.minute,
        onReminderTimeChange = { h, m ->
            viewModel.updateReminderTime(LocalTime.of(h, m))
        },

        selectedSubject = uiState.classSubject ?: "",
        onSubjectChange = { newSubject ->
            viewModel.updateSubjectName(newSubject)
            viewModel.updateClassType("")
        },
        subjectsList = subjectsList,

        selectedClassType = uiState.classType ?: "",
        onClassTypeChange = { viewModel.updateClassType(it) },
        classTypesList = classTypesList,

        priority = uiState.priority,
        onPriorityChange = { viewModel.updatePriority(it) },
        description = uiState.description,
        onDescriptionChange = { viewModel.updateDescription(it) },

        onSaveClick = { viewModel.saveTask() },
        onBackClick = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskAddEditScreen(
    isEditMode: Boolean,
    selectedQuickType: String,
    onQuickTypeSelect: (String) -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    isAllDay: Boolean,
    onAllDayChange: (Boolean) -> Unit,
    selectedDateMillis: Long,
    onDateChange: (Long) -> Unit,
    selectedHour: Int,
    selectedMinute: Int,
    onTimeChange: (Int, Int) -> Unit,
    hasReminder: Boolean,
    onHasReminderChange: (Boolean) -> Unit,
    reminderDateMillis: Long,
    onReminderDateChange: (Long) -> Unit,
    reminderHour: Int,
    reminderMinute: Int,
    onReminderTimeChange: (Int, Int) -> Unit,
    selectedSubject: String,
    onSubjectChange: (String) -> Unit,
    subjectsList: List<String>,
    selectedClassType: String,
    onClassTypeChange: (String) -> Unit,
    classTypesList: List<String>,
    priority: Int,
    onPriorityChange: (Int) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showReminderDatePicker by remember { mutableStateOf(false) }
    var showReminderTimePicker by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    SheetSurface(
        title = if (isEditMode) stringResource(R.string.task_edit_title) else stringResource(R.string.task_add_title),
        onCloseClick = onBackClick,
        actions = {
            SaveActionButton(
                onClick = onSaveClick,
                enabled = title.isNotBlank()
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.quick_choice),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val quickTypes = listOf(
                    stringResource(R.string.chip_colloquium),
                    stringResource(R.string.chip_exam),
                    stringResource(R.string.chip_entrance_test),
                    stringResource(R.string.chip_project),
                    stringResource(R.string.chip_presentation),
                    stringResource(R.string.chip_report),
                    stringResource(R.string.chip_homework),
                    stringResource(R.string.chip_oral_answer)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickTypes) { type ->
                        FilterChip(
                            selected = selectedQuickType == type,
                            onClick = { onQuickTypeSelect(type) },
                            label = { Text(type) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.label_task_title)) },
                placeholder = { Text(stringResource(R.string.placeholder_task_title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = appOutlinedTextFieldColors(),
                shape = AppFieldShape
            )

            FormCard {
                SwitchRow(
                    label = stringResource(R.string.label_all_day),
                    checked = isAllDay,
                    onCheckedChange = onAllDayChange
                )
            }

            ClickableFieldRow(
                label = stringResource(R.string.label_due_date),
                value = formatDate(selectedDateMillis),
                iconRes = R.drawable.ic_calendar,
                onClick = { showDatePicker = true }
            )

            AnimatedVisibility(visible = !isAllDay, enter = expandVertically(), exit = shrinkVertically()) {
                ClickableFieldRow(
                    label = stringResource(R.string.label_due_time),
                    value = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute),
                    iconRes = R.drawable.ic_clock,
                    onClick = { showTimePicker = true }
                )
            }

            FormCard {
                SwitchRow(
                    label = stringResource(R.string.label_set_reminder),
                    checked = hasReminder,
                    onCheckedChange = onHasReminderChange,
                    iconRes = R.drawable.ic_bell
                )

                AnimatedVisibility(visible = hasReminder, enter = expandVertically(), exit = shrinkVertically()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClickableFieldRow(
                            label = stringResource(R.string.label_date),
                            value = formatDateShort(reminderDateMillis),
                            iconRes = null,
                            onClick = { showReminderDatePicker = true },
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        ClickableFieldRow(
                            label = stringResource(R.string.label_hour),
                            value = String.format(Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute),
                            iconRes = null,
                            onClick = { showReminderTimePicker = true },
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                }
            }

            AppDropdownMenu(
                label = stringResource(R.string.task_subject_label),
                selectedOption = selectedSubject,
                options = subjectsList,
                onOptionSelected = onSubjectChange
            )

            AnimatedVisibility(
                visible = selectedSubject.isNotEmpty() && classTypesList.isNotEmpty(),
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(R.string.label_class_type_field),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        classTypesList.forEach { type ->
                            FilterChip(
                                selected = selectedClassType == type,
                                onClick = { onClassTypeChange(type) },
                                label = { Text(ClassTypeUtils.getFullName(type)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.label_priority),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = priority == 0,
                        onClick = { onPriorityChange(0) },
                        shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
                    ) { Text(stringResource(R.string.priority_low)) }

                    SegmentedButton(
                        selected = priority == 1,
                        onClick = { onPriorityChange(1) },
                        shape = RoundedCornerShape(0.dp)
                    ) { Text(stringResource(R.string.priority_medium)) }

                    SegmentedButton(
                        selected = priority == 2,
                        onClick = { onPriorityChange(2) },
                        shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
                    ) { Text(stringResource(R.string.priority_high)) }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = { Text(stringResource(R.string.label_description_optional)) },
                placeholder = { Text(stringResource(R.string.placeholder_description)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                maxLines = 5,
                colors = appOutlinedTextFieldColors(),
                shape = AppFieldShape
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDatePicker) DatePicker(
        date = selectedDateMillis,
        onDateSelected = { onDateChange(it); showDatePicker = false },
        onDismiss = { showDatePicker = false }
    )
    if (showReminderDatePicker) DatePicker(
        date = reminderDateMillis,
        onDateSelected = { onReminderDateChange(it); showReminderDatePicker = false },
        onDismiss = { showReminderDatePicker = false }
    )

    if (showTimePicker) {
        TimePicker(
            time = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute),
            onTimeSelected = { h, m -> onTimeChange(h, m); showTimePicker = false },
            onDismiss = { showTimePicker = false }
        )
    }
    if (showReminderTimePicker) {
        TimePicker(
            time = String.format(Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute),
            onTimeSelected = { h, m -> onReminderTimeChange(h, m); showReminderTimePicker = false },
            onDismiss = { showReminderTimePicker = false }
        )
    }
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        .format(Date(timestamp))
        .replaceFirstChar { it.uppercase() }

private fun formatDateShort(timestamp: Long): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(timestamp))
