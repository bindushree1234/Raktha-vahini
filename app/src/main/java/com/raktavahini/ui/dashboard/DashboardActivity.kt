package com.raktavahini.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.raktavahini.R
import com.raktavahini.api.ApiClient
import com.raktavahini.databinding.ActivityDashboardBinding
import com.raktavahini.model.Donor
import com.raktavahini.ui.history.HistoryActivity
import com.raktavahini.ui.profile.ProfileActivity
import com.raktavahini.ui.search.SearchActivity
import com.raktavahini.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWelcome()
        setupCards()
        loadStats()
        animateCards()
    }

    override fun onResume() {
        super.onResume()
        loadStats()
    }

    private fun setupWelcome() {
        val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
        val name = prefs.getString(Constants.PREF_DONOR_NAME, "Donor") ?: "Donor"
        val bloodGroup = prefs.getString(Constants.PREF_DONOR_BLOOD_GROUP, "") ?: ""

        binding.tvWelcome.text = getString(R.string.dashboard_welcome, name)
        binding.tvBloodGroup.text = bloodGroup
    }

    private fun setupCards() {
        // Emergency Search card
        binding.cardSearch.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        // Profile card
        binding.cardProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        // History card
        binding.cardHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        // Logout
        binding.btnLogout.setOnClickListener {
            val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
            prefs.edit().clear().apply()
            val intent = Intent(this, com.raktavahini.ui.register.RegisterActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadStats() {
        binding.progressStats.visibility = View.VISIBLE

        ApiClient.apiService.getAllDonorsRaw().enqueue(object : Callback<List<Donor>> {
            override fun onResponse(call: Call<List<Donor>>, response: Response<List<Donor>>) {
                binding.progressStats.visibility = View.GONE

                if (response.isSuccessful) {
                    val donors = response.body() ?: emptyList()
                    val totalDonors = donors.size
                    val availableDonors = donors.count { it.isAvailable }

                    binding.tvTotalDonors.text = totalDonors.toString()
                    binding.tvAvailableDonors.text = availableDonors.toString()

                    // Blood group distribution
                    val groups = donors.groupBy { it.bloodGroup }
                    val topGroup = groups.maxByOrNull { it.value.size }
                    binding.tvTopBloodGroup.text = if (topGroup != null) {
                        "Most common: ${topGroup.key} (${topGroup.value.size})"
                    } else {
                        "No donors yet"
                    }
                }
            }

            override fun onFailure(call: Call<List<Donor>>, t: Throwable) {
                binding.progressStats.visibility = View.GONE
                Toast.makeText(this@DashboardActivity, getString(R.string.error_network), Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun animateCards() {
        val cards = listOf(
            binding.cardStats,
            binding.cardSearch,
            binding.cardProfile,
            binding.cardHistory
        )

        cards.forEachIndexed { index, card ->
            card.alpha = 0f
            card.translationY = 60f
            card.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay((index * 120).toLong())
                .setDuration(500)
                .start()
        }
    }
}
