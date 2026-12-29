package com.kirege.airgorah

import org.junit.Assert.assertEquals
import org.junit.Test

class WifiSecurityClassifierTest {
    @Test fun identifiesWpa3() = assertEquals("WPA3", WifiSecurityClassifier.classify("[WPA3-SAE-CCMP]"))
    @Test fun identifiesWpa2() = assertEquals("WPA2", WifiSecurityClassifier.classify("[WPA2-PSK-CCMP][RSN]"))
    @Test fun identifiesWep() = assertEquals("WEP", WifiSecurityClassifier.classify("[WEP]"))
    @Test fun identifiesEnhancedOpen() = assertEquals("Enhanced Open (OWE)", WifiSecurityClassifier.classify("[OWE_TRANSITION]"))
    @Test fun identifiesOpenNetwork() = assertEquals("Open", WifiSecurityClassifier.classify("[ESS]"))
    @Test fun labelsUnknown() = assertEquals("Unknown", WifiSecurityClassifier.classify(""))
}
