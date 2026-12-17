package com.insurewise.app.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.R
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.domain.model.InsuranceProfileType
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { 5 })
    val scope = rememberCoroutineScope()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Step ${pagerState.currentPage + 1} of 5",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { viewModel.skipOnboarding(onFinished) },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("Skip")
                    }
                }

                LinearProgressIndicator(
                    progress = { (pagerState.currentPage + 1) / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    when (page) {
                        0 -> IntroOnboardingPage()
                        1 -> BenefitsOnboardingPage()
                        2 -> CountrySelectionPage(
                            selectedCode = state.selectedCountryCode,
                            onSelect = viewModel::selectCountry
                        )
                        3 -> VehicleInfoPage(
                            vehicleLabel = state.vehicleLabel,
                            vehicleYear = state.vehicleYear,
                            mileageBand = state.annualMileageBand,
                            onVehicleLabelChange = viewModel::updateVehicleLabel,
                            onVehicleYearChange = viewModel::updateVehicleYear,
                            onMileageChange = viewModel::updateMileageBand
                        )
                        else -> ProfileTypePage(
                            selected = state.selectedProfileType,
                            onSelect = viewModel::selectProfileType
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (pagerState.currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("onboarding_back_button")
                        ) {
                            Text("Back")
                        }
                    }
                    Button(
                        onClick = {
                            if (pagerState.currentPage < 4) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            } else {
                                viewModel.completeOnboarding(onFinished)
                            }
                        },
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("onboarding_next_button")
                    ) {
                        Text(if (pagerState.currentPage < 4) "Continue" else "Get Started")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroOnboardingPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_shield),
            contentDescription = "InsureWise protective shield and vehicle financial planning illustration",
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )
        Text(
            text = "Welcome to InsureWise",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Understand Your Coverage. Protect Your Money.",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Learn how car insurance works in plain language, compare competing quotes side by side, estimate true costs, prepare claim checklists, and keep your documents organized offline on your own device.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        DisclaimerBanner(
            text = "Independent educational & organizational app. InsureWise is not an insurer, broker, legal adviser, or claims authority. No account required.",
            tone = SemanticTone.INFO
        )
    }
}

@Composable
private fun BenefitsOnboardingPage() {
    val benefits = listOf(
        Triple(Icons.AutoMirrored.Outlined.MenuBook, "8-Chapter Interactive Guide", "Practical lessons, real examples, common mistakes, checklists, and quizzes."),
        Triple(Icons.Outlined.Balance, "Side-by-Side Policy Comparison", "Spot coverage gaps, exclusions, and trade-offs without price-only bias."),
        Triple(Icons.Outlined.Calculate, "Transparent Financial Tools", "True cost calculator, deductible math, and private vehicle budgeting."),
        Triple(Icons.Outlined.FolderOpen, "Offline Vault & Claim Prep", "Store policy records locally, export PDFs, and track renewal reminders.")
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Built for Clarity & Privacy",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Everything works offline on your device without mandatory sign-up.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        benefits.forEach { (icon, title, body) ->
            InsureWiseCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(text = title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountrySelectionPage(
    selectedCode: String,
    onSelect: (String) -> Unit
) {
    val selectedConfig = CountryConfigs.byCode(selectedCode)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Choose Your Region", style = MaterialTheme.typography.headlineMedium)
        }
        Text(
            text = "Sets local currency, insurance terminology (e.g., Deductible vs Excess), and document names.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        CountryConfigs.all.forEach { country ->
            val isSelected = country.code == selectedCode
            InsureWiseCard(
                onClick = { onSelect(country.code) },
                modifier = Modifier.testTag("country_option_${country.code}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = country.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${country.currencyCode} (${country.currencySymbol.trim()}) • ${country.deductibleTerm}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RadioButton(selected = isSelected, onClick = { onSelect(country.code) })
                }
            }
        }

        DisclaimerBanner(
            text = selectedConfig.regionalWarning,
            tone = SemanticTone.WARNING
        )
    }
}

@Composable
private fun VehicleInfoPage(
    vehicleLabel: String,
    vehicleYear: String,
    mileageBand: String,
    onVehicleLabelChange: (String) -> Unit,
    onVehicleYearChange: (String) -> Unit,
    onMileageChange: (String) -> Unit
) {
    val mileageOptions = listOf("Under 5,000/yr", "5,000–12,000/yr", "12,000–20,000/yr", "20,000+/yr")
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Optional Vehicle Info", style = MaterialTheme.typography.headlineMedium)
        }
        Text(
            text = "Stored strictly on your device to personalize your dashboard. Leave blank if you prefer.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = vehicleLabel,
            onValueChange = onVehicleLabelChange,
            label = { Text("Make & Model (optional)") },
            placeholder = { Text("e.g., Toyota Corolla Hybrid") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_vehicle_input")
        )
        OutlinedTextField(
            value = vehicleYear,
            onValueChange = onVehicleYearChange,
            label = { Text("Model Year (optional)") },
            placeholder = { Text("e.g., 2022") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_year_input")
        )
        Text("Estimated Annual Driving Distance", style = MaterialTheme.typography.titleSmall)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            mileageOptions.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { band ->
                        FilterChip(
                            selected = mileageBand == band,
                            onClick = { onMileageChange(if (mileageBand == band) "" else band) },
                            label = { Text(band) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTypePage(
    selected: InsuranceProfileType,
    onSelect: (InsuranceProfileType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Your Current Focus", style = MaterialTheme.typography.headlineMedium)
        }
        Text(
            text = "Helps InsureWise highlight the most relevant guides and tools first.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        InsuranceProfileType.entries.forEach { type ->
            val isSelected = type == selected
            InsureWiseCard(
                onClick = { onSelect(type) },
                modifier = Modifier.testTag("profile_type_${type.name}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = type.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = type.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
