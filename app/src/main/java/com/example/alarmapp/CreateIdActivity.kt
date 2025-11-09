package com.example.alarmapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import io.github.jan.supabase.postgrest.postgrest

class CreateIdActivity : AppCompatActivity() {

    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_id)

        val edit = findViewById<EditText>(R.id.editDesiredId)
        val btnGen = findViewById<Button>(R.id.btnGenerate)
        val btnSave = findViewById<Button>(R.id.btnSaveId)

        btnGen.setOnClickListener {
            edit.setText(generateRandomId())
        }

        btnSave.setOnClickListener {
            val newId = edit.text.toString().trim()
            if (newId.isEmpty()) {
                Toast.makeText(this, "ID를 입력하세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            scope.launch {
                try {
                    Supa.client.postgrest["alarmapp"].insert(
                        mapOf("user_id" to newId, "ring" to false)
                    )
                    Prefs.setId(this@CreateIdActivity, newId)
                    startActivity(Intent(this@CreateIdActivity, MainActivity::class.java))
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@CreateIdActivity, "등록 실패: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun generateRandomId(): String {
        val letters = ('a'..'z').shuffled().take(3).joinToString("")
        val numbers = (1000..9999).random()
        return "$letters-$numbers"
    }
}
