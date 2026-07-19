package com.zfkirke0109.vozbridge

import android.content.Context

class GlossaryStore(context: Context) {
    private val preferences = context.getSharedPreferences("vozbridge_glossary", Context.MODE_PRIVATE)

    fun loadText(): String = preferences.getString(KEY_TEXT, DEFAULT_GLOSSARY) ?: DEFAULT_GLOSSARY

    fun saveText(text: String) {
        preferences.edit().putString(KEY_TEXT, text).apply()
    }

    fun loadRules(): List<GlossaryRule> = GlossaryRules.parse(loadText())

    companion object {
        private const val KEY_TEXT = "rules"
        private val DEFAULT_GLOSSARY = """
            # One correction per line: heard or translated phrase => preferred English
            mano => dude
            beleza => all good
            tudo bem => how are you
        """.trimIndent()
    }
}
