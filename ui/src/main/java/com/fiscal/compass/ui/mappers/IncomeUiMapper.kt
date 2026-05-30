package com.fiscal.compass.ui.mappers

import com.fiscal.compass.domain.model.base.Income
import com.fiscal.compass.domain.model.IncomeFull
import com.fiscal.compass.core.common.util.DateTimeUtil
import com.fiscal.compass.core.common.validation.PaymentValidation
import com.fiscal.compass.ui.utilities.CurrencyFormater
import com.fiscal.compass.ui.model.IncomeUi
import com.fiscal.compass.ui.model.IncomeWithCategoryAndPersonUi

private const val DATE_FORMAT = "dd MM, yyyy"
private const val TIME_FORMAT = "HH:mm"

fun Income.toUi(): IncomeUi {
    val remainingAmount = amount - amountPaid
    val progress = PaymentValidation.getPaymentProgress(amount, amountPaid)
    val isFullyReceived =
        PaymentValidation.isFullyReceived(this.amount, this.amountPaid)

    return IncomeUi(
        incomeId = incomeId, // Now String type
        formatedAmount = CurrencyFormater.formatCurrency(amount),
        formatedAmountPaid = CurrencyFormater.formatCurrency(amountPaid),
        formatedRemainingAmount = CurrencyFormater.formatCurrency(remainingAmount),
        formatedDate = DateTimeUtil.formatDate(date, DATE_FORMAT),
        formatedTime = DateTimeUtil.formatTime(date, TIME_FORMAT),
        description = description,
        isFullyPaid = isFullyReceived,
        paymentProgressPercentage = progress.toInt()
    )
}

fun IncomeFull.toUi(): IncomeWithCategoryAndPersonUi {
    return IncomeWithCategoryAndPersonUi(
        income = income.toUi(),
        category = category?.toUi(),
        person = person?.toUi()
    )
}

