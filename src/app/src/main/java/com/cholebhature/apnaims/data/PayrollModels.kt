package com.cholebhature.apnaims.data

enum class PayrollStatus {
    PENDING,
    APPROVED,
    REJECTED
}

data class PayrollDecision(
    val status: PayrollStatus = PayrollStatus.PENDING,
    val rejectionReason: String = ""
)
