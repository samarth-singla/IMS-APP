package com.cholebhature.apnaims.ui.hr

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
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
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
import com.cholebhature.apnaims.data.LeaveApprovalStatus
import com.cholebhature.apnaims.data.LeaveRequestRecord

enum class LeaveFilter {
    PENDING,
    APPROVED,
    REJECTED
}

@Composable
fun HrLeaveManagementScreen(
    requests: List<LeaveRequestRecord>,
    canApproveAsHod: Boolean,
    canApproveAsAdmin: Boolean,
    onApproveRequest: (String) -> Unit,
    onRejectRequest: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(LeaveFilter.PENDING) }

    val filteredRequests = requests.filter {
        val q = query.trim().lowercase()
        val textMatch = q.isBlank() ||
            it.employeeName.lowercase().contains(q) ||
            it.leaveType.lowercase().contains(q) ||
            it.employeeId.lowercase().contains(q)

        val statusMatch = when (filter) {
            LeaveFilter.PENDING -> it.overallStatus == LeaveApprovalStatus.PENDING_HOD || it.overallStatus == LeaveApprovalStatus.PENDING_ADMIN
            LeaveFilter.APPROVED -> it.overallStatus == LeaveApprovalStatus.APPROVED
            LeaveFilter.REJECTED -> it.overallStatus == LeaveApprovalStatus.REJECTED
        }
        textMatch && statusMatch
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F4))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF222222))
            }
            Text(
                text = "Institute Management",
                color = Color(0xFF2A2E35),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Leave Management",
            color = Color(0xFF13161B),
            fontSize = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 40.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color(0xFF9BA2AF)) },
            placeholder = { Text("Search employee...", color = Color(0xFFA5ACB8), fontSize = 14.sp) },
            shape = RoundedCornerShape(0.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFEDEEF1),
                unfocusedContainerColor = Color(0xFFEDEEF1),
                focusedBorderColor = Color(0xFFE0E3E9),
                unfocusedBorderColor = Color(0xFFE0E3E9)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LeaveFilter.values().forEach { item ->
                val selected = item == filter
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { filter = item }
                        .background(if (selected) Color.Black else Color(0xFFE8E8EA), RoundedCornerShape(0.dp))
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.name.lowercase().replaceFirstChar { it.uppercaseChar() },
                        color = if (selected) Color.White else Color(0xFF5B5E66),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier
                            .background(Color.Transparent)
                            .padding(horizontal = 4.dp)
                    )
                }

                if (!selected) {
                    Box(modifier = Modifier.size(0.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredRequests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEDEDEF), RoundedCornerShape(2.dp))
                    .padding(16.dp)
            ) {
                Text("No leave requests in this filter.", color = Color(0xFF70757F))
            }
        }

        filteredRequests.forEach { request ->
            val canApprove = (canApproveAsHod && request.overallStatus == LeaveApprovalStatus.PENDING_HOD) ||
                (canApproveAsAdmin && request.overallStatus == LeaveApprovalStatus.PENDING_ADMIN)
            val canReject = request.overallStatus == LeaveApprovalStatus.PENDING_HOD || request.overallStatus == LeaveApprovalStatus.PENDING_ADMIN

            LeaveRequestCard(
                request = request,
                canApprove = canApprove,
                canReject = canReject,
                onApprove = { onApproveRequest(request.requestId) },
                onReject = { onRejectRequest(request.requestId) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun LeaveRequestCard(
    request: LeaveRequestRecord,
    canApprove: Boolean,
    canReject: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val statusLabel = when (request.overallStatus) {
        LeaveApprovalStatus.PENDING_HOD -> "PENDING HOD"
        LeaveApprovalStatus.PENDING_ADMIN -> "PENDING ADMIN"
        LeaveApprovalStatus.APPROVED -> "APPROVED"
        LeaveApprovalStatus.REJECTED -> "REJECTED"
        else -> request.overallStatus
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFEDEDEF), RoundedCornerShape(2.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFD4D7DE), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = Color(0xFF616875), modifier = Modifier.size(24.dp))
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = request.employeeName,
                        color = Color(0xFF171B22),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 22.sp
                    )
                    Text(
                        text = "${request.leaveType} • #${request.employeeId}",
                        color = Color(0xFF6C717B),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DATES", color = Color(0xFF8A909C), fontSize = 11.sp, letterSpacing = 0.8.sp)
                    Text(
                        "${request.fromDate} - ${request.toDate}",
                        color = Color(0xFF2A2F38),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 16.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("DURATION", color = Color(0xFF8A909C), fontSize = 11.sp, letterSpacing = 0.8.sp)
                    Text("${request.numberOfDays} Days", color = Color(0xFF2A2F38), fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("REASON", color = Color(0xFF8A909C), fontSize = 11.sp, letterSpacing = 0.8.sp)
            Text(
                text = request.reason,
                color = Color(0xFF5B606A),
                fontSize = 14.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "STATUS: $statusLabel",
                color = Color(0xFF4A5160),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(if (canApprove) Color.Black else Color(0xFF9CA2AC))
                        .clickable(enabled = canApprove) { onApprove() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("APPROVE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(Color(0xFFF6F6F7))
                        .border(1.dp, Color(0xFFD9DCE3))
                        .clickable(enabled = canReject) { onReject() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "REJECT",
                        color = if (canReject) Color(0xFF232830) else Color(0xFFA0A5AF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
