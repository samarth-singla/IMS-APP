package com.cholebhature.apnaims.data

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
    val studentCategory: String,
    val customFields: List<CustomFieldEntry>
)

fun AdmissionFormData.toRecord(existingCount: Int): AdmissionRecord {
    val ts = System.currentTimeMillis()
    val year = java.text.SimpleDateFormat("yyyy", java.util.Locale.US).format(java.util.Date(ts))
    val generatedId = if (uniqueId.isBlank()) {
        "STU-$year-${(existingCount + 1).toString().padStart(3, '0')}"
    } else {
        uniqueId
    }

    return AdmissionRecord(
        admissionId = generatedId,
        createdAt = ts,
        fullName = fullName,
        uniqueId = generatedId,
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
        studentCategory = studentCategory,
        customFields = customFields
    )
}
