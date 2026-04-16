package com.cholebhature.apnaims

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cholebhature.apnaims.ui.theme.GrayPlaceholder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionScreen(onBackClick: () -> Unit) {
    val scrollState = rememberScrollState()
    
    // States for dynamic fields
    var sectionCDynamicFields by remember { mutableStateOf(listOf<String>()) }
    var sectionEDynamicFields by remember { mutableStateOf(listOf<String>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Student") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Top of form: Unique ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    label = { Text("Unique ID") },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {},
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Generate")
                }
            }

            // Section A
            SectionHeader("Section A — Personal Details")
            AdmissionTextField(label = "Full Name")
            AdmissionTextField(label = "Date of Birth")
            
            var expanded by remember { mutableStateOf(false) }
            var selectedGender by remember { mutableStateOf("") }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedGender,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gender") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    listOf("Male", "Female", "Other").forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                selectedGender = selectionOption
                                expanded = false
                            }
                        )
                    }
                }
            }
            
            OutlinedButton(
                onClick = {},
                modifier = Modifier.align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Upload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload Photo")
            }

            // Section B
            SectionHeader("Section B — Personal Details (continued)")
            AdmissionTextField(label = "Full Name")
            AdmissionTextField(label = "Date of Birth")
            AdmissionTextField(label = "Gender")
            AdmissionTextField(label = "Gender")

            // Section C
            SectionHeader("Section C — Personal Details (continued)")
            AdmissionTextField(label = "Full Name")
            AdmissionTextField(label = "Full Name")
            AdmissionTextField(label = "Date of Birth")
            
            sectionCDynamicFields.forEachIndexed { index, _ ->
                AdmissionTextField(label = "Extra Field ${index + 1}")
            }
            
            FloatingActionButton(
                onClick = { sectionCDynamicFields = sectionCDynamicFields + "" },
                modifier = Modifier.size(40.dp).align(Alignment.End),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
            }

            // Section D
            SectionHeader("Section D — Personal Details")
            AdmissionTextField(label = "Full Name")
            AdmissionTextField(label = "Full Name")
            AdmissionTextField(label = "Date of Birth")

            // Section E
            SectionHeader("Section E — Personal Details")
            sectionEDynamicFields.forEachIndexed { index, _ ->
                AdmissionTextField(label = "Custom Field ${index + 1}")
            }
            OutlinedButton(
                onClick = { sectionEDynamicFields = sectionEDynamicFields + "" },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ Add Custom Fields")
            }

            // Bottom buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Back")
                }
                Button(
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Next")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun AdmissionTextField(label: String) {
    var text by remember { mutableStateOf("") }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )
}
