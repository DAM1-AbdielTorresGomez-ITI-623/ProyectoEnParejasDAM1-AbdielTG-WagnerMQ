package cr.ac.utn.rota.util

import android.content.Context
import cr.ac.utn.rota.R
import cr.ac.utn.rota.domain.model.DonationRequest
import cr.ac.utn.rota.domain.model.RequestStatus
import cr.ac.utn.rota.domain.model.User
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object RequestTimeUtil {
    fun firstName(user: User): String = (user.username?.takeIf { it.isNotBlank() }
        ?: user.name).trim().takeWhile { !it.isWhitespace() }

    fun requestTime(context: Context, request: DonationRequest,
                    now: Instant = Instant.now()): String {
        if (request.status == RequestStatus.PENDING) return elapsed(context, request.createdAt, now)
        val status = context.getString(when (request.status) {
            RequestStatus.ACCEPTED -> R.string.TextAccepted
            RequestStatus.REJECTED -> R.string.TextRejected
            RequestStatus.CANCELLED -> R.string.rota_status_cancelled
            RequestStatus.COMPLETED -> R.string.rota_status_finished
            RequestStatus.PENDING -> R.string.TextPending
        })
        val changed = request.statusChangedAt ?: return status
        return context.getString(R.string.rota_status_elapsed, status, elapsed(context, changed, now).replaceFirstChar { it.lowercase(context.resources.configuration.locales[0]) })
    }

    private fun elapsed(context: Context, date: Instant, now: Instant): String {
        val minutes = Duration.between(date, now).toMinutes().coerceAtLeast(0)
        if (minutes == 0L) return context.getString(R.string.rota_time_now)
        val start = date.atOffset(ZoneOffset.UTC).toLocalDateTime()
        val end = now.atOffset(ZoneOffset.UTC).toLocalDateTime()
        val calendarMonths = ChronoUnit.MONTHS.between(YearMonth.from(start), YearMonth.from(end))
        val months = if (start.plusMonths(calendarMonths).isAfter(end)) calendarMonths - 1 else calendarMonths
        val years = months / 12
        val (resource, count) = when {
            years >= 1 -> R.plurals.rota_years_ago to years
            months >= 1 -> R.plurals.rota_months_ago to months
            minutes < 60 -> R.plurals.rota_minutes_ago to minutes
            minutes < 1440 -> R.plurals.rota_hours_ago to minutes / 60
            minutes < 10080 -> R.plurals.rota_days_ago to minutes / 1440
            else -> R.plurals.rota_weeks_ago to minutes / 10080
        }
        val quantity = count.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        return context.resources.getQuantityString(resource, quantity, quantity)
    }

    fun chatTime(context: Context, date: Instant): String {
        val locale = context.resources.configuration.locales[0]
        val local = date.atZone(ZoneId.systemDefault())
        val clock = local.format(DateTimeFormatter.ofPattern("h:mm", locale))
        return context.getString(if (local.hour < 12) R.string.rota_time_am else R.string.rota_time_pm, clock)
    }

    fun conversationTime(context: Context, date: Instant,
                         now: Instant = Instant.now()): String {
        val locale = context.resources.configuration.locales[0]
        val zone = ZoneId.systemDefault()
        val local = date.atZone(zone)
        return when (ChronoUnit.DAYS.between(local.toLocalDate(), now.atZone(zone).toLocalDate())) {
            0L -> local.format(DateTimeFormatter.ofPattern("H:mm", locale))
            1L -> context.getString(R.string.rota_yesterday)
            in 2L..6L -> local.format(DateTimeFormatter.ofPattern("EEE", locale))
                .trimEnd('.').replaceFirstChar { it.titlecase(locale) }
            else -> local.format(DateTimeFormatter.ofPattern("d/M/yy", locale))
        }
    }
}
