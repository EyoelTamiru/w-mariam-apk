package com.wudase.mariam.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object ContentRepository {

    suspend fun load(context: Context): AppContent = withContext(Dispatchers.IO) {
        val json = context.assets.open("wudase_mariam.json").bufferedReader().use { it.readText() }
        parse(JSONObject(json))
    }

    private fun strMap(o: JSONObject): Map<String, String> {
        val m = mutableMapOf<String, String>()
        o.keys().forEach { m[it] = o.optString(it) }
        return m
    }

    private fun parse(root: JSONObject): AppContent {
        val app = root.getJSONObject("app")
        val langs = (0 until root.getJSONArray("languages").length()).map { i ->
            val o = root.getJSONArray("languages").getJSONObject(i)
            Lang(o.getString("code"), o.getString("label"))
        }
        val parts = (0 until root.getJSONArray("parts").length()).map { i ->
            val p = root.getJSONArray("parts").getJSONObject(i)
            Part(
                id = p.getString("id"),
                dayOfWeek = if (p.isNull("dayOfWeek")) null else p.getInt("dayOfWeek"),
                title = strMap(p.getJSONObject("title")),
                header = strMap(p.getJSONObject("header")),
                body = strMap(p.getJSONObject("body")),
                dayName = p.optJSONObject("dayName")?.let { strMap(it) } ?: emptyMap(),
            )
        }
        val ui = mutableMapOf<String, Map<String, String>>()
        root.optJSONObject("ui")?.keys()?.forEach { key ->
            ui[key] = strMap(root.getJSONObject("ui").getJSONObject(key))
        }
        return AppContent(
            appName = app.optString("name", "Wudase Mariam"),
            appNameAm = app.optString("nameAm", app.optString("name")),
            languages = langs,
            defaultLanguage = root.optString("defaultLanguage", "am"),
            parts = parts,
            ui = ui,
        )
    }
}
