package com.bodyproductivity.service

import android.app.*
import android.content.*
import android.hardware.*
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import com.bodyproductivity.MainActivity
import com.bodyproductivity.R
import com.bodyproductivity.data.AppDatabase
import com.bodyproductivity.data.repository.ActivityRepository
import kotlinx.coroutines.*
import java.util.*
import java.util.concurrent.TimeUnit

class MovementService : Service(), SensorEventListener {

    private val CHANNEL_ID = "movement_channel"
    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null
    private var accelSensor: Sensor? = null
    private var gyroSensor: Sensor? = null

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var repository: ActivityRepository

    private var lastMovementTime = System.currentTimeMillis()
    private var lastStepCount = 0
    private var isAwaitingVerification = false
    private var challengeStartTime = 0L

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        repository = ActivityRepository(AppDatabase.getDatabase(this).statsDao())

        createNotificationChannel()
        startForeground(1, createNotification("Monitoring Movement"))

        registerSensors()

        // Background Check Loop
        serviceScope.launch {
            while (isActive) {
                delay(TimeUnit.MINUTES.toMillis(1))
                if (isUserDuringActiveHours()) {
                    checkInactivity()
                }
            }
        }
    }

    private fun registerSensors() {
        sensorManager?.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI)
        sensorManager?.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI)
        sensorManager?.registerListener(this, gyroSensor, SensorManager.SENSOR_DELAY_UI)
    }

    private fun isUserDuringActiveHours(): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        // Default Work/Active hours: 8am - 10pm
        return hour in 8..22
    }

    private fun checkInactivity() {
        val now = System.currentTimeMillis()
        val prefs = getSharedPreferences("body_prefs", Context.MODE_PRIVATE)
        val thresholdMin = prefs.getLong("inactivity_time", 30) // Default 30 min
        val thresholdMs = TimeUnit.MINUTES.toMillis(thresholdMin)

        if (now - lastMovementTime > thresholdMs) {
            MovementStateManager.updateStatus(false)
            sendMovementSuggestion()
        } else {
            MovementStateManager.updateStatus(true)
        }
    }

    private fun sendMovementSuggestion() {
        val suggestions = listOf("Stand up for 2m", "Walk 50 steps", "Neck Stretch 30s")
        val task = suggestions.random()
        
        isAwaitingVerification = true
        challengeStartTime = System.currentTimeMillis()
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Movement Break!")
            .setContentText("Activity Suggestion: $task")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .build()
        
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(2, notification)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        when (event?.sensor?.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val currentSteps = event.values[0].toInt()
                if (lastStepCount > 0) {
                    val delta = currentSteps - lastStepCount
                    if (delta > 0) {
                        lastMovementTime = System.currentTimeMillis()
                        MovementStateManager.updateStatus(true)
                        serviceScope.launch { repository.addSteps(delta) }
                        
                        // Verification logic (simple)
                        if (isAwaitingVerification && delta > 20) {
                            completeVerifiedTask("Walk Verification")
                        }
                    }
                }
                lastStepCount = currentSteps
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val magnitude = Math.sqrt(event.values.map { (it * it).toDouble() }.sum()).toFloat()
                if (magnitude > 12.0f) {
                    lastMovementTime = System.currentTimeMillis()
                    MovementStateManager.updateStatus(true)
                    
                    if (isAwaitingVerification && magnitude > 15.0f) {
                        completeVerifiedTask("Movement Verification")
                    }
                }
            }
        }
    }

    private fun completeVerifiedTask(name: String) {
        isAwaitingVerification = false
        serviceScope.launch {
            repository.completeTask(name, true)
        }
        updateMainNotification("Completed: $name")
        // Success feedback
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(2) // Clear suggestion notification
    }

    private fun createNotification(content: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Body Productivity Engine")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateMainNotification(content: String) {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(1, createNotification(content))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Monitoring", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    override fun onDestroy() {
        super.onDestroy()
        sensorManager?.unregisterListener(this)
        serviceScope.cancel()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
