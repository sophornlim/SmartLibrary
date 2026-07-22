package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.smartlibrary.data.LibraryDatabase
import com.smartlibrary.data.repository.BookRepository
import com.smartlibrary.data.repository.BorrowRepository
import com.smartlibrary.util.SessionManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)
        val userRole = sessionManager.getUserRole() ?: "user"
        val userName = sessionManager.getUserName() ?: "User"

        // If normal user accidentally reaches here, redirect to Catalog
        if (!userRole.equals("admin", ignoreCase = true) && !userRole.equals("superadmin", ignoreCase = true)) {
            val intent = Intent(this, BookListActivity::class.java)
            intent.putExtra("USER_NAME", userName)
            intent.putExtra("USER_ROLE", userRole)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_dashboard)

        val database = LibraryDatabase.getDatabase(this)
        val bookRepository = BookRepository(database.bookDao())
        val borrowRepository = BorrowRepository(this, database.borrowDao())

        val tvTotalBooks = findViewById<TextView>(R.id.tvTotalBooksCount)
        val tvAvailable = findViewById<TextView>(R.id.tvAvailableCount)
        val tvBorrowed = findViewById<TextView>(R.id.tvBorrowedCount)
        val tvOverdue = findViewById<TextView>(R.id.tvOverdueCount)

        // Sync Data
        lifecycleScope.launch {
            bookRepository.refreshBooks()
            borrowRepository.refreshBorrows()
        }

        // Observe Books
        lifecycleScope.launch {
            bookRepository.getAllBooks().collectLatest { books ->
                tvTotalBooks.text = books.size.toString()
                tvAvailable.text = books.sumOf { it.availableQty }.toString()
            }
        }

        // Observe Borrows
        lifecycleScope.launch {
            borrowRepository.getAllBorrows().collectLatest { borrows ->
                val activeBorrows = borrows.filter { it.status.equals("BORROWED", ignoreCase = true) }
                tvBorrowed.text = activeBorrows.size.toString()

                val now = Date()
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val overdueCount = activeBorrows.count { 
                    try {
                        val returnDate = sdf.parse(it.returnDate)
                        returnDate?.before(now) == true
                    } catch (e: Exception) {
                        false
                    }
                }
                tvOverdue.text = overdueCount.toString()
            }
        }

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

        // Add Reports Button Action
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnReports).setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            val isAdmin = userRole.equals("admin", ignoreCase = true) || userRole.equals("superadmin", ignoreCase = true)
            
            menu.clear()
            if (isAdmin) {
                inflateMenu(R.menu.bottom_nav_menu)
            } else {
                inflateMenu(R.menu.bottom_nav_user_menu)
            }

            selectedItemId = R.id.nav_dashboard
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> true
                    R.id.nav_catalog -> {
                        startActivity(Intent(this@DashboardActivity, BookListActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(Intent(this@DashboardActivity, InventoryActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_reports -> {
                        startActivity(Intent(this@DashboardActivity, ReportActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        startActivity(Intent(this@DashboardActivity, ActivityActivity::class.java))
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }
    }
}
