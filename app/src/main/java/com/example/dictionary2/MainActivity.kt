package com.example.dictionary2

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dictionary2.databinding.ActivityMainBinding
import com.example.dictionary2.ui.WordListFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(binding.fragmentContainer.id, WordListFragment())
                .commit()
        }
    }
}
