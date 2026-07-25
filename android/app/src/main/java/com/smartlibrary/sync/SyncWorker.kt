package com.smartlibrary.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smartlibrary.data.LibraryDatabase
import com.smartlibrary.data.SyncStatus
import com.smartlibrary.data.api.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = LibraryDatabase.getDatabase(applicationContext)
        val supabase = SupabaseClient.client
        
        val pendingBorrows = db.borrowDao().getPendingBorrows()
        
        var hasError = false
        for (borrow in pendingBorrows) {
            try {
                val supabaseBorrow = mapOf(
                    "book_id" to borrow.bookId,
                    "user_id" to borrow.userId,
                    "borrow_date" to borrow.borrowDate,
                    "return_date" to borrow.returnDate,
                    "status" to borrow.status,
                )
                
                supabase.postgrest.from("borrows").insert(supabaseBorrow)
                
                db.borrowDao().updateBorrow(
                    borrow.copy(
                        syncStatus = SyncStatus.SYNCED,
                    ),
                )
            } catch (_: Exception) {
                hasError = true
            }
        }

        return if (hasError) Result.retry() else Result.success()
    }
}
