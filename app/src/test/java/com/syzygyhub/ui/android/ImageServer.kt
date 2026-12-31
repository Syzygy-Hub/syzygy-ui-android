package com.syzygyhub.ui.android

import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/** A local server; [respond] writes the whole reply for a path. */
class ImageServer(
    private val respond: (String, OutputStream) -> Unit,
) : AutoCloseable {
    private val server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
    val requests = AtomicInteger()
    val base = "http://127.0.0.1:${server.localPort}"

    init {
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val socket = runCatching { server.accept() }.getOrNull() ?: break
                thread(isDaemon = true) { socket.use { serve(it) } }
            }
        }
    }

    private fun serve(socket: Socket) {
        val reader = socket.getInputStream().bufferedReader()
        val path = reader.readLine()?.split(' ')?.get(1) ?: return
        while (!reader.readLine().isNullOrEmpty()) Unit
        requests.incrementAndGet()
        // The client hanging up early is expected.
        runCatching { respond(path, socket.getOutputStream()) }
    }

    override fun close() = server.close()
}

fun OutputStream.head(
    status: String,
    vararg headers: String,
) = write("HTTP/1.1 $status\r\n${headers.joinToString("") { "$it\r\n" }}Connection: close\r\n\r\n".toByteArray())
