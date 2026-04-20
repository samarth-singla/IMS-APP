package com.cholebhature.apnaims

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cholebhature.apnaims.data.AdmissionFormData
import com.cholebhature.apnaims.data.AdmissionRecord
import com.cholebhature.apnaims.data.AdminSettings
import com.cholebhature.apnaims.data.AdminSettingsStorage
import com.cholebhature.apnaims.data.AdmissionStorage
import com.cholebhature.apnaims.data.EmployeeFormData
import com.cholebhature.apnaims.data.EmployeeRecord
import com.cholebhature.apnaims.data.EmployeeStorage
import com.cholebhature.apnaims.data.LeaveApprovalStatus
import com.cholebhature.apnaims.data.LeaveRequestRecord
import com.cholebhature.apnaims.data.LeaveRequestStorage
import com.cholebhature.apnaims.data.PayrollDecision
import com.cholebhature.apnaims.data.PayrollDecisionStorage
import com.cholebhature.apnaims.data.PayrollStatus
import com.cholebhature.apnaims.data.approveByAdmin
import com.cholebhature.apnaims.data.approveByHod
import com.cholebhature.apnaims.data.reject
import com.cholebhature.apnaims.data.resolveStudentLifecycleStatus
import com.cholebhature.apnaims.data.toFormData as toAdmissionFormData
import com.cholebhature.apnaims.data.toRecord
import com.cholebhature.apnaims.data.toFormData as toEmployeeFormData
import com.cholebhature.apnaims.data.toRecord as toEmployeeRecord
import com.cholebhature.apnaims.ui.admission.AdmissionListScreen
import com.cholebhature.apnaims.ui.admission.NewAdmissionFormScreen
import com.cholebhature.apnaims.ui.dashboard.AdminDashboardScreen
import com.cholebhature.apnaims.ui.dashboard.AdminSettingsScreen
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
import com.cholebhature.apnaims.ui.shared.ModulePreviewScreen
import com.cholebhature.apnaims.ui.role.HodDashboardScreen
import com.cholebhature.apnaims.ui.role.HodPendingApprovalsScreen
import com.cholebhature.apnaims.ui.role.HodReviewLeaveRequestScreen
import com.cholebhature.apnaims.ui.role.StudentDashboardScreen
import com.cholebhature.apnaims.ui.theme.ApnaImsTheme
import java.text.SimpleDateFormat
import java.util.Calendar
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
    ADMIN_SETTINGS,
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
    HOD_REVIEW_LEAVE_REQUEST,
    MODULE_PREVIEW
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    var screen by rememberSaveable { mutableStateOf(AppScreen.LOGIN) }
    var loggedInRole by rememberSaveable { mutableStateOf<UserRole?>(null) }
    var admissionStep by rememberSaveable { mutableStateOf(1) }
    var adminSettings by remember { mutableStateOf(AdminSettingsStorage.load(context)) }
    var admissionDraft by remember { mutableStateOf(AdmissionFormData()) }
    var admissionRecords by remember { mutableStateOf(AdmissionStorage.load(context)) }
    var editingAdmissionId by rememberSaveable { mutableStateOf<String?>(null) }
    var employeeDraft by remember { mutableStateOf(EmployeeFormData()) }
    var employeeRecords by remember { mutableStateOf(EmployeeStorage.load(context)) }
    var editingEmployeeId by rememberSaveable { mutableStateOf<String?>(null) }
    var leaveRequests by remember { mutableStateOf(LeaveRequestStorage.load(context)) }
    var payrollCurrentMonthDecisions by remember { mutableStateOf(PayrollDecisionStorage.loadCurrentMonth(context)) }
    var employeeLeaveForm by remember { mutableStateOf(EmployeeLeaveFormData()) }
    var selectedPayslip by remember { mutableStateOf<EmployeePayslipUi?>(null) }
    var selectedHodRequestId by rememberSaveable { mutableStateOf<String?>(null) }
    var previewModuleTitle by rememberSaveable { mutableStateOf("") }
    var selectedEmployeeProfileId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedStudentProfileId by rememberSaveable { mutableStateOf<String?>(null) }
    var profileBackTarget by rememberSaveable { mutableStateOf<AppScreen?>(null) }

    val activeEmployee = employeeRecords.firstOrNull { normalizeEmployeeLifecycleStatus(it.status) == "Active" }
        ?: employeeRecords.firstOrNull()
    val activeStudent = admissionRecords.firstOrNull { it.studentStatus == "Active" }
        ?: admissionRecords.firstOrNull()
    val selectedEmployeeProfile = selectedEmployeeProfileId?.let { profileId ->
        employeeRecords.firstOrNull { it.employeeId == profileId }
    } ?: activeEmployee
    val selectedStudentProfile = selectedStudentProfileId?.let { profileId ->
        admissionRecords.firstOrNull { it.uniqueId == profileId }
    } ?: activeStudent

    LaunchedEffect(Unit) {
        adminSettings = AdminSettingsStorage.load(context)
        admissionRecords = normalizeAdmissionsLifecycle(AdmissionStorage.load(context)).also {
            AdmissionStorage.save(context, it)
        }
        employeeRecords = normalizeEmployeesLifecycle(EmployeeStorage.load(context)).also {
            EmployeeStorage.save(context, it)
        }
        leaveRequests = LeaveRequestStorage.load(context)
        payrollCurrentMonthDecisions = PayrollDecisionStorage.loadCurrentMonth(context)
    }

    BackHandler(enabled = screen != AppScreen.LOGIN) {
        when (screen) {
            AppScreen.NEW_ADMISSION_FORM -> {
                if (admissionStep > 1) {
                    admissionStep -= 1
                } else {
                    screen = AppScreen.ADMISSION_LIST
                }
            }

            AppScreen.NEW_EMPLOYEE_FORM -> screen = AppScreen.HR_LIST
            AppScreen.ADMISSION_LIST -> screen = AppScreen.ADMIN_DASHBOARD
            AppScreen.ADMIN_SETTINGS -> screen = AppScreen.ADMIN_DASHBOARD
            AppScreen.HR_LIST -> screen = AppScreen.ADMIN_DASHBOARD
            AppScreen.HR_PAYROLL_DASHBOARD -> screen = AppScreen.HR_LIST
            AppScreen.HR_LEAVE_MANAGEMENT -> {
                screen = if (loggedInRole == UserRole.HOD_MANAGER) AppScreen.HOD_DASHBOARD else AppScreen.HR_LIST
            }

            AppScreen.EMPLOYEE_PAYSLIPS,
            AppScreen.EMPLOYEE_APPLY_LEAVE,
            AppScreen.EMPLOYEE_LEAVE_HISTORY,
            AppScreen.EMPLOYEE_MY_PROFILE -> {
                screen = profileBackTarget ?: if (loggedInRole == UserRole.ADMIN_PRINCIPAL) AppScreen.ADMIN_DASHBOARD else AppScreen.EMPLOYEE_DASHBOARD
                profileBackTarget = null
            }

            AppScreen.EMPLOYEE_PAYSLIP_DETAILS -> screen = AppScreen.EMPLOYEE_PAYSLIPS
            AppScreen.STUDENT_MY_PROFILE -> {
                screen = profileBackTarget ?: if (loggedInRole == UserRole.ADMIN_PRINCIPAL) AppScreen.ADMIN_DASHBOARD else AppScreen.STUDENT_DASHBOARD
                profileBackTarget = null
            }
            AppScreen.HOD_LEAVE_APPROVALS -> screen = AppScreen.HOD_DASHBOARD
            AppScreen.HOD_REVIEW_LEAVE_REQUEST -> screen = AppScreen.HOD_LEAVE_APPROVALS
            AppScreen.MODULE_PREVIEW -> screen = AppScreen.ADMIN_DASHBOARD

            AppScreen.ADMIN_DASHBOARD,
            AppScreen.EMPLOYEE_DASHBOARD,
            AppScreen.STUDENT_DASHBOARD,
            AppScreen.HOD_DASHBOARD -> {
                loggedInRole = null
                screen = AppScreen.LOGIN
            }

            AppScreen.LOGIN -> Unit
        }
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
            onOpenSettings = { screen = AppScreen.ADMIN_SETTINGS },
            onAdmissionClick = { screen = AppScreen.ADMISSION_LIST },
            onHrClick = { screen = AppScreen.HR_LIST },
            onUnsupportedModuleClick = { titleRes ->
                previewModuleTitle = context.getString(titleRes)
                screen = AppScreen.MODULE_PREVIEW
            }
        )

        AppScreen.ADMIN_SETTINGS -> AdminSettingsScreen(
            settings = adminSettings,
            onBack = { screen = AppScreen.ADMIN_DASHBOARD },
            onSave = { updated ->
                adminSettings = updated
                AdminSettingsStorage.save(context, updated)
                Toast.makeText(context, "Settings saved", Toast.LENGTH_SHORT).show()
            }
        )

        AppScreen.ADMISSION_LIST -> AdmissionListScreen(
            admissions = admissionRecords,
            onBack = { screen = AppScreen.ADMIN_DASHBOARD },
            onOpenStudentProfile = { admission ->
                selectedStudentProfileId = admission.uniqueId
                profileBackTarget = AppScreen.ADMISSION_LIST
                screen = AppScreen.STUDENT_MY_PROFILE
            },
            onEditAdmission = { admission ->
                editingAdmissionId = admission.uniqueId
                admissionDraft = admission.toAdmissionFormData()
                admissionStep = 1
                screen = AppScreen.NEW_ADMISSION_FORM
            },
            onToggleAdmissionStatus = { admission ->
                val nextStatus = if (admission.studentStatus.equals("inactive", true)) "Active" else "Inactive"
                admissionRecords = admissionRecords.map { record ->
                    if (record.uniqueId == admission.uniqueId) {
                        record.copy(studentStatus = resolveStudentLifecycleStatus(nextStatus, record.batch))
                    } else {
                        record
                    }
                }
                AdmissionStorage.save(context, admissionRecords)
                Toast.makeText(context, "Student status updated", Toast.LENGTH_SHORT).show()
            },
            onDeleteAdmission = { admission ->
                admissionRecords = admissionRecords.filterNot { it.uniqueId == admission.uniqueId }
                AdmissionStorage.save(context, admissionRecords)
                Toast.makeText(context, "Student removed from list", Toast.LENGTH_SHORT).show()
            },
            onAddAdmission = {
                editingAdmissionId = null
                admissionStep = 1
                val nextStudentId = if (adminSettings.autoGenerateUniqueId) {
                    generateUniqueRecordId("STU", admissionRecords.map { it.uniqueId }.toSet())
                } else {
                    ""
                }
                admissionDraft = AdmissionFormData(uniqueId = nextStudentId)
                screen = AppScreen.NEW_ADMISSION_FORM
            }
        )

        AppScreen.NEW_ADMISSION_FORM -> NewAdmissionFormScreen(
            step = admissionStep,
            formData = admissionDraft,
            courseOptions = adminSettings.courses,
            batchOptions = adminSettings.batches,
            subjectOptions = buildSubjectOptions(adminSettings),
            studentCategoryOptions = adminSettings.studentCategories,
            autoGenerateUniqueId = adminSettings.autoGenerateUniqueId,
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
                val admissionError = validateAdmissionDraft(admissionDraft, adminSettings)
                if (admissionError != null) {
                    Toast.makeText(context, admissionError, Toast.LENGTH_SHORT).show()
                    return@NewAdmissionFormScreen
                }

                val currentIds = admissionRecords.map { it.uniqueId }.toSet()
                val editingId = editingAdmissionId
                val resolvedStudentId = resolveStudentId(
                    draft = admissionDraft,
                    autoGenerateId = adminSettings.autoGenerateUniqueId,
                    existingIds = currentIds,
                    editingId = editingId
                ) ?: run {
                    Toast.makeText(context, "Student ID is required and must be unique", Toast.LENGTH_SHORT).show()
                    return@NewAdmissionFormScreen
                }

                if (editingId != null) {
                    val existing = admissionRecords.firstOrNull { it.uniqueId == editingId }
                    if (existing != null) {
                        val updated = admissionDraft
                            .copy(uniqueId = resolvedStudentId)
                            .toRecord(resolvedStudentId, createdAtOverride = existing.createdAt)
                        admissionRecords = admissionRecords.map { if (it.uniqueId == editingId) updated else it }
                        AdmissionStorage.save(context, admissionRecords)
                        Toast.makeText(context, "Student record updated", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val newRecord = admissionDraft.copy(uniqueId = resolvedStudentId).toRecord(resolvedStudentId)
                    admissionRecords = listOf(newRecord) + admissionRecords
                    AdmissionStorage.save(context, admissionRecords)
                    Toast.makeText(context, context.getString(R.string.admission_submitted), Toast.LENGTH_SHORT).show()
                }

                editingAdmissionId = null
                admissionStep = 1
                val nextStudentId = if (adminSettings.autoGenerateUniqueId) {
                    generateUniqueRecordId("STU", admissionRecords.map { it.uniqueId }.toSet())
                } else {
                    ""
                }
                admissionDraft = AdmissionFormData(uniqueId = nextStudentId)
                screen = AppScreen.ADMISSION_LIST
            }
        )

        AppScreen.HR_LIST -> HrEmployeesScreen(
            employees = employeeRecords,
            onBack = { screen = AppScreen.ADMIN_DASHBOARD },
            onOpenPayroll = { screen = AppScreen.HR_PAYROLL_DASHBOARD },
            onOpenLeave = { screen = AppScreen.HR_LEAVE_MANAGEMENT },
            onOpenEmployeeProfile = { employee ->
                selectedEmployeeProfileId = employee.employeeId
                profileBackTarget = AppScreen.HR_LIST
                screen = AppScreen.EMPLOYEE_MY_PROFILE
            },
            onEditEmployee = { employee ->
                editingEmployeeId = employee.employeeId
                employeeDraft = employee.toEmployeeFormData()
                screen = AppScreen.NEW_EMPLOYEE_FORM
            },
            onToggleEmployeeStatus = { employee ->
                val normalizedCurrent = normalizeEmployeeLifecycleStatus(employee.status)
                val nextStatus = if (normalizedCurrent == "Inactive") "Active" else "Inactive"
                employeeRecords = employeeRecords.map { record ->
                    if (record.employeeId == employee.employeeId) record.copy(status = nextStatus) else record
                }
                EmployeeStorage.save(context, employeeRecords)
                Toast.makeText(context, "Employee status updated", Toast.LENGTH_SHORT).show()
            },
            onDeleteEmployee = { employee ->
                employeeRecords = employeeRecords.filterNot { it.employeeId == employee.employeeId }
                EmployeeStorage.save(context, employeeRecords)

                leaveRequests = leaveRequests.filterNot { it.employeeId == employee.employeeId }
                LeaveRequestStorage.save(context, leaveRequests)

                payrollCurrentMonthDecisions = payrollCurrentMonthDecisions - employee.employeeId
                PayrollDecisionStorage.saveCurrentMonth(context, payrollCurrentMonthDecisions)

                Toast.makeText(context, "Employee removed from list", Toast.LENGTH_SHORT).show()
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
                val employeeError = validateEmployeeDraft(employeeDraft)
                if (employeeError != null) {
                    Toast.makeText(context, employeeError, Toast.LENGTH_SHORT).show()
                    return@AddEmployeeScreen
                }

                val editingId = editingEmployeeId
                val normalizedDraft = employeeDraft.copy(status = normalizeEmployeeLifecycleStatus(employeeDraft.status))
                if (editingId != null) {
                    val existing = employeeRecords.firstOrNull { it.employeeId == editingId }
                    if (existing != null) {
                        val updated = normalizedDraft
                            .copy(employeeId = existing.employeeId)
                            .toEmployeeRecord(existing.employeeId, createdAtOverride = existing.createdAt)
                        employeeRecords = employeeRecords.map { if (it.employeeId == editingId) updated else it }
                        EmployeeStorage.save(context, employeeRecords)
                        Toast.makeText(context, "Employee record updated", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val nextEmployeeId = generateUniqueRecordId("EMP", employeeRecords.map { it.employeeId }.toSet())
                    val newEmployee = normalizedDraft.copy(employeeId = nextEmployeeId).toEmployeeRecord(nextEmployeeId)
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
            loadPayrollDecisions = { monthKey ->
                if (monthKey == PayrollDecisionStorage.currentMonthKey()) {
                    payrollCurrentMonthDecisions
                } else {
                    PayrollDecisionStorage.loadForMonth(context, monthKey)
                }
            },
            onApprovePayslip = { employeeId, monthKey ->
                val base = if (monthKey == PayrollDecisionStorage.currentMonthKey()) {
                    payrollCurrentMonthDecisions
                } else {
                    PayrollDecisionStorage.loadForMonth(context, monthKey)
                }
                val updated = base + (employeeId to PayrollDecision(status = PayrollStatus.APPROVED))
                PayrollDecisionStorage.saveForMonth(context, monthKey, updated)
                if (monthKey == PayrollDecisionStorage.currentMonthKey()) {
                    payrollCurrentMonthDecisions = updated
                }
                Toast.makeText(context, "Payslip approved", Toast.LENGTH_SHORT).show()
            },
            onRejectPayslip = { employeeId, reason, monthKey ->
                val base = if (monthKey == PayrollDecisionStorage.currentMonthKey()) {
                    payrollCurrentMonthDecisions
                } else {
                    PayrollDecisionStorage.loadForMonth(context, monthKey)
                }
                val updated = base + (employeeId to PayrollDecision(status = PayrollStatus.REJECTED, rejectionReason = reason))
                PayrollDecisionStorage.saveForMonth(context, monthKey, updated)
                if (monthKey == PayrollDecisionStorage.currentMonthKey()) {
                    payrollCurrentMonthDecisions = updated
                }
                Toast.makeText(context, "Payslip rejected", Toast.LENGTH_SHORT).show()
            },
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
            payrollDecision = activeEmployee?.employeeId?.let { payrollCurrentMonthDecisions[it] },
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
            onOpenProfile = {
                selectedEmployeeProfileId = activeEmployee?.employeeId
                profileBackTarget = AppScreen.EMPLOYEE_DASHBOARD
                screen = AppScreen.EMPLOYEE_MY_PROFILE
            }
        )

        AppScreen.EMPLOYEE_PAYSLIPS -> EmployeePayslipsScreen(
            employee = activeEmployee,
            payslips = buildEmployeePayslips(activeEmployee, activeEmployee?.employeeId?.let { payrollCurrentMonthDecisions[it] }),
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

                val leaveError = validateLeaveRequestDraft(employeeLeaveForm)
                if (leaveError != null) {
                    Toast.makeText(context, leaveError, Toast.LENGTH_SHORT).show()
                    return@EmployeeApplyLeaveScreen
                }

                val dayCount = employeeLeaveForm.numberOfDays.toIntOrNull()
                    ?: calculateDaysBetween(employeeLeaveForm.fromDate, employeeLeaveForm.toDate)
                    ?: 1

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
            employee = selectedEmployeeProfile,
            onBack = {
                screen = profileBackTarget ?: if (loggedInRole == UserRole.ADMIN_PRINCIPAL) AppScreen.ADMIN_DASHBOARD else AppScreen.EMPLOYEE_DASHBOARD
                profileBackTarget = null
            }
        )

        AppScreen.STUDENT_DASHBOARD -> StudentDashboardScreen(
            student = activeStudent,
            onSignOut = {
                loggedInRole = null
                screen = AppScreen.LOGIN
            },
            onOpenProfile = {
                selectedStudentProfileId = activeStudent?.uniqueId
                profileBackTarget = AppScreen.STUDENT_DASHBOARD
                screen = AppScreen.STUDENT_MY_PROFILE
            }
        )

        AppScreen.STUDENT_MY_PROFILE -> StudentMyProfileScreen(
            student = selectedStudentProfile,
            onBack = {
                screen = profileBackTarget ?: if (loggedInRole == UserRole.ADMIN_PRINCIPAL) AppScreen.ADMIN_DASHBOARD else AppScreen.STUDENT_DASHBOARD
                profileBackTarget = null
            }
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

        AppScreen.MODULE_PREVIEW -> ModulePreviewScreen(
            moduleTitle = previewModuleTitle,
            onBack = { screen = AppScreen.ADMIN_DASHBOARD }
        )
    }
}

private fun normalizeAdmissionsLifecycle(records: List<AdmissionRecord>): List<AdmissionRecord> {
    return records.map { record ->
        val normalizedStatus = resolveStudentLifecycleStatus(record.studentStatus, record.batch)
        if (normalizedStatus == record.studentStatus) record else record.copy(studentStatus = normalizedStatus)
    }
}

private fun normalizeEmployeesLifecycle(records: List<EmployeeRecord>): List<EmployeeRecord> {
    return records.map { record ->
        val normalizedStatus = normalizeEmployeeLifecycleStatus(record.status)
        if (normalizedStatus == record.status) record else record.copy(status = normalizedStatus)
    }
}

private fun normalizeEmployeeLifecycleStatus(status: String): String {
    return when (status.trim().lowercase()) {
        "active" -> "Active"
        "on leave" -> "On Leave"
        "exited", "inactive", "left", "end of job", "ended" -> "Inactive"
        else -> "Inactive"
    }
}

private fun calculateDaysBetween(fromDate: String, toDate: String): Int? {
    val from = parseStrictDate(fromDate, "dd-MM-yyyy") ?: return null
    val to = parseStrictDate(toDate, "dd-MM-yyyy") ?: return null
    if (to.before(from)) return null

    val diffMs = to.time - from.time
    return ((diffMs / (24L * 60L * 60L * 1000L)) + 1L).toInt()
}

private fun generateUniqueRecordId(prefix: String, existing: Set<String>): String {
    var candidate: String
    do {
        candidate = "$prefix-${UUID.randomUUID().toString().replace("-", "").take(8).uppercase(Locale.US)}"
    } while (candidate in existing)
    return candidate
}

private fun resolveStudentId(
    draft: AdmissionFormData,
    autoGenerateId: Boolean,
    existingIds: Set<String>,
    editingId: String?
): String? {
    if (autoGenerateId) {
        return editingId ?: generateUniqueRecordId("STU", existingIds)
    }

    val entered = draft.uniqueId.trim()
    if (entered.isBlank()) return null

    val duplicate = existingIds.any { it.equals(entered, ignoreCase = true) && it != editingId }
    if (duplicate) return null

    return entered
}

private fun buildSubjectOptions(settings: AdminSettings): List<String> {
    val base = settings.subjects.map { it.trim() }.filter { it.isNotBlank() }
    if (settings.includeElectives) {
        return (base + "Electives").distinct()
    }
    return base.distinct()
}

private fun validateEmployeeDraft(draft: EmployeeFormData): String? {
    val required = listOf(
        "Full Name" to draft.fullName,
        "Date of Birth" to draft.dob,
        "Gender" to draft.gender,
        "Department" to draft.department,
        "Designation" to draft.designation,
        "Date of Joining" to draft.joiningDate,
        "Employment Type" to draft.employmentType,
        "Phone" to draft.phone,
        "Email" to draft.email,
        "Emergency Contact" to draft.emergencyContact,
        "Basic Salary" to draft.basicSalary,
        "Allowances" to draft.allowances,
        "Deductions" to draft.deductions,
        "Bank Account Number" to draft.bankAccountNumber,
        "IFSC / Bank Name" to draft.ifscBankName
    )

    required.firstOrNull { it.second.isBlank() }?.let {
        return "${it.first} is required"
    }

    if (draft.fullName.trim().length < 3) {
        return "Full Name must have at least 3 characters"
    }

    val dob = parseStrictDate(draft.dob, "MM/dd/yyyy")
        ?: return "Date of Birth must be in MM/dd/yyyy format"
    val joining = parseStrictDate(draft.joiningDate, "MM/dd/yyyy")
        ?: return "Date of Joining must be in MM/dd/yyyy format"

    if (joining.before(dob)) {
        return "Date of Joining cannot be before Date of Birth"
    }

    val today = java.util.Date()
    if (joining.after(today)) {
        return "Date of Joining cannot be in the future"
    }

    if (!isPhoneInputAllowed(draft.phone)) {
        return "Phone number can contain only digits and + - ( )"
    }

    if (countDigits(draft.phone) !in 10..15) {
        return "Phone number must have 10 to 15 digits"
    }

    if (!isValidEmail(draft.email)) {
        return "Please enter a valid email address"
    }

    if (!draft.basicSalary.all { it.isDigit() }) return "Basic Salary must contain only numbers"
    if (!draft.allowances.all { it.isDigit() }) return "Allowances must contain only numbers"
    if (!draft.deductions.all { it.isDigit() }) return "Deductions must contain only numbers"
    if (!draft.bankAccountNumber.all { it.isDigit() }) return "Bank Account Number must contain only numbers"

    val basic = draft.basicSalary.toIntOrNull()
        ?: return "Basic Salary must be numeric"
    val allowances = draft.allowances.toIntOrNull()
        ?: return "Allowances must be numeric"
    val deductions = draft.deductions.toIntOrNull()
        ?: return "Deductions must be numeric"

    if (basic <= 0) return "Basic Salary must be greater than 0"
    if (allowances < 0 || deductions < 0) return "Allowances and Deductions cannot be negative"
    if (deductions > basic + allowances) return "Deductions cannot exceed total earnings"

    if (draft.customFields.any { it.label.isBlank() xor it.value.isBlank() }) {
        return "Custom fields must have both name and value"
    }

    return null
}

private fun validateAdmissionDraft(draft: AdmissionFormData, settings: AdminSettings): String? {
    if (!settings.autoGenerateUniqueId && draft.uniqueId.trim().isBlank()) {
        return "Unique ID is required when Auto Generate Unique ID is turned off"
    }

    val required = listOf(
        "Full Name" to draft.fullName,
        "Date of Birth" to draft.dateOfBirth,
        "Gender" to draft.gender,
        "Primary Guardian Name" to draft.primaryGuardianName,
        "Relationship" to draft.relationship,
        "Guardian Phone" to draft.guardianPhone,
        "Guardian Email" to draft.guardianEmail,
        "Emergency Contact Name" to draft.emergencyContactName,
        "Emergency Contact Phone" to draft.emergencyPhone,
        "School/College Name" to draft.schoolCollegeName,
        "Year of Passing" to draft.yearOfPassing,
        "Grade/Percentage" to draft.gradePercentage,
        "Course" to draft.course,
        "Batch" to draft.batch,
        "Preferred Subject" to draft.preferredSubject,
        "Student Category" to draft.studentCategory
    )

    required.firstOrNull { it.second.isBlank() }?.let {
        return "${it.first} is required"
    }

    if (draft.fullName.trim().length < 3) {
        return "Student name must have at least 3 characters"
    }

    val dob = parseStrictDate(draft.dateOfBirth, "MM/dd/yyyy")
        ?: return "Date of Birth must be in MM/dd/yyyy format"
    if (dob.after(java.util.Date())) {
        return "Date of Birth cannot be in the future"
    }

    if (!isPhoneInputAllowed(draft.guardianPhone)) {
        return "Guardian phone can contain only digits and + - ( )"
    }

    if (countDigits(draft.guardianPhone) !in 10..15) {
        return "Guardian phone must have 10 to 15 digits"
    }

    if (!isPhoneInputAllowed(draft.emergencyPhone)) {
        return "Emergency contact phone can contain only digits and + - ( )"
    }

    if (countDigits(draft.emergencyPhone) !in 10..15) {
        return "Emergency contact phone must have 10 to 15 digits"
    }

    if (!isValidEmail(draft.guardianEmail)) {
        return "Please enter a valid guardian email"
    }

    val year = draft.yearOfPassing.toIntOrNull() ?: return "Year of Passing must be a valid year"
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    if (year !in 1950..currentYear) {
        return "Year of Passing must be between 1950 and current year"
    }

    val gradeText = draft.gradePercentage.trim()
    if (!isValidGradeInput(gradeText)) {
        return "Grade/Percentage should be like 85% or 3.8"
    }

    if (draft.course !in settings.courses) {
        return "Please choose a valid course from admin settings"
    }

    if (draft.batch !in settings.batches) {
        return "Please choose a valid batch from admin settings"
    }

    val subjectOptions = buildSubjectOptions(settings)
    if (draft.preferredSubject !in subjectOptions) {
        return "Please choose a valid subject from admin settings"
    }

    if (draft.studentCategory !in settings.studentCategories) {
        return "Please choose a valid student category from admin settings"
    }

    if (draft.customFields.any { it.label.isBlank() xor it.value.isBlank() }) {
        return "Custom fields must have both name and value"
    }

    return null
}

private fun validateLeaveRequestDraft(draft: EmployeeLeaveFormData): String? {
    if (draft.leaveType.isBlank()) return "Leave Type is required"
    if (draft.fromDate.isBlank() || draft.toDate.isBlank()) return "From Date and To Date are required"
    if (draft.reason.trim().length < 10) return "Reason must be at least 10 characters"

    val from = parseStrictDate(draft.fromDate, "dd-MM-yyyy")
        ?: return "From Date must be in dd-MM-yyyy format"
    val to = parseStrictDate(draft.toDate, "dd-MM-yyyy")
        ?: return "To Date must be in dd-MM-yyyy format"

    if (to.before(from)) {
        return "End date cannot be before start date"
    }

    val computedDays = calculateDaysBetween(draft.fromDate, draft.toDate)
        ?: return "Invalid leave dates"

    if (draft.numberOfDays.isNotBlank()) {
        val enteredDays = draft.numberOfDays.toIntOrNull()
            ?: return "Number of Days must be numeric"
        if (enteredDays <= 0) return "Number of Days must be greater than 0"
        if (enteredDays != computedDays) {
            return "Number of Days should be $computedDays for selected dates"
        }
    }

    return null
}

private fun parseStrictDate(value: String, pattern: String): java.util.Date? {
    return try {
        val format = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
        val parsed = format.parse(value) ?: return null
        if (format.format(parsed) == value) parsed else null
    } catch (_: Exception) {
        null
    }
}

private fun countDigits(value: String): Int = value.count { it.isDigit() }

private fun isPhoneInputAllowed(value: String): Boolean {
    return value.all { it.isDigit() || it == '+' || it == '-' || it == '(' || it == ')' || it == ' ' }
}

private fun isValidEmail(email: String): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
}

private fun isValidGradeInput(value: String): Boolean {
    val cleaned = value.trim().replace("GPA", "", ignoreCase = true).trim()
    if (cleaned.endsWith("%")) {
        val percentage = cleaned.removeSuffix("%").trim().toDoubleOrNull() ?: return false
        return percentage in 0.0..100.0
    }

    val gpa = cleaned.toDoubleOrNull() ?: return false
    return gpa in 0.0..10.0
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
    val institutionLogoResId = remember {
        context.resources.getIdentifier("institution_logo", "drawable", context.packageName)
    }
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
        if (institutionLogoResId != 0) {
            Card(
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier.size(92.dp)
            ) {
                Image(
                    painter = painterResource(id = institutionLogoResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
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