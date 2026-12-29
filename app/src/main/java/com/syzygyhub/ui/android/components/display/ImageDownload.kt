package com.syzygyhub.ui.android.components.display

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.SocketTimeoutException
import java.net.URL

internal const val MAX_IMAGE_BYTES = 10L * 1024 * 1024
internal const val IMAGE_TIMEOUT_MS = 15_000L
private const val MAX_REDIRECTS = 5
private const val BUFFER_BYTES = 16 * 1024

/** A load that must not be tried again. [reason] is safe to log. */
internal class ImageRefused(
    val reason: String,
) : Exception(reason)

/** A load that may be tried again. [reason] is safe to log. */
internal class ImageLoadException(
    val reason: String,
    cause: Throwable? = null,
) : IOException(reason, cause)

/** [address] as an `http` or `https` URL with a host, or null for anything else. */
internal fun webAddress(address: String): URL? {
    // URL() would trim leading white space and accept the rest.
    val first = address.firstOrNull() ?: return null
    if (first <= ' ' || first.isWhitespace()) return null
    return try {
        URL(address).takeIf { (it.protocol == "http" || it.protocol == "https") && it.host.isNotEmpty() }
    } catch (e: MalformedURLException) {
        null
    }
}

/** The address [location] sends the load on to; it must be an `http` or `https` one. */
private fun redirectTarget(
    from: URL,
    location: String,
): URL =
    try {
        webAddress(URL(from, location).toString())
    } catch (e: MalformedURLException) {
        null
    } ?: throw ImageRefused("redirect")

/** Downloads run apart from their caller, so a stalled socket cannot hold up a cancellation. */
private val downloads = CoroutineScope(SupervisorJob() + Dispatchers.IO)

private class Download(
    private val maxBytes: Long,
    private val timeoutMs: Int,
) {
    @Volatile
    private var connection: HttpURLConnection? = null

    @Volatile
    private var cancelled = false

    fun cancel() {
        cancelled = true
        connection?.disconnect()
    }

    /** Follows redirects by hand so that each address is checked. */
    fun read(start: URL): ByteArray {
        var url = start
        repeat(MAX_REDIRECTS + 1) {
            val open = url.openConnection() as HttpURLConnection
            connection = open
            // A connection read to the end is left open so it can be reused.
            var finished = false
            try {
                if (cancelled) throw ImageRefused("cancelled")
                open.instanceFollowRedirects = false
                open.connectTimeout = timeoutMs
                open.readTimeout = timeoutMs
                val status = open.responseCode
                if (status in 300..399) {
                    val location = open.getHeaderField("Location") ?: throw ImageRefused("http_status")
                    url = redirectTarget(url, location)
                } else if (status < 0) {
                    // Not an HTTP reply.
                    throw ImageLoadException("network")
                } else if (status !in 200..299) {
                    throw ImageRefused("http_status")
                } else {
                    return body(open).also { finished = true }
                }
            } finally {
                if (!finished) open.disconnect()
            }
        }
        throw ImageRefused("redirect")
    }

    private fun body(open: HttpURLConnection): ByteArray {
        if (open.contentLengthLong > maxBytes) throw ImageRefused("too_large")
        val bytes = ByteArrayOutputStream()
        val buffer = ByteArray(BUFFER_BYTES)
        open.inputStream.use { input ->
            while (!cancelled) {
                val count = input.read(buffer)
                if (count < 0) return bytes.toByteArray()
                if (bytes.size() + count > maxBytes) throw ImageRefused("too_large")
                bytes.write(buffer, 0, count)
            }
        }
        throw ImageRefused("cancelled")
    }
}

/**
 * The bytes at [url], at most [maxBytes] of them, checked against the declared length and while
 * reading. Cancelling the caller closes the connection. [timeoutMs] bounds each connect and read;
 * the caller bounds the whole load.
 */
internal suspend fun downloadImage(
    url: URL,
    maxBytes: Long = MAX_IMAGE_BYTES,
    timeoutMs: Long = IMAGE_TIMEOUT_MS,
): ByteArray {
    val download = Download(maxBytes, timeoutMs.toInt())
    val result =
        downloads.async {
            try {
                Result.success(download.read(url))
            } catch (e: ImageRefused) {
                Result.failure(e)
            } catch (e: ImageLoadException) {
                Result.failure(e)
            } catch (e: SocketTimeoutException) {
                Result.failure(ImageLoadException("timeout", e))
            } catch (e: IOException) {
                Result.failure(ImageLoadException("network", e))
            } catch (e: RuntimeException) {
                // For example SecurityException without the INTERNET permission.
                Result.failure(ImageLoadException("network", e))
            }
        }
    try {
        return result.await().getOrThrow()
    } finally {
        if (!result.isCompleted) downloads.launch { download.cancel() }
    }
}
