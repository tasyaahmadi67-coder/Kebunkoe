package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LocationSettingsEntity
import com.example.domain.DateUtils
import com.example.ui.WeatherUiState
import com.example.ui.theme.WeatherBlueBg
import com.example.ui.theme.WeatherBlueBorder
import com.example.ui.theme.WeatherBlueText

@Composable
fun WeatherScreen(
    settings: LocationSettingsEntity,
    weatherState: WeatherUiState,
    highContrast: Boolean,
    onRefresh: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cuaca Lahan Kelompok",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${settings.locationName} (WITA)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("refresh_weather_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Perbarui Cuaca", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Segarkan", fontWeight = FontWeight.Bold)
                }
            }

            when (weatherState) {
                is WeatherUiState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text("Memuat data cuaca langsung...", fontWeight = FontWeight.Bold)
                    }
                }

                is WeatherUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Text("⚠ ${weatherState.message}", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onRefresh,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Coba Lagi", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is WeatherUiState.Success -> {
                    val current = weatherState.data.current
                    val daily = weatherState.data.daily

                    if (current != null && daily != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                WeatherMetricCard(
                                    label = "Suhu Kini",
                                    value = "${current.temperature2m}°C",
                                    icon = Icons.Default.Thermostat,
                                    bg = if (highContrast) Color.White else Color(0xFFFFF7ED),
                                    border = if (highContrast) Color.Black else Color(0xFFFDBA74),
                                    textColor = if (highContrast) Color.Black else Color(0xFF9A3412),
                                    modifier = Modifier.weight(1f)
                                )
                                WeatherMetricCard(
                                    label = "Kelembapan",
                                    value = "${current.relativeHumidity2m}%",
                                    icon = Icons.Default.WaterDrop,
                                    bg = if (highContrast) Color.White else WeatherBlueBg,
                                    border = if (highContrast) Color.Black else WeatherBlueBorder,
                                    textColor = if (highContrast) Color.Black else WeatherBlueText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                WeatherMetricCard(
                                    label = "Peluang Hujan",
                                    value = "${daily.precipitationProbabilityMax.firstOrNull() ?: 0}%",
                                    icon = Icons.Default.Cloud,
                                    bg = if (highContrast) Color.White else Color(0xFFECFEFF),
                                    border = if (highContrast) Color.Black else Color(0xFF0891B2),
                                    textColor = if (highContrast) Color.Black else Color(0xFF155E75),
                                    modifier = Modifier.weight(1f)
                                )
                                WeatherMetricCard(
                                    label = "Angin",
                                    value = "${current.windSpeed10m} km/j",
                                    icon = Icons.Default.Air,
                                    bg = if (highContrast) Color.White else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (highContrast) Color.Black else MaterialTheme.colorScheme.outline,
                                    textColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "Prakiraan 7 Hari Ke Depan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            daily.time.forEachIndexed { idx, dayStr ->
                                val prob = daily.precipitationProbabilityMax.getOrNull(idx) ?: 0
                                val rainMm = daily.precipitationSum.getOrNull(idx) ?: 0.0
                                val tMin = daily.temperature2mMin.getOrNull(idx) ?: 0.0
                                val tMax = daily.temperature2mMax.getOrNull(idx) ?: 0.0
                                val isRainy = prob >= 60 || rainMm >= 5.0
                                val emoji = when {
                                    isRainy -> "🌧"
                                    tMax >= 34.0 -> "☀"
                                    else -> "⛅"
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(emoji, style = MaterialTheme.typography.headlineMedium)
                                            Column {
                                                Text(
                                                    text = DateUtils.formatIndonesianDay(dayStr, idx),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                                Text(
                                                    text = "Hujan: $prob% ($rainMm mm)",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${tMax}° / ${tMin}°C",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    bg: Color,
    border: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        contentColor = textColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, border),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = textColor)
                Text(label, style = MaterialTheme.typography.labelMedium, color = textColor)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
        }
    }
}
