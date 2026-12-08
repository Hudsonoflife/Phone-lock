package com.phonelock.app

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent

class PhoneLockDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        // Shown to the user when they try to turn off device admin in Settings.
        return "Turning this off will end any active lock early. Are you sure?"
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        LockState.clearActiveLock(context)
    }
}
