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

fun EmployeeRecord.toFormData(): EmployeeFormData {
    return EmployeeFormData(
        fullName = fullName,
        dob = dob,
        gender = gender,
        employeeId = employeeId,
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

fun EmployeeFormData.toRecord(
    systemGeneratedId: String,
    createdAtOverride: Long? = null
): EmployeeRecord {
    val ts = createdAtOverride ?: System.currentTimeMillis()

    return EmployeeRecord(
        employeeId = systemGeneratedId,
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
