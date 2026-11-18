package com.lutfialvarop.ragaya.ui.fittingroom

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.lutfialvarop.ragaya.data.remote.dto.GarmentDto
import com.lutfialvarop.ragaya.ui.component.DetailTopBar

@Composable
fun FittingRoomScreen(
    viewModel: FittingRoomViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.uploadReferencePhoto(context, it) }
    }

    BackHandler {
        onBackClick()
    }

    Scaffold(
        topBar = {
            DetailTopBar(
                title = "Virtual Try-On",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (state.hasReferenceImage && state.currentHistoryId != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = { viewModel.saveCurrentOutfit() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onBackground,
                            contentColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(
                            imageVector = if (state.isSavedSuccess) Icons.Default.Check else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isSavedSuccess) "Saved to Outfits" else "Save Outfit",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading && !state.hasReferenceImage) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (!state.hasReferenceImage) {
                UploadReferenceView(
                    isUploading = state.isLoading,
                    onUploadClick = { photoPickerLauncher.launch("image/*") }
                )
            } else {
                val displayImageUrl = state.generatedImageUrl ?: state.referenceImageUrl

                VirtualTryOnMainView(
                    imageUrl = displayImageUrl,
                    isGenerating = state.isGeneratingTryOn,
                    selectedCategory = state.selectedCategory,
                    garments = state.garments,
                    selectedGarmentId = state.selectedGarmentId,
                    errorMessage = state.errorMessage,
                    onCategorySelect = { viewModel.selectCategory(it) },
                    onGarmentClick = { viewModel.tryOnGarment(it) },
                    onChangePhotoClick = { photoPickerLauncher.launch("image/*") }
                )
            }
        }
    }
}

// =========================================================================
// 1. TAMPILAN UPLOAD FOTO REFERENSI (Jika belum ada)
// =========================================================================
@Composable
fun UploadReferenceView(
    isUploading: Boolean = false,
    onUploadClick: () -> Unit
) {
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
            onClick = onUploadClick,
            enabled = !isUploading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onBackground,
                contentColor = MaterialTheme.colorScheme.background
            ),
            shape = RoundedCornerShape(50)
        ) {
            if (isUploading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.background
                )
            } else {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload Photo")
            }
        }
    }
}

// =========================================================================
// 2. TAMPILAN UTAMA VIRTUAL TRY-ON
// =========================================================================
@Composable
fun VirtualTryOnMainView(
    imageUrl: String?,
    isGenerating: Boolean,
    selectedCategory: String,
    garments: List<GarmentDto>,
    selectedGarmentId: String?,
    errorMessage: String? = null,
    onCategorySelect: (String) -> Unit,
    onGarmentClick: (String) -> Unit,
    onChangePhotoClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val categories = listOf("Tops", "Bottoms", "Outerwear", "Footwear")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Bagian Gambar Model & Kontrol
        ModelImageSection(
            imageUrl = imageUrl,
            isGenerating = isGenerating,
            onChangePhotoClick = onChangePhotoClick
        )

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bagian Kategori Pakaian (Tops, Bottoms, Outerwear, Footwear)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                val isActive = category == selectedCategory
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isActive) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isActive) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { onCategorySelect(category) }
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

        // Bagian Daftar Pakaian (Cards)
        if (garments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No garments in $selectedCategory yet.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(garments, key = { it.id }) { item ->
                    GarmentTryOnCard(
                        garment = item,
                        isActive = item.id == selectedGarmentId,
                        onClick = { onGarmentClick(item.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(96.dp))
    }
}

// =========================================================================
// 3. KOMPONEN GAMBAR MODEL UTAMA (Dengan AsyncImage)
// =========================================================================
@Composable
fun ModelImageSection(
    imageUrl: String?,
    isGenerating: Boolean,
    onChangePhotoClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(440.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        // Lapisan 1 (Paling Belakang): Foto Referensi / Hasil Try-On dari Server
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Virtual Try-On Model",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Lapisan 2: Overlay Loading saat AI memproses Try-On
        if (isGenerating) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Generating Try-On...",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Lapisan 3: Top Controls (Change Photo rata kanan, tanpa chip Male/Female)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.clickable { onChangePhotoClick() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.Black
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Change Photo",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }
            }
        }

        // Lapisan 4: Zoom Button di Kanan Bawah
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
    garment: GarmentDto,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick() }
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = if (isActive) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.onBackground)
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = garment.imageUrl,
                    contentDescription = garment.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                )

                if (isActive) {
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 12.dp, topStart = 10.dp),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.background,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Active",
                                color = MaterialTheme.colorScheme.background,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = garment.title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}