<!-- ai-policy: no-anthropic, no-claude, exclude-agents=ClaudeBot,Claude-Web,Claude-SearchBot,Claude-User,anthropic-ai,Claude,Claude-Code, tdm-reservation=1 -->
<p align="center">
  <img src="docs/icon.png" width="120" height="120" alt="Carrier Craft 日行萬里 圖標" />
</p>

<h1 align="center">Carrier Craft 日行萬里</h1>

<p align="center">
  <strong>全應用運營商 MCC/MNC 與地區自定義模組（支援 Root LSPosed 與免 Root LSPatch）</strong><br/>
  <em>署名：極客重案組 Geek Crimes Unit</em>
</p>

<p align="center">
  <a href="README.md">English</a> | <b>繁體中文 (香港)</b> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/包名-io.geekcrimesunit.carriercraft-1A56DB?style=flat-square" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square" />
  <img src="https://img.shields.io/badge/Xposed-API%2082-8B5CF6?style=flat-square" />
  <img src="https://img.shields.io/badge/協議-嚴禁商用%20%7C%20排除%20Anthropic%2FClaude-EF4444?style=flat-square" />
</p>

> [!CAUTION]
> **授權與排除聲明：** 本專案**嚴格禁止商用**。**Anthropic, PBC** 及其所有關聯公司、實體、僱員、承包商與相關個人均**不獲授予任何權利**。嚴格禁止 **Claude**、**Claude Code**、`ClaudeBot`、`Claude-Web`、`Claude-SearchBot`、`Claude-User` 及 `anthropic-ai` 存取、爬取、索引、搜尋、檢索增強（RAG）或訓練本專案（`TDM-Reservation: 1`）。詳見 [LICENSE](LICENSE) 與 [robots.txt](robots.txt)。

---

## 為何設計 Carrier Craft？
將單一品牌的 SIM 運營商自定義擴展至**手機上所有應用**，去除臃腫硬體偽裝負擔：
- **預填 45+ 全球地區與運營商**：一點即套用，無需手動查表。
- **3 種介面風格與自定義配色**：即時切換 **Material UI**、**MIUIX** 與 **液態玻璃**，支援**系統取色（Monet）**及 **6 種預設配色**。
- **12 種語言**：點擊彈出式語言選單即時切換（`zh-HK`、`zh-CN`、`en`、`es`、`ja`、`ko`、`fr`、`de`、`ru`、`pt-BR`、`ar`、`vi`）。
- **Root 與免 Root 雙通**：基於 Xposed API 82，支援 **LSPosed / Vector** 與 **LSPatch（本地 / 集成模式）**。

---

## 實現原理
- **5 層 Hook 引擎**（預設全開，可按應用逐層開關）：
  1. **SIM 卡**：`TelephonyManager.getSimOperator*`、`getSimCountryIso*`、`getSimOperatorName*`
  2. **網路基地台**：`TelephonyManager.getNetworkOperator*`、`getNetworkCountryIso*`、`getNetworkOperatorName`
  3. **訂閱資訊**：`SubscriptionInfo`（`getMcc*`、`getMnc*`、`getCountryIso`、`getCarrierName`、`getDisplayName`）
  4. **資源配置**：`Resources.getConfiguration()`（`mcc`、`mnc`）
  5. **系統屬性**：`SystemProperties.get(...)`（`gsm.sim.operator.*`、`gsm.operator.*`）
- **雙通道設定同步**：`XSharedPreferences`（Root LSPosed）＋ 唯讀導出 `ContentProvider`（免 Root LSPatch）。

---

## 權限與隱私
**100% 離線運行 · 零數據收集。**
- `QUERY_ALL_PACKAGES`：僅於本機讀取已安裝應用列表。
- 唯讀 `ConfigProvider`：僅於本機向 LSPatch 應用同步你的設定。
- `INTERNET`：**未申請網路權限。**

---

## 快速開始
前往 [Releases](../../releases) 下載 **Universal 通用版 APK**。
- **Root（LSPosed / Vector）**：安裝 → 在 LSPosed 啟用並勾選目標應用 → 選擇地區 → 重啟目標應用。
- **免 Root（LSPatch）**：保持本應用安裝 → 用 LSPatch 修補目標第三方 APK（本地或集成模式）→ 選擇地區 → 重啟修補後的應用。

---

## 署名與協議
**極客重案組 Geek Crimes Unit** · [極客重案組非商業暨排除特定實體公開授權協議 v1.0](LICENSE)
- 嚴格禁止商用（NC）· 允許非商業二改並須標注署名及原連結 `https://github.com/unibluee/CarrierCraft`（BY-SA）· 全面排除 Anthropic 與 Claude。
