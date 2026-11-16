package com.lutfialvarop.ragaya.domain.model

import androidx.compose.ui.graphics.Color

data class Garment(
    val title: String,
    val material: String,
    val category: String,
    val colorName: String,
    val colorHex: Color
)
