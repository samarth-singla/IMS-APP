package com.cholebhature.apnaims.ui.admission

import android.app.DatePickerDialog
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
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
import com.cholebhature.apnaims.data.AdmissionFormData
import com.cholebhature.apnaims.data.AdmissionRecord
import com.cholebhature.apnaims.data.CustomFieldEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AdmissionListScreen(
    admissions: List<AdmissionRecord>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onOpenStudentProfile: (AdmissionRecord) -> Unit,
    onEditAdmission: (AdmissionRecord) -> Unit,
    onToggleAdmissionStatus: (AdmissionRecord) -> Unit,
    onDeleteAdmission: (AdmissionRecord) -> Unit,
    onAddAdmission: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("All") }

    val filteredAdmissions = admissions.filter {
        val q = query.trim().lowercase()
        val queryMatch = q.isEmpty() ||
            it.fullName.lowercase().contains(q) ||
            it.uniqueId.lowercase().contains(q)

        val statusMatch = when (activeFilter) {
            "All" -> true
            else -> it.studentStatus.equals(activeFilter, ignoreCase = true)
        }

        queryMatch && statusMatch
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF2F4F7))
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = null,
                    tint = Color(0xFF2A2A2A)
                )
            }
            Text(
                text = "Admissions",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2D3D),
                modifier = Modifier.padding(start = 6.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = Color(0xFF657182)
            )
        }

        Column(modifier = Modifier.padding(12.dp)) {
            SearchField(
                placeholder = "Search applications...",
                value = query,
                onValueChange = { query = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onAddAdmission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E5AE8))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Add Student",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "RECENT APPLICATIONS",
                    color = Color(0xFF738197),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${filteredAdmissions.size} Total",
                    color = Color(0xFF2E5AE8),
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("All", "Active", "Inactive", "Alumni").forEach { status ->
                    val selected = activeFilter == status
                    Box(
                        modifier = Modifier
                            .background(
                                if (selected) Color(0xFF2E5AE8) else Color(0xFFDCE2EF),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { activeFilter = status }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = status,
                            color = if (selected) Color.White else Color(0xFF2A3A52),
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            if (filteredAdmissions.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No admissions found.",
                        color = Color(0xFF738197),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            filteredAdmissions.forEach { admission ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable { onOpenStudentProfile(admission) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (admission.photoUri.isNotBlank()) {
                            AsyncImage(
                                model = Uri.parse(admission.photoUri),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0xFFE2E6EE), CircleShape)
                                    .border(1.dp, Color(0xFFD0D7E5), CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0xFFC7B39C), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = admission.fullName.ifBlank { "Unnamed Student" },
                                color = Color(0xFF1C2735),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ID: ${admission.uniqueId}",
                                color = Color(0xFF607086),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(
                                        when (admission.studentStatus.lowercase()) {
                                            "inactive" -> Color(0xFFF4DCDD)
                                            "alumni" -> Color(0xFFD8ECE2)
                                            else -> Color(0xFFDCE6FF)
                                        },
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = admission.studentStatus.uppercase(),
                                    color = when (admission.studentStatus.lowercase()) {
                                        "inactive" -> Color(0xFFB93A3A)
                                        "alumni" -> Color(0xFF1F7D4E)
                                        else -> Color(0xFF2E5AE8)
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    tint = Color(0xFF95A2B7),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Applied: ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.US).format(java.util.Date(admission.createdAt))}",
                                    color = Color(0xFF95A2B7),
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFF2F5FB), RoundedCornerShape(8.dp))
                                    .clickable { onToggleAdmissionStatus(admission) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (admission.studentStatus.equals("inactive", true)) "Mark Active" else "Mark Inactive",
                                    color = Color(0xFF335C9B),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onEditAdmission(admission) }, modifier = Modifier.size(28.dp)) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = Color(0xFF5F6D81),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteAdmission(admission) }, modifier = Modifier.size(28.dp)) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFC54B4B),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFF9AA8BA)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewAdmissionFormScreen(
    step: Int,
    formData: AdmissionFormData,
    courseOptions: List<String>,
    batchOptions: List<String>,
    subjectOptions: List<String>,
    studentCategoryOptions: List<String>,
    autoGenerateUniqueId: Boolean,
    onFormDataChange: (AdmissionFormData) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit
) {
    val totalSteps = 5

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, Color(0xFFE4E7EC))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF252A31))
            }
            Text("New Admission", color = Color(0xFF22252A), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(modifier = Modifier.weight(1f))
            Text("Step $step of $totalSteps", color = Color(0xFF8A8D93), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            if (step == 5) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Outlined.MoreVert, contentDescription = null, tint = Color(0xFF8A8D93), modifier = Modifier.size(16.dp))
            }
        }

        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            StepProgress(step = step, totalSteps = totalSteps)
            Spacer(modifier = Modifier.height(14.dp))

            when (step) {
                1 -> PersonalDetailsStep(formData, autoGenerateUniqueId, onFormDataChange)
                2 -> ContactGuardianStep(formData, onFormDataChange)
                3 -> PreviousEducationStep(formData, onFormDataChange)
                4 -> CourseBatchStep(
                    formData = formData,
                    courseOptions = courseOptions,
                    batchOptions = batchOptions,
                    subjectOptions = subjectOptions,
                    studentCategoryOptions = studentCategoryOptions,
                    onChange = onFormDataChange
                )
                else -> CustomFieldsStep(formData, onFormDataChange)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LightActionButton(
                text = "< PREV",
                enabled = step > 1,
                modifier = Modifier.weight(1f),
                onClick = onPrev
            )

            DarkActionButton(
                text = if (step == totalSteps) "SUBMIT >" else "NEXT >",
                modifier = Modifier.weight(1f),
                onClick = if (step == totalSteps) onSubmit else onNext
            )
        }
    }
}

