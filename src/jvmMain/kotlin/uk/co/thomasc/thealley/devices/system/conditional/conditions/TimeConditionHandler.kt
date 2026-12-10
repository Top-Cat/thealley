package uk.co.thomasc.thealley.devices.system.conditional.conditions

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import uk.co.thomasc.thealley.devices.AlleyEventBusShim
import uk.co.thomasc.thealley.devices.system.TickEvent

class TimeConditionHandler(condition: TimeCondition) : Condition<TimeCondition>(condition) {
    private val tz = condition.timezone?.let { TimeZone.of(it) } ?: TimeZone.UTC

    override suspend fun setupHandler(bus: AlleyEventBusShim) {
        var nextChange = Instant.DISTANT_PAST

        bus.handle<TickEvent> { ev ->
            if (ev.now > nextChange) {
                val (localTime, localDate) = ev.now.toLocalDateTime(tz).let { dt -> dt.time to dt.date }
                val timeCond = localTime > condition.from && localTime < condition.to

                updateCondition(dayAllowed(localDate) && timeCond)

                nextChange = nextBoundary(ev.now, localDate)
            }
        }
    }

    private fun dayAllowed(date: LocalDate): Boolean =
        condition.days.isEmpty() || condition.days.getOrElse(date.dayOfWeek.ordinal) { false }

    private fun nextBoundary(now: Instant, today: LocalDate): Instant {
        return (0..7).asSequence()
            .map { today.plus(it, DateTimeUnit.DAY) }
            .filter(::dayAllowed)
            .flatMap { date ->
                sequenceOf(
                    date.atTime(condition.from).toInstant(tz),
                    date.atTime(condition.to).toInstant(tz)
                )
            }
            .filter { it >= now }
            .minOrNull()
            ?: Instant.DISTANT_FUTURE
    }
}
