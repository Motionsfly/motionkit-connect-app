package com.motionsfly.motionkit.connect

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("mkconnect", MODE_PRIVATE) }

    private val scanLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val url = result.data?.getStringExtra(ScannerActivity.EXTRA_URL)
        if (!url.isNullOrBlank()) openConnect(url)
    }

    private val cameraPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchScanner()
        else Toast.makeText(this, R.string.perm_camera, Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<MaterialButton>(R.id.scanBtn).setOnClickListener { onScan() }
        findViewById<View>(R.id.urlBtn).setOnClickListener { manualUrl() }

        val reconnect = findViewById<View>(R.id.reconnectBtn)
        val last = prefs.getString("last_url", null)
        reconnect.visibility = if (last.isNullOrBlank()) View.GONE else View.VISIBLE
        reconnect.setOnClickListener {
            val u = prefs.getString("last_url", null)
            if (!u.isNullOrBlank()) openConnect(u)
        }

        findViewById<TextView>(R.id.versionText).text =
            "v" + BuildConfig.VERSION_NAME
    }

    private fun onScan() {
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchScanner()
        } else {
            cameraPerm.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchScanner() {
        scanLauncher.launch(Intent(this, ScannerActivity::class.java))
    }

    private fun manualUrl() {
        val input = EditText(this)
        input.hint = "http://192.168.x.x:47810/?s=..."
        input.setText(prefs.getString("last_url", "") ?: "")
        AlertDialog.Builder(this)
            .setTitle(R.string.enter_url)
            .setView(input)
            .setPositiveButton("Connect") { _, _ ->
                val u = input.text.toString().trim()
                if (isValid(u)) openConnect(u)
                else Toast.makeText(this, R.string.not_mk_code, Toast.LENGTH_LONG).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun isValid(u: String): Boolean =
        u.startsWith("http://", true) || u.startsWith("https://", true)

    private fun openConnect(url: String) {
        prefs.edit().putString("last_url", url).apply()
        startActivity(
            Intent(this, ConnectActivity::class.java)
                .putExtra(ConnectActivity.EXTRA_URL, url)
        )
    }
}
