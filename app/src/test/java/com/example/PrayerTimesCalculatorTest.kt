package com.example

import com.example.prayer.domain.ArabicPrayerFormatter
import com.example.prayer.domain.CalculationMethodOption
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.prayer.domain.MadhabOption
import com.example.prayer.domain.PrayerAdjustments
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.PrayerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs

class PrayerTimesCalculatorTest {

    private val calculator = PrayerTimesCalculator()
    private val cairoZone = ZoneId.of("Africa/Cairo")

    private fun settingsForCity(
        cityId: String,
        method: CalculationMethodOption = CalculationMethodOption.EGYPTIAN,
        madhab: MadhabOption = MadhabOption.SHAFI,
        adjustments: PrayerAdjustments = PrayerAdjustments()
    ): PrayerSettings {
        val city = EgyptCitiesCatalog.findById(cityId)
            ?: error("Unknown city: $cityId")
        return PrayerSettings(
            isCitySelected = true,
            countryCode = "EG",
            governorateId = city.governorateId,
            governorateNameAr = city.governorateNameAr,
            cityId = city.id,
            cityNameAr = city.cityNameAr,
            latitude = city.latitude,
            longitude = city.longitude,
            timeZoneId = city.timeZoneId,
            calculationMethod = method,
            madhab = madhab,
            adjustments = adjustments
        )
    }

    private fun assertTimeCloseTo(
        label: String,
        actual: ZonedDateTime,
        expectedHour: Int,
        expectedMinute: Int,
        toleranceMinutes: Long = 4L
    ) {
        val expected = actual.withHour(expectedHour).withMinute(expectedMinute).withSecond(0).withNano(0)
        val diffMinutes = abs(Duration.between(actual, expected).toMinutes())
        assertTrue(
            "$label expected ~$expectedHour:%02d (±$toleranceMinutes min) but got ${actual.toLocalTime()}".format(expectedMinute),
            diffMinutes <= toleranceMinutes
        )
    }

    @Test
    fun `default settings set Egypt without assuming Cairo`() {
        val defaults = PrayerSettings()
        assertFalse("Must NOT assume Cairo before user selection", defaults.isCitySelected)
        assertEquals("EG", defaults.countryCode)
        assertEquals(CalculationMethodOption.EGYPTIAN, defaults.calculationMethod)
        assertEquals(MadhabOption.SHAFI, defaults.madhab)
        assertEquals("Africa/Cairo", defaults.timeZoneId)
        assertEquals("", defaults.cityId)
    }

    @Test
    fun `egypt cities catalog covers all 27 governorates and supports normalized Arabic search`() {
        assertEquals("Egypt must cover all 27 governorates", 27, EgyptCitiesCatalog.governorateIds.size)
        assertTrue(EgyptCitiesCatalog.cities.size >= 40)

        assertTrue(EgyptCitiesCatalog.search("اسكندرية").any { it.id == "alexandria" })
        assertTrue(EgyptCitiesCatalog.search("مرسي مطروح").any { it.id == "marsa_matruh" })
        assertTrue(EgyptCitiesCatalog.search("الاقصر").any { it.id == "luxor" })
        assertTrue(EgyptCitiesCatalog.search("اسوان").any { it.id == "aswan" })

        // Offline GPS Haversine matching
        val nearAlex = EgyptCitiesCatalog.findNearestCity(31.21, 29.93)
        assertEquals("alexandria", nearAlex.city.id)
        assertTrue(nearAlex.distanceKm < 5.0)

        val nearAswan = EgyptCitiesCatalog.findNearestCity(24.09, 32.90)
        assertEquals("aswan", nearAswan.city.id)
    }

    @Test
    fun `verify Cairo winter times against Egyptian General Authority of Survey reference`() {
        val cairo = settingsForCity("cairo")
        val winterDate = LocalDate.of(2026, 1, 15)
        val raw = calculator.calculateRawForDate(cairo, winterDate)

        // Egypt winter time = UTC+2
        assertEquals("+02:00", raw.fajr.offset.id)

        // Published Egyptian General Authority of Survey times for Cairo on Jan 15:
        // Fajr ~05:20, Sunrise ~06:51, Dhuhr ~12:04, Asr ~14:58, Maghrib ~17:17, Isha ~18:38
        assertTimeCloseTo("Cairo Winter Fajr", raw.fajr, 5, 20)
        assertTimeCloseTo("Cairo Winter Sunrise", raw.sunrise, 6, 51)
        assertTimeCloseTo("Cairo Winter Dhuhr", raw.dhuhr, 12, 4)
        assertTimeCloseTo("Cairo Winter Asr", raw.asr, 14, 58)
        assertTimeCloseTo("Cairo Winter Maghrib", raw.maghrib, 17, 17)
        assertTimeCloseTo("Cairo Winter Isha", raw.isha, 18, 38)

        // Strict chronological ordering
        assertTrue(raw.fajr.isBefore(raw.sunrise))
        assertTrue(raw.sunrise.isBefore(raw.dhuhr))
        assertTrue(raw.dhuhr.isBefore(raw.asr))
        assertTrue(raw.asr.isBefore(raw.maghrib))
        assertTrue(raw.maghrib.isBefore(raw.isha))
    }

