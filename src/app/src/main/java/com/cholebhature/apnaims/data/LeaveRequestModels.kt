package com.cholebhature.apnaims.data

object LeaveApprovalStatus {
    const val PENDING_HOD = "PENDING_HOD"
    const val PENDING_ADMIN = "PENDING_ADMIN"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
}

data class LeaveRequestRecord(
    val requestId: String,
    val createdAt: Long,
    val employeeId: String,
    val employeeName: String,
    val leaveType: String,
    val fromDate: String,
    val toDate: String,
    val numberOfDays: Int,
    val reason: String,
    val supportingDocumentUri: String,
    val overallStatus: String = LeaveApprovalStatus.PENDING_HOD
)

fun LeaveRequestRecord.approveByHod(): LeaveRequestRecord {
    return if (overallStatus == LeaveApprovalStatus.PENDING_HOD) {
        copy(overallStatus = LeaveApprovalStatus.PENDING_ADMIN)
    } else {
        this
    }
}

fun LeaveRequestRecord.approveByAdmin(): LeaveRequestRecord {
    return if (overallStatus == LeaveApprovalStatus.PENDING_ADMIN) {
        copy(overallStatus = LeaveApprovalStatus.APPROVED)
    } else {
        this
    }
}

fun LeaveRequestRecord.reject(): LeaveRequestRecord {
    return if (overallStatus == LeaveApprovalStatus.APPROVED || overallStatus == LeaveApprovalStatus.REJECTED) {
        this
    } else {
        copy(overallStatus = LeaveApprovalStatus.REJECTED)
    }
}
