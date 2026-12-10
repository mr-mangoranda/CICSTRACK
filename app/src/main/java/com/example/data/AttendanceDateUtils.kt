package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class YearMonthKey(
  val year: Int,
  val monthZeroBased: Int, // Calendar.JANUARY (0) .. Calendar.DECEMBER (11)
) {
  val storageKey: String
    get() = String.format(Locale.US, "%04d-%02d", year, monthZeroBased + 1)

  fun plusMonths(delta: Int): YearMonthKey {
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, monthZeroBased)
      set(Calendar.DAY_OF_MONTH, 1)
      add(Calendar.MONTH, delta)
    }
    return YearMonthKey(
      year = cal.get(Calendar.YEAR),
      monthZeroBased = cal.get(Calendar.MONTH),
    )
  }

  fun displayLabel(): String {
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, monthZeroBased)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    return SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
  }
}

data class CalendarDayCell(
  val dayOfMonth: Int?,
  val dateKey: String?,
  val isToday: Boolean = false,
)

/**
 * API 24-safe date & calendar utilities backed by java.util.Calendar and ISO date keys (yyyy-MM-dd).
 */
object AttendanceDateUtils {
  fun todayDateKey(): String = formatDateKey(Calendar.getInstance())

  fun currentYearMonth(): YearMonthKey {
    val now = Calendar.getInstance()
    return YearMonthKey(
      year = now.get(Calendar.YEAR),
      monthZeroBased = now.get(Calendar.MONTH),
    )
  }

  fun yearMonthFromDateKey(dateKey: String): YearMonthKey {
    val parts = dateKey.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: currentYearMonth().year
    val m = (parts.getOrNull(1)?.toIntOrNull() ?: (currentYearMonth().monthZeroBased + 1)) - 1
    return YearMonthKey(year = y, monthZeroBased = m.coerceIn(0, 11))
  }

