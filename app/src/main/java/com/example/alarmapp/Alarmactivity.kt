package com.example.alarmapp

import android.app.KeyguardManager
import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class AlarmActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. 화면 켜기 + 잠금 해제
        turnOnScreenAndDismissKeyguard()

        setContentView(R.layout.activity_alarm)

        // 2. 알람 소리 재생 (res/raw/alarm.mp3 필요)
        startAlarmSound()

        // 3. 끄기 버튼
        findViewById<Button>(R.id.btnStop).setOnClickListener {
            stopAlarmAndFinish()
        }
    }

    private fun turnOnScreenAndDismissKeyguard() {
        // Wake Lock (화면 강제 켜기)
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
            "AlarmApp::WakeLock"
        )
        wakeLock?.acquire(10 * 60 * 1000L) // 10분 유지

        // 잠금 화면 위에 표시 + 키가드 해제
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }

    private fun startAlarmSound() {
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.alarm) // res/raw/alarm.mp3
            mediaPlayer?.isLooping = true
            mediaPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopAlarmAndFinish() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null

        wakeLock?.release()
        finish()
    }

    override fun onDestroy() {
        stopAlarmAndFinish()
        super.onDestroy()
    }
}