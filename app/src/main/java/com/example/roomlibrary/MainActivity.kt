package com.example.roomlibrary

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.roomlibrary.console.Console
import com.example.roomlibrary.console.TestScript
import com.example.roomlibrary.data.AppDatabase

class MainActivity : Activity() {
    private val screenScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var database: AppDatabase
    private lateinit var statusText: TextView
    private lateinit var runButton: Button
    private lateinit var resetButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database = AppDatabase.getInstance(applicationContext)
        createInterface()
        initializeDatabase()
    }

    private fun createInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(40), dp(24), dp(24))
        }

        val title = TextView(this).apply {
            text = "Room: Библиотека"
            textSize = 25f
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "Практическая работа. Вариант 1.\n" +
                "Результаты команд выводятся в Logcat с тегом ROOM_LAB."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(24))
        }

        statusText = TextView(this).apply {
            text = "Подключение к базе данных..."
            textSize = 16f
            gravity = Gravity.CENTER
        }

        runButton = Button(this).apply {
            text = "Запустить сценарий"
            isEnabled = false
            setOnClickListener { runScenario() }
        }

        resetButton = Button(this).apply {
            text = "Очистить базу данных"
            isEnabled = false
            setOnClickListener { resetDatabase() }
        }

        root.addView(title, matchWidth())
        root.addView(description, matchWidth())
        root.addView(statusText, matchWidth())
        root.addView(runButton, matchWidth().apply { topMargin = dp(24) })
        root.addView(resetButton, matchWidth().apply { topMargin = dp(8) })
        setContentView(root)
    }

    private fun initializeDatabase() {
        screenScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    database.openHelper.writableDatabase
                }
                statusText.text = "База данных подключена.\nМожно открыть Database Inspector."
                runButton.isEnabled = true
                resetButton.isEnabled = true
            } catch (e: Exception) {
                statusText.text = "Ошибка подключения: ${e.message}"
            }
        }
    }

    private fun runScenario() {
        runButton.isEnabled = false
        resetButton.isEnabled = false
        statusText.text = "Выполнение команд..."

        screenScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    Console(database).run(TestScript.commands)
                }
                statusText.text = "Сценарий выполнен.\nПроверьте результаты в Logcat."
                Toast.makeText(this@MainActivity, "Проверка завершена", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                statusText.text = "Ошибка: ${e.message}"
            } finally {
                runButton.isEnabled = true
                resetButton.isEnabled = true
            }
        }
    }

    private fun resetDatabase() {
        runButton.isEnabled = false
        resetButton.isEnabled = false
        statusText.text = "Очистка базы данных..."

        screenScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    database.clearAllTables()
                    database.openHelper.writableDatabase.execSQL("DELETE FROM sqlite_sequence")
                }
                statusText.text = "База очищена.\nМожно запускать сценарий заново."
            } catch (e: Exception) {
                statusText.text = "Ошибка: ${e.message}"
            } finally {
                runButton.isEnabled = true
                resetButton.isEnabled = true
            }
        }
    }

    private fun matchWidth(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        screenScope.cancel()
        super.onDestroy()
    }
}
