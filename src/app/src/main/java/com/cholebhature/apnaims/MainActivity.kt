package com.cholebhature.apnaims

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cholebhature.apnaims.data.AdmissionFormData
import com.cholebhature.apnaims.data.AdmissionRecord
import com.cholebhature.apnaims.data.AdmissionStorage
import com.cholebhature.apnaims.data.EmployeeFormData
import com.cholebhature.apnaims.data.EmployeeRecord
import com.cholebhature.apnaims.data.EmployeeStorage
import com.cholebhature.apnaims.data.LeaveApprovalStatus
import com.cholebhature.apnaims.data.LeaveRequestRecord
import com.cholebhature.apnaims.data.LeaveRequestStorage
import com.cholebhature.apnaims.data.approveByAdmin
import com.cholebhature.apnaims.data.approveByHod
import com.cholebhature.apnaims.data.reject
import com.cholebhature.apnaims.data.toFormData as toAdmissionFormData
import com.cholebhature.apnaims.data.toRecord
import com.cholebhature.apnaims.data.toFormData as toEmployeeFormData
import com.cholebhature.apnaims.data.toRecord as toEmployeeRecord
import com.cholebhature.apnaims.ui.admission.AdmissionListScreen
import com.cholebhature.apnaims.ui.admission.NewAdmissionFormScreen
import com.cholebhature.apnaims.ui.dashboard.AdminDashboardScreen
import com.cholebhature.apnaims.ui.employee.EmployeeApplyLeaveScreen
import com.cholebhature.apnaims.ui.employee.EmployeeDashboardScreen
import com.cholebhature.apnaims.ui.employee.EmployeeLeaveFormData
import com.cholebhature.apnaims.ui.employee.EmployeeLeaveHistoryScreen
import com.cholebhature.apnaims.ui.employee.EmployeeMyProfileScreen
import com.cholebhature.apnaims.ui.employee.EmployeePayslipDetailsScreen
import com.cholebhature.apnaims.ui.employee.EmployeePayslipUi
import com.cholebhature.apnaims.ui.employee.EmployeePayslipsScreen
import com.cholebhature.apnaims.ui.employee.StudentMyProfileScreen
import com.cholebhature.apnaims.ui.employee.buildEmployeePayslips
import com.cholebhature.apnaims.ui.hr.AddEmployeeScreen
import com.cholebhature.apnaims.ui.hr.HrEmployeesScreen
import com.cholebhature.apnaims.ui.hr.HrLeaveManagementScreen
import com.cholebhature.apnaims.ui.hr.HrPayrollDashboardScreen
import com.cholebhature.apnaims.ui.role.HodDashboardScreen
import com.cholebhature.apnaims.ui.role.HodPendingApprovalsScreen
import com.cholebhature.apnaims.ui.role.HodReviewLeaveRequestScreen
import com.cholebhature.apnaims.ui.role.StudentDashboardScreen
import com.cholebhature.apnaims.ui.theme.ApnaImsTheme
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApnaImsTheme {
                AppRoot()
            }
        }
    }
}

private enum class AppScreen {
    LOGIN,
    ADMIN_DASHBOARD,
    ADMISSION_LIST,
    NEW_ADMISSION_FORM,
    HR_LIST,
    NEW_EMPLOYEE_FORM,
    HR_PAYROLL_DASHBOARD,
    HR_LEAVE_MANAGEMENT,
    EMPLOYEE_DASHBOARD,
    EMPLOYEE_PAYSLIPS,
    EMPLOYEE_PAYSLIP_DETAILS,
    EMPLOYEE_APPLY_LEAVE,
    EMPLOYEE_LEAVE_HISTORY,
    EMPLOYEE_MY_PROFILE,
    STUDENT_DASHBOARD,
    STUDENT_MY_PROFILE,
    HOD_DASHBOARD,
    HOD_LEAVE_APPROVALS,
    HOD_REVIEW_LEAVE_REQUEST
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    var screen by rememberSaveable { mutableStateOf(AppScreen.LOGIN) }
    var loggedInRole by rememberSaveable { mutableStateOf<UserRole?>(null) }
    var admissionStep by rememberSaveable { mutableStateOf(1) }
    var admissionDraft by remember { mutableStateOf(AdmissionFormData()) }
    var admissionRecords by remember { mutableStateOf(AdmissionStorage.load(context)) }
    var editingAdmissionId by rememberSaveable { mutableStateOf<String?>(null) }
    var employeeDraft by remember { mutableStateOf(EmployeeFormData()) }
    var employeeRecords by remember { mutableStateOf(EmployeeStorage.load(context)) }
    var editingEmployeeId by rememberSaveable { mutableStateOf<String?>(null) }
    var leaveRequests by remember { mutableStateOf(LeaveRequestStorage.load(context)) }
    var employeeLeaveForm by remember { mutableStateOf(EmployeeLeaveFormData()) }
    var selectedPayslip by remember { mutableStateOf<EmployeePayslipUi?>(null) }
    var selectedHodRequestId by rememberSaveable { mutableStateOf<String?>(null) }

