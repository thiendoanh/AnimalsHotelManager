package com.ute.pawsin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ute.pawsin.databinding.ActivityMainBinding
import com.ute.pawsin.ui.customers.CustomersFragment
import com.ute.pawsin.ui.dashboard.DashboardFragment
import com.ute.pawsin.ui.pets.PetsFragment
import com.ute.pawsin.ui.schedule.ScheduleFragment
import com.ute.pawsin.ui.settings.SettingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Start with Dashboard
        loadFragment(DashboardFragment())

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.navigation_rooms -> DashboardFragment()
                R.id.navigation_schedule -> ScheduleFragment()
                R.id.navigation_customers -> CustomersFragment()
                R.id.navigation_pets -> PetsFragment()
                R.id.navigation_settings -> SettingsFragment()
                else -> DashboardFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}

