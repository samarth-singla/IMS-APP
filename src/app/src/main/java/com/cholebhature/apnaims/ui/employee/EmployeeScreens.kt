package com.cholebhature.apnaims.ui.employee

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.gestures.detectTapGestures
import com.cholebhature.apnaims.data.AdmissionRecord
import com.cholebhature.apnaims.data.EmployeeRecord
import com.cholebhature.apnaims.data.LeaveApprovalStatus
import com.cholebhature.apnaims.data.LeaveRequestRecord
import com.cholebhature.apnaims.data.PayrollDecision
import com.cholebhature.apnaims.data.PayrollStatus
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class EmployeeLeaveFormData(
    val leaveType: String = "Annual Leave",
    val fromDate: String = "",
    val toDate: String = "",
    val numberOfDays: String = "",
    val reason: String = "",
    val supportingDocumentUri: String = ""
)

data class EmployeePayslipUi(
    val id: String,
    val monthLabel: String,
    val paidOnLabel: String,
    val basicSalary: Int,
    val allowances: Int,
    val deductions: Int,
    val payrollStatus: PayrollStatus = PayrollStatus.PENDING,
    val rejectionReason: String = ""
) {
    val netPay: Int
        get() = basicSalary + allowances - deductions
}

@Composable
fun EmployeeDashboardScreen(
    employee: EmployeeRecord?,
    leaveRequests: List<LeaveRequestRecord>,
    payrollDecision: PayrollDecision?,
    modifier: Modifier = Modifier,
    onSignOut: () -> Unit,
    onOpenPayslips: () -> Unit,
    onOpenApplyLeave: () -> Unit,
    onOpenLeaveHistory: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val employeeId = employee?.employeeId.orEmpty()
    val myRequests = leaveRequests.filter { it.employeeId == employeeId }
    val latestLeaveRequest = myRequests.maxByOrNull { it.createdAt }
    val approvedLeaves = myRequests.count { it.overallStatus == LeaveApprovalStatus.APPROVED }
    val currentPayslipDecision = payrollDecision ?: PayrollDecision()
    val (payslipBadge, payslipBg, payslipFg, payslipSubtitle) = when (currentPayslipDecision.status) {
        PayrollStatus.APPROVED -> Quad("Approved", Color(0xFFD7F2E2), Color(0xFF1C8F54), "Approved by admin")
        PayrollStatus.REJECTED -> Quad(
            "Rejected",
            Color(0xFFF8D7D7),
            Color(0xFFBE3A3A),
            if (currentPayslipDecision.rejectionReason.isBlank()) "Rejected by admin"
            else "Reason: ${currentPayslipDecision.rejectionReason}"
        )
        PayrollStatus.PENDING -> Quad("Pending", Color(0xFFFFEBC4), Color(0xFFB06A00), "Awaiting admin approval")
    }
    val (leaveSubtitle, leaveBadge, leaveBadgeBg, leaveBadgeFg) = when (latestLeaveRequest?.overallStatus) {
        LeaveApprovalStatus.PENDING_HOD -> Quad("Awaiting HOD approval", "Pending", Color(0xFFFFEBC4), Color(0xFFB06A00))
        LeaveApprovalStatus.PENDING_ADMIN -> Quad("Awaiting Admin approval", "Pending", Color(0xFFFFEBC4), Color(0xFFB06A00))
        LeaveApprovalStatus.APPROVED -> Quad("Approved", "Approved", Color(0xFFD7F2E2), Color(0xFF1C8F54))
        LeaveApprovalStatus.REJECTED -> Quad("Rejected", "Rejected", Color(0xFFF8D7D7), Color(0xFFBE3A3A))
        else -> Quad("No requests yet", "None", Color(0xFFE5E7EB), Color(0xFF6B7280))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Scholar Slate", color = Color(0xFF3A4D63), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onSignOut, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF454B56))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF4B617A), RoundedCornerShape(6.dp))
                .padding(14.dp)
        ) {
            Column {
                Text("DASHBOARD", color = Color(0xFFAFC0D2), fontSize = 10.sp, letterSpacing = 1.sp)
                Text(
                    "Welcome, ${employee?.fullName?.ifBlank { "Employee" } ?: "Employee"}",
                    color = Color.White,
                    fontSize = 30.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Badge, contentDescription = null, tint = Color(0xFFE3ECF7), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Employee ID: ${employee?.employeeId?.ifBlank { "NA" } ?: "NA"}",
                        color = Color(0xFFD8E3EE),
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            EmployeeStatCard(
                title = "${12 + approvedLeaves} days",
                subtitle = "Leave Balance",
                icon = Icons.Outlined.CalendarMonth,
                modifier = Modifier.weight(1f)
            )
            EmployeeStatCard(
                title = "${SimpleDateFormat("MMM dd", Locale.US).format(Date())}",
                subtitle = "Next Payslip",
                icon = Icons.Outlined.Event,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Quick Access", color = Color(0xFF2D323A), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            EmployeeActionCard(
                icon = Icons.Outlined.Description,
                label = "My Payslips",
                modifier = Modifier.weight(1f),
                onClick = onOpenPayslips
            )
            EmployeeActionCard(
                icon = Icons.Outlined.FileUpload,
                label = "Apply Leave",
                modifier = Modifier.weight(1f),
                onClick = onOpenApplyLeave
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            EmployeeActionCard(
                icon = Icons.Outlined.WorkHistory,
                label = "Leave History",
                modifier = Modifier.weight(1f),
                onClick = onOpenLeaveHistory
            )
            EmployeeActionCard(
                icon = Icons.Outlined.Person,
                label = "My Profile",
                modifier = Modifier.weight(1f),
                onClick = onOpenProfile
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Recent Activity", color = Color(0xFF2D323A), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        ActivityRow(
            title = "Current Month Payslip",
            subtitle = payslipSubtitle,
            badge = payslipBadge,
            badgeBg = payslipBg,
            badgeFg = payslipFg
        )
        Spacer(modifier = Modifier.height(8.dp))
        ActivityRow(
            title = "Annual Leave Request",
            subtitle = leaveSubtitle,
            badge = leaveBadge,
            badgeBg = leaveBadgeBg,
            badgeFg = leaveBadgeFg
        )
    }
}

@Composable
fun EmployeePayslipsScreen(
    employee: EmployeeRecord?,
    payslips: List<EmployeePayslipUi>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onViewDetails: (EmployeePayslipUi) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF3F4651))
            }
            Text("My Payslips", color = Color(0xFF303640), fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Select Period", color = Color(0xFF7A818D), fontSize = 11.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEDEEF1), RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Text("All Months", color = Color(0xFF3F4651), fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (payslips.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEDEEF1), RoundedCornerShape(4.dp))
                    .padding(16.dp)
            ) {
                Text("No payslips available.", color = Color(0xFF6F7580))
            }
        }

        payslips.forEach { payslip ->
            val (statusLabel, statusBg, statusFg) = when (payslip.payrollStatus) {
                PayrollStatus.APPROVED -> Triple("APPROVED", Color(0xFFD7F2E2), Color(0xFF1C8F54))
                PayrollStatus.REJECTED -> Triple("REJECTED", Color(0xFFF8D7D7), Color(0xFFBE3A3A))
                PayrollStatus.PENDING -> Triple("PENDING", Color(0xFFFFEBC4), Color(0xFFB06A00))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(Color.White, RoundedCornerShape(6.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(payslip.monthLabel, color = Color(0xFF2A3039), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.weight(1f))
                        StatusPill(statusLabel, bg = statusBg, fg = statusFg)
                    }

                    Text(payslip.paidOnLabel, color = Color(0xFF848B97), fontSize = 11.sp)
                    if (payslip.payrollStatus == PayrollStatus.REJECTED && payslip.rejectionReason.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Reason: ${payslip.rejectionReason}", color = Color(0xFF9A3232), fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    PayRow("Basic Salary", formatMoney(payslip.basicSalary), positive = true)
                    PayRow("Allowances", formatMoney(payslip.allowances), positive = true)
                    PayRow("Deductions", "-${formatMoney(payslip.deductions)}", positive = false)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row {
                        Text("Net Pay", color = Color(0xFF2C313A), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(formatMoney(payslip.netPay), color = Color(0xFF11151D), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { onViewDetails(payslip) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D6178)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Details", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (employee == null) {
            Text("No employee data found. Please add employees from HR first.", color = Color(0xFF8B2E2E), fontSize = 12.sp)
        }
    }
}

@Composable
fun EmployeePayslipDetailsScreen(
    payslip: EmployeePayslipUi,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(payslip.monthLabel, color = Color(0xFF2B323D), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .background(Color(0xFF4D6178), RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Refresh", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val (statusLabel, statusBg, statusFg) = when (payslip.payrollStatus) {
            PayrollStatus.APPROVED -> Triple("APPROVED", Color(0xFFD7F2E2), Color(0xFF1C8F54))
            PayrollStatus.REJECTED -> Triple("REJECTED", Color(0xFFF8D7D7), Color(0xFFBE3A3A))
            PayrollStatus.PENDING -> Triple("PENDING", Color(0xFFFFEBC4), Color(0xFFB06A00))
        }
        StatusPill(statusLabel, statusBg, statusFg)
        if (payslip.payrollStatus == PayrollStatus.REJECTED && payslip.rejectionReason.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Reason: ${payslip.rejectionReason}", color = Color(0xFF9A3232), fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        BreakdownItem("Basic Salary", "Earnings", payslip.basicSalary, positive = true)
        Spacer(modifier = Modifier.height(8.dp))
        BreakdownItem("House Rent Allowance", "Allowance", payslip.allowances, positive = true)
        Spacer(modifier = Modifier.height(8.dp))
        BreakdownItem("Transport Allowance", "Allowance", payslip.allowances / 2, positive = true)
        Spacer(modifier = Modifier.height(8.dp))
        BreakdownItem("Tax & Deductions", "Utilities", payslip.deductions, positive = false)

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D6178)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Download PDF", color = Color.White, fontSize = 12.sp)
                }
            }

            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEDEEF1)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Close", color = Color(0xFF2D333D), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun EmployeeApplyLeaveScreen(
    employee: EmployeeRecord?,
    formData: EmployeeLeaveFormData,
    modifier: Modifier = Modifier,
    onFormChange: (EmployeeLeaveFormData) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    val context = LocalContext.current
    var showConfirmDialog by remember { mutableStateOf(false) }
    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
            }
            onFormChange(formData.copy(supportingDocumentUri = uri.toString()))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF3F4651))
            }
            Text("Apply for Leave", color = Color(0xFF2F3640), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LeaveQuotaCard("12", "Annual", Modifier.weight(1f))
            LeaveQuotaCard("05", "Sick", Modifier.weight(1f))
            LeaveQuotaCard("03", "Casual", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        EmployeeInput("Leave Type", "Annual Leave", formData.leaveType) {
            onFormChange(formData.copy(leaveType = it))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                EmployeeDateInput("From Date", "DD-MM-YYYY", formData.fromDate) {
                    onFormChange(formData.copy(fromDate = it))
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                EmployeeDateInput("To Date", "DD-MM-YYYY", formData.toDate) {
                    onFormChange(formData.copy(toDate = it))
                }
            }
        }

        EmployeeInput("Number of Days", "0", formData.numberOfDays) {
            onFormChange(formData.copy(numberOfDays = it.filter { c -> c.isDigit() }))
        }

        Text("Reason *", color = Color(0xFF5D6471), fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, bottom = 5.dp))
        OutlinedTextField(
            value = formData.reason,
            onValueChange = { onFormChange(formData.copy(reason = it)) },
            minLines = 4,
            placeholder = { Text("Briefly describe the reason for your leave...", color = Color(0xFFA2A8B4), fontSize = 12.sp) },
            shape = RoundedCornerShape(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFFDDE2EA),
                unfocusedBorderColor = Color(0xFFDDE2EA)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Supporting Document", color = Color(0xFF5D6471), fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp, bottom = 5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(4.dp))
                .border(1.dp, Color(0xFFDDE2EA), RoundedCornerShape(4.dp))
                .clickable { docPicker.launch("*/*") }
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.Article, contentDescription = null, tint = Color(0xFF707785))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    if (formData.supportingDocumentUri.isBlank()) "Upload File (PDF, JPG)" else "File selected",
                    color = Color(0xFF69707C),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFECEFF4), RoundedCornerShape(4.dp))
                .padding(10.dp)
        ) {
            Text(
                "Approval Process: Your request will be routed to HOD first. After HOD approval, Admin gives final approval.",
                color = Color(0xFF59606D),
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { showConfirmDialog = true },
            enabled = employee != null,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D6178), disabledContainerColor = Color(0xFF98A4B4)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Submit Request", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Outlined.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
            }
        }

        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = { Text("Confirm Leave Request", color = Color(0xFF1F2937)) },
                text = { Text("Are you sure you want to apply for leave?", color = Color(0xFF4B5563)) },
                confirmButton = {
                    TextButton(onClick = {
                        showConfirmDialog = false
                        onSubmit()
                    }) {
                        Text("Yes, Submit", color = Color(0xFF2D5FB8), fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) {
                        Text("Cancel", color = Color(0xFF6B7280))
                    }
                },
                containerColor = Color.White
            )
        }
    }
}

