package com.example.todomock

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.example.todomock.databinding.ActivityMainBinding
import com.example.todomock.databinding.ItemTaskBinding

class MainActivity : PageActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var store: TaskStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = TaskStore(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        showPage(binding.root)
        binding.tvQuote.text = savedInstanceState?.getString("quote")
            ?: resources.getStringArray(R.array.affirmations).random()
        setupFilters()
        binding.spinnerFilterPriority.setSelection(savedInstanceState?.getInt("priority") ?: 0)
        binding.spinnerFilterDifficulty.setSelection(savedInstanceState?.getInt("difficulty") ?: 0)
        binding.btnAddTask.setOnClickListener { showAddTaskDialog() }
        binding.btnInfo.setOnClickListener { startActivity(Intent(this, AuthorActivity::class.java)) }
        binding.btnSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        binding.btnStats.setOnClickListener { startActivity(Intent(this, StatsActivity::class.java)) }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("priority", binding.spinnerFilterPriority.selectedItemPosition)
        outState.putInt("difficulty", binding.spinnerFilterDifficulty.selectedItemPosition)
        outState.putString("quote", binding.tvQuote.text.toString())
        super.onSaveInstanceState(outState)
    }

    private fun setupFilters() {
        binding.spinnerFilterPriority.adapter = spinnerAdapter(listOf("Все приоритеты") + TaskStore.PRIORITIES)
        binding.spinnerFilterDifficulty.adapter = spinnerAdapter(listOf("Вся сложность") + TaskStore.DIFFICULTIES)
        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                render()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        binding.spinnerFilterPriority.onItemSelectedListener = listener
        binding.spinnerFilterDifficulty.onItemSelectedListener = listener
    }

    private fun render() {
        val tasks = store.all()
        val priority = binding.spinnerFilterPriority.selectedItemPosition
        val difficulty = binding.spinnerFilterDifficulty.selectedItemPosition
        val visible = tasks.filter {
            (priority <= 0 || it.priority == priority - 1) &&
                (difficulty <= 0 || it.difficulty == difficulty - 1)
        }
        binding.tvCounter.text = getString(R.string.done_counter, tasks.count { it.completed }, tasks.size)
        binding.taskList.removeAllViews()
        for (task in visible) {
            val item = ItemTaskBinding.inflate(layoutInflater, binding.taskList, false)
            item.taskTitle.text = task.title
            item.taskMeta.text = getString(
                R.string.task_meta, TaskStore.PRIORITIES[task.priority], TaskStore.DIFFICULTIES[task.difficulty]
            )
            if (task.completed) {
                item.taskTitle.paintFlags = item.taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                item.taskTitle.setTextColor(ContextCompat.getColor(this, R.color.text_done))
            }
            item.taskCheck.setImageResource(if (task.completed) R.drawable.ic_check else R.drawable.ic_circle)
            item.taskCheck.contentDescription = getString(
                if (task.completed) R.string.mark_active else R.string.mark_done, task.title
            )
            item.taskCheck.setOnClickListener {
                store.update(task.id) { it.copy(completed = !it.completed) }
                render()
            }
            item.root.setOnClickListener {
                startActivity(Intent(this, DetailActivity::class.java).putExtra(DetailActivity.TASK_ID, task.id))
            }
            binding.taskList.addView(item.root)
        }
        if (visible.isEmpty()) {
            binding.taskList.addView(TextView(this).apply {
                text = if (tasks.isEmpty()) "Задач пока нет. Новую задачу можно добавить кнопкой «+»."
                       else "По выбранным фильтрам задач нет."
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_done))
                textSize = 15f
            })
        }
    }

    private fun showAddTaskDialog() {
        val padding = (24 * resources.displayMetrics.density).toInt()
        val container = LinearLayout(this).apply { setPadding(padding, padding / 2, padding, 0) }
        val input = EditText(this).apply {
            hint = "Что нужно сделать?"
            isSingleLine = true
            filters = arrayOf(android.text.InputFilter.LengthFilter(120))
        }
        container.addView(input, LinearLayout.LayoutParams(-1, -2))
        val dialog = AlertDialog.Builder(this)
            .setTitle("Новая задача")
            .setView(container)
            .setPositiveButton("Добавить", null)
            .setNegativeButton("Отмена", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = input.text.toString().trim()
                if (title.isEmpty()) {
                    input.error = "Введите название задачи"
                    return@setOnClickListener
                }
                store.add(title)
                binding.spinnerFilterPriority.setSelection(0)
                binding.spinnerFilterDifficulty.setSelection(0)
                render()
                dialog.dismiss()
                binding.scrollView.post { binding.scrollView.fullScroll(View.FOCUS_DOWN) }
            }
        }
        dialog.show()
    }
}

internal fun PageActivity.spinnerAdapter(entries: List<String>): ArrayAdapter<String> =
    ArrayAdapter(this, R.layout.spinner_value, entries).apply {
        setDropDownViewResource(R.layout.spinner_dropdown)
    }
