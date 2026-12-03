/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.efootball.license

import app.crimera.patches.efootball.utils.Constants.COMPATIBILITY_EFOOTBALL
import app.crimera.patches.efootball.utils.Constants.DOWNLOADER_ACTIVITY_CLASS
import app.crimera.patches.efootball.utils.Constants.GOOGLE_PLAY_LICENSING_CALLBACK
import app.crimera.patches.efootball.utils.Constants.LICENSE_VALIDATOR_CLASS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import java.util.logging.Logger

@Suppress("unused")
val licenseGuardPatch =
    patch(
        name = "Google Play License Guard",
        description = "Guards Google Play License verification and OBB delivery for patched eFootball installs.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_EFOOTBALL)

        execute {
            val logger = Logger.getLogger("LicenseGuardPatch")

            // 1. Hook GooglePlayLicensing$MyLicenseCheckerCallback (dontAllow & applicationError -> allow(256)).
            classDefByOrNull(GOOGLE_PLAY_LICENSING_CALLBACK)?.let { immutableClass ->
                val callbackClass = mutableClassDefBy(immutableClass)

                callbackClass.methods.firstOrNull { it.name == "dontAllow" && it.parameterTypes == listOf("I") }?.addInstructions(
                    0,
                    """
                    const/16 t0, 0x100
                    invoke-virtual { p0, t0 }, $GOOGLE_PLAY_LICENSING_CALLBACK->allow(I)V
                    return-void
                    """.trimIndent(),
                )

                callbackClass.methods.firstOrNull { it.name == "applicationError" && it.parameterTypes == listOf("I") }?.addInstructions(
                    0,
                    """
                    const/16 t0, 0x100
                    invoke-virtual { p0, t0 }, $GOOGLE_PLAY_LICENSING_CALLBACK->allow(I)V
                    return-void
                    """.trimIndent(),
                )
            } ?: logger.warning("Class not found: $GOOGLE_PLAY_LICENSING_CALLBACK")

            // 2. Hook LicenseValidator.handleResponse to always dispatch allow(256).
            classDefByOrNull(LICENSE_VALIDATOR_CLASS)?.let { immutableClass ->
                val validatorClass = mutableClassDefBy(immutableClass)
                validatorClass.methods.firstOrNull { it.name == "handleResponse" }?.addInstructions(
                    0,
                    """
                    iget-object t0, p0, $LICENSE_VALIDATOR_CLASS->mCallback:Lcom/google/android/vending/licensing/LicenseCheckerCallback;
                    if-eqz t0, :skip_val
                    const/16 t1, 0x100
                    invoke-interface { t0, t1 }, Lcom/google/android/vending/licensing/LicenseCheckerCallback;->allow(I)V
                    return-void
                    :skip_val
                    nop
                    """.trimIndent(),
                )
            } ?: logger.info("Class not found: $LICENSE_VALIDATOR_CLASS")

            // 3. Hook DownloaderActivity to confirm expansion delivery.
            classDefByOrNull(DOWNLOADER_ACTIVITY_CLASS)?.let { immutableClass ->
                val downloaderClass = mutableClassDefBy(immutableClass)

                downloaderClass.methods.firstOrNull { it.name == "expansionFilesDelivered" }?.returnEarly(true)
                downloaderClass.methods.firstOrNull { it.name == "expansionFilesUptoData" }?.returnEarly(true)
            } ?: logger.info("Class not found: $DOWNLOADER_ACTIVITY_CLASS")
        }
    }
