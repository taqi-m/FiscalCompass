package com.fiscal.compass.ui.screens.category

import com.fiscal.compass.core.common.util.TransactionType
import com.fiscal.compass.ui.model.CategoryUi


sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val message: String) : UiState()
    data class Error(val message: String) : UiState()
}

data class CategoryDialogState(
    val category: CategoryUi? = null
) {
    companion object {
        val Idle = CategoryDialogState()
    }
}


sealed class CategoriesDialog {
    object Hidden : CategoriesDialog()
    object AddCategory : CategoriesDialog()
    object EditCategory : CategoriesDialog()
    object DeleteCategory : CategoriesDialog()
}

data class CategoriesScreenState(
    val uiState: UiState = UiState.Idle,
    val categories: List<CategoryUi> = emptyList(),
    val transactionType: TransactionType = TransactionType.entries.first(),
    val currentDialog: CategoriesDialog = CategoriesDialog.Hidden,
    val dialogState: CategoryDialogState = CategoryDialogState.Idle
)


