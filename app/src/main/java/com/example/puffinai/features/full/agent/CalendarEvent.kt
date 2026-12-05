package com.example.puffinai.features.full.agent

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import com.example.puffinai.inference.PromptBuilder.cleanModelOutput

data class CalendarEvent(
    val title: String,
    val startMillis: Long,
    val endMillis: Long,
    val location: String
)

fun parseCalendarEvents(raw: String): List<CalendarEvent> {
    val cleaned = raw.lines().filterNot { it.trim().startsWith("Request:", true) }.joinToString("\n")

    val title = cleanModelOutput(Regex("Title:\\s*(.+)").find(cleaned)?.groupValues?.get(1)?.trim() ?: "New Event")
    val startDateStr = Regex("StartDate:\\s*(.+)").find(cleaned)?.groupValues?.get(1)?.trim()
    val endDateStr = Regex("EndDate:\\s*(.+)").find(cleaned)?.groupValues?.get(1)?.trim() ?: startDateStr
    val startTimeStr = Regex("StartTime:\\s*(.+)").find(cleaned)?.groupValues?.get(1)?.trim() ?: "09:00"
    val endTimeStr = Regex("EndTime:\\s*(.+)").find(cleaned)?.groupValues?.get(1)?.trim() ?: "10:00"
    val location = cleanModelOutput(Regex("Location:\\s*(.+)").find(cleaned)?.groupValues?.get(1)?.trim() ?: "")

    val dateFormatter = java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
    val startDate = try { java.time.LocalDate.parse(startDateStr, dateFormatter) } catch (e: Exception) { java.time.LocalDate.now() }
    val endDate = try { java.time.LocalDate.parse(endDateStr, dateFormatter) } catch (e: Exception) { startDate }

    val safeEndDate = if (java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) > 30) {
        startDate.plusDays(30)
    } else endDate

    val events = mutableListOf<CalendarEvent>()
    var currentDate = startDate
    while (!currentDate.isAfter(safeEndDate)) {
        val startMillis = toEpochMillis(currentDate, startTimeStr)
        val endMillis = toEpochMillis(currentDate, endTimeStr)
        events.add(CalendarEvent(title, startMillis, endMillis, location))
        currentDate = currentDate.plusDays(1)
    }
    return events
}

private fun toEpochMillis(date: java.time.LocalDate, time: String): Long {
    val timeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm")
    val localTime = try { java.time.LocalTime.parse(time, timeFormatter) } catch (e: Exception) { java.time.LocalTime.of(9, 0) }
    return date.atTime(localTime).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun openCalendarEvent(context: Context, event: CalendarEvent) {
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.startMillis)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endMillis)
        putExtra(CalendarContract.Events.TITLE, event.title)
        putExtra(CalendarContract.Events.EVENT_LOCATION, event.location)
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}