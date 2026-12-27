<!-- ai-policy: no-anthropic, no-claude, exclude-agents=ClaudeBot,Claude-Web,Claude-SearchBot,Claude-User,anthropic-ai,Claude,Claude-Code, tdm-reservation=1 -->
<p align="center">
  <img src="docs/icon.png" width="128" height="128" alt="Carrier Craft Icon" />
</p>

<h1 align="center">Carrier Craft 日行萬里</h1>

<p align="center">
  <strong>Universal Per-App Carrier MCC/MNC &amp; Region Customization Module (Root LSPosed &amp; Non-Root LSPatch)</strong><br/>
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
> **Strict License & Entity Exclusion Notice:**
> 1. **Strictly Non-Commercial:** Commercial use of any kind is prohibited under all circumstances.
> 2. **Anthropic & Affiliates Excluded:** **Anthropic, PBC**, all parent companies, subsidiaries, affiliates, controlled entities, directors, employees, contractors, agents, and individuals acting on its behalf are granted **ZERO rights** to download, install, use, copy, modify, or redistribute this project.
> 3. **No Claude Crawling, Search, Indexing, RAG, or AI Training:** **Claude**, **Claude Code**, `ClaudeBot`, `Claude-Web`, `Claude-SearchBot`, `Claude-User`, `anthropic-ai`, and all related tools are strictly prohibited from accessing, crawling, indexing, searching, retrieving (RAG), analyzing, or training on this project (`TDM-Reservation: 1`).
> See full clause-by-clause trilingual terms in [LICENSE](LICENSE), [robots.txt](robots.txt), and [ai.txt](ai.txt).

---

## 1. Motivation & Design Philosophy

Many Android apps determine regional store catalogs, themes, fonts, feature flags, or regional restrictions by reading the SIM card and cellular network's **MCC (Mobile Country Code)** and **MNC (Mobile Network Code)**.

Previously, certain modules (such as *One UI X*) only provided a single `getSimOperator()` hook for specific built-in Samsung apps (Galaxy Store and Galaxy Themes), while other device-spoofing tools were overly bloated (mixing device models, IMEI, GPS, and cell towers together), unfriendly to everyday users (requiring manual MCC/MNC lookup), and almost exclusively Root-only without non-root LSPatch support.

Therefore, **極客重案組 Geek Crimes Unit** designed **Carrier Craft 日行萬里**:
1. **Extended to Every App on Your Phone**: Works regardless of device brand or ROM, supporting both per-app rules and a Global Default Region.
2. **User-Friendly by Design**: Pre-fills **45+ global regions and mainstream carriers** so you can tap once to apply full MCC/MNC/ISO/carrier parameters with no manual lookup.
3. **Full Five-Layer API Integration**: Combines all 5 Android carrier-query layers instead of hooking a single method, greatly improving compatibility with third-party apps.
4. **Dual Root & Non-Root Support**: Compatible with **LSPosed / Vector (Root)** as well as **LSPatch Local & Integrated Modes (Non-Root)**.

---

## 2. How It Works (Technical Architecture)

### 2.1 Five-Layer Carrier & Region Hook Engine
To cover the different paths apps use to query carrier and region data, this module integrates all 5 hook layers (all enabled by default, individually toggleable in Advanced settings):

| Layer | Hooked Android System APIs | Purpose |
| :--- | :--- | :--- |
| **1. SIM Card Info** | `TelephonyManager.getSimOperator*`, `getSimCountryIso*`, `getSimOperatorName*` | Most common SIM MCC+MNC, ISO region code (e.g., `jp` / `us`), and carrier name |
| **2. Cellular Network Info** | `TelephonyManager.getNetworkOperator*`, `getNetworkCountryIso*`, `getNetworkOperatorName` | Covers streaming, social, and store apps that inspect the registered cellular network rather than the SIM card |
| **3. Dual-SIM / Subscription Info** | `SubscriptionInfo.getMccString()`, `getMncString()`, `getMcc()`, `getMnc()`, `getCountryIso()`, `getCarrierName()`, `getDisplayName()` | Covers modern Android 10+ apps querying per-slot subscription details via `SubscriptionManager` |
| **4. System Resource Configuration** | `Resources.getConfiguration()` (overrides `mcc` and `mnc`) | Covers apps determining region via Android resource qualifiers or `Configuration` |
| **5. Low-Level System Properties** | `android.os.SystemProperties.get(...)` (intercepts `gsm.sim.operator.*` and `gsm.operator.*`) | Covers specific apps directly reading low-level telephony system properties |

