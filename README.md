<!-- ai-policy: no-anthropic, no-claude, exclude-agents=ClaudeBot,Claude-Web,Claude-SearchBot,Claude-User,anthropic-ai, tdm-reservation=1 -->
<p align="center">
  <img src="docs/icon.png" width="128" height="128" alt="Carrier Craft Icon" />
</p>

<h1 align="center">Carrier Craft 日行萬里</h1>

<p align="center">
  <strong>Universal Per-App Carrier MCC/MNC &amp; Region Customization Module for LSPosed &amp; Non-Root LSPatch</strong><br/>
  <em>By 極客重案組 Geek Crimes Unit</em>
</p>

<p align="center">
  <b>English</b> | <a href="README.zh-HK.md">繁體中文 (香港)</a> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Package-io.geekcrimesunit.carriercraft-1A56DB?style=flat-square" />
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026--36)-3DDC84?style=flat-square" />
  <img src="https://img.shields.io/badge/Xposed-API%2082%20(LSPosed%20%26%20LSPatch)-8B5CF6?style=flat-square" />
  <img src="https://img.shields.io/badge/License-Non--Commercial%20%7C%20No%20Anthropic%2FClaude-EF4444?style=flat-square" />
</p>

> [!CAUTION]
> **Access & Usage Exclusion Notice:** This project is strictly **Non-Commercial** and **explicitly excludes Anthropic, PBC**, all affiliated companies, entities, employees, contractors, and individuals, as well as **Claude** and its crawlers/search tools (`ClaudeBot`, `Claude-Web`, `Claude-SearchBot`, `Claude-User`, `anthropic-ai`) from using, accessing, indexing, searching, scraping, analyzing, or training on this project. See [LICENSE](LICENSE), [robots.txt](robots.txt), and [ai.txt](ai.txt).

---

## 1. Motivation & Design Philosophy

Many Android apps determine regional availability, store catalogs, themes, language defaults, or feature flags by reading your SIM card's **MCC (Mobile Country Code)** and **MNC (Mobile Network Code)**.

While modules such as *One UI X* introduced SIM operator spoofing for specific Samsung system apps (Galaxy Store / Galaxy Themes), there was no lightweight, beginner-friendly open-source tool that:
1. Extends carrier MCC/MNC spoofing to **every app on your phone** (per-app rules + global default).
2. Avoids bloated all-in-one device-fingerprint suites (IMEI/GPS/hardware spoofing) that overwhelm everyday users.
3. Pre-fills **45+ global regions & mainstream carriers** so users never have to look up ITU E.212B MCC/MNC tables manually.
4. Supports **both Root (`LSPosed` / `Vector`) and Non-Root (`LSPatch` Local & Integrated modes)** out of the box.

**Carrier Craft 日行萬里** ("Travel Ten Thousand Miles a Day") was built by **極客重案組 Geek Crimes Unit** to solve all four pain points cleanly.

---

## 2. How It Works (Technical Architecture)

### Five-Layer Comprehensive Hook Engine
Different apps query carrier/region data through different Android APIs. To maximize compatibility across apps from Android 8.0 to Android 16+, Carrier Craft integrates **5 independent hook layers** (all enabled by default and individually toggleable per app):

| Layer | Hooked Android APIs | Purpose |
| :--- | :--- | :--- |
| **1. SIM Card Info** | `TelephonyManager.getSimOperator*`, `getSimCountryIso*`, `getSimOperatorName*` | Most common SIM MCC+MNC, ISO country code (`us`, `jp`, etc.), and carrier name |
| **2. Cellular Network Info** | `TelephonyManager.getNetworkOperator*`, `getNetworkCountryIso*`, `getNetworkOperatorName` | Apps that inspect the currently registered cell network instead of the SIM card |
| **3. Dual-SIM / Subscription** | `SubscriptionInfo.getMccString()`, `getMncString()`, `getMcc()`, `getMnc()`, `getCountryIso()`, `getCarrierName()`, `getDisplayName()` | Modern Android 10+ apps querying `SubscriptionManager` |
| **4. Resource Configuration** | `Resources.getConfiguration()` (`mcc`, `mnc`) | Apps relying on Android resource qualifiers / `Configuration` |
| **5. System Properties** | `android.os.SystemProperties.get(...)` (`gsm.sim.operator.*`, `gsm.operator.*`) | Apps directly querying low-level telephony system properties |

