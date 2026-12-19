package com.example.fasting.notifications

import com.example.fasting.domain.FastingCalendarDay
import com.example.fasting.domain.FastingCalendarEngine
import com.example.fasting.domain.FastingOccasion
import com.example.fasting.domain.FastingReminderTiming
import com.example.fasting.domain.FastingSettings
import com.example.fasting.domain.ScheduledFastingReminder
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.tracker.reminders.TrackerReminderScheduler
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * Pure deterministic Fasting Reminder Planner with STRICT overlap merging.
 *
 * Key Sharia & UX guarantees:
 * 1. If Monday or Thursday coincides with one of the White Days (13, 14, 15 Hijri),
 *    NEVER emits two separate reminders — emits ONE merged notification explaining BOTH occasions!
 * 2. Gentle non-obligatory wording («هل ترغب في صيام النافلة؟») and NEVER prescribes a verbal
 *    intention formula (النية محلها القلب).
 * 3. Automatically skips forbidden fasting days (Eid al-Fitr, Eid al-Adha, Days of Tashriq)
 *    and obligatory Ramadan days.
 */
object FastingReminderPlanner {

    private val ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE

    fun buildDedupKey(timing: FastingReminderTiming, targetFastingDate: LocalDate): String {
        return "${timing.id}:${targetFastingDate.format(ISO_DATE)}"
    }

    /**
     * Evaluates ALL enabled evening occasions for [targetDay] and returns a single merged
     * [ScheduledFastingReminder] if at least one enabled evening trigger applies (or null if none).
     */
    fun buildEveningReminderForTargetDay(
        targetDay: FastingCalendarDay,
        settings: FastingSettings,
        zoneId: ZoneId
    ): ScheduledFastingReminder? {
        if (!targetDay.isRecommendedVoluntaryFastingDay) return null

        val activeOccasions = linkedSetOf<FastingOccasion>()

        if (settings.mondayThursdayEnabled) {
            if (targetDay.isMonday && settings.mondayEveningEnabled) {
                activeOccasions.add(FastingOccasion.MONDAY)
            }
            if (targetDay.isThursday && settings.thursdayEveningEnabled) {
                activeOccasions.add(FastingOccasion.THURSDAY)
            }
        }

        if (settings.whiteDaysEnabled && targetDay.isWhiteDay) {
            val isFirstWhiteDayEve = targetDay.hijriDay == 13 && settings.whiteDaysDay12EveningEnabled
            val isAnyWhiteDayEve = settings.whiteDaysEachEveEnabled
            if (isFirstWhiteDayEve || isAnyWhiteDayEve) {
                activeOccasions.add(FastingOccasion.WHITE_DAY)
            }
        }

        if (activeOccasions.isEmpty()) return null

        val eveDate = targetDay.gregorianDate.minusDays(1)
        val localTime = TrackerReminderScheduler.parseTimeHHmm(settings.eveningReminderTimeHHmm)
        val triggerTime = eveDate.atTime(localTime).atZone(zoneId)

        val (title, body) = composeEveningCopy(targetDay, activeOccasions)
        return ScheduledFastingReminder(
            timing = FastingReminderTiming.EVE_BEFORE,
            targetFastingDate = targetDay.gregorianDate,
            triggerTime = triggerTime,
            occasions = activeOccasions,
            hijriDay = targetDay.hijriDay,
            hijriMonthNameAr = targetDay.hijriMonthNameAr,
            titleAr = title,
            bodyAr = body,
            dedupKey = buildDedupKey(FastingReminderTiming.EVE_BEFORE, targetDay.gregorianDate),
            requestCode = FastingReminderTiming.EVE_BEFORE.requestCode
        )
    }

