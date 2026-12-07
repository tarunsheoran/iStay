package com.tarun.istay.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountInWordsTest {

    @Test
    fun `small numbers`() {
        assertEquals("Zero", AmountInWords.toWords(0))
        assertEquals("Seven", AmountInWords.toWords(7))
        assertEquals("Nineteen", AmountInWords.toWords(19))
        assertEquals("Forty", AmountInWords.toWords(40))
        assertEquals("Ninety Nine", AmountInWords.toWords(99))
    }

    @Test
    fun `hundreds and thousands`() {
        assertEquals("Five Hundred", AmountInWords.toWords(500))
        assertEquals("Fifteen Thousand", AmountInWords.toWords(15_000))
        assertEquals("Twelve Thousand Five Hundred Fifty", AmountInWords.toWords(12_550))
    }

    @Test
    fun `indian lakh and crore system`() {
        assertEquals("One Lakh", AmountInWords.toWords(100_000))
        assertEquals("One Lakh Twenty Five Thousand Fifty", AmountInWords.toWords(125_050))
        assertEquals("Two Crore Fifty Lakh", AmountInWords.toWords(25_000_000))
    }

    @Test
    fun `rupees wording for receipts`() {
        assertEquals("Rupees Eighteen Thousand Only", AmountInWords.rupees(18_000))
    }
}
