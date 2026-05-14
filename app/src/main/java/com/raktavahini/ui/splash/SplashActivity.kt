package com.raktavahini.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.raktavahini.R
import com.raktavahini.databinding.ActivitySplashBinding
import com.raktavahini.ui.register.RegisterActivity
import com.raktavahini.ui.dashboard.DashboardActivity
import com.raktavahini.utils.Constants

@SuppressLint("CustomSplashScreen")
class SplashActivity : ComponentActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animate the blood drop icon
        binding.ivBloodDrop.alpha = 0f
        binding.ivBloodDrop.animate()
            .alpha(1f)
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(800)
            .withEndAction {
                binding.ivBloodDrop.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(400)
                    .start()
            }
            .start()

        // Animate title
        binding.tvAppName.alpha = 0f
        binding.tvAppName.translationY = 30f
        binding.tvAppName.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(400)
            .setDuration(600)
            .start()

        // Animate tagline
        binding.tvTagline.alpha = 0f
        binding.tvTagline.translationY = 20f
        binding.tvTagline.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(700)
            .setDuration(600)
            .start()

        // Navigate after delay
        Handler(Looper.getMainLooper()).postDelayed({
            val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
            val isLoggedIn = prefs.getBoolean(Constants.PREF_IS_LOGGED_IN, false)

            val intent = if (isLoggedIn) {
                Intent(this, DashboardActivity::class.java)
            } else {
                Intent(this, com.raktavahini.ui.login.LoginActivity::class.java)
            }
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2500)
    }
}
