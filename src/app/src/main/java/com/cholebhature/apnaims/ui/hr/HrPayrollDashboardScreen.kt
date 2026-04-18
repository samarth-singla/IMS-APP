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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HrPayrollDashboardScreen(
    employees: List<EmployeeRecord>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val payrollRows = employees.map { employee ->
        val gross = parseCurrencyToInt(employee.basicSalary)
        val payrollStatus = if (employee.status.equals("Active", ignoreCase = true)) "PAID" else "PENDING"
        PayrollRow(
            employee = employee,
            grossSalary = gross,
            payrollStatus = payrollStatus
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

    val approvedCount = payrollRows.count { it.payrollStatus == "PAID" }
    val pendingCount = payrollRows.count { it.payrollStatus == "PENDING" }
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
            Icon(Icons.Outlined.KeyboardArrowLeft, contentDescription = null, tint = Color(0xFF666A73))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = SimpleDateFormat("MMMM yyyy", Locale.US).format(Date()),
                color = Color(0xFF252A32),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF666A73))
        }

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
            val isPending = row.payrollStatus == "PENDING"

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
                                    if (isPending) Color(0xFFF3DFE0) else Color(0xFFD9DADF),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = row.payrollStatus,
                                color = if (isPending) Color(0xFFD13232) else Color(0xFF171B22),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isPending) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {},
                            shape = RoundedCornerShape(2.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                        ) {
                            Text("APPROVE PAYSLIP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

private data class PayrollRow(
    val employee: EmployeeRecord,
    val grossSalary: Int,
    val payrollStatus: String
)

private fun parseCurrencyToInt(raw: String): Int {
    val digits = raw.filter { it.isDigit() }
    return digits.toIntOrNull() ?: 0
}

private fun formatRupees(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}
