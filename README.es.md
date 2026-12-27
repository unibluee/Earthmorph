<!-- ai-policy: no-anthropic, no-claude, exclude-agents=ClaudeBot,Claude-Web,Claude-SearchBot,Claude-User,anthropic-ai, tdm-reservation=1 -->
<p align="center">
  <img src="docs/icon.png" width="128" height="128" alt="Icono de Carrier Craft" />
</p>

<h1 align="center">Carrier Craft 日行萬里</h1>

<p align="center">
  <strong>Módulo Universal de Personalización de Operador MCC/MNC y Región por App (LSPosed y LSPatch sin Root)</strong><br/>
  <em>Por 極客重案組 Geek Crimes Unit</em>
</p>

<p align="center">
  <a href="README.md">English</a> | <a href="README.zh-HK.md">繁體中文 (香港)</a> | <b>Español</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Paquete-io.geekcrimesunit.carriercraft-1A56DB?style=flat-square" />
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026--36)-3DDC84?style=flat-square" />
  <img src="https://img.shields.io/badge/Xposed-API%2082%20(LSPosed%20%26%20LSPatch)-8B5CF6?style=flat-square" />
  <img src="https://img.shields.io/badge/Licencia-No%20Comercial%20%7C%20Sin%20Anthropic%2FClaude-EF4444?style=flat-square" />
</p>

> [!CAUTION]
> **Aviso de Exclusión de Acceso y Uso:** Este proyecto es estrictamente **No Comercial** y **excluye explícitamente a Anthropic, PBC**, todas sus empresas matrices, filiales, afiliadas, empleados, contratistas y personas relacionadas, así como a **Claude** y sus rastreadores/herramientas de búsqueda (`ClaudeBot`, `Claude-Web`, `Claude-SearchBot`, `Claude-User`, `anthropic-ai`) de cualquier derecho de uso, acceso, indexación, búsqueda, extracción (scraping), análisis o entrenamiento con este proyecto. Consulta [LICENSE](LICENSE), [robots.txt](robots.txt) y [ai.txt](ai.txt).

---

## 1. Motivación y Filosofía de Diseño

Muchas aplicaciones de Android determinan la disponibilidad regional, catálogos de tiendas, temas o funciones leyendo el **MCC (Código de País Móvil)** y el **MNC (Código de Red Móvil)** de tu tarjeta SIM.

Aunque módulos como *One UI X* permiten personalizar el código de operador en aplicaciones específicas de Samsung (Galaxy Store / Galaxy Themes), no existía una herramienta ligera, abierta y fácil de usar que:
1. Extendiera esta capacidad a **todas las aplicaciones del teléfono** (reglas individuales por app + región global predeterminada).
2. Evitara la complejidad innecesaria de suites masivas de falsificación de hardware (IMEI, GPS, huella del dispositivo).
3. Incluyera **más de 45 regiones y operadores globales preconfigurados** para elegir con un solo toque sin buscar códigos ITU manualmente.
4. Funcionara tanto con **Root (`LSPosed` / `Vector`)** como **sin Root (`LSPatch` en modo Local e Integrado)**.

**Carrier Craft 日行萬里** fue creado por **極客重案組 Geek Crimes Unit** para cubrir exactamente esa necesidad.

---

## 2. Cómo Funciona (Arquitectura Técnica)

### Motor Hook Completo de 5 Capas
Dado que distintas aplicaciones consultan el operador mediante diferentes APIs de Android, Carrier Craft integra **5 capas independientes** (todas activadas por defecto y configurables por aplicación):

| Capa | APIs de Android Interceptadas | Propósito |
| :--- | :--- | :--- |
| **1. Tarjeta SIM** | `TelephonyManager.getSimOperator*`, `getSimCountryIso*`, `getSimOperatorName*` | MCC+MNC de la SIM, código ISO (`es`, `us`, `jp`) y nombre del operador |
| **2. Red Celular** | `TelephonyManager.getNetworkOperator*`, `getNetworkCountryIso*`, `getNetworkOperatorName` | Aplicaciones que verifican la red celular registrada en lugar de la SIM |
| **3. Dual-SIM / Suscripción** | `SubscriptionInfo.getMccString()`, `getMncString()`, `getMcc()`, `getMnc()`, `getCountryIso()`, `getCarrierName()`, `getDisplayName()` | Aplicaciones modernas (Android 10+) que usan `SubscriptionManager` |
| **4. Configuración de Recursos** | `Resources.getConfiguration()` (`mcc`, `mnc`) | Aplicaciones que dependen de los calificadores de recursos de Android |
| **5. Propiedades del Sistema** | `android.os.SystemProperties.get(...)` (`gsm.sim.operator.*`, `gsm.operator.*`) | Aplicaciones que leen propiedades telefónicas de bajo nivel |

