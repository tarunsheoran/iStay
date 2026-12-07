package com.tarun.istay.domain

/**
 * Converts a rupee amount to words using the Indian numbering system
 * (thousand, lakh, crore), as required on rent receipts.
 *   15000   → "Fifteen Thousand"
 *   125050  → "One Lakh Twenty Five Thousand Fifty"
 */
object AmountInWords {

    private val ones = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
        "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen",
        "Eighteen", "Nineteen"
    )
    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    /** "Rupees Fifteen Thousand Only" */
    fun rupees(amount: Long): String = "Rupees ${toWords(amount)} Only"

    fun toWords(amount: Long): String {
        require(amount >= 0) { "Amount can't be negative" }
        if (amount == 0L) return "Zero"

        var rest = amount
        val crore = rest / 10_000_000; rest %= 10_000_000
        val lakh = rest / 100_000; rest %= 100_000
        val thousand = rest / 1_000; rest %= 1_000
        val hundred = rest / 100; rest %= 100

        val parts = mutableListOf<String>()
        if (crore > 0) parts += "${toWords(crore)} Crore"     // recursion handles 100+ crore
        if (lakh > 0) parts += "${belowHundred(lakh.toInt())} Lakh"
        if (thousand > 0) parts += "${belowHundred(thousand.toInt())} Thousand"
        if (hundred > 0) parts += "${ones[hundred.toInt()]} Hundred"
        if (rest > 0) parts += belowHundred(rest.toInt())
        return parts.joinToString(" ")
    }

    private fun belowHundred(n: Int): String =
        if (n < 20) ones[n]
        else listOf(tens[n / 10], ones[n % 10]).filter { it.isNotEmpty() }.joinToString(" ")
}
