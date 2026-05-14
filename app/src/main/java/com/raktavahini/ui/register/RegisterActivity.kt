package com.raktavahini.ui.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.raktavahini.R
import com.raktavahini.api.ApiClient
import com.raktavahini.databinding.ActivityRegisterBinding
import com.raktavahini.model.DonorResponse
import com.raktavahini.model.RegisterRequest
import com.raktavahini.ui.dashboard.DashboardActivity
import com.raktavahini.utils.Constants
import com.raktavahini.utils.LocationHelper
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var locationHelper: LocationHelper
    private var currentLat: Double? = null
    private var currentLng: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationHelper = LocationHelper(this)

        setupBloodGroupSpinner()
        setupLocationButton()
        setupRegisterButton()

        // Setup login link
        binding.tvLoginLink.setOnClickListener {
            startActivity(Intent(this, com.raktavahini.ui.login.LoginActivity::class.java))
            finish()
        }

        // Animate form entry
        animateFormEntry()
    }

    private fun setupBloodGroupSpinner() {
        val bloodGroups = resources.getStringArray(R.array.blood_groups)
        val adapter = ArrayAdapter(this, R.layout.dropdown_item, bloodGroups)
        binding.actvBloodGroup.setAdapter(adapter)
    }

    private fun setupLocationButton() {
        binding.btnGetLocation.setOnClickListener {
            if (locationHelper.hasLocationPermission()) {
                fetchLocation()
            } else {
                locationHelper.requestLocationPermission(this)
            }
        }
    }

    private fun fetchLocation() {
        binding.btnGetLocation.text = "Getting location..."
        binding.btnGetLocation.isEnabled = false

        locationHelper.getCurrentLocation { location ->
            runOnUiThread {
                if (location != null) {
                    currentLat = location.latitude
                    currentLng = location.longitude
                    binding.btnGetLocation.text = "📍 Location captured"
                    binding.btnGetLocation.isEnabled = true
                } else {
                    binding.btnGetLocation.text = "📍 Get My Location"
                    binding.btnGetLocation.isEnabled = true
                    Toast.makeText(this, getString(R.string.error_location), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupRegisterButton() {
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val bloodGroup = binding.actvBloodGroup.text.toString().trim()
            val location = binding.etLocation.text.toString().trim()

            // Validate
            if (name.isEmpty()) {
                binding.tilName.error = "Name is required"
                return@setOnClickListener
            }
            if (phone.isEmpty() || phone.length < 10) {
                binding.tilPhone.error = "Valid phone number is required"
                return@setOnClickListener
            }
            if (bloodGroup.isEmpty()) {
                binding.tilBloodGroup.error = "Select blood group"
                return@setOnClickListener
            }

            // Clear errors
            binding.tilName.error = null
            binding.tilPhone.error = null
            binding.tilBloodGroup.error = null

            registerDonor(name, phone, bloodGroup, location)
        }
    }

    private fun registerDonor(name: String, phone: String, bloodGroup: String, location: String) {
        binding.btnRegister.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE

        val request = RegisterRequest(
            name = name,
            phone = phone,
            bloodGroup = bloodGroup,
            location = location.ifEmpty { null },
            latitude = currentLat,
            longitude = currentLng
        )

        ApiClient.apiService.registerDonor(request).enqueue(object : Callback<DonorResponse> {
            override fun onResponse(call: Call<DonorResponse>, response: Response<DonorResponse>) {
                binding.btnRegister.isEnabled = true
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val donorResponse = response.body()
                    if (donorResponse?.success == true && donorResponse.donor != null) {
                        val donor = donorResponse.donor
                        // Save to SharedPreferences
                        val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                        prefs.edit().apply {
                            putInt(Constants.PREF_DONOR_ID, donor.id)
                            putString(Constants.PREF_DONOR_NAME, donor.name)
                            putString(Constants.PREF_DONOR_PHONE, donor.phone)
                            putString(Constants.PREF_DONOR_BLOOD_GROUP, donor.bloodGroup)
                            putBoolean(Constants.PREF_IS_LOGGED_IN, true)
                            apply()
                        }

                        Toast.makeText(this@RegisterActivity, getString(R.string.register_success), Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@RegisterActivity, DashboardActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        val message = donorResponse?.message ?: getString(R.string.error_server)
                        Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorMsg = response.errorBody()?.string() ?: getString(R.string.error_server)
                    Toast.makeText(this@RegisterActivity, "Registration failed: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<DonorResponse>, t: Throwable) {
                binding.btnRegister.isEnabled = true
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@RegisterActivity, getString(R.string.error_network), Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun animateFormEntry() {
        val views = listOf(
            binding.ivLogo, binding.tvTitle,
            binding.tilName, binding.tilPhone,
            binding.tilBloodGroup, binding.tilLocation,
            binding.btnGetLocation, binding.btnRegister
        )

        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 40f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay((index * 80).toLong())
                .setDuration(500)
                .start()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Constants.LOCATION_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                fetchLocation()
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
