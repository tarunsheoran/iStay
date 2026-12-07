package com.tarun.istay.data.local

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.YearMonth

/**
 * SQLite only understands simple types (numbers, text). These converters tell
 * Room how to save Java date types as text and read them back.
 *
 * We store them in ISO format ("2026-12-03", "2026-12") because ISO text sorts
 * in date order, so queries like "BETWEEN April and March" work correctly.
 */
class Converters {

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun fromYearMonth(month: YearMonth?): String? = month?.toString()

    @TypeConverter
    fun toYearMonth(value: String?): YearMonth? = value?.let(YearMonth::parse)
}
