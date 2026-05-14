package com.raktavahini.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.raktavahini.R
import com.raktavahini.api.ApiClient
import com.raktavahini.databinding.ActivityProfileBinding
import com.raktavahini.model.AvailabilityRequest
import com.raktavahini.model.Donor
import com.raktavahini.model.DonorResponse
import com.raktavahini.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private var donorId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
        donorId = prefs.getInt(Constants.PREF_DONOR_ID, -1)

        loadProfile()
    }

    private fun loadProfile() {
        if (donorId == -1) return

        binding.progressBar.visibility = View.VISIBLE
        binding.layoutContent.visibility = View.GONE

        ApiClient.apiService.getAllDonorsRaw().enqueue(object : Callback<List<Donor>> {
            override fun onResponse(call: Call<List<Donor>>, response: Response<List<Donor>>) {
                binding.progressBar.visibility = View.GONE
                binding.layoutContent.visibility = View.VISIBLE

                if (response.isSuccessful) {
                    val donors = response.body() ?: emptyList()
                    val donor = donors.find { it.id == donorId }
                    
                    if (donor != null) {
                        try {
                            binding.tvName.text = if (donor.name.isNotEmpty()) donor.name else "N/A"
                            binding.tvBloodGroup.text = if (donor.bloodGroup.isNotEmpty()) donor.bloodGroup else "-"
                            binding.tvLocation.text = donor.location ?: "Location not set"
                            
                            val phone = donor.phone
                            val phoneSuffix = if (phone.length >= 4) phone.takeLast(4) else phone
                            binding.tvPhone.text = if (phone.isNotEmpty()) "●●●●●●$phoneSuffix" else "No phone provided"

                            // Last donation
                            binding.tvLastDonation.text = if (!donor.lastDonationDate.isNullOrEmpty()) {
                                getString(R.string.last_donated, donor.lastDonationDate)
                            } else {
                                getString(R.string.never_donated)
                            }

                            // Availability switch
                            binding.switchAvailability.setOnCheckedChangeListener(null) // Prevent loop
                            binding.switchAvailability.isChecked = donor.isAvailable
                            binding.switchAvailability.setOnCheckedChangeListener { _, isChecked ->
                                updateAvailability(isChecked)
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@ProfileActivity, "Error displaying profile data", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@ProfileActivity, "Profile not found", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ProfileActivity, getString(R.string.error_server), Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Donor>>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                binding.layoutContent.visibility = View.VISIBLE // ensure it's not blank
                Toast.makeText(this@ProfileActivity, getString(R.string.error_network), Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateAvailability(isAvailable: Boolean) {
        ApiClient.apiService.updateAvailability(
            donorId,
            AvailabilityRequest(isAvailable)
        ).enqueue(object : Callback<DonorResponse> {
            override fun onResponse(call: Call<DonorResponse>, response: Response<DonorResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ProfileActivity, getString(R.string.profile_updated), Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<DonorResponse>, t: Throwable) {
                Toast.makeText(this@ProfileActivity, getString(R.string.error_network), Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
