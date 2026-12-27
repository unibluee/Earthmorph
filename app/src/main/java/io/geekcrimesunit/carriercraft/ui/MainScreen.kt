package io.geekcrimesunit.carriercraft.ui

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.geekcrimesunit.carriercraft.BuildConfig
import io.geekcrimesunit.carriercraft.R
import io.geekcrimesunit.carriercraft.data.CarrierPresets
import io.geekcrimesunit.carriercraft.data.ConfigRepository
import io.geekcrimesunit.carriercraft.data.LocaleHelper
import io.geekcrimesunit.carriercraft.data.ThemeSettings
import io.geekcrimesunit.carriercraft.data.UiStyle
import io.geekcrimesunit.carriercraft.model.AppSpoofConfig
import io.geekcrimesunit.carriercraft.model.CarrierPreset
import io.geekcrimesunit.carriercraft.model.RegionGroup
import io.geekcrimesunit.carriercraft.model.SpoofStoreData
import io.geekcrimesunit.carriercraft.ui.components.AppConfigBottomSheet
import io.geekcrimesunit.carriercraft.ui.components.PresetSelectableRow
import io.geekcrimesunit.carriercraft.ui.theme.LocalIsDarkTheme
import io.geekcrimesunit.carriercraft.ui.theme.LocalUiStyle
import io.geekcrimesunit.carriercraft.ui.theme.PresetColorPalettes
import io.geekcrimesunit.carriercraft.ui.theme.StyledAppBackground
import io.geekcrimesunit.carriercraft.ui.theme.StyledCard
import io.geekcrimesunit.carriercraft.xposed.ModuleStatus
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    themeSettings: ThemeSettings,
    onThemeSettingsChanged: (ThemeSettings) -> Unit,
    onLanguageSelected: (String) -> Unit,
) {
    val context = LocalContext.current
    val locale = remember(context) { LocaleHelper.currentLocale(context) }
    val uiStyle = LocalUiStyle.current
    val dark = LocalIsDarkTheme.current

    val storeData by viewModel.storeData.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val isLoadingApps by viewModel.isLoadingApps.collectAsState()
    val diagnostics by viewModel.diagnostics.collectAsState()

    var currentTab by remember { mutableIntStateOf(0) }
    var editingApp by remember { mutableStateOf<InstalledAppItem?>(null) }
    var editingGlobal by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showNotice(msg: String) {
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navBarContainerColor = when (uiStyle) {
        UiStyle.LIQUID_GLASS -> if (dark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.65f)
        UiStyle.MIUIX -> if (dark) Color(0xFF141416) else Color.White
        UiStyle.MATERIAL -> MaterialTheme.colorScheme.surface
    }

    StyledAppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    title = {
                        Column {
                            Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold)
                            Text(
                                text = stringResource(R.string.app_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        if (currentTab == 0) {
                            IconButton(onClick = { viewModel.loadInstalledApps() }) {
                                Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                            }
                        } else if (currentTab == 2) {
                            IconButton(onClick = { viewModel.refreshDiagnostics(context) }) {
                                Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                            }
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(
                    containerColor = navBarContainerColor,
                    tonalElevation = if (uiStyle == UiStyle.MATERIAL) 3.dp else 0.dp
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_apps)) }
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(Icons.Default.Public, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_presets)) }
                    )
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = {
                            currentTab = 2
                            viewModel.refreshDiagnostics(context)
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_settings)) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    0 -> AppsTab(
                        storeData = storeData,
                        apps = installedApps,
                        isLoading = isLoadingApps,
                        locale = locale,
                        onToggleGlobal = { enabled ->
                            val fallback = storeData.globalConfig
                                ?: AppSpoofConfig.fromPreset(CarrierPresets.all.first())
                            viewModel.updateGlobalConfig(enabled, fallback)
                            showNotice(
                                context.getString(
                                    if (enabled) R.string.snack_global_enabled else R.string.snack_global_disabled
                                )
                            )
                        },
                        onEditGlobal = { editingGlobal = true },
                        onSelectApp = { editingApp = it }
                    )

                    1 -> PresetsTab(
                        storeData = storeData,
                        locale = locale,
                        onPickAsGlobal = { preset ->
                            val cfg = AppSpoofConfig.fromPreset(preset, enabled = true)
                            viewModel.updateGlobalConfig(true, cfg)
                            showNotice(context.getString(R.string.snack_global_set, preset.displayTitle(locale)))
                        }
                    )

                    2 -> SettingsAndDiagnosticsTab(
                        diagnostics = diagnostics,
                        themeSettings = themeSettings,
                        onThemeSettingsChanged = onThemeSettingsChanged,
                        onRefresh = { viewModel.refreshDiagnostics(context) },
                        onLanguageSelected = onLanguageSelected,
                    )
                }
            }
        }
    }

    editingApp?.let { app ->
        val existing = storeData.appConfigs[app.packageName]
        AppConfigBottomSheet(
            title = app.label,
            subtitle = app.packageName,
            initialConfig = existing ?: storeData.globalConfig,
            allowDelete = existing != null,
            onDismiss = { editingApp = null },
            onSave = { config ->
                viewModel.saveAppConfig(app.packageName, config)
                editingApp = null
                showNotice(context.getString(R.string.snack_app_saved, app.label))
            },
            onDelete = {
                viewModel.removeAppConfig(app.packageName)
                editingApp = null
                showNotice(context.getString(R.string.snack_app_cleared, app.label))
            }
        )
    }

    if (editingGlobal) {
        AppConfigBottomSheet(
            title = stringResource(R.string.global_sheet_title),
            subtitle = stringResource(R.string.global_sheet_subtitle),
            initialConfig = storeData.globalConfig ?: AppSpoofConfig.fromPreset(CarrierPresets.all.first()),
            allowDelete = false,
            onDismiss = { editingGlobal = false },
            onSave = { config ->
                viewModel.updateGlobalConfig(config.enabled, config)
                editingGlobal = false
                showNotice(context.getString(R.string.snack_global_updated))
            }
        )
    }
}

