package com.phonelock.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Re-arms the lock after a reboot:
 *  - if a lock was active and hasn't expired yet, re-show the lock screen
 *  - re-schedules the next pending alarm (AlarmManager alarms don't survive reboot)
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        if (LockState.isLockActive(context)) {
            val lockIntent = Intent(context, LockActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            context.startActivity(lockIntent)
        }

        val nextLockAt = LockState.nextLockAt(context)
        if (nextLockAt > System.currentTimeMillis()) {
            Scheduler.scheduleLockAt(context, nextLockAt)
        }
    }
}
