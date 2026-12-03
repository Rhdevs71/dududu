/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.all.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import java.util.logging.Logger

private data class AdMethodTarget(
    val classType: String,
    val methodNames: Set<String>,
)

private val adTargets =
    listOf(
        // Google Mobile Ads / AdMob
        AdMethodTarget("Lcom/google/android/gms/ads/BaseAdView;", setOf("loadAd")),
        AdMethodTarget("Lcom/google/android/gms/ads/AdView;", setOf("loadAd")),
        AdMethodTarget("Lcom/google/android/gms/ads/admanager/AdManagerAdView;", setOf("loadAd")),
        AdMethodTarget("Lcom/google/android/gms/ads/AdLoader;", setOf("loadAd", "loadAds")),
        AdMethodTarget("Lcom/google/android/gms/ads/InterstitialAd;", setOf("loadAd", "show")),
        AdMethodTarget("Lcom/google/android/gms/ads/interstitial/InterstitialAd;", setOf("load")),
        AdMethodTarget("Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;", setOf("load")),
        AdMethodTarget("Lcom/google/android/gms/ads/appopen/AppOpenAd;", setOf("load")),
        AdMethodTarget("Lcom/google/android/gms/ads/rewarded/RewardedAd;", setOf("load")),
        AdMethodTarget("Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;", setOf("load")),
        // AppLovin / MAX
        AdMethodTarget("Lcom/applovin/mediation/ads/MaxAdView;", setOf("loadAd")),
        AdMethodTarget("Lcom/applovin/mediation/ads/MaxInterstitialAd;", setOf("loadAd", "showAd")),
        AdMethodTarget("Lcom/applovin/mediation/ads/MaxAppOpenAd;", setOf("loadAd", "showAd")),
        AdMethodTarget("Lcom/applovin/mediation/ads/MaxRewardedAd;", setOf("loadAd", "showAd")),
        AdMethodTarget("Lcom/applovin/adview/AppLovinAdView;", setOf("loadNextAd")),
        // Unity Ads
        AdMethodTarget("Lcom/unity3d/ads/UnityAds;", setOf("load", "show")),
        AdMethodTarget("Lcom/unity3d/services/banners/BannerView;", setOf("load")),
        // Meta / Facebook Audience Network
        AdMethodTarget("Lcom/facebook/ads/AdView;", setOf("loadAd")),
        AdMethodTarget("Lcom/facebook/ads/InterstitialAd;", setOf("loadAd", "show")),
        AdMethodTarget("Lcom/facebook/ads/NativeAdBase;", setOf("loadAd")),
        AdMethodTarget("Lcom/facebook/ads/RewardedVideoAd;", setOf("loadAd", "show")),
        // IronSource / LevelPlay
        AdMethodTarget(
            "Lcom/ironsource/mediationsdk/IronSource;",
            setOf("loadBanner", "loadInterstitial", "showInterstitial", "showRewardedVideo"),
        ),
        AdMethodTarget("Lcom/unity3d/mediation/banner/LevelPlayBannerAdView;", setOf("loadAd")),
        AdMethodTarget("Lcom/unity3d/mediation/interstitial/LevelPlayInterstitialAd;", setOf("loadAd", "showAd")),
        // Vungle / Liftoff & Pangle
        AdMethodTarget("Lcom/vungle/ads/BaseAd;", setOf("load")),
        AdMethodTarget("Lcom/bytedance/sdk/openadsdk/api/banner/PAGBannerAd;", setOf("loadAd")),
        AdMethodTarget("Lcom/bytedance/sdk/openadsdk/api/interstitial/PAGInterstitialAd;", setOf("loadAd")),
        AdMethodTarget("Lcom/bytedance/sdk/openadsdk/api/open/PAGAppOpenAd;", setOf("loadAd")),
    )

@Suppress("unused")
val removeAdsPatch =
    patch(
        name = "Remove ads",
        description = "Blocks common mobile ad SDKs (AdMob, AppLovin, Unity Ads, IronSource/LevelPlay, Meta Audience Network, Vungle, Pangle) from loading or displaying ads.",
        default = false,
    ) {
        execute {
            var hookedMethods = 0

            adTargets.forEach { target ->
                val immutableClass = classDefByOrNull(target.classType) ?: return@forEach
                val hasConcreteTargets =
                    immutableClass.methods.any { method ->
                        method.implementation != null &&
                            method.name in target.methodNames &&
                            (method.returnType == "V" || method.returnType == "Z")
                    }
                if (!hasConcreteTargets) return@forEach

                val mutableClass = mutableClassDefBy(immutableClass)
                mutableClass.methods.forEach { method ->
                    if (method.implementation == null || method.name !in target.methodNames) return@forEach

                    when (method.returnType) {
                        "V" -> {
                            method.addInstructions(0, "return-void")
                            hookedMethods++
                        }

                        "Z" -> {
                            method.addInstructions(
                                0,
                                """
                                const/4 t0, 0x0
                                return t0
                                """.trimIndent(),
                            )
                            hookedMethods++
                        }
                    }
                }
            }

            if (hookedMethods == 0) {
                Logger.getLogger("RemoveAdsPatch").info("No supported ad SDK methods found in target APK.")
            }
        }
    }
