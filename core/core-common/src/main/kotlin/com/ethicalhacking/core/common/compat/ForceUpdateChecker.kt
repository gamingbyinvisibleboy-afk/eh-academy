package com.ethicalhacking.core.common.compat

import android.content.Context
import android.content.Intent
import android.net.Uri

object ForceUpdateChecker {

    fun check(
        context: Context,
        currentVersionCode: Int,
        minVersionCode: Int,
        forceUpdateMessage: String,
        onForceUpdate: (message: String) -> Unit,
    ) {
        if (forceUpdateMessage.isNotBlank() && currentVersionCode < minVersionCode) {
            onForceUpdate(forceUpdateMessage)
        }
    }

    fun openPlayStore(context: Context, packageName: String) {
        val intent = Intent(Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$packageName")).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (e: android.content.ActivityNotFoundException) {
            context.startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        }
    }
}
