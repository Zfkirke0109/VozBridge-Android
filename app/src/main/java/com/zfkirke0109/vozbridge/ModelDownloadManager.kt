package com.zfkirke0109.vozbridge

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object ModelDownloadManager {
    const val MODEL_FILE_NAME = "unity_on_device_s2t.ptl"
    const val MODEL_URL = "https://huggingface.co/facebook/seamless-m4t-unity-small-s2t/resolve/main/unity_on_device_s2t.ptl?download=true"
    const val PUBLISHED_SIZE_LABEL = "about 504 MB currently (the upstream model card says 637 MB)"
    private const val MINIMUM_PLAUSIBLE_BYTES = 450_000_000L
    private const val EXPECTED_SHA256 = "834591dbf6df69dd08f93ab303b7d506df8830552b8472818cc16c7564b2b9df"

    fun modelFile(context: Context): File = File(File(context.filesDir, "models"), MODEL_FILE_NAME)

    fun isModelReady(context: Context): Boolean {
        val file = modelFile(context)
        return file.isFile && file.length() >= MINIMUM_PLAUSIBLE_BYTES
    }

    fun download(
        context: Context,
        onProgress: (downloaded: Long, total: Long) -> Unit,
        onComplete: (Result<File>) -> Unit
    ) {
        val main = Handler(Looper.getMainLooper())
        Thread({
            val result = runCatching {
                val destination = modelFile(context)
                destination.parentFile?.mkdirs()
                val temporary = File(destination.parentFile, "$MODEL_FILE_NAME.part")
                if (temporary.exists()) temporary.delete()

                require(destination.parentFile?.usableSpace ?: 0L > 750_000_000L) {
                    "At least 750 MB of free app-storage space is required."
                }

                val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 30_000
                    readTimeout = 60_000
                    instanceFollowRedirects = true
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "VozBridge/1.0-alpha1 Android")
                }

                try {
                    val response = connection.responseCode
                    require(response in 200..299) {
                        "Model server returned HTTP $response. Download through a browser and use Import model file."
                    }
                    val total = connection.contentLengthLong
                    connection.inputStream.use { input ->
                        FileOutputStream(temporary).use { output ->
                            val buffer = ByteArray(1024 * 1024)
                            var downloaded = 0L
                            var lastReported = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read < 0) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (downloaded - lastReported >= 4L * 1024 * 1024) {
                                    lastReported = downloaded
                                    val progressDownloaded = downloaded
                                    val progressTotal = total
                                    main.post { onProgress(progressDownloaded, progressTotal) }
                                }
                            }
                            output.fd.sync()
                        }
                    }
                } finally {
                    connection.disconnect()
                }

                require(temporary.length() >= MINIMUM_PLAUSIBLE_BYTES) {
                    "Downloaded file is unexpectedly small (${temporary.length()} bytes)."
                }
                if (destination.exists() && !destination.delete()) {
                    error("Could not replace the old model file.")
                }
                require(temporary.renameTo(destination)) { "Could not finalize the model file." }
                verifyAndWriteMetadata(destination)
                destination
            }
            main.post { onComplete(result) }
        }, "VozBridge-ModelDownload").start()
    }

    fun importFromUri(context: Context, uri: Uri, onComplete: (Result<File>) -> Unit) {
        val main = Handler(Looper.getMainLooper())
        Thread({
            val result = runCatching {
                val destination = modelFile(context)
                destination.parentFile?.mkdirs()
                val temporary = File(destination.parentFile, "$MODEL_FILE_NAME.importing")
                if (temporary.exists()) temporary.delete()

                context.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input) { "Android could not open the selected file." }
                    FileOutputStream(temporary).use { output ->
                        input.copyTo(output, 1024 * 1024)
                        output.fd.sync()
                    }
                }
                require(temporary.length() >= MINIMUM_PLAUSIBLE_BYTES) {
                    "Selected file is too small to be the published model (${temporary.length()} bytes)."
                }
                if (destination.exists() && !destination.delete()) error("Could not replace old model.")
                require(temporary.renameTo(destination)) { "Could not finalize imported model." }
                verifyAndWriteMetadata(destination)
                destination
            }
            main.post { onComplete(result) }
        }, "VozBridge-ModelImport").start()
    }

    private fun verifyAndWriteMetadata(model: File) {
        val hash = sha256(model)
        if (!hash.equals(EXPECTED_SHA256, ignoreCase = true)) {
            model.delete()
            error(
                "Model SHA-256 did not match the audited upstream file. " +
                    "Expected $EXPECTED_SHA256 but received $hash. Update VozBridge if Meta has published a new checkpoint."
            )
        }
        File(model.parentFile, "model-metadata.txt").writeText(
            "file=${model.name}\nbytes=${model.length()}\nsha256=$hash\nsource=$MODEL_URL\n"
        )
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(1024 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}
