package com.fiscal.compass.ui.screens.transactionScreens.transactionDetails

import com.fiscal.compass.ui.model.CategoryUi
import com.fiscal.compass.ui.model.PersonUi
import com.fiscal.compass.ui.model.TransactionUi
import com.fiscal.compass.ui.screens.category.UiState

data class TransactionDetailsScreenState(
    val uiState: UiState = UiState.Idle,
    val transaction: TransactionUi? = null,
    val category: CategoryUi? = null,
    val person: PersonUi? = null,
    val showDeleteDialog: Boolean = false,
)
