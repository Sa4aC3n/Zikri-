package com.example.prayer.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.prayer.domain.CalculationMethodOption
import com.example.prayer.domain.LocationSource
import com.example.prayer.domain.MadhabOption
import com.example.prayer.domain.PrayerAdjustments
import com.example.prayer.domain.PrayerSettings

@Entity(tableName = "prayer_settings")
data class PrayerSettingsEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val isCitySelected: Boolean = false,
    val countryCode: String = "EG",
    val governorateId: String = "",
    val governorateNameAr: String = "",
    val cityId: String = "",
    val cityNameAr: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timeZoneId: String = PrayerSettings.DEFAULT_EGYPT_TIMEZONE,
    val locationSource: String = LocationSource.MANUAL.id,
    val calculationMethod: String = CalculationMethodOption.EGYPTIAN.id,
    val madhab: String = MadhabOption.SHAFI.id,
    val fajrAdjustmentMinutes: Int = 0,
    val sunriseAdjustmentMinutes: Int = 0,
    val dhuhrAdjustmentMinutes: Int = 0,
    val asrAdjustmentMinutes: Int = 0,
    val maghribAdjustmentMinutes: Int = 0,
    val ishaAdjustmentMinutes: Int = 0,
    val updatedAtEpochMs: Long = 0L
) {
    fun toDomainModel(): PrayerSettings = PrayerSettings(
        isCitySelected = isCitySelected,
        countryCode = countryCode,
        governorateId = governorateId,
        governorateNameAr = governorateNameAr,
        cityId = cityId,
        cityNameAr = cityNameAr,
        latitude = latitude,
        longitude = longitude,
        timeZoneId = timeZoneId,
        locationSource = LocationSource.fromId(locationSource),
        calculationMethod = CalculationMethodOption.fromId(calculationMethod),
        madhab = MadhabOption.fromId(madhab),
        adjustments = PrayerAdjustments(
            fajr = fajrAdjustmentMinutes,
            sunrise = sunriseAdjustmentMinutes,
            dhuhr = dhuhrAdjustmentMinutes,
            asr = asrAdjustmentMinutes,
            maghrib = maghribAdjustmentMinutes,
            isha = ishaAdjustmentMinutes
        ),
        updatedAtEpochMs = updatedAtEpochMs
    )

    companion object {
        const val SINGLETON_ID = 1

        fun fromDomainModel(settings: PrayerSettings): PrayerSettingsEntity = PrayerSettingsEntity(
            id = SINGLETON_ID,
            isCitySelected = settings.isCitySelected,
            countryCode = settings.countryCode,
            governorateId = settings.governorateId,
            governorateNameAr = settings.governorateNameAr,
            cityId = settings.cityId,
            cityNameAr = settings.cityNameAr,
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZoneId = settings.timeZoneId,
            locationSource = settings.locationSource.id,
            calculationMethod = settings.calculationMethod.id,
            madhab = settings.madhab.id,
            fajrAdjustmentMinutes = settings.adjustments.fajr,
            sunriseAdjustmentMinutes = settings.adjustments.sunrise,
            dhuhrAdjustmentMinutes = settings.adjustments.dhuhr,
            asrAdjustmentMinutes = settings.adjustments.asr,
            maghribAdjustmentMinutes = settings.adjustments.maghrib,
            ishaAdjustmentMinutes = settings.adjustments.isha,
            updatedAtEpochMs = settings.updatedAtEpochMs
        )
    }
}
