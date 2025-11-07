package com.example.dictionary2.network

data class WordResponse(
    val word: String? = null,
    val phonetic: String? = null,
    val phonetics: List<Phonetic>? = emptyList(),
    val origin: String? = null,
    val meanings: List<Meaning>? = emptyList()
)

data class Phonetic(
    val text: String? = null,
    val audio: String? = null
)

data class Meaning(
    val partOfSpeech: String? = null,
    val definitions: List<Definition>? = emptyList(),
    val synonyms: List<String>? = emptyList(),
    val antonyms: List<String>? = emptyList()
)

data class Definition(
    val definition: String? = null,
    val example: String? = null,
    val synonyms: List<String>? = emptyList(),
    val antonyms: List<String>? = emptyList()
)
