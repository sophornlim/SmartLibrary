package com.smartlibrary.data.repository

import android.content.Context
import androidx.work.*
import com.smartlibrary.data.SyncStatus
import com.smartlibrary.data.dao.BorrowDao
import com.smartlibrary.data.entity.BorrowEntity
import com.smartlibrary.data.api.SupabaseClient
import com.smartlibrary.sync.SyncWorker
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BorrowRepository(private val context: Context, private val borrowDao: BorrowDao) {
    private val supabase by lazy { SupabaseClient.client }

    fun getAllBorrows(): Flow<List<BorrowEntity>> = borrowDao.getAllBorrows()

    suspend fun refreshBorrows() {
        withContext(Dispatchers.IO) {
            try {
                val borrowsFromSupabase = supabase.postgrest.from("borrows")
                    .select()
                    .decodeList<BorrowEntity>()
                
                if (borrowsFromSupabase.isNotEmpty()) {
                    borrowDao.deleteAllBorrows()
                    borrowDao.insertBorrows(borrowsFromSupabase.map { it.copy(syncStatus = SyncStatus.SYNCED) })
                }
            } catch (_: Exception) {
                // Ignore network errors
            }
        }
    }

    suspend fun borrowBook(bookId: Long, userId: String, borrowDate: String, returnDate: String) {
        withContext(Dispatchers.IO) {
            val borrowEntity = BorrowEntity(
                bookId = bookId,
                userId = userId,
                borrowDate = borrowDate,
                returnDate = returnDate,
                syncStatus = SyncStatus.PENDING_INSERT,
            )
            val id = borrowDao.insertBorrow(borrowEntity)
            scheduleSync()
            
            // Try immediate sync to Supabase
            try {
                // Map local entity to Supabase table (omit localId as it's auto-generated in Room)
                val supabaseBorrow = mapOf(
                    "book_id" to bookId,
                    "user_id" to userId,
                    "borrow_date" to borrowDate,
                    "return_date" to returnDate,
                    "status" to "BORROWED",
                )
                
                supabase.postgrest.from("borrows").insert(supabaseBorrow)

                borrowDao.updateBorrow(
                    borrowEntity.copy(
                        localId = id,
                        syncStatus = SyncStatus.SYNCED,
                    ),
                )
            } catch (_: Exception) {
                // If failed (offline), SyncWorker will retry later
            }
        }
    }

    private fun scheduleSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "sync_borrows",
            ExistingWorkPolicy.REPLACE,
            syncRequest,
        )
    }
}
