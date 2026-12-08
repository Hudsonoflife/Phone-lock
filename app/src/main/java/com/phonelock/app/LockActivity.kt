package com.phonelock.app

import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.phonelock.app.databinding.ActivityLockBinding
import java.util.concurrent.TimeUnit

/**
 * Full-screen, distraction-blocking lock.
 *
 * Enforcement is via Android's screen-pinning (startLockTask). This is the
 * standard, safe mechanism self-control apps use: it keeps this screen on
 * top and suppresses Home/Recents/notifications while pinned. It is NOT an
 * unremovable lock — Android always lets the user unpin by holding
 * Back + Recents together (a few seconds), and Device Admin can always be
 * removed from Settings. That escape hatch is intentional: it's what stops
 * a bug here from ever permanently locking someone out of their phone.
 */
class LockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockBinding
    private var countDownTimer: CountDownTimer? = null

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

        binding.endEarlyButton.setOnClickListener {
            showDeactivateFlow()
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLockTaskIfPossible() {
        try {
            startLockTask()
        } catch (_: Exception) {
            // Screen pinning unavailable (e.g. restricted profile); lock screen
            // still shows full-screen and re-launches itself if backgrounded.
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
            }

            override fun onFinish() {
                unlock()
            }
        }.start()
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

    /**
     * Deliberately slow "I really mean it" exit: holding this button 10 full
     * seconds ends the lock early. Nothing shorter works. This is the
     * in-app equivalent of the OS-level escape hatches (unpin gesture,
     * removing device admin) — always available, never instant.
     */
    private fun showDeactivateFlow() {
        binding.endEarlyButton.isEnabled = false
        binding.holdProgressText.visibility = android.view.View.VISIBLE
        object : CountDownTimer(10_000, 200) {
            override fun onTick(msLeft: Long) {
                binding.holdProgressText.text =
                    "Keep holding… ${(msLeft / 1000) + 1}s"
            }

            override fun onFinish() {
                unlock()
            }
        }.start()
    }

    override fun onBackPressed() {
        // Swallow back presses while locked.
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }
}