private enum class LeaveHistoryFilter {
    ALL,
    PENDING,
    APPROVED,
    REJECTED
}

@Composable
fun EmployeeLeaveHistoryScreen(
    employee: EmployeeRecord?,
    leaveRequests: List<LeaveRequestRecord>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var filter by remember { mutableStateOf(LeaveHistoryFilter.ALL) }

    val myRequests = leaveRequests.filter { it.employeeId == employee?.employeeId }
    val filtered = myRequests.filter {
        when (filter) {
            LeaveHistoryFilter.ALL -> true
            LeaveHistoryFilter.PENDING -> it.overallStatus == LeaveApprovalStatus.PENDING_HOD || it.overallStatus == LeaveApprovalStatus.PENDING_ADMIN
            LeaveHistoryFilter.APPROVED -> it.overallStatus == LeaveApprovalStatus.APPROVED
            LeaveHistoryFilter.REJECTED -> it.overallStatus == LeaveApprovalStatus.REJECTED
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF3F4651))
            }
            Text("Leave Requests", color = Color(0xFF2F3640), fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.Search, contentDescription = null, tint = Color(0xFF5D6471), modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(
                LeaveHistoryFilter.ALL to "All",
                LeaveHistoryFilter.PENDING to "Pending",
                LeaveHistoryFilter.APPROVED to "Approved",
                LeaveHistoryFilter.REJECTED to "Rejected"
            ).forEach { (value, label) ->
                val selected = filter == value
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Color(0xFF4D6178) else Color(0xFFEDEEF1),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { filter = value }
                        .padding(horizontal = 18.dp, vertical = 9.dp)
                ) {
                    Text(
                        label,
                        color = if (selected) Color.White else Color(0xFF606773),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .padding(14.dp)
            ) {
                Text("No leave requests found.", color = Color(0xFF68707D))
            }
        }

        filtered.forEach { request ->
            val (statusLabel, statusBg, statusFg) = when (request.overallStatus) {
                LeaveApprovalStatus.APPROVED -> Triple("APPROVED", Color(0xFFD7F2E2), Color(0xFF1C8F54))
                LeaveApprovalStatus.REJECTED -> Triple("REJECTED", Color(0xFFF8D7D7), Color(0xFFBE3A3A))
                LeaveApprovalStatus.PENDING_ADMIN -> Triple("PENDING", Color(0xFFD9E4F4), Color(0xFF486189))
                else -> Triple("PENDING", Color(0xFFD9E4F4), Color(0xFF486189))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(request.leaveType, color = Color(0xFF2F3640), fontWeight = FontWeight.Bold, fontSize = 28.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        StatusPill(statusLabel, statusBg, statusFg)
                    }
                    Text("Duration: ${request.numberOfDays} days", color = Color(0xFF6A707A), fontSize = 20.sp)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("FROM", color = Color(0xFF949AA5), fontSize = 12.sp, letterSpacing = 0.8.sp)
                            Text(request.fromDate, color = Color(0xFF4A515C), fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TO", color = Color(0xFF949AA5), fontSize = 12.sp, letterSpacing = 0.8.sp)
                            Text(request.toDate, color = Color(0xFF4A515C), fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F2F4), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            "Reason: ${request.reason}",
                            color = Color(0xFF5F6672),
                            fontSize = 16.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeMyProfileScreen(
    employee: EmployeeRecord?,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val displayName = employee?.fullName?.ifBlank { "Employee" } ?: "Employee"
    val fields = buildEmployeeProfileFields(employee)

    CommonMyProfileScreen(
        displayName = displayName,
        photoUri = employee?.photoUri.orEmpty(),
        fields = fields,
        modifier = modifier,
        onBack = onBack
    )
}

@Composable
fun StudentMyProfileScreen(
    student: AdmissionRecord?,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val displayName = student?.fullName?.ifBlank { "Student" } ?: "Student"
    val fields = buildStudentProfileFields(student)

    CommonMyProfileScreen(
        displayName = displayName,
        photoUri = student?.photoUri.orEmpty(),
        fields = fields,
        modifier = modifier,
        onBack = onBack
    )
}

@Composable
private fun CommonMyProfileScreen(
    displayName: String,
    photoUri: String,
    fields: List<ProfileField>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF3F4651))
            }
            Text("Profile", color = Color(0xFF2F3640), fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (photoUri.isNotBlank()) {
            AsyncImage(
                model = Uri.parse(photoUri),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(46.dp))
                    .background(Color(0xFFD9E2EF), RoundedCornerShape(46.dp))
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .background(Color(0xFFD9E2EF), RoundedCornerShape(46.dp))
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Person, contentDescription = null, tint = Color(0xFF4E6079), modifier = Modifier.size(48.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "EDIT",
            color = Color(0xFF5A6D87),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        ProfileSectionRow(
            icon = Icons.Outlined.Person,
            title = "NAME",
            value = displayName,
            subtext = ""
        )

        fields.forEach { field ->
            Spacer(modifier = Modifier.height(14.dp))
            ProfileSectionRow(
                icon = field.icon,
                title = field.title,
                value = field.value,
                subtext = field.subtext
            )
        }

        if (fields.isEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                "No additional profile details available.",
                color = Color(0xFF6B7280),
                fontSize = 14.sp
            )
        }
    }
}

private data class ProfileField(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val value: String,
    val subtext: String = ""
)

private fun buildEmployeeProfileFields(employee: EmployeeRecord?): List<ProfileField> {
    if (employee == null) return emptyList()

    val list = mutableListOf<ProfileField>()

    if (employee.designation.isNotBlank() || employee.department.isNotBlank()) {
        val role = listOf(employee.designation, employee.department)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        list += ProfileField(Icons.Outlined.Info, "ROLE", role)
    }
    if (employee.phone.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Phone, "PHONE", employee.phone)
    }
    if (employee.email.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Link, "EMAIL", employee.email)
    }
    if (employee.employeeId.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Badge, "EMPLOYEE ID", employee.employeeId)
    }

    return list
}

