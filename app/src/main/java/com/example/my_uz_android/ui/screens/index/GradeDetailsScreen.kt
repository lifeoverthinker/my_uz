package com.example.my_uz_android.ui.screens.index

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.my_uz_android.R
import com.example.my_uz_android.ui.components.DeleteConfirmationDialog
import com.example.my_uz_android.ui.screens.home.details.DetailsEmptyState
import com.example.my_uz_android.ui.screens.home.details.DetailsHeader
import com.example.my_uz_android.ui.screens.home.details.DetailsInfoRow
import com.example.my_uz_android.ui.screens.home.details.DetailsLoadingState
import com.example.my_uz_android.ui.screens.home.details.DetailsMenuActions
import com.example.my_uz_android.ui.screens.home.details.DetailsScaffold
import com.example.my_uz_android.ui.theme.getAppBackgroundColor
import com.example.my_uz_android.util.ClassTypeUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GradeDetailsScreenRoute(
    viewModel: GradeDetailsViewModel,
    onNavigateBack: () -> Unit,
    onEditGrade: (Int) -> Unit,
    onDuplicateGrade: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val grade = uiState.grade

    if (uiState.isLoading) {
        DetailsLoadingState()
        return
    }

    if (grade == null) {
        DetailsEmptyState(
            title = stringResource(R.string.grade_details_empty_title),
            description = stringResource(R.string.grade_details_empty_message)
        )
        return
    }

    val gradeText = when {
        grade.isPoints -> stringResource(
            R.string.grade_points_format,
            if (grade.grade % 1.0 == 0.0) grade.grade.toInt() else grade.grade
        )
        grade.grade == -1.0 -> stringResource(R.string.activity_plus)
        else -> grade.grade.toString()
    }

    GradeDetailsScreen(
        title = grade.description ?: if (grade.isPoints) stringResource(R.string.label_points) else stringResource(R.string.label_grade_single),
        dateMillis = grade.date,
        subjectName = grade.subjectName,
        classType = ClassTypeUtils.getFullName(grade.classType),
        gradeText = gradeText,
        isPointsOrActivity = grade.isPoints || grade.grade == -1.0,
        weightText = grade.weight.toString(),
        comment = grade.comment,
        onNavigateBack = onNavigateBack,
        onEditGrade = { onEditGrade(grade.id) },
        onDeleteGrade = { viewModel.deleteGrade(onSuccess = onNavigateBack) },
        onDuplicateClick = onDuplicateGrade
    )
}

@Composable
fun GradeDetailsScreen(
    title: String,
    dateMillis: Long,
    subjectName: String,
    classType: String,
    gradeText: String,
    isPointsOrActivity: Boolean,
    weightText: String?,
    comment: String?,
    onNavigateBack: () -> Unit,
    onEditGrade: () -> Unit,
    onDeleteGrade: () -> Unit,
    onDuplicateClick: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val gradeLabel = if (isPointsOrActivity) {
        stringResource(R.string.label_points_activity)
    } else {
        if (!weightText.isNullOrEmpty()) stringResource(R.string.grade_weight_format, weightText) else stringResource(R.string.label_grade_single)
    }

    DetailsScaffold(
        onBackClick = onNavigateBack,
        actions = {
            DetailsMenuActions(
                onEditClick = onEditGrade,
                onDuplicateClick = onDuplicateClick,
                onDeleteClick = { showDeleteDialog = true }
            )
        }
    ) {
        DetailsHeader(
            title = title,
            subtitle = formatGradeDetailsDate(dateMillis),
            squareColor = getAppBackgroundColor(5)
        )

        DetailsInfoRow(
            iconRes = R.drawable.ic_trophy,
            label = gradeLabel,
            value = gradeText,
            valueColor = MaterialTheme.colorScheme.primary,
            isValueHighlight = true
        )

        DetailsInfoRow(
            iconRes = R.drawable.ic_graduation_hat,
            label = stringResource(R.string.label_subject_details),
            value = subjectName
        )

        DetailsInfoRow(
            iconRes = R.drawable.ic_stand,
            label = stringResource(R.string.label_class_type_details),
            value = classType
        )

        if (!comment.isNullOrEmpty()) {
            DetailsInfoRow(
                iconRes = R.drawable.ic_menu_2,
                label = stringResource(R.string.label_comment),
                value = comment,
                isMultiline = true
            )
        }
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onConfirm = {
                onDeleteGrade()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false },
            itemType = stringResource(R.string.item_type_grade)
        )
    }
}

private fun formatGradeDetailsDate(timestamp: Long): String {
    return SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        .format(Date(timestamp))
        .replaceFirstChar { it.uppercase() }
}
