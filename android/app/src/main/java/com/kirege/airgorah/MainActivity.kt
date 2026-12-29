package com.kirege.airgorah

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.net.wifi.WifiManager
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var status: TextView
    private var receiverRegistered = false

    private val scanReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) return
            val updated = intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
            showObservations(
                if (updated) "Fresh Android Wi-Fi scan completed."
                else "Android did not provide fresh results; showing the latest cached scan."
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 28)
        }
        val heading = TextView(this).apply {
            text = "AIRGORAH ANDROID"
            textSize = 25f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 15f
            text = "Read-only Wi-Fi observations. No attack traffic is generated."
        }
        val scan = Button(this).apply {
            text = "Scan nearby Wi-Fi networks"
            setOnClickListener { requestScan() }
        }
        val latest = Button(this).apply {
            text = "Show latest available results"
            setOnClickListener { showObservations() }
        }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(heading)
        page.addView(status)
        page.addView(scan)
        page.addView(latest)
        page.addView(content)
        setContentView(ScrollView(this).apply { addView(page) })

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST)
        } else {
            showObservations()
        }
    }

    override fun onStart() {
        super.onStart()
        if (!receiverRegistered) {
            val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(scanReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(scanReceiver, filter)
            }
            receiverRegistered = true
        }
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized &&
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) showObservations()
    }

    override fun onStop() {
        if (receiverRegistered) {
            unregisterReceiver(scanReceiver)
            receiverRegistered = false
        }
        super.onStop()
    }

    private fun requestScan() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            status.text = "Location permission is needed by Android to scan nearby Wi-Fi networks."
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST)
            return
        }
        if (!isLocationEnabled()) {
            status.text = "Android Location is turned off. Enable Location in system settings, then scan again."
            return
        }
        val wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        if (!wifi.isWifiEnabled) {
            status.text = "Wi-Fi is turned off. Enable it in Android Settings, then scan again."
            return
        }
        try {
            if (wifi.startScan()) {
                status.text = "Requesting a Wi-Fi scan. Android may take a few seconds to return results."
            } else {
                showObservations("Android declined a fresh scan, possibly because of scan throttling. Showing cached results.")
            }
        } catch (_: SecurityException) {
            status.text = "Android denied the scan request. Check Wi-Fi and location permissions."
        } catch (_: Exception) {
            status.text = "Could not request a Wi-Fi scan on this device."
        }
    }

    private fun showObservations(statusMessage: String? = null) {
        content.removeAllViews()
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            status.text = "Location permission is needed by Android to read nearby Wi-Fi scan results."
            return
        }
        val wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val usb = applicationContext.getSystemService(Context.USB_SERVICE) as UsbManager
        addLine("Android version: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        addLine("Kernel version: ${System.getProperty("os.version") ?: "unavailable"}")
        val suCandidates = listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/system_ext/bin/su", "/vendor/bin/su")
            .filter { path -> try { File(path).exists() } catch (_: Exception) { false } }
        addLine(
            if (suCandidates.isEmpty()) "No common su binary detected. Root access is not verified."
            else "Potential su binary path found: ${suCandidates.joinToString()}. Root access is not verified."
        )
        addLine("Wi-Fi enabled: ${wifi.isWifiEnabled}")
        addLine("USB devices currently attached: ${usb.deviceList.size}")
        usb.deviceList.values.forEach { device ->
            try {
                val vendor = device.vendorId.toString(16).padStart(4, '0')
                val product = device.productId.toString(16).padStart(4, '0')
                val label = listOfNotNull(device.manufacturerName, device.productName)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .ifBlank { "Unidentified USB device" }
                val interfaceClasses = (0 until device.interfaceCount)
                    .map { device.getInterface(it).interfaceClass }
                    .distinct()
                    .joinToString(", ")
                    .ifBlank { "none" }
                addLine("$label\nUSB VID:PID $vendor:$product · Interfaces: $interfaceClasses")
            } catch (_: SecurityException) {
                addLine("USB device detected; Android restricted access to its descriptors.")
            } catch (_: Exception) {
                addLine("USB device detected; descriptor details are unavailable.")
            }
        }
        addLine("USB presence or IDs do not prove Wi-Fi chipset, driver, monitor-mode, or packet-injection compatibility.")
        addLine("Root access and adapter driver support are not yet tested by this app.")
        if (!wifi.isWifiEnabled) {
            status.text = "Wi-Fi is off. Enable it in Android Settings to view scan results."
            return
        }
        if (!isLocationEnabled()) {
            status.text = "Android Location is turned off. Enable Location in system settings to read nearby Wi-Fi scan results."
            return
        }
        try {
            val results = wifi.scanResults
            status.text = statusMessage ?: "Showing ${results.size} results from Android's latest available system scan."
            if (results.isEmpty()) addLine("No results available. Android controls scan timing and may throttle updates.")
            results.sortedByDescending { it.level }.forEach { result ->
                val ssid = result.SSID.takeIf { it.isNotBlank() } ?: "(hidden network)"
                val security = WifiSecurityClassifier.classify(result.capabilities)
                val signal = WifiManager.calculateSignalLevel(result.level, 5)
                val band = when {
                    result.frequency in 2400..2500 -> "2.4 GHz"
                    result.frequency in 4900..5900 -> "5 GHz"
                    result.frequency in 5925..7125 -> "6 GHz"
                    else -> "Unknown band"
                }
                addLine("$ssid\nSecurity: $security · Signal: $signal/4 (${result.level} dBm) · $band · ${result.frequency} MHz")
            }
        } catch (_: SecurityException) {
            status.text = "Android denied access to Wi-Fi scan results. Check permission and system location settings."
        } catch (_: Exception) {
            status.text = "Could not read Wi-Fi results on this device."
        }
    }

    private fun isLocationEnabled(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true
        return try {
            (getSystemService(Context.LOCATION_SERVICE) as LocationManager).isLocationEnabled
        } catch (_: Exception) {
            false
        }
    }

    private fun addLine(value: String) {
        content.addView(TextView(this).apply {
            text = value
            textSize = 15f
            setPadding(0, 12, 0, 12)
        })
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) showObservations()
            else status.text = "Permission denied. Grant location permission in Android Settings to view Wi-Fi scan results."
        }
    }

    companion object { private const val LOCATION_PERMISSION_REQUEST = 41 }
}
