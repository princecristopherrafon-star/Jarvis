
package com.prince.jarvis

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

class BatteryAndStatusMonitor(
    private val context: Context,
    private val onStatusChanged: (String) -> Unit
) {

    private var receiverRegistered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_BATTERY_CHANGED) return

            val level = intent.getIntExtra(
                BatteryManager.EXTRA_LEVEL,
                -1
            )

            val scale = intent.getIntExtra(
                BatteryManager.EXTRA_SCALE,
                100
            )

            if (level < 0 || scale <= 0) return

            val percentage = level * 100 / scale

            val status = intent.getIntExtra(
                BatteryManager.EXTRA_STATUS,
                -1
            )

            when {
                status == BatteryManager.BATTERY_STATUS_FULL -> {
                    onStatusChanged("Boss, your battery is fully charged.")
                }

                percentage <= 10 -> {
                    onStatusChanged(
                        "Warning Boss, battery is critically low at $percentage percent."
                    )
                }

                percentage <= 20 -> {
                    onStatusChanged(
                        "Boss, battery is at $percentage percent."
                    )
                }
            }
        }
    }

    fun start() {
        if (receiverRegistered) return

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)

        context.registerReceiver(batteryReceiver, filter)

        receiverRegistered = true
    }

    fun stop() {
        if (!receiverRegistered) return

        try {
            context.unregisterReceiver(batteryReceiver)
        } finally {
            receiverRegistered = false
        }
    }
}
