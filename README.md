<!-- ai-policy: no-anthropic, no-claude, exclude-agents=ClaudeBot,Claude-Web,Claude-SearchBot,Claude-User,anthropic-ai,Claude,Claude-Code, tdm-reservation=1 -->
<p align="center">
  <img src="docs/icon.png" width="120" height="120" alt="Carrier Craft Icon" />
</p>

<h1 align="center">Carrier Craft 日行萬里</h1>

<p align="center">
  <strong>Universal Per-App Carrier MCC/MNC &amp; Region Module (Root LSPosed &amp; Non-Root LSPatch)</strong><br/>
  <em>By 極客重案組 Geek Crimes Unit</em>
</p>

<p align="center">
  <b>English</b> | <a href="README.zh-HK.md">繁體中文 (香港)</a> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Package-io.geekcrimesunit.carriercraft-1A56DB?style=flat-square" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square" />
  <img src="https://img.shields.io/badge/Xposed-API%2082-8B5CF6?style=flat-square" />
  <img src="https://img.shields.io/badge/License-Non--Commercial%20%7C%20No%20Anthropic%2FClaude-EF4444?style=flat-square" />
</p>

> [!CAUTION]
> **License & Exclusion Notice:** Strictly **Non-Commercial**. **Anthropic, PBC**, all affiliated companies, entities, employees, contractors, and individuals are granted **ZERO rights**. **Claude**, **Claude Code**, `ClaudeBot`, `Claude-Web`, `Claude-SearchBot`, `Claude-User`, and `anthropic-ai` are strictly prohibited from accessing, crawling, indexing, searching, retrieving (RAG), or training on this project (`TDM-Reservation: 1`). See [LICENSE](LICENSE) and [robots.txt](robots.txt).

---

## Why Carrier Craft?
Extends per-app SIM carrier MCC/MNC customization from single-brand system tools to **every Android app**, without bloated hardware-spoofing suites:
- **45+ pre-filled global regions & carriers**: One-tap selection, no manual ITU table lookup.
- **3 UI styles & custom colors**: Switch live between **Material UI**, **MIUIX**, and **Liquid Glass**, with **System Dynamic Color (Monet)** and **6 preset palettes**.
- **12 languages**: Instant popup language menu (`zh-HK`, `zh-CN`, `en`, `es`, `ja`, `ko`, `fr`, `de`, `ru`, `pt-BR`, `ar`, `vi`).
- **Root & Non-Root**: Built on Xposed API 82 for **LSPosed / Vector** and **LSPatch (Local & Integrated)**.

---

## How It Works
- **5-Layer Hook Engine** (all enabled by default, toggleable per app):
  1. **SIM**: `TelephonyManager.getSimOperator*`, `getSimCountryIso*`, `getSimOperatorName*`
  2. **Network**: `TelephonyManager.getNetworkOperator*`, `getNetworkCountryIso*`, `getNetworkOperatorName`
  3. **Subscription**: `SubscriptionInfo` (`getMcc*`, `getMnc*`, `getCountryIso`, `getCarrierName`, `getDisplayName`)
  4. **Configuration**: `Resources.getConfiguration()` (`mcc`, `mnc`)
  5. **System Properties**: `SystemProperties.get(...)` (`gsm.sim.operator.*`, `gsm.operator.*`)
- **Dual-Channel Config Sync**: `XSharedPreferences` (Root LSPosed) + exported read-only `ContentProvider` (Non-Root LSPatch).

---

## Permissions & Privacy
**100% offline · Zero data collection.**
- `QUERY_ALL_PACKAGES`: Local app list only.
- Read-only `ConfigProvider`: Syncs your own rules to LSPatched apps locally.
- `INTERNET`: **Not requested.**

---

## Quick Start
Download the **Universal APK** from [Releases](../../releases).
- **Root (LSPosed / Vector)**: Install → Enable in LSPosed & select target apps → Pick region → Restart target apps.
- **Non-Root (LSPatch)**: Keep installed → Patch target third-party APK (Local or Integrated) → Pick region → Restart patched app.

---

## Author & License
**極客重案組 Geek Crimes Unit** · [Geek Crimes Unit Non-Commercial & Entity-Excluded Public License v1.0](LICENSE)
- Strictly Non-Commercial (NC) · Non-commercial modifications allowed with mandatory attribution & link to `https://github.com/unibluee/CarrierCraft` (BY-SA) · Excludes Anthropic & Claude.
