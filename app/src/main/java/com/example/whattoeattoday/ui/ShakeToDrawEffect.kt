package com.example.whattoeattoday.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

/** 只在当前设备确实有加速度传感器时返回 true。 */
@Composable
fun rememberHasAccelerometer(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
    }
}

/**
 * 摇一摇：用加速度传感器去重力后的线性加速度判断摇动。
 * 由外层只在“首页 + 未滚动 + 用户已开启”时传入 enabled。
 * ON_START 注册、ON_STOP 注销；触发一次后有 1.2 秒冷却，不会一次摇动连抽。
 */
@Composable
fun ShakeToDrawEffect(
    enabled: Boolean,
    onShake: () -> Unit,
    /** 触感总开关：关闭后摇中设备不再震动。 */
    hapticEnabled: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hapticFeedback = LocalHapticFeedback.current
    val currentOnShake = rememberUpdatedState(onShake)
    val currentHapticEnabled = rememberUpdatedState(hapticEnabled)

    DisposableEffect(lifecycleOwner, context, enabled) {
        if (!enabled) {
            onDispose { }
        } else {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sensorManager == null || accelerometer == null) {
                onDispose { }
            } else {
                var registered = false
                var gravityX = 0f
                var gravityY = 0f
                var gravityZ = 0f
                var lastShakeAt = 0L

                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent?) {
                        val sample = event ?: return
                        if (sample.sensor.type != Sensor.TYPE_ACCELEROMETER) return

                        // 低通滤波估计重力，再从加速度里减掉重力。
                        val alpha = 0.8f
                        gravityX = alpha * gravityX + (1f - alpha) * sample.values[0]
                        gravityY = alpha * gravityY + (1f - alpha) * sample.values[1]
                        gravityZ = alpha * gravityZ + (1f - alpha) * sample.values[2]
                        val linearX = sample.values[0] - gravityX
                        val linearY = sample.values[1] - gravityY
                        val linearZ = sample.values[2] - gravityZ
                        val gForce = sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ) /
                            SensorManager.GRAVITY_EARTH
                        val now = SystemClock.elapsedRealtime()
                        if (gForce > SHAKE_GRAVITY_THRESHOLD &&
                            now - lastShakeAt > SHAKE_COOLDOWN_MILLIS
                        ) {
                            lastShakeAt = now
                            if (currentHapticEnabled.value) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                            }
                            currentOnShake.value()
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }

                fun startListening() {
                    if (!registered) {
                        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
                        registered = true
                    }
                }

                fun stopListening() {
                    if (registered) {
                        sensorManager.unregisterListener(listener)
                        registered = false
                    }
                }

                val lifecycle = lifecycleOwner.lifecycle
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> startListening()
                        Lifecycle.Event.ON_STOP -> stopListening()
                        else -> Unit
                    }
                }
                lifecycle.addObserver(observer)
                if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    startListening()
                }

                onDispose {
                    lifecycle.removeObserver(observer)
                    stopListening()
                }
            }
        }
    }
}

private const val SHAKE_GRAVITY_THRESHOLD = 1.9f
private const val SHAKE_COOLDOWN_MILLIS = 1200L
