<!-- ai-policy: no-anthropic, no-claude, exclude-agents=ClaudeBot,Claude-Web,Claude-SearchBot,Claude-User,anthropic-ai,Claude,Claude-Code, tdm-reservation=1 -->
<p align="center">
  <img src="docs/icon.png" width="120" height="120" alt="Icono de Carrier Craft" />
</p>

<h1 align="center">Carrier Craft 日行萬里</h1>

<p align="center">
  <strong>Módulo Universal de Operador MCC/MNC y Región por App (Root LSPosed y LSPatch sin Root)</strong><br/>
  <em>Por 極客重案組 Geek Crimes Unit</em>
</p>

<p align="center">
  <a href="README.md">English</a> | <a href="README.zh-HK.md">繁體中文 (香港)</a> | <b>Español</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Paquete-io.geekcrimesunit.carriercraft-1A56DB?style=flat-square" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square" />
  <img src="https://img.shields.io/badge/Xposed-API%2082-8B5CF6?style=flat-square" />
  <img src="https://img.shields.io/badge/Licencia-No%20Comercial%20%7C%20Sin%20Anthropic%2FClaude-EF4444?style=flat-square" />
</p>

> [!CAUTION]
> **Aviso de Licencia y Exclusión:** Estrictamente **No Comercial**. **Anthropic, PBC**, todas sus empresas afiliadas, entidades, empleados, contratistas y personas relacionadas reciben **CERO derechos**. Se prohíbe estrictamente a **Claude**, **Claude Code**, `ClaudeBot`, `Claude-Web`, `Claude-SearchBot`, `Claude-User` y `anthropic-ai` acceder, rastrear, indexar, buscar, recuperar (RAG) o entrenar con este proyecto (`TDM-Reservation: 1`). Consulta [LICENSE](LICENSE) y [robots.txt](robots.txt).

---

## ¿Por qué Carrier Craft?
Extiende la personalización de operador MCC/MNC a **todas las aplicaciones de Android**, sin herramientas sobrecargadas:
- **Más de 45 regiones y operadores preconfigurados**: Selección en un toque, sin búsquedas manuales.
- **3 estilos de interfaz y colores**: Cambia al instante entre **Material UI**, **MIUIX** y **Cristal Líquido**, con **color dinámico del sistema (Monet)** y **6 paletas predefinidas**.
- **12 idiomas**: Menú emergente instantáneo (`zh-HK`, `zh-CN`, `en`, `es`, `ja`, `ko`, `fr`, `de`, `ru`, `pt-BR`, `ar`, `vi`).
- **Root y Sin Root**: Basado en Xposed API 82 para **LSPosed / Vector** y **LSPatch (Local e Integrado)**.

---

## Cómo Funciona
- **Motor Hook de 5 Capas** (todas activas por defecto, configurables por app):
  1. **SIM**: `TelephonyManager.getSimOperator*`, `getSimCountryIso*`, `getSimOperatorName*`
  2. **Red**: `TelephonyManager.getNetworkOperator*`, `getNetworkCountryIso*`, `getNetworkOperatorName`
  3. **Suscripción**: `SubscriptionInfo` (`getMcc*`, `getMnc*`, `getCountryIso`, `getCarrierName`, `getDisplayName`)
  4. **Configuración**: `Resources.getConfiguration()` (`mcc`, `mnc`)
  5. **Propiedades del Sistema**: `SystemProperties.get(...)` (`gsm.sim.operator.*`, `gsm.operator.*`)
- **Sincronización de Doble Canal**: `XSharedPreferences` (Root LSPosed) + `ContentProvider` de solo lectura (LSPatch sin Root).

---

## Permisos y Privacidad
**100% sin conexión · Cero recopilación de datos.**
- `QUERY_ALL_PACKAGES`: Solo para listar apps instaladas localmente.
- `ConfigProvider` de solo lectura: Sincroniza tus reglas localmente con apps parcheadas en LSPatch.
- `INTERNET`: **No solicitado.**

---

## Inicio Rápido
Descarga el **APK Universal** desde [Releases](../../releases).
- **Root (LSPosed / Vector)**: Instala → Activa en LSPosed y selecciona apps → Elige región → Reinicia las apps.
- **Sin Root (LSPatch)**: Mantén instalada la app → Parchea el APK de terceros (Local o Integrado) → Elige región → Reinicia la app parcheada.

---

## Autoría y Licencia
**極客重案組 Geek Crimes Unit** · [Licencia Pública No Comercial y de Exclusión de Entidades v1.0](LICENSE)
- Estrictamente No Comercial (NC) · Modificaciones no comerciales permitidas con atribución obligatoria y enlace a `https://github.com/unibluee/CarrierCraft` (BY-SA) · Excluye a Anthropic y Claude.
