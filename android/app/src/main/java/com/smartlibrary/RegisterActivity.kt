package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.smartlibrary.data.api.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)


        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val etFullName = findViewById<TextInputEditText>(R.id.etFullName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etIdNumber = findViewById<TextInputEditText>(R.id.etIdNumber)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnRegister = findViewById<MaterialButton>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        val isAdminAdding = intent.getBooleanExtra("IS_ADMIN_ADDING", false)
        if (isAdminAdding) {
            toolbar.title = "Add New User"
            btnRegister.setText(R.string.create_account)
            tvLogin.visibility = android.view.View.GONE
        }

        btnRegister.setOnClickListener {
            val fullName = etFullName.text.toString()
            val email = etEmail.text.toString()
            val idNumber = etIdNumber.text.toString()
            val password = etPassword.text.toString()

            if (fullName.isNotEmpty() && email.isNotEmpty() && idNumber.isNotEmpty() && password.isNotEmpty()) {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this@RegisterActivity, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                btnRegister.isEnabled = false
                lifecycleScope.launch {
                    try {
                        val supabase = SupabaseClient.client
                        supabase.auth.signUpWith(Email) {
                            this.email = email
                            this.password = password
                        }
                        
                        val user = supabase.auth.currentUserOrNull()
                        if (user != null) {
                            // Save profile information to 'profiles' table
                            val profile = mapOf(
                                "id" to user.id,
                                "full_name" to fullName,
                                "id_number" to idNumber,
                                "role" to "user", // Default role
                            )
                            try {
                                supabase.postgrest.from("profiles").insert(profile)
                            } catch (e: Exception) {
                                // Explicitly report profile failures (often RLS related)
                                android.util.Log.e("RegisterActivity", "Profile creation failed", e)
                                Toast.makeText(this@RegisterActivity, "Account created, but profile failed: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                            
                            Toast.makeText(this@RegisterActivity, "Registration successful! Please log in.", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(this@RegisterActivity, "Registration successful! Please check your email for confirmation.", Toast.LENGTH_LONG).show()
                        }
                        
                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                        finish()
                    } catch (e: Exception) {
                        btnRegister.isEnabled = true
                        val errorMsg = e.message ?: "Unknown error"
                        if (errorMsg.contains("rate limit", ignoreCase = true)) {
                            Toast.makeText(this@RegisterActivity, "Too many attempts. Please try a different email or wait a few minutes.", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(this@RegisterActivity, getString(R.string.error_format, errorMsg), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