@Composable
private fun AppsTab(
    storeData: SpoofStoreData,
    apps: List<InstalledAppItem>,
    isLoading: Boolean,
    locale: Locale,
    onToggleGlobal: (Boolean) -> Unit,
    onEditGlobal: () -> Unit,
    onSelectApp: (InstalledAppItem) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var showSystemApps by remember { mutableStateOf(false) }
    var configuredOnly by remember { mutableStateOf(false) }

    val filteredApps = remember(apps, searchQuery, showSystemApps, configuredOnly, storeData) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        apps.filter { app ->
            val matchSystem = showSystemApps || !app.isSystem || storeData.appConfigs.containsKey(app.packageName)
            val matchConfigured = !configuredOnly || storeData.appConfigs.containsKey(app.packageName)
            val matchQuery = q.isEmpty() ||
                app.label.lowercase(Locale.ROOT).contains(q) ||
                app.packageName.lowercase(Locale.ROOT).contains(q)
            matchSystem && matchConfigured && matchQuery
        }.sortedByDescending { storeData.appConfigs.containsKey(it.packageName) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        StyledCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onEditGlobal),
            emphasized = storeData.globalEnabled
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = stringResource(R.string.global_card_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    val globalSummary = storeData.globalConfig?.let { cfg ->
                        val preset = CarrierPresets.findById(cfg.presetId)
                            ?: CarrierPresets.findByNumeric(cfg.mcc, cfg.mnc)
                        val name = preset?.displayTitle(locale) ?: "${cfg.operatorName} (${cfg.operatorNumeric})"
                        "$name · ${cfg.operatorNumeric} (${cfg.iso.uppercase(Locale.ROOT)})"
                    } ?: stringResource(R.string.global_card_empty)
                    Text(
                        text = globalSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = storeData.globalEnabled,
                    onCheckedChange = onToggleGlobal
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_apps_hint)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = configuredOnly,
                onClick = { configuredOnly = !configuredOnly },
                label = { Text(stringResource(R.string.filter_configured, storeData.appConfigs.size)) }
            )
            FilterChip(
                selected = showSystemApps,
                onClick = { showSystemApps = !showSystemApps },
                label = { Text(stringResource(R.string.filter_show_system)) }
            )
        }

        Spacer(Modifier.height(6.dp))

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val perApp = storeData.appConfigs[app.packageName]
                    AppListItemCard(
                        app = app,
                        perAppConfig = perApp,
                        globalEnabled = storeData.globalEnabled,
                        locale = locale,
                        onClick = { onSelectApp(app) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppListItemCard(
    app: InstalledAppItem,
    perAppConfig: AppSpoofConfig?,
    globalEnabled: Boolean,
    locale: Locale,
    onClick: () -> Unit,
) {
    StyledCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        emphasized = perAppConfig?.enabled == true
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.SimCard, contentDescription = null)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val badgeText = when {
                    perAppConfig != null && perAppConfig.enabled -> {
                        val preset = CarrierPresets.findById(perAppConfig.presetId)
                            ?: CarrierPresets.findByNumeric(perAppConfig.mcc, perAppConfig.mnc)
                        val title = preset?.displayTitle(locale) ?: perAppConfig.operatorName
                        "$title (${perAppConfig.operatorNumeric})"
                    }
                    perAppConfig != null && !perAppConfig.enabled -> stringResource(R.string.badge_disabled)
                    globalEnabled -> stringResource(R.string.badge_follow_global)
                    else -> null
                }

                if (badgeText != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (perAppConfig?.enabled == true) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetsTab(
    storeData: SpoofStoreData,
    locale: Locale,
    onPickAsGlobal: (CarrierPreset) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<RegionGroup?>(null) }

    val filtered = remember(searchQuery, selectedGroup, locale) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        CarrierPresets.all.filter { preset ->
            val matchGroup = selectedGroup == null || preset.regionGroup == selectedGroup
            val matchQuery = q.isEmpty() ||
                preset.localizedCountryName(locale).lowercase(Locale.ROOT).contains(q) ||
                preset.fallbackCountryName.lowercase(Locale.ROOT).contains(q) ||
                preset.carrierName.lowercase(Locale.ROOT).contains(q) ||
                preset.operatorNumeric.contains(q) ||
                preset.iso.lowercase(Locale.ROOT).contains(q)
            matchGroup && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.presets_tip),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_presets_hint)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedGroup == null,
                onClick = { selectedGroup = null },
                label = { Text(stringResource(R.string.group_all)) }
            )
            RegionGroup.entries.forEach { group ->
                FilterChip(
                    selected = selectedGroup == group,
                    onClick = { selectedGroup = group },
                    label = { Text(stringResource(group.labelRes)) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { preset ->
                val global = storeData.globalConfig
                val isSelected = storeData.globalEnabled && global != null &&
                    global.mcc == preset.mcc && global.mnc == preset.mnc
                PresetSelectableRow(
                    preset = preset,
                    locale = locale,
                    selected = isSelected,
                    onClick = { onPickAsGlobal(preset) }
                )
            }
        }
    }
}

@Composable
private fun SettingsAndDiagnosticsTab(
    diagnostics: DiagnosticSnapshot,
    themeSettings: ThemeSettings,
    onThemeSettingsChanged: (ThemeSettings) -> Unit,
    onRefresh: () -> Unit,
    onLanguageSelected: (String) -> Unit,
) {
    val context = LocalContext.current
    val active = ModuleStatus.isModuleActive()
    val frameworkRaw = ModuleStatus.getFrameworkInfo()
    val framework = frameworkRaw.ifBlank { stringResource(R.string.status_not_active_value) }
    val currentLangTag = remember(context) { ConfigRepository.getLanguageTag(context) }
    val systemDefaultLabel = stringResource(R.string.lang_system)
    var showLanguageDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Module status banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (active) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (active) Color(0xFF15803D) else MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(if (active) R.string.status_active else R.string.status_inactive),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color(0xFF14532D) else MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = stringResource(R.string.status_framework, framework),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (active) Color(0xFF166534) else MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        // Appearance & UI Style Card (Material UI / MIUIX / Liquid Glass + Dynamic/Preset Colors)
        StyledCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_appearance_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = stringResource(R.string.settings_ui_style),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val styles = listOf(
                        UiStyle.MATERIAL to R.string.style_material,
                        UiStyle.MIUIX to R.string.style_miuix,
                        UiStyle.LIQUID_GLASS to R.string.style_liquid_glass,
                    )
                    styles.forEach { (style, labelRes) ->
                        FilterChip(
                            selected = themeSettings.uiStyle == style,
                            onClick = { onThemeSettingsChanged(themeSettings.copy(uiStyle = style)) },
                            label = { Text(stringResource(labelRes), maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onThemeSettingsChanged(
                                    themeSettings.copy(useDynamicColor = !themeSettings.useDynamicColor)
                                )
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.color_dynamic),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = themeSettings.useDynamicColor,
                            onCheckedChange = {
                                onThemeSettingsChanged(themeSettings.copy(useDynamicColor = it))
                            }
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.color_preset),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PresetColorPalettes.forEachIndexed { index, palette ->
                        val selected = !themeSettings.useDynamicColor && themeSettings.presetColorIndex == index
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.previewColor)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    onThemeSettingsChanged(
                                        themeSettings.copy(
                                            useDynamicColor = false,
                                            presetColorIndex = index
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Click-to-popup Language Picker Row
        StyledCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showLanguageDialog = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_language_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = LocaleHelper.displayNameForTag(currentLangTag, systemDefaultLabel),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live 5-layer diagnostics
        StyledCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.diag_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    AssistChip(
                        onClick = onRefresh,
                        label = { Text(stringResource(R.string.refresh)) }
                    )
                }
                DiagnosticRow("1. SIM Operator (getSimOperator)", diagnostics.simOperator)
                DiagnosticRow("   SIM ISO (getSimCountryIso)", diagnostics.simCountryIso)
                DiagnosticRow("   SIM Name (getSimOperatorName)", diagnostics.simOperatorName)
                DiagnosticRow("2. Network Operator (getNetworkOperator)", diagnostics.networkOperator)
                DiagnosticRow("   Network ISO (getNetworkCountryIso)", diagnostics.networkCountryIso)
                DiagnosticRow("   Network Name (getNetworkOperatorName)", diagnostics.networkOperatorName)
                DiagnosticRow("3. SubscriptionInfo", diagnostics.subscriptionInfoSummary)
                DiagnosticRow("4. Resources Configuration", diagnostics.configMccMnc)
                DiagnosticRow("5. SystemProperties gsm.sim.operator.numeric", diagnostics.sysPropSimNumeric)
                DiagnosticRow("   SystemProperties gsm.operator.numeric", diagnostics.sysPropNetNumeric)
                DiagnosticRow("   SystemProperties gsm.sim.operator.iso-country", diagnostics.sysPropSimIso)
            }
        }

        // Usage Guide
        StyledCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.guide_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.guide_root_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.guide_root_body),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = stringResource(R.string.guide_lspatch_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.guide_lspatch_body),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // About & License Card
        StyledCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.about_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${stringResource(R.string.app_name)}  v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.about_author),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.about_license),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.about_privacy),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.settings_language_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                ) {
                    items(LocaleHelper.supportedLanguages, key = { it.tag }) { option ->
                        val label = if (option.tag.isEmpty()) systemDefaultLabel else option.nativeName
                        val isSelected = currentLangTag == option.tag
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    showLanguageDialog = false
                                    if (!isSelected) {
                                        onLanguageSelected(option.tag)
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    showLanguageDialog = false
                                    if (!isSelected) {
                                        onLanguageSelected(option.tag)
                                    }
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
