package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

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
    }
}
