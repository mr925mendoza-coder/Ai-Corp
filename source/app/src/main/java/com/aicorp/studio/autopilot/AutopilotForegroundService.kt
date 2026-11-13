package com.aicorp.studio.autopilot

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Keeps the loop alive while other apps are in front. Start it; don't call the runner from a screen. */
class AutopilotForegroundService : Service() {
    companion object {
        private const val CHANNEL = "autopilot"
        private const val ACTION_START = "start"
        private const val ACTION_RESUME = "resume"
        private const val ACTION_STOP = "stop"
        private const val EXTRA_IDEA = "idea"

        fun start(ctx: Context, idea: String) = send(ctx, Intent(ctx, AutopilotForegroundService::class.java)
            .setAction(ACTION_START).putExtra(EXTRA_IDEA, idea))
        fun resume(ctx: Context) = send(ctx, Intent(ctx, AutopilotForegroundService::class.java).setAction(ACTION_RESUME))
        fun stop(ctx: Context) = send(ctx, Intent(ctx, AutopilotForegroundService::class.java).setAction(ACTION_STOP))
        private fun send(ctx: Context, i: Intent) = ContextCompat.startForegroundService(ctx, i)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var runJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Autopilot", NotificationManager.IMPORTANCE_LOW))
        val notification = Notification.Builder(this, CHANNEL)
            .setContentTitle("AI Corp Autopilot running")
            .setContentText("Tap the app to stop or check progress")
            .setSmallIcon(android.R.drawable.ic_popup_sync)
            .setOngoing(true)
            .build()
        ServiceCompat.startForeground(this, 4242, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)

        val runner = AutopilotRunner.get(this)
        when (intent?.action) {
            ACTION_START -> if (runJob?.isActive != true) {
                runJob = scope.launch { runner.start(intent.getStringExtra(EXTRA_IDEA).orEmpty()); stopSelf() }
            }
            ACTION_RESUME -> if (runJob?.isActive != true) {
                runJob = scope.launch { runner.resume(); stopSelf() }
            }
            ACTION_STOP -> {
                runner.stop()
                if (runJob?.isActive != true) stopSelf()
            }
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() { scope.cancel(); super.onDestroy() }
}
