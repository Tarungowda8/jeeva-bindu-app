// /app/src/main/kotlin/com/example/jeevabindu/DashboardActivity.kt
package com.example.jeevabindu

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.jeevabindu.databinding.ActivityDashboardBinding

class DashboardActivity : AppCompatActivity() {

    // ViewBinding for easy component access
    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Handle Emergency Alert Click
        binding.btnEmergency.setOnClickListener {
            // Navigate to Emergency Details Screen (Image 5)
            val intent = Intent(this, EmergencyAlertActivity::class.java)
            startActivity(intent)
        }

        // Handle Donor List Click
        binding.btnDonorList.setOnClickListener {
            // Navigate to Donor List Screen (Image 6)
            val intent = Intent(this, DonorListActivity::class.java)
            startActivity(intent)
        }

        // Handle Status Card Click (Quick Status Check)
        binding.statusCard.setOnClickListener {
            Toast.makeText(this, "You are eligible to donate. Last: 10 Mar 2024", Toast.LENGTH_SHORT).show()
        }
    }
}