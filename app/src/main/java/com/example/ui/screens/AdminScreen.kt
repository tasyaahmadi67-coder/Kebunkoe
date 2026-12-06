package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.GroupUserEntity
import com.example.data.local.LocationSettingsEntity
import com.example.data.local.PlantEntity
import com.example.domain.PlantStatusCode
import com.example.domain.PlantStatusEvaluator
import com.example.ui.theme.IndigoAdmin
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.OnIndigoContainer
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusAmberDarkText
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenDarkText
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedDarkText

@Composable
fun AdminScreen(
    plants: List<PlantEntity>,
    users: List<GroupUserEntity>,
    settings: LocationSettingsEntity,
    filterMemberId: String,
    highContrast: Boolean,
    onSelectMemberFilter: (String) -> Unit,
    onExportCsv: () -> Unit,
    onSaveLocation: (String, Double, Double) -> Unit,
    onSendNote: (PlantEntity) -> Unit,
    onEditPlant: (PlantEntity) -> Unit,
    onDeletePlant: (PlantEntity) -> Unit
) {
    val evaluated = plants.map { it to PlantStatusEvaluator.evaluate(it) }
    val redCount = evaluated.count { it.second.code == PlantStatusCode.RED }
    val yellowCount = evaluated.count { it.second.code == PlantStatusCode.YELLOW }
    val greenCount = evaluated.count { it.second.code == PlantStatusCode.GREEN }

    var locName by remember { mutableStateOf(settings.locationName) }
    var latInput by remember { mutableStateOf(settings.lat.toString()) }
    var lonInput by remember { mutableStateOf(settings.lon.toString()) }
    var memberDropdownOpen by remember { mutableStateOf(false) }

    LaunchedEffect(settings) {
        locName = settings.locationName
        latInput = settings.lat.toString()
        lonInput = settings.lon.toString()
    }

    val members = users.filter { it.role == "member" }
    val selectedMemberName = if (filterMemberId == "ALL") {
        "Semua Anggota Kelompok"
    } else {
        members.find { it.id == filterMemberId }?.name ?: "Semua Anggota Kelompok"
    }
    val displayed = evaluated.filter { (p, _) ->
        filterMemberId == "ALL" || p.ownerId == filterMemberId
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Group Stats Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = "Total Tanaman",
                    value = plants.size.toString(),
                    bg = MaterialTheme.colorScheme.surface,
                    border = MaterialTheme.colorScheme.outline,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "❗ Terlambat / Berat",
                    value = redCount.toString(),
                    bg = if (highContrast) Color.White else StatusRedBg,
                    border = if (highContrast) Color.Black else StatusRed,
                    textColor = if (highContrast) Color.Black else StatusRedDarkText,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = "⚠ Jadwal Dekat",
                    value = yellowCount.toString(),
                    bg = if (highContrast) Color.White else StatusAmberBg,
                    border = if (highContrast) Color.Black else StatusAmber,
                    textColor = if (highContrast) Color.Black else StatusAmberDarkText,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "✔ Terawat Baik",
                    value = greenCount.toString(),
                    bg = if (highContrast) Color.White else StatusGreenBg,
                    border = if (highContrast) Color.Black else StatusGreen,
                    textColor = if (highContrast) Color.Black else StatusGreenDarkText,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Export CSV & Weather Location Settings
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Kontrol Pendamping Jarak Jauh",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Pantau seluruh anggota, kirim instruksi, & unduh laporan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onExportCsv,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (highContrast) Color.Black else IndigoAdmin,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("export_csv_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Unduh Laporan CSV", fontWeight = FontWeight.ExtraBold)
                }

                // Location Coordinates Form
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Lokasi Cuaca Lahan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        OutlinedTextField(
                            value = locName,
                            onValueChange = { locName = it },
                            label = { Text("Nama Lokasi Lahan") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = latInput,
                                onValueChange = { latInput = it },
                                label = { Text("Latitude") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = lonInput,
                                onValueChange = { lonInput = it },
                                label = { Text("Longitude") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = {
                                val lat = latInput.toDoubleOrNull() ?: settings.lat
                                val lon = lonInput.toDoubleOrNull() ?: settings.lon
                                if (locName.isNotBlank()) {
                                    onSaveLocation(locName, lat, lon)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (highContrast) Color.Black else Color(0xFF1E293B),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_location_button")
                        ) {
                            Text("Simpan Lokasi", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Member Compliance List
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Daftar Tanaman & Kepatuhan Anggota",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                Box {
                    OutlinedButton(
                        onClick = { memberDropdownOpen = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(selectedMemberName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Anggota")
                    }
                    DropdownMenu(
                        expanded = memberDropdownOpen,
                        onDismissRequest = { memberDropdownOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Semua Anggota Kelompok", fontWeight = FontWeight.Bold) },
                            onClick = {
                                onSelectMemberFilter("ALL")
                                memberDropdownOpen = false
                            }
                        )
                        members.forEach { member ->
                            DropdownMenuItem(
                                text = { Text(member.name, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    onSelectMemberFilter(member.id)
                                    memberDropdownOpen = false
                                }
                            )
                        }
                    }
                }

                displayed.forEach { (plant, status) ->
                    val badgeBg = when {
                        highContrast && status.code == PlantStatusCode.RED -> Color.Black
                        highContrast -> Color.White
                        status.code == PlantStatusCode.RED -> StatusRed
                        status.code == PlantStatusCode.YELLOW -> StatusAmber
                        else -> StatusGreen
                    }
                    val badgeText = when {
                        highContrast && status.code == PlantStatusCode.RED -> Color.White
                        highContrast -> Color.Black
                        status.code == PlantStatusCode.YELLOW -> Color(0xFF0F172A)
                        else -> Color.White
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = badgeBg,
                                contentColor = badgeText,
                                shape = RoundedCornerShape(8.dp),
                                border = if (highContrast) BorderStroke(1.dp, Color.Black) else null
                            ) {
                                Text(
                                    text = "${status.iconEmoji} ${status.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = "${plant.name} (${plant.ownerName})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Text(
                                text = "Terakhir siram: ${plant.lastWatered} (tiap ${plant.waterInterval} hr) • Pupuk: ${plant.lastFertilized}",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (plant.adminNote.isNotBlank()) {
                                Text(
                                    text = "📌 Pesan Anda: \"${plant.adminNote}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (highContrast) Color.Black else IndigoAdmin
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { onSendNote(plant) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, if (highContrast) Color.Black else IndigoAdmin),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (highContrast) Color.White else IndigoContainer,
                                        contentColor = if (highContrast) Color.Black else OnIndigoContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("admin_note_button_${plant.id}")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Pesan", fontWeight = FontWeight.ExtraBold)
                                }

                                OutlinedButton(
                                    onClick = { onEditPlant(plant) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Jadwal", fontWeight = FontWeight.ExtraBold)
                                }

                                OutlinedButton(
                                    onClick = { onDeletePlant(plant) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, if (highContrast) Color.Black else StatusRed),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (highContrast) Color.White else StatusRedBg,
                                        contentColor = if (highContrast) Color.Black else StatusRedDarkText
                                    ),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("delete_plant_button_${plant.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus Tanaman")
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
private fun StatCard(
    label: String,
    value: String,
    bg: Color,
    border: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        contentColor = textColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, border),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = textColor)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
        }
    }
}
