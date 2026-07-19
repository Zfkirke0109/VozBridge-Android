package com.zfkirke0109.vozbridge

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.method.LinkMovementMethod
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private lateinit var modelText: TextView
    private lateinit var captionText: TextView
    private lateinit var glossaryEditor: EditText
    private lateinit var projectionManager: MediaProjectionManager
    private var pendingStartMode: CaptureMode? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                TranslationCaptureService.ACTION_STATUS -> {
                    statusText.text = intent.getStringExtra(TranslationCaptureService.EXTRA_STATUS) ?: "Status updated"
                }
                TranslationCaptureService.ACTION_CAPTION -> {
                    val caption = intent.getStringExtra(TranslationCaptureService.EXTRA_CAPTION).orEmpty()
                    val quality = intent.getFloatExtra(TranslationCaptureService.EXTRA_SIGNAL_QUALITY, 0f)
                    captionText.text = "Latest caption\n$caption\n\nSignal quality: ${(quality * 100).toInt()}% (not model confidence)"
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectionManager = getSystemService(MediaProjectionManager::class.java)
        setContentView(buildUi())
        registerLocalReceiver()
        requestNotificationPermissionIfNeeded()
        refreshModelStatus()
    }

    private fun buildUi(): ScrollView {
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(40))
        }

        container.addView(TextView(this).apply {
            text = "VozBridge"
            textSize = 30f
            setTypeface(typeface, Typeface.BOLD)
        })
        container.addView(TextView(this).apply {
            text = "Brazilian Portuguese → natural English captions, processed on your phone."
            textSize = 17f
            setPadding(0, dp(6), 0, dp(20))
        })

        modelText = sectionText("Checking model…")
        container.addView(modelText)

        container.addView(Button(this).apply {
            text = "Download research model (~504 MB current file)"
            setOnClickListener { showModelLicenseDialog { downloadModel() } }
        })
        container.addView(Button(this).apply {
            text = "Import model file"
            setOnClickListener {
                showModelLicenseDialog {
                    startActivityForResult(
                        Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                        },
                        REQUEST_IMPORT_MODEL
                    )
                }
            }
        })
        container.addView(Button(this).apply {
            text = "Allow floating captions"
            setOnClickListener { requestOverlayPermission() }
        })

        statusText = sectionText("Stopped")
        container.addView(statusText)

        container.addView(Button(this).apply {
            text = "Translate app audio"
            setOnClickListener { startPlaybackCapture() }
        })
        container.addView(Button(this).apply {
            text = "Translate through microphone"
            setOnClickListener { startMicrophoneCapture() }
        })
        container.addView(Button(this).apply {
            text = "Stop translation"
            setOnClickListener {
                startService(Intent(this@MainActivity, TranslationCaptureService::class.java).setAction(TranslationCaptureService.ACTION_STOP))
                statusText.text = "Stopping…"
            }
        })

        captionText = sectionText("Latest caption will appear here and in the floating overlay.")
        container.addView(captionText)

        container.addView(TextView(this).apply {
            text = "Personal glossary"
            textSize = 21f
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(6))
        })
        container.addView(TextView(this).apply {
            text = "One rule per line: phrase => preferred English. Add friends’ names, slang, places, and corrections."
            textSize = 15f
        })
        glossaryEditor = EditText(this).apply {
            minLines = 7
            gravity = Gravity.TOP or Gravity.START
            setText(GlossaryStore(this@MainActivity).loadText())
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        container.addView(glossaryEditor)
        container.addView(Button(this).apply {
            text = "Save glossary"
            setOnClickListener {
                GlossaryStore(this@MainActivity).saveText(glossaryEditor.text.toString())
                toast("Glossary saved. Restart translation to load new rules.")
            }
        })

        container.addView(TextView(this).apply {
            text = "Research and privacy notice"
            textSize = 21f
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(6))
        })
        container.addView(TextView(this).apply {
            text = "This research build does not upload audio or store transcripts. Source apps may block playback capture. The current official model file is about 504 MB (the model card still lists 637 MB) and is licensed CC BY-NC 4.0 for noncommercial use."
            textSize = 15f
            movementMethod = LinkMovementMethod.getInstance()
        })

        return ScrollView(this).apply { addView(container) }
    }

    private fun sectionText(value: String) = TextView(this).apply {
        text = value
        textSize = 16f
        setPadding(0, 18, 0, 18)
    }

    private fun showModelLicenseDialog(onAccepted: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 0)
        }
        box.addView(TextView(this).apply {
            text = "The model is provided by Meta, is not part of VozBridge, and is licensed CC BY-NC 4.0. It is for attribution-based noncommercial use. The current official file is about 504 MB (the model card says 637 MB) and may require more than 750 MB free during installation."
            textSize = 16f
        })
        val accepted = CheckBox(this).apply {
            text = "I understand this is a noncommercial research model with a separate license."
        }
        box.addView(accepted)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Model license notice")
            .setView(box)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (!accepted.isChecked) {
                    toast("Read and check the license notice first.")
                } else {
                    dialog.dismiss()
                    onAccepted()
                }
            }
        }
        dialog.show()
    }

    private fun downloadModel() {
        statusText.text = "Downloading model… keep VozBridge open."
        ModelDownloadManager.download(
            this,
            onProgress = { downloaded, total ->
                statusText.text = if (total > 0) {
                    "Downloading model: ${(downloaded * 100 / total)}% (${formatBytes(downloaded)} / ${formatBytes(total)})"
                } else {
                    "Downloading model: ${formatBytes(downloaded)}"
                }
            },
            onComplete = { result ->
                result.onSuccess {
                    statusText.text = "Model installed. SHA-256 metadata saved locally."
                    refreshModelStatus()
                }.onFailure {
                    statusText.text = "Model download failed: ${it.message}"
                }
            }
        )
    }

    private fun startPlaybackCapture() {
        if (!ensureModel()) return
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            pendingStartMode = CaptureMode.PLAYBACK
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_RECORD_AUDIO)
            return
        }
        if (!Settings.canDrawOverlays(this)) toast("Floating captions are not allowed yet; captions will still appear in the notification.")
        startActivityForResult(projectionManager.createScreenCaptureIntent(), REQUEST_MEDIA_PROJECTION)
    }

    private fun startMicrophoneCapture() {
        if (!ensureModel()) return
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            pendingStartMode = CaptureMode.MICROPHONE
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_RECORD_AUDIO)
            return
        }
        launchService(CaptureMode.MICROPHONE)
    }

    private fun launchService(mode: CaptureMode, resultCode: Int? = null, projectionData: Intent? = null) {
        val intent = Intent(this, TranslationCaptureService::class.java)
            .putExtra(TranslationCaptureService.EXTRA_MODE, mode.name)
        if (resultCode != null && projectionData != null) {
            intent.putExtra(TranslationCaptureService.EXTRA_PROJECTION_RESULT_CODE, resultCode)
            intent.putExtra(TranslationCaptureService.EXTRA_PROJECTION_DATA, projectionData)
        }
        startForegroundService(intent)
        statusText.text = "Starting ${mode.name.lowercase()} translation…"
    }

    private fun ensureModel(): Boolean {
        if (!ModelDownloadManager.isModelReady(this)) {
            statusText.text = "Install or import the research model first."
            return false
        }
        return true
    }

    private fun requestOverlayPermission() {
        startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        )
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_MEDIA_PROJECTION -> {
                if (resultCode == RESULT_OK && data != null) {
                    launchService(CaptureMode.PLAYBACK, resultCode, data)
                } else {
                    statusText.text = "Playback capture was canceled. Microphone mode is still available."
                }
            }
            REQUEST_IMPORT_MODEL -> {
                val uri = data?.data ?: return
                statusText.text = "Importing and hashing model…"
                ModelDownloadManager.importFromUri(this, uri) { result ->
                    result.onSuccess {
                        statusText.text = "Model imported."
                        refreshModelStatus()
                    }.onFailure {
                        statusText.text = "Model import failed: ${it.message}"
                    }
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_RECORD_AUDIO) {
            val granted = grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
            val pending = pendingStartMode
            pendingStartMode = null
            if (granted && pending == CaptureMode.MICROPHONE) launchService(CaptureMode.MICROPHONE)
            else if (granted && pending == CaptureMode.PLAYBACK) startPlaybackCapture()
            else statusText.text = "Audio-recording permission was denied."
        }
    }

    private fun refreshModelStatus() {
        val file = ModelDownloadManager.modelFile(this)
        modelText.text = if (ModelDownloadManager.isModelReady(this)) {
            "Model ready: ${formatBytes(file.length())}\n${file.absolutePath}"
        } else {
            "Model not installed. The V1 S2T checkpoint is ${ModelDownloadManager.PUBLISHED_SIZE_LABEL}."
        }
    }

    private fun registerLocalReceiver() {
        val filter = IntentFilter().apply {
            addAction(TranslationCaptureService.ACTION_STATUS)
            addAction(TranslationCaptureService.ACTION_CAPTION)
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(receiver, filter)
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(receiver) }
        super.onDestroy()
    }

    private fun formatBytes(bytes: Long): String = when {
        bytes >= 1_000_000_000L -> "%.2f GB".format(bytes / 1_000_000_000.0)
        bytes >= 1_000_000L -> "%.1f MB".format(bytes / 1_000_000.0)
        else -> "$bytes bytes"
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    companion object {
        private const val REQUEST_MEDIA_PROJECTION = 2001
        private const val REQUEST_IMPORT_MODEL = 2002
        private const val REQUEST_RECORD_AUDIO = 2003
        private const val REQUEST_NOTIFICATIONS = 2004
    }
}
