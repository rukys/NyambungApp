package com.disinidev.nyambung.core.permission

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class AndroidRadioStatusReader
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) : RadioStatusReader {
        private val requiresLocationService = PermissionCatalog.requiresLocationService(Build.VERSION.SDK_INT)

        override val disabledRadios: Flow<List<RadioRequirement>> =
            callbackFlow {
                val receiver =
                    object : BroadcastReceiver() {
                        override fun onReceive(
                            context: Context,
                            intent: Intent,
                        ) {
                            trySend(currentDisabledRadios())
                        }
                    }
                ContextCompat.registerReceiver(
                    context,
                    receiver,
                    radioChangeFilter(),
                    ContextCompat.RECEIVER_NOT_EXPORTED,
                )
                trySend(currentDisabledRadios())
                awaitClose { context.unregisterReceiver(receiver) }
            }.distinctUntilChanged()

        private fun currentDisabledRadios(): List<RadioRequirement> =
            RadioRequirement.entries.filter { requirement -> !isEnabled(requirement) }

        private fun isEnabled(requirement: RadioRequirement): Boolean =
            when (requirement) {
                RadioRequirement.BLUETOOTH -> isBluetoothEnabled()
                RadioRequirement.WIFI -> isWifiEnabled()
                RadioRequirement.LOCATION_SERVICE -> !requiresLocationService || isLocationServiceEnabled()
            }

        private fun isBluetoothEnabled(): Boolean {
            val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
            return bluetoothManager?.adapter?.isEnabled == true
        }

        private fun isWifiEnabled(): Boolean {
            val wifiManager = context.getSystemService(WifiManager::class.java)
            return wifiManager?.isWifiEnabled == true
        }

        private fun isLocationServiceEnabled(): Boolean {
            val locationManager = context.getSystemService(LocationManager::class.java) ?: return false
            return LocationManagerCompat.isLocationEnabled(locationManager)
        }

        private fun radioChangeFilter(): IntentFilter =
            IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
                addAction(LocationManager.PROVIDERS_CHANGED_ACTION)
            }
    }
