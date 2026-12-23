package af.techhub.fahimassistant.domain

enum class RiskLevel { LOW, MEDIUM, HIGH, CRITICAL }
enum class IntentKind { CHAT, OPEN_APP, OPEN_SETTINGS, CALL, SEND_MESSAGE, DELETE, PAYMENT, UNKNOWN }

data class ParsedIntent(
    val kind: IntentKind,
    val target: String? = null,
    val originalText: String,
    val confidence: Float,
    val risk: RiskLevel
)

data class AssistantMessage(val role: String, val content: String)
data class AssistantReply(val text: String, val intent: ParsedIntent? = null, val requiresConfirmation: Boolean = false)
data class CommandOutcome(val message: String, val executed: Boolean, val requiresConfirmation: Boolean = false)
