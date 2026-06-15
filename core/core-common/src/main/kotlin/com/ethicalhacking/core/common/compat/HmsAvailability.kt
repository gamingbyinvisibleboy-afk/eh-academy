package com.ethicalhacking.core.common.compat

import android.content.Context
import android.content.pm.PackageManager

/**
 * Detects whether the device has Google Play Services (GMS) or Huawei Mobile Services (HMS).
 *
 * Huawei devices (EMUI/HarmonyOS without Google) will return hasHms=true, hasGms=false.
 * This matters for:
 *   - Billing: GMS → Google Play Billing   |  HMS → Huawei IAP (future)
 *   - Push:    GMS → Firebase Cloud Messaging | HMS → HMS Push Kit (future)
 *   - Auth:    GMS → Google Sign-In         |  HMS → HMS Account Kit (future)
 */
object HmsAvailability {

    fun hasGms(context: Context): Boolean = try {
        context.packageManager.getPackageInfo("com.google.android.gms", 0)
        true
    } catch (e: PackageManager.NameNotFoundException) { false }

    fun hasHms(context: Context): Boolean = try {
        context.packageManager.getPackageInfo("com.huawei.hwid", 0)
        true
    } catch (e: PackageManager.NameNotFoundException) { false }

    /**
     * Returns the billing provider to use.
     * In the future: if hasHms && !hasGms → use HmsIapRepository instead of BillingRepository.
     */
    fun billingProvider(context: Context): BillingProvider = when {
        hasGms(context) -> BillingProvider.GOOGLE_PLAY
        hasHms(context) -> BillingProvider.HUAWEI_IAP
        else            -> BillingProvider.NONE
    }

    enum class BillingProvider { GOOGLE_PLAY, HUAWEI_IAP, NONE }
}
