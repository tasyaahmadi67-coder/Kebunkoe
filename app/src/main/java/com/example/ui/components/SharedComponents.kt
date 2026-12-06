package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AccessibilityState
import com.example.data.local.GroupUserEntity
import com.example.data.local.PlantEntity
import com.example.domain.EvaluatedPlantStatus
import com.example.domain.WeatherAdvice
import com.example.domain.WeatherAdviceType
import com.example.ui.UndoBannerState
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IndigoAdmin
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusAmberDarkText
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenDarkText
import com.example.ui.theme.StatusRed
import com.example.ui.theme.WeatherBlueBg
import com.example.ui.theme.WeatherBlueBorder
import com.example.ui.theme.WeatherBlueText
import java.io.File

@Composable
fun AccessibilityTopBar(
    accessibility: AccessibilityState,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onToggleContrast: () -> Unit,
    onToggleReduceMotion: () -> Unit
) {
    val barBg = if (accessibility.highContrast) Color.Black else Color(0xFF0F172A)
    val borderColor = if (accessibility.highContrast) Color.White else Color(0xFF334155)

    Surface(
        color = barBg,
        contentColor = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .background(barBg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("🤟", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Ramah Tuli",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDecreaseFont,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, borderColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("decrease_font_button")
                ) {
                    Text("A-", fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = onIncreaseFont,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, borderColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("increase_font_button")
                ) {
                    Text("A+", fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = onToggleContrast,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (accessibility.highContrast) Color(0xFFFACC15) else borderColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (accessibility.highContrast) Color(0xFFFACC15) else Color(0xFF1E293B),
                        contentColor = if (accessibility.highContrast) Color.Black else Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("toggle_contrast_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Mode Kontras Tinggi",
                        modifier = Modifier.size(18.dp)
                    )
                }

                OutlinedButton(
                    onClick = onToggleReduceMotion,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (accessibility.reduceMotion) Color(0xFF34D399) else borderColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (accessibility.reduceMotion) Color(0xFF10B981) else Color(0xFF1E293B),
                        contentColor = if (accessibility.reduceMotion) Color.Black else Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("toggle_motion_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = if (accessibility.reduceMotion) "Animasi Mati" else "Mode Tenang",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileHeader(
    user: GroupUserEntity,
    locationName: String,
    highContrast: Boolean,
    onSwitchAccount: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (highContrast) Color.White else EmeraldContainer)
                        .border(
                            2.dp,
                            if (highContrast) Color.Black else EmeraldPrimary,
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Text(user.avatar, style = MaterialTheme.typography.headlineSmall)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Surface(
                            color = if (highContrast) Color.Black else if (user.role == "admin") IndigoAdmin else EmeraldPrimary,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (user.role == "admin") "🛡 PENDAMPING" else "🌿 ANGGOTA",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = locationName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onSwitchAccount,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("switch_account_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Ganti Akun",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Akun", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UrgentTasksBanner(
    urgentTasks: List<Pair<PlantEntity, EvaluatedPlantStatus>>,
    highContrast: Boolean,
    reduceMotion: Boolean
) {
    if (urgentTasks.isEmpty()) return

    val bounceOffset = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "urgentBounce")
        val offset by transition.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(550),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bounce"
        )
        offset.dp
    } else {
        0.dp
    }

    val containerBg = if (highContrast) Color.Black else StatusRed
    val borderColor = if (highContrast) Color.Black else Color(0xFF7F1D1D)

    Surface(
        color = containerBg,
        contentColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(3.dp, borderColor),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("urgent_tasks_banner")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "❗",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.offset(y = bounceOffset)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Perlu Dirawat Hari Ini (${urgentTasks.size} Tanaman)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    urgentTasks.forEach { (plant, status) ->
                        Surface(
                            color = Color.White,
                            contentColor = Color.Black,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(2.dp, Color(0xFF0F172A))
                        ) {
                            Text(
                                text = "${status.iconEmoji} ${plant.name}: ${status.label}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherAdviceBanner(
    advice: WeatherAdvice,
    highContrast: Boolean,
    onOpenWeather: () -> Unit
) {
    val (bgColor, borderColor, textColor) = when {
        highContrast -> Triple(Color.White, Color.Black, Color.Black)
        advice.type == WeatherAdviceType.RAIN -> Triple(WeatherBlueBg, WeatherBlueBorder, WeatherBlueText)
        advice.type == WeatherAdviceType.HUMID -> Triple(StatusAmberBg, StatusAmber, StatusAmberDarkText)
        advice.type == WeatherAdviceType.HOT -> Triple(Color(0xFFFFEDD5), Color(0xFFC2410C), Color(0xFF7C2D12))
        else -> Triple(StatusGreenBg, EmeraldPrimary, StatusGreenDarkText)
    }

    Surface(
        color = bgColor,
        contentColor = textColor,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(3.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weather_advice_banner")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(advice.iconEmoji, style = MaterialTheme.typography.displaySmall)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = advice.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor
                    )
                    Text(
                        text = advice.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                }
            }
            OutlinedButton(
                onClick = onOpenWeather,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, borderColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (highContrast) Color.Black else Color.White,
                    contentColor = if (highContrast) Color.White else textColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_weather_tab_button")
            ) {
                Text("Lihat Cuaca 7 Hari", fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun UndoFeedbackBanner(
    banner: UndoBannerState?,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = banner != null,
        modifier = modifier
    ) {
        if (banner != null) {
            Surface(
                color = Color(0xFF064E3B),
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(3.dp, Color(0xFF34D399)),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("undo_feedback_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF6EE7B7),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = banner.message,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    if (banner.canUndo) {
                        Button(
                            onClick = onUndo,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFBBF24),
                                contentColor = Color(0xFF0F172A)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("undo_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Batalkan", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlantIllustrationImage(
    photoPath: String,
    commodity: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val hasLocalFile = photoPath.isNotBlank() && File(photoPath).exists()
    if (hasLocalFile) {
        AsyncImage(
            model = File(photoPath),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val drawableRes = when (commodity) {
            "Cabai" -> R.drawable.img_plant_cabai_1796485944791
            "Tomat" -> R.drawable.img_plant_tomat_1796485944426
            else -> R.drawable.img_plant_sayur_1796485945357
        }
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
