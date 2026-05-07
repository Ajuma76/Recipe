package com.example.recipe.domain

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Wraps Android's [ConnectivityManager] in a reactive Flow.
 *
 * Emits [NetworkStatus.Available] when any network with internet
 * capability comes online, and [NetworkStatus.Unavailable] when all
 * such networks are lost.
 *
 * Usage:
 *   networkMonitor.networkStatus.collect { status -> ... }
 *   networkMonitor.isOnline.collect { online -> ... }
 */
class NetworkMonitor(context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    sealed class NetworkStatus {
        data object Available : NetworkStatus()
        data object Unavailable : NetworkStatus()
    }

    val networkStatus: Flow<NetworkStatus> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(NetworkStatus.Available)
            }

            override fun onLost(network: Network) {
                trySend(NetworkStatus.Unavailable)
            }

            override fun onUnavailable() {
                trySend(NetworkStatus.Unavailable)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            .build()

        // Emit initial state before any callbacks fire
        val initialStatus = if (isCurrentlyOnline()) {
            NetworkStatus.Available
        } else {
            NetworkStatus.Unavailable
        }
        trySend(initialStatus)

        connectivityManager.registerNetworkCallback(request, callback)

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()

    /** Convenience Flow<Boolean> — true when online. */
    val isOnline: Flow<Boolean> = networkStatus.map { it is NetworkStatus.Available }

    /**
     * Synchronous check — use sparingly (e.g. in Workers or one-shot checks).
     * Prefer [isOnline] Flow for reactive UI state.
     */
    fun isCurrentlyOnline(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}