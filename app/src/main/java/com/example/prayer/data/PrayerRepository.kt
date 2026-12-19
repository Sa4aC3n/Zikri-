package com.example.prayer.data

import com.example.prayer.domain.CalculationMethodOption
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.prayer.domain.EgyptCity
import com.example.prayer.domain.LocationSource
import com.example.prayer.domain.MadhabOption
import com.example.prayer.domain.PrayerAdjustments
import com.example.prayer.domain.PrayerDaySchedule
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.PrayerType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneId

class PrayerRepository(
    private val prayerSettingsDao: PrayerSettingsDao,
    private val calculator: PrayerTimesCalculator = PrayerTimesCalculator()
) {

    val settingsFlow: Flow<PrayerSettings> = prayerSettingsDao.observeSettings().map { entity ->
        entity?.toDomainModel() ?: PrayerSettings()
    }

    suspend fun getSettings(): PrayerSettings {
        return prayerSettingsDao.getSettings()?.toDomainModel() ?: PrayerSettings()
    }

    suspend fun selectManualCity(city: EgyptCity) {
        val current = getSettings()
        val updated = current.copy(
            isCitySelected = true,
            countryCode = "EG",
            governorateId = city.governorateId,
            governorateNameAr = city.governorateNameAr,
            cityId = city.id,
            cityNameAr = city.cityNameAr,
            latitude = city.latitude,
            longitude = city.longitude,
            timeZoneId = city.timeZoneId,
            locationSource = LocationSource.MANUAL,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        prayerSettingsDao.upsertSettings(PrayerSettingsEntity.fromDomainModel(updated))
    }

    suspend fun saveGpsLocation(latitude: Double, longitude: Double): PrayerSettings {
        val current = getSettings()
        val nearest = EgyptCitiesCatalog.findNearestCity(latitude, longitude)
        val isWithinEgypt = nearest.distanceKm <= 160.0

        val updated = if (isWithinEgypt) {
            current.copy(
                isCitySelected = true,
                countryCode = "EG",
                governorateId = nearest.city.governorateId,
                governorateNameAr = nearest.city.governorateNameAr,
                cityId = nearest.city.id,
                cityNameAr = nearest.city.cityNameAr,
                latitude = latitude,
                longitude = longitude,
                timeZoneId = PrayerSettings.DEFAULT_EGYPT_TIMEZONE,
                locationSource = LocationSource.GPS,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        } else {
            val formattedCoords = "%.2f°, %.2f°".format(java.util.Locale.US, latitude, longitude)
            current.copy(
                isCitySelected = true,
                countryCode = "GPS",
                governorateId = "",
                governorateNameAr = "",
                cityId = "gps_custom",
                cityNameAr = "موقعي الحالي ($formattedCoords)",
                latitude = latitude,
                longitude = longitude,
                timeZoneId = ZoneId.systemDefault().id,
                locationSource = LocationSource.GPS,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        }

        prayerSettingsDao.upsertSettings(PrayerSettingsEntity.fromDomainModel(updated))
        return updated
    }

    suspend fun updateCalculationMethod(method: CalculationMethodOption) {
        val current = getSettings()
        val updated = current.copy(
            calculationMethod = method,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        prayerSettingsDao.upsertSettings(PrayerSettingsEntity.fromDomainModel(updated))
    }

    suspend fun updateMadhab(madhab: MadhabOption) {
        val current = getSettings()
        val updated = current.copy(
            madhab = madhab,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        prayerSettingsDao.upsertSettings(PrayerSettingsEntity.fromDomainModel(updated))
    }

    suspend fun updateAdjustment(prayerType: PrayerType, minutes: Int) {
        val current = getSettings()
        val updated = current.copy(
            adjustments = current.adjustments.withAdjustment(prayerType, minutes),
            updatedAtEpochMs = System.currentTimeMillis()
        )
        prayerSettingsDao.upsertSettings(PrayerSettingsEntity.fromDomainModel(updated))
    }

    suspend fun resetAdjustments() {
        val current = getSettings()
        val updated = current.copy(
            adjustments = PrayerAdjustments(),
            updatedAtEpochMs = System.currentTimeMillis()
        )
        prayerSettingsDao.upsertSettings(PrayerSettingsEntity.fromDomainModel(updated))
    }

    fun calculateSchedule(
        settings: PrayerSettings,
        nowInstant: Instant = Instant.now()
    ): PrayerDaySchedule? {
        if (!settings.isCitySelected) return null
        return calculator.calculateSchedule(settings, nowInstant)
    }
}