private fun buildStudentProfileFields(student: AdmissionRecord?): List<ProfileField> {
    if (student == null) return emptyList()

    val list = mutableListOf<ProfileField>()

    if (student.uniqueId.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Badge, "STUDENT ID", student.uniqueId)
    }
    if (student.studentStatus.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Info, "STATUS", student.studentStatus)
    }
    if (student.course.isNotBlank() || student.batch.isNotBlank()) {
        val academic = listOf(student.course, student.batch)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        list += ProfileField(Icons.Outlined.Info, "ACADEMICS", academic)
    }
    if (student.preferredSubject.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Info, "PREFERRED SUBJECT", student.preferredSubject)
    }
    if (student.guardianPhone.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Phone, "GUARDIAN PHONE", student.guardianPhone)
    }
    if (student.guardianEmail.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Link, "GUARDIAN EMAIL", student.guardianEmail)
    }
    if (student.schoolCollegeName.isNotBlank()) {
        list += ProfileField(Icons.Outlined.Info, "PREVIOUS SCHOOL", student.schoolCollegeName)
    }

    return list
}

fun buildEmployeePayslips(employee: EmployeeRecord?, currentMonthDecision: PayrollDecision?): List<EmployeePayslipUi> {
    if (employee == null) return emptyList()

    val currentMonth = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
    val prevMonth1 = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
    val prevMonth2 = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -2) }

    val monthLabelFormatter = SimpleDateFormat("MMMM yyyy", Locale.US)
    val paidOnFormatter = SimpleDateFormat("dd MMM yyyy", Locale.US)

    val monthDecision = currentMonthDecision ?: PayrollDecision()
    val currentMonthPaidLabel = when (monthDecision.status) {
        PayrollStatus.APPROVED -> "Paid on ${paidOnFormatter.format(currentMonth.time)}"
        PayrollStatus.REJECTED -> "Rejected by Admin"
        PayrollStatus.PENDING -> "Awaiting approval"
    }

    val basic = parseIntCurrency(employee.basicSalary).coerceAtLeast(20000)
    val allowanceBase = parseIntCurrency(employee.allowances).coerceAtLeast((basic * 0.12f).toInt())
    val deductionBase = parseIntCurrency(employee.deductions).coerceAtLeast((basic * 0.06f).toInt())

    return listOf(
        EmployeePayslipUi(
            id = "${employee.employeeId}-${SimpleDateFormat("yyyy-MM", Locale.US).format(currentMonth.time)}",
            monthLabel = monthLabelFormatter.format(currentMonth.time),
            paidOnLabel = currentMonthPaidLabel,
            basicSalary = basic,
            allowances = allowanceBase,
            deductions = deductionBase,
            payrollStatus = monthDecision.status,
            rejectionReason = monthDecision.rejectionReason
        ),
        EmployeePayslipUi(
            id = "${employee.employeeId}-${SimpleDateFormat("yyyy-MM", Locale.US).format(prevMonth1.time)}",
            monthLabel = monthLabelFormatter.format(prevMonth1.time),
            paidOnLabel = "Paid on ${paidOnFormatter.format(prevMonth1.time)}",
            basicSalary = basic,
            allowances = (allowanceBase * 0.85f).toInt(),
            deductions = (deductionBase * 0.9f).toInt(),
            payrollStatus = PayrollStatus.APPROVED
        ),
        EmployeePayslipUi(
            id = "${employee.employeeId}-${SimpleDateFormat("yyyy-MM", Locale.US).format(prevMonth2.time)}",
            monthLabel = monthLabelFormatter.format(prevMonth2.time),
            paidOnLabel = "Paid on ${paidOnFormatter.format(prevMonth2.time)}",
            basicSalary = basic,
            allowances = (allowanceBase * 0.95f).toInt(),
            deductions = (deductionBase * 1.05f).toInt(),
            payrollStatus = PayrollStatus.APPROVED
        )
    )
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun parseIntCurrency(value: String): Int {
    val digits = value.filter { it.isDigit() }
    return digits.toIntOrNull() ?: 0
}

