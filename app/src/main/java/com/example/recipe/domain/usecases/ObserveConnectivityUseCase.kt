package com.example.recipe.domain.usecases

import com.example.recipe.domain.NetworkMonitor
import kotlinx.coroutines.flow.Flow


/**
 * Thin wrapper that exposes [NetworkMonitor.isOnline] as a use case,
 * keeping the domain layer independent of Android's ConnectivityManager.
 *
 * ViewModels can collect this to show/hide offline banners.
 */
class ObserveConnectivityUseCase(
    private val networkMonitor: NetworkMonitor
) {
    operator fun invoke(): Flow<Boolean> = networkMonitor.isOnline
}