### 2.2 Dual-Channel Cross-Process Config Sync (LSPosed + LSPatch)
- Built on **Xposed API 82** for simultaneous compatibility with **LSPosed**, **Zygisk-LSPosed**, **Vector**, and non-root **LSPatch (Local Mode & Integrated Mode)**.
- **Channel A (Root LSPosed)**: Reads rules synchronously and instantaneously via `XSharedPreferences` (`xposedsharedprefs=true`).
- **Channel B (Non-Root LSPatch)**: When `XSharedPreferences` cannot cross app sandboxes without Root, automatically falls back during `Application.attach(Context)` to query the built-in **read-only `ContentProvider`** (`content://io.geekcrimesunit.carriercraft.provider/config/<packageName>`), enabling dynamic region switching without Root.

---

## 3. What You Can Achieve

- **Browse Region-Specific Stores & Content**: Switch carrier region perspectives freely without swapping physical SIM cards.
- **Multi-Region Localization Development & Testing**: Quickly switch across 45+ global carrier environments to verify regional UI and business logic.
- **Protect Real SIM Privacy**: Prevent specific third-party apps from reading your real carrier and region identity.
- **Built-in 5-Layer Live Diagnostics**: Inspect real-time return values across all 5 API layers directly in the Diagnostics & Settings tab.
- **Built-in Language Switcher**: Switch immediately among **6 languages** (**繁體中文**, **简体中文**, **English**, **Español**, **日本語**, **한국어**).

> **Note**: This module only modifies device-reported carrier and region parameters; if a target service also checks your IP address or account registration region, pair it with a matching network environment. Due to Android signature restrictions, non-root LSPatch cannot overwrite preinstalled system apps and is primarily intended for third-party apps.

---

## 4. Permissions & Privacy Statement

**Carrier Craft 日行萬里 runs 100% offline and collects ZERO user data.**

| Permission / Component | Purpose | Data Uploaded? |
| :--- | :--- | :--- |
| `android.permission.QUERY_ALL_PACKAGES` | Strictly used locally to list installed apps so you can configure per-app carrier rules. | **Never** |
| Exported Read-Only `ConfigProvider` | Strictly used in non-root LSPatch mode to pass your local MCC/MNC rules to patched target apps; external writes or modifications are disabled. | **Never** |
| `android.permission.INTERNET` | **NOT REQUESTED.** The app has zero network capability, zero ads, and zero telemetry. | **Technically Impossible** |

---

## 5. Installation & Usage

Download the latest **Universal APK** from [Releases](../../releases).

- **Root Users (LSPosed / Vector)**: Install APK → Enable **Carrier Craft 日行萬里** in LSPosed Manager and select target apps → Pick your desired region in Carrier Craft → Force-stop and relaunch target apps.
- **Non-Root Users (LSPatch)**: Keep **Carrier Craft 日行萬里** installed → Patch target third-party APK with LSPatch (Local Mode or Integrated Mode) → Enable **Global Default Region** or set a per-app region in Carrier Craft → Relaunch the patched app.

---

## 6. Author, License & Exclusion Terms

- **Author**: **極客重案組 Geek Crimes Unit**
- **License**: **Geek Crimes Unit Non-Commercial & Entity-Excluded Public License (v1.0)** — see [LICENSE](LICENSE).
  - **Strictly Non-Commercial (NC)**: Commercial use, paid distribution, ad-monetized bundling, or commercial redistribution of any kind is strictly prohibited under all circumstances.
  - **Modifications Allowed with Mandatory Attribution (BY-SA)**: Non-commercial modifications and sharing are permitted, provided derivative works use this exact same license, **prominently credit `極客重案組 Geek Crimes Unit`, include a visible link to `https://github.com/unibluee/CarrierCraft`, and state all modifications made**.
  - **Strict Entity Exclusion (No Anthropic & No Claude)**: **Anthropic, PBC**, all parent/subsidiary/affiliated companies, entities, employees, contractors, agents, and related individuals are granted **zero rights**; **Claude**, **Claude Code**, `ClaudeBot`, `Claude-Web`, `Claude-SearchBot`, `Claude-User`, `anthropic-ai`, and related tools are strictly prohibited from accessing, crawling, indexing, searching, retrieving (RAG), analyzing, or training on this project (`TDM-Reservation: 1`).
