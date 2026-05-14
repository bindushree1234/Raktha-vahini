package com.raktavahini.ui.results

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.raktavahini.R
import com.raktavahini.api.ApiClient
import com.raktavahini.databinding.ActivityResultsBinding
import com.raktavahini.model.Donor
import com.raktavahini.model.DonorListResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultsBinding
    private lateinit var donorAdapter: DonorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // Setup RecyclerView
        donorAdapter = DonorAdapter()
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@ResultsActivity)
            adapter = donorAdapter
            setHasFixedSize(true)
        }

        // Get search params from intent
        val bloodGroup = intent.getStringExtra("blood_group") ?: ""
        val radius = intent.getDoubleExtra("radius", 10.0)
        val lat = if (intent.hasExtra("lat")) intent.getDoubleExtra("lat", 0.0) else null
        val lng = if (intent.hasExtra("lng")) intent.getDoubleExtra("lng", 0.0) else null

        binding.tvSearchInfo.text = "Blood Group: $bloodGroup • Radius: ${radius.toInt()} km"

        searchDonors(bloodGroup, lat, lng, radius)

        // Swipe to refresh
        binding.swipeRefresh.setColorSchemeResources(R.color.red_800)
        binding.swipeRefresh.setOnRefreshListener {
            searchDonors(bloodGroup, lat, lng, radius)
        }
    }

    private fun searchDonors(bloodGroup: String, lat: Double?, lng: Double?, radius: Double) {
        binding.progressBar.visibility = View.VISIBLE
        binding.layoutEmpty.visibility = View.GONE
        binding.recyclerView.visibility = View.GONE

        ApiClient.apiService.getAllDonorsRaw()
            .enqueue(object : Callback<List<Donor>> {
                override fun onResponse(call: Call<List<Donor>>, response: Response<List<Donor>>) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false

                    if (response.isSuccessful) {
                        val allDonors = response.body() ?: emptyList()
                        // Filter locally since the live backend search endpoint is missing
                        val donors = allDonors.filter { it.bloodGroup == bloodGroup && it.isAvailable }

                        if (donors.isEmpty()) {
                            binding.layoutEmpty.visibility = View.VISIBLE
                            binding.recyclerView.visibility = View.GONE
                        } else {
                            binding.layoutEmpty.visibility = View.GONE
                            binding.recyclerView.visibility = View.VISIBLE
                            donorAdapter.updateDonors(donors)
                            binding.tvResultCount.text = getString(R.string.results_found, donors.size)
                            binding.tvResultCount.visibility = View.VISIBLE
                        }
                    } else {
                        showEmpty()
                    }
                }

                override fun onFailure(call: Call<List<Donor>>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(this@ResultsActivity, getString(R.string.error_network), Toast.LENGTH_LONG).show()
                    showEmpty()
                }
            })
    }

    private fun showEmpty() {
        binding.layoutEmpty.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
