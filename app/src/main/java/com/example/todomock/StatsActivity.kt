package com.example.todomock

import android.os.Bundle
import androidx.core.view.isVisible
import com.example.todomock.databinding.ActivityStatsBinding

class StatsActivity : PageActivity() {

    private lateinit var binding: ActivityStatsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatsBinding.inflate(layoutInflater)
        showPage(binding.root)

        val tasks = TaskStore(this).all()
        val doneCount = tasks.count { it.completed }
        val totalTasks = tasks.size

        val leftCount = totalTasks - doneCount

        // Считаем проценты (защита от деления на 0)
        val percent = if (totalTasks > 0) (doneCount.toFloat() / totalTasks * 100).toInt() else 0

        binding.tvPercent.text = "$percent%"
        binding.tvDoneCount.text = "Выполнено: $doneCount из $totalTasks"
        binding.tvLeftCount.text = "Осталось: $leftCount"

        // Логика достижений
        binding.achieveFirstTask.isVisible = doneCount >= 1
        binding.achieveHalfWay.isVisible = totalTasks > 0 && doneCount >= (totalTasks / 2.0)
        binding.achieveAllTasks.isVisible = (doneCount == totalTasks && totalTasks > 0)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnReturn.setOnClickListener { finish() }
    }
}