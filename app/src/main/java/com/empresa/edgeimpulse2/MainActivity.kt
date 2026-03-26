package com.empresa.edgeimpulse2

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.appcompat.app.AppCompatActivity
import com.empresa.edgeimpulse2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private val rawSampleCount = 125
    private val sensorInputs = 3
    private val inputBuffer = FloatArray(rawSampleCount * sensorInputs)
    private var bufferIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Requiere android:id="@+id/status_jni" en el XML
        binding.statusJni.text = stringFromJNI()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Requiere android:id="@+id/sensor_data_text" en el XML
            binding.sensorDataText.text = String.format("X: %.2f | Y: %.2f | Z: %.2f", x, y, z)

            if (bufferIndex < inputBuffer.size) {
                inputBuffer[bufferIndex++] = x
                inputBuffer[bufferIndex++] = y
                inputBuffer[bufferIndex++] = z
            } else {
                val result = classifyFeatures(inputBuffer)
                parseResult(result)
                bufferIndex = 0
            }
        }
    }

    private fun parseResult(result: String) {
        val parts = result.split(",")
        if (parts.size >= 2) {
            val label = parts[0]
            val confidence = parts[1]

            // Requiere android:id="@+id/prediction_text" en el XML
            binding.predictionText.text = label
            // Requiere android:id="@+id/confidence_text" en el XML
            binding.confidenceText.text = "Confianza: $confidence%"

            if (label == "Wave" && confidence.toInt() > 80) {
                triggerVibration()
            }
        }
    }

    private fun triggerVibration() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(200)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    external fun stringFromJNI(): String
    external fun classifyFeatures(features: FloatArray): String

    companion object {
        init {
            System.loadLibrary("edgeimpulse2")
        }
    }
}