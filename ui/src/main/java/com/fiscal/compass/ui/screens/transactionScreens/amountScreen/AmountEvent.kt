package com.fiscal.compass.ui.screens.transactionScreens.amountScreen

import com.fiscal.compass.ui.utils.AmountInputType

sealed class AmountEvent {
    data class OnAmountChange(val amount: Double, val inputType: AmountInputType = AmountInputType.TOTAL_AMOUNT) : AmountEvent()
    data class OnAmountPaidChange(val amountPaid: Double) : AmountEvent()
    object OnSaveClicked : AmountEvent()
}