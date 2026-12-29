package com.kirege.airgorah

import org.junit.Assert.assertEquals
import org.junit.Test

class WifiSecurityClassifierTest {
    @Test fun identifiesWpa3() = assertEquals("WPA3", WifiSecurityClassifier.classify("[WPA3-SAE-CCMP]"))
    @Test fun identifiesWpa2() = assertEquals("WPA2", WifiSecurityClassifier.classify("[WPA2-PSK-CCMP][RSN]"))
    @Test fun identifiesWep() = assertEquals("WEP", WifiSecurityClassifier.classify("[WEP]"))
    @Test fun labelsUnknown() = assertEquals("Open / unknown", WifiSecurityClassifier.classify(""))
}
