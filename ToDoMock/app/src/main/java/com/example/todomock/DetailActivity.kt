package com.example.todomock

import android.graphics.Paint
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.example.todomock.databinding.ActivityDetailBinding

class DetailActivity : PageActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var store: TaskStore
    private lateinit var task: Task

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = TaskStore(this)
        val id = intent.getStringExtra(TASK_ID)
        task = store.all().firstOrNull { it.id == id } ?: run { finish(); return }
        binding = ActivityDetailBinding.inflate(layoutInflater)
        showPage(binding.root)
        binding.tvDetailTitle.text = task.title
        binding.editTitle.setText(task.title)
        binding.spinnerPriority.adapter = spinnerAdapter(TaskStore.PRIORITIES)
        binding.spinnerDifficulty.adapter = spinnerAdapter(TaskStore.DIFFICULTIES)
        binding.spinnerPriority.setSelection(task.priority)
        binding.spinnerDifficulty.setSelection(task.difficulty)
        updateDoneUI()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSave.setOnClickListener {
            val title = binding.editTitle.text.toString().trim()
            if (title.isEmpty()) {
                binding.editTitle.error = "Введите название задачи"
                return@setOnClickListener
            }
            store.update(task.id) {
                it.copy(title = title, priority = binding.spinnerPriority.selectedItemPosition,
                    difficulty = binding.spinnerDifficulty.selectedItemPosition)
            }
            finish()
        }
        binding.btnToggleDone.setOnClickListener {
            task = task.copy(completed = !task.completed)
            store.update(task.id) { it.copy(completed = task.completed) }
            updateDoneUI()
        }
        binding.btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Удалить задачу?")
                .setMessage(task.title)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить") { _, _ -> store.delete(task.id); finish() }
                .show()
        }
    }

    private fun updateDoneUI() {
        val title = binding.tvDetailTitle
        val flag = Paint.STRIKE_THRU_TEXT_FLAG
        title.paintFlags = if (task.completed) title.paintFlags or flag else title.paintFlags and flag.inv()
        title.setTextColor(ContextCompat.getColor(this, if (task.completed) R.color.text_done else R.color.text_primary))
        binding.btnToggleDone.text = if (task.completed) "Вернуть в работу" else "Отметить выполненной"
    }

    companion object {
        const val TASK_ID = "task_id"
    }
}
