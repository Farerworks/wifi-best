package io.github.farerworks.wifibest.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Runtime permissions needed to read scan results.
 *
 * - Android 8 to 12 (API 26-32): precise location. Without it the scan list is empty.
 * - Android 13+ (API 33+): NEARBY_WIFI_DEVICES for scanning. Location is still requested on every
 *   version because reading which access point the phone is connected to (for the "connected"
 *   badge) needs it. The app never reads or stores a location.
 *
 * NEARBY_WIFI_DEVICES first exists in API 33, not 31.
 */
object Permissions {

    val required: Array<String>
        get() = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
            }
        }.toTypedArray()

    fun allGranted(context: Context): Boolean = required.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
}
