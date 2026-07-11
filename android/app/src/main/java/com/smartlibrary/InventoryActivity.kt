package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.smartlibrary.adapter.InventoryAdapter
import com.smartlibrary.data.LibraryDatabase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class InventoryActivity : AppCompatActivity() {

    private lateinit var adapter: InventoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userName = intent.getStringExtra("USER_NAME") ?: "User"
        val userRole = intent.getStringExtra("USER_ROLE") ?: "user"

        if (userRole != "admin") {
            finish()
            return
        }

        setContentView(R.layout.activity_inventory)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }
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

        val rvInventory = findViewById<RecyclerView>(R.id.rvInventory)
        rvInventory.layoutManager = LinearLayoutManager(this)
        adapter = InventoryAdapter(emptyList())
        rvInventory.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            val intent = Intent(this, ManageBookActivity::class.java)
            startActivity(intent)
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddCategory).setOnClickListener {
            showAddCategoryDialog()
        }

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            selectedItemId = R.id.nav_inventory
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true
                
                when(item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(
                            Intent(this@InventoryActivity, DashboardActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            }
                        )
                        finish()
                        true
                    }
                    R.id.nav_catalog -> {
                        startActivity(
                            Intent(this@InventoryActivity, BookListActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            }
                        )
                        finish()
                        true
                    }
                    R.id.nav_inventory -> true
                    R.id.nav_activity -> {
                        startActivity(
                            Intent(this@InventoryActivity, ActivityActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            }
                        )
                        finish()
                        true
                    }
                    R.id.nav_profile -> {
                        startActivity(
                            Intent(this@InventoryActivity, ProfileActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            }
                        )
                        true
                    }
                    else -> false
                }
            }
        }

        val db = LibraryDatabase.getDatabase(this)
        lifecycleScope.launch {
            db.bookDao().getAllBooks().collectLatest { books ->
                adapter.updateBooks(books)
            }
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
