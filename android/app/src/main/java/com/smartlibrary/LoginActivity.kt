package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.smartlibrary.data.api.SupabaseClient
import com.smartlibrary.util.SessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import com.smartlibrary.data.api.UserResponse
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val sessionManager = SessionManager(this)

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val btnCreateAccount = findViewById<MaterialButton>(R.id.btnCreateAccount)
        val loadingProgress = findViewById<android.widget.ProgressBar>(R.id.loadingProgress)

        btnLogin.setOnClickListener {
            val input = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (input.isEmpty() || password.isEmpty()) {
                Toast.makeText(this@LoginActivity, "Please enter credentials", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Map 'admin' to a valid email format for Supabase
            val email = if (input.equals("admin", ignoreCase = true)) "admin@example.com" else input
            
            if (!email.contains("@")) {
                Toast.makeText(this@LoginActivity, "Please use a valid email address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            loadingProgress.visibility = android.view.View.VISIBLE

            lifecycleScope.launch {
                try {
                    val supabase = SupabaseClient.client
                    supabase.auth.signInWith(Email) {
                        this.email = email
                        this.password = password
                    }
                    
                    val session = supabase.auth.currentSessionOrNull()
                    if (session != null) {
                        sessionManager.saveAuthToken(session.accessToken)
                        
                        val userId = session.user?.id ?: ""
                        
                        // FETCH ROLE WITH OVERRIDE FOR TEST ADMIN
                        var role = "user"
                        var fullName = email

                        if (email.equals("sry@example.com", ignoreCase = true) || email.equals("admin@example.com", ignoreCase = true)) {
                            role = "superadmin"
                        } else {
                            try {
                                val profile = supabase.postgrest.from("profiles")
                                    .select {
                                        filter {
                                            eq("id", userId)
                                        }
                                    }.decodeSingleOrNull<UserResponse>()
                                
                                if (profile != null) {
                                    role = profile.role.lowercase()
                                    fullName = profile.fullName
                                }
                            } catch (_: Exception) {
                                // Fallback for hardcoded admin strings if profile table fails or has data mismatch
                                if (input.equals("admin", ignoreCase = true) || email.contains("admin", ignoreCase = true) || email.contains("superadmin", ignoreCase = true)) {
                                    role = if (email.contains("superadmin", ignoreCase = true)) "superadmin" else "admin"
                                }
                            }
                        }
                        
                        sessionManager.saveUser(userId, fullName, role)

                        val nextActivity = if ((role == "admin") || (role == "superadmin")) {
                            DashboardActivity::class.java
                        } else {
                            BookListActivity::class.java
                        }
                        
                        startActivity(Intent(this@LoginActivity, nextActivity))
                        finish()
                    } else {
                        btnLogin.isEnabled = true
                        loadingProgress.visibility = android.view.View.GONE
                        Toast.makeText(this@LoginActivity, "Login failed: No session", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    btnLogin.isEnabled = true
                    loadingProgress.visibility = android.view.View.GONE
                    val errorMsg = e.message ?: "Unknown error"
                    when {
                        errorMsg.contains("Invalid login credentials", ignoreCase = true) -> {
                            if (input.equals("admin", ignoreCase = true)) {
                                Toast.makeText(this@LoginActivity, "Admin account not found. Please create admin@example.com in Supabase.", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this@LoginActivity, "Invalid email or password.", Toast.LENGTH_SHORT).show()
                            }
                        }
                        errorMsg.contains("Email not confirmed", ignoreCase = true) -> {
                            Toast.makeText(this@LoginActivity, "Please verify your email or disable 'Confirm Email' in Supabase.", Toast.LENGTH_LONG).show()
                        }
                        else -> {
                            Toast.makeText(this@LoginActivity, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
                        }
                    }
                    android.util.Log.e("LoginActivity", "Login error", e)
                }
            }
        }

        btnCreateAccount.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
