package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.textfield.TextInputEditText
import com.smartlibrary.util.SessionManager

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val userName = intent.getStringExtra("USER_NAME") ?: "User"

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnUpdate = findViewById<MaterialButton>(R.id.btnUpdateProfile)
        val ivProfile = findViewById<ImageView>(R.id.ivProfilePicture)

        ivProfile.load(getString(R.string.profile_avatar_url)) {
            crossfade(enable = true)
            placeholder(R.drawable.ic_person)
        }

        etUsername.setText(userName)
        etPassword.setText(R.string.placeholder_password)

        btnUpdate.setOnClickListener {
            Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
            finish()
        }

        findViewById<MaterialButton>(R.id.btnAddUser).setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java).apply {
                    putExtra("IS_ADMIN_ADDING", true)
                },
            )
        }

        findViewById<MaterialButton>(R.id.btnLogout).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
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

            // Since Profile isn't in bottom nav, we don't highlight any item
            
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(Intent(this@ProfileActivity, DashboardActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_catalog -> {
                        startActivity(Intent(this@ProfileActivity, BookListActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(Intent(this@ProfileActivity, InventoryActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_reports -> {
                        startActivity(Intent(this@ProfileActivity, ReportActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        startActivity(Intent(this@ProfileActivity, ActivityActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_settings -> {
                        startActivity(Intent(this@ProfileActivity, SettingsActivity::class.java))
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }
    }
}
