package com.example.todomock

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class ToDoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(Appearance(this).mode)
    }
}

class Appearance(context: Context) {
    private val prefs = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)

    var mode: Int
        get() = prefs.getInt("mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) {
            prefs.edit().putInt("mode", value).apply()
            AppCompatDelegate.setDefaultNightMode(value)
        }

    var accent: Int
        get() = prefs.getInt("accent", 0).coerceIn(0, themes.lastIndex)
        set(value) { prefs.edit().putInt("accent", value).apply() }

    val theme: Int get() = themes[accent]

    companion object {
        private val themes = intArrayOf(
            R.style.Theme_ToDoMock,
            R.style.Theme_ToDoMock_Green,
            R.style.Theme_ToDoMock_Red,
            R.style.Theme_ToDoMock_Purple
        )
    }
}

abstract class PageActivity : AppCompatActivity() {
    private var themeAtCreation = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        themeAtCreation = Appearance(this).theme
        setTheme(themeAtCreation)
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        if (themeAtCreation != Appearance(this).theme) recreate()
    }

    protected fun showPage(view: View) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(view)
        val dark = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark

        val left = view.paddingLeft
        val top = view.paddingTop
        val right = view.paddingRight
        val bottom = view.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(view) { root, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            root.updatePadding(left + bars.left, top + bars.top, right + bars.right,
                bottom + maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        ViewCompat.requestApplyInsets(view)
    }
}
