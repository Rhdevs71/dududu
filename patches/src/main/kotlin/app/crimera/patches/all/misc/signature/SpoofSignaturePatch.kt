/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.all.misc.signature

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch

@Suppress("unused")
val spoofSignature =
    patch(
        name = "Spoof signature",
        description = "Spoofs the package signature of the original APK.",
        default = false,
    ) {
        dependsOn(spoofSignaturePatch)
    }
