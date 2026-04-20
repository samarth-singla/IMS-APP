package com.cholebhature.apnaims.ui.hr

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import coil.compose.AsyncImage
import com.cholebhature.apnaims.data.CustomFieldEntry
import com.cholebhature.apnaims.data.EmployeeFormData
import com.cholebhature.apnaims.data.EmployeeRecord
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HrEmployeesScreen(
    employees: List<EmployeeRecord>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onOpenPayroll: () -> Unit,
    onOpenLeave: () -> Unit,
    onOpenEmployeeProfile: (EmployeeRecord) -> Unit,
    onEditEmployee: (EmployeeRecord) -> Unit,
    onToggleEmployeeStatus: (EmployeeRecord) -> Unit,
    onDeleteEmployee: (EmployeeRecord) -> Unit,
    onAddEmployee: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("All") }

    val filteredEmployees = employees.filter {
        val normalizedStatus = normalizeEmployeeStatus(it.status)
        val q = query.trim().lowercase()
        val queryMatch = q.isEmpty() ||
            it.fullName.lowercase().contains(q) ||
            it.employeeId.lowercase().contains(q)

        val statusMatch = when (activeFilter) {
            "All" -> true
            else -> normalizedStatus.equals(activeFilter, ignoreCase = true)
        }

        queryMatch && statusMatch
    }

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
                text = "HUMAN RESOURCES",
                color = Color(0xFF171717),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        SearchField(
            placeholder = "Search employee...",
            value = query,
            onValueChange = { query = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onAddEmployee,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("ADD EMPLOYEE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, letterSpacing = 1.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("All", "Active", "On Leave", "Inactive").forEach { status ->
                val selected = activeFilter == status
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Color.Black else Color(0xFFD5D5D8),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { activeFilter = status }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = status,
                        color = if (selected) Color.White else Color(0xFF373737),
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            HrQuickCard(
                icon = Icons.Outlined.Wallet,
                label = "PAYROLL",
                modifier = Modifier.weight(1f),
                onClick = onOpenPayroll
            )
            HrQuickCard(
                icon = Icons.Outlined.CalendarMonth,
                label = "LEAVE",
                modifier = Modifier.weight(1f),
                onClick = onOpenLeave
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "STAFF DIRECTORY",
            color = Color(0xFF787A80),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredEmployees.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Text("No employees found.", color = Color(0xFF70757F), modifier = Modifier.padding(14.dp))
            }
        }

        filteredEmployees.forEach { employee ->
            val normalizedStatus = normalizeEmployeeStatus(employee.status)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clickable { onOpenEmployeeProfile(employee) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (employee.photoUri.isNotBlank()) {
                        AsyncImage(
                            model = Uri.parse(employee.photoUri),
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
                                .background(Color(0xFFE5E6EA), RoundedCornerShape(2.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Person, contentDescription = null, tint = Color(0xFF8A8E96))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = employee.fullName.ifBlank { "Unnamed Employee" },
                            color = Color(0xFF1D2128),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "EMP ID: #${employee.employeeId}",
                            color = Color(0xFF8A8F99),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Badge, contentDescription = null, tint = Color(0xFF787F8C), modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = employee.designation.ifBlank { "Designation" },
                                color = Color(0xFF4D525B),
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF2F5FB), RoundedCornerShape(8.dp))
                                .clickable { onToggleEmployeeStatus(employee) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (normalizedStatus.equals("Inactive", true)) "Mark Active" else "Mark Inactive",
                                color = Color(0xFF335C9B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                if (normalizedStatus.equals("Active", true)) Color.Black else Color(0xFFD9D9DD),
                                RoundedCornerShape(0.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = normalizedStatus.uppercase(),
                            color = if (normalizedStatus.equals("Active", true)) Color.White else Color(0xFF2F333B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(onClick = { onEditEmployee(employee) }, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = Color(0xFF3F4754),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { onDeleteEmployee(employee) }, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = Color(0xFFC54B4B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddEmployeeScreen(
    formData: EmployeeFormData,
    modifier: Modifier = Modifier,
    onFormDataChange: (EmployeeFormData) -> Unit,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onSubmit: () -> Unit
) {
    val context = LocalContext.current
    var phoneError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var basicSalaryError by remember { mutableStateOf<String?>(null) }
    var allowancesError by remember { mutableStateOf<String?>(null) }
    var deductionsError by remember { mutableStateOf<String?>(null) }
    var bankAccountError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
            }
            onFormDataChange(formData.copy(photoUri = uri.toString()))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF202329))
            }
            Text("New Employee", color = Color(0xFF191C22), fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.MoreVert, contentDescription = null, tint = Color(0xFF8B909A), modifier = Modifier.size(18.dp))
        }

        Column(modifier = Modifier.padding(10.dp)) {
            EmployeeSection(title = "PERSONAL DETAILS") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .border(1.dp, Color(0xFFDFE3EA), RoundedCornerShape(8.dp))
                        .background(Color(0xFFF9FAFC), RoundedCornerShape(8.dp))
                        .clickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (formData.photoUri.isNotBlank()) {
                        AsyncImage(
                            model = Uri.parse(formData.photoUri),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(90.dp)
                                .background(Color(0xFFE2E6EE), RoundedCornerShape(10.dp))
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(Color(0xFFE3E6ED), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Person, contentDescription = null, tint = Color(0xFF98A0AE))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Photo Upload", color = Color(0xFF9AA0AA), fontSize = 11.sp)
                        }
                    }
                }

                LabeledInput("Full Name", "e.g. Johnathan Doe", formData.fullName) {
                    onFormDataChange(formData.copy(fullName = it))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        LabeledDateInput("Date of Birth", "mm/dd/yyyy", formData.dob, "MM/dd/yyyy") {
                            onFormDataChange(formData.copy(dob = it))
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        LabeledDropdownInput(
                            label = "Gender",
                            selectedValue = formData.gender,
                            placeholder = "Select",
                            options = listOf("Male", "Female", "Other")
                        ) { selected -> onFormDataChange(formData.copy(gender = selected)) }
                    }
                }

                LabeledInput(
                    label = "Employee ID",
                    placeholder = "Auto-generated",
                    value = formData.employeeId,
                    readOnly = true,
                    onValueChange = {}
                )
            }

            EmployeeSection(title = "JOB DETAILS") {
                LabeledDropdownInput(
                    label = "Department",
                    selectedValue = formData.department,
                    placeholder = "Engineering",
                    options = listOf("Engineering", "Academics", "Administration", "Finance", "HR", "Operations")
                ) { selected -> onFormDataChange(formData.copy(department = selected)) }
                LabeledDropdownInput(
                    label = "Designation / Role",
                    selectedValue = formData.designation,
                    placeholder = "Senior Developer",
                    options = listOf("Senior Developer", "Academic Coordinator", "Finance Officer", "IT Administrator", "HR Executive")
                ) { selected -> onFormDataChange(formData.copy(designation = selected)) }
                LabeledDateInput("Date of Joining", "mm/dd/yyyy", formData.joiningDate, "MM/dd/yyyy") {
                    onFormDataChange(formData.copy(joiningDate = it))
                }

                Text("Employment Type", color = Color(0xFF8E95A3), fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Full-time", "Part-time", "Contract").forEach { type ->
                        val selected = formData.employmentType == type
                        Box(
                            modifier = Modifier
                                .background(if (selected) Color(0xFFE8ECF5) else Color.Transparent, RoundedCornerShape(6.dp))
                                .border(1.dp, if (selected) Color(0xFF6A7892) else Color(0xFFD9DEE7), RoundedCornerShape(6.dp))
                                .clickable { onFormDataChange(formData.copy(employmentType = type)) }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(type, color = Color(0xFF3B4250), fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Status", color = Color(0xFF8E95A3), fontSize = 11.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Active", "On Leave", "Inactive").forEach { status ->
                        val selected = formData.status == status
                        Box(
                            modifier = Modifier
                                .background(if (selected) Color.Black else Color(0xFFF3F4F6), RoundedCornerShape(14.dp))
                                .clickable { onFormDataChange(formData.copy(status = status)) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                status,
                                color = if (selected) Color.White else Color(0xFF414754),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            EmployeeSection(title = "CONTACT DETAILS") {
                LabeledInput("Phone", "+1 (555) 000 0000", formData.phone, errorMessage = phoneError) {
                    val digits = countDigits(it)
                    phoneError = when {
                        it.isNotBlank() && !isPhoneInputAllowed(it) -> "Only digits and + - ( ) are allowed"
                        digits > 15 -> "Phone number cannot exceed 15 digits"
                        it.isNotBlank() && digits in 1..9 -> "Phone number should be 10 to 15 digits"
                        else -> null
                    }
                    onFormDataChange(formData.copy(phone = it))
                }
                LabeledInput("Email", "john.doe@company.com", formData.email, errorMessage = emailError) {
                    emailError = if (it.isNotBlank() && !isValidEmailInput(it)) "Please enter a valid email" else null
                    onFormDataChange(formData.copy(email = it))
                }
                LabeledInput("Emergency Contact", "Name & Phone", formData.emergencyContact) {
                    onFormDataChange(formData.copy(emergencyContact = it))
                }
            }

            EmployeeSection(title = "PAYROLL DETAILS") {
                LabeledInput("Basic Salary", "$", formData.basicSalary, errorMessage = basicSalaryError) {
                    basicSalaryError = if (it.isNotBlank() && !it.all { c -> c.isDigit() }) "Only numbers are allowed" else null
                    onFormDataChange(formData.copy(basicSalary = it))
                }
                LabeledInput("Allowances", "", formData.allowances, errorMessage = allowancesError) {
                    allowancesError = if (it.isNotBlank() && !it.all { c -> c.isDigit() }) "Only numbers are allowed" else null
                    onFormDataChange(formData.copy(allowances = it))
                }
                LabeledInput("Deductions", "", formData.deductions, errorMessage = deductionsError) {
                    deductionsError = if (it.isNotBlank() && !it.all { c -> c.isDigit() }) "Only numbers are allowed" else null
                    onFormDataChange(formData.copy(deductions = it))
                }
                LabeledInput("Bank Account Number", "", formData.bankAccountNumber, errorMessage = bankAccountError) {
                    bankAccountError = if (it.isNotBlank() && !it.all { c -> c.isDigit() }) "Only numbers are allowed" else null
                    onFormDataChange(formData.copy(bankAccountNumber = it))
                }
                LabeledInput("IFSC / Bank Name", "", formData.ifscBankName) {
                    onFormDataChange(formData.copy(ifscBankName = it))
                }
            }

            EmployeeSection(title = "CUSTOM FIELDS") {
                if (formData.customFields.isEmpty()) {
                    Text(
                        "No custom fields added yet. Add fields for additional data like T-Shirt size, preferred tools, etc.",
                        color = Color(0xFF9EA5B2),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                formData.customFields.forEachIndexed { index, field ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            LabeledInput("Field Name", "e.g. Blood Group", field.label) { value ->
                                val updated = formData.customFields.toMutableList()
                                updated[index] = updated[index].copy(label = value)
                                onFormDataChange(formData.copy(customFields = updated))
                            }
                            LabeledInput("Field Value", "", field.value) { value ->
                                val updated = formData.customFields.toMutableList()
                                updated[index] = updated[index].copy(value = value)
                                onFormDataChange(formData.copy(customFields = updated))
                            }
                        }

                        IconButton(onClick = {
                            val updated = formData.customFields.toMutableList()
                            updated.removeAt(index)
                            onFormDataChange(formData.copy(customFields = updated))
                        }) {
                            Icon(Icons.Outlined.Close, contentDescription = null, tint = Color(0xFF8D95A3))
                        }
                    }
                }

                Button(
                    onClick = {
                        onFormDataChange(formData.copy(customFields = formData.customFields + CustomFieldEntry()))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F6)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Custom Field", color = Color(0xFF262D3A), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F2F4))
            ) {
                Text("CANCEL", color = Color(0xFF222832), fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D1625))
            ) {
                Text("SUBMIT", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

private fun normalizeEmployeeStatus(status: String): String {
    return when (status.trim().lowercase()) {
        "active" -> "Active"
        "on leave" -> "On Leave"
        "exited", "inactive", "left", "end of job", "ended" -> "Inactive"
        else -> "Inactive"
    }
}

@Composable
private fun HrQuickCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECECEF)),
        shape = RoundedCornerShape(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF1E1F23), modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, color = Color(0xFF111217), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun EmployeeSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                color = Color(0xFF7E8593),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            content()
        }
    }
}

@Composable
internal fun SearchField(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color(0xFF9BA2AF)) },
        placeholder = { Text(placeholder, color = Color(0xFFA5ACB8), fontSize = 14.sp) },
        shape = RoundedCornerShape(0.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFEDEEF1),
            unfocusedContainerColor = Color(0xFFEDEEF1),
            focusedBorderColor = Color(0xFFE0E3E9),
            unfocusedBorderColor = Color(0xFFE0E3E9),
            focusedTextColor = Color(0xFF151A22),
            unfocusedTextColor = Color(0xFF151A22),
            cursorColor = Color(0xFF151A22)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun LabeledInput(
    label: String,
    placeholder: String,
    value: String,
    readOnly: Boolean = false,
    errorMessage: String? = null,
    onValueChange: (String) -> Unit
) {
    Text(
        text = label,
        color = Color(0xFF8E95A3),
        fontSize = 11.sp,
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        isError = errorMessage != null,
        singleLine = true,
        placeholder = { Text(placeholder, color = Color(0xFFADB3BF), fontSize = 12.sp) },
        shape = RoundedCornerShape(6.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Color(0xFFDDE2EA),
            unfocusedBorderColor = Color(0xFFDDE2EA),
            focusedTextColor = Color(0xFF151A22),
            unfocusedTextColor = Color(0xFF151A22),
            cursorColor = Color(0xFF151A22)
        ),
        modifier = Modifier.fillMaxWidth()
    )

    if (errorMessage != null) {
        Text(
            text = errorMessage,
            color = Color(0xFFC33D3D),
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

private fun isPhoneInputAllowed(value: String): Boolean {
    return value.all { it.isDigit() || it == '+' || it == '-' || it == '(' || it == ')' || it == ' ' }
}

private fun countDigits(value: String): Int = value.count { it.isDigit() }

private fun isValidEmailInput(email: String): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
}

@Composable
private fun LabeledDateInput(
    label: String,
    placeholder: String,
    value: String,
    formatPattern: String,
    onValueChange: (String) -> Unit
) {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    val formatter = remember(formatPattern) { SimpleDateFormat(formatPattern, Locale.US) }
    val openPicker = {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                onValueChange(formatter.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Text(
        text = label,
        color = Color(0xFF8E95A3),
        fontSize = 11.sp,
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
    )

    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        placeholder = { Text(placeholder, color = Color(0xFFADB3BF), fontSize = 12.sp) },
        trailingIcon = {
            IconButton(onClick = openPicker) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Color(0xFF8F96A3))
            }
        },
        shape = RoundedCornerShape(6.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Color(0xFFDDE2EA),
            unfocusedBorderColor = Color(0xFFDDE2EA),
            focusedTextColor = Color(0xFF151A22),
            unfocusedTextColor = Color(0xFF151A22)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { openPicker() })
            }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LabeledDropdownInput(
    label: String,
    selectedValue: String,
    placeholder: String,
    options: List<String>,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Text(
        text = label,
        color = Color(0xFF8E95A3),
        fontSize = 11.sp,
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
    )

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            placeholder = { Text(placeholder, color = Color(0xFFADB3BF), fontSize = 12.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(6.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFFDDE2EA),
                unfocusedBorderColor = Color(0xFFDDE2EA),
                focusedTextColor = Color(0xFF151A22),
                unfocusedTextColor = Color(0xFF151A22)
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color(0xFFFFFFFF)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = Color(0xFF151A22)) },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
