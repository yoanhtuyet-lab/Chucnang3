package com.example.dictionary2.ui

import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dictionary2.data.WordDatabase
import com.example.dictionary2.data.WordEntity
import com.example.dictionary2.databinding.FragmentWordListBinding
import com.example.dictionary2.network.RetrofitInstance
import kotlinx.coroutines.launch
import java.io.File

class WordListFragment : Fragment() {
    private lateinit var binding: FragmentWordListBinding
    private lateinit var adapter: WordAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentWordListBinding.inflate(inflater, container, false)
        adapter = WordAdapter { word, newStatus ->
            lifecycleScope.launch {
                val dao = WordDatabase.getDatabase(requireContext()).wordDao()
                dao.update(word.copy(status = newStatus))
                loadWords()
            }
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        loadWords()
        setupSearch()
        setupFilters()

        return binding.root
    }

    private fun setupSearch() {
        binding.searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) fetchWordFromApi(query)
                return true
            }
            override fun onQueryTextChange(newText: String?) = false
        })
    }

    private fun setupFilters() {
        val dao = WordDatabase.getDatabase(requireContext()).wordDao()

        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            lifecycleScope.launch {
                val id = checkedIds.firstOrNull()
                val words = when (id) {
                    binding.chipNotLearned.id -> dao.getByStatus("Chưa học")
                    binding.chipLearning.id -> dao.getByStatus("Đang học")
                    binding.chipLearned.id -> dao.getByStatus("Đã học")
                    binding.chipReview.id -> dao.getByStatus("Cần ôn lại")
                    else -> dao.getAll()
                }
                adapter.submitList(words)
            }
        }
    }

    private fun loadWords() {
        lifecycleScope.launch {
            val dao = WordDatabase.getDatabase(requireContext()).wordDao()
            val words = dao.getAll()
            Log.d("DB_CHECK", "📘 Loaded words from DB: ${words.size}")
            words.forEach { Log.d("DB_CONTENT", "🔹 ${it.word} (${it.status})") }
            adapter.submitList(words)
        }
    }

    private fun fetchWordFromApi(word: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getWord(word.trim())
                if (response.isSuccessful) {
                    val data = response.body()
                    Log.d("API_RESPONSE", "✅ Raw response for '$word': ${data.toString()}")

                    if (data.isNullOrEmpty()) {
                        Toast.makeText(requireContext(), "Không tìm thấy từ '$word'!", Toast.LENGTH_SHORT).show()
                        Log.w("API_RESPONSE", "⚠️ No result for '$word'")
                        return@launch
                    }

                    val first = data.firstOrNull()
                    val dao = WordDatabase.getDatabase(requireContext()).wordDao()

                    val meaning = first?.meanings?.firstOrNull()?.definitions?.firstOrNull()?.definition
                    val example = first?.meanings?.firstOrNull()?.definitions?.firstOrNull()?.example
                    val phonetic = first?.phonetic ?: first?.phonetics?.firstOrNull()?.text

                    val entity = WordEntity(
                        word = first?.word ?: word,
                        meaning = meaning ?: "(Không có nghĩa)",
                        example = example,
                        phonetic = phonetic,
                        source = "FreeAPI",
                        status = "Chưa học"
                    )

                    // Nếu từ đã tồn tại thì cập nhật lại (thay vì insert trùng)
                    val existing = dao.getByWord(word)
                    if (existing == null) {
                        dao.insert(entity)
                        Toast.makeText(requireContext(), "Đã thêm từ '${word}' vào danh sách!", Toast.LENGTH_SHORT).show()
                        Log.d("DB_INSERT", "✅ Inserted new word: ${word}")
                    } else {
                        dao.update(entity.copy(id = existing.id))
                        Toast.makeText(requireContext(), "Cập nhật lại thông tin từ '${word}'", Toast.LENGTH_SHORT).show()
                        Log.d("DB_UPDATE", "🔁 Updated existing word: ${word}")
                    }

                    loadWords()
                } else {
                    Log.e("API_ERROR", "❌ Failed: ${response.code()} - ${response.message()}")
                    Toast.makeText(requireContext(), "Không thể tìm từ '${word}' (${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("API_EXCEPTION", "🚨 Error fetching '$word': ${e.localizedMessage}", e)
                Toast.makeText(requireContext(), "Lỗi khi tải '${word}'!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun exportAllWords() {
        lifecycleScope.launch {
            val dao = WordDatabase.getDatabase(requireContext()).wordDao()
            val allWords = dao.getAll()
            if (allWords.isEmpty()) {
                Log.d("EXPORT", "Không có từ nào trong database.")
                return@launch
            }

            val file = File(requireContext().getExternalFilesDir(null), "all_words.txt")
            file.printWriter().use { out ->
                allWords.forEach { word ->
                    out.println("${word.word} - ${word.meaning ?: "N/A"}")
                }
            }

            Log.d("EXPORT", "✅ Đã lưu danh sách từ vào: ${file.absolutePath}")
            Toast.makeText(requireContext(), "Đã xuất tất cả từ vào file all_words.txt", Toast.LENGTH_SHORT).show()
        }
    }
}
