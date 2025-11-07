package com.example.dictionary2.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "word")
    val word: String,

    @ColumnInfo(name = "meaning")
    val meaning: String? = null,

    @ColumnInfo(name = "example")
    val example: String? = null,

    @ColumnInfo(name = "phonetic")
    val phonetic: String? = null,

    @ColumnInfo(name = "source")
    val source: String? = null,

    @ColumnInfo(name = "status")
    val status: String = "Chưa học", // Trạng thái học mặc định

    @ColumnInfo(name = "topic")
    val topic: String = "Khác"       // Chủ đề mặc định
)
