package com.lutfialvarop.ragaya.data.remote.dto

import com.google.gson.annotations.SerializedName

// --- GENERIC WRAPPER ---
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("code") val code: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null
)

// --- AUTH & USER ---
data class GoogleAuthRequest(
    @SerializedName("idToken") val idToken: String
)

data class AuthPayload(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("user") val user: UserDto
)

data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("name") val name: String,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    @SerializedName("has_reference_photo") val hasReferencePhoto: Boolean = false,
    @SerializedName("reference_photo_url") val referencePhotoUrl: String? = null
)

data class ReferencePhotoResponse(
    @SerializedName("reference_photo_url") val referencePhotoUrl: String
)

// --- GARMENTS / WARDROBE ---
data class GarmentListPayload(
    @SerializedName("items") val items: List<GarmentDto> = emptyList(),
    @SerializedName("page") val page: Int = 1,
    @SerializedName("limit") val limit: Int = 50,
    @SerializedName("total") val total: Int = 0
)

data class GarmentDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("brand") val brand: String? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("currency") val currency: String = "IDR",
    @SerializedName("category") val category: String, // TOPS, BOTTOMS, OUTERWEAR, DRESSES, FOOTWEAR, ACCESSORIES, OTHER
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("cutout_url") val cutoutUrl: String? = null,
    @SerializedName("source_url") val sourceUrl: String? = null,
    @SerializedName("material") val material: String? = null,
    @SerializedName("color") val color: String? = null,
    @SerializedName("is_owned") val isOwned: Boolean = true,
    @SerializedName("reason") val reason: String? = null
)

data class ExtractUrlRequest(
    @SerializedName("url") val url: String
)

data class ExtractionPreviewDto(
    @SerializedName("extraction_id") val extractionId: String,
    @SerializedName("title") val title: String,
    @SerializedName("brand") val brand: String? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("currency") val currency: String = "IDR",
    @SerializedName("category") val category: String,
    @SerializedName("material") val material: String? = null,
    @SerializedName("color") val color: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("source_url") val sourceUrl: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("original_image_url") val originalImageUrl: String? = null
)

data class SaveExtractionRequest(
    @SerializedName("extraction_id") val extractionId: String,
    @SerializedName("title") val title: String? = null,
    @SerializedName("brand") val brand: String? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("material") val material: String? = null,
    @SerializedName("color") val color: String? = null,
    @SerializedName("is_owned") val isOwned: Boolean = true
)

// --- AI STYLIST ---
data class StylistChatRequest(
    @SerializedName("prompt") val prompt: String
)

data class StylistSuggestionItemDto(
    @SerializedName("title") val title: String,
    @SerializedName("category") val category: String,
    @SerializedName("estimated_price") val estimatedPrice: Double? = null,
    @SerializedName("reason") val reason: String? = null
)

data class StylistResultDto(
    @SerializedName("outfit_id") val outfitId: String? = null,
    @SerializedName("theme_name") val themeName: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("items") val items: List<GarmentDto> = emptyList(),
    @SerializedName("suggestions") val suggestions: List<StylistSuggestionItemDto> = emptyList(),
    @SerializedName("total_price") val totalPrice: Double = 0.0,
    @SerializedName("currency") val currency: String = "IDR"
)

data class StylistHistoryListPayload(
    @SerializedName("items") val items: List<StylistHistoryDto> = emptyList(),
    @SerializedName("page") val page: Int = 1,
    @SerializedName("limit") val limit: Int = 20
)

data class StylistHistoryDto(
    @SerializedName("id") val id: String,
    @SerializedName("prompt") val prompt: String,
    @SerializedName("result") val result: StylistResultDto? = null,
    @SerializedName("created_at") val createdAt: String
)

// --- VIRTUAL TRY-ON ---
data class TryOnGenerateRequest(
    @SerializedName("garment_id") val garmentId: String
)

data class TryOnQueueResponse(
    @SerializedName("try_on_id") val tryOnId: String,
    @SerializedName("status") val status: String // PENDING, PROCESSING, COMPLETED, FAILED
)

data class TryOnStatusDto(
    @SerializedName("id") val id: String,
    @SerializedName("garment_id") val garmentId: String,
    @SerializedName("status") val status: String,
    @SerializedName("result_image_url") val resultImageUrl: String? = null,
    @SerializedName("error_message") val errorMessage: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

// --- OUTFITS (EXPLORE / SAVED LOOKS) ---
data class OutfitListPayload(
    @SerializedName("items") val items: List<OutfitDto> = emptyList(),
    @SerializedName("page") val page: Int = 1,
    @SerializedName("limit") val limit: Int = 20
)

data class OutfitDto(
    @SerializedName("id") val id: String,
    @SerializedName("theme_name") val themeName: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("cover_image_url") val coverImageUrl: String? = null,
    @SerializedName("total_price") val totalPrice: Double = 0.0,
    @SerializedName("source") val source: String = "STYLIST", // STYLIST, TRY_ON, MANUAL
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("items") val items: List<GarmentDto> = emptyList()
)
