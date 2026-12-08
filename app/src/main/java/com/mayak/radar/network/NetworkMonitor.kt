package com.mayak.radar.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class InternetTransport {
    NONE,
    WIFI,
    CELLULAR,
    OTHER
}

data class NetworkStatus(
    val isValidatedOnline: Boolean = false,
    val transport: InternetTransport = InternetTransport.NONE
)

/**
 * Real-time Android NetworkCallback monitor with NET_CAPABILITY_VALIDATED.
 * Instantly detects Wi-Fi / Cellular availability, airplane mode, and captive portals
 * (e.g. airport Wi-Fi requiring login) so Mayak switches seamlessly to Bluetooth/Wi-Fi Direct Mesh.
 */
class NetworkMonitor(context: Context) {
    private val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _status = MutableStateFlow(readCurrentStatus())
    val status: StateFlow<NetworkStatus> = _status.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _status.value = readCurrentStatus()
        }

        override fun onLost(network: Network) {
            _status.value = readCurrentStatus()
        }

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            _status.value = readCurrentStatus()
        }
    }

    fun start() {
        _status.value = readCurrentStatus()
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            cm.registerNetworkCallback(request, callback)
        } catch (_: Exception) {
        }
    }

    fun stop() {
        try {
            cm.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        }
    }

    private fun readCurrentStatus(): NetworkStatus {
        val active = cm.activeNetwork ?: return NetworkStatus(false, InternetTransport.NONE)
        val caps = cm.getNetworkCapabilities(active) ?: return NetworkStatus(false, InternetTransport.NONE)
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        if (!hasInternet || !isValidated) {
            return NetworkStatus(false, InternetTransport.NONE)
        }
        val transport = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> InternetTransport.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> InternetTransport.CELLULAR
            else -> InternetTransport.OTHER
        }
        return NetworkStatus(true, transport)
    }
}
