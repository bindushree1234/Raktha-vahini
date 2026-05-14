package com.raktavahini.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.raktavahini.R
import com.raktavahini.api.ApiClient
import com.raktavahini.databinding.ActivityLoginBinding
import com.raktavahini.model.Donor
import com.raktavahini.model.DonorListResponse
import com.raktavahini.ui.dashboard.DashboardActivity
import com.raktavahini.ui.register.RegisterActivity
import com.raktavahini.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBloodGroupSpinner()
        setupLoginButton()
        
        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }

        animateFormEntry()
    }

    private fun setupBloodGroupSpinner() {
        val bloodGroups = resources.getStringArray(R.array.blood_groups)
        val adapter = ArrayAdapter(this, R.layout.dropdown_item, bloodGroups)
        binding.actvBloodGroup.setAdapter(adapter)
    }

    private fun setupLoginButton() {
        binding.btnLogin.setOnClickListener {
            val phone = binding.etPhone.text.toString().trim()
            val bloodGroup = binding.actvBloodGroup.text.toString().trim()

            // Validate
            if (phone.isEmpty() || phone.length < 10) {
                binding.tilPhone.error = "Valid phone number is required"
                return@setOnClickListener
            }
            if (bloodGroup.isEmpty()) {
                binding.tilBloodGroup.error = "Select blood group"
                return@setOnClickListener
            }

            // Clear errors
            binding.tilPhone.error = null
            binding.tilBloodGroup.error = null

            loginDonor(phone, bloodGroup)
        }
    }

    private fun loginDonor(phone: String, bloodGroup: String) {
        binding.btnLogin.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE

        // Since there is no dedicated login endpoint, we use getAllDonorsRaw and check locally.
        ApiClient.apiService.getAllDonorsRaw().enqueue(object : Callback<List<Donor>> {
            override fun onResponse(call: Call<List<Donor>>, response: Response<List<Donor>>) {
                binding.btnLogin.isEnabled = true
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val donors = response.body() ?: emptyList()
                    val matchedDonor = donors.find { it.phone == phone && it.bloodGroup == bloodGroup }
                    
                    if (matchedDonor != null) {
                        // Save to SharedPreferences
                        val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                        prefs.edit().apply {
                            putInt(Constants.PREF_DONOR_ID, matchedDonor.id)
                            putString(Constants.PREF_DONOR_NAME, matchedDonor.name)
                            putString(Constants.PREF_DONOR_PHONE, matchedDonor.phone)
                            putString(Constants.PREF_DONOR_BLOOD_GROUP, matchedDonor.bloodGroup)
                            putBoolean(Constants.PREF_IS_LOGGED_IN, true)
                            apply()
                        }

                        Toast.makeText(this@LoginActivity, "Login successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, "Invalid mobile number or blood group", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this@LoginActivity, getString(R.string.error_server), Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Donor>>, t: Throwable) {
                binding.btnLogin.isEnabled = true
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@LoginActivity, getString(R.string.error_network), Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun animateFormEntry() {
        val views = listOf(
            binding.ivLogo, binding.tvTitle, binding.tvSubtitle,
            binding.tilPhone, binding.tilBloodGroup,
            binding.btnLogin, binding.tvRegisterLink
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
}
