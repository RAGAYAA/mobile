package com.lutfialvarop.ragaya.ui.stylist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class StylistSuggestion(
    val text: String,
    val icon: ImageVector
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StylistContent(
    modifier: Modifier = Modifier,
    onHistoryClick: () -> Unit = {},
    onResultClick: () -> Unit = {}
) {
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    var isLoading by remember { mutableStateOf(true) }
    var chips by remember { mutableStateOf<List<StylistSuggestion>>(emptyList()) }

    LaunchedEffect(Unit) {
        delay(1800)
        chips = listOf(
            StylistSuggestion("Afternoon Coffee Outfit", Icons.Outlined.LocalCafe),
            StylistSuggestion("Office Smart Casual", Icons.Outlined.WorkOutline),
            StylistSuggestion("Night Concert Vibe", Icons.Outlined.MusicNote),
            StylistSuggestion("Casual Hangout", Icons.Outlined.Checkroom)
        )
        isLoading = false
    }

    var inputText by remember { mutableStateOf("") }

    // State untuk mendeteksi apakah Anda sedang memencet kotak teks
    var isFocused by remember { mutableStateOf(false) }

    // 1. COLUMN UTAMA: Menggunakan verticalScroll agar OS Android bisa mengangkat layar saat keyboard muncul
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // 2. TOMBOL HISTORY: Dibuat terpisah di kanan atas agar tidak menabrak teks "Hello"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            IconButton(
                onClick = onHistoryClick,
                modifier = Modifier.background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = "History",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // 3. KONTEN UTAMA
        Column(
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            // PENGGANTI Arrangement.Center: Spacer ini menjaga teks tetap terlihat di tengah
            // Tapi mencegah kotak teks terdorong ke bawah saat chips menghilang
//            Spacer(modifier = Modifier.height(56.dp))

            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(700)) + slideInVertically(animationSpec = tween(700), initialOffsetY = { it / 3 })
            ) {
                Column {
                    Text(
                        text = "Hello,",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = "What would you like to wear today?",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                        lineHeight = 40.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                    )
                }
            }

            // 4. CHIPS: Menghilang dengan transisi mulus SAAT ANDA MENGETIK
            AnimatedVisibility(visible = inputText.isEmpty()) {
                Column {
                    if (isLoading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(3) { SkeletonChipItem() }
                        }
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            maxLines = 2 // KUNCI: Maksimal 2 baris (jika layar kecil)
                        ) {
                            // KUNCI: .take(3) memastikan maksimal hanya 3 tag yang akan muncul
                            chips.take(3).forEach { suggestion ->
                                StylistChip(
                                    icon = suggestion.icon,
                                    text = suggestion.text,
                                    onClick = { /* TODO */ }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // Jarak pengganti agar animasi saat chips hilang tidak loncat kasar
            if (inputText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Input Field Chat AI
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp, max = 200.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        // Karena sekarang inputText adalah TextFieldValue, gunakan .text.isEmpty()
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Describe your style or outfits...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp,
                                maxLines = 1,
                                // PERBAIKAN 1: Tambahkan Ellipsis agar teks terpotong rapi dengan "..."
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = inputText, // Menggunakan TextFieldValue akan memperbaiki fitur double-click
                            onValueChange = { inputText = it },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp
                            ),
                            singleLine = false,
                            minLines = 1,
                            maxLines = 6,
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { focusState ->
                                    isFocused = focusState.isFocused
                                }
                        )
                    }

                    IconButton(onClick = { /* TODO: Upload Image */ }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.Image, contentDescription = "Upload", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).clickable { onResultClick() }.background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Submit", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("RAGAYA curates your wardrobe to match your personal style", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StylistChip(icon: ImageVector, text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.wrapContentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SkeletonChipItem() {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton_pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha_animation"
    )

    Box(
        modifier = Modifier
            .height(36.dp)
            .width(130.dp) // Ukuran mendekati lebar chip normal
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alphaAnim))
    )
}