package com.cholebhature.apnaims.data

import android.content.Context
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PayrollDecisionStorage {
    private const val PREFS_NAME = "ims_storage"
    private const val KEY_PREFIX = "payroll_decisions_"

    fun loadCurrentMonth(context: Context): Map<String, PayrollDecision> {
        return loadForMonth(context, currentMonthKey())
    }

    fun loadForMonth(context: Context, monthKey: String): Map<String, PayrollDecision> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(storageKey(monthKey), null) ?: return emptyMap()

        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val employeeId = keys.next()
                    val value = obj.optJSONObject(employeeId) ?: continue
                    val statusName = value.optString("status", PayrollStatus.PENDING.name)
                    val status = runCatching { PayrollStatus.valueOf(statusName) }.getOrDefault(PayrollStatus.PENDING)
                    val reason = value.optString("rejectionReason", "")
                    put(employeeId, PayrollDecision(status = status, rejectionReason = reason))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveCurrentMonth(context: Context, decisions: Map<String, PayrollDecision>) {
        saveForMonth(context, currentMonthKey(), decisions)
    }

    fun saveForMonth(context: Context, monthKey: String, decisions: Map<String, PayrollDecision>) {
        val root = JSONObject()
        decisions.forEach { (employeeId, decision) ->
            root.put(
                employeeId,
                JSONObject()
                    .put("status", decision.status.name)
                    .put("rejectionReason", decision.rejectionReason)
            )
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(storageKey(monthKey), root.toString())
            .apply()
    }

    fun currentMonthKey(): String {
        return SimpleDateFormat("yyyy_MM", Locale.US).format(Date())
    }

    private fun storageKey(monthKey: String): String {
        return "$KEY_PREFIX$monthKey"
    }
}
