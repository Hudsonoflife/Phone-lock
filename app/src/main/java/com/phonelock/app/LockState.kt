package com.phonelock.app

import android.content.Context

/**
 * Tiny wrapper around SharedPreferences holding:
 *  - whether a lock is currently active, and when it ends
 *  - the next scheduled lock time (set by the user for "tomorrow")
 */
object LockState {
    private const val PREFS = "phonelock_prefs"
    private const val KEY_LOCK_END_AT = "lock_end_at"       // epoch millis, 0 = not locked
    private const val KEY_NEXT_LOCK_AT = "next_lock_at"     // epoch millis, 0 = none scheduled
    private const val KEY_LOCK_DURATION_MIN = "lock_duration_min"

    fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isLockActive(context: Context): Boolean {
        val endAt = prefs(context).getLong(KEY_LOCK_END_AT, 0L)
        return endAt > System.currentTimeMillis()
    }

    fun lockEndAt(context: Context): Long = prefs(context).getLong(KEY_LOCK_END_AT, 0L)

    fun startLock(context: Context, durationMinutes: Int) {
        val endAt = System.currentTimeMillis() + durationMinutes * 60_000L
        prefs(context).edit()
            .putLong(KEY_LOCK_END_AT, endAt)
            .putInt(KEY_LOCK_DURATION_MIN, durationMinutes)
            .apply()
    }

    fun clearActiveLock(context: Context) {
        prefs(context).edit().putLong(KEY_LOCK_END_AT, 0L).apply()
    }

    fun setNextLockAt(context: Context, epochMillis: Long) {
        prefs(context).edit().putLong(KEY_NEXT_LOCK_AT, epochMillis).apply()
    }

    fun nextLockAt(context: Context): Long = prefs(context).getLong(KEY_NEXT_LOCK_AT, 0L)

    fun clearNextLock(context: Context) {
        prefs(context).edit().putLong(KEY_NEXT_LOCK_AT, 0L).apply()
    }

    fun lastDurationMinutes(context: Context): Int =
        prefs(context).getInt(KEY_LOCK_DURATION_MIN, 120)
}
