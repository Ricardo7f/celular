package com.dddblocker.callblocker

import android.content.Context
import org.json.JSONArray

object Prefs {
    private const val FILE = "call_blocker_prefs"
    private const val KEY_DDDS = "allowed_ddds"
    private const val KEY_LOG = "blocked_log"
    private const val DEFAULT_DDD = "79"

    fun getAllowedDDDs(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_DDDS, DEFAULT_DDD) ?: DEFAULT_DDD
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun setAllowedDDDs(context: Context, ddds: Set<String>) {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_DDDS, ddds.joinToString(",")).apply()
    }

    fun logBlockedCall(context: Context, number: String, ddd: String?) {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_LOG, "[]") ?: "[]"
        val array = try { JSONArray(existing) } catch (e: Exception) { JSONArray() }

        val entry = org.json.JSONObject()
        entry.put("number", number)
        entry.put("ddd", ddd ?: "?")
        entry.put("timestamp", System.currentTimeMillis())
        array.put(entry)

        // mantém só os últimos 200 registros
        val trimmed = if (array.length() > 200) {
            JSONArray().apply {
                for (i in (array.length() - 200) until array.length()) put(array.get(i))
            }
        } else array

        prefs.edit().putString(KEY_LOG, trimmed.toString()).apply()
    }

    fun getBlockedLog(context: Context): List<Triple<String, String, Long>> {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_LOG, "[]") ?: "[]"
        val array = try { JSONArray(raw) } catch (e: Exception) { JSONArray() }
        val list = mutableListOf<Triple<String, String, Long>>()
        for (i in array.length() - 1 downTo 0) {
            val obj = array.getJSONObject(i)
            list.add(Triple(obj.getString("number"), obj.getString("ddd"), obj.getLong("timestamp")))
        }
        return list
    }
}
