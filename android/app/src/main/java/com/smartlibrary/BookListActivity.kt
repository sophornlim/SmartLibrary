@file:Suppress("UnusedImport", "UnusedSymbol", "UNUSED_VARIABLE")

package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.EditText
import android.widget.ImageView
import androidx.core.widget.addTextChangedListener
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.ChipGroup
import coil.load
import com.smartlibrary.adapter.BookAdapter
import com.smartlibrary.data.LibraryDatabase
import com.smartlibrary.data.entity.Book
import com.smartlibrary.data.repository.BookRepository
import com.smartlibrary.util.NetworkMonitor
import com.smartlibrary.util.SessionManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BookListActivity : AppCompatActivity() {

    private lateinit var adapter: BookAdapter
    private lateinit var sessionManager: SessionManager
    private lateinit var bookRepository: BookRepository
    private lateinit var networkMonitor: NetworkMonitor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_list)

        sessionManager = SessionManager(this)
        networkMonitor = NetworkMonitor(this)

        // Defer database and repository initialization
        lifecycleScope.launch {
            val database = LibraryDatabase.getDatabase(this@BookListActivity)
            bookRepository = BookRepository(database.bookDao())
            
            // Observe Books from Local DB
            bookRepository.getAllBooks().collectLatest { books ->
                adapter.updateBooks(books)
            }
        }

        val userName = sessionManager.getUserName() ?: "User"
        val userRole = sessionManager.getUserRole() ?: "user"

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

        val etSearch = findViewById<EditText>(R.id.etSearch)
        etSearch.addTextChangedListener { text ->
            val query = text.toString().lowercase()
            lifecycleScope.launch {
                bookRepository.getAllBooks().collectLatest { books ->
                    val filtered = books.filter { it.title.lowercase().contains(query) || it.author.lowercase().contains(query) }
                    adapter.updateBooks(filtered)
                }
            }
        }

        val chipGroup = findViewById<ChipGroup>(R.id.chipGroup)
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedCategoryId = when (checkedIds.firstOrNull()) {
                R.id.chipScience -> 2L
                R.id.chipHistory -> 3L
                R.id.chipFiction -> 1L
                R.id.chipTech -> 4L
                R.id.chipArts -> 5L
                else -> null
            }
            
            lifecycleScope.launch {
                bookRepository.getAllBooks().collectLatest { books ->
                    val filtered = if (selectedCategoryId == null) books else books.filter { it.categoryId == selectedCategoryId }
                    adapter.updateBooks(filtered)
                }
            }
        }

        val rvBooks = findViewById<RecyclerView>(R.id.rvBooks)
        rvBooks.layoutManager = GridLayoutManager(this, 2)

        adapter = BookAdapter(emptyList()) { book ->
            val intent = Intent(this, BookDetailActivity::class.java)
            intent.putExtra("BOOK_ID", book.id.toString())
            startActivity(intent)
        }
        rvBooks.adapter = adapter

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            val isAdmin = userRole.equals("admin", ignoreCase = true) || userRole.equals("superadmin", ignoreCase = true)
            
            // Swap menu based on role
            menu.clear()
            if (isAdmin) {
                inflateMenu(R.menu.bottom_nav_menu)
            } else {
                inflateMenu(R.menu.bottom_nav_user_menu)
            }
            
            selectedItemId = R.id.nav_catalog
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(Intent(this@BookListActivity, DashboardActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_catalog -> true
                    R.id.nav_inventory -> {
                        startActivity(Intent(this@BookListActivity, InventoryActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_reports -> {
                        startActivity(Intent(this@BookListActivity, ReportActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        startActivity(Intent(this@BookListActivity, ActivityActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_settings -> {
                        startActivity(Intent(this@BookListActivity, SettingsActivity::class.java))
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }

        // Observe Network and Sync
        lifecycleScope.launch {
            networkMonitor.isOnline.collectLatest { isOnline ->
                if (isOnline) {
                    // Ensure repository is initialized before using it
                    if (::bookRepository.isInitialized) {
                        bookRepository.refreshBooks()
                    }
                } else {
                    Toast.makeText(this@BookListActivity, "You are offline. Showing local data.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
