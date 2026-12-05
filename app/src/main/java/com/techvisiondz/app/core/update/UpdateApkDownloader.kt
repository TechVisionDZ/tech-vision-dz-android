package com.techvisiondz.app.core.update

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Downloads the update APK to the dedicated [UpdateStash] location.
 *
 * The URL is validated against [UpdateHostPolicy] before the request is built;
 * every redirect hop is validated again by the shared client's interceptor.
 * Bytes stream straight to disk, so the process never holds the APK in memory.
 *
 * Resume: when a partial file exists it is continued with an HTTP `Range`
 * request (`206 Partial Content`). A server that ignores the range restarts the
 * download safely (`200 OK` truncates the file). A partial file is kept on a
 * transient failure so pressing retry resumes instead of re-downloading, and it
 * is deleted by the verifier whenever the hash does not match.
 */
interface UpdateApkDownloader {
    suspend fun download(url: String, dest: File, onProgress: (Float?) -> Unit)
}

class OkHttpUpdateApkDownloader(
    private val client: OkHttpClient = UpdateHttpClient.newClient(),
) : UpdateApkDownloader {

    override suspend fun download(
        url: String,
        dest: File,
        onProgress: (Float?) -> Unit,
    ): Unit = withContext(Dispatchers.IO) {
        if (!UpdateHostPolicy.isTrustedUrl(url)) {
            throw UntrustedUpdateUrlException("APK URL rejected: $url")
        }

        val existingBytes = if (dest.isFile) dest.length() else 0L
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.android.package-archive")
            .apply {
                if (existingBytes > 0L) {
                    header("Range", "bytes=$existingBytes-")
                }
            }
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    // A partial file that already contains the full object makes
                    // `Range: bytes=N-` unsatisfiable. Drop it and restart once
                    // from zero instead of leaving the retry permanently stuck.
                    if (response.code == 416 && existingBytes > 0L) {
                        dest.delete()
                        return@withContext download(url, dest, onProgress)
                    }
                    UpdateHttpClient.throwForResponse(response, "APK")
                }
                val body = response.body
                    ?: throw UpdateTransportException("APK response had no body")

                val resumed = response.code == 206 && existingBytes > 0L
                if (!resumed && dest.exists()) {
                    dest.delete()
                }
                val startBytes = if (resumed) existingBytes else 0L
                val declared = body.contentLength()
                val total = if (declared > 0) startBytes + declared else -1L

                body.byteStream().use { input ->
                    FileOutputStream(dest, resumed).buffered().use { output ->
                        val buffer = ByteArray(BUFFER_SIZE)
                        var read: Int
                        var downloaded = startBytes
                        while (input.read(buffer).also { read = it } != -1) {
                            currentCoroutineContext().ensureActive()
                            output.write(buffer, 0, read)
                            downloaded += read
                            onProgress(
                                if (total > 0) {
                                    (downloaded.toFloat() / total).coerceIn(0f, 1f)
                                } else {
                                    null
                                },
                            )
                        }
                    }
                }
                onProgress(1f)
            }
        } catch (e: CancellationException) {
            // Keep the partial file so the next attempt can resume.
            throw e
        } catch (e: UpdateTransportException) {
            throw e
        } catch (e: IOException) {
            throw UpdateTransportException("APK download failed", e)
        }
    }

    private companion object {
        const val BUFFER_SIZE = 8 * 1024
    }
}
