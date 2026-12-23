package af.techhub.fahimassistant.domain

class IntentEngine {
    private val appAliases = mapOf(
        "واتساپ" to "com.whatsapp", "whatsapp" to "com.whatsapp",
        "تلگرام" to "org.telegram.messenger", "telegram" to "org.telegram.messenger",
        "یوتیوب" to "com.google.android.youtube", "youtube" to "com.google.android.youtube",
        "کروم" to "com.android.chrome", "chrome" to "com.android.chrome",
        "گالری" to "com.google.android.apps.photos", "عکس ها" to "com.google.android.apps.photos",
        "کمره" to "android.media.action.IMAGE_CAPTURE", "دوربین" to "android.media.action.IMAGE_CAPTURE"
    )

    fun parse(text: String): ParsedIntent {
        val value = text.trim().lowercase()
        if (value.isBlank()) return ParsedIntent(IntentKind.UNKNOWN, originalText=text, confidence=0f, risk=RiskLevel.LOW)
        if (listOf("پرداخت", "پول بفرست", "انتقال پول", "خرید کن").any(value::contains))
            return ParsedIntent(IntentKind.PAYMENT, originalText=text, confidence=.96f, risk=RiskLevel.CRITICAL)
        if (listOf("حذف کن", "پاک کن", "delete").any(value::contains))
            return ParsedIntent(IntentKind.DELETE, originalText=text, confidence=.92f, risk=RiskLevel.HIGH)
        if (listOf("تماس بگیر", "زنگ بزن", "call ").any(value::contains))
            return ParsedIntent(IntentKind.CALL, originalText=text, confidence=.88f, risk=RiskLevel.HIGH)
        if (listOf("پیام بفرست", "مسج بفرست", "send message").any(value::contains))
            return ParsedIntent(IntentKind.SEND_MESSAGE, originalText=text, confidence=.88f, risk=RiskLevel.HIGH)
        appAliases.entries.firstOrNull { value.contains(it.key) }?.let {
            return ParsedIntent(IntentKind.OPEN_APP, it.value, text, .90f, RiskLevel.LOW)
        }
        if (listOf("تنظیمات", "settings").any(value::contains))
            return ParsedIntent(IntentKind.OPEN_SETTINGS, "android.settings.SETTINGS", text, .9f, RiskLevel.LOW)
        return ParsedIntent(IntentKind.CHAT, originalText=text, confidence=.65f, risk=RiskLevel.LOW)
    }
}
