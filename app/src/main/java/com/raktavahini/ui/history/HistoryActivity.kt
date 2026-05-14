package com.raktavahini.ui.history

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.raktavahini.R
import com.raktavahini.api.ApiClient
import com.raktavahini.databinding.ActivityHistoryBinding
import com.raktavahini.model.DonationRequest
import com.raktavahini.model.Donor
import com.raktavahini.model.DonorResponse
import com.raktavahini.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private var donorId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
        donorId = prefs.getInt(Constants.PREF_DONOR_ID, -1)

        loadDonorData()
        setupRecordButton()
    }

    private fun loadDonorData() {
        if (donorId == -1) return

        binding.progressBar.visibility = View.VISIBLE

        ApiClient.apiService.getAllDonorsRaw().enqueue(object : Callback<List<Donor>> {
            override fun onResponse(call: Call<List<Donor>>, response: Response<List<Donor>>) {
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val donors = response.body() ?: emptyList()
                    val donor = donors.find { it.id == donorId } ?: return

                    if (donor.lastDonationDate != null) {
                        binding.layoutHistory.visibility = View.VISIBLE
                        binding.layoutEmpty.visibility = View.GONE
                        binding.tvLastDonationDate.text = donor.lastDonationDate
                        binding.tvBloodGroup.text = donor.bloodGroup

                        // Calculate days since last donation
                        try {
                            val parts = donor.lastDonationDate.split("-")
                            val year = parts[0].toInt()
                            val month = parts[1].toInt()
                            val day = parts[2].toInt()
                            val donationDate = java.util.Calendar.getInstance().apply {
                                set(year, month - 1, day)
                            }
                            val today = java.util.Calendar.getInstance()
                            val diff = (today.timeInMillis - donationDate.timeInMillis) / (1000 * 60 * 60 * 24)
                            binding.tvDaysSince.text = "$diff days ago"

                            val eligible = diff > Constants.ELIGIBILITY_DAYS
                            binding.tvEligibilityStatus.text = if (eligible) {
                                "✅ You are eligible to donate again"
                            } else {
                                "⏳ ${Constants.ELIGIBILITY_DAYS - diff} days until you're eligible"
                            }
                            binding.tvEligibilityStatus.setTextColor(
                                if (eligible) getColor(R.color.green_success) else getColor(R.color.amber_warning)
                            )
                        } catch (e: Exception) {
                            binding.tvDaysSince.text = ""
                        }
                    } else {
                        binding.layoutHistory.visibility = View.GONE
                        binding.layoutEmpty.visibility = View.VISIBLE
                    }
                }
            }

            override fun onFailure(call: Call<List<Donor>>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@HistoryActivity, getString(R.string.error_network), Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupRecordButton() {
        binding.btnRecordDonation.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Record Donation")
                .setMessage("Are you sure you want to record a new blood donation today?")
                .setPositiveButton("Yes, I donated") { _, _ ->
                    recordDonation()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun recordDonation() {
        binding.progressBar.visibility = View.VISIBLE

        ApiClient.apiService.recordDonation(DonationRequest(donorId))
            .enqueue(object : Callback<DonorResponse> {
                override fun onResponse(call: Call<DonorResponse>, response: Response<DonorResponse>) {
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(this@HistoryActivity, getString(R.string.donation_recorded), Toast.LENGTH_SHORT).show()
                        loadDonorData() // Refresh
                    } else {
                        Toast.makeText(this@HistoryActivity, getString(R.string.error_server), Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<DonorResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@HistoryActivity, getString(R.string.error_network), Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
