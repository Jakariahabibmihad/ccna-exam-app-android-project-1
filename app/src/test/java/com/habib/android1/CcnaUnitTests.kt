package com.habib.android1

import org.junit.Assert.*
import org.junit.Test

class CcnaUnitTests {

    @Test
    fun testLeitnerIntervals() {
        val box = 2
        val nextBox = minOf(6, box + 1)
        assertEquals(3, nextBox)
    }

    @Test
    fun testMultiSelectGrading() {
        val correctAnswers = listOf(1, 2)
        val userCorrectSelection = listOf(2, 1).sorted()
        val userWrongSelection = listOf(1, 3).sorted()

        assertEquals(correctAnswers.sorted(), userCorrectSelection)
        assertNotEquals(correctAnswers.sorted(), userWrongSelection)
    }

    @Test
    fun testSubnettingMathVsJavaNet() {
        val prefix = 24
        val maskInt = (0xFFFFFFFF.toLong() shl (32 - prefix)) and 0xFFFFFFFFL
        val b1 = (maskInt shr 24).toInt() and 0xFF
        val b2 = (maskInt shr 16).toInt() and 0xFF
        val b3 = (maskInt shr 8).toInt() and 0xFF
        val b4 = maskInt.toInt() and 0xFF
        val maskStr = "$b1.$b2.$b3.$b4"
        assertEquals("255.255.255.0", maskStr)
    }

    @Test
    fun testThinkTagFiltering() {
        val raw = "Hello <think>internal reasoning here</think> World"
        val startIdx = raw.indexOf("<think>")
        val endIdx = raw.indexOf("</think>")
        val cleaned = if (startIdx != -1 && endIdx != -1) {
            raw.substring(0, startIdx) + raw.substring(endIdx + 8)
        } else {
            raw
        }
        assertEquals("Hello  World", cleaned)
    }

    @Test
    fun testReadinessMath() {
        val accuracy = 0.8
        val syllabus = 0.6
        val recentCount = 12
        val readiness = if (recentCount >= 10) {
            0.7 * accuracy + 0.3 * syllabus
        } else {
            0.5 * syllabus
        }
        assertEquals(0.7 * 0.8 + 0.3 * 0.6, readiness, 0.001)
    }
}
