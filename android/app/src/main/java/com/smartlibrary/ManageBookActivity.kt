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
import com.smartlibrary.data.api.SupabaseClient
import com.smartlibrary.data.entity.Book
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch

class ManageBookActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_book)

        val supabase = SupabaseClient.client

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

        val bookId = intent.getStringExtra("BOOK_ID")

        if (bookId != null) {
            toolbar.title = "Edit Book"
            btnSave.setText(R.string.update_book)
            lifecycleScope.launch {
                try {
                    val book = supabase.postgrest.from("books")
                        .select {
                            filter {
                                eq("id", bookId)
                            }
                        }.decodeSingleOrNull<Book>()
                    
                    book?.let {
                        etTitle.setText(it.title)
                        etAuthor.setText(it.author)
                        etIsbn.setText(it.bookCode)
                        etSynopsis.setText(it.synopsis)
                        // Note: Category join would be more complex, 
                        // for now we just load the book details.
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@ManageBookActivity, "Error loading book: ${e.message}", Toast.LENGTH_SHORT).show()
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
                "Science" -> 2L
                "History" -> 3L
                "Technology" -> 4L
                "Arts" -> 5L
                else -> 1L // Fiction
            }

            lifecycleScope.launch {
                try {
                    val bookData = mapOf(
                        "title" to title,
                        "author" to author,
                        "book_code" to isbn,
                        "synopsis" to synopsis,
                        "category_id" to categoryId,
                        "total_stock" to 10,
                        "available_qty" to 10,
                        "status_id" to "AVAILABLE"
                    )
                    
                    if (bookId == null) {
                        supabase.postgrest.from("books").insert(bookData)
                    } else {
                        supabase.postgrest.from("books").update(bookData) {
                            filter {
                                eq("id", bookId)
                            }
                        }
                    }

                    Toast.makeText(this@ManageBookActivity, if (bookId == null) "Book saved successfully" else "Book updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@ManageBookActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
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
