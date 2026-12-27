package io.geekcrimesunit.carriercraft.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.geekcrimesunit.carriercraft.R
import io.geekcrimesunit.carriercraft.data.CarrierPresets
import io.geekcrimesunit.carriercraft.data.LocaleHelper
import io.geekcrimesunit.carriercraft.model.AppSpoofConfig
import io.geekcrimesunit.carriercraft.model.CarrierPreset
import io.geekcrimesunit.carriercraft.model.RegionGroup
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppConfigBottomSheet(
    title: String,
    subtitle: String,
    initialConfig: AppSpoofConfig?,
    allowDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (AppSpoofConfig) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val locale = remember(context) { LocaleHelper.currentLocale(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var enabled by remember { mutableStateOf(initialConfig?.enabled ?: true) }
    var selectedPresetId by remember { mutableStateOf(initialConfig?.presetId) }
    var mcc by remember { mutableStateOf(initialConfig?.mcc ?: "440") }
    var mnc by remember { mutableStateOf(initialConfig?.mnc ?: "10") }
    var iso by remember { mutableStateOf(initialConfig?.iso ?: "jp") }
    var operatorName by remember { mutableStateOf(initialConfig?.operatorName ?: "NTT DOCOMO") }

    var hookSim by remember { mutableStateOf(initialConfig?.hookSim ?: true) }
    var hookNetwork by remember { mutableStateOf(initialConfig?.hookNetwork ?: true) }
    var hookSubscription by remember { mutableStateOf(initialConfig?.hookSubscription ?: true) }
    var hookConfiguration by remember { mutableStateOf(initialConfig?.hookConfiguration ?: true) }
    var hookSystemProperties by remember { mutableStateOf(initialConfig?.hookSystemProperties ?: true) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<RegionGroup?>(null) }
    var showAdvanced by remember { mutableStateOf(false) }

    val filteredPresets = remember(searchQuery, selectedGroup, locale) {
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

    val isValidInput = mcc.length == 3 && mcc.all { it.isDigit() } &&
        mnc.length in 2..3 && mnc.all { it.isDigit() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Column(Modifier.padding(14.dp)) {
                    val matchedPreset = CarrierPresets.findById(selectedPresetId)
                        ?: CarrierPresets.findByNumeric(mcc, mnc)
                    Text(
                        text = matchedPreset?.displayTitle(locale)
                            ?: stringResource(R.string.custom_carrier_prefix, operatorName),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "MCC: $mcc  |  MNC: $mnc  |  ISO: ${iso.uppercase(Locale.ROOT)}  |  $operatorName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.quick_pick_region),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.search_presets_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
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
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredPresets, key = { it.id }) { preset ->
                    val isSelected = mcc == preset.mcc && mnc == preset.mnc && iso.equals(preset.iso, ignoreCase = true)
                    PresetSelectableRow(
                        preset = preset,
                        locale = locale,
                        selected = isSelected,
                        onClick = {
                            selectedPresetId = preset.id
                            mcc = preset.mcc
                            mnc = preset.mnc
                            iso = preset.iso
                            operatorName = preset.carrierName
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAdvanced = !showAdvanced }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.advanced_settings_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (showAdvanced) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            AnimatedVisibility(visible = showAdvanced) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mcc,
                            onValueChange = {
                                if (it.length <= 3 && it.all { c -> c.isDigit() }) {
                                    mcc = it
                                    selectedPresetId = null
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text(stringResource(R.string.label_mcc)) },
                            singleLine = true,
                            isError = mcc.length != 3,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = mnc,
                            onValueChange = {
                                if (it.length <= 3 && it.all { c -> c.isDigit() }) {
                                    mnc = it
                                    selectedPresetId = null
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text(stringResource(R.string.label_mnc)) },
                            singleLine = true,
                            isError = mnc.length !in 2..3,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = iso,
                            onValueChange = {
                                if (it.length <= 2 && it.all { c -> c.isLetter() }) {
                                    iso = it.lowercase(Locale.ROOT)
                                    selectedPresetId = null
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text(stringResource(R.string.label_iso)) },
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = operatorName,
                        onValueChange = {
                            operatorName = it
                            selectedPresetId = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.label_operator_name)) },
                        singleLine = true
                    )

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.hook_layers_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HookToggleRow(stringResource(R.string.hook_sim_title), stringResource(R.string.hook_sim_desc), hookSim) { hookSim = it }
                    HookToggleRow(stringResource(R.string.hook_network_title), stringResource(R.string.hook_network_desc), hookNetwork) { hookNetwork = it }
                    HookToggleRow(stringResource(R.string.hook_sub_title), stringResource(R.string.hook_sub_desc), hookSubscription) { hookSubscription = it }
                    HookToggleRow(stringResource(R.string.hook_config_title), stringResource(R.string.hook_config_desc), hookConfiguration) { hookConfiguration = it }
                    HookToggleRow(stringResource(R.string.hook_sysprop_title), stringResource(R.string.hook_sysprop_desc), hookSystemProperties) { hookSystemProperties = it }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (allowDelete && onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.clear_rule))
                    }
                }
                Button(
                    onClick = {
                        onSave(
                            AppSpoofConfig(
                                enabled = enabled,
                                presetId = selectedPresetId,
                                mcc = mcc,
                                mnc = mnc,
                                iso = iso.lowercase(Locale.ROOT),
                                operatorName = operatorName.trim(),
                                hookSim = hookSim,
                                hookNetwork = hookNetwork,
                                hookSubscription = hookSubscription,
                                hookConfiguration = hookConfiguration,
                                hookSystemProperties = hookSystemProperties,
                            )
                        )
                    },
                    enabled = isValidInput,
                    modifier = Modifier.weight(1.5f)
                ) {
                    Text(stringResource(R.string.save_apply))
                }
            }
        }
    }
}

@Composable
fun PresetSelectableRow(
    preset: CarrierPreset,
    locale: Locale,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preset.displayTitle(locale),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "MCC+MNC: ${preset.operatorNumeric}  ·  ISO: ${preset.iso.uppercase(Locale.ROOT)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.selected),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun HookToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
