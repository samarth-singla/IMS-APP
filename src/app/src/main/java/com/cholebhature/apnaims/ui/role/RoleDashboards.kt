package com.cholebhature.apnaims.ui.role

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
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cholebhature.apnaims.data.AdmissionRecord
import com.cholebhature.apnaims.data.EmployeeRecord
import com.cholebhature.apnaims.data.LeaveApprovalStatus
import com.cholebhature.apnaims.data.LeaveRequestRecord

@Composable
fun StudentDashboardScreen(
    student: AdmissionRecord?,
    modifier: Modifier = Modifier,
    onSignOut: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Student Dashboard", color = Color(0xFF2F3640), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onSignOut, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF3E4551))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF4D6178), RoundedCornerShape(6.dp))
                .padding(14.dp)
        ) {
            Column {
                Text("CURRENT SESSION", color = Color(0xFFB9C6D4), fontSize = 10.sp, letterSpacing = 1.sp)
                Text(
                    "Welcome, ${student?.fullName?.ifBlank { "Student" } ?: "Student"}",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    lineHeight = 34.sp
                )
                Text(
                    "Student ID: ${student?.uniqueId?.ifBlank { "NA" } ?: "NA"}",
                    color = Color(0xFFDCE6F2),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                val studentStatus = student?.studentStatus ?: "Active"
                StatusPill(
                    text = studentStatus.uppercase(),
                    bg = when (studentStatus.lowercase()) {
                        "inactive" -> Color(0xFFF4DCDD)
                        "alumni" -> Color(0xFFD8ECE2)
                        else -> Color(0xFFDCE6FF)
                    },
                    fg = when (studentStatus.lowercase()) {
                        "inactive" -> Color(0xFFB93A3A)
                        "alumni" -> Color(0xFF1F7D4E)
                        else -> Color(0xFF2E5AE8)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MiniStat("92%", "Attendance", Modifier.weight(1f))
            MiniStat("$0", "Pending Fees", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Quick Access", color = Color(0xFF2F3640), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickTile("My Profile", Modifier.weight(1f), onClick = onOpenProfile)
            QuickTile("Attendance", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickTile("Results", Modifier.weight(1f))
            QuickTile("Timetable", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Latest News", color = Color(0xFF2F3640), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))

        InfoBlock("Summer vacation announcement", "Official notification regarding upcoming break schedule has been released.")
        Spacer(modifier = Modifier.height(8.dp))
        InfoBlock("Mid-term exam schedule released", "The examination department has finalized the timetable.")
    }
}

@Composable
fun HodDashboardScreen(
    pendingCount: Int,
    modifier: Modifier = Modifier,
    onSignOut: () -> Unit,
    onOpenLeaveApprovals: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("HOD Dashboard", color = Color(0xFF2F3640), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onSignOut, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF3E4551))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF4D6178), RoundedCornerShape(6.dp))
                .padding(14.dp)
        ) {
            Column {
                Text("DEPARTMENT OF COMPUTER SCIENCE", color = Color(0xFFB9C6D4), fontSize = 10.sp, letterSpacing = 1.sp)
                Text("Welcome, Dr. Rajesh Kumar", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 31.sp, lineHeight = 34.sp)
                Text("HOD ID: HOD-2026-001", color = Color(0xFFDCE6F2), fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MiniStat("98%", "Attendance", Modifier.weight(1f))
            MiniStat(pendingCount.toString(), "Pending Approvals", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Quick Access", color = Color(0xFF2F3640), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickTile("Leave Approvals", Modifier.weight(1f), onClick = onOpenLeaveApprovals)
            QuickTile("Faculty Attendance", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickTile("Academic Results", Modifier.weight(1f))
            QuickTile("Timetable", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Latest News", color = Color(0xFF2F3640), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))

        InfoBlock("Annual Research Symposium 2026", "Submissions are now open until next Friday.")
        Spacer(modifier = Modifier.height(8.dp))
        InfoBlock("Faculty Meeting: NAAC", "Mandatory department-wide meeting regarding upcoming visit.")
    }
}

private enum class HodLeaveFilter {
    PENDING,
    APPROVED,
    REJECTED
}

@Composable
fun HodPendingApprovalsScreen(
    requests: List<LeaveRequestRecord>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onOpenRequest: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(HodLeaveFilter.PENDING) }

    val filtered = requests.filter {
        val statusMatch = when (filter) {
            HodLeaveFilter.PENDING -> it.overallStatus == LeaveApprovalStatus.PENDING_HOD
            HodLeaveFilter.APPROVED -> it.overallStatus == LeaveApprovalStatus.PENDING_ADMIN || it.overallStatus == LeaveApprovalStatus.APPROVED
            HodLeaveFilter.REJECTED -> it.overallStatus == LeaveApprovalStatus.REJECTED
        }
        val q = query.trim().lowercase()
        val queryMatch = q.isBlank() || it.employeeName.lowercase().contains(q) || it.employeeId.lowercase().contains(q)
        statusMatch && queryMatch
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
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF3E4551))
            }
            Text("Pending Leave Approvals", color = Color(0xFF2F3640), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text("Your department - Level 1 Approval", color = Color(0xFF7A818D), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color(0xFF9BA2AF)) },
            placeholder = { Text("Search request...", color = Color(0xFFA5ACB8), fontSize = 13.sp) },
            shape = RoundedCornerShape(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFEDEEF1),
                unfocusedContainerColor = Color(0xFFEDEEF1),
                focusedBorderColor = Color(0xFFE0E3E9),
                unfocusedBorderColor = Color(0xFFE0E3E9)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(HodLeaveFilter.PENDING, HodLeaveFilter.APPROVED, HodLeaveFilter.REJECTED).forEach { item ->
                val selected = filter == item
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Color(0xFF4D6178) else Color(0xFFEDEEF1),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { filter = item }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        item.name.lowercase().replaceFirstChar { it.uppercaseChar() },
                        color = if (selected) Color.White else Color(0xFF606773),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFD9E1EC), RoundedCornerShape(8.dp))
                    .clickable { onOpenRequest(request.requestId) }
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(request.employeeName, color = Color(0xFF2F3640), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(request.employeeId, color = Color(0xFF7B818D), fontSize = 12.sp)
                        }
                        val status = if (request.overallStatus == LeaveApprovalStatus.PENDING_HOD) "AWAITING HOD" else request.overallStatus
                        StatusPill(status, Color(0xFFE9EDF3), Color(0xFF586071))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("${request.leaveType} | ${request.numberOfDays} days", color = Color(0xFF4E5561), fontSize = 12.sp)
                    Text("${request.fromDate} - ${request.toDate}", color = Color(0xFF6D7480), fontSize = 12.sp)
                    Text("Reason: ${request.reason}", color = Color(0xFF5A6170), fontSize = 12.sp, lineHeight = 16.sp)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF747B88))
                    }
                }
            }
        }
    }
}

