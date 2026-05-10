package com.village.mgt2026.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.village.mgt2026.R
import com.village.mgt2026.VillageApplication
import com.village.mgt2026.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var firstBackTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (!VillageApplication.instance.isLoginValid()) {
            navigateToLogin()
            return
        }

        setupBottomNavigation()

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MainPageFragment())
                .commit()
            binding.bottomNavigation.selectedItemId = R.id.nav_main
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_member -> {
                    loadFragment(MemberPageFragment())
                    true
                }
                R.id.nav_family -> {
                    loadFragment(FamilyPageFragment())
                    true
                }
                R.id.nav_main -> {
                    loadFragment(MainPageFragment())
                    true
                }
                R.id.nav_ownership -> {
                    loadFragment(OwnershipPageFragment())
                    true
                }
                R.id.nav_user -> {
                    loadFragment(UserPageFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (firstBackTime == 0L) {
            Toast.makeText(this, R.string.press_again_to_exit, Toast.LENGTH_SHORT).show()
            firstBackTime = System.currentTimeMillis()
            window.decorView.postDelayed({ firstBackTime = 0 }, 2000)
        } else if (System.currentTimeMillis() - firstBackTime < 2000) {
            super.onBackPressed()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
