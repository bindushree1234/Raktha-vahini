package com.raktavahini.ui.search

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.raktavahini.R
import com.raktavahini.databinding.ActivitySearchBinding
import com.raktavahini.ui.results.ResultsActivity
import com.raktavahini.utils.Constants
import com.raktavahini.utils.LocationHelper

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var locationHelper: LocationHelper
    private var currentLat: Double? = null
    private var currentLng: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationHelper = LocationHelper(this)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        setupBloodGroupDropdown()
        setupRadiusChips()
        setupLocationFetch()
        setupSearchButton()
        animateEntry()
    }

    private fun setupBloodGroupDropdown() {
        val bloodGroups = resources.getStringArray(R.array.blood_groups)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, bloodGroups)
        binding.actvBloodGroup.setAdapter(adapter)
    }

    private fun setupRadiusChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            // Radius is handled when search is triggered
        }
    }

    private fun setupLocationFetch() {
        // Auto-fetch location on screen open
        if (locationHelper.hasLocationPermission()) {
            fetchLocation()
        } else {
            locationHelper.requestLocationPermission(this)
        }
    }

    private fun fetchLocation() {
        binding.tvLocationStatus.text = "📍 Fetching your location..."

        locationHelper.getCurrentLocation { location ->
            runOnUiThread {
                if (location != null) {
                    currentLat = location.latitude
                    currentLng = location.longitude
                    binding.tvLocationStatus.text = "📍 Location captured (${String.format("%.4f", location.latitude)}, ${String.format("%.4f", location.longitude)})"
                } else {
                    binding.tvLocationStatus.text = "⚠️ Could not get location. Results won't be filtered by distance."
                }
            }
        }
    }

    private fun setupSearchButton() {
        binding.btnSearch.setOnClickListener {
            val bloodGroup = binding.actvBloodGroup.text.toString().trim()
            if (bloodGroup.isEmpty()) {
                binding.tilBloodGroup.error = "Select a blood group"
                return@setOnClickListener
            }
            binding.tilBloodGroup.error = null

            // Determine radius from chips
            val radius = when (binding.chipGroup.checkedChipId) {
                R.id.chip10 -> 10.0
                R.id.chip20 -> 20.0
                R.id.chip50 -> 50.0
                else -> 10.0
            }

            // Launch results
            val intent = Intent(this, ResultsActivity::class.java).apply {
                putExtra("blood_group", bloodGroup)
                putExtra("radius", radius)
                currentLat?.let { putExtra("lat", it) }
                currentLng?.let { putExtra("lng", it) }
            }
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun animateEntry() {
        val views = listOf(
            binding.tvSearchHeader, binding.tilBloodGroup,
            binding.tvRadiusLabel, binding.chipGroup,
            binding.tvLocationStatus, binding.btnSearch
        )
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 40f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay((index * 100).toLong())
                .setDuration(400)
                .start()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Constants.LOCATION_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            fetchLocation()
        }
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
