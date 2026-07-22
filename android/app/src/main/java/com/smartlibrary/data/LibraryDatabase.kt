package com.smartlibrary.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.smartlibrary.data.entity.Book
import com.smartlibrary.data.dao.BookDao
import com.smartlibrary.data.entity.Category
import com.smartlibrary.data.dao.CategoryDao
import com.smartlibrary.data.entity.User
import com.smartlibrary.data.dao.UserDao
import com.smartlibrary.data.entity.BorrowEntity
import com.smartlibrary.data.dao.BorrowDao

@Database(entities = [Book::class, Category::class, User::class, BorrowEntity::class], version = 6, exportSchema = false)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun categoryDao(): CategoryDao
    abstract fun userDao(): UserDao
    abstract fun borrowDao(): BorrowDao

    companion object {
        @Volatile
        private var INSTANCE: LibraryDatabase? = null

        fun getDatabase(context: Context): LibraryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LibraryDatabase::class.java,
                    "library_database",
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