    @Test
    fun `verify Cairo summer DST transition and times in Africa Cairo timezone`() {
        val cairo = settingsForCity("cairo")
        val summerDate = LocalDate.of(2026, 7, 15)
        val raw = calculator.calculateRawForDate(cairo, summerDate)

        // Egypt Daylight Saving Time (last Friday of April to last Thursday of October) = UTC+3
        assertEquals("+03:00", raw.dhuhr.offset.id)

        // Published Egyptian Authority times for Cairo on Jul 15 (DST UTC+3):
        // Fajr ~04:20, Sunrise ~06:05, Dhuhr ~13:01, Asr ~16:37, Maghrib ~19:57, Isha ~21:29
        assertTimeCloseTo("Cairo Summer DST Fajr", raw.fajr, 4, 20)
        assertTimeCloseTo("Cairo Summer DST Sunrise", raw.sunrise, 6, 5)
        assertTimeCloseTo("Cairo Summer DST Dhuhr", raw.dhuhr, 13, 1)
        assertTimeCloseTo("Cairo Summer DST Asr", raw.asr, 16, 37)
        assertTimeCloseTo("Cairo Summer DST Maghrib", raw.maghrib, 19, 57)
        assertTimeCloseTo("Cairo Summer DST Isha", raw.isha, 21, 29)
    }

    @Test
    fun `verify longitudinal and latitudinal accuracy across multiple Egyptian cities`() {
        val date = LocalDate.of(2026, 1, 15)
        val arish = calculator.calculateRawForDate(settingsForCity("arish"), date)
        val cairo = calculator.calculateRawForDate(settingsForCity("cairo"), date)
        val alexandria = calculator.calculateRawForDate(settingsForCity("alexandria"), date)
        val matruh = calculator.calculateRawForDate(settingsForCity("marsa_matruh"), date)
        val aswan = calculator.calculateRawForDate(settingsForCity("aswan"), date)

        // East to West solar noon (Dhuhr) progression: Arish < Cairo < Alexandria < Marsa Matruh
        assertTrue("Arish Dhuhr must be earlier than Cairo", arish.dhuhr.isBefore(cairo.dhuhr))
        assertTrue("Cairo Dhuhr must be earlier than Alexandria", cairo.dhuhr.isBefore(alexandria.dhuhr))
        assertTrue("Alexandria Dhuhr must be earlier than Marsa Matruh", alexandria.dhuhr.isBefore(matruh.dhuhr))

        // Longitude delta between Cairo (31.24E) and Matruh (27.24E) is ~4 degrees => ~16 minutes difference
        val cairoToMatruhMinutes = Duration.between(cairo.dhuhr, matruh.dhuhr).toMinutes()
        assertTrue("Expected 14..18 min difference between Cairo and Matruh Dhuhr, got $cairoToMatruhMinutes", cairoToMatruhMinutes in 14L..18L)

        // In northern hemisphere winter, southern Aswan has longer daylight than northern Alexandria
        val alexDaylightMin = Duration.between(alexandria.sunrise, alexandria.maghrib).toMinutes()
        val aswanDaylightMin = Duration.between(aswan.sunrise, aswan.maghrib).toMinutes()
        assertTrue("Aswan must have longer winter daylight than Alexandria", aswanDaylightMin > alexDaylightMin)
    }

    @Test
    fun `verify manual minute adjustments shift exact prayer instants`() {
        val date = LocalDate.of(2026, 3, 20)
        val baseline = calculator.calculateRawForDate(settingsForCity("alexandria"), date)
        val adjusted = calculator.calculateRawForDate(
            settingsForCity(
                cityId = "alexandria",
                adjustments = PrayerAdjustments(
                    fajr = 5,
                    sunrise = -2,
                    dhuhr = 3,
                    asr = -4,
                    maghrib = 2,
                    isha = -5
                )
            ),
            date
        )

        assertEquals(5L, Duration.between(baseline.fajr, adjusted.fajr).toMinutes())
        assertEquals(-2L, Duration.between(baseline.sunrise, adjusted.sunrise).toMinutes())
        assertEquals(3L, Duration.between(baseline.dhuhr, adjusted.dhuhr).toMinutes())
        assertEquals(-4L, Duration.between(baseline.asr, adjusted.asr).toMinutes())
        assertEquals(2L, Duration.between(baseline.maghrib, adjusted.maghrib).toMinutes())
        assertEquals(-5L, Duration.between(baseline.isha, adjusted.isha).toMinutes())
    }

