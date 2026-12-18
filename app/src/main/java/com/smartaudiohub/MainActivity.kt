
package com.smartaudiohub

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var devicesView: TextView
    private val requestCode = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
            setBackgroundColor(0xFF10131B.toInt())
        }

        val title = TextView(this).apply {
            text = "Smart Audio Hub"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
        }

        val subtitle = TextView(this).apply {
            text = "Dispozitive Bluetooth asociate"
            textSize = 16f
            setTextColor(0xFFB8C0D4.toInt())
            setPadding(0, 20, 0, 24)
        }

        devicesView = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            text = "Apasă Scanează pentru a verifica boxele."
        }

        val scan = Button(this).apply {
            text = "Scanează dispozitivele asociate"
            setOnClickListener {
                checkPermissionAndLoad()
            }
        }

        val note = TextView(this).apply {
            text = """
                Versiune prototip 0.1.0

                Această versiune verifică dispozitivele Bluetooth asociate.

                Redarea simultană pe două boxe și volumul separat nu sunt încă implementate.
            """.trimIndent()
            textSize = 13f
            setTextColor(0xFF9AA4B8.toInt())
            setPadding(0, 28, 0, 0)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(scan)
        layout.addView(devicesView)
        layout.addView(note)

        setContentView(layout)
    }

    private fun checkPermissionAndLoad() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
                requestCode
            )
        } else {
            loadPairedDevices()
        }
    }

    private fun loadPairedDevices() {
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter()

            if (adapter == null) {
                devicesView.text = "Telefonul nu are adaptor Bluetooth."
                return
            }

            if (!adapter.isEnabled) {
                devicesView.text =
                    "Bluetooth este oprit. Activează-l și încearcă din nou."
                return
            }

            val devices = adapter.bondedDevices

            devicesView.text = if (devices.isEmpty()) {
                "Nu există dispozitive asociate."
            } else {
                "Dispozitive găsite: ${devices.size}\n\n" +
                    devices.joinToString("\n\n") {
                        "• ${it.name ?: "Dispozitiv fără nume"}"
                    }
            }

        } catch (_: SecurityException) {
            Toast.makeText(
                this,
                "Permisiunea Bluetooth este necesară.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (
            requestCode == this.requestCode &&
            grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        ) {
            loadPairedDevices()
        } else {
            devicesView.text = "Permisiunea Bluetooth nu a fost acordată."
        }
    }
}
