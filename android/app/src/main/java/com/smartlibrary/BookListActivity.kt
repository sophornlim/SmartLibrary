package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.smartlibrary.adapter.BookAdapter
import com.smartlibrary.data.LibraryDatabase
import com.smartlibrary.data.entity.Book
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BookListActivity : AppCompatActivity() {

    private lateinit var adapter: BookAdapter
    private lateinit var db: LibraryDatabase
    private var currentQuery = ""
    private var currentCategoryId: String? = null
    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_list)

        db = LibraryDatabase.getDatabase(this)
        val userRole = intent.getStringExtra("USER_ROLE") ?: "user"
        val userName = intent.getStringExtra("USER_NAME") ?: "User"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val profileItem = toolbar.menu.findItem(R.id.action_profile)
        val actionView = profileItem.actionView
        val ivAvatar = actionView?.findViewById<ImageView>(R.id.ivToolbarAvatar)
        ivAvatar?.load(getString(R.string.dummy_avatar_url)) {
            crossfade(enable = true)
            placeholder(R.drawable.ic_person)
        }

        actionView?.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_NAME", userName)
            intent.putExtra("USER_ROLE", userRole)
            startActivity(intent)
        }

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    intent.putExtra("USER_NAME", userName)
                    intent.putExtra("USER_ROLE", userRole)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }

        val rvBooks = findViewById<RecyclerView>(R.id.rvBooks)
        rvBooks.layoutManager = GridLayoutManager(this, 2)

        adapter = BookAdapter(emptyList()) { book ->
            val intent = Intent(this, BookDetailActivity::class.java)
            intent.putExtra("BOOK_ID", book.id)
            intent.putExtra("USER_ROLE", userRole)
            intent.putExtra("USER_NAME", userName)
            startActivity(intent)
        }
        rvBooks.adapter = adapter

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        if (userRole == "admin") {
            bottomNav.visibility = View.VISIBLE
            bottomNav.selectedItemId = R.id.nav_catalog
            bottomNav.setOnItemSelectedListener { item ->
                if (item.itemId == bottomNav.selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(
                            Intent(this, DashboardActivity::class.java).apply {
                                putExtra("USER_ROLE", userRole)
                                putExtra("USER_NAME", userName)
                            },
                        )
                        finish()
                        true
                    }
                    R.id.nav_catalog -> true
                    R.id.nav_inventory -> {
                        startActivity(
                            Intent(this, InventoryActivity::class.java).apply {
                                putExtra("USER_ROLE", userRole)
                                putExtra("USER_NAME", userName)
                            },
                        )
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        startActivity(
                            Intent(this, ActivityActivity::class.java).apply {
                                putExtra("USER_ROLE", userRole)
                                putExtra("USER_NAME", userName)
                            },
                        )
                        finish()
                        true
                    }
                    else -> false
                }
            }
        } else {
            // Normal user: hide bottom nav because they only have one screen (Catalog)
            bottomNav.visibility = View.GONE
        }

        val etSearch = findViewById<EditText>(R.id.etSearch)
        etSearch.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    currentQuery = s.toString()
                    performSearch()
                }
                override fun afterTextChanged(s: Editable?) {}
            },
        )

        val chipGroup = findViewById<ChipGroup>(R.id.chipGroup)
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            currentCategoryId = if (checkedIds.isEmpty()) {
                null
            } else {
                when (checkedIds[0]) {
                    R.id.chipScience -> "2"
                    R.id.chipHistory -> "3"
                    R.id.chipFiction -> "1"
                    R.id.chipTech -> "4"
                    R.id.chipArts -> "5"
                    else -> null
                }
            }
            performSearch()
        }

        findViewById<MaterialButton>(R.id.btnFilter).setOnClickListener {
            showFilterDialog()
        }

        lifecycleScope.launch {
            db.bookDao().getAllBooks().collectLatest { books ->
                if (books.isEmpty()) {
                    seedDatabase(db)
                } else {
                    performSearch()
                }
            }
        }
    }

    private fun performSearch() {
        searchJob?.cancel()
        searchJob = lifecycleScope.launch {
            val flow = if (currentCategoryId == null) {
                db.bookDao().searchBooks(currentQuery)
            } else {
                db.bookDao().searchBooksByCategory(currentQuery, currentCategoryId!!)
            }
            flow.collectLatest { books ->
                adapter.updateBooks(books)
            }
        }
    }

    private fun showFilterDialog() {
        val items = arrayOf("Recently Added", "Title (A-Z)", "Author (A-Z)", "Availability")
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Filter & Sort")
            .setItems(items) { _, which ->
                android.widget.Toast.makeText(this, "Filtered by: ${items[which]}", android.widget.Toast.LENGTH_SHORT).show()
            }
            .setPositiveButton("Reset") { _, _ ->
                currentCategoryId = null
                findViewById<ChipGroup>(R.id.chipGroup).clearCheck()
                findViewById<EditText>(R.id.etSearch).setText("")
                performSearch()
            }
            .show()
    }

    private suspend fun seedDatabase(db: LibraryDatabase) {
        val dummyBooks = listOf(
            Book("1", "The Great Gatsby", "F. Scott Fitzgerald", "978-0743273565", "1", "1", 10, 2, getString(R.string.cover_gatsby), "A story of wealth and love."),
            Book("2", "1984", "George Orwell", "978-0451524935", "2", "1", 5, 0, getString(R.string.cover_1984), "Dystopian future."),
            Book("3", "To Kill a Mockingbird", "Harper Lee", "978-0061120084", "1", "1", 8, 3, getString(R.string.cover_mockingbird), "Justice in the South."),
            Book("4", "The Silent Patient", "Alex Michaelides", "978-1250301697", "1", "1", 12, 5, getString(R.string.cover_silent_patient), "A psychological thriller."),
            Book("5", "Project Hail Mary", "Andy Weir", "978-0593135204", "4", "1", 15, 2, getString(R.string.cover_project_hail_mary), "Science fiction survival."),
        )
        db.bookDao().insertBooks(dummyBooks)
    }
}
