package io.github.farerworks.wifibest.measure

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import java.net.Inet4Address

/** What Android tells about the current Wi-Fi link. Every field is null when Android does not say. */
data class ConnectionDetails(
    /** Wi-Fi generation in the current link: 4, 5, 6 or 7. 0 means older than Wi-Fi 4. */
    val generation: Int? = null,
    val frequencyMhz: Int? = null,
    val rssiDbm: Int? = null,
    /** Highest rate the phone and router agreed on right now, each way, in Mbps. */
    val linkDownMbps: Int? = null,
    val linkUpMbps: Int? = null,
    val myAddress: String? = null,
    val routerAddress: String? = null,
    val dns: List<String> = emptyList(),
) {
    companion object {
        /** Wi-Fi 4 and older: a router (or phone) this old usually caps the speed. */
        fun isOld(generation: Int?) = generation != null && generation <= 4

        /** WifiInfo.WIFI_STANDARD_* to the Wi-Fi generation people know. */
        fun generationOf(standard: Int): Int? = when (standard) {
            1 -> 0 // legacy a/b/g
            4 -> 4 // 802.11n
            5 -> 5 // 802.11ac
            6 -> 6 // 802.11ax
            8 -> 7 // 802.11be
            else -> null
        }

        /** Reads the connected Wi-Fi. Needs no extra permission beyond what the scan already has. */
        @Suppress("DEPRECATION")
        fun read(context: Context): ConnectionDetails? {
            val cm = context.getSystemService(ConnectivityManager::class.java)
            val network = cm.allNetworks.firstOrNull {
                cm.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            } ?: return null
            val info = context.applicationContext.getSystemService(WifiManager::class.java)?.connectionInfo
            val lp = cm.getLinkProperties(network)
            val gen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && info != null) generationOf(info.wifiStandard) else null
            val down = when {
                info == null -> null
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> info.rxLinkSpeedMbps.takeIf { it > 0 } ?: info.linkSpeed
                else -> info.linkSpeed
            }?.takeIf { it > 0 }
            val up = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) info?.txLinkSpeedMbps?.takeIf { it > 0 } else null
            return ConnectionDetails(
                generation = gen,
                frequencyMhz = info?.frequency?.takeIf { it > 0 },
                rssiDbm = info?.rssi?.takeIf { it in -126..0 },
                linkDownMbps = down,
                linkUpMbps = up,
                myAddress = lp?.linkAddresses?.map { it.address }?.firstOrNull { it is Inet4Address }?.hostAddress,
                routerAddress = lp?.routes
                    ?.firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address && !it.gateway!!.isAnyLocalAddress }
                    ?.gateway?.hostAddress,
                dns = lp?.dnsServers.orEmpty().mapNotNull { it.hostAddress }.take(2),
            )
        }
    }
}
