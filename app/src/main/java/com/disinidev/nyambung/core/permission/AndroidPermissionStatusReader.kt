package com.disinidev.nyambung.core.permission

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AndroidPermissionStatusReader
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) : PermissionStatusReader {
        override val onboardingGroups: List<PermissionGroup> =
            PermissionCatalog.onboardingGroups(Build.VERSION.SDK_INT)

        override fun runtimePermissions(group: PermissionGroup): List<String> =
            PermissionCatalog.runtimePermissions(group, Build.VERSION.SDK_INT)

        override fun isGranted(group: PermissionGroup): Boolean =
            runtimePermissions(group).all { permission ->
                ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
            }
    }
