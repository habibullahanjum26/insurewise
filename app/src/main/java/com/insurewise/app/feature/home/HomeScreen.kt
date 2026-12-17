package com.insurewise.app.feature.home

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.R
import com.insurewise.app.core.ads.AdsManager
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SectionHeader
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onContinueReading: (Int) -> Unit,
    onOpenCompare: () -> Unit,
    onOpenPremiumCalc: () -> Unit,
    onOpenDeductibleCalc: () -> Unit,
    onOpenBudget: () -> Unit,
    onOpenClaimPrep: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenProfile: () -> Unit,
    showAds: Boolean,
    personalizedAdsAllowed: Boolean = false,
    adsManager: AdsManager? = null,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "InsureWise",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Understand Your Coverage. Protect Your Money.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(
                        label = "${state.countryConfig.code} • ${state.countryConfig.currencyCode}",
                        tone = SemanticTone.INFO
                    )
                }
            }

            item {
                DisclaimerBanner(
                    text = "Educational & organizational tool only — not an insurer, broker, or legal adviser. ${state.countryConfig.regionalWarning}",
                    tone = SemanticTone.INFO
                )
            }

            if (state.isNewUser) {
                item {
                    InsureWiseCard(modifier = Modifier.testTag("home_welcome_empty_card")) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_policies),
                                contentDescription = "Start organizing policies and learning car insurance",
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Start Your Protection Plan", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Begin with Chapter 1 or add two competing quotes to compare side by side.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Continue Reading & Learning Progress
            item {
                val progress = if (state.totalChaptersCount > 0) {
                    state.completedChaptersCount.toFloat() / state.totalChaptersCount
                } else 0f
                InsureWiseCard(
                    onClick = { onContinueReading(state.continueChapter.id) },
                    modifier = Modifier.testTag("home_continue_reading_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Learning Progress", style = MaterialTheme.typography.titleMedium)
                        }
                        StatusBadge(
                            label = "${state.completedChaptersCount}/${state.totalChaptersCount} Done",
                            tone = if (state.completedChaptersCount == state.totalChaptersCount) SemanticTone.SUCCESS else SemanticTone.INFO
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Continue: ${state.continueChapter.numberLabel} — ${state.continueChapter.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = state.continueChapter.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // My Insurance Profile & Renewal Reminder
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InsureWiseCard(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_profile_summary_card")
                    ) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("My Profile", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = state.userProfile.insuranceProfileType.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (state.userProfile.vehicleLabel.isNotBlank()) {
                            Text(
                                text = listOf(state.userProfile.vehicleYear, state.userProfile.vehicleLabel)
                                    .filter { it.isNotBlank() }.joinToString(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    InsureWiseCard(
                        onClick = onOpenReminders,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_next_reminder_card")
                    ) {
                        Icon(Icons.Outlined.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Next Reminder", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        val reminder = state.nextReminder
                        if (reminder != null) {
                            Text(
                                text = reminder.title,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1
                            )
                            Text(
                                text = dateFormat.format(Date(reminder.triggerAtMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "No upcoming alerts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Tap to set renewal alert",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Quick Tools
            item {
                SectionHeader(title = "Quick Tools", subtitle = "Offline calculators, policy tools, and organizers")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickToolCard(
                            icon = Icons.Outlined.Balance,
                            title = "Compare Policies",
                            subtitle = "Side-by-side gaps",
                            onClick = onOpenCompare,
                            modifier = Modifier.weight(1f).testTag("quick_tool_compare")
                        )
                        QuickToolCard(
                            icon = Icons.Outlined.Calculate,
                            title = "Premium Calc",
                            subtitle = "True total cost",
                            onClick = onOpenPremiumCalc,
                            modifier = Modifier.weight(1f).testTag("quick_tool_premium")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickToolCard(
                            icon = Icons.Outlined.Shield,
                            title = state.countryConfig.deductibleTerm.split(" ").first() + " Calc",
                            subtitle = "Payout estimate",
                            onClick = onOpenDeductibleCalc,
                            modifier = Modifier.weight(1f).testTag("quick_tool_deductible")
                        )
                        QuickToolCard(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            title = "Budget Planner",
                            subtitle = "Vehicle cost share",
                            onClick = onOpenBudget,
                            modifier = Modifier.weight(1f).testTag("quick_tool_budget")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickToolCard(
                            icon = Icons.Outlined.ReportProblem,
                            title = "Claim Prep",
                            subtitle = "Accident checklist",
                            onClick = onOpenClaimPrep,
                            modifier = Modifier.weight(1f).testTag("quick_tool_claim")
                        )
                        QuickToolCard(
                            icon = Icons.Outlined.Description,
                            title = "Documents",
                            subtitle = "Offline vault",
                            onClick = onOpenDocuments,
                            modifier = Modifier.weight(1f).testTag("quick_tool_documents")
                        )
                    }
                }
            }

            // Recently Saved Policies
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        title = "Recently Saved Policies",
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = onOpenCompare) {
                        Text("Open")
                    }
                }
            }

            if (state.recentPolicies.isEmpty()) {
                item {
                    InsureWiseCard {
                        Text(
                            text = "No saved policies yet. Add 2 or more quotes in Compare to inspect differences, missing terms, and trade-offs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = onOpenCompare, modifier = Modifier.testTag("home_add_policy_cta")) {
                            Text("Compare Quotes")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            } else {
                items(
                    items = state.recentPolicies,
                    key = { it.id },
                    contentType = { "recent_policy" }
                ) { policy ->
                    InsureWiseCard(onClick = onOpenCompare) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(policy.insurerName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${policy.policyName} • ${policy.durationMonths} mo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CountryConfigs.formatMoney(policy.annualEquivalent, policy.currencySymbol) + "/yr",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = CountryConfigs.formatMoney(policy.monthlyEquivalent, policy.currencySymbol) + "/mo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Daily Tip
            item {
                InsureWiseCard(modifier = Modifier.testTag("home_daily_tip_card")) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("Daily Insurance Tip", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.dailyTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    InsureWiseCard(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
