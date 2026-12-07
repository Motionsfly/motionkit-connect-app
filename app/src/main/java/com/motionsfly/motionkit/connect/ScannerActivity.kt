package com.motionsfly.motionkit.connect

import android.content.Intent
import android.os.Bundle
import android.util.Size
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors
import kotlin.math.min

class ScannerActivity : AppCompatActivity() {

    companion object { const val EXTRA_URL = "url" }

    private val exec = Executors.newSingleThreadExecutor()
    @Volatile private var done = false

    private val reader = MultiFormatReader().apply {
        setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scanner)

        findViewById<View>(R.id.closeBtn).setOnClickListener { finish() }

        val previewView = findViewById<PreviewView>(R.id.previewView)
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val analysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(1280, 720))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(exec, ImageAnalysis.Analyzer { proxy -> analyze(proxy) })

                provider.unbindAll()
                provider.bindToLifecycle(
                    this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis
                )
            } catch (e: Exception) {
                Toast.makeText(this, "Camera error: " + e.message, Toast.LENGTH_LONG).show()
                finish()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun analyze(proxy: ImageProxy) {
        if (done) { proxy.close(); return }
        try {
            val plane = proxy.planes[0]
            val buffer = plane.buffer
            val data = ByteArray(buffer.remaining())
            buffer.get(data)
            val rowStride = plane.rowStride
            val h = proxy.height
            val cropW = min(proxy.width, rowStride)
            val source = PlanarYUVLuminanceSource(
                data, rowStride, h, 0, 0, cropW, h, false
            )
            val bitmap = BinaryBitmap(HybridBinarizer(source))
            val result = reader.decodeWithState(bitmap)
            val text = result?.text
            if (!text.isNullOrBlank()) handleResult(text)
        } catch (e: Exception) {
            // no code in this frame - keep scanning
        } finally {
            reader.reset()
            proxy.close()
        }
    }

    private fun handleResult(text: String) {
        val t = text.trim()
        val ok = t.startsWith("http://", true) || t.startsWith("https://", true)
        if (!ok || done) return
        done = true
        runOnUiThread {
            setResult(RESULT_OK, Intent().putExtra(EXTRA_URL, t))
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        exec.shutdown()
    }
}
