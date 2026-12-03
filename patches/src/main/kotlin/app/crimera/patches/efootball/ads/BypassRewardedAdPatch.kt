/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.efootball.ads

import app.crimera.patches.efootball.utils.Constants.ADMOB_REWARD_CLASS
import app.crimera.patches.efootball.utils.Constants.COMPATIBILITY_EFOOTBALL
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import java.util.logging.Logger

@Suppress("unused")
val bypassRewardedAdPatch =
    patch(
        name = "Instant Rewarded Ad Claimer",
        description = "Bypasses rewarded video advertisements in eFootball (Inbox, Coin Shop, and Special Contracts), immediately granting rewards without waiting.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_EFOOTBALL)

        execute {
            val immutableClass = classDefByOrNull(ADMOB_REWARD_CLASS)
            if (immutableClass == null) {
                Logger.getLogger("BypassRewardedAdPatch").warning("Class not found: $ADMOB_REWARD_CLASS")
                return@execute
            }

            val adMobRewardClass = mutableClassDefBy(immutableClass)

            // 1. Hook IsLoaded()I to always return 1 (LOADEND).
            adMobRewardClass.methods.firstOrNull { it.name == "IsLoaded" && it.returnType == "I" }?.returnEarly(1)

            // 2. Hook IsEarnedReward()Z to always return true.
            adMobRewardClass.methods.firstOrNull { it.name == "IsEarnedReward" && it.returnType == "Z" }?.returnEarly(true)

            // 3. Hook Show(Context)V to immediately set reward earned and status to SHOWEND.
            adMobRewardClass.methods.firstOrNull { it.name == "Show" && it.returnType == "V" }?.addInstructions(
                0,
                """
                const/4 t0, 0x1
                sput-boolean t0, $ADMOB_REWARD_CLASS->s_isEarnedReward:Z
                sput-boolean t0, $ADMOB_REWARD_CLASS->s_isCMP_Show_End:Z
                const t0, 0x7fffffff
                sput t0, $ADMOB_REWARD_CLASS->s_errorCodeByShow:I
                sget-object t0, $ADMOB_REWARD_CLASS->s_adStatusList:[Ljp/konami/AdMobReward${'$'}AdStatus;
                if-eqz t0, :skip_status
                const/4 t1, 0x0
                sget-object t2, Ljp/konami/AdMobReward${'$'}AdStatus;->SHOWEND:Ljp/konami/AdMobReward${'$'}AdStatus;
                aput-object t2, t0, t1
                :skip_status
                return-void
                """.trimIndent(),
            )
        }
    }