@Composable
fun HodReviewLeaveRequestScreen(
    request: LeaveRequestRecord,
    employee: EmployeeRecord?,
    pastRequests: List<LeaveRequestRecord>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onReject: () -> Unit,
    onForwardToPrincipal: () -> Unit
) {
    var remarks by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF3E4551))
            }
            Text("Review Leave Request", color = Color(0xFF2F3640), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text("Level 1 - HOD Approval", color = Color(0xFF7A818D), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column {
                Text(request.employeeName, color = Color(0xFF2F3640), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(request.employeeId, color = Color(0xFF7B818D), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DEPARTMENT", color = Color(0xFF8A909C), fontSize = 10.sp)
                        Text(employee?.department?.ifBlank { "General" } ?: "General", color = Color(0xFF395276), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ROLE", color = Color(0xFF8A909C), fontSize = 10.sp)
                        Text(employee?.designation?.ifBlank { "Staff" } ?: "Staff", color = Color(0xFF2F3640), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column {
                Text("LEAVE DETAILS", color = Color(0xFF7B818D), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Type", color = Color(0xFF8A909C), fontSize = 11.sp)
                        Text(request.leaveType, color = Color(0xFF2F3640), fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Days", color = Color(0xFF8A909C), fontSize = 11.sp)
                        Text("${request.numberOfDays} days", color = Color(0xFF2F3640), fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text("Duration", color = Color(0xFF8A909C), fontSize = 11.sp)
                Text("${request.fromDate} - ${request.toDate}", color = Color(0xFF2F3640), fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Reason", color = Color(0xFF8A909C), fontSize = 11.sp)
                Text(request.reason, color = Color(0xFF535B67), lineHeight = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column {
                Text("PAST 3 LEAVE REQUESTS", color = Color(0xFF7B818D), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                pastRequests.take(3).forEach {
                    val statusColor = if (it.overallStatus == LeaveApprovalStatus.APPROVED) Color(0xFF1C8F54) else Color(0xFF9A2F2F)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(it.leaveType, color = Color(0xFF2F3640), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text("${it.fromDate} - ${it.toDate}", color = Color(0xFF7A808B), fontSize = 11.sp)
                        }
                        Text(it.overallStatus.replace('_', ' '), color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text("Your Remarks *", color = Color(0xFF5D6471), fontSize = 12.sp, modifier = Modifier.padding(bottom = 5.dp))
        OutlinedTextField(
            value = remarks,
            onValueChange = { remarks = it },
            minLines = 3,
            placeholder = { Text("Enter approval/rejection remarks here...", color = Color(0xFFA2A8B4), fontSize = 12.sp) },
            shape = RoundedCornerShape(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFFDDE2EA),
                unfocusedBorderColor = Color(0xFFDDE2EA)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onReject,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBE9E9)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Reject", color = Color(0xFFB43E3E), fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onForwardToPrincipal,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D6178)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Forward to Principal", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MiniStat(number: String, label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(6.dp))
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(number, color = Color(0xFF2F3640), fontWeight = FontWeight.ExtraBold, fontSize = 30.sp)
            Text(label, color = Color(0xFF727A87), fontSize = 11.sp)
        }
    }
}

@Composable
private fun QuickTile(label: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color(0xFFD8E4F6), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Person, contentDescription = null, tint = Color(0xFF54719B), modifier = Modifier.size(14.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, color = Color(0xFF2F3640), fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        }
    }
}

@Composable
private fun InfoBlock(title: String, body: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(title, color = Color(0xFF2F3640), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(body, color = Color(0xFF6A707A), fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun StatusPill(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, color = fg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
