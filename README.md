<div align="center">

<h1>
    Piko Patches for Morphe 2.x (Universal Ads & Compatibility + eFootball)
</h1>

</div>

## 🕹️ Usage

This repository provides [Morphe](https://morphe.software) 2.x patches for:
- **Universal (`all` apps)**: `Remove ads`, `Spoof signature`, and `Change installer source` (all `default = false`, opt-in in Morphe Manager).
- **eFootball (`jp.konami.pesam`)**: `Instant Rewarded Ad Claimer` and `Google Play License Guard` (version-unrestricted).

### Morphe Manager

Tap the link to add this source in Morphe Manager:

[**➕ Add Piko to Morphe**](https://morphe.software/add-source?github=Rhdevs71/dududu)

### Morphe CLI

```sh
java -jar cli.jar patch --patches patches.mpp input.apk
```

## ⚙️ Patch Details

<!-- PATCHES_START -->
> **[v1.29.0](https://github.com/Rhdevs71/dududu/releases/tag/v1.29.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;5 patches total
<details open>
<summary>📦 eFootball&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Google Play License Guard](#google-play-license-guard) | Guards Google Play License verification and OBB delivery for patched eFootball installs. |  |
| [Instant Rewarded Ad Claimer](#instant-rewarded-ad-claimer) | Bypasses rewarded video advertisements in eFootball (Inbox, Coin Shop, and Special Contracts), immediately granting rewards without waiting. |  |

</details>

<details open>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Change installer source](#change-installer-source) | Spoofs the installer source so the app appears to be installed from an app store. | • Spoofed package installer name |
| [Remove ads](#remove-ads) | Blocks common mobile ad SDKs (AdMob, AppLovin, Unity Ads, IronSource/LevelPlay, Meta Audience Network, Vungle, Pangle) from loading or displaying ads. |  |
| [Spoof signature](#spoof-signature) | Spoofs the package signature of the original APK. |  |

</details>

<!-- PATCHES_END -->
