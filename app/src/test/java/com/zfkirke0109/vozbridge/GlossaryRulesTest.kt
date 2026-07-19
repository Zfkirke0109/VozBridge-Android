package com.zfkirke0109.vozbridge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlossaryRulesTest {
    @Test
    fun parsesCommentsAndRules() {
        val rules = GlossaryRules.parse("""
            # Friend profile
            mano => dude
            tudo bem => how are you
            invalid line
        """.trimIndent())
        assertEquals(2, rules.size)
        assertTrue(rules.first().source.length >= rules.last().source.length)
    }

    @Test
    fun appliesRulesCaseInsensitively() {
        val rules = GlossaryRules.parse("mano => dude")
        assertEquals("dude, DUE!", GlossaryRules.apply("Mano, DUE!", rules))
    }
}
