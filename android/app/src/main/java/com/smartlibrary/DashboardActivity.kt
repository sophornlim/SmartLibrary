package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.bottomnavigation.BottomNavigationView

class DashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userRole = intent.getStringExtra("USER_ROLE") ?: "user"
        val userName = intent.getStringExtra("USER_NAME") ?: "User"

        // If normal user accidentally reaches here, redirect to Catalog
        if (userRole != "admin") {
            val intent = Intent(this, BookListActivity::class.java)
            intent.putExtra("USER_NAME", userName)
            intent.putExtra("USER_ROLE", userRole)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_dashboard)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_profile -> {
                    val profileIntent = Intent(this, ProfileActivity::class.java)
                    profileIntent.putExtra("USER_NAME", userName)
                    profileIntent.putExtra("USER_ROLE", userRole)
                    startActivity(profileIntent)
                    true
                }
                else -> false
            }
        }
        
        findViewById<TextView>(R.id.tvGreeting).text = getString(R.string.welcome_back, userName)

        findViewById<MaterialButton>(R.id.btnAddBook).setOnClickListener {
            startActivity(Intent(this, ManageBookActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnAddUser).setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java).apply {
                    putExtra("IS_ADMIN_ADDING", true)
                }
            )
        }

        findViewById<MaterialButton>(R.id.btnAddCategory).setOnClickListener {
            showAddCategoryDialog()
        }

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            selectedItemId = R.id.nav_dashboard
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true
                
                when(item.itemId) {
                    R.id.nav_dashboard -> true
                    R.id.nav_catalog -> {
                        startActivity(Intent(this@DashboardActivity, BookListActivity::class.java).apply {
                            putExtra("USER_NAME", userName)
                            putExtra("USER_ROLE", userRole)
                        })
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(Intent(this@DashboardActivity, InventoryActivity::class.java).apply {
                            putExtra("USER_NAME", userName)
                            putExtra("USER_ROLE", userRole)
                        })
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        Toast.makeText(this@DashboardActivity, "Activity feature coming soon", Toast.LENGTH_SHORT).show()
                        true
                    }
                    R.id.nav_profile -> {
                        startActivity(Intent(this@DashboardActivity, ProfileActivity::class.java).apply {
                            putExtra("USER_NAME", userName)
                            putExtra("USER_ROLE", userRole)
                        })
                        true
                    }
                    else -> false
                }
            }
        }

        findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            startActivity(Intent(this, ManageBookActivity::class.java))
        }
    }

    private fun showAddCategoryDialog() {
        val input = android.widget.EditText(this)
        input.hint = "Category Name"
        val lp = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(48, 24, 48, 24)
        input.layoutParams = lp
        
        val container = android.widget.FrameLayout(this)
        container.addView(input)
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Add New Category")
            .setView(container)
            .setPositiveButton("Add") { _, _ ->
                val categoryName = input.text.toString()
                if (categoryName.isNotBlank()) {
                    Toast.makeText(this, "Category '$categoryName' added successfully!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