    val activeEmployee = employeeRecords.firstOrNull()
    val activeStudent = admissionRecords.firstOrNull()

    LaunchedEffect(Unit) {
        admissionRecords = AdmissionStorage.load(context)
        employeeRecords = EmployeeStorage.load(context)
        leaveRequests = LeaveRequestStorage.load(context)
    }

    when (screen) {
        AppScreen.LOGIN -> LoginRoleScreen(
            onRoleLogin = { selectedRole ->
                loggedInRole = selectedRole
                when (selectedRole) {
                    UserRole.ADMIN_PRINCIPAL -> {
                        screen = AppScreen.ADMIN_DASHBOARD
                    }

                    UserRole.EMPLOYEE -> {
                        screen = AppScreen.EMPLOYEE_DASHBOARD
                    }

                    UserRole.HOD_MANAGER -> {
                        screen = AppScreen.HOD_DASHBOARD
                    }

                    UserRole.STUDENT -> {
                        screen = AppScreen.STUDENT_DASHBOARD
                    }
                }
            }
        )

        AppScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(
            onSignOut = {
                loggedInRole = null
                screen = AppScreen.LOGIN
            },
            onAdmissionClick = { screen = AppScreen.ADMISSION_LIST },
            onHrClick = { screen = AppScreen.HR_LIST }
        )

        AppScreen.ADMISSION_LIST -> AdmissionListScreen(
            admissions = admissionRecords,
            onBack = { screen = AppScreen.ADMIN_DASHBOARD },
            onEditAdmission = { admission ->
                editingAdmissionId = admission.uniqueId
                admissionDraft = admission.toAdmissionFormData()
                admissionStep = 1
                screen = AppScreen.NEW_ADMISSION_FORM
            },
            onAddAdmission = {
                editingAdmissionId = null
                admissionStep = 1
                val nextStudentId = generateUniqueRecordId("STU", admissionRecords.map { it.uniqueId }.toSet())
                admissionDraft = AdmissionFormData(uniqueId = nextStudentId)
                screen = AppScreen.NEW_ADMISSION_FORM
            }
        )

        AppScreen.NEW_ADMISSION_FORM -> NewAdmissionFormScreen(
            step = admissionStep,
            formData = admissionDraft,
            onFormDataChange = { admissionDraft = it },
            onBack = {
                if (admissionStep == 1) {
                    screen = AppScreen.ADMISSION_LIST
                } else {
                    admissionStep -= 1
                }
            },
            onPrev = {
                if (admissionStep > 1) {
                    admissionStep -= 1
                }
            },
            onNext = {
                if (admissionStep < 5) {
                    admissionStep += 1
                }
            },
            onSubmit = {
                val missing = validateAdmissionDraft(admissionDraft)
                if (missing.isNotEmpty()) {
                    Toast.makeText(context, "Please fill all required student details", Toast.LENGTH_SHORT).show()
                    return@NewAdmissionFormScreen
                }

                val editingId = editingAdmissionId
                if (editingId != null) {
                    val existing = admissionRecords.firstOrNull { it.uniqueId == editingId }
                    if (existing != null) {
                        val updated = admissionDraft
                            .copy(uniqueId = existing.uniqueId)
                            .toRecord(existing.uniqueId, createdAtOverride = existing.createdAt)
                        admissionRecords = admissionRecords.map { if (it.uniqueId == editingId) updated else it }
                        AdmissionStorage.save(context, admissionRecords)
                        Toast.makeText(context, "Student record updated", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val nextStudentId = generateUniqueRecordId("STU", admissionRecords.map { it.uniqueId }.toSet())
                    val newRecord = admissionDraft.copy(uniqueId = nextStudentId).toRecord(nextStudentId)
                    admissionRecords = listOf(newRecord) + admissionRecords
                    AdmissionStorage.save(context, admissionRecords)
                    Toast.makeText(context, context.getString(R.string.admission_submitted), Toast.LENGTH_SHORT).show()
                }

                editingAdmissionId = null
                admissionStep = 1
                admissionDraft = AdmissionFormData(uniqueId = generateUniqueRecordId("STU", admissionRecords.map { it.uniqueId }.toSet()))
                screen = AppScreen.ADMISSION_LIST
            }
        )

        AppScreen.HR_LIST -> HrEmployeesScreen(
            employees = employeeRecords,
            onBack = { screen = AppScreen.ADMIN_DASHBOARD },
            onOpenPayroll = { screen = AppScreen.HR_PAYROLL_DASHBOARD },
            onOpenLeave = { screen = AppScreen.HR_LEAVE_MANAGEMENT },
            onEditEmployee = { employee ->
                editingEmployeeId = employee.employeeId
                employeeDraft = employee.toEmployeeFormData()
                screen = AppScreen.NEW_EMPLOYEE_FORM
            },
            onAddEmployee = {
                editingEmployeeId = null
                val nextEmployeeId = generateUniqueRecordId("EMP", employeeRecords.map { it.employeeId }.toSet())
                employeeDraft = EmployeeFormData(employeeId = nextEmployeeId)
                screen = AppScreen.NEW_EMPLOYEE_FORM
            }
        )

        AppScreen.NEW_EMPLOYEE_FORM -> AddEmployeeScreen(
            formData = employeeDraft,
            onFormDataChange = { employeeDraft = it },
            onBack = { screen = AppScreen.HR_LIST },
            onCancel = { screen = AppScreen.HR_LIST },
            onSubmit = {
                val missing = validateEmployeeDraft(employeeDraft)
                if (missing.isNotEmpty()) {
                    Toast.makeText(context, "Please fill all required employee details", Toast.LENGTH_SHORT).show()
                    return@AddEmployeeScreen
                }

                val editingId = editingEmployeeId
                if (editingId != null) {
                    val existing = employeeRecords.firstOrNull { it.employeeId == editingId }
                    if (existing != null) {
                        val updated = employeeDraft
                            .copy(employeeId = existing.employeeId)
                            .toEmployeeRecord(existing.employeeId, createdAtOverride = existing.createdAt)
                        employeeRecords = employeeRecords.map { if (it.employeeId == editingId) updated else it }
                        EmployeeStorage.save(context, employeeRecords)
                        Toast.makeText(context, "Employee record updated", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val nextEmployeeId = generateUniqueRecordId("EMP", employeeRecords.map { it.employeeId }.toSet())
                    val newEmployee = employeeDraft.copy(employeeId = nextEmployeeId).toEmployeeRecord(nextEmployeeId)
                    employeeRecords = listOf(newEmployee) + employeeRecords
                    EmployeeStorage.save(context, employeeRecords)
                    Toast.makeText(context, context.getString(R.string.employee_saved), Toast.LENGTH_SHORT).show()
                }

                editingEmployeeId = null
                employeeDraft = EmployeeFormData(employeeId = generateUniqueRecordId("EMP", employeeRecords.map { it.employeeId }.toSet()))
                screen = AppScreen.HR_LIST
            }
        )

        AppScreen.HR_PAYROLL_DASHBOARD -> HrPayrollDashboardScreen(
            employees = employeeRecords,
            onBack = { screen = AppScreen.HR_LIST }
        )

        AppScreen.HR_LEAVE_MANAGEMENT -> HrLeaveManagementScreen(
            requests = leaveRequests,
            canApproveAsHod = loggedInRole == UserRole.HOD_MANAGER,
            canApproveAsAdmin = loggedInRole == UserRole.ADMIN_PRINCIPAL,
            onApproveRequest = { requestId ->
                val actor = loggedInRole
                if (actor != null) {
                    leaveRequests = leaveRequests.map { request ->
                        if (request.requestId != requestId) {
                            request
                        } else {
                            when (actor) {
                                UserRole.HOD_MANAGER -> request.approveByHod()
                                UserRole.ADMIN_PRINCIPAL -> request.approveByAdmin()
                                else -> request
                            }
                        }
                    }
                    LeaveRequestStorage.save(context, leaveRequests)
                }
            },
            onRejectRequest = { requestId ->
                leaveRequests = leaveRequests.map { request ->
                    if (request.requestId == requestId) request.reject() else request
                }
                LeaveRequestStorage.save(context, leaveRequests)
            },
            onBack = {
                screen = if (loggedInRole == UserRole.HOD_MANAGER) AppScreen.LOGIN else AppScreen.HR_LIST
            }
        )

        AppScreen.EMPLOYEE_DASHBOARD -> EmployeeDashboardScreen(
            employee = activeEmployee,
            leaveRequests = leaveRequests,
            onSignOut = {
                loggedInRole = null
                screen = AppScreen.LOGIN
            },
            onOpenPayslips = { screen = AppScreen.EMPLOYEE_PAYSLIPS },
            onOpenApplyLeave = {
                employeeLeaveForm = EmployeeLeaveFormData()
                screen = AppScreen.EMPLOYEE_APPLY_LEAVE
            },
            onOpenLeaveHistory = { screen = AppScreen.EMPLOYEE_LEAVE_HISTORY },
            onOpenProfile = { screen = AppScreen.EMPLOYEE_MY_PROFILE }
        )

        AppScreen.EMPLOYEE_PAYSLIPS -> EmployeePayslipsScreen(
            employee = activeEmployee,
            payslips = buildEmployeePayslips(activeEmployee),
            onBack = { screen = AppScreen.EMPLOYEE_DASHBOARD },
            onViewDetails = {
                selectedPayslip = it
                screen = AppScreen.EMPLOYEE_PAYSLIP_DETAILS
            }
        )

        AppScreen.EMPLOYEE_PAYSLIP_DETAILS -> {
            val payslip = selectedPayslip
            if (payslip == null) {
                screen = AppScreen.EMPLOYEE_PAYSLIPS
            } else {
                EmployeePayslipDetailsScreen(
                    payslip = payslip,
                    onBack = { screen = AppScreen.EMPLOYEE_PAYSLIPS }
                )
            }
        }

        AppScreen.EMPLOYEE_APPLY_LEAVE -> EmployeeApplyLeaveScreen(
            employee = activeEmployee,
            formData = employeeLeaveForm,
            onFormChange = { employeeLeaveForm = it },
            onBack = { screen = AppScreen.EMPLOYEE_DASHBOARD },
            onSubmit = {
                val employee = activeEmployee
                if (employee == null) {
                    Toast.makeText(context, "No employee profile found", Toast.LENGTH_SHORT).show()
                    return@EmployeeApplyLeaveScreen
                }

                if (employeeLeaveForm.fromDate.isBlank() || employeeLeaveForm.toDate.isBlank() || employeeLeaveForm.reason.isBlank()) {
                    Toast.makeText(context, "Please fill required leave fields", Toast.LENGTH_SHORT).show()
                    return@EmployeeApplyLeaveScreen
                }

                val dayCount = employeeLeaveForm.numberOfDays.toIntOrNull()
                    ?: calculateDaysBetween(employeeLeaveForm.fromDate, employeeLeaveForm.toDate)

                val leaveRecord = LeaveRequestRecord(
                    requestId = UUID.randomUUID().toString(),
                    createdAt = System.currentTimeMillis(),
                    employeeId = employee.employeeId,
                    employeeName = employee.fullName.ifBlank { employee.employeeId },
                    leaveType = employeeLeaveForm.leaveType,
                    fromDate = employeeLeaveForm.fromDate,
                    toDate = employeeLeaveForm.toDate,
                    numberOfDays = dayCount.coerceAtLeast(1),
                    reason = employeeLeaveForm.reason,
                    supportingDocumentUri = employeeLeaveForm.supportingDocumentUri,
                    overallStatus = LeaveApprovalStatus.PENDING_HOD
                )

                leaveRequests = listOf(leaveRecord) + leaveRequests
                LeaveRequestStorage.save(context, leaveRequests)
                Toast.makeText(context, "Leave request submitted", Toast.LENGTH_SHORT).show()
                employeeLeaveForm = EmployeeLeaveFormData()
                screen = AppScreen.EMPLOYEE_DASHBOARD
            }
        )

        AppScreen.EMPLOYEE_LEAVE_HISTORY -> EmployeeLeaveHistoryScreen(
            employee = activeEmployee,
            leaveRequests = leaveRequests,
            onBack = { screen = AppScreen.EMPLOYEE_DASHBOARD }
        )

        AppScreen.EMPLOYEE_MY_PROFILE -> EmployeeMyProfileScreen(
            employee = activeEmployee,
            onBack = { screen = AppScreen.EMPLOYEE_DASHBOARD }
        )

        AppScreen.STUDENT_DASHBOARD -> StudentDashboardScreen(
            student = activeStudent,
            onSignOut = {
                loggedInRole = null
                screen = AppScreen.LOGIN
            },
            onOpenProfile = { screen = AppScreen.STUDENT_MY_PROFILE }
        )

        AppScreen.STUDENT_MY_PROFILE -> StudentMyProfileScreen(
            student = activeStudent,
            onBack = { screen = AppScreen.STUDENT_DASHBOARD }
        )

        AppScreen.HOD_DASHBOARD -> HodDashboardScreen(
            pendingCount = leaveRequests.count { it.overallStatus == LeaveApprovalStatus.PENDING_HOD },
            onSignOut = {
                loggedInRole = null
                screen = AppScreen.LOGIN
            },
            onOpenLeaveApprovals = { screen = AppScreen.HOD_LEAVE_APPROVALS }
        )

        AppScreen.HOD_LEAVE_APPROVALS -> HodPendingApprovalsScreen(
            requests = leaveRequests,
            onBack = { screen = AppScreen.HOD_DASHBOARD },
            onOpenRequest = { requestId ->
                selectedHodRequestId = requestId
                screen = AppScreen.HOD_REVIEW_LEAVE_REQUEST
            }
        )

        AppScreen.HOD_REVIEW_LEAVE_REQUEST -> {
            val selected = leaveRequests.firstOrNull { it.requestId == selectedHodRequestId }
            if (selected == null) {
                screen = AppScreen.HOD_LEAVE_APPROVALS
            } else {
                val employee = employeeRecords.firstOrNull { it.employeeId == selected.employeeId }
                val history = leaveRequests
                    .filter { it.employeeId == selected.employeeId && it.requestId != selected.requestId }
                    .sortedByDescending { it.createdAt }

                HodReviewLeaveRequestScreen(
                    request = selected,
                    employee = employee,
                    pastRequests = history,
                    onBack = { screen = AppScreen.HOD_LEAVE_APPROVALS },
                    onReject = {
                        leaveRequests = leaveRequests.map { request ->
                            if (request.requestId == selected.requestId) request.reject() else request
                        }
                        LeaveRequestStorage.save(context, leaveRequests)
                        Toast.makeText(context, "Request rejected", Toast.LENGTH_SHORT).show()
                        screen = AppScreen.HOD_LEAVE_APPROVALS
                    },
                    onForwardToPrincipal = {
                        leaveRequests = leaveRequests.map { request ->
                            if (request.requestId == selected.requestId) request.approveByHod() else request
                        }
                        LeaveRequestStorage.save(context, leaveRequests)
                        Toast.makeText(context, "Forwarded to Principal for final approval", Toast.LENGTH_SHORT).show()
                        screen = AppScreen.HOD_LEAVE_APPROVALS
                    }
                )
            }
        }
    }
}

private fun calculateDaysBetween(fromDate: String, toDate: String): Int {
    val format = SimpleDateFormat("dd-MM-yyyy", Locale.US).apply { isLenient = false }
    return try {
        val from = format.parse(fromDate) ?: return 1
        val to = format.parse(toDate) ?: return 1
        val diffMs = (to.time - from.time).coerceAtLeast(0L)
        ((diffMs / (24L * 60L * 60L * 1000L)) + 1L).toInt()
    } catch (_: Exception) {
        1
    }
}

private fun generateUniqueRecordId(prefix: String, existing: Set<String>): String {
    var candidate: String
    do {
        candidate = "$prefix-${UUID.randomUUID().toString().replace("-", "").take(8).uppercase(Locale.US)}"
    } while (candidate in existing)
    return candidate
}

private fun validateEmployeeDraft(draft: EmployeeFormData): List<String> {
    val required = listOf(
        draft.fullName,
        draft.dob,
        draft.gender,
        draft.photoUri,
        draft.department,
        draft.designation,
        draft.joiningDate,
        draft.employmentType,
        draft.phone,
        draft.email,
        draft.emergencyContact,
        draft.basicSalary,
        draft.allowances,
        draft.deductions,
        draft.bankAccountNumber,
        draft.ifscBankName
    )
    return required.filter { it.isBlank() }
}

private fun validateAdmissionDraft(draft: AdmissionFormData): List<String> {
    val required = listOf(
        draft.fullName,
        draft.dateOfBirth,
        draft.gender,
        draft.photoUri,
        draft.primaryGuardianName,
        draft.relationship,
        draft.guardianPhone,
        draft.guardianEmail,
        draft.emergencyContactName,
        draft.emergencyPhone,
        draft.schoolCollegeName,
        draft.yearOfPassing,
        draft.gradePercentage,
        draft.course,
        draft.batch,
        draft.studentCategory
    )
    return required.filter { it.isBlank() }
}

private enum class UserRole(
    val labelRes: Int,
    val icon: ImageVector
) {
    ADMIN_PRINCIPAL(R.string.role_admin_principal, Icons.Outlined.Business),
    HOD_MANAGER(R.string.role_hod_manager, Icons.Outlined.Apartment),
    EMPLOYEE(R.string.role_employee, Icons.Outlined.Badge),
    STUDENT(R.string.role_student, Icons.Outlined.School)
}

@Composable
private fun LoginRoleScreen(
    modifier: Modifier = Modifier,
    onRoleLogin: (UserRole) -> Unit
) {
    val context = LocalContext.current
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }

    val roleRows = listOf(
        listOf(UserRole.ADMIN_PRINCIPAL, UserRole.HOD_MANAGER),
        listOf(UserRole.EMPLOYEE, UserRole.STUDENT)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F1F1))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Placeholder logo block; replace with your exact Figma asset when available.
        Box(
            modifier = Modifier
                .size(92.dp)
                .background(Color(0xFF121212), RoundedCornerShape(2.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.logo_placeholder),
                color = Color(0xFFC6A24E),
                textAlign = TextAlign.Center,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(6.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.login_title),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 46.sp,
            lineHeight = 50.sp,
            color = Color(0xFF2F363A)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.login_subtitle),
            textAlign = TextAlign.Center,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            color = Color(0xFF666666)
        )

        Spacer(modifier = Modifier.height(32.dp))

        roleRows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rowItems.forEach { role ->
                    RoleCard(
                        role = role,
                        selected = selectedRole == role,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedRole = role }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val chosen = selectedRole
                if (chosen == null) {
                    Toast.makeText(context, context.getString(R.string.select_role_first), Toast.LENGTH_SHORT).show()
                } else {
                    onRoleLogin(chosen)
                }
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF666668),
                disabledContainerColor = Color(0xFF9A9A9B)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = stringResource(R.string.login_action),
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = stringResource(R.string.copyright_text),
            color = Color(0xFFB7B7B7),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RoleCard(
    role: UserRole,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFECEFF4) else Color(0xFFF5F5F5)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .height(175.dp)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color(0xFF5F6F86) else Color(0xFFE6E6E6),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(
                        color = if (selected) Color(0xFFD0D0D0) else Color(0xFFE2E2E2),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = role.icon,
                    contentDescription = null,
                    tint = Color(0xFF666666),
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(role.labelRes),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                color = Color(0xFF3A3A3A)
            )

            if (selected) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(3.dp)
                        .background(Color(0xFF666668), RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginRoleScreenPreview() {
    ApnaImsTheme {
        LoginRoleScreen(onRoleLogin = {})
    }
}