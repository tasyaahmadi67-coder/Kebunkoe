package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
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
fun GuideScreen(highContrast: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("🤟", style = MaterialTheme.typography.displaySmall)
                Column {
                    Text(
                        text = "Panduan Pakai Aplikasi",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Langkah mudah merawat tanaman bersama",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // BISINDO Video Guide Slot
            Surface(
                color = if (highContrast) Color.White else EmeraldContainer,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()
                        drawRoundRect(
                            color = if (highContrast) Color.Black else EmeraldPrimary,
                            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                            style = Stroke(
                                width = 3.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                            )
                        )
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Surface(
                        color = if (highContrast) Color.Black else EmeraldPrimary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("▶", style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Video Bahasa Isyarat (BISINDO)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tempat video tutorial BISINDO cara menyiram, memupuk, dan foto hama tanaman.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Color & Border Legend
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. Arti Warna & Garis Kartu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                Surface(
                    color = if (highContrast) Color.White else StatusRedBg,
                    contentColor = if (highContrast) Color.Black else StatusRedDarkText,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(5.dp, if (highContrast) Color.Black else StatusRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("❗", style = MaterialTheme.typography.headlineSmall)
                        Column {
                            Text("Merah + Garis Tebal = Terlambat", fontWeight = FontWeight.ExtraBold)
                            Text("Segera siram atau pupuk tanaman hari ini.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Surface(
                    color = if (highContrast) Color.White else StatusAmberBg,
                    contentColor = if (highContrast) Color.Black else StatusAmberDarkText,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            drawContent()
                            drawRoundRect(
                                color = if (highContrast) Color.Black else StatusAmber,
                                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                style = Stroke(
                                    width = 4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                                )
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("⚠", style = MaterialTheme.typography.headlineSmall)
                        Column {
                            Text("Kuning + Garis Putus-putus = Hari Ini / Besok", fontWeight = FontWeight.ExtraBold)
                            Text("Siapkan air atau pupuk untuk jadwal dekat.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Surface(
                    color = if (highContrast) Color.White else StatusGreenBg,
                    contentColor = if (highContrast) Color.Black else StatusGreenDarkText,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(3.dp, if (highContrast) Color.Black else StatusGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("✔", style = MaterialTheme.typography.headlineSmall)
                        Column {
                            Text("Hijau + Garis Biasa = Aman", fontWeight = FontWeight.ExtraBold)
                            Text("Tanaman sudah dirawat. Tunggu jadwal berikutnya.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // 3-Step Visual Guide
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2. Cara Catat Perawatan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                val steps = listOf(
                    Triple("1️⃣ 💧", "Siram Tanaman", "Tekan tombol hijau \"Disiram\" setelah menyiram."),
                    Triple("2️⃣ 🔍", "Cek Hama & Daun", "Tekan \"Cek Hama\" dan unggah foto jika daun sakit."),
                    Triple("3️⃣ ↩", "Salah Tekan?", "Tekan tombol kuning \"Batalkan\" dalam 10 detik.")
                )
                steps.forEach { (emoji, title, desc) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(emoji, style = MaterialTheme.typography.headlineSmall)
                            Column {
                                Text(title, fontWeight = FontWeight.ExtraBold)
                                Text(desc, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
