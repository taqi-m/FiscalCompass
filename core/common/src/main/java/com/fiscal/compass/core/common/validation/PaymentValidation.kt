package com.fiscal.compass.core.common.validation

import kotlin.math.abs

/**
 * Validation utility for transaction payment tracking
 */
object PaymentValidation {

    /**
     * Validates that amountPaid does not exceed the total amount
     * @return Result.success(true) if valid, Result.failure with error message if invalid
     */
    fun validatePaymentAmount(amount: Double, amountPaid: Double): Result<Boolean> {
        return when {
            amountPaid < 0 -> Result.failure(
                IllegalArgumentException("Amount paid cannot be negative")
            )
            amountPaid > amount -> Result.failure(
                IllegalArgumentException("Amount paid ($amountPaid) cannot exceed total amount ($amount)")
            )
            else -> Result.success(true)
        }
    }

    /**
     * Validates income payment amount using primitive parameters
     */
    fun validateIncome(amount: Double, amountPaid: Double): Result<Boolean> {
        return validatePaymentAmount(amount, amountPaid)
    }

    /**
     * Validates expense payment amount using primitive parameters
     */
    fun validateExpense(amount: Double, amountPaid: Double): Result<Boolean> {
        return validatePaymentAmount(amount, amountPaid)
    }


    /**
     * Checks if an income is fully received
     */
    fun isFullyReceived(amount: Double, amountPaid: Double): Boolean {
        return amountPaid >= amount
    }

    /**
     * Checks if an expense is fully paid
     */
    fun isFullyPaid(amount: Double, amountPaid: Double): Boolean {
        return amountPaid >= amount
    }

    /**
     * Checks if an income has partial payment
     */
    fun isPartiallyReceived(amount: Double, amountPaid: Double): Boolean {
        return amountPaid > 0 && amountPaid < amount
    }

    /**
     * Checks if an expense has partial payment
     */
    fun isPartiallyPaid(amount: Double, amountPaid: Double): Boolean {
        return amountPaid > 0 && amountPaid < amount
    }

    /**
     * Gets the outstanding balance for an income
     */
    fun getOutstandingIncome(amount: Double, amountPaid: Double): Double {
        return amount - amountPaid
    }

    /**
     * Gets the outstanding balance for an expense
     */
    fun getOutstandingExpense(amount: Double, amountPaid: Double): Double {
        return amount - amountPaid
    }



    /**
     * Gets the payment completion percentage
     */
    fun getPaymentProgress(amount: Double, amountPaid: Double): Double {
        if (amount <= 0) return 0.0
        return (amountPaid / amount * 100).coerceIn(0.0, 100.0)
    }

    /**
     * Checks if payment is complete (allowing small floating point differences)
     */
    fun isPaymentComplete(amount: Double, amountPaid: Double, tolerance: Double = 0.01): Boolean {
        return abs(amount - amountPaid) <= tolerance
    }
}