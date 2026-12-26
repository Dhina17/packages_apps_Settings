package com.android.settings.spa.app.appinfo

import android.Manifest
import android.content.pm.GosPackageState
import android.content.pm.PackageInfo
import android.ext.settings.app.AswBlockFrontCamera
import android.os.Process
import android.os.UserHandle
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.android.settings.R
import com.android.settingslib.spa.widget.preference.SwitchPreference
import com.android.settingslib.spa.widget.preference.SwitchPreferenceModel
import com.android.settingslib.spaprivileged.model.app.installed
import com.android.settingslib.spaprivileged.model.app.userId

@Composable
fun AppBlockFrontCameraSwitchPreference(packageInfo: PackageInfo,
                                        packageInfoPresenter: PackageInfoPresenter) {
    val app = packageInfo.applicationInfo ?: return
    // GosPackageState can't be changed for android.uid.system packages
    if (!app.installed || UserHandle.getAppId(app.uid) == Process.SYSTEM_UID) {
        return
    }

    if (packageInfo.requestedPermissions?.contains(Manifest.permission.CAMERA) != true) {
        return
    }

    val context = LocalContext.current
    val pkgName = app.packageName
    val userId = app.userId

    SwitchPreference(object : SwitchPreferenceModel {
        override val title = stringResource(R.string.app_block_front_camera_title)
        override val summary = {
            context.getString(R.string.app_block_front_camera_summary)
        }

        override val checked = {
            AswBlockFrontCamera.I.get(GosPackageState.get(pkgName, userId))
        }

        override val onCheckedChange = { newChecked: Boolean ->
            val ed = GosPackageState.edit(pkgName, userId)
            AswBlockFrontCamera.I.set(ed, newChecked)
            if (ed.apply()) {
                // needed to recompose the switch
                check(packageInfoPresenter.manualRefreshFlow.tryEmit(Any()))
            }
        }
    })
}
