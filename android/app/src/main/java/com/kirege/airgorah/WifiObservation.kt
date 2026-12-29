package com.kirege.airgorah

internal data class WifiObservation(
    val ssid: String,
    val security: String,
    val signalLevel: Int,
    val frequencyMhz: Int
)

internal object WifiSecurityClassifier {
    fun classify(capabilities: String): String {
        val value = capabilities.uppercase()
        return when {
            "WPA3" in value || "SAE" in value -> "WPA3"
            "WPA2" in value || "RSN" in value -> "WPA2"
            "WPA" in value -> "WPA"
            "WEP" in value -> "WEP"
            "OWE" in value -> "Enhanced Open (OWE)"
            "[ESS]" in value -> "Open"
            else -> "Unknown"
        }
    }
}
