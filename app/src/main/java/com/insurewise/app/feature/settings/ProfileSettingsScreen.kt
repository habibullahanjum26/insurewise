package com.insurewise.app.feature.settings

import android.app.Activity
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.datastore.ThemeMode
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SectionHeader
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.domain.model.InsuranceProfileType

@Composable
fun ProfileSettingsScreen(
    onReplayOnboarding: () -> Unit,
    viewModel: ProfileSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var vehicleLabel by remember { mutableStateOf(state.userProfile.vehicleLabel) }
    var vehicleYear by remember { mutableStateOf(state.userProfile.vehicleYear) }
    var mileageBand by remember { mutableStateOf(state.userProfile.annualMileageBand) }
    var showWipeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.userProfile) {
        vehicleLabel = state.userProfile.vehicleLabel
        vehicleYear = state.userProfile.vehicleYear
        mileageBand = state.userProfile.annualMileageBand
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Profile & Privacy", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Local-first configuration, regional terminology, and privacy controls",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            state.statusMessage?.let { msg ->
                item { DisclaimerBanner(text = msg, tone = SemanticTone.SUCCESS) }
            }

            // Country Config
            item {
                InsureWiseCard {
                    SectionHeader(
                        title = "Country & Currency",
                        subtitle = "${state.countryConfig.name} (${state.countryConfig.currencyCode}) • ${state.countryConfig.deductibleTerm}"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CountryConfigs.all.forEach { c ->
                            FilterChip(
                                selected = state.userProfile.selectedCountryCode == c.code,
                                onClick = { viewModel.updateCountry(c.code) },
                                label = { Text("${c.code} (${c.currencySymbol.trim()})") },
                                modifier = Modifier.testTag("settings_country_${c.code}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    DisclaimerBanner(text = state.countryConfig.regionalWarning, tone = SemanticTone.WARNING)
                }
            }

            // Profile Type & Vehicle Info
            item {
                InsureWiseCard {
                    Text("My Insurance Focus", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InsuranceProfileType.entries.forEach { type ->
                            FilterChip(
                                selected = state.userProfile.insuranceProfileType == type,
                                onClick = { viewModel.updateProfileType(type) },
                                label = { Text(type.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = vehicleLabel,
                        onValueChange = { vehicleLabel = it },
                        label = { Text("Vehicle Make & Model (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = vehicleYear,
                            onValueChange = { vehicleYear = it.filter { ch -> ch.isDigit() }.take(4) },
                            label = { Text("Year") },
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                        OutlinedTextField(
                            value = mileageBand,
                            onValueChange = { mileageBand = it },
                            label = { Text("Annual Distance") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { viewModel.updateVehicleInfo(vehicleLabel, vehicleYear, mileageBand) },
                        modifier = Modifier.fillMaxWidth().testTag("settings_save_vehicle")
                    ) { Text("Save Vehicle Info") }
                }
            }

            // Appearance
            item {
                InsureWiseCard {
                    Text("Appearance & Reading Comfort", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = state.settings.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("settings_theme_${mode.name}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Reader Text Size (${(state.settings.readerTextScale * 100).toInt()}%)")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.setReaderTextScale(state.settings.readerTextScale - 0.1f) }) { Text("A-") }
                            OutlinedButton(onClick = { viewModel.setReaderTextScale(state.settings.readerTextScale + 0.1f) }) { Text("A+") }
                        }
                    }
                }
            }

            // Privacy & Consent
            item {
                InsureWiseCard {
                    Text("Privacy & Consent", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "No account required. No bank or payment card access. Sensitive entries (income, policy numbers, claim notes) are encrypted locally on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ConsentToggleRow(
                        title = "Anonymous Usage Analytics",
                        subtitle = "Helps improve educational chapters (off by default)",
                        checked = state.settings.analyticsConsent,
                        onCheckedChange = viewModel::setAnalyticsConsent
                    )
                    ConsentToggleRow(
                        title = "Crash Diagnostics",
                        subtitle = "Send technical crash logs without personal data",
                        checked = state.settings.crashlyticsConsent,
                        onCheckedChange = viewModel::setCrashlyticsConsent
                    )
                    ConsentToggleRow(
                        title = "Personalized Ads (Google Ad Manager)",
                        subtitle = "When off, only non-personalized ads (npa=1) are requested",
                        checked = state.settings.personalizedAdsConsent,
                        onCheckedChange = viewModel::setPersonalizedAdsConsent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (context is Activity) {
                        OutlinedButton(
                            onClick = { viewModel.showAdPrivacyOptions(context) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Ad Privacy Options (UMP)") }
                    }
                }
            }

            // Disclaimers & Data Wipe
            item {
                InsureWiseCard {
                    Text("Legal & Educational Notice", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "InsureWise is an independent educational and organizational tool. It does not underwrite, broker, or sell insurance, provide legal advice, or guarantee claim outcomes or savings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onReplayOnboarding,
                            modifier = Modifier.weight(1f).testTag("settings_replay_onboarding")
                        ) { Text("Setup Guide") }
                        Button(
                            onClick = { showWipeDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).testTag("settings_wipe_data")
                        ) { Text("Delete Local Data") }
                    }
                }
            }
        }
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text("Delete All Local Data?") },
            text = { Text("This permanently deletes all saved policies, calculations, claims, documents, reminders, and progress from this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllLocalData()
                        showWipeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete Everything") }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ConsentToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
