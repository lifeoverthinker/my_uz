package com.example.my_uz_android.ui.screens.index

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.my_uz_android.R
import com.example.my_uz_android.ui.components.AppDropdownMenu
import com.example.my_uz_android.ui.components.AppFieldShape
import com.example.my_uz_android.ui.components.ClickableFieldRow
import com.example.my_uz_android.ui.components.DatePicker
import com.example.my_uz_android.ui.components.FormCard
import com.example.my_uz_android.ui.components.SaveActionButton
import com.example.my_uz_android.ui.components.SheetSurface
import com.example.my_uz_android.ui.components.SwitchRow
import com.example.my_uz_android.ui.components.appOutlinedTextFieldColors
import com.example.my_uz_android.util.ClassTypeUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AbsenceAddEditScreenRoute(
    viewModel: AddEditAbsenceViewModel,
    prefilledSubject: String? = null,
    prefilledClassType: String? = null,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaved by viewModel.isSaved.collectAsStateWithLifecycle()

    LaunchedEffect(isSaved) {
        if (isSaved) onNavigateBack()
    }

    LaunchedEffect(prefilledSubject, prefilledClassType, uiState.id, uiState.subjectName) {
        if (uiState.id == 0 && uiState.subjectName == null) {
            viewModel.initNewAbsence(prefilledSubject, prefilledClassType)
        }
    }

    var localSubject by remember(uiState.subjectName) { mutableStateOf(uiState.subjectName ?: "") }
    var localClassType by remember(uiState.classType) { mutableStateOf(uiState.classType ?: "") }

    val subjectsList = uiState.availableSubjects.map { it.first }
    val classTypesList = uiState.availableSubjects
        .find { it.first == localSubject }
        ?.second
        .orEmpty()

    AbsenceAddEditScreen(
        isEditMode = uiState.id != 0,
        selectedSubject = localSubject,
        onSubjectChange = {
            localSubject = it
            viewModel.updateSubjectName(it)
            viewModel.updateClassType("")
            localClassType = ""
        },
        subjectsList = subjectsList,
        selectedClassType = localClassType,
        onClassTypeChange = {
            localClassType = it
            viewModel.updateClassType(it)
        },
        classTypesList = classTypesList,
        dateMillis = uiState.date,
        onDateChange = viewModel::updateDate,
        isExcused = uiState.isExcused,
        onExcusedChange = viewModel::updateIsExcused,
        reason = uiState.description,
        onReasonChange = viewModel::updateDescription,
        onSaveClick = { viewModel.saveAbsence() },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AbsenceAddEditScreen(
    isEditMode: Boolean,
    selectedSubject: String,
    onSubjectChange: (String) -> Unit,
    subjectsList: List<String>,
    selectedClassType: String,
    onClassTypeChange: (String) -> Unit,
    classTypesList: List<String>,
    dateMillis: Long,
    onDateChange: (Long) -> Unit,
    isExcused: Boolean,
    onExcusedChange: (Boolean) -> Unit,
    reason: String,
    onReasonChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    SheetSurface(
        title = if (isEditMode) stringResource(R.string.edit_absence_title) else stringResource(R.string.add_absence_title),
        onCloseClick = onNavigateBack,
        actions = {
            SaveActionButton(
                onClick = onSaveClick,
                enabled = selectedSubject.isNotBlank() && selectedClassType.isNotBlank()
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
            ClickableFieldRow(
                label = stringResource(R.string.label_absence_date),
                value = formatAbsenceAddEditDate(dateMillis),
                iconRes = R.drawable.ic_calendar,
                onClick = { showDatePicker = true }
            )

            AppDropdownMenu(
                label = stringResource(R.string.label_subject_field),
                selectedOption = selectedSubject,
                options = subjectsList,
                onOptionSelected = onSubjectChange,
                iconRes = R.drawable.ic_book_open
            )

            AnimatedVisibility(
                visible = selectedSubject.isNotEmpty() && classTypesList.isNotEmpty(),
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.label_class_type_field),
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

            FormCard {
                SwitchRow(
                    label = stringResource(R.string.status_excused),
                    checked = isExcused,
                    onCheckedChange = onExcusedChange,
                    iconRes = R.drawable.ic_check
                )
            }

            OutlinedTextField(
                value = reason,
                onValueChange = onReasonChange,
                label = { Text(stringResource(R.string.label_reason_optional)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                colors = appOutlinedTextFieldColors(),
                shape = AppFieldShape
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDatePicker) {
        DatePicker(
            date = dateMillis,
            onDateSelected = {
                onDateChange(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

private fun formatAbsenceAddEditDate(millis: Long): String {
    return SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date(millis))
}
