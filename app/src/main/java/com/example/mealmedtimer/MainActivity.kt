package com.example.mealmedtimer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If alarm is currently ringing, go directly to the big stop button
        if (AlarmSoundService.isRinging) {
            startActivity(Intent(this, AlarmActivity::class.java))
            finish()
            return
        }

        // Request notification permission once on Android 13+ (needed for full-screen alarm)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            }
        }

        // Show visual confirmation (Plate + Checkmark) with zero text
        val root = FrameLayout(this).apply {
            setBackgroundColor(0xFFFFF8E7.toInt())
        }
        val icon = ImageView(this).apply {
            setImageResource(R.drawable.ic_food_confirm)
        }
        val params = FrameLayout.LayoutParams(650, 650, Gravity.CENTER)
        root.addView(icon, params)
        setContentView(root)

        // Schedule the 30-minute countdown immediately on tap
        AlarmScheduler.schedule30MinAlarm(this)

        // Give a gentle tactile + audio confirmation so the user knows the tap worked
        playGentleTapFeedback()

        // Automatically close the screen after 1.3 seconds so the user does nothing else
        Handler(Looper.getMainLooper()).postDelayed({
            finishAndRemoveTask()
        }, 1300)
    }

    private fun playGentleTapFeedback() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))

            val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 180)
            Handler(Looper.getMainLooper()).postDelayed({ toneGen.release() }, 300)
        } catch (_: Exception) {
        }
    }
}
