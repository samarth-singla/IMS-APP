package com.cholebhature.apnaims.ui.hr

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cholebhature.apnaims.data.EmployeeRecord
import com.cholebhature.apnaims.data.PayrollDecision
import com.cholebhature.apnaims.data.PayrollStatus
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HrPayrollDashboardScreen(
    employees: List<EmployeeRecord>,
    loadPayrollDecisions: (String) -> Map<String, PayrollDecision>,
    onApprovePayslip: (employeeId: String, monthKey: String) -> Unit,
    onRejectPayslip: (employeeId: String, reason: String, monthKey: String) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var rejectEmployeeId by remember { mutableStateOf<String?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    val currentMonthCalendar = remember {
        Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
    }
    val currentMonthKey = remember { monthKey(currentMonthCalendar) }
    val selectedMonthCalendar = remember {
        Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
    }
    var selectedMonthKey by remember { mutableStateOf(monthKey(selectedMonthCalendar)) }
    var payrollDecisions by remember { mutableStateOf(loadPayrollDecisions(selectedMonthKey)) }
    val selectedMonthIsCurrent = selectedMonthKey == currentMonthKey
    val selectedMonthIsPast = selectedMonthCalendar.before(currentMonthCalendar)

    LaunchedEffect(selectedMonthKey) {
        payrollDecisions = loadPayrollDecisions(selectedMonthKey)
        rejectEmployeeId = null
        rejectReason = ""
    }

    val payrollRows = employees.map { employee ->
        val gross = parseCurrencyToInt(employee.basicSalary)
        val storedDecision = payrollDecisions[employee.employeeId]
        val decision = when {
            storedDecision != null -> storedDecision
            selectedMonthIsPast -> PayrollDecision(status = PayrollStatus.APPROVED)
            else -> PayrollDecision()
        }
        PayrollRow(
            employee = employee,
            grossSalary = gross,
            decision = decision
        )
    }

    val filteredRows = payrollRows.filter {
        val q = query.trim().lowercase()
        q.isBlank() ||
            it.employee.fullName.lowercase().contains(q) ||
            it.employee.department.lowercase().contains(q) ||
            it.employee.designation.lowercase().contains(q) ||
            it.employee.employeeId.lowercase().contains(q)
    }

    val approvedCount = payrollRows.count { it.decision.status == PayrollStatus.APPROVED }
    val pendingCount = payrollRows.count { it.decision.status == PayrollStatus.PENDING }
    val totalPayroll = payrollRows.sumOf { it.grossSalary }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F4))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF222222))
            }
            Text(
                text = "PAYROLL DASHBOARD",
                color = Color(0xFF171717),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SearchField(
            placeholder = "Search employee...",
            value = query,
            onValueChange = { query = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(Color(0xFFEDEDEF), RoundedCornerShape(2.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            IconButton(
                onClick = {
                    selectedMonthCalendar.add(Calendar.MONTH, -1)
                    selectedMonthKey = monthKey(selectedMonthCalendar)
                },
                modifier = Modifier.size(22.dp)
            ) {
                Icon(Icons.Outlined.KeyboardArrowLeft, contentDescription = null, tint = Color(0xFF666A73))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = SimpleDateFormat("MMMM yyyy", Locale.US).format(selectedMonthCalendar.time),
                color = Color(0xFF252A32),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (selectedMonthKey != currentMonthKey) {
                        selectedMonthCalendar.add(Calendar.MONTH, 1)
                        selectedMonthKey = monthKey(selectedMonthCalendar)
                    }
                },
                modifier = Modifier.size(22.dp)
            ) {
                Icon(
                    Icons.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (selectedMonthKey == currentMonthKey) Color(0xFFC3C6CD) else Color(0xFF666A73)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = when {
                selectedMonthIsCurrent -> "Approvals are open for this month"
                else -> "Past month records are locked and read-only"
            },
            color = Color(0xFF6B7280),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEDEDEF)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                Text(
                    text = "TOTAL PAYROLL",
                    color = Color(0xFF6F747D),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = formatRupees(totalPayroll),
                    color = Color(0xFF070A10),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text("APPROVED", color = Color(0xFF61656D), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text(approvedCount.toString(), color = Color(0xFF070A10), fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)

                Spacer(modifier = Modifier.height(12.dp))

                Text("PENDING", color = Color(0xFF61656D), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text(pendingCount.toString(), color = Color(0xFF070A10), fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredRows.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Text("No payroll records found.", color = Color(0xFF70757F), modifier = Modifier.padding(14.dp))
            }
        }

        filteredRows.forEach { row ->
            val isPending = row.decision.status == PayrollStatus.PENDING
            val isRejected = row.decision.status == PayrollStatus.REJECTED

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEDEDEF)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        if (row.employee.photoUri.isNotBlank()) {
                            AsyncImage(
                                model = Uri.parse(row.employee.photoUri),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(Color(0xFFE5E6EA), CircleShape)
                                    .border(1.dp, Color(0xFFD5D8DE), CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(Color(0xFFD9DADF), RoundedCornerShape(3.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Person, contentDescription = null, tint = Color(0xFF737985))
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.employee.fullName.ifBlank { "Unnamed Employee" },
                                color = Color(0xFF1A1D24),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${row.employee.designation.ifBlank { "Role" }} • ${row.employee.department.ifBlank { "Department" }}",
                                color = Color(0xFF5E636E),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("GROSS SALARY", color = Color(0xFF6A6E76), fontSize = 12.sp, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatRupees(row.grossSalary),
                            color = Color(0xFF11151C),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .background(
                                    when (row.decision.status) {
                                        PayrollStatus.PENDING -> Color(0xFFFFEBC4)
                                        PayrollStatus.REJECTED -> Color(0xFFF3DFE0)
                                        PayrollStatus.APPROVED -> Color(0xFFD9DADF)
                                    },
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = when (row.decision.status) {
                                    PayrollStatus.PENDING -> "PENDING"
                                    PayrollStatus.REJECTED -> "REJECTED"
                                    PayrollStatus.APPROVED -> "PAID"
                                },
                                color = when (row.decision.status) {
                                    PayrollStatus.PENDING -> Color(0xFFB06A00)
                                    PayrollStatus.REJECTED -> Color(0xFFD13232)
                                    PayrollStatus.APPROVED -> Color(0xFF171B22)
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isRejected && row.decision.rejectionReason.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Reason: ${row.decision.rejectionReason}",
                            color = Color(0xFF8A2D2D),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }

                    if (selectedMonthIsCurrent && (isPending || isRejected)) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onApprovePayslip(row.employee.employeeId, selectedMonthKey)
                                    payrollDecisions = payrollDecisions + (row.employee.employeeId to PayrollDecision(status = PayrollStatus.APPROVED))
                                },
                                shape = RoundedCornerShape(2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("APPROVE PAYSLIP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    rejectEmployeeId = row.employee.employeeId
                                    rejectReason = ""
                                },
                                shape = RoundedCornerShape(2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D3131)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("REJECT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        if (rejectEmployeeId != null) {
            AlertDialog(
                onDismissRequest = { rejectEmployeeId = null },
                title = { Text("Reject Payslip", color = Color(0xFF1F2937)) },
                text = {
                    Column {
                        Text("Please provide a reason. This will be shown to the employee.", color = Color(0xFF4B5563), fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = rejectReason,
                            onValueChange = { rejectReason = it },
                            minLines = 3,
                            placeholder = { Text("Enter rejection reason", color = Color(0xFF9CA3AF)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = Color(0xFFD1D5DB),
                                unfocusedBorderColor = Color(0xFFD1D5DB),
                                focusedTextColor = Color(0xFF111827),
                                unfocusedTextColor = Color(0xFF111827)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val employeeId = rejectEmployeeId
                            val reason = rejectReason.trim()
                            if (selectedMonthIsCurrent && employeeId != null && reason.isNotBlank()) {
                                onRejectPayslip(employeeId, reason, selectedMonthKey)
                                payrollDecisions = payrollDecisions + (employeeId to PayrollDecision(status = PayrollStatus.REJECTED, rejectionReason = reason))
                                rejectEmployeeId = null
                            }
                        }
                    ) {
                        Text("Reject", color = Color(0xFF8D3131), fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { rejectEmployeeId = null }) {
                        Text("Cancel", color = Color(0xFF6B7280))
                    }
                },
                containerColor = Color.White
            )
        }
    }
}

private data class PayrollRow(
    val employee: EmployeeRecord,
    val grossSalary: Int,
    val decision: PayrollDecision
)

private fun parseCurrencyToInt(raw: String): Int {
    val digits = raw.filter { it.isDigit() }
    return digits.toIntOrNull() ?: 0
}

private fun formatRupees(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

private fun monthKey(calendar: Calendar): String {
    return SimpleDateFormat("yyyy_MM", Locale.US).format(calendar.time)
}
