package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GroupUserEntity
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IndigoAdmin
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.OnIndigoContainer
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedDarkText

@Composable
fun LoginScreen(
    users: List<GroupUserEntity>,
    highContrast: Boolean,
    authError: String?,
    onDemoLogin: (GroupUserEntity) -> Unit,
    onPinLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf("demo") } // "demo" | "login" | "register"
    var nameInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf("member") }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(
                width = if (highContrast) 3.dp else 1.5.dp,
                color = if (highContrast) Color.Black else MaterialTheme.colorScheme.outline
            ),
            shadowElevation = 6.dp,
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kebun_foreground_1796485944583),
                    contentDescription = "Logo Kebun Bersama",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(2.dp, EmeraldPrimary, RoundedCornerShape(22.dp))
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Kebun Bersama",
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Pantau tanaman & cuaca bersama kelompok",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(Modifier.height(20.dp))

                // Mode Switcher
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { mode = "demo"; onClearError() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mode == "demo") MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (mode == "demo") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            elevation = null,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tab_demo_accounts")
                        ) {
                            Text("⚡ Akun Demo", fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = { mode = "login"; onClearError() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mode != "demo") MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (mode != "demo") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            elevation = null,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tab_pin_login")
                        ) {
                            Text("🔑 Masuk PIN", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (mode == "demo") {
                    Text(
                        text = "Pilih akun untuk langsung coba:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        users.take(3).forEach { user ->
                            val isAdmin = user.role == "admin"
                            val cardBg = when {
                                highContrast -> Color.White
                                isAdmin -> IndigoContainer
                                else -> EmeraldContainer
                            }
                            val borderColor = when {
                                highContrast -> Color.Black
                                isAdmin -> IndigoAdmin
                                else -> EmeraldPrimary
                            }
                            val contentColor = when {
                                highContrast -> Color.Black
                                isAdmin -> OnIndigoContainer
                                else -> MaterialTheme.colorScheme.onPrimaryContainer
                            }

                            Surface(
                                onClick = { onDemoLogin(user) },
                                color = cardBg,
                                contentColor = contentColor,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(if (highContrast) 3.dp else 2.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("demo_user_${user.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(user.avatar, style = MaterialTheme.typography.headlineMedium)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = user.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = if (isAdmin) "🛡 Tim Pendamping (Kontrol Penuh)" else "🌿 Anggota Kelompok (Teman Tuli)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Masuk sebagai ${user.name}"
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (authError != null) {
                        Surface(
                            color = if (highContrast) Color.Black else StatusRedBg,
                            contentColor = if (highContrast) Color.White else StatusRedDarkText,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, if (highContrast) Color.Black else StatusRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Text(
                                text = "❗ $authError",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it; onClearError() },
                        label = { Text("Nama Panggilan", fontWeight = FontWeight.Bold) },
                        placeholder = { Text("Contoh: Siti") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_name_input")
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) pinInput = it; onClearError() },
                        label = { Text("PIN (4 Angka)", fontWeight = FontWeight.Bold) },
                        placeholder = { Text("Contoh: 1111") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_pin_input")
                    )

                    if (mode == "register") {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Peran Anda",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { regRole = "member" },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (regRole == "member") EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (regRole == "member") MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(2.dp, if (regRole == "member") EmeraldPrimary else MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Text("🌿 Anggota", fontWeight = FontWeight.ExtraBold)
                            }

                            Button(
                                onClick = { regRole = "admin" },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (regRole == "admin") IndigoContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (regRole == "admin") OnIndigoContainer else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(2.dp, if (regRole == "admin") IndigoAdmin else MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Text("🛡 Pendamping", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (mode == "register") {
                                onRegister(nameInput, pinInput, regRole)
                            } else {
                                onPinLogin(nameInput, pinInput)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("submit_pin_button")
                    ) {
                        Text(
                            text = if (mode == "register") "✔ Daftar & Masuk" else "✔ Masuk Sekarang",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    TextButton(
                        onClick = {
                            mode = if (mode == "register") "login" else "register"
                            onClearError()
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = if (mode == "register") "Sudah punya akun? Masuk di sini" else "Belum punya akun? Daftar baru",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