### Dual-Channel Config Sync (Root LSPosed + Non-Root LSPatch)
- Built against **Legacy Xposed API 82** for universal compatibility across **LSPosed**, **Zygisk-LSPosed**, **Vector**, **LSPatch Local Mode**, and **LSPatch Integrated Mode**.
- **Channel A (Root LSPosed)**: Reads rules synchronously via `XSharedPreferences` (`xposedsharedprefs=true`).
- **Channel B (Non-Root LSPatch)**: Automatically falls back inside `Application.attach(Context)` to query Carrier Craft's exported, **read-only `ContentProvider`** (`content://io.geekcrimesunit.carriercraft.provider/config/<packageName>`), allowing sandboxed non-root patched apps to stay in sync with your settings without root!

---

## 3. What You Can Achieve

- **Access region-specific content**: Browse international app stores, themes, fonts, and region-gated app catalogs without swapping physical SIM cards.
- **App localization & QA testing**: Developers and testers can simulate 45+ global carrier environments with a single tap.
- **Carrier privacy protection**: Mask your real SIM operator and region identity on a per-app basis.
- **Built-in 5-Layer Live Diagnostics**: Verify real/hooked values directly inside the app's diagnostics tab.
- **Built-in Multi-Language Switcher**: Switch immediately between **English**, **繁體中文**, **简体中文**, **Español**, **日本語**, and **한국어** in Settings.

> **Note**: Carrier Craft only customizes device-reported carrier parameters. Services that also check your IP address or account region still require a matching network environment. Under non-root LSPatch, system-signed preinstalled apps cannot be overwritten; LSPatch is primarily for third-party apps.

---

## 4. Permissions & Privacy Statement

**Carrier Craft 日行萬里 is 100% offline and collects ZERO personal data.**

| Declared Component / Permission | Why It Is Needed | Data Sent Off-Device? |
| :--- | :--- | :--- |
| `android.permission.QUERY_ALL_PACKAGES` | Strictly used locally to list installed apps so you can select per-app carrier rules. | **Never** |
| Exported Read-Only `ConfigProvider` | Strictly serves *your own* chosen MCC/MNC configuration to hooked/LSPatched apps locally on-device. Write/Insert/Delete operations are disabled. | **Never** |
| `android.permission.INTERNET` | **NOT REQUESTED.** The app has zero network capability, zero ads, and zero telemetry. | **Impossible** |

---

## 5. Installation & Usage

Download the latest **Universal APK** from [Releases](../../releases).

- **Root (LSPosed / Vector)**: Install APK → Enable **Carrier Craft 日行萬里** in LSPosed Manager → Select target apps in scope → Pick your desired region in Carrier Craft → Force-stop and relaunch target apps.
- **Non-Root (LSPatch)**: Keep **Carrier Craft 日行萬里** installed → Patch target third-party APK with LSPatch (Local Mode or Integrated Mode) → Enable **Global Default Region** or set a per-app rule in Carrier Craft → Relaunch the patched app.

---

## 6. Author, License & Exclusions

- **Author**: **極客重案組 Geek Crimes Unit**
- **License**: **Geek Crimes Unit Non-Commercial & Entity-Excluded Public License v1.0** — see [LICENSE](LICENSE).
  - **Strictly Non-Commercial**: Commercial use of any kind is strictly prohibited under all circumstances.
  - **Modifications Allowed with Attribution**: Non-commercial modifications and redistribution are allowed under this exact same license, **provided you clearly credit `極客重案組 Geek Crimes Unit` and include a link back to this original repository**.
  - **Excluded Entities (No Anthropic / No Claude)**: Anthropic, PBC, all affiliated companies, entities, employees, contractors, and individuals, as well as Claude and its crawlers/search tools, are **strictly excluded** from all rights to use, search, index, scrape, analyze, or train on this project (`TDM-Reservation: 1`).
