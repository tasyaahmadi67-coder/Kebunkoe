package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GroupUserEntity
import com.example.data.local.PlantEntity
import com.example.domain.EvaluatedPlantStatus
import com.example.domain.PlantStatusCode
import com.example.domain.PlantStatusEvaluator
import com.example.domain.WeatherAdvice
import com.example.domain.WeatherAdviceType
import com.example.ui.StatusFilter
import com.example.ui.components.PlantIllustrationImage
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IndigoAdmin
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.OnIndigoContainer
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusAmberDarkText
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.WeatherBlueBg
import com.example.ui.theme.WeatherBlueBorder
import com.example.ui.theme.WeatherBlueText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlantsScreen(
    allPlants: List<PlantEntity>,
    currentUser: GroupUserEntity,
    filterStatus: StatusFilter,
    weatherAdvice: WeatherAdvice?,
    highContrast: Boolean,
    onSelectFilter: (StatusFilter) -> Unit,
    onAddPlant: () -> Unit,
    onEditPlant: (PlantEntity) -> Unit,
    onWaterPlant: (PlantEntity, String?) -> Unit,
    onDelayWater: (PlantEntity) -> Unit,
    onFertilizePlant: (PlantEntity) -> Unit,
    onCheckHealth: (PlantEntity) -> Unit,
    onViewHistory: (PlantEntity) -> Unit
) {
    val evaluatedList = allPlants.map { it to PlantStatusEvaluator.evaluate(it) }
    val filtered = evaluatedList.filter { (_, st) ->
        when (filterStatus) {
            StatusFilter.ALL -> true
            StatusFilter.RED -> st.code == PlantStatusCode.RED
            StatusFilter.YELLOW -> st.code == PlantStatusCode.YELLOW
            StatusFilter.GREEN -> st.code == PlantStatusCode.GREEN
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Filter Chips + Add Button
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatusFilter.entries.forEach { f ->
                val isSelected = filterStatus == f
                val label = if (f == StatusFilter.ALL) "Semua (${allPlants.size})" else f.label
                OutlinedButton(
                    onClick = { onSelectFilter(f) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        2.dp,
                        if (isSelected) {
                            if (highContrast) Color.Black else EmeraldPrimary
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) {
                            if (highContrast) Color.Black else EmeraldPrimary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("filter_${f.name.lowercase()}")
                ) {
                    Text(label, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Button(
            onClick = onAddPlant,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (highContrast) Color.Black else EmeraldPrimary,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("add_plant_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Tambah Tanaman", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }

        if (filtered.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text("🌱", style = MaterialTheme.typography.displaySmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Belum ada tanaman pada filter ini",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 680.dp) 2 else 1
                if (columns == 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        filtered.forEach { (plant, status) ->
                            PlantCard(
                                plant = plant,
                                status = status,
                                currentUser = currentUser,
                                weatherAdvice = weatherAdvice,
                                highContrast = highContrast,
                                onEdit = { onEditPlant(plant) },
                                onWater = { decision -> onWaterPlant(plant, decision) },
                                onDelayWater = { onDelayWater(plant) },
                                onFertilize = { onFertilizePlant(plant) },
                                onCheckHealth = { onCheckHealth(plant) },
                                onViewHistory = { onViewHistory(plant) }
                            )
                        }
                    }
                } else {
                    val rows = filtered.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        rows.forEach { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                pair.forEach { (plant, status) ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        PlantCard(
                                            plant = plant,
                                            status = status,
                                            currentUser = currentUser,
                                            weatherAdvice = weatherAdvice,
                                            highContrast = highContrast,
                                            onEdit = { onEditPlant(plant) },
                                            onWater = { decision -> onWaterPlant(plant, decision) },
                                            onDelayWater = { onDelayWater(plant) },
                                            onFertilize = { onFertilizePlant(plant) },
                                            onCheckHealth = { onCheckHealth(plant) },
                                            onViewHistory = { onViewHistory(plant) }
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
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
private fun PlantCard(
    plant: PlantEntity,
    status: EvaluatedPlantStatus,
    currentUser: GroupUserEntity,
    weatherAdvice: WeatherAdvice?,
    highContrast: Boolean,
    onEdit: () -> Unit,
    onWater: (String?) -> Unit,
    onDelayWater: () -> Unit,
    onFertilize: () -> Unit,
    onCheckHealth: () -> Unit,
    onViewHistory: () -> Unit
) {
    val canEdit = plant.ownerId == currentUser.id || currentUser.role == "admin"
    val hasHealthIssue = plant.healthStatus != "Sembuh" && (
        plant.pestLevel != "Tidak ada" ||
            plant.weedLevel != "Tidak ada" ||
            plant.diseaseLevel != "Tidak ada"
        )

    val cardBg = when {
        highContrast -> Color.White
        status.code == PlantStatusCode.RED -> StatusRedBg
        status.code == PlantStatusCode.YELLOW -> StatusAmberBg
        else -> Color.White
    }

    val borderColor = when {
        highContrast -> Color.Black
        status.code == PlantStatusCode.RED -> StatusRed
        status.code == PlantStatusCode.YELLOW -> StatusAmber
        else -> StatusGreen
    }

    val badgeBg = when {
        highContrast && status.code == PlantStatusCode.RED -> Color.Black
        highContrast -> Color.White
        status.code == PlantStatusCode.RED -> StatusRed
        status.code == PlantStatusCode.YELLOW -> StatusAmber
        else -> StatusGreen
    }

    val badgeContentColor = when {
        highContrast && status.code == PlantStatusCode.RED -> Color.White
        highContrast -> Color.Black
        status.code == PlantStatusCode.YELLOW -> Color(0xFF0F172A)
        else -> Color.White
    }

    val borderStrokeWidth = when (status.code) {
        PlantStatusCode.RED -> 5.dp
        PlantStatusCode.YELLOW -> 4.dp
        PlantStatusCode.GREEN -> 3.dp
    }

    val borderModifier = if (status.code == PlantStatusCode.YELLOW) {
        Modifier.drawWithContent {
            drawContent()
            val strokePx = borderStrokeWidth.toPx()
            val radiusPx = 24.dp.toPx()
            drawRoundRect(
                color = borderColor,
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(
                    width = strokePx,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), 0f)
                )
            )
        }
    } else {
        Modifier.border(borderStrokeWidth, borderColor, RoundedCornerShape(24.dp))
    }

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .then(borderModifier)
            .testTag("plant_card_${plant.id}")
    ) {
        Column {
            // Dual-coded Status Header
            Surface(
                color = badgeBg,
                contentColor = badgeContentColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(status.iconEmoji, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = status.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeContentColor
                        )
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.16f),
                        contentColor = badgeContentColor,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = plant.commodity.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Plant Photo + Metadata
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlantIllustrationImage(
                        photoPath = plant.photoUri,
                        commodity = plant.commodity,
                        contentDescription = "Foto ${plant.name}",
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = plant.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = plant.ownerName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = if (highContrast) Color.White else WeatherBlueBg,
                                contentColor = if (highContrast) Color.Black else WeatherBlueText,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (highContrast) Color.Black else WeatherBlueBorder)
                            ) {
                                Text(
                                    text = "💧 Tiap ${plant.waterInterval} hr",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = if (highContrast) Color.White else Color(0xFFF3E8FF),
                                contentColor = if (highContrast) Color.Black else Color(0xFF581C87),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (highContrast) Color.Black else Color(0xFF9333EA))
                            ) {
                                Text(
                                    text = "🌱 Pupuk ${plant.fertilizeInterval} hr",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Admin Instruction Note
                if (plant.adminNote.isNotBlank()) {
                    Surface(
                        color = if (highContrast) Color.White else IndigoContainer,
                        contentColor = if (highContrast) Color.Black else OnIndigoContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, if (highContrast) Color.Black else IndigoAdmin),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("📌", style = MaterialTheme.typography.titleMedium)
                            Column {
                                Text(
                                    text = "PESAN PENDAMPING:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = plant.adminNote,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Active Health Issue Indicator
                if (hasHealthIssue) {
                    val details = listOfNotNull(
                        if (plant.pestLevel != "Tidak ada") "Hama: ${plant.pestLevel}" else null,
                        if (plant.weedLevel != "Tidak ada") "Gulma: ${plant.weedLevel}" else null,
                        if (plant.diseaseLevel != "Tidak ada") "Penyakit: ${plant.diseaseLevel}" else null
                    ).joinToString(", ")

                    Surface(
                        color = if (highContrast) Color.White else StatusAmberBg,
                        contentColor = if (highContrast) Color.Black else StatusAmberDarkText,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, if (highContrast) Color.Black else StatusAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🔍 Kondisi: ${plant.healthStatus} ($details)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (plant.healthPhotoUri.isNotBlank()) {
                                Button(
                                    onClick = onViewHistory,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (highContrast) Color.Black else Color(0xFF92400E),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Foto", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // Rainy Day Decision Prompt
                if (weatherAdvice?.type == WeatherAdviceType.RAIN && status.waterDiff <= 0) {
                    Surface(
                        color = if (highContrast) Color.White else WeatherBlueBg,
                        contentColor = if (highContrast) Color.Black else WeatherBlueText,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, if (highContrast) Color.Black else WeatherBlueBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🌧 Hujan hari ini. Pilih tindakan:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onDelayWater,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (highContrast) Color.Black else WeatherBlueBorder,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("delay_water_${plant.id}")
                                ) {
                                    Text("⏸ Tunda Siram", fontWeight = FontWeight.ExtraBold)
                                }
                                OutlinedButton(
                                    onClick = { onWater("TETAP_SIRAM") },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, if (highContrast) Color.Black else WeatherBlueBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White,
                                        contentColor = if (highContrast) Color.Black else WeatherBlueText
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("force_water_${plant.id}")
                                ) {
                                    Text("💧 Tetap Siram", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }

                // Primary Care Actions (Min height 52dp >= 48dp)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onWater(null) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (highContrast) Color.Black else EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("water_button_${plant.id}")
                    ) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Disiram", fontWeight = FontWeight.ExtraBold)
                    }

                    Button(
                        onClick = onFertilize,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (highContrast) Color.Black else TealSecondary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("fertilize_button_${plant.id}")
                    ) {
                        Icon(Icons.Default.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Dipupuk", fontWeight = FontWeight.ExtraBold)
                    }
                }

                // Secondary Actions: Health Check, History, Edit
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onCheckHealth,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, if (highContrast) Color.Black else StatusAmber),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (highContrast) Color.White else StatusAmberBg,
                            contentColor = if (highContrast) Color.Black else StatusAmberDarkText
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(50.dp)
                            .testTag("health_check_button_${plant.id}")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cek Hama", fontWeight = FontWeight.ExtraBold)
                    }

                    OutlinedButton(
                        onClick = onViewHistory,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(50.dp)
                            .testTag("history_button_${plant.id}")
                    ) {
                        Text("Riwayat", fontWeight = FontWeight.ExtraBold)
                    }

                    if (canEdit) {
                        OutlinedButton(
                            onClick = onEdit,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("edit_plant_button_${plant.id}")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Tanaman")
                        }
                    }
                }
            }
        }
    }
}
