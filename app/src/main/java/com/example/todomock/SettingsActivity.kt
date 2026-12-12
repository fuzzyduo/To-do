package com.example.todomock

import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import com.example.todomock.databinding.ActivitySettingsBinding

class SettingsActivity : PageActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySettingsBinding.inflate(layoutInflater)
        showPage(binding.root)
        val appearance = Appearance(this)
        binding.btnBack.setOnClickListener { finish() }
        binding.themeGroup.check(when (appearance.mode) {
            AppCompatDelegate.MODE_NIGHT_NO -> R.id.themeLight
            AppCompatDelegate.MODE_NIGHT_YES -> R.id.themeDark
            else -> R.id.themeSystem
        })
        binding.themeGroup.setOnCheckedChangeListener { _, id ->
            appearance.mode = when (id) {
                R.id.themeLight -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.themeDark -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        }
        val accents = listOf(binding.colorBlue, binding.colorGreen, binding.colorRed, binding.colorPurple)
        binding.accentGroup.check(accents[appearance.accent].id)
        binding.accentGroup.setOnCheckedChangeListener { _, id ->
            val index = accents.indexOfFirst { it.id == id }
            if (index >= 0 && index != appearance.accent) {
                appearance.accent = index
                recreate()
            }
        }
    }
}
