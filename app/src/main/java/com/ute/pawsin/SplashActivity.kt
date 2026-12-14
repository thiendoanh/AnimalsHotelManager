package com.ute.pawsin

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.ute.pawsin.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val handler = Handler(Looper.getMainLooper())
    private val autoNavigateRunnable = Runnable {
        if (!isFinishing && !isDestroyed) navigateToLogin()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartShift.setOnClickListener {
            handler.removeCallbacks(autoNavigateRunnable)
            navigateToLogin()
        }

        // Auto-navigate after 2.5 seconds
        handler.postDelayed(autoNavigateRunnable, 2500)
    }

    override fun onDestroy() {
        handler.removeCallbacks(autoNavigateRunnable)
        super.onDestroy()
    }

    private fun navigateToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
