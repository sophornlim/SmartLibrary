package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.smartlibrary.data.LibraryDatabase
import com.smartlibrary.data.api.SupabaseClient
import com.smartlibrary.data.repository.BorrowRepository
import com.smartlibrary.util.SessionManager
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BookDetailActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var borrowRepository: BorrowRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        sessionManager = SessionManager(this)
        val database = LibraryDatabase.getDatabase(this)
        borrowRepository = BorrowRepository(this, database.borrowDao())

        val bookId = intent.getStringExtra("BOOK_ID")?.toLong() ?: return
        val userRole = sessionManager.getUserRole() ?: "user"
        val userName = sessionManager.getUserName() ?: "User"
        val userId = sessionManager.getUserId() ?: "1"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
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

        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvAuthor = findViewById<TextView>(R.id.tvDetailAuthor)
        val tvSynopsis = findViewById<TextView>(R.id.tvSynopsis)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvIsbn = findViewById<TextView>(R.id.tvIsbn)
        val ivCover = findViewById<ImageView>(R.id.ivDetailCover)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnEdit = findViewById<Button>(R.id.btnEdit)
        val btnBorrow = findViewById<Button>(R.id.btnBorrow)

        btnDelete.visibility = if (userRole == "admin") View.VISIBLE else View.GONE
        btnEdit.visibility = if (userRole == "admin") View.VISIBLE else View.GONE

        // Observe book details from local DB
        lifecycleScope.launch {
            database.bookDao().getBookById(bookId).collectLatest { book ->
                if (book != null) {
                    tvTitle.text = book.title
                    tvAuthor.text = getString(R.string.by_author, book.author)
                    tvSynopsis.text = book.synopsis ?: getString(R.string.no_synopsis)

                    ivCover.load(book.coverUrl ?: R.drawable.ic_book) {
                        crossfade(enable = true)
                        placeholder(R.drawable.bg_surface_container_low)
                        error(R.drawable.ic_book)
                    }

                    val availableStock = book.availableQty
                    val isAvailable = availableStock > 0

                    tvStatus.text = if (isAvailable) getString(R.string.available_stock, availableStock) else getString(R.string.out_of_stock)
                    tvIsbn.text = book.bookCode

                    btnBorrow.isEnabled = isAvailable
                    btnBorrow.text = if (isAvailable) getString(R.string.borrow_this_book) else getString(R.string.out_of_stock)
                }
            }
        }

        btnBorrow.setOnClickListener {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val calendar = Calendar.getInstance()
            val borrowDate = sdf.format(calendar.time)
            calendar.add(Calendar.DAY_OF_YEAR, 14)
            val returnDate = sdf.format(calendar.time)

            lifecycleScope.launch {
                try {
                    borrowRepository.borrowBook(bookId, userId, borrowDate, returnDate)
                    Toast.makeText(this@BookDetailActivity, getString(R.string.borrow_submitted), Toast.LENGTH_SHORT).show()
                    btnBorrow.isEnabled = false
                    btnBorrow.text = getString(R.string.borrowed)
                } catch (e: Exception) {
                    Toast.makeText(this@BookDetailActivity, getString(R.string.error_format, e.message), Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnDelete.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val supabase = SupabaseClient.client
                    supabase.postgrest.from("books").delete {
                        filter {
                            eq("id", bookId)
                        }
                    }
                    Toast.makeText(this@BookDetailActivity, getString(R.string.book_deleted), Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@BookDetailActivity, getString(R.string.error_format, e.message), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
