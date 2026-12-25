package com.lumia.camera

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.*
import android.view.Gravity
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var cameraExecutor: ExecutorService
    private var camera: Camera? = null
    private var lens = CameraSelector.LENS_FACING_BACK

    private val permission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera()
        else Toast.makeText(this, "Se necesita permiso de cámara", Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        val title = TextView(this).apply {
            text = "L U M I A   C A M"
            textSize = 21f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 22, 10, 22)
        }

        previewView = PreviewView(this).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }

        val controls = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.VERTICAL
            setPadding(16, 18, 16, 24)
        }

        val zoom = SeekBar(this).apply {
            max = 100
            progress = 0
        }

        zoom.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, value: Int, user: Boolean) {
                camera?.let {
                    val ratio = it.cameraInfo.zoomState.value
                    val maxZoom = ratio?.maxZoomRatio ?: 1f
                    it.cameraControl.setZoomRatio(1f + (maxZoom - 1f) * value / 100f)
                }
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        val buttons = LinearLayout(this).apply {
            gravity = Gravity.CENTER
        }

        val capture = Button(this).apply {
            text = "●  FOTO"
            textSize = 17f
            setOnClickListener { takePhoto() }
        }

        val switch = Button(this).apply {
            text = "↻"
            textSize = 20f
            setOnClickListener {
                lens = if (lens == CameraSelector.LENS_FACING_BACK)
                    CameraSelector.LENS_FACING_FRONT
                else CameraSelector.LENS_FACING_BACK
                startCamera()
            }
        }

        buttons.addView(switch)
        buttons.addView(capture)

        controls.addView(TextView(this).apply {
            text = "ZOOM"
            setTextColor(Color.WHITE)
        })
        controls.addView(zoom)
        controls.addView(buttons)

        root.addView(title)
        root.addView(previewView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(controls)

        setContentView(root)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            permission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            val selector = CameraSelector.Builder()
                .requireLensFacing(lens)
                .build()

            try {
                provider.unbindAll()
                camera = provider.bindToLifecycle(
                    this, selector, preview
                )
            } catch (e: Exception) {
                Toast.makeText(this, "No se pudo iniciar la cámara", Toast.LENGTH_LONG).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        Toast.makeText(this, "La captura estará disponible en la siguiente versión", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
