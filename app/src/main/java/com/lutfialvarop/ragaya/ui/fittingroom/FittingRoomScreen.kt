package com.lutfialvarop.ragaya.ui.fittingroom

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.lutfialvarop.ragaya.ui.component.DetailTopBar

@Composable
fun FittingRoomScreen(
    onBackClick: () -> Unit
) {
    BackHandler {
        onBackClick()
    }

    // STATE LOGIKA: Mengecek apakah user sudah punya foto referensi
    // Pada implementasi asli, ini didapat dari Backend/ViewModel (misal: user.referenceImageUrl != null)
    var hasReferenceImage by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            // Menggunakan DetailTopBar sesuai permintaan
            DetailTopBar(
                title = "Virtual Try-On",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (hasReferenceImage) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = { /* TODO: Simpan ke Saved Outfits */ },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        // KUNCI PERBAIKAN: Gunakan onBackground agar dinamis (putih di dark mode)
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onBackground,
                            contentColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp) // Hapus tint statis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save Outfit",
                            fontSize = 16.sp, // Hapus color statis
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (!hasReferenceImage) {
                // Tampilan jika user belum punya foto referensi (Di-skip saat login)
                UploadReferenceView(onUploadSuccess = { hasReferenceImage = true })
            } else {
                // Tampilan Utama Virtual Try-On jika foto referensi sudah ada[cite: 2]
                VirtualTryOnMainView()
            }
        }
    }
}

// =========================================================================
// 1. TAMPILAN UPLOAD FOTO REFERENSI (Jika belum ada)
// =========================================================================
@Composable
fun UploadReferenceView(onUploadSuccess: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonSearch,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Reference Photo Required",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "You skipped uploading a reference photo during login. Please upload a full-body photo to use the Virtual Try-On feature.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                // TODO: Panggil fungsi buka galeri/kamera di sini.
                // Jika sukses, jalankan onUploadSuccess()
                onUploadSuccess()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(50)
        ) {
            Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Upload Photo")
        }
    }
}

// =========================================================================
// 2. TAMPILAN UTAMA VIRTUAL TRY-ON
// =========================================================================
@Composable
fun VirtualTryOnMainView() {
    val scrollState = rememberScrollState()

    // Data Simulasi
    val categories = listOf("Tops", "Bottoms", "Outerwear", "Footwear") //[cite: 2]
    var selectedCategory by remember { mutableStateOf("Tops") }

    val tryOnItems = listOf(
        Pair("Washed Denim", true), // isSelected = true[cite: 2]
        Pair("Oversized Blazer", false),
        Pair("Oxford Shirt", false)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Bagian Gambar Model & Kontrol[cite: 2]
        ModelImageSection()

        Spacer(modifier = Modifier.height(24.dp))

        // Bagian Kategori Pakaian (Tops, Bottoms, dll)[cite: 2]
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                val isActive = category == selectedCategory
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isActive) Color(0xFF1C1A17) else MaterialTheme.colorScheme.surfaceVariant, // Aktif hitam, tidak aktif abu-abu[cite: 2]
                    contentColor = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { selectedCategory = category }
                ) {
                    Text(
                        text = category,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bagian Daftar Pakaian (Cards)[cite: 2]
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(tryOnItems) { item ->
                GarmentTryOnCard(
                    title = item.first,
                    isActive = item.second //[cite: 2]
                )
            }
        }

        // Spacer untuk memberikan ruang ekstra di bawah agar konten tidak tertutup tombol Save Outfit
        Spacer(modifier = Modifier.height(80.dp))
    }
}

// =========================================================================
// 3. KOMPONEN GAMBAR MODEL UTAMA
// =========================================================================
@Composable
fun ModelImageSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(440.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        // Top Controls: Change Photo saja
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            // KUNCI: Ubah dari SpaceBetween menjadi End agar tombol langsung rata kanan
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Top
        ) {
            // Chip Change Photo
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.clickable { /* TODO: Ganti Foto */ }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Photo", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                }
            }
        }

        // Zoom Button di Kanan Bawah[cite: 2]
        Surface(
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(48.dp)
                .clickable { /* TODO: Buka gambar fullscreen */ }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom", tint = Color.Black)
            }
        }
    }
}

// =========================================================================
// 4. KOMPONEN KARTU PAKAIAN (GARMENT CARD)
// =========================================================================
@Composable
fun GarmentTryOnCard(
    title: String,
    isActive: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(130.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            // Jika aktif, beri border hitam tebal[cite: 2]
            border = if (isActive) BorderStroke(2.dp, Color.Black) else BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Placeholder Gambar Pakaian
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                )

                // Label "Active" di sudut kiri atas[cite: 2]
                if (isActive) {
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 12.dp, topStart = 10.dp),
                        color = Color.Black,
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Active", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}