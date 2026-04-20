package com.cholebhature.apnaims.data

import android.content.Context
import org.json.JSONArray

object ModuleOrderStorage {
    private const val PREFS_NAME = "ims_storage"
    private const val KEY_MODULE_ORDER = "module_order"

    fun load(context: Context): List<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_MODULE_ORDER, null) ?: return emptyList()

        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optInt(i, Int.MIN_VALUE)
                    if (value != Int.MIN_VALUE) add(value)
                }
            }.distinct()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, moduleOrder: List<Int>) {
        val arr = JSONArray()
        moduleOrder.distinct().forEach { arr.put(it) }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MODULE_ORDER, arr.toString())
            .apply()
    }
}
