package com.syzygyhub.ui.android.components.display

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syzygyhub.foundation.contracts.analytics.AnalyticsValue
import com.syzygyhub.foundation.contracts.logging.LogLevel
import com.syzygyhub.ui.android.ImageServer
import com.syzygyhub.ui.android.RecordingAnalytics
import com.syzygyhub.ui.android.RecordingLogger
import com.syzygyhub.ui.android.head
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

private val png: ByteArray by lazy {
    ByteArrayOutputStream()
        .also { Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it) }
        .toByteArray()
}

@RunWith(AndroidJUnit4::class)
class ImageLoadTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val limit = 1_000L

    private val server =
        ImageServer { path, out ->
            when (path.substringBefore('?')) {
                "/ok" -> {
                    out.head("200 OK", "Content-Length: ${png.size}")
                    out.write(png)
                }
                "/moved" -> out.head("302 Found", "Location: /ok?moved")
                "/to-file" -> out.head("302 Found", "Location: file:///etc/hosts")
                "/created" -> {
                    out.head("203 Non-Authoritative Information", "Content-Length: ${png.size}")
                    out.write(png)
                }
                "/loop" -> out.head("302 Found", "Location: /loop")
                "/declared" -> out.head("200 OK", "Content-Length: ${limit + 1}")
                "/undeclared" -> {
                    out.head("200 OK")
                    out.write(ByteArray(limit.toInt() + 1))
                }
                "/trickle" -> {
                    out.head("200 OK")
                    repeat(100) {
                        out.write(1)
                        out.flush()
                        Thread.sleep(50)
                    }
                }
                "/text" -> {
                    out.head("200 OK")
                    out.write("not an image".toByteArray())
                }
                else -> out.head("404 Not Found", "Content-Length: 0")
            }
        }

    @After
    fun tearDown() = server.close()

    private fun load(
        url: String,
        timeoutMs: Long = IMAGE_TIMEOUT_MS,
        maxBytes: Long = limit,
    ): ImageLoadState = runBlocking { loadImage(context, url, timeoutMs, maxBytes) }

    private fun reason(path: String) = (load(server.base + path) as ImageLoadState.Failure).reason

    @Test
    fun theLimitsAreFifteenSecondsAndTenMegabytes() {
        assertEquals(15_000L, IMAGE_TIMEOUT_MS)
        assertEquals(10L * 1024 * 1024, MAX_IMAGE_BYTES)
    }

    @Test
    fun anImageLoadsAlsoThroughARedirect() {
        assertTrue(load("${server.base}/ok") is ImageLoadState.Success)
        assertTrue(load("${server.base}/moved") is ImageLoadState.Success)
    }

    @Test
    fun onlyHttpAndHttpsLoadAlsoAfterARedirect() {
        listOf("file:///etc/hosts", "ftp://h.test/a.png", "content://media/1", "data:image/png;base64,AA==", "x")
            .forEach { assertEquals(it, ImageLoadState.Failure("unsupported_address"), load(it)) }
        assertEquals("redirect", reason("/to-file"))
        assertEquals("redirect", reason("/loop"))
    }

    @Test
    fun aTooLargeImageIsRefusedByItsLengthAndWhileReading() {
        assertEquals("too_large", reason("/declared"))
        assertEquals("too_large", reason("/undeclared"))
        // Refusals are not retried.
        assertEquals(2, server.requests.get())
    }

    @Test
    fun theWholeLoadIsTimed() {
        val start = System.nanoTime()

        val result = load("${server.base}/trickle", timeoutMs = 700)

        assertEquals(ImageLoadState.Failure("timeout"), result)
        assertTrue((System.nanoTime() - start) / 1_000_000 < 3_000)
    }

    @Test
    fun anHttpStatusErrorIsNotRetriedButABadImageIsRetriedOnce() {
        assertEquals("http_status", reason("/missing"))
        assertEquals(1, server.requests.get())
        assertEquals("invalid_image", reason("/text"))
        assertEquals(3, server.requests.get())
    }

    @Test
    fun anySuccessStatusLoads() {
        assertTrue(load("${server.base}/created") is ImageLoadState.Success)
    }

    @Test
    fun anAddressWithNoHostOrLeadingWhiteSpaceIsUnsupported() {
        listOf("http:///a.png", " ${server.base}/ok", "\n${server.base}/ok", "\u00a0${server.base}/ok")
            .forEach { assertEquals(it, ImageLoadState.Failure("unsupported_address"), load(it)) }
        assertEquals(0, server.requests.get())
    }

    @Test
    fun theHostIsReportedWithoutIpv6Brackets() {
        val logger = RecordingLogger()

        reportImageFailure("http://[::1]:8080/a.png", "network", logger, null)

        assertEquals("::1", logger.entries.single().metadata["host"])
    }

    @Test
    fun aFailureIsReportedWithTheHostAndReasonOnly() {
        val logger = RecordingLogger()
        val analytics = RecordingAnalytics()
        compose.setContent {
            LazyImageView(
                "http://user:secret@127.0.0.1:1/private/cat.png?token=abc",
                logger = logger,
                analytics = analytics,
                contentDescription = "Cat",
            )
        }

        compose.waitUntil(10_000) { analytics.events.isNotEmpty() }
        compose.onNodeWithContentDescription("Cat, Image failed to load").assertExists()

        val entry = logger.entries.single()
        assertEquals(LogLevel.WARNING, entry.level)
        assertEquals(mapOf("host" to "127.0.0.1", "reason" to "network"), entry.metadata)
        assertEquals("Image load failed", entry.message)
        assertEquals("image_load_failed", analytics.events.single().name)
        assertEquals(
            mapOf("host" to AnalyticsValue.of("127.0.0.1"), "reason" to AnalyticsValue.of("network")),
            analytics.events.single().properties,
        )
    }
}
