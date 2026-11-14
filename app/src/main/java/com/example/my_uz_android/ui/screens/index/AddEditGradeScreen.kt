package com.example.my_uz_android.ui.screens.index

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.my_uz_android.ui.components.appOutlinedTextFieldColors
import com.example.my_uz_android.util.ClassTypeUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AddEditGradeScreenRoute(
    viewModel: AddEditGradeViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaved by viewModel.isSaved.collectAsStateWithLifecycle()

    LaunchedEffect(isSaved) {
        if (isSaved) onNavigateBack()
    }

    var selectedQuickType by remember { mutableStateOf("") }

    val appGradeType = when (uiState.gradeType) {
        GradeType.STANDARD -> AppGradeType.SCALE
        GradeType.POINTS -> AppGradeType.POINTS
        GradeType.ACTIVITY -> AppGradeType.ACTIVITY
        GradeType.CUSTOM -> AppGradeType.SCALE
    }

    val subjectsList = uiState.availableSubjects.map { it.first }
    val classTypesList = uiState.availableSubjects
        .find { it.first == uiState.subjectName }
        ?.second
        .orEmpty()

    AddEditGradeScreen(
        isEditMode = uiState.gradeId > 0,
        selectedQuickType = selectedQuickType,
        onQuickTypeSelect = { type ->
            selectedQuickType = type
            viewModel.updateDescription(type)
            if (type.lowercase() == "aktywność" || type.lowercase() == "activity") {
                viewModel.updateGradeType(GradeType.ACTIVITY)
            }
        },
        gradeType = appGradeType,
        onGradeTypeChange = { newType ->
            val mappedType = when (newType) {
                AppGradeType.SCALE -> GradeType.STANDARD
                AppGradeType.POINTS -> GradeType.POINTS
                AppGradeType.ACTIVITY -> GradeType.ACTIVITY
            }
            viewModel.updateGradeType(mappedType)
        },
        gradeValue = uiState.gradeValue?.toString() ?: "5.0",
        onGradeValueChange = { viewModel.updateGradeValue(it.toDoubleOrNull()) },
        pointsScored = uiState.customGradeValue,
        onPointsScoredChange = viewModel::updateCustomGradeValue,
        activityCount = uiState.customGradeValue.toIntOrNull() ?: 1,
        onActivityCountChange = { viewModel.updateCustomGradeValue(it.toString()) },
        weight = uiState.weight,
        onWeightChange = viewModel::updateWeight,
        selectedSubject = uiState.subjectName ?: "",
        onSubjectChange = { newSubject ->
            viewModel.updateSubjectName(newSubject)
            viewModel.updateClassType("")
        },
        subjectsList = subjectsList,
        selectedClassType = uiState.classType ?: "",
        onClassTypeChange = viewModel::updateClassType,
        classTypesList = classTypesList,
        selectedDateMillis = uiState.date,
        onDateChange = viewModel::updateDate,
        title = uiState.description,
        onTitleChange = viewModel::updateDescription,
        comment = uiState.comment,
        onCommentChange = viewModel::updateComment,
        onSaveClick = viewModel::saveGrade,
        onBackClick = onNavigateBack
    )
}

