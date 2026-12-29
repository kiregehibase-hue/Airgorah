package com.kirege.airgorah

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.net.wifi.WifiManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var status: TextView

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
        val refresh = Button(this).apply {
            text = "Read available Wi-Fi scan results"
            setOnClickListener { showObservations() }
        }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(heading)
        page.addView(status)
        page.addView(refresh)
        page.addView(content)
        setContentView(ScrollView(this).apply { addView(page) })

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST)
        } else {
            showObservations()
        }
    }

    private fun showObservations() {
        content.removeAllViews()
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            status.text = "Location permission is needed by Android to read nearby Wi-Fi scan results."
            return
        }
        val wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val usb = applicationContext.getSystemService(Context.USB_SERVICE) as UsbManager
        addLine("Wi-Fi enabled: ${wifi.isWifiEnabled}")
        addLine("USB devices currently attached: ${usb.deviceList.size}")
        addLine("USB presence does not prove monitor-mode or packet-injection compatibility.")
        addLine("Root access and adapter driver support are not yet tested by this starter.")
        if (!wifi.isWifiEnabled) {
            addLine("Turn on Wi-Fi in Android Settings, then refresh.")
            return
        }
        try {
            val results = wifi.scanResults
            status.text = "Showing ${results.size} results from Android's latest available system scan."
            if (results.isEmpty()) addLine("No results available. Android controls scan timing and may throttle updates.")
            results.sortedByDescending { it.level }.forEach { result ->
                val ssid = result.SSID.takeIf { it.isNotBlank() } ?: "(hidden network)"
                val security = WifiSecurityClassifier.classify(result.capabilities)
                val level = WifiManager.calculateSignalLevel(result.level, 5)
                addLine("$ssid\nSecurity: $security · Signal: $level/4 · Frequency: ${result.frequency} MHz")
            }
        } catch (_: SecurityException) {
            status.text = "Android denied access to Wi-Fi scan results. Check permission and system location settings."
        } catch (_: Exception) {
            status.text = "Could not read Wi-Fi results on this device."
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
