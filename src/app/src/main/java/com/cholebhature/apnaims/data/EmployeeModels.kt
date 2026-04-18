package com.cholebhature.apnaims.data

data class EmployeeFormData(
    val fullName: String = "",
    val dob: String = "",
    val gender: String = "",
    val employeeId: String = "",
    val photoUri: String = "",
    val department: String = "",
    val designation: String = "",
    val joiningDate: String = "",
    val employmentType: String = "",
    val phone: String = "",
    val email: String = "",
    val emergencyContact: String = "",
    val basicSalary: String = "",
    val allowances: String = "",
    val deductions: String = "",
    val bankAccountNumber: String = "",
    val ifscBankName: String = "",
    val status: String = "Active",
    val customFields: List<CustomFieldEntry> = emptyList()
)

data class EmployeeRecord(
    val employeeId: String,
    val createdAt: Long,
    val fullName: String,
    val dob: String,
    val gender: String,
    val photoUri: String,
    val department: String,
    val designation: String,
    val joiningDate: String,
    val employmentType: String,
    val phone: String,
    val email: String,
    val emergencyContact: String,
    val basicSalary: String,
    val allowances: String,
    val deductions: String,
    val bankAccountNumber: String,
    val ifscBankName: String,
    val status: String,
    val customFields: List<CustomFieldEntry>
)

fun EmployeeFormData.toRecord(existingCount: Int): EmployeeRecord {
    val ts = System.currentTimeMillis()
    val year = java.text.SimpleDateFormat("yyyy", java.util.Locale.US).format(java.util.Date(ts))
    val generatedId = if (employeeId.isBlank()) {
        "EMP-$year-${(existingCount + 1).toString().padStart(3, '0')}"
    } else {
        employeeId
    }

    return EmployeeRecord(
        employeeId = generatedId,
        createdAt = ts,
        fullName = fullName,
        dob = dob,
        gender = gender,
        photoUri = photoUri,
        department = department,
        designation = designation,
        joiningDate = joiningDate,
        employmentType = employmentType,
        phone = phone,
        email = email,
        emergencyContact = emergencyContact,
        basicSalary = basicSalary,
        allowances = allowances,
        deductions = deductions,
        bankAccountNumber = bankAccountNumber,
        ifscBankName = ifscBankName,
        status = status,
        customFields = customFields
    )
}
