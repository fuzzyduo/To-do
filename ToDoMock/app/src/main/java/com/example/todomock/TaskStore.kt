package com.example.todomock

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Task(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val priority: Int = 0,
    val difficulty: Int = 0
)

class TaskStore(context: Context) {
    private val prefs = context.getSharedPreferences("tasks_data", Context.MODE_PRIVATE)

    fun all(): List<Task> {
        val saved = prefs.getString("tasks", null)
        if (saved == null) {
            val samples = listOf("Купить продукты", "Сделать зарядку", "Прочитать 20 страниц")
                .mapIndexed { i, title ->
                    Task(
                        "starter-$i", title,
                        priority = prefs.getInt("priority_$i", 0).coerceIn(PRIORITIES.indices),
                        difficulty = prefs.getInt("difficulty_$i", 0).coerceIn(DIFFICULTIES.indices)
                    )
                }
            save(samples)
            return samples
        }
        return runCatching {
            val rows = JSONArray(saved)
            (0 until rows.length()).mapNotNull { i ->
                val item = rows.optJSONObject(i) ?: return@mapNotNull null
                val id = item.optString("id")
                val title = item.optString("title")
                if (id.isBlank() || title.isBlank()) return@mapNotNull null
                Task(id, title, item.optBoolean("completed"),
                    item.optInt("priority").coerceIn(PRIORITIES.indices),
                    item.optInt("difficulty").coerceIn(DIFFICULTIES.indices))
            }
        }.getOrDefault(emptyList())
    }

    fun add(title: String) {
        save(all() + Task(UUID.randomUUID().toString(), title.trim()))
    }

    fun update(id: String, change: (Task) -> Task) {
        save(all().map { if (it.id == id) change(it) else it })
    }

    fun delete(id: String) {
        save(all().filterNot { it.id == id })
    }

    private fun save(tasks: List<Task>) {
        val rows = JSONArray()
        for (task in tasks) {
            rows.put(JSONObject()
                .put("id", task.id)
                .put("title", task.title)
                .put("completed", task.completed)
                .put("priority", task.priority)
                .put("difficulty", task.difficulty))
        }
        prefs.edit().putString("tasks", rows.toString()).apply()
    }

    companion object {
        val PRIORITIES = listOf("Обычная", "Срочная", "Низкая")
        val DIFFICULTIES = listOf("Средняя", "Лёгкая", "Сложная")
    }
}
