package com.example.ui.modals

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.local.ActivityLogEntity
import com.example.data.local.GroupUserEntity
import com.example.data.local.PlantEntity
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IndigoAdmin
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusAmberDarkText
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenDarkText
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedDarkText
import java.io.File

@Composable
fun PlantFormDialog(
    plant: PlantEntity?,
    currentUser: GroupUserEntity,
    users: List<GroupUserEntity>,
    highContrast: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, commodity: String, ownerId: String, waterInterval: Int, fertInterval: Int, photoUri: Uri?) -> Unit
) {
    var name by remember { mutableStateOf(plant?.name ?: "") }
    var commodity by remember { mutableStateOf(plant?.commodity ?: "Cabai") }
    var ownerId by remember { mutableStateOf(plant?.ownerId ?: currentUser.id) }
    var waterText by remember { mutableStateOf((plant?.waterInterval ?: 2).toString()) }
    var fertText by remember { mutableStateOf((plant?.fertilizeInterval ?: 14).toString()) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    var commodityMenuOpen by remember { mutableStateOf(false) }
    var ownerMenuOpen by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedUri = uri
    }

    val commodities = listOf(
        "Cabai" to "🌶 Cabai",
        "Tomat" to "🍅 Tomat",
        "Sayur Daun" to "🥬 Sayur Daun",
        "Terong" to "🍆 Terong",
        "Lainnya" to "🌿 Lainnya"
    )
    val selectedOwner = users.find { it.id == ownerId } ?: currentUser

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(3.dp, if (highContrast) Color.Black else EmeraldPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (plant != null) "✏ Ubah Data Tanaman" else "🌱 Tambah Tanaman",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Tanaman & Lokasi", fontWeight = FontWeight.Bold) },
                    placeholder = { Text("Contoh: Cabai Rawit Bedengan 1") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plant_name_input")
                )

                // Commodity Picker
                Box {
                    OutlinedButton(
                        onClick = { commodityMenuOpen = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        val label = commodities.find { it.first == commodity }?.second ?: commodity
                        Text("Jenis: $label", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Jenis")
                    }
                    DropdownMenu(
                        expanded = commodityMenuOpen,
                        onDismissRequest = { commodityMenuOpen = false }
                    ) {
                        commodities.forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(label, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    commodity = key
                                    commodityMenuOpen = false
                                }
                            )
                        }
                    }
                }

                // Owner Picker
                Box {
                    OutlinedButton(
                        onClick = { if (currentUser.role == "admin") ownerMenuOpen = true },
                        enabled = currentUser.role == "admin",
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Penanggung Jawab: ${selectedOwner.name}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (currentUser.role == "admin") {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Penanggung Jawab")
                        }
                    }
                    DropdownMenu(
                        expanded = ownerMenuOpen,
                        onDismissRequest = { ownerMenuOpen = false }
                    ) {
                        users.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u.name, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    ownerId = u.id
                                    ownerMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = waterText,
                        onValueChange = { waterText = it.filter(Char::isDigit) },
                        label = { Text("💧 Siram (Hari)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fertText,
                        onValueChange = { fertText = it.filter(Char::isDigit) },
                        label = { Text("🌱 Pupuk (Hari)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, if (highContrast) Color.Black else EmeraldPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (highContrast) Color.White else EmeraldContainer,
                        contentColor = if (highContrast) Color.Black else MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (pickedUri != null || !plant?.photoUri.isNullOrBlank()) "Ganti Foto Tanaman" else "Pilih Foto dari Galeri",
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (pickedUri != null) {
                    AsyncImage(
                        model = pickedUri,
                        contentDescription = "Pratinjau Foto Tanaman",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(
                                name,
                                commodity,
                                ownerId,
                                waterText.toIntOrNull() ?: 2,
                                fertText.toIntOrNull() ?: 14,
                                pickedUri
                            )
                        }
                    },
                    enabled = name.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_plant_button")
                ) {
                    Text("✔ Simpan Tanaman", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun HealthCheckDialog(
    plant: PlantEntity,
    highContrast: Boolean,
    onDismiss: () -> Unit,
    onSave: (pest: String, weed: String, disease: String, status: String, photoUri: Uri?) -> Unit
) {
    var pest by remember { mutableStateOf(plant.pestLevel) }
    var weed by remember { mutableStateOf(plant.weedLevel) }
    var disease by remember { mutableStateOf(plant.diseaseLevel) }
    var status by remember { mutableStateOf(if (plant.healthStatus == "Sembuh") "Aktif" else plant.healthStatus) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedUri = uri
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(3.dp, if (highContrast) Color.Black else StatusAmber),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 660.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔍 Cek: ${plant.name}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                SeveritySelector(
                    title = "🐛 Hama (Ulat, Kutu, Serangga)",
                    selected = pest,
                    highContrast = highContrast,
                    onSelect = { pest = it }
                )
                SeveritySelector(
                    title = "🌿 Gulma (Rumput Liar)",
                    selected = weed,
                    highContrast = highContrast,
                    onSelect = { weed = it }
                )
                SeveritySelector(
                    title = "🦠 Penyakit (Daun Kuning / Jamur)",
                    selected = disease,
                    highContrast = highContrast,
                    onSelect = { disease = it }
                )

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, if (highContrast) Color.Black else StatusAmber),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (highContrast) Color.White else StatusAmberBg,
                        contentColor = if (highContrast) Color.Black else StatusAmberDarkText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (pickedUri != null || plant.healthPhotoUri.isNotBlank()) "Ganti Foto Gejala" else "Pilih Foto Daun / Gejala",
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (pickedUri != null) {
                    AsyncImage(
                        model = pickedUri,
                        contentDescription = "Foto Gejala Baru",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else if (plant.healthPhotoUri.isNotBlank() && File(plant.healthPhotoUri).exists()) {
                    AsyncImage(
                        model = File(plant.healthPhotoUri),
                        contentDescription = "Foto Gejala Tersimpan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Text("Status Penanganan:", fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Aktif", "Ditangani", "Sembuh").forEach { st ->
                        val active = status == st
                        OutlinedButton(
                            onClick = { status = st },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(2.dp, if (active) Color.Black else MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) Color(0xFF0F172A) else MaterialTheme.colorScheme.surface,
                                contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(st, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Button(
                    onClick = { onSave(pest, weed, disease, status, pickedUri) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_health_button")
                ) {
                    Text("✔ Simpan Laporan Kesehatan", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun SeveritySelector(
    title: String,
    selected: String,
    highContrast: Boolean,
    onSelect: (String) -> Unit
) {
    val options = listOf(
        Triple("Tidak ada", "✔", Triple(StatusGreenBg, StatusGreen, StatusGreenDarkText)),
        Triple("Ringan", "⚠", Triple(StatusAmberBg, StatusAmber, StatusAmberDarkText)),
        Triple("Sedang", "🔶", Triple(Color(0xFFFFEDD5), Color(0xFFEA580C), Color(0xFF7C2D12))),
        Triple("Berat", "❗", Triple(StatusRedBg, StatusRed, StatusRedDarkText))
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { (id, emoji, palette) ->
                    val isSelected = selected == id
                    val (bg, border, text) = palette
                    OutlinedButton(
                        onClick = { onSelect(id) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSelected) 3.dp else 1.5.dp,
                            color = if (isSelected) {
                                if (highContrast) Color.Black else border
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) {
                                if (highContrast) Color.Black else bg
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            contentColor = if (isSelected) {
                                if (highContrast) Color.White else text
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(emoji, style = MaterialTheme.typography.bodyMedium)
                            Text(id, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminNoteDialog(
    plant: PlantEntity,
    highContrast: Boolean,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    var note by remember { mutableStateOf(plant.adminNote) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(3.dp, if (highContrast) Color.Black else IndigoAdmin),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "📌 Kirim Instruksi Visual",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Untuk: ${plant.name} (${plant.ownerName})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Pesan Instruksi") },
                    placeholder = { Text("Contoh: Besok pagi semprot pestisida nabati ya") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_note_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Batal", fontWeight = FontWeight.ExtraBold)
                    }
                    Button(
                        onClick = { onSend(note) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (highContrast) Color.Black else IndigoAdmin,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("send_admin_note_button")
                    ) {
                        Text("✔ Kirim", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun PlantDetailDialog(
    plant: PlantEntity,
    logs: List<ActivityLogEntity>,
    onDismiss: () -> Unit
) {
    val plantLogs = logs.filter { it.plantId == plant.id }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📋 Riwayat: ${plant.name}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                if (plant.healthPhotoUri.isNotBlank() && File(plant.healthPhotoUri).exists()) {
                    Text("Foto Kondisi / Gejala Terbaru:", fontWeight = FontWeight.ExtraBold)
                    AsyncImage(
                        model = File(plant.healthPhotoUri),
                        contentDescription = "Foto Gejala Tanaman",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    )
                }

                Text("Catatan Aktivitas Kelompok:", fontWeight = FontWeight.ExtraBold)
                if (plantLogs.isEmpty()) {
                    Text(
                        text = "Belum ada riwayat tercatat.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    plantLogs.forEach { log ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = log.action,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = "📅 ${log.date} • Oleh: ${log.userName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
