package com.example.alarmapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.*
import io.github.jan.supabase.realtime.PostgresAction.Update

class MainActivity : AppCompatActivity() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var channel: RealtimeChannel? = null
    private lateinit var myId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val saved = Prefs.getId(this)
        if (saved == null) {
            startActivity(Intent(this, CreateIdActivity::class.java))
            finish()
            return
        }
        myId = saved

        setContentView(R.layout.activity_main)
        findViewById<TextView>(R.id.txtMyId).text = "내 ID: $myId"

        val editTarget = findViewById<EditText>(R.id.editTargetId)
        findViewById<Button>(R.id.btnRing).setOnClickListener {
            val target = editTarget.text.toString().trim()
            if (target.isEmpty()) {
                Toast.makeText(this, "상대 ID를 입력하세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            scope.launch {
                try {
                    Supa.client.postgrest["alarmapp"]
                        .update(mapOf("ring" to true)) {
                            eq("user_id", target)
                        }
                    Toast.makeText(this@MainActivity, "알람 전송 완료!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "전송 실패: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        subscribeToMyRow()
    }

    private fun subscribeToMyRow() {
        val client = Supa.client

        // 1.3.1: createChannel + 전체 테이블 구독
        channel = client.realtime.createChannel("public:alarmapp")

        // filter 파라미터 없음 → 전체 UPDATE 감지
        val flow = channel!!.postgresChangeFlow<Update>(schema = "public")

        scope.launch {
            flow.collect { change ->
                val record = change.record
                val userId = record["user_id"] as? String
                val ring = record["ring"] as? Boolean ?: false

                // 내 ID만 처리
                if (userId == myId && ring) {
                    startActivity(Intent(this@MainActivity, AlarmActivity::class.java))

                    withContext(Dispatchers.IO) {
                        try {
                            Supa.client.postgrest["alarmapp"]
                                .update(mapOf("ring" to false)) {
                                    eq("user_id", myId)
                                }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        }

        scope.launch {
            try {
                channel?.join()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        scope.launch { channel?.leave() }
        scope.cancel()
        super.onDestroy()
    }
}