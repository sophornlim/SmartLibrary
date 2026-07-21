package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.smartlibrary.adapter.InventoryAdapter
import com.smartlibrary.data.LibraryDatabase
import com.smartlibrary.data.repository.BookRepository
import com.smartlibrary.util.SessionManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class InventoryActivity : AppCompatActivity() {

    private lateinit var adapter: InventoryAdapter
    private lateinit var sessionManager: SessionManager
    private lateinit var bookRepository: BookRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        val database = LibraryDatabase.getDatabase(this)
        bookRepository = BookRepository(database.bookDao())

        val userName = sessionManager.getUserName() ?: "User"
        val userRole = sessionManager.getUserRole() ?: "user"

        if (!userRole.equals("admin", ignoreCase = true) && !userRole.equals("superadmin", ignoreCase = true)) {
            finish()
            return
        }

        setContentView(R.layout.activity_inventory)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val profileItem = toolbar.menu.findItem(R.id.action_profile)
        val actionView = profileItem.actionView
        val ivAvatar = actionView?.findViewById<ImageView>(R.id.ivToolbarAvatar)
        ivAvatar?.load(getString(R.string.dummy_avatar_url)) {
            crossfade(enable = true)
            placeholder(R.drawable.ic_person)
        }

        actionView?.setOnClickListener {
            val profileIntent = Intent(this, ProfileActivity::class.java)
            profileIntent.putExtra("USER_NAME", userName)
            profileIntent.putExtra("USER_ROLE", userRole)
            startActivity(profileIntent)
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

        val rvInventory = findViewById<RecyclerView>(R.id.rvInventory)
        rvInventory.layoutManager = LinearLayoutManager(this)
        adapter = InventoryAdapter(emptyList())
        rvInventory.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            val intent = Intent(this, ManageBookActivity::class.java)
            startActivity(intent)
        }

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            val isAdmin = userRole.equals("admin", ignoreCase = true) || userRole.equals("superadmin", ignoreCase = true)
            
            menu.clear()
            if (isAdmin) {
                inflateMenu(R.menu.bottom_nav_menu)
            } else {
                inflateMenu(R.menu.bottom_nav_user_menu)
            }

            selectedItemId = R.id.nav_inventory
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(Intent(this@InventoryActivity, DashboardActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_catalog -> {
                        startActivity(Intent(this@InventoryActivity, BookListActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_inventory -> true
                    R.id.nav_reports -> {
                        startActivity(Intent(this@InventoryActivity, ReportActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        startActivity(Intent(this@InventoryActivity, ActivityActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_settings -> {
                        startActivity(Intent(this@InventoryActivity, SettingsActivity::class.java))
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }

        lifecycleScope.launch {
            bookRepository.getAllBooks().collectLatest { books ->
                adapter.updateBooks(books)
            }
        }
        
        lifecycleScope.launch {
            bookRepository.refreshBooks()
        }
    }
}
