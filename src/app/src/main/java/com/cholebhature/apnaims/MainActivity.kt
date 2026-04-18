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
import com.cholebhature.apnaims.data.AdmissionStorage
import com.cholebhature.apnaims.data.EmployeeFormData
import com.cholebhature.apnaims.data.EmployeeStorage
import com.cholebhature.apnaims.data.toRecord
import com.cholebhature.apnaims.data.toRecord as toEmployeeRecord
import com.cholebhature.apnaims.ui.admission.AdmissionListScreen
import com.cholebhature.apnaims.ui.admission.NewAdmissionFormScreen
import com.cholebhature.apnaims.ui.dashboard.AdminDashboardScreen
import com.cholebhature.apnaims.ui.hr.AddEmployeeScreen
import com.cholebhature.apnaims.ui.hr.HrEmployeesScreen
import com.cholebhature.apnaims.ui.theme.ApnaImsTheme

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
    NEW_EMPLOYEE_FORM
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    var screen by rememberSaveable { mutableStateOf(AppScreen.LOGIN) }
    var admissionStep by rememberSaveable { mutableStateOf(1) }
    var admissionDraft by remember { mutableStateOf(AdmissionFormData()) }
    var admissionRecords by remember { mutableStateOf(AdmissionStorage.load(context)) }
    var employeeDraft by remember { mutableStateOf(EmployeeFormData()) }
    var employeeRecords by remember { mutableStateOf(EmployeeStorage.load(context)) }

    LaunchedEffect(Unit) {
        admissionRecords = AdmissionStorage.load(context)
        employeeRecords = EmployeeStorage.load(context)
    }

    when (screen) {
        AppScreen.LOGIN -> LoginRoleScreen(
            onRoleLogin = { selectedRole ->
                if (selectedRole == UserRole.ADMIN_PRINCIPAL) {
                    screen = AppScreen.ADMIN_DASHBOARD
                } else {
                    Toast.makeText(
                        context,
                        context.getString(R.string.dashboard_coming_soon, context.getString(selectedRole.labelRes)),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )

        AppScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(
            onSignOut = { screen = AppScreen.LOGIN },
            onAdmissionClick = { screen = AppScreen.ADMISSION_LIST },
            onHrClick = { screen = AppScreen.HR_LIST }
        )

        AppScreen.ADMISSION_LIST -> AdmissionListScreen(
            admissions = admissionRecords,
            onBack = { screen = AppScreen.ADMIN_DASHBOARD },
            onAddAdmission = {
                admissionStep = 1
                admissionDraft = AdmissionFormData()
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
                val newRecord = admissionDraft.toRecord(admissionRecords.size)
                admissionRecords = listOf(newRecord) + admissionRecords
                AdmissionStorage.save(context, admissionRecords)
                Toast.makeText(context, context.getString(R.string.admission_submitted), Toast.LENGTH_SHORT).show()
                admissionStep = 1
                admissionDraft = AdmissionFormData()
                screen = AppScreen.ADMISSION_LIST
            }
        )

        AppScreen.HR_LIST -> HrEmployeesScreen(
            employees = employeeRecords,
            onBack = { screen = AppScreen.ADMIN_DASHBOARD },
            onAddEmployee = {
                employeeDraft = EmployeeFormData()
                screen = AppScreen.NEW_EMPLOYEE_FORM
            }
        )

        AppScreen.NEW_EMPLOYEE_FORM -> AddEmployeeScreen(
            formData = employeeDraft,
            onFormDataChange = { employeeDraft = it },
            onBack = { screen = AppScreen.HR_LIST },
            onCancel = { screen = AppScreen.HR_LIST },
            onSubmit = {
                val newEmployee = employeeDraft.toEmployeeRecord(employeeRecords.size)
                employeeRecords = listOf(newEmployee) + employeeRecords
                EmployeeStorage.save(context, employeeRecords)
                Toast.makeText(context, context.getString(R.string.employee_saved), Toast.LENGTH_SHORT).show()
                employeeDraft = EmployeeFormData()
                screen = AppScreen.HR_LIST
            }
        )
    }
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