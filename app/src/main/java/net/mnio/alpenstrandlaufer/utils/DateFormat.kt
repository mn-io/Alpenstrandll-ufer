package net.mnio.alpenstrandlaufer.utils

import android.content.Context
import android.text.format.DateUtils

private const val DATE_TIME = DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_DATE or
        DateUtils.FORMAT_SHOW_WEEKDAY or DateUtils.FORMAT_ABBREV_ALL

/** Date and time range in the phone's language and 12/24 hour setting; a shared date is shown once. */
fun formatRange(context: Context, start: Long, end: Long): String =
    DateUtils.formatDateRange(context, start, end, DATE_TIME)

/** Only the time if [time] is today, otherwise date and time. */
fun formatSince(context: Context, time: Long): String =
    DateUtils.formatDateTime(
        context, time, if (DateUtils.isToday(time)) DateUtils.FORMAT_SHOW_TIME else DATE_TIME
    )
