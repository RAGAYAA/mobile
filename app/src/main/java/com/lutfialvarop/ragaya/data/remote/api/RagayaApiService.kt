package com.lutfialvarop.ragaya.data.remote.api

import com.lutfialvarop.ragaya.data.remote.dto.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface RagayaApiService {

    // A. Auth & User
    @POST("api/auth/google")
    suspend fun loginWithGoogle(@Body request: GoogleAuthRequest): Response<ApiResponse<AuthPayload>>

    @GET("api/users/me")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    @Multipart
    @POST("api/users/reference-photo")
    suspend fun uploadReferencePhoto(
        @Part photo: MultipartBody.Part
    ): Response<ApiResponse<ReferencePhotoResponse>>

    // B. Wardrobe & Add Garment
    @GET("api/garments")
    suspend fun getGarments(
        @Query("category") category: String? = null,
        @Query("is_owned") isOwned: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<ApiResponse<GarmentListPayload>>

    @Multipart
    @POST("api/garments/manual")
    suspend fun addGarmentManual(
        @Part("title") title: RequestBody,
        @Part("brand") brand: RequestBody?,
        @Part("price") price: RequestBody?,
        @Part("category") category: RequestBody,
        @Part("is_owned") isOwned: RequestBody,
        @Part photo: MultipartBody.Part
    ): Response<ApiResponse<GarmentDto>>

    @POST("api/garments/extract-url")
    suspend fun extractGarmentFromUrl(
        @Body request: ExtractUrlRequest
    ): Response<ApiResponse<ExtractionPreviewDto>>

    @POST("api/garments/from-extraction")
    suspend fun saveGarmentFromExtraction(
        @Body request: SaveExtractionRequest
    ): Response<ApiResponse<GarmentDto>>

    @DELETE("api/garments/{id}")
    suspend fun deleteGarment(@Path("id") id: String): Response<ApiResponse<Unit>>

    // C. AI Stylist
    @POST("api/stylist/chat")
    suspend fun chatStylist(
        @Body request: StylistChatRequest
    ): Response<ApiResponse<StylistResultDto>>

    @GET("api/stylist/history")
    suspend fun getStylistHistory(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse<StylistHistoryListPayload>>

    // D. Virtual Try-On (Async Queue + Polling)
    @POST("api/try-on/generate")
    suspend fun generateTryOn(
        @Body request: TryOnGenerateRequest
    ): Response<ApiResponse<TryOnQueueResponse>>

    @GET("api/try-on/{id}")
    suspend fun getTryOnStatus(
        @Path("id") tryOnId: String
    ): Response<ApiResponse<TryOnStatusDto>>

    @POST("api/try-on/{id}/save")
    suspend fun saveTryOnOutfit(
        @Path("id") tryOnId: String
    ): Response<ApiResponse<Unit>>

    // E. Outfits (Explore Feed & Saved Outfits)
    @GET("api/outfits")
    suspend fun getOutfits(
        @Query("source") source: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse<OutfitListPayload>>

    @DELETE("api/outfits/{id}")
    suspend fun deleteOutfit(@Path("id") id: String): Response<ApiResponse<Unit>>

    @GET("api/outfits/{id}")
    suspend fun getOutfitById(
        @Path("id") id: String
    ): Response<ApiResponse<OutfitDto>>
}