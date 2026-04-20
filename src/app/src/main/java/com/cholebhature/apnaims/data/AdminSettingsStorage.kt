package com.cholebhature.apnaims.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AdminSettingsStorage {
    private const val PREFS_NAME = "ims_storage"
    private const val KEY_ADMIN_SETTINGS = "admin_settings"

    fun load(context: Context): AdminSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ADMIN_SETTINGS, null) ?: return AdminSettings()

        return try {
            val obj = JSONObject(raw)
            AdminSettings(
                gradingSystem = obj.optString("gradingSystem", "Percentage"),
                autoGenerateUniqueId = obj.optBoolean("autoGenerateUniqueId", true),
                currency = obj.optString("currency", "USD ($)"),
                timeZone = obj.optString("timeZone", "GMT +05:30"),
                country = obj.optString("country", "United States"),
                courses = readStringArray(obj.optJSONArray("courses"), AdminSettings().courses),
                batches = readStringArray(obj.optJSONArray("batches"), AdminSettings().batches),
                subjects = readStringArray(obj.optJSONArray("subjects"), AdminSettings().subjects),
                includeElectives = obj.optBoolean("includeElectives", false),
                studentCategories = readStringArray(obj.optJSONArray("studentCategories"), AdminSettings().studentCategories)
            )
        } catch (_: Exception) {
            AdminSettings()
        }
    }

    fun save(context: Context, settings: AdminSettings) {
        val obj = JSONObject()
            .put("gradingSystem", settings.gradingSystem)
            .put("autoGenerateUniqueId", settings.autoGenerateUniqueId)
            .put("currency", settings.currency)
            .put("timeZone", settings.timeZone)
            .put("country", settings.country)
            .put("courses", JSONArray(settings.courses))
            .put("batches", JSONArray(settings.batches))
            .put("subjects", JSONArray(settings.subjects))
            .put("includeElectives", settings.includeElectives)
            .put("studentCategories", JSONArray(settings.studentCategories))

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ADMIN_SETTINGS, obj.toString())
            .apply()
    }

    private fun readStringArray(array: JSONArray?, fallback: List<String>): List<String> {
        if (array == null) return fallback

        val list = buildList {
            for (i in 0 until array.length()) {
                val value = array.optString(i).trim()
                if (value.isNotBlank()) add(value)
            }
        }

        return if (list.isEmpty()) fallback else list.distinct()
    }
}