private fun formatMoney(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "US"))
    return "$${formatter.format(amount.toLong())}"
}

@Composable
private fun EmployeeStatCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFFEDEFF2), RoundedCornerShape(6.dp))
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = Color(0xFF6C7280), modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, color = Color(0xFF2F353E), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = Color(0xFF757C87), fontSize = 11.sp)
        }
    }
}

@Composable
private fun EmployeeActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(Color(0xFFEDEFF2), RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = Color(0xFF5E6673), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, color = Color(0xFF2B3139), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ActivityRow(
    title: String,
    subtitle: String,
    badge: String,
    badgeBg: Color,
    badgeFg: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(6.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Check, contentDescription = null, tint = Color(0xFF677080), modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color(0xFF2F353E), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(subtitle, color = Color(0xFF757C87), fontSize = 11.sp)
        }
        StatusPill(badge, badgeBg, badgeFg)
    }
}

@Composable
private fun StatusPill(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PayRow(label: String, value: String, positive: Boolean) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, color = Color(0xFF757C87), fontSize = 12.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(value, color = if (positive) Color(0xFF2E3540) else Color(0xFFAE2F2F), fontSize = 12.sp)
    }
}

@Composable
private fun BreakdownItem(
    title: String,
    tag: String,
    amount: Int,
    positive: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(6.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Color(0xFFD9E2EF), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(title.take(2).uppercase(), color = Color(0xFF415064), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color(0xFF2B313A), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(tag.uppercase(), color = Color(0xFF5A8366), fontSize = 9.sp)
        }

        val prefix = if (positive) "+" else "-"
        Text(
            "$prefix${formatMoney(amount)}",
            color = if (positive) Color(0xFF2E4B39) else Color(0xFFAA3A3A),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun EmployeeInput(
    label: String,
    placeholder: String,
    value: String,
    onChange: (String) -> Unit
) {
    Text(label, color = Color(0xFF5D6471), fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, bottom = 5.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        placeholder = { Text(placeholder, color = Color(0xFFA2A8B4), fontSize = 12.sp) },
        shape = RoundedCornerShape(4.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Color(0xFFDDE2EA),
            unfocusedBorderColor = Color(0xFFDDE2EA)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun EmployeeDateInput(
    label: String,
    placeholder: String,
    value: String,
    onChange: (String) -> Unit
) {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    val formatter = remember { SimpleDateFormat("dd-MM-yyyy", Locale.US) }
    val openPicker = {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                onChange(formatter.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Text(label, color = Color(0xFF5D6471), fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, bottom = 5.dp))
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        placeholder = { Text(placeholder, color = Color(0xFFA2A8B4), fontSize = 12.sp) },
        trailingIcon = {
            IconButton(onClick = openPicker) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Color(0xFF7E8592))
            }
        },
        shape = RoundedCornerShape(4.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Color(0xFFDDE2EA),
            unfocusedBorderColor = Color(0xFFDDE2EA)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { openPicker() })
            }
    )
}

@Composable
private fun LeaveQuotaCard(number: String, type: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color(0xFFEDEEF1), RoundedCornerShape(4.dp))
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(number, color = Color(0xFF334256), fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(type, color = Color(0xFF6C7481), fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProfileSectionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    subtext: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(Color(0xFFE8EDF4), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF58708F), modifier = Modifier.size(16.dp))
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(title, color = Color(0xFF7B8390), fontSize = 11.sp, letterSpacing = 0.8.sp)
            Text(value, color = Color(0xFF2F3640), fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 24.sp)
            if (subtext.isNotBlank()) {
                Text(subtext, color = Color(0xFF6B7280), fontSize = 14.sp, lineHeight = 18.sp)
            }
        }
    }
}
