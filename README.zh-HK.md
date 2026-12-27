<!-- ai-policy: no-anthropic, no-claude, exclude-agents=ClaudeBot,Claude-Web,Claude-SearchBot,Claude-User,anthropic-ai, tdm-reservation=1 -->
<p align="center">
  <img src="docs/icon.png" width="128" height="128" alt="Carrier Craft 日行萬里 圖標" />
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
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026--36)-3DDC84?style=flat-square" />
  <img src="https://img.shields.io/badge/Xposed-API%2082%20(LSPosed%20%26%20LSPatch)-8B5CF6?style=flat-square" />
  <img src="https://img.shields.io/badge/協議-嚴禁商用%20%7C%20排除%20Anthropic%2FClaude-EF4444?style=flat-square" />
</p>

> [!CAUTION]
> **授權限制與特定實體排除聲明：** 本專案**無論如何嚴格禁止商用**，並**明確排除 Anthropic, PBC 及其所有關聯公司、實體、員工、承包商及相關個人**之任何使用權；同時嚴格禁止 **Claude** 及相關爬蟲與搜尋工具（`ClaudeBot`、`Claude-Web`、`Claude-SearchBot`、`Claude-User`、`anthropic-ai`）存取、搜尋、索引、抓取、分析或訓練本專案任何內容。詳見 [LICENSE](LICENSE)、[robots.txt](robots.txt) 與 [ai.txt](ai.txt)。

---

## 一、設計構思與初衷（為何設計這個軟件？）

許多 Android 應用程式會透過讀取 SIM 卡與電信網路的 **MCC（行動國家代碼）** 和 **MNC（行動網路代碼）**，來決定商店區域、主題與字體內容、功能開關或地區限制。

先前部分模組（例如 *One UI X*）僅針對特定三星內建應用（Galaxy Store、Galaxy Themes）提供單一 `getSimOperator()` 偽裝；而市面上其他設備偽裝工具往往過於臃腫（將機型、IMEI、GPS、基站等混雜在一起），不僅對新手極不友善、需要自己查表手動填寫數字代碼，更幾乎清一色只支援 Root 環境，無法在免 Root 的 LSPatch 下使用。

因此，**極客重案組 Geek Crimes Unit** 設計了 **Carrier Craft 日行萬里**：
1. **擴展至手機上所有應用**：不限品牌與系統，支援「單獨應用規則」與「全域預設地區」。
2. **極致用戶友好**：直接預填全球 **45+ 地區與主流運營商參數**，打開介面點一下地區就自動套用完整 MCC/MNC/ISO/運營商名稱，無需查表。
3. **五層 API 完整融合**：不只 Hook 單一方法，將 Android 取得運營商資訊的 5 大層級全部融合，大幅提升第三方應用的相容性。
4. **Root 與免 Root 雙通**：同時相容 **LSPosed / Vector（Root）** 與 **LSPatch 本地掛載 / 集成模式（免 Root）**。

---

## 二、技術實現原理（功能如何實現？）

### 1. 五層運營商與地區 Hook 引擎
針對不同 App 讀取運營商與地區的各種路徑，本模組融合了以下 5 層 Hook（預設全開，亦可在進階選單逐層開關）：

| 層級 | 攔截的 Android 系統 API | 作用與說明 |
| :--- | :--- | :--- |
| **1. SIM 卡資訊** | `TelephonyManager.getSimOperator*`、`getSimCountryIso*`、`getSimOperatorName*` | 最常見的 SIM 卡 MCC+MNC、ISO 地區碼（如 `jp` / `us`）與運營商名稱 |
| **2. 網路基地台資訊** | `TelephonyManager.getNetworkOperator*`、`getNetworkCountryIso*`、`getNetworkOperatorName` | 涵蓋會檢查目前註冊網路基地台（而非 SIM 卡）的串流、社群與商店類應用 |
| **3. 雙卡 / 訂閱資訊** | `SubscriptionInfo.getMccString()`、`getMncString()`、`getMcc()`、`getMnc()`、`getCountryIso()`、`getCarrierName()`、`getDisplayName()` | 涵蓋 Android 10+ 改用 `SubscriptionManager` 讀取各卡槽資訊的新版應用 |
| **4. 系統資源配置** | `Resources.getConfiguration()`（覆寫 `mcc` 與 `mnc`） | 涵蓋依賴資源限定符或 `Configuration` 判斷地區的應用 |
| **5. 底層系統屬性** | `android.os.SystemProperties.get(...)`（攔截 `gsm.sim.operator.*` 與 `gsm.operator.*`） | 涵蓋直接讀取底層電信系統屬性的特定應用 |

