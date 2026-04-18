package com.cholebhature.apnaims.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object EmployeeStorage {
    private const val PREFS_NAME = "ims_storage"
    private const val KEY_EMPLOYEES = "employees"

    fun load(context: Context): List<EmployeeRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_EMPLOYEES, null) ?: return emptyList()
        val arr = JSONArray(raw)
        val list = mutableListOf<EmployeeRecord>()

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val custom = mutableListOf<CustomFieldEntry>()
            val customArr = obj.optJSONArray("customFields") ?: JSONArray()
            for (j in 0 until customArr.length()) {
                val c = customArr.getJSONObject(j)
                custom += CustomFieldEntry(
                    label = c.optString("label"),
                    value = c.optString("value")
                )
            }

            list += EmployeeRecord(
                employeeId = obj.optString("employeeId"),
                createdAt = obj.optLong("createdAt"),
                fullName = obj.optString("fullName"),
                dob = obj.optString("dob"),
                gender = obj.optString("gender"),
                photoUri = obj.optString("photoUri"),
                department = obj.optString("department"),
                designation = obj.optString("designation"),
                joiningDate = obj.optString("joiningDate"),
                employmentType = obj.optString("employmentType"),
                phone = obj.optString("phone"),
                email = obj.optString("email"),
                emergencyContact = obj.optString("emergencyContact"),
                basicSalary = obj.optString("basicSalary"),
                allowances = obj.optString("allowances"),
                deductions = obj.optString("deductions"),
                bankAccountNumber = obj.optString("bankAccountNumber"),
                ifscBankName = obj.optString("ifscBankName"),
                status = obj.optString("status", "Active"),
                customFields = custom
            )
        }

        return list.sortedByDescending { it.createdAt }
    }

    fun save(context: Context, records: List<EmployeeRecord>) {
        val arr = JSONArray()
        records.forEach { record ->
            val customArr = JSONArray()
            record.customFields.forEach { field ->
                customArr.put(
                    JSONObject()
                        .put("label", field.label)
                        .put("value", field.value)
                )
            }

            arr.put(
                JSONObject()
                    .put("employeeId", record.employeeId)
                    .put("createdAt", record.createdAt)
                    .put("fullName", record.fullName)
                    .put("dob", record.dob)
                    .put("gender", record.gender)
                    .put("photoUri", record.photoUri)
                    .put("department", record.department)
                    .put("designation", record.designation)
                    .put("joiningDate", record.joiningDate)
                    .put("employmentType", record.employmentType)
                    .put("phone", record.phone)
                    .put("email", record.email)
                    .put("emergencyContact", record.emergencyContact)
                    .put("basicSalary", record.basicSalary)
                    .put("allowances", record.allowances)
                    .put("deductions", record.deductions)
                    .put("bankAccountNumber", record.bankAccountNumber)
                    .put("ifscBankName", record.ifscBankName)
                    .put("status", record.status)
                    .put("customFields", customArr)
            )
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_EMPLOYEES, arr.toString())
            .apply()
    }
}
