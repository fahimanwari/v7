package af.techhub.fahimassistant.wake

import android.app.*
import android.content.Intent
import android.media.*
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Local microphone capture service. KWS model integration is intentionally isolated here.
 * Add a sherpa-onnx Android SDK artifact/native libraries and model assets as documented.
 * Do not replace this with Android SpeechRecognizer if true offline KWS is required.
 */
class OfflineWakeWordService : Service() {
    private val running = AtomicBoolean(false)
    private var recorder: AudioRecord? = null
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannel()
        startForeground(601, notification("تشخیص آفلاین در حال آماده‌سازی"))
        if (running.compareAndSet(false, true)) {
            Thread { captureAudio() }.start()
        }
        return START_STICKY
    }

    private fun captureAudio() {
        val rate = 16000
        val min = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (min <= 0) { running.set(false); stopSelf(); return }
        val audio = AudioRecord(MediaRecorder.AudioSource.MIC, rate, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT, min * 2)
        recorder = audio
        try {
            if (audio.state != AudioRecord.STATE_INITIALIZED) return
            audio.startRecording()
            val buffer = ShortArray(1600)
            while (running.get()) {
                val count = audio.read(buffer, 0, buffer.size)
                if (count > 0) {
                    // Feed normalized PCM frames to sherpa-onnx KeywordSpotter here.
                    // Detection callback must be emitted only after model + keywords are loaded.
                }
            }
        } catch (_: SecurityException) {
            stopSelf()
        } finally {
            runCatching { audio.stop() }; audio.release(); recorder = null; running.set(false)
        }
    }

    override fun onDestroy() {
        running.set(false)
        runCatching { recorder?.stop() }
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("wake_word", "Wake word", NotificationManager.IMPORTANCE_LOW))
        }
    }
    private fun notification(message: String) = NotificationCompat.Builder(this, "wake_word")
        .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off).setContentTitle("Fahim Assistant")
        .setContentText(message).setOngoing(true).build()
}
