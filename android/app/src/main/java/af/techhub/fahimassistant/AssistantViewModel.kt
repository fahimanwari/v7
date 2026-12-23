package af.techhub.fahimassistant

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import af.techhub.fahimassistant.data.*
import af.techhub.fahimassistant.domain.*
import af.techhub.fahimassistant.platform.AndroidCommandExecutor
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AssistantUiState(
    val turns: List<ConversationTurn> = emptyList(),
    val input: String = "",
    val busy: Boolean = false,
    val pendingConfirmation: ParsedIntent? = null,
    val status: String = "آماده",
    val backendUrl: String = ""
)

class AssistantViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ConversationRepository(ConversationDatabase.get(app).conversationDao())
    private val engine = IntentEngine()
    private val safety = CommandSafetyPolicy()
    private val executor = AndroidCommandExecutor(app)
    private val prefs = app.getSharedPreferences("assistant_settings", 0)
    private val _state = MutableStateFlow(AssistantUiState(backendUrl = prefs.getString("backend_url", "") ?: ""))
    val state: StateFlow<AssistantUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.observe().collect { turns -> _state.update { it.copy(turns=turns.reversed()) } }
        }
    }

    fun updateInput(value: String) { _state.update { it.copy(input=value) } }

    fun updateBackendUrl(value: String) { _state.update { it.copy(backendUrl=value) } }

    fun saveBackendUrl() {
        val value = _state.value.backendUrl.trim().trimEnd('/')
        if (!value.startsWith("https://", ignoreCase = true) && !value.startsWith("http://", ignoreCase = true)) {
            _state.update { it.copy(status="نشانی باید با http:// یا https:// شروع شود") }
            return
        }
        prefs.edit().putString("backend_url", value).apply()
        _state.update { it.copy(backendUrl=value, status="نشانی Backend ذخیره شد") }
    }

    fun send() {
        val text = _state.value.input.trim()
        if (text.isBlank() || _state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(input="", busy=true, status="در حال پردازش") }
            repo.add("user", text)
            val intent = engine.parse(text)
            if (intent.kind == IntentKind.OPEN_APP || intent.kind == IntentKind.OPEN_SETTINGS ||
                intent.kind == IntentKind.CALL || intent.kind == IntentKind.SEND_MESSAGE ||
                intent.kind == IntentKind.DELETE || intent.kind == IntentKind.PAYMENT) {
                if (!safety.isAllowed(intent)) {
                    repo.add("assistant", if (intent.kind == IntentKind.PAYMENT) "برای امنیت، پرداخت خودکار در این نسخه غیرفعال است." else "فرمان قابل تأیید یا اجرا نیست.")
                    _state.update { it.copy(busy=false, status="عملیات متوقف شد") }
                    return@launch
                }
                if (safety.requiresConfirmation(intent)) {
                    _state.update { it.copy(pendingConfirmation=intent, busy=false, status="تأیید لازم است") }
                    repo.add("assistant", "برای اجرای «${intent.originalText}» تأیید صریح لازم است.")
                    return@launch
                }
                val result = executor.execute(intent)
                repo.add("assistant", result.message)
                _state.update { it.copy(busy=false, status=if (result.executed) "انجام شد" else "اجرا نشد") }
            } else {
                val base = _state.value.backendUrl.trim()
                if (base.isBlank()) {
                    repo.add("assistant", "برای گفتگو با هوش مصنوعی، ابتدا نشانی Backend را در بالای صفحه وارد و ذخیره کنید.")
                    _state.update { it.copy(busy=false, status="نشانی Backend تنظیم نشده است") }
                    return@launch
                }
                // The current user message was already stored above. Exclude it from history
                // because AssistantApi.ask() appends the current message itself.
                val history = repo.recentForPrompt(13).dropLast(1).map { it.role to it.content }
                val answer = runCatching {
                    withContext(Dispatchers.IO) { AssistantApi(base).ask(text, history) }
                }.getOrElse { "اتصال به دستیار هوشمند برقرار نشد: ${it.message ?: "خطای نامشخص"}" }
                repo.add("assistant", answer)
                _state.update { it.copy(busy=false, status="آماده") }
            }
        }
    }

    fun confirmPending(approved: Boolean) {
        val intent = _state.value.pendingConfirmation ?: return
        viewModelScope.launch {
            _state.update { it.copy(pendingConfirmation=null, busy=true) }
            if (approved) {
                // High-risk actions remain unimplemented in the executor. Approval is not enough
                // to bypass missing capability-specific validation.
                repo.add("assistant", "تأیید دریافت شد؛ اما این عملیات هنوز در نسخه فعلی قابل اجرا نیست.")
            } else repo.add("assistant", "عملیات لغو شد.")
            _state.update { it.copy(busy=false, status="آماده") }
        }
    }
}
