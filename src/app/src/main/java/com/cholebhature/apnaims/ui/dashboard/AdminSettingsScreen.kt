package com.cholebhature.apnaims.ui.dashboard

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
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
import com.cholebhature.apnaims.data.AdminSettings

@Composable
fun AdminSettingsScreen(
    settings: AdminSettings,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onSave: (AdminSettings) -> Unit
) {
    var draft by remember(settings) { mutableStateOf(settings) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F2F4))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = Color(0xFF374151))
            }
            Text(
                text = "System Settings",
                color = Color(0xFF2B3442),
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        SettingsSection(title = "GENERAL") {
            SettingDropdownRow(
                title = "Grading System",
                value = draft.gradingSystem,
                options = listOf("Percentage", "GPA (10)", "CGPA")
            ) { draft = draft.copy(gradingSystem = it) }

            SettingSwitchRow(
                title = "Auto Generate Unique ID",
                checked = draft.autoGenerateUniqueId
            ) { checked -> draft = draft.copy(autoGenerateUniqueId = checked) }

            SettingDropdownRow(
                title = "Currency",
                value = draft.currency,
                options = listOf("USD ($)", "INR (Rs)", "EUR (EUR)")
            ) { draft = draft.copy(currency = it) }

            SettingDropdownRow(
                title = "Time Zone",
                value = draft.timeZone,
                options = listOf("GMT +05:30", "UTC +00:00", "GMT -05:00")
            ) { draft = draft.copy(timeZone = it) }

            SettingDropdownRow(
                title = "Country",
                value = draft.country,
                options = listOf("United States", "India", "United Kingdom")
            ) { draft = draft.copy(country = it) }
        }

        Spacer(modifier = Modifier.height(10.dp))

        EditableListSection(
            title = "MANAGE COURSES",
            items = draft.courses,
            minItems = 1,
            onItemsChange = { draft = draft.copy(courses = it) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        EditableListSection(
            title = "MANAGE BATCHES",
            items = draft.batches,
            minItems = 1,
            onItemsChange = { draft = draft.copy(batches = it) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        SettingsSection(title = "MANAGE SUBJECTS") {
            SettingSwitchRow(
                title = "Include Electives",
                checked = draft.includeElectives
            ) { checked -> draft = draft.copy(includeElectives = checked) }

            EditableListSectionBody(
                items = draft.subjects,
                minItems = 1,
                onItemsChange = { draft = draft.copy(subjects = it) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        EditableListSection(
            title = "STUDENT CATEGORIES",
            items = draft.studentCategories,
            minItems = 1,
            onItemsChange = { draft = draft.copy(studentCategories = it) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { onSave(draft.sanitized()) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5F6E83))
        ) {
            Text("SAVE SETTINGS", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFF5F6E83), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = Color.White)
            }
        }
    }
}

private fun AdminSettings.sanitized(): AdminSettings {
    fun clean(values: List<String>, fallback: List<String>): List<String> {
        val output = values.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        return if (output.isEmpty()) fallback else output
    }

    return copy(
        courses = clean(courses, AdminSettings().courses),
        batches = clean(batches, AdminSettings().batches),
        subjects = clean(subjects, AdminSettings().subjects),
        studentCategories = clean(studentCategories, AdminSettings().studentCategories)
    )
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFA2CCFF), RoundedCornerShape(2.dp))
            .background(Color(0xFFF4F5F7), RoundedCornerShape(2.dp))
            .padding(8.dp)
    ) {
        Text(title, color = Color(0xFF6B7789), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun EditableListSection(
    title: String,
    items: List<String>,
    minItems: Int,
    onItemsChange: (List<String>) -> Unit
) {
    SettingsSection(title = title) {
        EditableListSectionBody(items = items, minItems = minItems, onItemsChange = onItemsChange)
    }
}

@Composable
private fun EditableListSectionBody(
    items: List<String>,
    minItems: Int,
    onItemsChange: (List<String>) -> Unit
) {
    var addValue by remember { mutableStateOf("") }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var editingValue by remember { mutableStateOf("") }

    items.forEachIndexed { index, item ->
        val isEditing = editingIndex == index
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isEditing) {
                OutlinedTextField(
                    value = editingValue,
                    onValueChange = { editingValue = it },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFFD4DAE4),
                        unfocusedBorderColor = Color(0xFFD4DAE4),
                        focusedTextColor = Color(0xFF1F2937),
                        unfocusedTextColor = Color(0xFF1F2937)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Save",
                    color = Color(0xFF3B82F6),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .clickable {
                            val next = items.toMutableList()
                            val updated = editingValue.trim()
                            if (updated.isNotBlank()) {
                                next[index] = updated
                                onItemsChange(next.distinct())
                            }
                            editingIndex = null
                            editingValue = ""
                        }
                )
            } else {
                Text(
                    text = item,
                    color = Color(0xFF1F2937),
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        editingIndex = index
                        editingValue = item
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = Color(0xFF5F6E83))
                }

                IconButton(
                    onClick = {
                        if (items.size > minItems) {
                            onItemsChange(items.filterIndexed { itemIndex, _ -> itemIndex != index })
                        }
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = Color(0xFFC94F4F))
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(4.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = addValue,
            onValueChange = { addValue = it },
            singleLine = true,
            placeholder = { Text("Add new", color = Color(0xFF9AA3B1), fontSize = 12.sp) },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFFD4DAE4),
                unfocusedBorderColor = Color(0xFFD4DAE4),
                focusedTextColor = Color(0xFF1F2937),
                unfocusedTextColor = Color(0xFF1F2937)
            ),
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = {
                val next = addValue.trim()
                if (next.isNotBlank()) {
                    onItemsChange((items + next).distinct())
                    addValue = ""
                }
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5F6E83))
        ) {
            Text("ADD", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color(0xFF273345), fontSize = 16.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingDropdownRow(
    title: String,
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { expanded = !expanded },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color(0xFF273345), fontSize = 16.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color(0xFF6B7280), fontSize = 14.sp)
    }

    if (expanded) {
        options.forEach { option ->
            Text(
                text = option,
                color = Color(0xFF4B5563),
                fontSize = 14.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onValueChange(option)
                        expanded = false
                    }
                    .padding(vertical = 6.dp)
            )
        }
    }
}