@Composable
private fun PersonalDetailsStep(
    formData: AdmissionFormData,
    autoGenerateUniqueId: Boolean,
    onChange: (AdmissionFormData) -> Unit
) {
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Not all providers grant persistable permissions.
            }
            onChange(formData.copy(photoUri = uri.toString()))
        }
    }

    Column {
        Text("Personal Details", color = Color(0xFF1D2026), fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 36.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Section A: Basic student information and identification.", color = Color(0xFF9AA0AA), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))

        LabeledInput("FULL NAME", "e.g. Jonathan Alexander Doe", formData.fullName) {
            onChange(formData.copy(fullName = it))
        }
        LabeledInput(
            label = "UNIQUE ID",
            placeholder = if (autoGenerateUniqueId) "Auto-generated" else "Enter unique ID",
            value = formData.uniqueId,
            readOnly = autoGenerateUniqueId,
            onValueChange = {
                if (!autoGenerateUniqueId) {
                    onChange(formData.copy(uniqueId = it))
                }
            }
        )
        LabeledDateInput("DATE OF BIRTH", "mm/dd/yyyy", formData.dateOfBirth, "MM/dd/yyyy") {
            onChange(formData.copy(dateOfBirth = it))
        }

        Text("GENDER", color = Color(0xFF9EA3AE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Male", "Female", "Other").forEach { label ->
                val selected = formData.gender == label
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (selected) Color(0xFFE7EBF6) else Color(0xFFF4F5F7), RoundedCornerShape(6.dp))
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) Color(0xFF637899) else Color(0xFFE2E6EE),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onChange(formData.copy(gender = label)) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = Color(0xFF495163), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("STUDENT PHOTOGRAPH", color = Color(0xFF9EA3AE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE1E5ED), RoundedCornerShape(10.dp))
                .background(Color(0xFFFCFCFD), RoundedCornerShape(10.dp))
                .clickable { imagePicker.launch("image/*") }
                .padding(vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (formData.photoUri.isNotBlank()) {
                AsyncImage(
                    model = Uri.parse(formData.photoUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .background(Color(0xFFE3E8F2), RoundedCornerShape(10.dp))
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Image, contentDescription = null, tint = Color(0xFFBEC4CF), modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Click or drag photo to upload", color = Color(0xFF535C6C), fontSize = 12.sp)
                    Text("JPG, PNG up to 5MB", color = Color(0xFFB1B6C0), fontSize = 10.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tip: Tap the upload box to select photo. Drag-and-drop support depends on your device/launcher.",
            color = Color(0xFF98A1B1),
            fontSize = 10.sp
        )
    }
}

@Composable
private fun ContactGuardianStep(formData: AdmissionFormData, onChange: (AdmissionFormData) -> Unit) {
    var guardianPhoneError by remember { mutableStateOf<String?>(null) }
    var guardianEmailError by remember { mutableStateOf<String?>(null) }
    var emergencyPhoneError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Text("Contact & Guardian Details", color = Color(0xFF1D2026), fontWeight = FontWeight.Bold, fontSize = 31.sp, lineHeight = 36.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Please provide information for at least one primary guardian and an emergency contact.",
            color = Color(0xFF9AA0AA),
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text("PRIMARY GUARDIAN", color = Color(0xFF9EA3AE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        LabeledInput("PRIMARY GUARDIAN NAME", "Full Name", formData.primaryGuardianName) {
            onChange(formData.copy(primaryGuardianName = it))
        }
        LabeledDropdownInput(
            label = "RELATIONSHIP",
            selectedValue = formData.relationship,
            placeholder = "Select relationship",
            options = listOf("Father", "Mother", "Guardian", "Brother", "Sister", "Uncle", "Aunt", "Other")
        ) { selected ->
            onChange(formData.copy(relationship = selected))
        }
        LabeledInput(
            label = "PHONE NUMBER",
            placeholder = "+1 (555) 000-0000",
            value = formData.guardianPhone,
            errorMessage = guardianPhoneError
        ) {
            val digits = countDigits(it)
            guardianPhoneError = when {
                it.isNotBlank() && !isPhoneInputAllowed(it) -> "Only digits and + - ( ) are allowed"
                digits > 15 -> "Phone number cannot exceed 15 digits"
                it.isNotBlank() && digits in 1..9 -> "Phone number should be 10 to 15 digits"
                else -> null
            }
            onChange(formData.copy(guardianPhone = it))
        }
        LabeledInput(
            label = "EMAIL",
            placeholder = "guardian@email.com",
            value = formData.guardianEmail,
            errorMessage = guardianEmailError
        ) {
            guardianEmailError = if (it.isNotBlank() && !isValidEmailInput(it)) "Please enter a valid email" else null
            onChange(formData.copy(guardianEmail = it))
        }

        Text("EMERGENCY CONTACT", color = Color(0xFF9EA3AE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        LabeledInput("CONTACT NAME", "Full Name", formData.emergencyContactName) {
            onChange(formData.copy(emergencyContactName = it))
        }
        LabeledInput(
            label = "PHONE NUMBER",
            placeholder = "+1 (555) 000-0000",
            value = formData.emergencyPhone,
            errorMessage = emergencyPhoneError
        ) {
            val digits = countDigits(it)
            emergencyPhoneError = when {
                it.isNotBlank() && !isPhoneInputAllowed(it) -> "Only digits and + - ( ) are allowed"
                digits > 15 -> "Phone number cannot exceed 15 digits"
                it.isNotBlank() && digits in 1..9 -> "Phone number should be 10 to 15 digits"
                else -> null
            }
            onChange(formData.copy(emergencyPhone = it))
        }
    }
}

@Composable
private fun PreviousEducationStep(formData: AdmissionFormData, onChange: (AdmissionFormData) -> Unit) {
    var gradeError by remember { mutableStateOf<String?>(null) }

    Column {
        Text("Previous Education History", color = Color(0xFF1D2026), fontWeight = FontWeight.Bold, fontSize = 29.sp, lineHeight = 34.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Please provide details of your academic background starting from the most recent qualification.",
            color = Color(0xFF9AA0AA),
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        FormContainer {
            Text("RECORD # 1", color = Color(0xFFB6BBC4), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledInput("SCHOOL/COLLEGE NAME", "Enter institution name", formData.schoolCollegeName) {
                onChange(formData.copy(schoolCollegeName = it))
            }
            val years = (Calendar.getInstance().get(Calendar.YEAR) downTo 1990).map { it.toString() }
            LabeledDropdownInput(
                label = "YEAR OF PASSING",
                selectedValue = formData.yearOfPassing,
                placeholder = "Select Year",
                options = years
            ) { selected ->
                onChange(formData.copy(yearOfPassing = selected))
            }
            LabeledInput(
                label = "GRADE/PERCENTAGE",
                placeholder = "e.g. 85% or 3.8 GPA",
                value = formData.gradePercentage,
                errorMessage = gradeError
            ) {
                gradeError = if (it.isNotBlank() && !isValidGradeInputText(it)) {
                    "Use formats like 85% or 3.8"
                } else {
                    null
                }
                onChange(formData.copy(gradePercentage = it))
            }
        }
    }
}

@Composable
private fun CourseBatchStep(
    formData: AdmissionFormData,
    courseOptions: List<String>,
    batchOptions: List<String>,
    subjectOptions: List<String>,
    studentCategoryOptions: List<String>,
    onChange: (AdmissionFormData) -> Unit
) {
    Column {
        Text("Course & Batch Selection", color = Color(0xFF1D2026), fontWeight = FontWeight.Bold, fontSize = 33.sp, lineHeight = 38.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Please select the academic program and preferred schedule for the student.",
            color = Color(0xFF9AA0AA),
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        LabeledDropdownInput(
            label = "SELECT COURSE",
            selectedValue = formData.course,
            placeholder = "Choose a course",
            options = courseOptions
        ) { selected ->
            onChange(formData.copy(course = selected))
        }
        LabeledDropdownInput(
            label = "SELECT BATCH",
            selectedValue = formData.batch,
            placeholder = "Choose a batch",
            options = batchOptions
        ) { selected ->
            onChange(formData.copy(batch = selected))
        }
        LabeledDropdownInput(
            label = "SELECT SUBJECT",
            selectedValue = formData.preferredSubject,
            placeholder = "Choose a subject",
            options = subjectOptions
        ) { selected ->
            onChange(formData.copy(preferredSubject = selected))
        }
        LabeledDropdownInput(
            label = "STUDENT STATUS",
            selectedValue = formData.studentStatus,
            placeholder = "Select status",
            options = listOf("Active", "Inactive")
        ) { selected ->
            onChange(formData.copy(studentStatus = selected))
        }
        LabeledDropdownInput(
            label = "STUDENT CATEGORY",
            selectedValue = formData.studentCategory,
            placeholder = "Select category",
            options = studentCategoryOptions
        ) { selected ->
            onChange(formData.copy(studentCategory = selected))
        }
    }
}

@Composable
private fun CustomFieldsStep(formData: AdmissionFormData, onChange: (AdmissionFormData) -> Unit) {
    Column {
        Text("Customizable Fields", color = Color(0xFF1D2026), fontWeight = FontWeight.Bold, fontSize = 33.sp, lineHeight = 38.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Define additional data points required for your institution's records.",
            color = Color(0xFF9AA0AA),
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        FormContainer {
            Text("INSTITUTIONAL DATA", color = Color(0xFF9EA3AE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            if (formData.customFields.isEmpty()) {
                Text("No custom fields added yet.", color = Color(0xFF9BA5B5), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            formData.customFields.forEachIndexed { index, field ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        LabeledInput("FIELD NAME", "e.g. Blood Group", field.label) { newLabel ->
                            val updated = formData.customFields.toMutableList()
                            updated[index] = updated[index].copy(label = newLabel)
                            onChange(formData.copy(customFields = updated))
                        }
                        LabeledInput("FIELD VALUE", "Enter value", field.value) { newValue ->
                            val updated = formData.customFields.toMutableList()
                            updated[index] = updated[index].copy(value = newValue)
                            onChange(formData.copy(customFields = updated))
                        }
                    }
                    IconButton(onClick = {
                        val updated = formData.customFields.toMutableList()
                        updated.removeAt(index)
                        onChange(formData.copy(customFields = updated))
                    }) {
                        Icon(Icons.Outlined.Close, contentDescription = null, tint = Color(0xFF8C95A4))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Button(
                onClick = {
                    val updated = formData.customFields + CustomFieldEntry()
                    onChange(formData.copy(customFields = updated))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF2F4F8)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Add Custom Field", color = Color(0xFF202733), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun StepProgress(step: Int, totalSteps: Int) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            repeat(totalSteps) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(if (index < step) Color(0xFF161A20) else Color(0xFFE0E3E9))
                )
                if (index != totalSteps - 1) Spacer(modifier = Modifier.width(4.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Step $step of $totalSteps", color = Color(0xFFB5B8BF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SearchField(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = { Text(text = placeholder, color = Color(0xFFA4AFC0), fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color(0xFFA4AFC0)) },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFDCE1EB),
            unfocusedBorderColor = Color(0xFFDCE1EB),
            focusedContainerColor = Color(0xFFF9FAFC),
            unfocusedContainerColor = Color(0xFFF9FAFC),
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
        color = Color(0xFF9EA3AE),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        isError = errorMessage != null,
        placeholder = { Text(text = placeholder, color = Color(0xFFA4AFC0), fontSize = 12.sp) },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFE1E5ED),
            unfocusedBorderColor = Color(0xFFE1E5ED),
            focusedContainerColor = Color(0xFFFCFCFD),
            unfocusedContainerColor = Color(0xFFFCFCFD),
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

private fun isValidGradeInputText(value: String): Boolean {
    val cleaned = value.trim().replace("GPA", "", ignoreCase = true).trim()
    if (cleaned.endsWith("%")) {
        val percentage = cleaned.removeSuffix("%").trim().toDoubleOrNull() ?: return false
        return percentage in 0.0..100.0
    }

    val gpa = cleaned.toDoubleOrNull() ?: return false
    return gpa in 0.0..10.0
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
        color = Color(0xFF9EA3AE),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
    )

    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        placeholder = { Text(text = placeholder, color = Color(0xFFA4AFC0), fontSize = 12.sp) },
        singleLine = true,
        trailingIcon = {
            IconButton(onClick = openPicker) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Color(0xFF8B96A9))
            }
        },
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFE1E5ED),
            unfocusedBorderColor = Color(0xFFE1E5ED),
            focusedContainerColor = Color(0xFFFCFCFD),
            unfocusedContainerColor = Color(0xFFFCFCFD),
            focusedTextColor = Color(0xFF151A22),
            unfocusedTextColor = Color(0xFF151A22),
            cursorColor = Color(0xFF151A22)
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
        color = Color(0xFF9EA3AE),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            placeholder = { Text(text = placeholder, color = Color(0xFFA4AFC0), fontSize = 12.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFE1E5ED),
                unfocusedBorderColor = Color(0xFFE1E5ED),
                focusedContainerColor = Color(0xFFFCFCFD),
                unfocusedContainerColor = Color(0xFFFCFCFD),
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

@Composable
private fun FormContainer(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFDFE)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            content()
        }
    }
}

@Composable
private fun LightActionButton(
    text: String,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFF4F5F7),
            contentColor = Color(0xFF7A818F),
            disabledContainerColor = Color(0xFFF4F5F7),
            disabledContentColor = Color(0xFFC8CDD6)
        )
    ) {
        Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DarkActionButton(
    text: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12161D))
    ) {
        Text(text = text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
