package com.disinidev.nyambung.core.permission

import android.bluetooth.BluetoothAdapter
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

object SystemSettingsIntents {
    private const val PACKAGE_SCHEME = "package"

    fun appDetails(context: Context): Intent =
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts(PACKAGE_SCHEME, context.packageName, null),
        )

    fun enableRadio(requirement: RadioRequirement): Intent =
        when (requirement) {
            RadioRequirement.BLUETOOTH -> Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            RadioRequirement.WIFI -> wifiSettings()
            RadioRequirement.LOCATION_SERVICE -> Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        }

    private fun wifiSettings(): Intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
}

fun Context.openSystemScreen(intent: Intent) {
    try {
        startActivity(intent)
    } catch (ignored: ActivityNotFoundException) {
    }
}
