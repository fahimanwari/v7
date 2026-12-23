package af.techhub.fahimassistant.domain

import org.junit.Assert.*
import org.junit.Test

class IntentEngineTest {
    private val engine = IntentEngine()
    @Test fun recognizesOpenApp() {
        val result = engine.parse("واتساپ را باز کن")
        assertEquals(IntentKind.OPEN_APP, result.kind)
        assertEquals("com.whatsapp", result.target)
    }
    @Test fun paymentIsCritical() {
        val result = engine.parse("پول بفرست")
        assertEquals(IntentKind.PAYMENT, result.kind)
        assertEquals(RiskLevel.CRITICAL, result.risk)
    }
    @Test fun blankIsUnknown() {
        assertEquals(IntentKind.UNKNOWN, engine.parse("  ").kind)
    }
}