enum class AppGradeType {
    SCALE, POINTS, ACTIVITY
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditGradeScreen(
    isEditMode: Boolean,
    selectedQuickType: String,
    onQuickTypeSelect: (String) -> Unit,
    gradeType: AppGradeType,
    onGradeTypeChange: (AppGradeType) -> Unit,
    gradeValue: String,
    onGradeValueChange: (String) -> Unit,
    pointsScored: String,
    onPointsScoredChange: (String) -> Unit,
    activityCount: Int,
    onActivityCountChange: (Int) -> Unit,
    weight: String,
    onWeightChange: (String) -> Unit,
    selectedSubject: String,
    onSubjectChange: (String) -> Unit,
    subjectsList: List<String>,
    selectedClassType: String,
    onClassTypeChange: (String) -> Unit,
    classTypesList: List<String>,
    selectedDateMillis: Long?,
    onDateChange: (Long) -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    comment: String,
    onCommentChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val activityTypeLabel = stringResource(R.string.chip_activity)

    SheetSurface(
        title = if (isEditMode) stringResource(R.string.edit_entry) else stringResource(R.string.add_grade_points),
        onCloseClick = onBackClick,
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
                    stringResource(R.string.chip_oral_answer),
                    stringResource(R.string.chip_report),
                    activityTypeLabel,
                    stringResource(R.string.chip_other)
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
                label = { Text(stringResource(R.string.label_title_field)) },
                placeholder = { Text(stringResource(R.string.placeholder_grade_title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = appOutlinedTextFieldColors(),
                shape = AppFieldShape
            )

            ClickableFieldRow(
                label = stringResource(R.string.label_date_received),
                value = formatGradeAddEditDate(selectedDateMillis) ?: stringResource(R.string.select_date),
                iconRes = R.drawable.ic_calendar,
                onClick = { showDatePicker = true }
            )

            AppDropdownMenu(
                label = stringResource(R.string.label_subject_field),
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = gradeType == AppGradeType.SCALE,
                            onClick = { onGradeTypeChange(AppGradeType.SCALE) },
                            shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
                        ) { Text(stringResource(R.string.grade_scale)) }

                        SegmentedButton(
                            selected = gradeType == AppGradeType.POINTS,
                            onClick = { onGradeTypeChange(AppGradeType.POINTS) },
                            shape = RoundedCornerShape(0.dp)
                        ) { Text(stringResource(R.string.grade_points)) }

                        SegmentedButton(
                            selected = gradeType == AppGradeType.ACTIVITY,
                            onClick = {
                                onGradeTypeChange(AppGradeType.ACTIVITY)
                                onQuickTypeSelect(activityTypeLabel)
                            },
                            shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
                        ) { Text(stringResource(R.string.grade_activity)) }
                    }

                    when (gradeType) {
                        AppGradeType.SCALE -> {
                            val gradeOptions = listOf("5.0", "4.5", "4.0", "3.5", "3.0", "2.5", "2.0")
                            AppDropdownMenu(
                                label = stringResource(R.string.label_grade_value),
                                selectedOption = gradeValue,
                                options = gradeOptions,
                                onOptionSelected = onGradeValueChange
                            )
                        }

                        AppGradeType.POINTS -> {
                            OutlinedTextField(
                                value = pointsScored,
                                onValueChange = onPointsScoredChange,
                                label = { Text(stringResource(R.string.label_points_count)) },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = appOutlinedTextFieldColors(),
                                shape = AppFieldShape
                            )
                        }

                        AppGradeType.ACTIVITY -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledIconButton(
                                    onClick = { if (activityCount > 0) onActivityCountChange(activityCount - 1) },
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_minus),
                                        contentDescription = stringResource(R.string.grade_activity_decrease),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Text(
                                    text = activityCount.toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.padding(horizontal = 32.dp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                FilledIconButton(
                                    onClick = { onActivityCountChange(activityCount + 1) },
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_plus),
                                        contentDescription = stringResource(R.string.grade_activity_increase),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = gradeType == AppGradeType.SCALE,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        OutlinedTextField(
                            value = weight,
                            onValueChange = onWeightChange,
                            label = { Text(stringResource(R.string.label_weight_field)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(
                                    painterResource(R.drawable.ic_scales),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            colors = appOutlinedTextFieldColors(),
                            shape = AppFieldShape
                        )
                    }
                }
            }

            OutlinedTextField(
                value = comment,
                onValueChange = onCommentChange,
                label = { Text(stringResource(R.string.label_comment_field)) },
                placeholder = { Text(stringResource(R.string.placeholder_grade_comment)) },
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

    if (showDatePicker) {
        DatePicker(
            date = selectedDateMillis ?: System.currentTimeMillis(),
            onDateSelected = {
                onDateChange(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

private fun formatGradeAddEditDate(millis: Long?): String? {
    if (millis == null) return null
    return SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        .format(Date(millis))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}
