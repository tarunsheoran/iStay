package com.tarun.istay.util

import com.tarun.istay.data.local.entity.BillType
import com.tarun.istay.data.local.entity.DocumentType
import com.tarun.istay.data.local.entity.PaymentMode
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Small helpers for showing values the Indian way, e.g. ₹12,000 and "3 Dec 2026". */

private val rupeeFormat: NumberFormat =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).apply {
        maximumFractionDigits = 0
    }

private val dateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
private val shortDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM")
private val monthFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM yyyy")
private val monthNameFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM")

fun formatRupees(amount: Long): String = rupeeFormat.format(amount)

/** "3 Dec 2026" */
fun formatDate(date: LocalDate): String = date.format(dateFormat)

/** "3 Dec" */
fun formatShortDate(date: LocalDate): String = date.format(shortDateFormat)

/** "Dec 2026" */
fun formatMonth(month: YearMonth): String = month.format(monthFormat)

/** "December" */
fun monthName(month: YearMonth): String = month.format(monthNameFormat)

/** 1 → "1st", 2 → "2nd", 11 → "11th", 22 → "22nd" */
fun ordinal(day: Int): String {
    val suffix = if (day in 11..13) "th" else when (day % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$day$suffix"
}

/** "1 day" / "5 days" */
fun days(count: Long): String = if (count == 1L) "1 day" else "$count days"

val PaymentMode.label: String
    get() = when (this) {
        PaymentMode.UPI -> "UPI"
        PaymentMode.CASH -> "Cash"
        PaymentMode.BANK_TRANSFER -> "Bank transfer"
        PaymentMode.CHEQUE -> "Cheque"
    }

val BillType.label: String
    get() = when (this) {
        BillType.ELECTRICITY -> "Electricity"
        BillType.WATER -> "Water"
        BillType.MAINTENANCE -> "Maintenance"
        BillType.INTERNET -> "Internet"
        BillType.GAS -> "Gas"
        BillType.OTHER -> "Other"
    }

val DocumentType.label: String
    get() = when (this) {
        DocumentType.AGREEMENT -> "Rent agreement"
        DocumentType.ID_PROOF -> "ID proof"
        DocumentType.MOVE_IN_PHOTO -> "Move-in photo"
        DocumentType.OTHER -> "Other"
    }

/** "FY 2026-27" for a financial year starting in April 2026. */
fun financialYearLabel(startYear: Int): String = "FY %d-%02d".format(startYear, (startYear + 1) % 100)

/** Material's DatePicker works in UTC milliseconds; these convert to/from LocalDate. */
fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.utcMillisToLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
