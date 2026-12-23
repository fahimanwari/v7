package af.techhub.fahimassistant.domain

import org.junit.Assert.*
import org.junit.Test

class CommandSafetyPolicyTest {
    private val policy = CommandSafetyPolicy()
    @Test fun paymentNeverAllowed() {
        val intent = ParsedIntent(IntentKind.PAYMENT, originalText="pay", confidence=.99f, risk=RiskLevel.CRITICAL)
        assertFalse(policy.isAllowed(intent))
        assertTrue(policy.requiresConfirmation(intent))
    }
    @Test fun lowRiskOpenAppAllowed() {
        val intent = ParsedIntent(IntentKind.OPEN_APP, "com.whatsapp", "open whatsapp", .9f, RiskLevel.LOW)
        assertTrue(policy.isAllowed(intent))
        assertFalse(policy.requiresConfirmation(intent))
    }
}
