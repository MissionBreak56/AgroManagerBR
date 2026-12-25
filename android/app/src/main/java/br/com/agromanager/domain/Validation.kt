package br.com.agromanager.domain

import java.time.LocalDate
import java.time.format.DateTimeParseException

object Validation {
    fun validName(value: String): Boolean = value.trim().length >= 2
    fun validArea(value: Double): Boolean = value.isFinite() && value >= 0.0
    fun validPlotArea(value: Double, propertyArea: Double): Boolean =
        validArea(value) && value > 0.0 && (propertyArea <= 0.0 || value <= propertyArea)
    fun validCycleDays(value: Int): Boolean = value in 0..2000
    fun validMeterReading(previous: Double, proposed: Double): Boolean =
        previous.isFinite() && proposed.isFinite() && previous >= 0.0 && proposed >= previous
    fun validDateRange(start: String, end: String): Boolean {
        if (start.isBlank() && end.isBlank()) return true
        return try {
            val startDate = start.takeIf { it.isNotBlank() }?.let(LocalDate::parse)
            val endDate = end.takeIf { it.isNotBlank() }?.let(LocalDate::parse)
            startDate == null || endDate == null || !endDate.isBefore(startDate)
        } catch (_: DateTimeParseException) {
            false
        }
    }
}
