package com.example.todomock

import android.os.Bundle
import com.example.todomock.databinding.ActivityAuthorBinding

class AuthorActivity : PageActivity() {

    private lateinit var binding: ActivityAuthorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthorBinding.inflate(layoutInflater)
        showPage(binding.root)

        // Верхняя кнопка "Назад" (стрелочка)
        binding.btnBack.setOnClickListener { finish() }

        // Нижняя кнопка "Назад"
        binding.btnBackBottom.setOnClickListener { finish() }
    }
}