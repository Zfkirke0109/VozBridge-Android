package com.zfkirke0109.vozbridge

import android.content.Context
import java.io.File
import java.time.Instant

class SessionLogger(context: Context) {
    private val logDirectory = File(context.filesDir, "logs").apply { mkdirs() }
    val file = File(logDirectory, "session-${System.currentTimeMillis()}.log")
    private val lock = Any()

    init {
        event("session_started app=0.1.0-research transcript_logging=false audio_logging=false")
    }

    fun event(message: String) {
        val safe = message.replace('\n', ' ').replace('\r', ' ')
        synchronized(lock) {
            file.appendText("${Instant.now()} $safe\n")
        }
    }

    fun error(stage: String, throwable: Throwable) {
        event("error stage=$stage type=${throwable.javaClass.name} message=${throwable.message ?: "none"}")
    }
}
