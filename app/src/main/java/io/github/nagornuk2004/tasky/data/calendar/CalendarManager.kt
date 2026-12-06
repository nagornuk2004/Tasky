package io.github.nagornuk2004.tasky.data.calendar

import android.content.ContentValues
import android.content.Context
import android.provider.CalendarContract
import java.util.TimeZone

class CalendarManager(context: Context) {

    private val resolver = context.contentResolver

    private fun getWritableCalendarId(): Long? {
        val projection = arrayOf(CalendarContract.Calendars._ID)
        val selection = "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?"
        val args = arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString())

        resolver.query(CalendarContract.Calendars.CONTENT_URI, projection, selection, args, null)
            ?.use { if (it.moveToFirst()) return it.getLong(0) }
        return null
    }

    fun insertEvent(
        title: String,
        description: String?,
        dueMillis: Long
    ): Long? {
        val calendarId = getWritableCalendarId() ?: return null

        val values = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, calendarId)
            put(CalendarContract.Events.TITLE, title)
            put(CalendarContract.Events.DESCRIPTION, description)
            put(CalendarContract.Events.DTSTART, dueMillis)
            put(CalendarContract.Events.DTEND, dueMillis)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        }
        val uri = resolver.insert(CalendarContract.Events.CONTENT_URI, values)
        return uri?.lastPathSegment?.toLongOrNull()
    }
}