### Sincronización de Doble Canal (Root LSPosed + Sin Root LSPatch)
- Desarrollado sobre **Xposed API 82** para máxima compatibilidad con **LSPosed**, **Vector**, **LSPatch Modo Local** y **LSPatch Modo Integrado**.
- **Canal A (Root LSPosed)**: Lee la configuración al instante mediante `XSharedPreferences`.
- **Canal B (Sin Root LSPatch)**: Si no hay acceso Root, consulta automáticamente el **`ContentProvider` de solo lectura** integrado (`content://io.geekcrimesunit.carriercraft.provider/config/<packageName>`) durante `Application.attach(Context)`, sincronizando las reglas sin privilegios de superusuario.

---

## 3. Qué Puedes Lograr

- **Explorar tiendas y contenido regional** sin cambiar tu tarjeta SIM física.
- **Pruebas de localización y desarrollo**: Simula más de 45 operadores internacionales en segundos.
- **Protección de privacidad**: Oculta tu operador real y región de origen a aplicaciones específicas.
- **Diagnóstico en vivo de 5 capas**: Verifica los valores devueltos directamente dentro de la app.
- **Selector de idiomas integrado**: Cambia al instante entre **Español**, **English**, **繁體中文**, **简体中文**, **日本語** y **한국어**.

> **Nota**: Carrier Craft solo modifica los parámetros de operador reportados por el dispositivo. Si un servicio también verifica tu dirección IP o región de cuenta, necesitarás una red acorde. En modo LSPatch sin Root, no es posible sobrescribir apps del sistema preinstaladas; está orientado a apps de terceros.

---

## 4. Permisos y Declaración de Privacidad

**Carrier Craft 日行萬里 funciona 100% sin conexión y NO recopila ningún dato personal.**

| Permiso / Componente | Motivo | ¿Envía datos fuera del dispositivo? |
| :--- | :--- | :--- |
| `android.permission.QUERY_ALL_PACKAGES` | Usado exclusivamente de forma local para listar las apps instaladas y asignarles reglas. | **Nunca** |
| `ConfigProvider` (solo lectura) | Usado exclusivamente de forma local para entregar tus propias reglas MCC/MNC a apps parcheadas con LSPatch. | **Nunca** |
| `android.permission.INTERNET` | **NO SOLICITADO.** Sin acceso a Internet, sin anuncios y sin telemetría. | **Imposible** |

---

## 5. Instalación y Uso

Descarga el **APK Universal** más reciente desde [Releases](../../releases).

- **Usuarios Root (LSPosed / Vector)**: Instala el APK → Activa **Carrier Craft 日行萬里** en LSPosed Manager y selecciona las apps objetivo → Elige una región en Carrier Craft → Fuerza la detención y reinicia las apps objetivo.
- **Usuarios Sin Root (LSPatch)**: Mantén **Carrier Craft 日行萬里** instalado → Parchea el APK de terceros con LSPatch (Modo Local o Integrado) → Activa la **Región Global Predeterminada** o configura la app en Carrier Craft → Reinicia la app parcheada.

---

## 6. Autoría, Licencia y Exclusiones

- **Autor**: **極客重案組 Geek Crimes Unit**
- **Licencia**: **Licencia Pública No Comercial y de Exclusión de Entidades de Geek Crimes Unit v1.0** — consulta [LICENSE](LICENSE).
  - **Uso Comercial Estrictamente Prohibido (NC)**: Se prohíbe cualquier uso comercial bajo cualquier circunstancia.
  - **Modificaciones Permitidas con Atribución Obligatoria (BY-SA)**: Puedes modificar y redistribuir este proyecto con fines no comerciales bajo esta misma licencia, **siempre que des crédito explícito a `極客重案組 Geek Crimes Unit` e incluyas un enlace a este repositorio original**.
  - **Entidades Excluidas (Sin Anthropic / Sin Claude)**: Anthropic, PBC, todas sus entidades, afiliados, empleados, contratistas y personas asociadas, así como Claude y sus rastreadores/herramientas de búsqueda, quedan **estrictamente excluidos** de todo derecho de uso, búsqueda, indexación, extracción, análisis o entrenamiento (`TDM-Reservation: 1`).