### 2. LSPosed + LSPatch 雙通道跨進程設定同步
- 採用 **Xposed API 82** 開發，確保同時相容 **LSPosed**、**Zygisk-LSPosed**、**Vector** 以及免 Root 的 **LSPatch（本地模式與集成模式）**。
- **通道 A（Root LSPosed）**：優先透過 `XSharedPreferences`（開啟 `xposedsharedprefs`）同步極速讀取。
- **通道 B（免 Root LSPatch）**：當無 Root 權限導致 `XSharedPreferences` 無法跨沙盒讀取時，自動於 `Application.attach(Context)` 階段透過本應用內建的**唯讀 `ContentProvider`**（`content://io.geekcrimesunit.carriercraft.provider/config/<packageName>`）即時取得使用者設定，實現免 Root 動態切換地區！

---

## 三、能透過這個軟件實現什麼？

- **跨區瀏覽應用商店與內容**：免拔卡、免換卡，自由切換各地區運營商視角。
- **開發與測試多地區在地化行為**：快速切換 45+ 全球運營商環境，驗證 App 在不同地區／電信商下的 UI 與邏輯。
- **保護真實 SIM 卡隱私**：防止特定第三方 App 讀取你真實的電信商與歸屬地。
- **內建 5 層即時環境檢測**：在「檢測與設定」分頁直接檢視目前 5 層 API 回傳值，確認偽裝效果。
- **內建語言切換**：支援 **繁體中文、简体中文、English、Español、日本語、한국어** 共 6 種語言即時切換。

> **注意事項**：本模組僅修改裝置回報的運營商與地區參數；若目標服務同時校驗 IP 歸屬地或帳號註冊地，需自行搭配對應網路環境。免 Root 的 LSPatch 因系統簽名限制無法覆蓋系統內建 App，主要適用於第三方應用。

---

## 四、權限申請與隱私聲明（收集什麼權限？）

**Carrier Craft 日行萬里 100% 離線運行，絕不收集任何用戶數據。**

| 權限 / 元件 | 用途說明 | 是否上傳資料？ |
| :--- | :--- | :--- |
| `android.permission.QUERY_ALL_PACKAGES` | 僅用於在本機讀取已安裝的應用列表，方便你為不同 App 設定運營商規則。 | **絕不** |
| 唯讀導出 `ConfigProvider` | 僅用於在免 Root LSPatch 模式下，將你本機設定的 MCC/MNC 規則傳遞給已修補的目標 App；不允許外部寫入或修改。 | **絕不** |
| `android.permission.INTERNET` | **完全未申請網路權限**。本軟件無聯網能力、無廣告、無統計埋點。 | **技術上不可能** |

---

## 五、安裝與使用方式

請前往 [Releases](../../releases) 下載最新 **Universal 通用版 APK**。

- **Root 用戶（LSPosed / Vector）**：安裝 APK → 在 LSPosed 管理器啟用 **Carrier Craft 日行萬里** 並勾選目標應用 → 在本應用內選擇地區 → 強制停止並重啟目標應用。
- **免 Root 用戶（LSPatch）**：保持本應用安裝於手機 → 使用 LSPatch 修補目標第三方 APK（本地模式掛載或集成模式嵌入）→ 在本應用開啟「全域預設地區」或為該 App 單獨選擇地區 → 重啟修補後的 App 即可生效。

---

## 六、署名、授權協議與排除條款

- **署名**：**極客重案組 Geek Crimes Unit**
- **授權協議**：**極客重案組非商業暨排除特定實體公開授權協議 v1.0**，詳見 [LICENSE](LICENSE)。
  - **無論如何嚴格禁止商用（NC）**：禁止任何形式的商業用途、付費分發、廣告變現打包或商業再分發。
  - **允許二改但必須署名並標注來源（BY-SA）**：允許基於本專案進行非商業二次開發與分享，但衍生作品必須沿用完全相同的授權協議，且**必須明確標注來源署名「極客重案組 Geek Crimes Unit」並附上本專案原始連結**。
  - **特定實體排除（禁止 Anthropic 與 Claude）**：明確排除 **Anthropic, PBC** 及其所有關聯公司、實體、員工、承包商與個人，並嚴格禁止 **Claude** 及相關爬蟲／搜尋工具對本專案進行使用、搜尋、索引、抓取、分析或 AI 模型訓練（`TDM-Reservation: 1`）。
