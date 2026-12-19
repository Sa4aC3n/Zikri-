package com.example.prayer.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class EgyptCity(
    val id: String,
    val cityNameAr: String,
    val governorateId: String,
    val governorateNameAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String = PrayerSettings.DEFAULT_EGYPT_TIMEZONE,
    val isGovernorateCapital: Boolean = true
)

data class NearestCityMatch(
    val city: EgyptCity,
    val distanceKm: Double
)

/**
 * Offline curated catalog of all 27 Egyptian governorates and major cities with verified coordinates.
 * Works 100% offline with zero network dependency.
 */
object EgyptCitiesCatalog {

    val cities: List<EgyptCity> = listOf(
        // 1. القاهرة
        EgyptCity("cairo", "القاهرة", "gov_cairo", "القاهرة", 30.0444, 31.2357, isGovernorateCapital = true),
        EgyptCity("new_cairo", "القاهرة الجديدة", "gov_cairo", "القاهرة", 30.0074, 31.4913, isGovernorateCapital = false),
        EgyptCity("helwan", "حلوان", "gov_cairo", "القاهرة", 29.8414, 31.3342, isGovernorateCapital = false),

        // 2. الجيزة
        EgyptCity("giza", "الجيزة", "gov_giza", "الجيزة", 30.0131, 31.2089, isGovernorateCapital = true),
        EgyptCity("sixth_of_october", "السادس من أكتوبر", "gov_giza", "الجيزة", 29.9285, 30.9188, isGovernorateCapital = false),
        EgyptCity("sheikh_zayed", "الشيخ زايد", "gov_giza", "الجيزة", 30.0561, 30.9760, isGovernorateCapital = false),

        // 3. الإسكندرية
        EgyptCity("alexandria", "الإسكندرية", "gov_alexandria", "الإسكندرية", 31.2001, 29.9187, isGovernorateCapital = true),
        EgyptCity("borg_el_arab", "برج العرب", "gov_alexandria", "الإسكندرية", 30.9102, 29.5469, isGovernorateCapital = false),

        // 4. القليوبية
        EgyptCity("banha", "بنها", "gov_qalyubia", "القليوبية", 30.4660, 31.1848, isGovernorateCapital = true),
        EgyptCity("shubra_el_kheima", "شبرا الخيمة", "gov_qalyubia", "القليوبية", 30.1286, 31.2422, isGovernorateCapital = false),

        // 5. الشرقية
        EgyptCity("zagazig", "الزقازيق", "gov_sharqia", "الشرقية", 30.5877, 31.5020, isGovernorateCapital = true),
        EgyptCity("tenth_of_ramadan", "العاشر من رمضان", "gov_sharqia", "الشرقية", 30.3065, 31.7414, isGovernorateCapital = false),

        // 6. الدقهلية
        EgyptCity("mansoura", "المنصورة", "gov_dakahlia", "الدقهلية", 31.0409, 31.3785, isGovernorateCapital = true),
        EgyptCity("mit_ghamr", "ميت غمر", "gov_dakahlia", "الدقهلية", 30.7163, 31.2586, isGovernorateCapital = false),

        // 7. الغربية
        EgyptCity("tanta", "طنطا", "gov_gharbia", "الغربية", 30.7865, 31.0004, isGovernorateCapital = true),
        EgyptCity("mahalla", "المحلة الكبرى", "gov_gharbia", "الغربية", 30.9706, 31.1669, isGovernorateCapital = false),

        // 8. المنوفية
        EgyptCity("shibin_el_kom", "شبين الكوم", "gov_monufia", "المنوفية", 30.5526, 31.0101, isGovernorateCapital = true),
        EgyptCity("sadat_city", "مدينة السادات", "gov_monufia", "المنوفية", 30.3811, 30.5266, isGovernorateCapital = false),

        // 9. البحيرة
        EgyptCity("damanhur", "دمنهور", "gov_beheira", "البحيرة", 31.0341, 30.4682, isGovernorateCapital = true),
        EgyptCity("kafr_el_dawwar", "كفر الدوار", "gov_beheira", "البحيرة", 31.1339, 30.1297, isGovernorateCapital = false),

        // 10. كفر الشيخ
        EgyptCity("kafr_el_sheikh", "كفر الشيخ", "gov_kafr_el_sheikh", "كفر الشيخ", 31.1107, 30.9388, isGovernorateCapital = true),
        EgyptCity("desouk", "دسوق", "gov_kafr_el_sheikh", "كفر الشيخ", 31.1326, 30.6479, isGovernorateCapital = false),

        // 11. دمياط
        EgyptCity("damietta", "دمياط", "gov_damietta", "دمياط", 31.4175, 31.8144, isGovernorateCapital = true),
        EgyptCity("new_damietta", "دمياط الجديدة", "gov_damietta", "دمياط", 31.4368, 31.6763, isGovernorateCapital = false),

        // 12. بورسعيد
        EgyptCity("port_said", "بورسعيد", "gov_port_said", "بورسعيد", 31.2653, 32.3019, isGovernorateCapital = true),

        // 13. الإسماعيلية
        EgyptCity("ismailia", "الإسماعيلية", "gov_ismailia", "الإسماعيلية", 30.5965, 32.2715, isGovernorateCapital = true),

        // 14. السويس
        EgyptCity("suez", "السويس", "gov_suez", "السويس", 29.9668, 32.5498, isGovernorateCapital = true),

        // 15. مطروح
        EgyptCity("marsa_matruh", "مرسى مطروح", "gov_matruh", "مطروح", 31.3543, 27.2373, isGovernorateCapital = true),
        EgyptCity("el_alamein", "العلمين", "gov_matruh", "مطروح", 30.8301, 28.9547, isGovernorateCapital = false),
        EgyptCity("siwa", "سيوة", "gov_matruh", "مطروح", 29.2032, 25.5195, isGovernorateCapital = false),

        // 16. الفيوم
        EgyptCity("fayoum", "الفيوم", "gov_fayoum", "الفيوم", 29.3084, 30.8428, isGovernorateCapital = true),

        // 17. بني سويف
        EgyptCity("beni_suef", "بني سويف", "gov_beni_suef", "بني سويف", 29.0661, 31.0994, isGovernorateCapital = true),

        // 18. المنيا
        EgyptCity("minya", "المنيا", "gov_minya", "المنيا", 28.1099, 30.7503, isGovernorateCapital = true),
        EgyptCity("mallawi", "ملوي", "gov_minya", "المنيا", 27.7314, 30.8417, isGovernorateCapital = false),

        // 19. أسيوط
        EgyptCity("asyut", "أسيوط", "gov_asyut", "أسيوط", 27.1809, 31.1837, isGovernorateCapital = true),

        // 20. سوهاج
        EgyptCity("sohag", "سوهاج", "gov_sohag", "سوهاج", 26.5569, 31.6948, isGovernorateCapital = true),
        EgyptCity("girga", "جرجا", "gov_sohag", "سوهاج", 26.3383, 31.8916, isGovernorateCapital = false),

        // 21. قنا
        EgyptCity("qena", "قنا", "gov_qena", "قنا", 26.1551, 32.7160, isGovernorateCapital = true),
        EgyptCity("nag_hammadi", "نجع حمادي", "gov_qena", "قنا", 26.0495, 32.2414, isGovernorateCapital = false),

        // 22. الأقصر
        EgyptCity("luxor", "الأقصر", "gov_luxor", "الأقصر", 25.6872, 32.6396, isGovernorateCapital = true),

        // 23. أسوان
        EgyptCity("aswan", "أسوان", "gov_aswan", "أسوان", 24.0889, 32.8998, isGovernorateCapital = true),
        EgyptCity("kom_ombo", "كوم أمبو", "gov_aswan", "أسوان", 24.4760, 32.9463, isGovernorateCapital = false),

        // 24. البحر الأحمر
        EgyptCity("hurghada", "الغردقة", "gov_red_sea", "البحر الأحمر", 27.2579, 33.8116, isGovernorateCapital = true),
        EgyptCity("marsa_alam", "مرسى علم", "gov_red_sea", "البحر الأحمر", 25.0676, 34.8790, isGovernorateCapital = false),

        // 25. الوادي الجديد
        EgyptCity("kharga", "الخارجة", "gov_new_valley", "الوادي الجديد", 25.4390, 30.5586, isGovernorateCapital = true),
        EgyptCity("dakhla", "الداخلة", "gov_new_valley", "الوادي الجديد", 25.5167, 29.0000, isGovernorateCapital = false),

        // 26. شمال سيناء
        EgyptCity("arish", "العريش", "gov_north_sinai", "شمال سيناء", 31.1321, 33.8033, isGovernorateCapital = true),

        // 27. جنوب سيناء
        EgyptCity("el_tor", "الطور", "gov_south_sinai", "جنوب سيناء", 28.2417, 33.6222, isGovernorateCapital = true),
        EgyptCity("sharm_el_sheikh", "شرم الشيخ", "gov_south_sinai", "جنوب سيناء", 27.9158, 34.3300, isGovernorateCapital = false),
        EgyptCity("dahab", "دهب", "gov_south_sinai", "جنوب سيناء", 28.5091, 34.5136, isGovernorateCapital = false)
    )

    val governorateIds: Set<String> = cities.map { it.governorateId }.toSet()

    fun findById(id: String): EgyptCity? = cities.firstOrNull { it.id == id }

    fun search(query: String): List<EgyptCity> {
        val normalizedQuery = normalizeArabic(query)
        if (normalizedQuery.isBlank()) return cities
        return cities.filter { city ->
            normalizeArabic(city.cityNameAr).contains(normalizedQuery) ||
                normalizeArabic(city.governorateNameAr).contains(normalizedQuery)
        }
    }

    fun findNearestCity(latitude: Double, longitude: Double): NearestCityMatch {
        var bestCity = cities.first()
        var bestDistance = Double.MAX_VALUE
        for (city in cities) {
            val d = haversineDistanceKm(latitude, longitude, city.latitude, city.longitude)
            if (d < bestDistance) {
                bestDistance = d
                bestCity = city
            }
        }
        return NearestCityMatch(city = bestCity, distanceKm = bestDistance)
    }

    private fun normalizeArabic(input: String): String {
        return input.trim()
            .replace(Regex("[\\u064B-\\u0652\\u0670]"), "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .lowercase()
    }

    private fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }
}
