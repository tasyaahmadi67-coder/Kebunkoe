package com.example.domain

import com.example.data.local.PlantEntity
import com.example.data.remote.OpenMeteoResponse
import kotlin.math.abs
import kotlin.math.min

enum class PlantStatusCode { RED, YELLOW, GREEN }

data class EvaluatedPlantStatus(
    val code: PlantStatusCode,
    val label: String,
    val iconEmoji: String,
    val patternLabel: String,
    val waterDiff: Int,
    val fertDiff: Int
)

enum class WeatherAdviceType { RAIN, HUMID, HOT, NORMAL }

data class WeatherAdvice(
    val type: WeatherAdviceType,
    val iconEmoji: String,
    val title: String,
    val detail: String
)

object PlantStatusEvaluator {

    fun evaluate(plant: PlantEntity, today: String = DateUtils.getTodayWita()): EvaluatedPlantStatus {
        val nextWaterDate = DateUtils.addDays(plant.lastWatered, plant.waterInterval.coerceAtLeast(1))
        val waterDiff = DateUtils.diffDays(nextWaterDate, today)

        val nextFertDate = DateUtils.addDays(plant.lastFertilized, plant.fertilizeInterval.coerceAtLeast(1))
        val fertDiff = DateUtils.diffDays(nextFertDate, today)

        val levels = listOf(plant.pestLevel, plant.weedLevel, plant.diseaseLevel)
        val isActiveIssue = plant.healthStatus != "Sembuh"
        val hasSevereIssue = isActiveIssue && levels.contains("Berat")
        val hasModerateIssue = isActiveIssue && (levels.contains("Sedang") || levels.contains("Ringan"))

        if (waterDiff < 0 || fertDiff < 0 || hasSevereIssue) {
            val reason = when {
                waterDiff < 0 -> "Terlambat siram ${abs(waterDiff)} hari"
                fertDiff < 0 -> "Terlambat pupuk ${abs(fertDiff)} hari"
                else -> "Ada gejala berat! Cek tanaman"
            }
            return EvaluatedPlantStatus(
                code = PlantStatusCode.RED,
                label = reason,
                iconEmoji = "❗",
                patternLabel = "Garis Tebal Merah",
                waterDiff = waterDiff,
                fertDiff = fertDiff
            )
        }

        if (waterDiff <= 1 || fertDiff <= 1 || hasModerateIssue) {
            val reason = when {
                waterDiff == 0 -> "Siram hari ini"
                fertDiff == 0 -> "Pupuk hari ini"
                waterDiff == 1 -> "Siram besok"
                fertDiff == 1 -> "Pupuk besok"
                else -> "Pantau hama/gulma ringan"
            }
            return EvaluatedPlantStatus(
                code = PlantStatusCode.YELLOW,
                label = reason,
                iconEmoji = "⚠",
                patternLabel = "Garis Putus-putus Kuning",
                waterDiff = waterDiff,
                fertDiff = fertDiff
            )
        }

        return EvaluatedPlantStatus(
            code = PlantStatusCode.GREEN,
            label = "Aman, $waterDiff hari lagi",
            iconEmoji = "✔",
            patternLabel = "Garis Solid Hijau",
            waterDiff = waterDiff,
            fertDiff = fertDiff
        )
    }

    fun evaluateWeatherAdvice(weather: OpenMeteoResponse?): WeatherAdvice? {
        val current = weather?.current ?: return null
        val daily = weather.daily ?: return null
        val rainProb = daily.precipitationProbabilityMax.firstOrNull() ?: 0
        val rainSum = daily.precipitationSum.firstOrNull() ?: 0.0
        val humidity = current.relativeHumidity2m
        val maxTemp = daily.temperature2mMax.firstOrNull() ?: 0.0

        return when {
            rainProb >= 70 || rainSum >= 5.0 -> WeatherAdvice(
                type = WeatherAdviceType.RAIN,
                iconEmoji = "🌧",
                title = "Hujan hari ini. Tunda siram.",
                detail = "Peluang hujan $rainProb% (${rainSum} mm)"
            )
            humidity >= 85 -> WeatherAdvice(
                type = WeatherAdviceType.HUMID,
                iconEmoji = "⚠",
                title = "Lembap tinggi. Waspada jamur.",
                detail = "Kelembapan udara $humidity%"
            )
            maxTemp >= 34.0 && rainProb < 40 -> WeatherAdvice(
                type = WeatherAdviceType.HOT,
                iconEmoji = "☀",
                title = "Panas terik. Siram pagi atau sore.",
                detail = "Suhu maksimal ${maxTemp}°C"
            )
            else -> WeatherAdvice(
                type = WeatherAdviceType.NORMAL,
                iconEmoji = "🌤",
                title = "Cuaca cerah. Siram sesuai jadwal.",
                detail = "Suhu ${current.temperature2m}°C • Lembap $humidity%"
            )
        }
    }
}