    /**
     * Evaluates ALL enabled Fajr-day occasions for [targetDay] and returns ONE merged
     * morning/pre-Fajr reminder if `fajrDayReminderEnabled` is active.
     */
    fun buildFajrDayReminderForTargetDay(
        targetDay: FastingCalendarDay,
        settings: FastingSettings,
        prayerSettings: PrayerSettings,
        prayerCalculator: PrayerTimesCalculator,
        zoneId: ZoneId
    ): ScheduledFastingReminder? {
        if (!settings.fajrDayReminderEnabled) return null
        if (!targetDay.isRecommendedVoluntaryFastingDay) return null

        val activeOccasions = linkedSetOf<FastingOccasion>()
        if (settings.mondayThursdayEnabled) {
            if (targetDay.isMonday && settings.mondayEveningEnabled) activeOccasions.add(FastingOccasion.MONDAY)
            if (targetDay.isThursday && settings.thursdayEveningEnabled) activeOccasions.add(FastingOccasion.THURSDAY)
        }
        if (settings.whiteDaysEnabled && targetDay.isWhiteDay) {
            activeOccasions.add(FastingOccasion.WHITE_DAY)
        }
        if (activeOccasions.isEmpty()) return null

        val triggerTime: ZonedDateTime = if (prayerSettings.isCitySelected) {
            val raw = prayerCalculator.calculateRawForDate(prayerSettings, targetDay.gregorianDate)
            // 30 minutes before Fajr so user has calm time for suhoor if they wish to fast
            raw.fajr.minusMinutes(30)
        } else {
            val fallbackTime = TrackerReminderScheduler.parseTimeHHmm(settings.fajrFallbackTimeHHmm)
            targetDay.gregorianDate.atTime(fallbackTime).atZone(zoneId)
        }

        val (title, body) = composeFajrDayCopy(targetDay, activeOccasions)
        return ScheduledFastingReminder(
            timing = FastingReminderTiming.FAJR_OF_DAY,
            targetFastingDate = targetDay.gregorianDate,
            triggerTime = triggerTime,
            occasions = activeOccasions,
            hijriDay = targetDay.hijriDay,
            hijriMonthNameAr = targetDay.hijriMonthNameAr,
            titleAr = title,
            bodyAr = body,
            dedupKey = buildDedupKey(FastingReminderTiming.FAJR_OF_DAY, targetDay.gregorianDate),
            requestCode = FastingReminderTiming.FAJR_OF_DAY.requestCode
        )
    }

    /**
     * Finds the next upcoming evening reminder AND the next upcoming Fajr-day reminder
     * strictly after [nowInstant] within the next 45 days.
     */
    fun planNextUpcomingReminders(
        fastingSettings: FastingSettings,
        prayerSettings: PrayerSettings,
        prayerCalculator: PrayerTimesCalculator = PrayerTimesCalculator(),
        nowInstant: Instant = Instant.now()
    ): List<ScheduledFastingReminder> {
        val zoneId = resolveZoneId(prayerSettings.timeZoneId)
        val today = nowInstant.atZone(zoneId).toLocalDate()

        var nextEve: ScheduledFastingReminder? = null
        var nextFajr: ScheduledFastingReminder? = null

        for (dayOffset in 0..45) {
            if (nextEve != null && nextFajr != null) break
            val targetDate = today.plusDays(dayOffset.toLong())
            val dayInfo = FastingCalendarEngine.evaluateGregorianDate(
                gregorianDate = targetDate,
                hijriDayOffset = fastingSettings.hijriDayOffset,
                today = today
            )

            if (nextEve == null) {
                val candidate = buildEveningReminderForTargetDay(dayInfo, fastingSettings, zoneId)
                if (candidate != null && candidate.triggerTime.toInstant().isAfter(nowInstant)) {
                    nextEve = candidate
                }
            }

            if (nextFajr == null) {
                val candidate = buildFajrDayReminderForTargetDay(
                    targetDay = dayInfo,
                    settings = fastingSettings,
                    prayerSettings = prayerSettings,
                    prayerCalculator = prayerCalculator,
                    zoneId = zoneId
                )
                if (candidate != null && candidate.triggerTime.toInstant().isAfter(nowInstant)) {
                    nextFajr = candidate
                }
            }
        }

        return listOfNotNull(nextEve, nextFajr).sortedBy { it.triggerTime.toInstant() }
    }

