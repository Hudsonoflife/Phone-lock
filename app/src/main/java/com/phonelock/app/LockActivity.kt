package com.phonelock.app

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.phonelock.app.databinding.ActivityLockBinding
import java.util.concurrent.TimeUnit

class LockActivity : AppCompatActivity() {

    companion object {
        private const val EARLY_EXIT_UNLOCKS_AFTER_MS = 60 * 60 * 1000L
        private const val HOLD_TO_EXIT_MS = 10 * 60 * 1000L
    }

    private lateinit var binding: ActivityLockBinding
    private var countDownTimer: CountDownTimer? = null
    private var holdTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )

        if (!LockState.isLockActive(this)) {
            finish()
            return
        }

        startLockTaskIfPossible()
        startCountdown()
        updateEarlyExitVisibility()

        binding.endEarlyButton.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startHoldTimer()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    cancelHoldTimer()
                    true
                }
                else -> false
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLockTaskIfPossible() {
        try {
            startLockTask()
        } catch (_: Exception) {
        }
    }

    private fun startCountdown() {
        val remaining = LockState.lockEndAt(this) - System.currentTimeMillis()
        if (remaining <= 0) {
            unlock()
            return
        }
        countDownTimer = object : CountDownTimer(remaining, 1000) {
            override fun onTick(msLeft: Long) {
                val h = TimeUnit.MILLISECONDS.toHours(msLeft)
                val m = TimeUnit.MILLISECONDS.toMinutes(msLeft) % 60
                val s = TimeUnit.MILLISECONDS.toSeconds(msLeft) % 60
                binding.countdownText.text = String.format("%02d:%02d:%02d", h, m, s)
                updateEarlyExitVisibility()
            }

            override fun onFinish() {
                unlock()
            }
        }.start()
    }

    private fun updateEarlyExitVisibility() {
        val startedAt = LockState.lockStartAt(this)
        val elapsed = System.currentTimeMillis() - startedAt
        val unlocked = elapsed >= EARLY_EXIT_UNLOCKS_AFTER_MS

        if (unlocked) {
            if (binding.endEarlyButton.visibility != View.VISIBLE) {
                binding.endEarlyButton.visibility = View.VISIBLE
            }
        } else {
            binding.endEarlyButton.visibility = View.GONE
            binding.holdProgressText.visibility = View.GONE
        }
    }

    private fun unlock() {
        LockState.clearActiveLock(this)
        try {
            stopLockTask()
        } catch (_: Exception) {
        }
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun startHoldTimer() {
        if (holdTimer != null) return
        binding.holdProgressText.visibility = View.VISIBLE
        holdTimer = object : CountDownTimer(HOLD_TO_EXIT_MS, 1000) {
            override fun onTick(msLeft: Long) {
                val m = TimeUnit.MILLISECONDS.toMinutes(msLeft)
                val s = TimeUnit.MILLISECONDS.toSeconds(msLeft) % 60
                binding.holdProgressText.text =
                    String.format("Keep holding… %02d:%02d", m, s)
            }

            override fun onFinish() {
                holdTimer = null
                unlock()
            }
        }.start()
    }

    private fun cancelHoldTimer() {
        holdTimer?.cancel()
        holdTimer = null
        binding.holdProgressText.visibility = View.GONE
    }

    override fun onBackPressed() {
    }

    override fun onPause() {
        super.onPause()
        cancelHoldTimer()
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        holdTimer?.cancel()
        super.onDestroy()
    }
}
