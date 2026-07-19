package com.zfkirke0109.vozbridge

data class GlossaryRule(val source: String, val replacement: String)

object GlossaryRules {
    fun parse(text: String): List<GlossaryRule> = text
        .lineSequence()
        .map(String::trim)
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .mapNotNull { line ->
            val separator = line.indexOf("=>")
            if (separator <= 0) return@mapNotNull null
            val source = line.substring(0, separator).trim()
            val replacement = line.substring(separator + 2).trim()
            if (source.isEmpty() || replacement.isEmpty()) null else GlossaryRule(source, replacement)
        }
        .sortedByDescending { it.source.length }
        .toList()

    fun apply(text: String, rules: List<GlossaryRule>): String {
        var result = text
        for (rule in rules) {
            result = Regex(Regex.escape(rule.source), RegexOption.IGNORE_CASE)
                .replace(result, rule.replacement)
        }
        return result.trim()
    }
}