    private fun composeEveningCopy(
        targetDay: FastingCalendarDay,
        occasions: Set<FastingOccasion>
    ): Pair<String, String> {
        val hasMon = FastingOccasion.MONDAY in occasions
        val hasThu = FastingOccasion.THURSDAY in occasions
        val hasWhite = FastingOccasion.WHITE_DAY in occasions

        return when {
            (hasMon || hasThu) && hasWhite -> {
                val weekdayAr = if (hasMon) "الاثنين" else "الخميس"
                val whiteLabel = if (targetDay.hijriDay == 13) {
                    "بداية الأيام البيض (${targetDay.hijriDay} ${targetDay.hijriMonthNameAr})"
                } else {
                    "اليوم ${targetDay.hijriDay} من الأيام البيض"
                }
                "غدًا $weekdayAr و$whiteLabel" to
                    "غدًا يجتمع صيام $weekdayAr مع الأيام البيض، هل ترغب في صيام النافلة؟"
            }
            hasMon -> {
                "تذكير بصيام الاثنين" to "غدًا الاثنين، هل ترغب في صيام النافلة؟"
            }
            hasThu -> {
                "تذكير بصيام الخميس" to "غدًا الخميس، هل ترغب في صيام النافلة؟"
            }
            hasWhite -> {
                if (targetDay.hijriDay == 13) {
                    "الأيام البيض من شهر ${targetDay.hijriMonthNameAr}" to
                        "غدًا تبدأ الأيام البيض (13 و14 و15 ${targetDay.hijriMonthNameAr})، هل ترغب في صيام النافلة؟"
                } else {
                    "تذكير بالأيام البيض (${targetDay.hijriDay} ${targetDay.hijriMonthNameAr})" to
                        "غدًا اليوم ${targetDay.hijriDay} من الأيام البيض، هل ترغب في صيام النافلة؟"
                }
            }
            else -> "تذكير بصيام النافلة" to "غدًا يوم مناسب لصيام النافلة، هل ترغب في الصيام؟"
        }
    }

    private fun composeFajrDayCopy(
        targetDay: FastingCalendarDay,
        occasions: Set<FastingOccasion>
    ): Pair<String, String> {
        val hasMon = FastingOccasion.MONDAY in occasions
        val hasThu = FastingOccasion.THURSDAY in occasions
        val hasWhite = FastingOccasion.WHITE_DAY in occasions

        return when {
            (hasMon || hasThu) && hasWhite -> {
                val weekdayAr = if (hasMon) "الاثنين" else "الخميس"
                "فجر يوم $weekdayAr والأيام البيض" to
                    "اليوم $weekdayAr (${targetDay.hijriDay} ${targetDay.hijriMonthNameAr})، وقت السحور لمن يرغب في صيام النافلة."
            }
            hasMon -> "فجر يوم الاثنين" to "اليوم الاثنين، وقت السحور لمن يرغب في صيام النافلة."
            hasThu -> "فجر يوم الخميس" to "اليوم الخميس، وقت السحور لمن يرغب في صيام النافلة."
            else -> "فجر اليوم ${targetDay.hijriDay} من الأيام البيض" to
                "اليوم من الأيام البيض (${targetDay.hijriDay} ${targetDay.hijriMonthNameAr})، وقت السحور لمن يرغب في صيام النافلة."
        }
    }

    private fun resolveZoneId(timeZoneId: String): ZoneId {
        return try {
            ZoneId.of(timeZoneId)
        } catch (_: Exception) {
            ZoneId.of(PrayerSettings.DEFAULT_EGYPT_TIMEZONE)
        }
    }
}
