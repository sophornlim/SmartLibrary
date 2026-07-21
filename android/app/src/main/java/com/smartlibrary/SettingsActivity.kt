package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.materialswitch.MaterialSwitch
import com.smartlibrary.util.SessionManager

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val sessionManager = SessionManager(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val switchDarkMode = findViewById<MaterialSwitch>(R.id.switchDarkMode)
        switchDarkMode.isChecked = sessionManager.isDarkMode()

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.setDarkMode(isChecked)
            applyTheme(isChecked)
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val sessionManager = SessionManager(this)
        val userRole = sessionManager.getUserRole() ?: "user"

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            val isAdmin = userRole.equals("admin", ignoreCase = true) || userRole.equals("superadmin", ignoreCase = true)
            
            menu.clear()
            if (isAdmin) {
                inflateMenu(R.menu.bottom_nav_menu)
            } else {
                inflateMenu(R.menu.bottom_nav_user_menu)
            }

            selectedItemId = R.id.nav_settings
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(Intent(this@SettingsActivity, DashboardActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_catalog -> {
                        startActivity(Intent(this@SettingsActivity, BookListActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(Intent(this@SettingsActivity, InventoryActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_reports -> {
                        startActivity(Intent(this@SettingsActivity, ReportActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        startActivity(Intent(this@SettingsActivity, ActivityActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_settings -> true
                    else -> false
                }
            }
        }
    }

    private fun applyTheme(isDark: Boolean) {
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}