    @Test
    fun `verify Hanafi madhab produces strictly later Asr than Shafi madhab`() {
        val date = LocalDate.of(2026, 5, 10)
        val shafi = calculator.calculateRawForDate(settingsForCity("mansoura", madhab = MadhabOption.SHAFI), date)
        val hanafi = calculator.calculateRawForDate(settingsForCity("mansoura", madhab = MadhabOption.HANAFI), date)

        val diffMin = Duration.between(shafi.asr, hanafi.asr).toMinutes()
        assertTrue("Hanafi Asr should be 45..80 minutes later than Shafi, got $diffMin", diffMin in 45L..80L)
        assertEquals("Fajr must remain unaffected by Asr madhab", shafi.fajr, hanafi.fajr)
    }

    @Test
    fun `verify sunrise is never treated as an obligatory prayer`() {
        val settings = settingsForCity("cairo")
        val date = LocalDate.of(2026, 1, 15)

        // Between Fajr (~05:20) and Sunrise (~06:51)
        val duringFajr = ZonedDateTime.of(date, LocalTime.of(6, 0), cairoZone)
        val scheduleDuringFajr = calculator.calculateSchedule(settings, duringFajr.toInstant())

        assertEquals(PrayerType.FAJR, scheduleDuringFajr.nextPrayerStatus.currentObligatoryPrayer)
        assertEquals(PrayerType.DHUHR, scheduleDuringFajr.nextPrayerStatus.nextPrayer)
        assertNotNull("Upcoming sunrise hint should be present during Fajr window", scheduleDuringFajr.nextPrayerStatus.upcomingSunriseTime)

        val sunriseEntry = scheduleDuringFajr.entries.first { it.type == PrayerType.SUNRISE }
        assertFalse(sunriseEntry.type.isObligatoryPrayer)
        assertFalse(sunriseEntry.isCurrentObligatory)
        assertFalse(sunriseEntry.isNextObligatory)

        // Between Sunrise (~06:51) and Dhuhr (~12:04)
        val afterSunrise = ZonedDateTime.of(date, LocalTime.of(9, 30), cairoZone)
        val scheduleAfterSunrise = calculator.calculateSchedule(settings, afterSunrise.toInstant())

        assertNull("After sunrise and before Dhuhr, no obligatory prayer is active", scheduleAfterSunrise.nextPrayerStatus.currentObligatoryPrayer)
        assertEquals(PrayerType.FAJR, scheduleAfterSunrise.nextPrayerStatus.lastEnteredObligatoryPrayer)
        assertEquals(PrayerType.DHUHR, scheduleAfterSunrise.nextPrayerStatus.nextPrayer)
        assertNull(scheduleAfterSunrise.nextPrayerStatus.upcomingSunriseTime)
    }

    @Test
    fun `verify day transition after Isha rolls next prayer to tomorrow Fajr and updates at midnight`() {
        val settings = settingsForCity("aswan")
        val date = LocalDate.of(2026, 1, 15)

        // 22:00 local (after Isha) -> Next obligatory prayer must be tomorrow's Fajr
        val afterIsha = ZonedDateTime.of(date, LocalTime.of(22, 0), cairoZone)
        val lateSchedule = calculator.calculateSchedule(settings, afterIsha.toInstant())

        assertEquals(PrayerType.ISHA, lateSchedule.nextPrayerStatus.currentObligatoryPrayer)
        assertEquals(PrayerType.FAJR, lateSchedule.nextPrayerStatus.nextPrayer)
        assertTrue(lateSchedule.nextPrayerStatus.isTomorrow)
        assertEquals(date.plusDays(1), lateSchedule.nextPrayerStatus.nextPrayerTime.toLocalDate())

        // 01:00 next day (after midnight, before Fajr) -> date updated to Jan 16, next prayer is today's Fajr
        val afterMidnight = ZonedDateTime.of(date.plusDays(1), LocalTime.of(1, 0), cairoZone)
        val earlySchedule = calculator.calculateSchedule(settings, afterMidnight.toInstant())

        assertEquals(date.plusDays(1), earlySchedule.date)
        assertEquals(PrayerType.FAJR, earlySchedule.nextPrayerStatus.nextPrayer)
        assertFalse(earlySchedule.nextPrayerStatus.isTomorrow)
        assertEquals(date.plusDays(1), earlySchedule.nextPrayerStatus.nextPrayerTime.toLocalDate())
        assertEquals(PrayerType.ISHA, earlySchedule.nextPrayerStatus.currentObligatoryPrayer)
    }

    @Test
    fun `verify Arabic Gregorian Hijri and 12-hour formatters produce valid non-empty strings`() {
        val date = LocalDate.of(2026, 3, 1)
        val greg = ArabicPrayerFormatter.formatGregorianDateAr(date)
        val hijri = ArabicPrayerFormatter.formatHijriDateAr(date)
        val morning = ArabicPrayerFormatter.formatTime12HourAr(ZonedDateTime.of(date, LocalTime.of(5, 14), cairoZone))
        val evening = ArabicPrayerFormatter.formatTime12HourAr(ZonedDateTime.of(date, LocalTime.of(18, 42), cairoZone))

        assertTrue(greg.contains("مارس") && greg.contains("2026"))
        assertTrue(hijri.contains("هـ"))
        assertEquals("05:14 ص", morning)
        assertEquals("06:42 م", evening)
    }
}
