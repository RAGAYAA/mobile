package com.lutfialvarop.ragaya.data.repository

import android.content.Context
import android.net.Uri
import com.lutfialvarop.ragaya.data.local.TokenManager
import com.lutfialvarop.ragaya.data.remote.api.RagayaApiService
import com.lutfialvarop.ragaya.data.remote.dto.*
import com.lutfialvarop.ragaya.util.MultipartHelper
import com.lutfialvarop.ragaya.util.MultipartHelper.toPlainRequestBody
import kotlinx.coroutines.delay
import org.json.JSONObject
import retrofit2.Response

class RagayaRepository(
    private val api: RagayaApiService,
    val tokenManager: TokenManager
) {
    private fun extractErrorMessage(rawError: String?, fallbackCode: Int): String {
        if (rawError.isNullOrBlank()) return "Terjadi kesalahan ($fallbackCode)"
        return try {
            val json = JSONObject(rawError)
            json.optString("message").ifBlank { rawError }
        } catch (_: Exception) {
            rawError
        }
    }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Result<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null && body.success && body.data != null) {
                Result.success(body.data)
            } else {
                val rawErr = response.errorBody()?.string()
                val cleanMsg = body?.message ?: extractErrorMessage(rawErr, response.code())
                Result.failure(Exception(cleanMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- AUTH & USER ---
    suspend fun loginWithGoogle(idToken: String): Result<UserDto> {
        return safeApiCall { api.loginWithGoogle(GoogleAuthRequest(idToken)) }.onSuccess { payload ->
            val hasPhoto = payload.user.hasReferencePhoto || !payload.user.referencePhotoUrl.isNullOrBlank()
            tokenManager.saveSession(token = payload.accessToken, hasReferenceImage = hasPhoto)
        }.map { it.user }
    }

    suspend fun fetchCurrentUser(): Result<UserDto> {
        return safeApiCall { api.getMe() }.onSuccess { user ->
            val hasPhoto = user.hasReferencePhoto || !user.referencePhotoUrl.isNullOrBlank()
            tokenManager.setHasReferenceImage(hasPhoto)
        }
    }

    suspend fun uploadReferencePhoto(context: Context, imageUri: Uri): Result<String> {
        val part = MultipartHelper.uriToMultipart(context, imageUri, "photo")
            ?: return Result.failure(Exception("Gagal memproses file gambar"))

        return safeApiCall { api.uploadReferencePhoto(part) }.onSuccess { res ->
            tokenManager.setHasReferenceImage(res.referencePhotoUrl.isNotBlank())
        }.map { it.referencePhotoUrl }
    }

    // --- WARDROBE ---
    suspend fun getGarments(category: String? = null): Result<List<GarmentDto>> {
        val filter = if (category == null || category.equals("All", ignoreCase = true)) {
            null
        } else {
            category.uppercase() // Konversi ke TOPS, BOTTOMS, dll.
        }
        return safeApiCall { api.getGarments(category = filter) }.map { it.items }
    }

    suspend fun addGarmentManual(
        context: Context,
        title: String,
        brand: String?,
        price: String?,
        category: String,
        isOwned: Boolean,
        imageUri: Uri
    ): Result<GarmentDto> {
        val part = MultipartHelper.uriToMultipart(context, imageUri, "photo")
            ?: return Result.failure(Exception("Gagal membaca gambar pakaian"))

        return safeApiCall {
            api.addGarmentManual(
                title = title.toPlainRequestBody(),
                brand = brand?.takeIf { it.isNotBlank() }?.toPlainRequestBody(),
                price = price?.takeIf { it.isNotBlank() }?.toPlainRequestBody(),
                category = category.uppercase().toPlainRequestBody(), // WAJIB UPPERCASE
                isOwned = isOwned.toString().toPlainRequestBody(),
                photo = part
            )
        }
    }

    suspend fun extractGarmentFromUrl(url: String): Result<ExtractionPreviewDto> {
        return safeApiCall { api.extractGarmentFromUrl(ExtractUrlRequest(url)) }
    }

    suspend fun saveExtractedGarment(preview: ExtractionPreviewDto, isOwned: Boolean = true): Result<GarmentDto> {
        return safeApiCall {
            api.saveGarmentFromExtraction(
                SaveExtractionRequest(
                    extractionId = preview.extractionId,
                    title = preview.title,
                    brand = preview.brand,
                    price = preview.price,
                    category = preview.category.uppercase(),
                    material = preview.material,
                    color = preview.color,
                    isOwned = isOwned
                )
            )
        }
    }

    // --- STYLIST ---
    suspend fun generateOutfitRecommendation(prompt: String): Result<StylistResultDto> {
        return safeApiCall { api.chatStylist(StylistChatRequest(prompt)) }
    }

    suspend fun getStylistHistory(): Result<List<StylistHistoryDto>> {
        return safeApiCall { api.getStylistHistory() }.map { it.items }
    }

    // --- VIRTUAL TRY-ON (QUEUE + POLLING) ---
    suspend fun generateAndPollTryOn(garmentId: String): Result<TryOnStatusDto> {
        val queueResult = safeApiCall { api.generateTryOn(TryOnGenerateRequest(garmentId)) }
        val queueData = queueResult.getOrElse { return Result.failure(it) }

        // Polling status maksimal 45x (90 detik)
        repeat(45) {
            delay(2000L)
            val statusRes = safeApiCall { api.getTryOnStatus(queueData.tryOnId) }
            statusRes.onSuccess { statusDto ->
                when (statusDto.status.uppercase()) {
                    "COMPLETED" -> return Result.success(statusDto)
                    "FAILED" -> return Result.failure(Exception(statusDto.errorMessage ?: "AI Virtual Try-On gagal diproses"))
                }
            }.onFailure { err ->
                return Result.failure(err)
            }
        }
        return Result.failure(Exception("Proses Try-On melebihi batas waktu, silakan coba lagi."))
    }

    suspend fun saveTryOnOutfit(tryOnId: String): Result<Unit> {
        return try {
            val res = api.saveTryOnOutfit(tryOnId)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(extractErrorMessage(res.errorBody()?.string(), res.code())))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- DELETE GARMENT ---
    suspend fun deleteGarment(garmentId: String): Result<Unit> {
        return try {
            val res = api.deleteGarment(garmentId)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(extractErrorMessage(res.errorBody()?.string(), res.code())))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- OUTFITS ---
    suspend fun getOutfits(source: String? = null): Result<List<OutfitDto>> {
        val filter = if (source.isNullOrBlank() || source.equals("All", ignoreCase = true)) {
            null
        } else {
            source.uppercase()
        }
        return safeApiCall { api.getOutfits(source = filter) }.map { it.items }
    }

    suspend fun deleteOutfit(outfitId: String): Result<Unit> {
        return try {
            val res = api.deleteOutfit(outfitId)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(extractErrorMessage(res.errorBody()?.string(), res.code())))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOutfitDetail(outfitId: String): Result<OutfitDto> {
        return safeApiCall { api.getOutfitById(outfitId) }
    }
}