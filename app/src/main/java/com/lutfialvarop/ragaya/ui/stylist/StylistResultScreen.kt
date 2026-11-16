package com.lutfialvarop.ragaya.ui.stylist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lutfialvarop.ragaya.ui.component.DetailTopBar

@Composable
fun StylistResultScreen(
    onBackClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    BackHandler {
        onBackClick()
    }

    // Scaffold tanpa bottom bar
    Scaffold(
        topBar = {
            DetailTopBar(
                title = "Outfit Recommendation",
                onBackClick = onBackClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // 1. Label AI Stylist & Tema Outfit[cite: 3]
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFB54B3E))) // Red Dot[cite: 3]
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI STYLIST", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB54B3E), letterSpacing = 1.sp) //[cite: 3]
                }
                Text("Rock Casual Capsule", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) //[cite: 3]
            }

            // 2. Gambar Model Utama (Tanpa chip Male/Female)[cite: 3]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                // TODO: AsyncImage gambar model di sini

                // Chip Change Photo[cite: 3]
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clickable { /* TODO: Ubah Foto */ }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Black) //[cite: 3]
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Photo", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Black) //[cite: 3]
                    }
                }

                // Tombol Zoom[cite: 3]
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom", tint = Color.Black, modifier = Modifier.size(20.dp)) //[cite: 3]
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Header Garment Breakdown[cite: 3]
            Text(
                text = "GARMENT BREAKDOWN 2 New Purchases • 2 In Wardrobe", //[cite: 3]
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 4. List Pakaian[cite: 3]
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ResultGarmentItem(
                    title = "Boxy Washed Black Denim",
                    subtitle = "Monostudio",
                    price = "Rp380.000",
                    isOwned = false //[cite: 3]
                )
                ResultGarmentItem(
                    title = "Heavyweight Charcoal Tee",
                    subtitle = "Humble Goods",
                    price = "Rp170.000",
                    isOwned = false //[cite: 3]
                )
                ResultGarmentItem(
                    title = "Straight Leg Selvedge Denim",
                    subtitle = "In Wardrobe",
                    price = "Rp0",
                    isOwned = true //[cite: 3]
                )
                ResultGarmentItem(
                    title = "Classic Chelsea Boots",
                    subtitle = "In Wardrobe",
                    price = "Rp0",
                    isOwned = true //[cite: 3]
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. Summary Card[cite: 3]
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total New Purchases (2 Items)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground) //[cite: 3]
                        Text("Rp550.000", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) //[cite: 3]
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Items from Your Closet (2 Items)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) //[cite: 3]
                        Text("Saved Rp0", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4CAF50)) // Hijau[cite: 3]
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6. Tombol Aksi Bawah
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { /* TODO: Save */ },
                    modifier = Modifier.weight(1f).height(50.dp),
                    // KUNCI PERBAIKAN: Gunakan skema warna MaterialTheme yang adaptif
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground, // Akan jadi putih di dark mode, hitam di light mode
                        contentColor = MaterialTheme.colorScheme.background
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        // Hapus tint = Color.White, biarkan mengikuti contentColor
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Save to Wardrobe",
                        // Hapus color = Color.White, biarkan mengikuti contentColor
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { /* TODO: Change Items */ },
                    modifier = Modifier.weight(1f).height(50.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 8.dp) // Samakan padding dengan tombol sebelah
                ) {
                    Icon(
                        Icons.Outlined.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Change Items",
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Komponen Reusable untuk Kartu Pakaian di halaman Result
@Composable
fun ResultGarmentItem(
    title: String,
    subtitle: String,
    price: String,
    isOwned: Boolean
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kotak Gambar
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Detail Teks
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground) //[cite: 3]
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) //[cite: 3]
            }

            // Harga & Status Badge
            Column(horizontalAlignment = Alignment.End) {
                Text(text = price, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground) //[cite: 3]
                Spacer(modifier = Modifier.height(6.dp))
                if (isOwned) {
                    // Badge Owned (Hijau)[cite: 3]
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFE8F5E9),
                        contentColor = Color(0xFF2E7D32)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                            Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(10.dp)) //[cite: 3]
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Owned", fontSize = 10.sp, fontWeight = FontWeight.Medium) //[cite: 3]
                        }
                    }
                } else {
                    // Teks New Purchase (Merah/Oranye)[cite: 3]
                    Text("New Purchase", fontSize = 10.sp, color = Color(0xFFD84315), fontWeight = FontWeight.Medium) //[cite: 3]
                }
            }
        }
    }
}