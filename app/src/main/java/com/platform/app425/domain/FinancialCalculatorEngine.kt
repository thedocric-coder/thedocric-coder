package com.platform.app425.domain

import kotlin.math.pow

data class InstallmentPlan(
    val totalAmount: Double,
    val downPayment: Double,
    val numberOfInstallments: Int,
    val monthlyInterestRate: Double,
    val installmentValue: Double,
    val totalPaid: Double,
    val totalInterest: Double
)

data class SurgicalEstimate(
    val procedureName: String,
    val hospitalFees: Double,
    val surgeonFees: Double,
    val anesthesiologistFees: Double,
    val materialCosts: Double,
    val totalCost: Double
)

class FinancialCalculatorEngine {

    fun calculateInstallmentPlan(
        totalAmount: Double,
        downPayment: Double,
        numberOfInstallments: Int,
        annualInterestRate: Double
    ): InstallmentPlan {
        val principal = (totalAmount - downPayment).coerceAtLeast(0.0)
        
        if (numberOfInstallments <= 0) {
            return InstallmentPlan(
                totalAmount = totalAmount,
                downPayment = downPayment,
                numberOfInstallments = 0,
                monthlyInterestRate = 0.0,
                installmentValue = principal,
                totalAmountPaidWithDownPayment = downPayment + principal,
                totalInterest = 0.0
            ) as InstallmentPlan // Fallback safety
        }

        val monthlyRate = (annualInterestRate / 100.0) / 12.0

        val installmentValue = if (monthlyRate == 0.0) {
            principal / numberOfInstallments
        } else {
            principal * (monthlyRate * (1.0 + monthlyRate).pow(numberOfInstallments.toDouble())) /
                    ((1.0 + monthlyRate).pow(numberOfInstallments.toDouble()) - 1.0)
        }

        val totalFinancedPaid = installmentValue * numberOfInstallments
        val totalPaid = totalFinancedPaid + downPayment
        val totalInterest = if (monthlyRate == 0.0) 0.0 else (totalFinancedPaid - principal)

        return InstallmentPlan(
            totalAmount = totalAmount,
            downPayment = downPayment,
            numberOfInstallments = numberOfInstallments,
            monthlyInterestRate = monthlyRate * 100.0,
            installmentValue = if (installmentValue.isNaN()) 0.0 else installmentValue,
            totalPaid = if (totalPaid.isNaN()) totalAmount else totalPaid,
            totalInterest = if (totalInterest.isNaN()) 0.0 else totalInterest
        )
    }

    fun estimateSurgicalCost(
        procedureType: String,
        baseHospitalFee: Double,
        complexityMultiplier: Double,
        riskMarginPercentage: Double
    ): SurgicalEstimate {
        val surgeon = baseHospitalFee * 1.5 * complexityMultiplier
        val anesthesiologist = baseHospitalFee * 0.6 * complexityMultiplier
        val materials = baseHospitalFee * 0.8 * complexityMultiplier
        val hospital = baseHospitalFee * complexityMultiplier

        val subtotal = hospital + surgeon + anesthesiologist + materials
        val riskMargin = subtotal * (riskMarginPercentage / 100.0)
        val grandTotal = subtotal + riskMargin

        return SurgicalEstimate(
            procedureName = procedureType,
            hospitalFees = hospital,
            surgeonFees = surgeon,
            anesthesiologistFees = anesthesiologist,
            materialCosts = materials,
            totalCost = grandTotal
        )
    }

    fun formatCurrency(value: Double): String {
        return String.format("R$ %.2f", value)
    }
}