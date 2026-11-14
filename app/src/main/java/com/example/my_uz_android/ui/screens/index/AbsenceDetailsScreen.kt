package com.example.my_uz_android.ui.screens.index

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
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
import com.example.my_uz_android.util.ClassTypeUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AbsenceDetailsScreenRoute(
    viewModel: AbsenceDetailsViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDuplicateClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val absence = uiState.absence

    if (uiState.isLoading) {
        DetailsLoadingState()
        return
    }

    if (absence == null) {
        DetailsEmptyState(
            title = stringResource(R.string.absence_details_empty_title),
            description = stringResource(R.string.absence_details_empty_message)
        )
        return
    }

    AbsenceDetailsScreen(
        subjectName = absence.subjectName ?: stringResource(R.string.unknown_subject),
        classType = ClassTypeUtils.getFullName(absence.classType),
        dateMillis = absence.date,
        isExcused = absence.isExcused,
        reason = absence.description ?: "",
        onNavigateBack = onNavigateBack,
        onEditClick = { onEditClick(absence.id) },
        onDeleteClick = { viewModel.deleteAbsence(onSuccess = onNavigateBack) },
        onDuplicateClick = onDuplicateClick
    )
}

@Composable
fun AbsenceDetailsScreen(
    subjectName: String,
    classType: String,
    dateMillis: Long,
    isExcused: Boolean,
    reason: String,
    onNavigateBack: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDuplicateClick: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val statusText = if (isExcused) stringResource(R.string.status_excused) else stringResource(R.string.status_unexcused)
    val statusColor = if (isExcused) Color(0xFF388E3C) else MaterialTheme.colorScheme.error
    val statusIcon = if (isExcused) R.drawable.ic_check_circle_broken else R.drawable.ic_close

    DetailsScaffold(
        onBackClick = onNavigateBack,
        actions = {
            DetailsMenuActions(
                onEditClick = onEditClick,
                onDuplicateClick = onDuplicateClick,
                onDeleteClick = { showDeleteDialog = true }
            )
        }
    ) {
        DetailsHeader(
            title = subjectName,
            subtitle = formatAbsenceDetailsDate(dateMillis),
            squareColor = MaterialTheme.colorScheme.errorContainer
        )

        DetailsInfoRow(
            iconRes = statusIcon,
            label = stringResource(R.string.label_status_absence),
            value = statusText,
            valueColor = statusColor,
            iconTint = statusColor,
            isValueHighlight = true
        )

        DetailsInfoRow(
            iconRes = R.drawable.ic_stand,
            label = stringResource(R.string.label_type),
            value = classType
        )

        if (reason.isNotBlank()) {
            DetailsInfoRow(
                iconRes = R.drawable.ic_menu_2,
                label = stringResource(R.string.label_reason),
                value = reason,
                isMultiline = true
            )
        }
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onConfirm = {
                onDeleteClick()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false },
            itemType = stringResource(R.string.item_type_absence)
        )
    }
}

private fun formatAbsenceDetailsDate(timestamp: Long): String {
    return SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        .format(Date(timestamp))
        .replaceFirstChar { it.uppercase() }
}
