package af.techhub.fahimassistant.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import af.techhub.fahimassistant.domain.*

class AndroidCommandExecutor(private val context: Context) {
    fun execute(intent: ParsedIntent): CommandOutcome {
        return when (intent.kind) {
            IntentKind.OPEN_APP -> {
                val target = intent.target ?: return CommandOutcome("نام برنامه مشخص نیست.", false)
                if (target.startsWith("android.")) {
                    val i = Intent(target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(i) }.fold(
                        { CommandOutcome("فرمان اجرا شد.", true) },
                        { CommandOutcome("این عمل در دستگاه پشتیبانی نشد.", false) }
                    )
                } else {
                    val launch = context.packageManager.getLaunchIntentForPackage(target)
                        ?: return CommandOutcome("این برنامه در گوشی نصب نیست.", false)
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(launch) }
                        .fold({ CommandOutcome("برنامه باز شد.", true) }, { CommandOutcome("بازکردن برنامه ممکن نشد.", false) })
                }
            }
            IntentKind.OPEN_SETTINGS -> {
                runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    .fold({ CommandOutcome("تنظیمات باز شد.", true) }, { CommandOutcome("تنظیمات باز نشد.", false) })
            }
            else -> CommandOutcome("این نوع عملیات هنوز به اجراکننده وصل نشده است.", false)
        }
    }
}
