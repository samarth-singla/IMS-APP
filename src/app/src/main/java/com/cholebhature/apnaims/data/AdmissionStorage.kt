package com.cholebhature.apnaims.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AdmissionStorage {
    private const val PREFS_NAME = "ims_storage"
    private const val KEY_ADMISSIONS = "admissions"

    fun load(context: Context): List<AdmissionRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ADMISSIONS, null) ?: return emptyList()
        val arr = JSONArray(raw)
        val list = mutableListOf<AdmissionRecord>()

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

            list += AdmissionRecord(
                admissionId = obj.optString("admissionId"),
                createdAt = obj.optLong("createdAt"),
                fullName = obj.optString("fullName"),
                uniqueId = obj.optString("uniqueId"),
                dateOfBirth = obj.optString("dateOfBirth"),
                gender = obj.optString("gender"),
                photoUri = obj.optString("photoUri"),
                primaryGuardianName = obj.optString("primaryGuardianName"),
                relationship = obj.optString("relationship"),
                guardianPhone = obj.optString("guardianPhone"),
                guardianEmail = obj.optString("guardianEmail"),
                emergencyContactName = obj.optString("emergencyContactName"),
                emergencyPhone = obj.optString("emergencyPhone"),
                schoolCollegeName = obj.optString("schoolCollegeName"),
                yearOfPassing = obj.optString("yearOfPassing"),
                gradePercentage = obj.optString("gradePercentage"),
                course = obj.optString("course"),
                batch = obj.optString("batch"),
                preferredSubject = obj.optString("preferredSubject"),
                studentStatus = resolveStudentLifecycleStatus(
                    obj.optString("studentStatus", "Active"),
                    obj.optString("batch")
                ),
                studentCategory = obj.optString("studentCategory"),
                customFields = custom
            )
        }

        return list.sortedByDescending { it.createdAt }
    }

    fun save(context: Context, records: List<AdmissionRecord>) {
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
                    .put("admissionId", record.admissionId)
                    .put("createdAt", record.createdAt)
                    .put("fullName", record.fullName)
                    .put("uniqueId", record.uniqueId)
                    .put("dateOfBirth", record.dateOfBirth)
                    .put("gender", record.gender)
                    .put("photoUri", record.photoUri)
                    .put("primaryGuardianName", record.primaryGuardianName)
                    .put("relationship", record.relationship)
                    .put("guardianPhone", record.guardianPhone)
                    .put("guardianEmail", record.guardianEmail)
                    .put("emergencyContactName", record.emergencyContactName)
                    .put("emergencyPhone", record.emergencyPhone)
                    .put("schoolCollegeName", record.schoolCollegeName)
                    .put("yearOfPassing", record.yearOfPassing)
                    .put("gradePercentage", record.gradePercentage)
                    .put("course", record.course)
                    .put("batch", record.batch)
                        .put("preferredSubject", record.preferredSubject)
                        .put("studentStatus", record.studentStatus)
                    .put("studentCategory", record.studentCategory)
                    .put("customFields", customArr)
            )
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ADMISSIONS, arr.toString())
            .apply()
    }
}
