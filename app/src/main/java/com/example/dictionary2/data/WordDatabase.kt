package com.example.dictionary2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [WordEntity::class], version = 1, exportSchema = false)
abstract class  WordDatabase : RoomDatabase() {

    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: WordDatabase? = null

        fun getDatabase(context: Context): WordDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WordDatabase::class.java,
                    "word_db"
                )
                    // 🔹 Nếu thay đổi cấu trúc DB mà chưa có Migration, tránh crash app
                    .fallbackToDestructiveMigration()
                    // 🔹 (Tùy chọn) Dùng allowMainThreadQueries() chỉ khi debug, KHÔNG nên bật cho sản phẩm thật
                    // .allowMainThreadQueries()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