  fun formatDateKey(calendar: Calendar): String {
    return String.format(
      Locale.US,
      "%04d-%02d-%02d",
      calendar.get(Calendar.YEAR),
      calendar.get(Calendar.MONTH) + 1,
      calendar.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun formatYearMonthKey(calendar: Calendar): String {
    return String.format(
      Locale.US,
      "%04d-%02d",
      calendar.get(Calendar.YEAR),
      calendar.get(Calendar.MONTH) + 1,
    )
  }

  fun parseDateKey(dateKey: String): Calendar {
    val parts = dateKey.split("-")
    val cal = Calendar.getInstance()
    val y = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
    val m = (parts.getOrNull(1)?.toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1
    val d = parts.getOrNull(2)?.toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)
    cal.set(Calendar.YEAR, y)
    cal.set(Calendar.MONTH, m.coerceIn(0, 11))
    cal.set(Calendar.DAY_OF_MONTH, d.coerceIn(1, 31))
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal
  }

  /**
   * Builds Monday-first calendar week rows for the requested YearMonthKey.
   */
  fun buildMonthGrid(monthKey: YearMonthKey): List<List<CalendarDayCell>> {
    val todayKey = todayDateKey()
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, monthKey.year)
      set(Calendar.MONTH, monthKey.monthZeroBased)
      set(Calendar.DAY_OF_MONTH, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Convert Sunday=1..Saturday=7 -> Monday=0..Sunday=6
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val leadingBlanks = (firstDayOfWeek + 5) % 7

    val cells = mutableListOf<CalendarDayCell>()
    repeat(leadingBlanks) {
      cells.add(CalendarDayCell(dayOfMonth = null, dateKey = null))
    }

    for (day in 1..daysInMonth) {
      cal.set(Calendar.DAY_OF_MONTH, day)
      val key = formatDateKey(cal)
      cells.add(
        CalendarDayCell(
          dayOfMonth = day,
          dateKey = key,
          isToday = key == todayKey,
        )
      )
    }

    while (cells.size % 7 != 0) {
      cells.add(CalendarDayCell(dayOfMonth = null, dateKey = null))
    }

    return cells.chunked(7)
  }

  fun formatTime(millis: Long?): String {
    if (millis == null || millis <= 0L) return "—"
    return SimpleDateFormat("h:mm a", Locale.US).format(Date(millis))
  }

  fun formatShortMonthDay(dateKey: String): String {
    val cal = parseDateKey(dateKey)
    return SimpleDateFormat("MMM d", Locale.US).format(cal.time)
  }

  fun formatFullDate(dateKey: String): String {
    val cal = parseDateKey(dateKey)
    return SimpleDateFormat("EEE, MMM d, yyyy", Locale.US).format(cal.time)
  }

  fun formatHistoryRowDate(dateKey: String): String {
    val cal = parseDateKey(dateKey)
    return SimpleDateFormat("MMMM d, yyyy", Locale.US).format(cal.time)
  }

  fun formatDuration(minutes: Int): String {
    if (minutes <= 0) return "0 min"
    val hours = minutes / 60
    val rem = minutes % 60
    return when {
      hours > 0 && rem > 0 -> "${hours}h ${rem}m"
      hours > 0 -> if (hours == 1) "1 hour" else "$hours hours"
      else -> "$rem min"
    }
  }

  fun currentDashboardDateBanner(): String {
    return SimpleDateFormat("EEEE, MMMM d", Locale.US)
      .format(Date())
      .uppercase(Locale.US)
  }

  fun currentGreetingPrefix(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
      hour < 12 -> "Good morning"
      hour < 18 -> "Good afternoon"
      else -> "Good evening"
    }
  }

  /**
   * Computes credited shift minutes between Time In and Time Out.
   * Deducts a standard 60-minute lunch break for shifts over 5 hours (300 minutes),
   * and guarantees at least 1 minute for live prototype check-ins/outs done back-to-back.
   */
  fun computeCreditedMinutes(timeInMillis: Long, timeOutMillis: Long): Int {
    val rawMinutes = ((timeOutMillis - timeInMillis) / 60_000L).toInt().coerceAtLeast(1)
    return if (rawMinutes > 300) {
      (rawMinutes - 60).coerceAtMost(480)
    } else {
      rawMinutes.coerceAtMost(480)
    }
  }

  fun buildMillisOnDate(dateKey: String, hour24: Int, minute: Int): Long {
    val cal = parseDateKey(dateKey)
    cal.set(Calendar.HOUR_OF_DAY, hour24)
    cal.set(Calendar.MINUTE, minute)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  fun formatUpperMonthYear(monthKey: YearMonthKey): String =
    monthKey.displayLabel().uppercase(Locale.US)

  /**
   * Maps a YYYY-MM-DD date key into 4 weekly buckets (0..3) representing W1 (days 1-7),
   * W2 (days 8-14), W3 (days 15-21), and W4 (days 22-31).
   */
  fun weekOfMonthBucket(dateKey: String): Int {
    val day = dateKey.split("-").getOrNull(2)?.toIntOrNull() ?: 1
    return when {
      day <= 7 -> 0
      day <= 14 -> 1
      day <= 21 -> 2
      else -> 3
    }
  }

  /**
   * Estimates the projected completion date given remaining OJT hours and an average weekly pace.
   */
  fun estimateProjectedFinishDate(remainingHours: Int, weeklyPaceHours: Float): String {
    if (remainingHours <= 0) return "Completed"
    val safeWeeklyPace = weeklyPaceHours.coerceIn(4f, 60f)
    val daysNeeded = kotlin.math.ceil((remainingHours / safeWeeklyPace) * 7.0).toInt().coerceAtLeast(1)
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysNeeded)
    return SimpleDateFormat("MMM d, yyyy", Locale.US).format(cal.time)
  }

  fun formatActivityTimestamp(millis: Long): String {
    if (millis <= 0L) return "Recently"
    val eventCal = Calendar.getInstance().apply { timeInMillis = millis }
    val todayCal = Calendar.getInstance()
    val isSameDay =
      eventCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
        eventCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
    val timeText = SimpleDateFormat("h:mm a", Locale.US).format(Date(millis))
    return if (isSameDay) {
      "Today · $timeText"
    } else {
      val dateText = SimpleDateFormat("MMM d", Locale.US).format(Date(millis))
      "$dateText · $timeText"
    }
  }
}

