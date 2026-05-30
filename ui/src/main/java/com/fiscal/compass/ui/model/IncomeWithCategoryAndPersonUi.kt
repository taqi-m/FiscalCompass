package com.fiscal.compass.ui.model

data class IncomeWithCategoryAndPersonUi(
    val income: IncomeUi,
    val category: CategoryUi?,
    val person: PersonUi?
)
