@file:Suppress("UnusedImport", "UnusedSymbol", "UNUSED_PARAMETER")

package com.smartlibrary.data.repository

import com.smartlibrary.data.dao.BookDao
import com.smartlibrary.data.entity.Book
import com.smartlibrary.data.api.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BookRepository(private val bookDao: BookDao) {
    private val supabase by lazy { SupabaseClient.client }

    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()

    suspend fun refreshBooks() {
        withContext(Dispatchers.IO) {
            try {
                // Fetch from Supabase
                val booksFromSupabase = supabase.postgrest.from("books").select().decodeList<Book>()
                
                if (booksFromSupabase.isNotEmpty()) {
                    bookDao.deleteAllBooks()
                    bookDao.insertBooks(booksFromSupabase)
                }
            } catch (_: Exception) {
                // Ignore network errors for refresh, we have local data
            }
        }
    }
}
