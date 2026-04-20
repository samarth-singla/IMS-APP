package com.cholebhature.apnaims.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PayrollApprovalStorage {
    private const val PREFS_NAME = "ims_storage"
    private const val KEY_PREFIX = "payroll_approved_"

    fun loadCurrentMonth(context: Context): Set<String> {
        val key = monthKey()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()
    }

    fun saveCurrentMonth(context: Context, approvedEmployeeIds: Set<String>) {
        val key = monthKey()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(key, approvedEmployeeIds)
            .apply()
    }

    private fun monthKey(): String {
        val month = SimpleDateFormat("yyyy_MM", Locale.US).format(Date())
        return "$KEY_PREFIX$month"
    }
}
