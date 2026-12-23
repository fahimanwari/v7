package af.techhub.fahimassistant.domain

class CommandSafetyPolicy(private val minimumConfidence: Float = .70f) {
    fun requiresConfirmation(intent: ParsedIntent): Boolean =
        intent.risk == RiskLevel.HIGH || intent.risk == RiskLevel.CRITICAL

    fun isAllowed(intent: ParsedIntent): Boolean {
        if (intent.confidence < minimumConfidence || intent.kind == IntentKind.UNKNOWN) return false
        // Payments are intentionally never executable in this release.
        if (intent.kind == IntentKind.PAYMENT) return false
        return true
    }
}
