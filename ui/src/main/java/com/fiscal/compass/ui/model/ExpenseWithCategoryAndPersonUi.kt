package com.fiscal.compass.ui.model

data class ExpenseWithCategoryAndPersonUi(
    val expense: ExpenseUi,
    val category: CategoryUi?,
    val person: PersonUi?
)

