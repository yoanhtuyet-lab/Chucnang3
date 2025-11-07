package com.example.dictionary2.ui

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.dictionary2.data.WordEntity
import com.example.dictionary2.databinding.ItemWordBinding

class WordAdapter(
    private val onStatusChange: (WordEntity, String) -> Unit
) : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {

    private val words = mutableListOf<WordEntity>()

    fun submitList(list: List<WordEntity>) {
        words.clear()
        words.addAll(list)
        Log.d("ADAPTER_DEBUG", "📘 Adapter received ${list.size} words:")
        list.forEach { Log.d("ADAPTER_DEBUG", "🔹 ${it.word} (${it.status})") }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val binding = ItemWordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val word = words[position]
        Log.d("ADAPTER_DEBUG", "🧩 Binding word: ${word.word}")
        holder.bind(word)
    }

    override fun getItemCount(): Int = words.size

    inner class WordViewHolder(private val binding: ItemWordBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(word: WordEntity) {
            binding.txtWord.text = word.word
            binding.txtPhonetic.text = word.phonetic ?: "(Không có phiên âm)"
            binding.txtMeaning.text = word.meaning ?: "(Chưa có nghĩa)"
            binding.txtExample.text =
                if (!word.example.isNullOrEmpty()) "Example: ${word.example}"
                else "Example: (Không có ví dụ)"
            binding.txtStatus.text = "Trạng thái: ${word.status}"

            // Nút "Đã học"
            binding.btnMarkLearned.setOnClickListener {
                onStatusChange(word, "Đã học")
                Toast.makeText(
                    binding.root.context,
                    "✅ Đã thêm từ '${word.word}' vào Đã học",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // Nút "Cần ôn lại"
            binding.btnNeedReview.setOnClickListener {
                onStatusChange(word, "Cần ôn lại")
                Toast.makeText(
                    binding.root.context,
                    "🔁 Đã thêm từ '${word.word}' vào Cần ôn lại",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
