package com.raktavahini.model

import com.google.gson.annotations.SerializedName

data class Donor(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("phone") val phone: String = "",
    @SerializedName("blood_group") val bloodGroup: String = "",
    @SerializedName("location") val location: String? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("last_donation_date") val lastDonationDate: String? = null,
    @SerializedName("is_available") val isAvailable: Boolean = true,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("distance_km") val distanceKm: Double? = null
)

// ─── API Request Bodies ──────────────────────────────────────────

data class RegisterRequest(
    val name: String,
    val phone: String,
    @SerializedName("blood_group") val bloodGroup: String,
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class AvailabilityRequest(
    @SerializedName("is_available") val isAvailable: Boolean
)

data class DonationRequest(
    @SerializedName("donor_id") val donorId: Int
)

// ─── API Response Wrappers ───────────────────────────────────────

data class DonorResponse(
    val success: Boolean,
    val message: String? = null,
    val donor: Donor? = null
)

data class DonorListResponse(
    val success: Boolean,
    val donors: List<Donor> = emptyList(),
    val count: Int? = null
)
