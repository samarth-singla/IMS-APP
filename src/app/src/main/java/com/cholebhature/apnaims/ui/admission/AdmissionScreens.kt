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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
    onEditAdmission: (AdmissionRecord) -> Unit,
    onAddAdmission: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val filteredAdmissions = admissions.filter {
        val q = query.trim().lowercase()
        q.isEmpty() ||
            it.fullName.lowercase().contains(q) ||
            it.uniqueId.lowercase().contains(q)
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
                        .clickable { }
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
                1 -> PersonalDetailsStep(formData, onFormDataChange)
                2 -> ContactGuardianStep(formData, onFormDataChange)
                3 -> PreviousEducationStep(formData, onFormDataChange)
                4 -> CourseBatchStep(formData, onFormDataChange)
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
private fun PersonalDetailsStep(formData: AdmissionFormData, onChange: (AdmissionFormData) -> Unit) {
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
            placeholder = "Auto-generated",
            value = formData.uniqueId,
            readOnly = true,
            onValueChange = {}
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
        LabeledInput("RELATIONSHIP", "Select relationship", formData.relationship) {
            onChange(formData.copy(relationship = it))
        }
        LabeledInput("PHONE NUMBER", "+1 (555) 000-0000", formData.guardianPhone) {
            onChange(formData.copy(guardianPhone = it))
        }
        LabeledInput("EMAIL", "guardian@email.com", formData.guardianEmail) {
            onChange(formData.copy(guardianEmail = it))
        }

        Text("EMERGENCY CONTACT", color = Color(0xFF9EA3AE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        LabeledInput("CONTACT NAME", "Full Name", formData.emergencyContactName) {
            onChange(formData.copy(emergencyContactName = it))
        }
        LabeledInput("PHONE NUMBER", "+1 (555) 000-0000", formData.emergencyPhone) {
            onChange(formData.copy(emergencyPhone = it))
        }
    }
}

@Composable
private fun PreviousEducationStep(formData: AdmissionFormData, onChange: (AdmissionFormData) -> Unit) {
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
            LabeledInput("YEAR OF PASSING", "Select Year", formData.yearOfPassing) {
                onChange(formData.copy(yearOfPassing = it))
            }
            LabeledInput("GRADE/PERCENTAGE", "e.g. 85% or 3.8 GPA", formData.gradePercentage) {
                onChange(formData.copy(gradePercentage = it))
            }
        }
    }
}

@Composable
private fun CourseBatchStep(formData: AdmissionFormData, onChange: (AdmissionFormData) -> Unit) {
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

        LabeledInput("SELECT COURSE", "Choose a course", formData.course) {
            onChange(formData.copy(course = it))
        }
        LabeledInput("SELECT BATCH", "Choose a batch", formData.batch) {
            onChange(formData.copy(batch = it))
        }
        LabeledInput("STUDENT CATEGORY", "Select category", formData.studentCategory) {
            onChange(formData.copy(studentCategory = it))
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
            unfocusedContainerColor = Color(0xFFF9FAFC)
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
        placeholder = { Text(text = placeholder, color = Color(0xFFA4AFC0), fontSize = 12.sp) },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFE1E5ED),
            unfocusedBorderColor = Color(0xFFE1E5ED),
            focusedContainerColor = Color(0xFFFCFCFD),
            unfocusedContainerColor = Color(0xFFFCFCFD)
        ),
        modifier = Modifier.fillMaxWidth()
    )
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
            unfocusedContainerColor = Color(0xFFFCFCFD)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { openPicker() })
            }
    )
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
