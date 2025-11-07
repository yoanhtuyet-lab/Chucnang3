package com.example.dictionary2.data

import androidx.room.*

@Dao
interface WordDao {

    @Query("SELECT * FROM words ORDER BY word ASC")
    suspend fun getAll(): List<WordEntity>

    @Query("SELECT * FROM words WHERE status = :status ORDER BY word ASC")
    suspend fun getByStatus(status: String): List<WordEntity>

    @Query("SELECT * FROM words WHERE topic = :topic ORDER BY word ASC")
    suspend fun getByTopic(topic: String): List<WordEntity>

    // ✅ Thêm hàm này để kiểm tra từ đã tồn tại chưa
    @Query("SELECT * FROM words WHERE word = :word LIMIT 1")
    suspend fun getByWord(word: String): WordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(word: WordEntity)

    @Update
    suspend fun update(word: WordEntity)

    @Query("DELETE FROM words")
    suspend fun deleteAll()
}
