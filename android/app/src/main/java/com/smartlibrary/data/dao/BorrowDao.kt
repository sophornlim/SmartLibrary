package com.smartlibrary.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartlibrary.data.entity.BorrowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BorrowDao {
    @Query("SELECT * FROM borrows")
    fun getAllBorrows(): Flow<List<BorrowEntity>>

    @Query("SELECT * FROM borrows WHERE syncStatus = 'PENDING_INSERT'")
    suspend fun getPendingBorrows(): List<BorrowEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBorrow(borrow: BorrowEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBorrows(borrows: List<BorrowEntity>)

    @Update
    suspend fun updateBorrow(borrow: BorrowEntity)

    @Query("DELETE FROM borrows WHERE localId = :localId")
    suspend fun deleteBorrow(localId: Long)

    @Query("DELETE FROM borrows")
    suspend fun deleteAllBorrows()
}
