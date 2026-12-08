package com.phonelock.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Fired by AlarmManager at the user's scheduled "lock tomorrow" time.
 * Starts the actual lock, then launches the lock screen.
 */
class LockAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        LockState.clearNextLock(context)
        val duration = LockState.lastDurationMinutes(context)
        LockState.startLock(context, duration)

        val lockIntent = Intent(context, LockActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        context.startActivity(lockIntent)
    }
}
