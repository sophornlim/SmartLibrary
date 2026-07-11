package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.smartlibrary.data.LibraryDatabase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BookDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        val bookId = intent.getStringExtra("BOOK_ID") ?: return
        val userRole = intent.getStringExtra("USER_ROLE") ?: "user"
        val userName = intent.getStringExtra("USER_NAME") ?: "User"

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
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnEdit = findViewById<Button>(R.id.btnEdit)
        val btnBorrow = findViewById<Button>(R.id.btnBorrow)

        btnDelete.visibility = if (userRole == "admin") View.VISIBLE else View.GONE
        btnEdit.visibility = if (userRole == "admin") View.VISIBLE else View.GONE

        val db = LibraryDatabase.getDatabase(this)
        lifecycleScope.launch {
            db.bookDao().getBookById(bookId).collectLatest { book ->
                tvTitle.text = book.title
                tvAuthor.text = getString(R.string.by_author, book.author)
                tvSynopsis.text = book.synopsis ?: "No synopsis available."
                
                val availableStock = book.totalStock - book.borrowedCount
                val isAvailable = availableStock > 0
                
                tvStatus.text = if (isAvailable) "Available ($availableStock left)" else "Out of Stock"
                tvIsbn.text = book.isbn ?: "N/A"
                
                btnBorrow.isEnabled = isAvailable || (book.borrowedCount > 0)
                btnBorrow.text = if (isAvailable) "Borrow This Book" else "Return Book"
                
                // If it's out of stock but the user has it? Simplified: 
                // Return button only shows if borrowedCount > 0 and we assume this user has it for prototype
                if (book.borrowedCount > 0 && !isAvailable) {
                    btnBorrow.text = "Return Book"
                    btnBorrow.isEnabled = true
                }

                btnBorrow.setOnClickListener {
                    lifecycleScope.launch {
                        if (btnBorrow.text.toString().contains("Borrow")) {
                            if (availableStock > 0) {
                                db.bookDao().updateBookStatus(bookId, "2", book.borrowedCount + 1)
                                Toast.makeText(this@BookDetailActivity, "Book borrowed", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            db.bookDao().updateBookStatus(bookId, "1", book.borrowedCount - 1)
                            Toast.makeText(this@BookDetailActivity, "Book returned", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        btnDelete.setOnClickListener {
            lifecycleScope.launch {
                db.bookDao().deleteBookById(bookId)
                Toast.makeText(this@BookDetailActivity, "Book deleted", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        btnEdit.setOnClickListener {
            val intent = Intent(this, ManageBookActivity::class.java)
            intent.putExtra("BOOK_ID", bookId)
            startActivity(intent)
        }
    }
}
