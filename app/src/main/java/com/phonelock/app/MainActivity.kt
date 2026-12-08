package com.phonelock.app

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.TimePicker
import androidx.appcompat.app.AppCompatActivity
import com.phonelock.app.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        devicePolicyManager = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, PhoneLockDeviceAdminReceiver::class.java)

        binding.enableAdminButton.setOnClickListener { requestDeviceAdmin() }

        binding.lockNowButton.setOnClickListener {
            LockState.startLock(this, 120) // 2 hours
            startActivity(Intent(this, LockActivity::class.java))
        }

        binding.scheduleButton.setOnClickListener {
            val hour = binding.timePicker.hour
            val minute = binding.timePicker.minute
            scheduleTomorrow(hour, minute)
        }

        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
        if (LockState.isLockActive(this)) {
            startActivity(Intent(this, LockActivity::class.java))
        }
    }

    private fun requestDeviceAdmin() {
        if (!devicePolicyManager.isAdminActive(adminComponent)) {
            val intent = Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                putExtra(
                    android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "Needed so the lock screen can't be swiped away or uninstalled instantly."
                )
            }
            startActivity(intent)
        }
    }

    private fun scheduleTomorrow(hour: Int, minute: Int) {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }
        Scheduler.scheduleLockAt(this, cal.timeInMillis)
        refreshStatus()
    }

    private fun refreshStatus() {
        val admin = devicePolicyManager.isAdminActive(adminComponent)
        binding.enableAdminButton.text =
            if (admin) "Device admin: ON" else "Enable device admin"
        binding.enableAdminButton.isEnabled = !admin

        val nextLockAt = LockState.nextLockAt(this)
        binding.nextLockText.text = if (nextLockAt > System.currentTimeMillis()) {
            val fmt = SimpleDateFormat("EEE MMM d, h:mm a", Locale.getDefault())
            "Next lock scheduled: ${fmt.format(java.util.Date(nextLockAt))}"
        } else {
            "No lock scheduled"
        }
    }
}
