package com.cholebhature.apnaims.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object LeaveRequestStorage {
    private const val PREFS_NAME = "ims_storage"
    private const val KEY_LEAVE_REQUESTS = "leave_requests"

    fun load(context: Context): List<LeaveRequestRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_LEAVE_REQUESTS, null) ?: return emptyList()

        val arr = JSONArray(raw)
        val list = mutableListOf<LeaveRequestRecord>()

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list += LeaveRequestRecord(
                requestId = obj.optString("requestId"),
                createdAt = obj.optLong("createdAt"),
                employeeId = obj.optString("employeeId"),
                employeeName = obj.optString("employeeName"),
                leaveType = obj.optString("leaveType"),
                fromDate = obj.optString("fromDate"),
                toDate = obj.optString("toDate"),
                numberOfDays = obj.optInt("numberOfDays", 0),
                reason = obj.optString("reason"),
                supportingDocumentUri = obj.optString("supportingDocumentUri"),
                overallStatus = obj.optString("overallStatus", LeaveApprovalStatus.PENDING_HOD)
            )
        }

        return list.sortedByDescending { it.createdAt }
    }

    fun save(context: Context, records: List<LeaveRequestRecord>) {
        val arr = JSONArray()
        records.forEach { record ->
            arr.put(
                JSONObject()
                    .put("requestId", record.requestId)
                    .put("createdAt", record.createdAt)
                    .put("employeeId", record.employeeId)
                    .put("employeeName", record.employeeName)
                    .put("leaveType", record.leaveType)
                    .put("fromDate", record.fromDate)
                    .put("toDate", record.toDate)
                    .put("numberOfDays", record.numberOfDays)
                    .put("reason", record.reason)
                    .put("supportingDocumentUri", record.supportingDocumentUri)
                    .put("overallStatus", record.overallStatus)
            )
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LEAVE_REQUESTS, arr.toString())
            .apply()
    }
}
