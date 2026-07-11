package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val userName = intent.getStringExtra("USER_NAME") ?: "User"
        val userRole = intent.getStringExtra("USER_ROLE") ?: "user"

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnUpdate = findViewById<MaterialButton>(R.id.btnUpdateProfile)

        etUsername.setText(userName)
        etPassword.setText(R.string.placeholder_password)

        btnUpdate.setOnClickListener {
            Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
            finish()
        }

        findViewById<MaterialButton>(R.id.btnAddUser).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java).apply {
                putExtra("IS_ADMIN_ADDING", true)
            })
        }

        findViewById<MaterialButton>(R.id.btnLogout).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            selectedItemId = R.id.nav_profile
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true
                
                when(item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(Intent(this@ProfileActivity, DashboardActivity::class.java).apply {
                            putExtra("USER_NAME", userName)
                            putExtra("USER_ROLE", userRole)
                        })
                        finish()
                        true
                    }
                    R.id.nav_catalog -> {
                        startActivity(Intent(this@ProfileActivity, BookListActivity::class.java).apply {
                            putExtra("USER_NAME", userName)
                            putExtra("USER_ROLE", userRole)
                        })
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(Intent(this@ProfileActivity, InventoryActivity::class.java).apply {
                            putExtra("USER_NAME", userName)
                            putExtra("USER_ROLE", userRole)
                        })
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        startActivity(
                            Intent(this@ProfileActivity, ActivityActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            }
                        )
                        finish()
                        true
                    }
                    R.id.nav_profile -> true
                    else -> false
                }
            }
        }
    }
}
