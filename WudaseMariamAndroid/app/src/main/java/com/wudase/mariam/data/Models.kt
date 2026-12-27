package com.wudase.mariam.data

data class Lang(val code: String, val label: String)

data class Part(
    val id: String,
    val dayOfWeek: Int?,          // 0=Sunday..6=Saturday, null if not a weekday entry
    val title: Map<String, String>,
    val header: Map<String, String>,
    val body: Map<String, String>,
    val dayName: Map<String, String> = emptyMap(),
) {
    fun titleIn(lang: String) = title[lang] ?: title["en"] ?: id
    fun headerIn(lang: String) = header[lang] ?: ""
    fun bodyIn(lang: String) = body[lang] ?: body["en"] ?: ""
    fun dayNameIn(lang: String) = dayName[lang] ?: dayName["en"] ?: titleIn(lang)
}

data class AppContent(
    val appName: String,
    val appNameAm: String,
    val languages: List<Lang>,
    val defaultLanguage: String,
    val parts: List<Part>,
    val ui: Map<String, Map<String, String>>,
) {
    fun ui(key: String, lang: String): String = ui[key]?.get(lang) ?: ui[key]?.get("en") ?: key
}
