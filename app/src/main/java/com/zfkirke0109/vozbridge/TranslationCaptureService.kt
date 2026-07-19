package com.zfkirke0109.vozbridge

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max

class TranslationCaptureService : Service() {
    private val running = AtomicBoolean(false)
    private val inferenceQueue = ArrayBlockingQueue<PreparedAudio>(2)
    private var audioRecord: AudioRecord? = null
    private var mediaProjection: MediaProjection? = null
    private var captureThread: Thread? = null
    private var inferenceThread: Thread? = null
    private var overlay: CaptionOverlay? = null
    private var logger: SessionLogger? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var mode: CaptureMode = CaptureMode.MICROPHONE

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPipeline("user_requested")
            stopSelf()
            return START_NOT_STICKY
        }
        if (!running.compareAndSet(false, true)) {
            broadcastStatus("Translation is already running.")
            return START_NOT_STICKY
        }

        mode = runCatching {
            CaptureMode.valueOf(intent?.getStringExtra(EXTRA_MODE) ?: CaptureMode.MICROPHONE.name)
        }.getOrDefault(CaptureMode.MICROPHONE)

        logger = SessionLogger(this).also {
            it.event("mode=${mode.name.lowercase()}")
            it.event("model_bytes=${ModelDownloadManager.modelFile(this).length()}")
        }
        overlay = CaptionOverlay(this)
        acquireWakeLock()
        startAsForeground("Loading the local translation model…")

        Thread(startup@{
            try {
                if (!running.get()) return@startup
                val model = ModelDownloadManager.modelFile(this)
                require(ModelDownloadManager.isModelReady(this)) {
                    "The research model is missing or incomplete."
                }
                val engine = SeamlessTorchEngine(model)
                logger?.event("model_loaded")
                if (!running.get()) return@startup
                val record = when (mode) {
                    CaptureMode.MICROPHONE -> createMicrophoneRecord()
                    CaptureMode.PLAYBACK -> createPlaybackRecord(intent)
                }
                if (!running.get()) {
                    record.release()
                    return@startup
                }
                audioRecord = record
                startAudioAndInference(record, engine)
            } catch (throwable: Throwable) {
                logger?.error("startup", throwable)
                broadcastStatus("Could not start: ${throwable.message ?: throwable.javaClass.simpleName}")
                updateNotification("Start failed — open VozBridge for details")
                stopPipeline("startup_failed")
                stopSelf()
            }
        }, "VozBridge-Startup").start()

        return START_NOT_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun createMicrophoneRecord(): AudioRecord {
        require(checkSelfPermission(Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            "Microphone permission was not granted."
        }
        val sampleRate = 16_000
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
            .build()
        val minimum = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val chunkBytes = sampleRate * 2 * CHUNK_SECONDS
        return AudioRecord.Builder()
            .setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
            .setAudioFormat(format)
            .setBufferSizeInBytes(max(minimum * 4, chunkBytes))
            .build()
    }

    @SuppressLint("MissingPermission")
    private fun createPlaybackRecord(intent: Intent?): AudioRecord {
        requireNotNull(intent) { "Playback capture request is missing." }
        val resultCode = intent.getIntExtra(EXTRA_PROJECTION_RESULT_CODE, Activity.RESULT_CANCELED)
        val projectionIntent = projectionIntentFrom(intent)
        require(resultCode == Activity.RESULT_OK && projectionIntent != null) {
            "Android playback-capture consent was not granted."
        }

        val manager = getSystemService(MediaProjectionManager::class.java)
        val projection = manager.getMediaProjection(resultCode, projectionIntent)
            ?: error("Android did not return a MediaProjection session.")
        projection.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                logger?.event("media_projection_stopped")
                stopPipeline("projection_stopped")
                stopSelf()
            }
        }, android.os.Handler(mainLooper))
        mediaProjection = projection

        val sampleRate = 48_000
        val channels = 2
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
            .build()
        val captureConfiguration = AudioPlaybackCaptureConfiguration.Builder(projection)
            .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
            .addMatchingUsage(AudioAttributes.USAGE_GAME)
            .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
            .build()
        val minimum = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT)
        val chunkBytes = sampleRate * channels * 2 * CHUNK_SECONDS
        return AudioRecord.Builder()
            .setAudioFormat(format)
            .setAudioPlaybackCaptureConfig(captureConfiguration)
            .setBufferSizeInBytes(max(minimum * 4, chunkBytes))
            .build()
    }

    private fun startAudioAndInference(record: AudioRecord, engine: SeamlessTorchEngine) {
        require(record.state == AudioRecord.STATE_INITIALIZED) { "Android could not initialize AudioRecord." }
        val inputRate = if (mode == CaptureMode.PLAYBACK) 48_000 else 16_000
        val channels = if (mode == CaptureMode.PLAYBACK) 2 else 1
        val chunkBytes = inputRate * channels * 2 * CHUNK_SECONDS
        val glossaryRules = GlossaryStore(this).loadRules()

        record.startRecording()
        require(record.recordingState == AudioRecord.RECORDSTATE_RECORDING) { "Audio capture did not enter the recording state." }
        logger?.event("audio_recording_started rate=$inputRate channels=$channels chunk_seconds=$CHUNK_SECONDS")
        broadcastStatus("Listening locally — Portuguese to English")
        updateNotification("Listening locally — Portuguese to English")

        captureThread = Thread({
            try {
                captureLoop(record, chunkBytes, inputRate, channels)
            } catch (throwable: Throwable) {
                if (running.get()) {
                    logger?.error("capture", throwable)
                    broadcastStatus("Audio capture stopped: ${throwable.message ?: throwable.javaClass.simpleName}")
                    updateNotification("Audio capture stopped — open VozBridge")
                    stopPipeline("capture_failed")
                    stopSelf()
                }
            }
        }, "VozBridge-Capture")
        inferenceThread = Thread({ inferenceLoop(engine, glossaryRules) }, "VozBridge-Inference")
        captureThread?.start()
        inferenceThread?.start()
    }

    private fun captureLoop(record: AudioRecord, chunkBytes: Int, inputRate: Int, channels: Int) {
        val buffer = ByteArray(chunkBytes)
        var consecutiveSilentChunks = 0
        while (running.get()) {
            var total = 0
            while (running.get() && total < buffer.size) {
                val read = record.read(buffer, total, buffer.size - total, AudioRecord.READ_BLOCKING)
                if (read < 0) {
                    error("AudioRecord.read failed with code $read")
                } else if (read == 0) {
                    logger?.event("audio_read_result=0")
                } else {
                    total += read
                }
            }
            if (!running.get()) break
            if (total <= 0) continue

            val prepared = AudioProcessing.pcm16ToModelInput(buffer, total, inputRate, channels)
            logger?.event(
                "chunk samples=${prepared.samples.size} rms_db=${"%.1f".format(prepared.rmsDb)} " +
                    "clipping=${"%.5f".format(prepared.clippingFraction)} signal_quality=${"%.2f".format(prepared.signalQuality)}"
            )
            if (prepared.rmsDb < -55f || prepared.samples.isEmpty()) {
                consecutiveSilentChunks++
                if (consecutiveSilentChunks == 3) {
                    broadcastStatus("No capturable speech detected. The source may be silent or may block playback capture.")
                    logger?.event("three_consecutive_silent_chunks=true")
                }
                continue
            }
            consecutiveSilentChunks = 0
            if (!inferenceQueue.offer(prepared)) {
                inferenceQueue.poll()
                inferenceQueue.offer(prepared)
                logger?.event("inference_backpressure dropped_oldest_chunk=true")
            }
        }
    }

    private fun inferenceLoop(engine: SeamlessTorchEngine, glossaryRules: List<GlossaryRule>) {
        while (running.get() || inferenceQueue.isNotEmpty()) {
            val prepared = inferenceQueue.poll(500, java.util.concurrent.TimeUnit.MILLISECONDS) ?: continue
            try {
                val raw = engine.translatePortugueseToEnglish(prepared.samples)
                val caption = GlossaryRules.apply(raw, glossaryRules)
                if (caption.isBlank()) continue
                logger?.event("translation_completed characters=${caption.length}")
                overlay?.showOrUpdate(caption)
                updateNotification(caption.take(120))
                broadcastCaption(caption, prepared.signalQuality)
            } catch (throwable: Throwable) {
                logger?.error("inference", throwable)
                broadcastStatus("Translation model error: ${throwable.message ?: throwable.javaClass.simpleName}")
                updateNotification("Translation model error — open VozBridge")
                stopPipeline("inference_failed")
                stopSelf()
            }
        }
    }

    private fun startAsForeground(text: String) {
        val notification = buildNotification(text)
        val serviceType = if (mode == CaptureMode.PLAYBACK) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
        } else {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        }
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, notification, serviceType)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(text: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, TranslationCaptureService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(com.zfkirke0109.vozbridge.R.drawable.ic_launcher)
            .setContentTitle("VozBridge live translation")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(openIntent)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .addAction(Notification.Action.Builder(null, "Stop", stopIntent).build())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun updateNotification(text: String) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(com.zfkirke0109.vozbridge.R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(com.zfkirke0109.vozbridge.R.string.notification_channel_description)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun acquireWakeLock() {
        val manager = getSystemService(PowerManager::class.java)
        wakeLock = manager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "VozBridge:Translation").apply {
            setReferenceCounted(false)
            acquire(60 * 60 * 1000L)
        }
    }

    @Synchronized
    private fun stopPipeline(reason: String) {
        if (!running.getAndSet(false)) return
        logger?.event("stopping reason=$reason")
        runCatching { audioRecord?.stop() }
        runCatching { audioRecord?.release() }
        audioRecord = null
        runCatching { mediaProjection?.stop() }
        mediaProjection = null
        overlay?.remove()
        overlay = null
        if (wakeLock?.isHeld == true) runCatching { wakeLock?.release() }
        wakeLock = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        logger?.event("session_stopped")
    }

    override fun onDestroy() {
        stopPipeline("service_destroyed")
        super.onDestroy()
    }

    private fun broadcastStatus(status: String) {
        sendBroadcast(Intent(ACTION_STATUS).setPackage(packageName).putExtra(EXTRA_STATUS, status))
    }

    private fun broadcastCaption(caption: String, signalQuality: Float) {
        sendBroadcast(
            Intent(ACTION_CAPTION)
                .setPackage(packageName)
                .putExtra(EXTRA_CAPTION, caption)
                .putExtra(EXTRA_SIGNAL_QUALITY, signalQuality)
        )
    }

    @Suppress("DEPRECATION")
    private fun projectionIntentFrom(intent: Intent): Intent? = if (Build.VERSION.SDK_INT >= 33) {
        intent.getParcelableExtra(EXTRA_PROJECTION_DATA, Intent::class.java)
    } else {
        intent.getParcelableExtra(EXTRA_PROJECTION_DATA)
    }

    companion object {
        const val ACTION_STOP = "com.zfkirke0109.vozbridge.action.STOP"
        const val ACTION_STATUS = "com.zfkirke0109.vozbridge.action.STATUS"
        const val ACTION_CAPTION = "com.zfkirke0109.vozbridge.action.CAPTION"
        const val EXTRA_MODE = "capture_mode"
        const val EXTRA_PROJECTION_RESULT_CODE = "projection_result_code"
        const val EXTRA_PROJECTION_DATA = "projection_data"
        const val EXTRA_STATUS = "status"
        const val EXTRA_CAPTION = "caption"
        const val EXTRA_SIGNAL_QUALITY = "signal_quality"
        private const val CHANNEL_ID = "vozbridge_translation"
        private const val NOTIFICATION_ID = 7101
        private const val CHUNK_SECONDS = 4
    }
}
