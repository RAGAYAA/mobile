package com.lutfialvarop.ragaya.ui.setting

import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

import com.lutfialvarop.ragaya.ui.component.DetailTopBar
import com.lutfialvarop.ragaya.ui.component.setting.SettingsMenuItem

@Composable
fun SettingScreen(
    onBackClick: () -> Unit = {}
) {
    BackHandler {
        onBackClick()
    }

    Scaffold(
        topBar = {
            // Menggunakan DetailTopBar yang dapat digunakan ulang
            DetailTopBar(
                title = "Settings",
                onBackClick = onBackClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        SettingsContent(modifier = Modifier.padding(paddingValues))
    }
}

@Composable
fun SettingsContent(modifier: Modifier = Modifier) {
    // 1. Mengambil Konteks dan Versi Aplikasi dari Sistem Android
    val context = LocalContext.current
    val versionName = remember {
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "1.0.0"
        } catch (e: PackageManager.NameNotFoundException) {
            "1.0.0" // Default/Fallback jika gagal membaca
        }
    }

    // 2. State untuk menyimpan status apakah aplikasi ini versi terbaru
    var updateStatus by remember { mutableStateOf("Checking...") }
    var isLatestVersion by remember { mutableStateOf(true) }

    // 3. Simulasi Pengecekan ke Server (Berjalan di Background)
    LaunchedEffect(Unit) {
        // Simulasi loading/delay internet selama 1.5 detik
        delay(1500)

        // MOCKUP LOGIKA SERVER:
        // Ceritanya kita fetch data dari API, lalu API membalas bahwa versi terbaru di server adalah "1.0.0"
        val latestVersionFromServer = "1.0.0"

        // Logika IF-ELSE untuk membandingkan
        if (versionName == latestVersionFromServer) {
            updateStatus = "Latest"
            isLatestVersion = true
        } else {
            updateStatus = "Update Available"
            isLatestVersion = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. Kartu Profil (Profile Card)
        ProfileCard()

        // 2. Daftar Menu Pengaturan
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsMenuItem(
                icon = Icons.Outlined.PersonOutline,
                title = "Accounts & Security",
                onClick = { /* TODO */ }
            )
            SettingsMenuItem(
                icon = Icons.Outlined.NotificationsNone,
                title = "Notifications",
                onClick = { /* TODO */ }
            )
            SettingsMenuItem(
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                title = "Help & Support",
                onClick = { /* TODO */ }
            )
            SettingsMenuItem(
                icon = Icons.Outlined.Info,
                title = "About Us",
                onClick = { /* TODO */ }
            )
            SettingsMenuItem(
                icon = Icons.Outlined.CleaningServices,
                title = "Clear Cache",
                onClick = { /* TODO */ }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // 3. Info Versi Aplikasi (Versioning) Dinamis
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "v$versionName", // Menggunakan variabel versionName dari sistem
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))

            // Badge Status (Warnanya berubah tergantung if-else)
            Surface(
                shape = RoundedCornerShape(50),
                // Jika butuh update, warnanya bisa jadi merah (error). Jika aman, abu-abu (surfaceVariant)
                color = if (isLatestVersion || updateStatus == "Checking...")
                    MaterialTheme.colorScheme.surfaceVariant
                else
                    MaterialTheme.colorScheme.errorContainer,
            ) {
                Text(
                    text = updateStatus, // Teksnya dinamis ("Checking...", "Latest", atau "Update Available")
                    fontSize = 10.sp,
                    color = if (isLatestVersion || updateStatus == "Checking...")
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun ProfileCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface, // Background kartu menyesuaikan tema (terang/gelap)
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar Profil
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Avatar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))

                // Nama dan Email
                Column {
                    Text(
                        text = "Lutfi Alvaro", // Bisa diganti dengan variabel nama
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "lutfialvaro@binus.ac.id", // Bisa diganti dengan variabel email
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Tombol Edit Profil
            IconButton(
                onClick = { /* TODO: Aksi Edit */ },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit Profile",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

