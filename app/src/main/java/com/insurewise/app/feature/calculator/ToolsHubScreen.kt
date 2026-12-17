package com.insurewise.app.feature.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SemanticTone

@Composable
fun ToolsHubScreen(
    onOpenPremiumCalc: () -> Unit,
    onOpenDeductibleCalc: () -> Unit,
    onOpenBudgetPlanner: () -> Unit,
    onOpenClaimPrep: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenGlossary: () -> Unit
) {
    val tools = listOf(
        ToolEntry("Premium Calculator", "Convert monthly/annual quotes with fees, taxes & discounts into true cost.", Icons.Outlined.Calculate, onOpenPremiumCalc, "tool_card_premium"),
        ToolEntry("Deductible / Excess Simulator", "Estimate insurer vs out-of-pocket split with worked examples.", Icons.Outlined.Shield, onOpenDeductibleCalc, "tool_card_deductible"),
        ToolEntry("Insurance Budget Planner", "Compare insurance against total monthly vehicle costs privately.", Icons.Outlined.AccountBalanceWallet, onOpenBudgetPlanner, "tool_card_budget"),
        ToolEntry("Claim Preparation Assistant", "Step-by-step accident checklist, photo organizer & PDF export.", Icons.Outlined.ReportProblem, onOpenClaimPrep, "tool_card_claims"),
        ToolEntry("Document Organizer", "Offline vault for policies, renewal notices, receipts & notes.", Icons.Outlined.Description, onOpenDocuments, "tool_card_documents"),
        ToolEntry("Reminders & Alerts", "Schedule renewals, payments, policy reviews & claim follow-ups.", Icons.Outlined.Alarm, onOpenReminders, "tool_card_reminders"),
        ToolEntry("Insurance Glossary", "Searchable plain-English definitions with country variations.", Icons.AutoMirrored.Outlined.MenuBook, onOpenGlossary, "tool_card_glossary")
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Planning & Protection Tools", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Offline calculators, claim prep, vault, and reminders — zero ads shown inside tools.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                DisclaimerBanner(
                    text = "All calculations are educational estimates only—not binding insurer quotes or claim payout guarantees.",
                    tone = SemanticTone.INFO
                )
            }

            items(tools.size) { idx ->
                val item = tools[idx]
                InsureWiseCard(
                    onClick = item.onClick,
                    modifier = Modifier.testTag(item.testTag)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private data class ToolEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val testTag: String
)
