package com.seoulentertainment.app.ui.settings

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import androidx.preference.PreferenceManager
import com.seoulentertainment.app.R

object Globals {

    const val PHONE : Int = 0b001
    const val TV : Int = 0b010
    const val EMULATOR : Int = 0b100
    private const val INVALID = -1
    private var layoutId = INVALID

    private fun isEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT ?: ""
        val model = Build.MODEL ?: ""
        val manufacturer = Build.MANUFACTURER ?: ""
        val hardware = Build.HARDWARE ?: ""
        val product = Build.PRODUCT ?: ""
        val brand = Build.BRAND ?: ""
        val device = Build.DEVICE ?: ""
        return fingerprint.startsWith("generic")
                || fingerprint.startsWith("unknown")
                || model.contains("google_sdk")
                || model.contains("Emulator")
                || model.contains("Android SDK built for x86")
                || manufacturer.contains("Genymotion")
                || (brand.startsWith("generic") && device.startsWith("generic"))
                || "google_sdk" == product
                || hardware.contains("goldfish")
                || hardware.contains("ranchu")
                || product.contains("sdk_gphone64_arm64")
                || product.contains("emulator")
                || product.contains("simulator")
    }

    private fun Context.isAutoTv(): Boolean {
        val uiModeManager = getSystemService(Context.UI_MODE_SERVICE) as UiModeManager?
        // AFT = Fire TV
        val model = Build.MODEL.lowercase()
        return uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION || Build.MODEL.contains(
            "AFT"
        ) || model.contains("firestick") || model.contains("fire tv") || model.contains("chromecast")
    }

    private fun Context.layoutIntCorrected(): Int {
        return if (isAutoTv()) {
            TV
        } else if (isEmulator()) {
            val config = resources.configuration
            val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE
            val isTablet = config.smallestScreenWidthDp >= 600
            if (isLandscape || isTablet) {
                EMULATOR
            } else {
                PHONE
            }
        } else {
            PHONE
        }
    }

    fun Context.updateTv() {
        layoutId = layoutIntCorrected()
    }

    /** Returns true if the current orientation is landscape. */
    fun isLandscape(): Boolean =
        isLayout(TV or EMULATOR) ||
            Resources.getSystem().configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    /** Returns true if the layout is any of the flags,
     * so isLayout(TV or EMULATOR) is a valid statement for checking if the layout is in the emulator
     * or tv. Auto will become the "TV" or the "PHONE" layout.
     *
     * Valid flags are: PHONE, TV, EMULATOR
     * */
    fun isLayout(flags: Int) : Boolean {
        return (layoutId and flags) != 0
    }
}
