package com.smartlibrary

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.smartlibrary.data.LibraryDatabase
import com.smartlibrary.data.entity.Book
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class ManageBookActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_book)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val etTitle = findViewById<TextInputEditText>(R.id.etBookTitle)
        val etAuthor = findViewById<TextInputEditText>(R.id.etAuthor)
        val etIsbn = findViewById<TextInputEditText>(R.id.etIsbn)
        val etSynopsis = findViewById<TextInputEditText>(R.id.etSynopsis)
        val autoCategory = findViewById<AutoCompleteTextView>(R.id.autoCategory)
        val btnSave = findViewById<MaterialButton>(R.id.btnSaveBook)
        val btnAddCategory = findViewById<MaterialButton>(R.id.btnAddCategory)

        btnAddCategory.setOnClickListener {
            showAddCategoryDialog()
        }

        val categories = arrayOf("Fiction", "Science", "History", "Technology", "Arts")
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        autoCategory.setAdapter(categoryAdapter)

        val db = LibraryDatabase.getDatabase(this)
        val bookId = intent.getStringExtra("BOOK_ID")

        if (bookId != null) {
            toolbar.title = "Edit Book"
            btnSave.setText(R.string.update_book)
            lifecycleScope.launch {
                db.bookDao().getBookById(bookId).collectLatest { book ->
                    book.let {
                        etTitle.setText(it.title)
                        etAuthor.setText(it.author)
                        etIsbn.setText(it.isbn)
                        etSynopsis.setText(it.synopsis)
                        autoCategory.setText(
                            when (it.categoryId) {
                                "2" -> "Science"
                                "3" -> "History"
                                "4" -> "Technology"
                                "5" -> "Arts"
                                else -> "Fiction"
                            },
                            false,
                        )
                    }
                }
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString()
            val author = etAuthor.text.toString()
            val isbn = etIsbn.text.toString()
            val synopsis = etSynopsis.text.toString()
            val categoryStr = autoCategory.text.toString()

            if (title.isBlank() || author.isBlank()) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val categoryId = when (categoryStr) {
                "Science" -> "2"
                "History" -> "3"
                "Technology" -> "4"
                "Arts" -> "5"
                else -> "1" // Fiction
            }

            lifecycleScope.launch {
                val book = Book(
                    id = bookId ?: UUID.randomUUID().toString(),
                    title = title,
                    author = author,
                    isbn = isbn,
                    categoryId = categoryId,
                    statusId = "1",
                    totalStock = 10, // Default for new books
                    borrowedCount = 0,
                    coverUrl = null,
                    synopsis = synopsis,
                )
                db.bookDao().insertBook(book)
                Toast.makeText(this@ManageBookActivity, if (bookId == null) "Book saved successfully" else "Book updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun showAddCategoryDialog() {
        val input = android.widget.EditText(this)
        input.hint = "Category Name"
        val lp = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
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
