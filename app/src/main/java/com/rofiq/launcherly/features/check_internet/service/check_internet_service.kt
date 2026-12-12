package com.rofiq.launcherly.features.check_internet.service

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import javax.inject.Inject

class CheckInternetService @Inject constructor(private val context: Context) {

    fun registerInternetCallback(onStatusChanged: (Boolean) -> Unit): (() -> Unit)? {
        return try {
            val connectivityManager =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

            val activeNetworks = mutableSetOf<Network>()
            val lock = Any()

            val activeNetwork = connectivityManager.activeNetwork
            val initialCaps = activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }
            val initiallyConnected =
                initialCaps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            if (initiallyConnected) {
                activeNetwork?.let { synchronized(lock) { activeNetworks.add(it) } }
            }
            onStatusChanged(initiallyConnected)

            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
                .build()

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    val hasAny = synchronized(lock) {
                        activeNetworks.add(network)
                        activeNetworks.isNotEmpty()
                    }
                    onStatusChanged(hasAny)
                }

                override fun onLost(network: Network) {
                    val hasAny = synchronized(lock) {
                        activeNetworks.remove(network)
                        activeNetworks.isNotEmpty()
                    }
                    onStatusChanged(hasAny)
                }

                override fun onUnavailable() {
                    val hasAny = synchronized(lock) { activeNetworks.isNotEmpty() }
                    onStatusChanged(hasAny)
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    val hasInternet =
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    val hasAny = synchronized(lock) {
                        if (hasInternet) activeNetworks.add(network)
                        else activeNetworks.remove(network)
                        activeNetworks.isNotEmpty()
                    }
                    onStatusChanged(hasAny)
                }
            }

            connectivityManager.registerNetworkCallback(request, callback)
            val unregister: () -> Unit = {
                runCatching { connectivityManager.unregisterNetworkCallback(callback) }
            }
            unregister
        } catch (e: Exception) {
            e.printStackTrace()
            onStatusChanged(false)
            null
        }
    }
}