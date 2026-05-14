package com.raktavahini.api

import com.raktavahini.model.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // Register a new donor
    @POST("register")
    fun registerDonor(@Body request: RegisterRequest): Call<DonorResponse>

    // Fetch all donors (wrapped response, for newer backend)
    @GET("donors")
    fun getAllDonors(): Call<DonorListResponse>

    // Fetch all donors (raw array response, for older backend currently live on Render)
    @GET("donors")
    fun getAllDonorsRaw(): Call<List<Donor>>

    // Search donors by blood group, location, and radius
    @GET("search")
    fun searchDonors(
        @Query("blood_group") bloodGroup: String,
        @Query("lat") latitude: Double? = null,
        @Query("lng") longitude: Double? = null,
        @Query("radius") radius: Double? = null
    ): Call<DonorListResponse>

    // Toggle donor availability
    @PUT("update-availability/{id}")
    fun updateAvailability(
        @Path("id") donorId: Int,
        @Body request: AvailabilityRequest
    ): Call<DonorResponse>

    // Record a donation
    @POST("donation")
    fun recordDonation(@Body request: DonationRequest): Call<DonorResponse>

    // Get single donor profile
    @GET("donor/{id}")
    fun getDonor(@Path("id") donorId: Int): Call<DonorResponse>
}
