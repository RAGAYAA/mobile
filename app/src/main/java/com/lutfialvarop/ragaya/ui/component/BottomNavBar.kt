package com.lutfialvarop.ragaya.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview
@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    currentRoute: String = "Explore",
    onNavigate: (String) -> Unit = {}
) {

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 16.dp,   // Elevasi yang memunculkan bayangan ke atas (Ambient Shadow)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp // Wajib 0 agar tidak bertabrakan dengan figmaShadow
        ) {
            val colors = NavigationBarItemDefaults.colors(
                // Warna ikon dan teks saat menu dipilih (mengikuti warna teks utama aplikasi)
                selectedIconColor = MaterialTheme.colorScheme.onBackground,
                selectedTextColor = MaterialTheme.colorScheme.onBackground,

                // 3. Buat warna bulatan indikator (kapsul) menjadi transparan (misal: 15% / 0.15f)
                indicatorColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f),

                // Warna saat menu tidak dipilih (abu-abu/redup)
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )

            NavigationBarItem(
                icon = { Icon(Icons.Outlined.Explore, contentDescription = "Explore") },
                label = { Text("Explore") },
                selected = currentRoute == "Explore",
                onClick = { onNavigate("Explore") },
                colors = colors
            )
            NavigationBarItem(
                icon = {
                    Icon(
                        Icons.Outlined.AutoAwesome,
                        contentDescription = "Stylist"
                    )
                }, // Pakai Sparkle
                label = { Text("Stylist") },
                selected = currentRoute == "Stylist",
                onClick = { onNavigate("Stylist") },
                colors = colors
            )
            NavigationBarItem(
                icon = { Icon(Icons.Outlined.Checkroom, contentDescription = "Wardrobe") },
                label = { Text("Wardrobe") },
                selected = currentRoute == "Wardrobe",
                onClick = { onNavigate("Wardrobe") },
                colors = colors
            )
        }
    }
}