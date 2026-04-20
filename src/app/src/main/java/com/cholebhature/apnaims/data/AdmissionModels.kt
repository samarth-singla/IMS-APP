package com.cholebhature.apnaims.data

import java.util.Calendar

data class CustomFieldEntry(
    val label: String = "",
    val value: String = ""
)

data class AdmissionFormData(
    val fullName: String = "",
    val uniqueId: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val photoUri: String = "",
    val primaryGuardianName: String = "",
    val relationship: String = "",
    val guardianPhone: String = "",
    val guardianEmail: String = "",
    val emergencyContactName: String = "",
    val emergencyPhone: String = "",
    val schoolCollegeName: String = "",
    val yearOfPassing: String = "",
    val gradePercentage: String = "",
    val course: String = "",
    val batch: String = "",
    val preferredSubject: String = "",
    val studentStatus: String = "Active",
    val studentCategory: String = "",
    val customFields: List<CustomFieldEntry> = emptyList()
)

data class AdmissionRecord(
    val admissionId: String,
    val createdAt: Long,
    val fullName: String,
    val uniqueId: String,
    val dateOfBirth: String,
    val gender: String,
    val photoUri: String,
    val primaryGuardianName: String,
    val relationship: String,
    val guardianPhone: String,
    val guardianEmail: String,
    val emergencyContactName: String,
    val emergencyPhone: String,
    val schoolCollegeName: String,
    val yearOfPassing: String,
    val gradePercentage: String,
    val course: String,
    val batch: String,
    val preferredSubject: String,
    val studentStatus: String,
    val studentCategory: String,
    val customFields: List<CustomFieldEntry>
)

fun AdmissionRecord.toFormData(): AdmissionFormData {
    return AdmissionFormData(
        fullName = fullName,
        uniqueId = uniqueId,
        dateOfBirth = dateOfBirth,
        gender = gender,
        photoUri = photoUri,
        primaryGuardianName = primaryGuardianName,
        relationship = relationship,
        guardianPhone = guardianPhone,
        guardianEmail = guardianEmail,
        emergencyContactName = emergencyContactName,
        emergencyPhone = emergencyPhone,
        schoolCollegeName = schoolCollegeName,
        yearOfPassing = yearOfPassing,
        gradePercentage = gradePercentage,
        course = course,
        batch = batch,
        preferredSubject = preferredSubject,
        studentStatus = studentStatus,
        studentCategory = studentCategory,
        customFields = customFields
    )
}

fun AdmissionFormData.toRecord(
    systemGeneratedId: String,
    createdAtOverride: Long? = null
): AdmissionRecord {
    val ts = createdAtOverride ?: System.currentTimeMillis()

    return AdmissionRecord(
        admissionId = systemGeneratedId,
        createdAt = ts,
        fullName = fullName,
        uniqueId = systemGeneratedId,
        dateOfBirth = dateOfBirth,
        gender = gender,
        photoUri = photoUri,
        primaryGuardianName = primaryGuardianName,
        relationship = relationship,
        guardianPhone = guardianPhone,
        guardianEmail = guardianEmail,
        emergencyContactName = emergencyContactName,
        emergencyPhone = emergencyPhone,
        schoolCollegeName = schoolCollegeName,
        yearOfPassing = yearOfPassing,
        gradePercentage = gradePercentage,
        course = course,
        batch = batch,
        preferredSubject = preferredSubject,
        studentStatus = resolveStudentLifecycleStatus(studentStatus, batch),
        studentCategory = studentCategory,
        customFields = customFields
    )
}

fun resolveStudentLifecycleStatus(inputStatus: String, batch: String): String {
    val normalized = inputStatus.trim().lowercase()
    if (normalized == "inactive" || normalized == "discontinued") {
        return "Inactive"
    }

    if (isBatchCompleted(batch)) {
        return "Alumni"
    }

    return "Active"
}

private fun isBatchCompleted(batch: String): Boolean {
    val years = Regex("(19|20)\\d{2}")
        .findAll(batch)
        .map { it.value.toInt() }
        .toList()

    if (years.isEmpty()) return false

    val endYear = years.maxOrNull() ?: return false
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    return currentYear >= endYear
}
