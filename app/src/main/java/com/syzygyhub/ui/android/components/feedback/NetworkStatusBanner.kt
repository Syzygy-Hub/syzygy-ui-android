package com.syzygyhub.ui.android.components.feedback

import android.annotation.SuppressLint
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.syzygyhub.foundation.contracts.connectivity.ConnectivityProvider
import com.syzygyhub.foundation.contracts.connectivity.ConnectivityState
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** Where a [NetworkStatusBanner] anchors within its container. */
enum class NetworkBannerAlignment { TOP, BOTTOM }

/** Whether the default network can reach the internet right now. No active network means offline. */
@SuppressLint("MissingPermission")
private fun ConnectivityManager.isOnline(): Boolean =
    activeNetwork
        ?.let { getNetworkCapabilities(it) }
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

/**
 * Observes connectivity with `ConnectivityManager.NetworkCallback`. The library's manifest declares
 * `ACCESS_NETWORK_STATE`. The first value is read synchronously, so launching offline shows offline.
 */
@SuppressLint("MissingPermission")
@Composable
private fun rememberIsOnline(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(ConnectivityManager::class.java) }
    var isOnline by remember(manager) { mutableStateOf(manager?.isOnline() ?: true) }
    DisposableEffect(manager) {
        val callback =
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    isOnline = true
                }

                override fun onLost(network: Network) {
                    isOnline = false
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities,
                ) {
                    isOnline = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                }
            }
        manager?.registerDefaultNetworkCallback(callback)
        onDispose { manager?.unregisterNetworkCallback(callback) }
    }
    return isOnline
}

/**
 * A top- or bottom-anchored banner shown while the device is offline. Pass [isOnline] to drive it
 * from your own network state; `null` (the default) uses the device's connectivity.
 */
@Composable
fun NetworkStatusBanner(
    modifier: Modifier = Modifier,
    alignment: NetworkBannerAlignment = NetworkBannerAlignment.TOP,
    isOnline: Boolean? = null,
    message: String? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val online = isOnline ?: rememberIsOnline()

        AnimatedVisibility(
            visible = !online,
            enter = slideInVertically { if (alignment == NetworkBannerAlignment.TOP) -it else it },
            exit = slideOutVertically { if (alignment == NetworkBannerAlignment.TOP) -it else it },
            modifier = modifier,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(theme.colors.destructive)
                        .padding(theme.spacing.sm)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = message ?: theme.strings.noInternetConnection,
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.colors.onDestructive,
                )
            }
        }
    }
}

/**
 * A [NetworkStatusBanner] driven by a Foundation [ConnectivityProvider]: shown only while it reports
 * disconnected, never while unknown. The provider stays yours; the banner does not dispose it.
 */
@Composable
fun NetworkStatusBanner(
    provider: ConnectivityProvider,
    modifier: Modifier = Modifier,
    alignment: NetworkBannerAlignment = NetworkBannerAlignment.TOP,
    message: String? = null,
    theme: SyzygyTheme? = null,
) {
    key(provider) {
        val state by provider.state.collectAsState()
        NetworkStatusBanner(
            modifier = modifier,
            alignment = alignment,
            isOnline = state != ConnectivityState.DISCONNECTED,
            message = message,
            theme = theme,
        )
    }
}
