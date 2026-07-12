package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.smartlibrary.data.LibraryDatabase
import com.smartlibrary.data.entity.User
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val db = LibraryDatabase.getDatabase(this)
        lifecycleScope.launch {
            if (db.userDao().getUserCount() == 0) {
                db.userDao().insertUser(User("1", "admin", "admin@library.com", "Administrator", "admin123", "admin"))
                db.userDao().insertUser(User("2", "superuser", "super@library.com", "Super User", "admin123", "superuser"))
            }
        }

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val btnCreateAccount = findViewById<MaterialButton>(R.id.btnCreateAccount)

        btnLogin.setOnClickListener {
            val identifier = etUsername.text.toString()
            val password = etPassword.text.toString()

            lifecycleScope.launch {
                val user = db.userDao().getUserByUsername(identifier) ?: db.userDao().getUserByEmail(identifier)
                
                if ((user != null) && (user.password == password)) {
                    val intent = if (user.role == "admin") {
                        Intent(this@LoginActivity, DashboardActivity::class.java)
                    } else {
                        Intent(this@LoginActivity, BookListActivity::class.java)
                    }
                    intent.putExtra("USER_ID", user.id)
                    intent.putExtra("USER_ROLE", user.role)
                    intent.putExtra("USER_NAME", user.fullName)
                    startActivity(intent)
                    finish()
                } else if (identifier.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this@LoginActivity, "Please enter credentials", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@LoginActivity, "Invalid username or password", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCreateAccount.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
