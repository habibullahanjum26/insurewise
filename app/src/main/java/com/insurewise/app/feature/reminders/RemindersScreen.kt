package com.insurewise.app.feature.reminders

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Snooze
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.EmptyStatePanel
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge
import com.insurewise.app.domain.model.ReminderRecord
import com.insurewise.app.domain.model.ReminderStatus
import com.insurewise.app.domain.model.ReminderType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    onBack: () -> Unit,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderRecord?>(null) }
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.US) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissionState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reminders & Alerts") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reminders_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    item {
                        InsureWiseCard {
                            Text("Enable Notification Permission", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Allow notifications so InsureWise can alert you locally for renewals, payments, and claim follow-ups.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                modifier = Modifier.testTag("reminders_request_permission")
                            ) {
                                Text("Allow Notifications")
                            }
                        }
                    }
                }

                state.statusMessage?.let { msg ->
                    item { DisclaimerBanner(text = msg, tone = SemanticTone.SUCCESS) }
                }

                item {
                    Button(
                        onClick = {
                            if (!state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            editingReminder = null
                            showCreateDialog = true
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reminders_add_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Schedule Reminder")
                    }
                }

                if (state.reminders.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.Alarm,
                            title = "No Reminders Scheduled",
                            description = "Set a 30-day renewal checkup, monthly payment alert, annual review, or claim follow-up."
                        )
                    }
                } else {
                    items(state.reminders, key = { it.id }, contentType = { "reminder" }) { rem ->
                        InsureWiseCard(
                            onClick = {
                                editingReminder = rem
                                showCreateDialog = true
                            },
                            modifier = Modifier.testTag("reminder_card_${rem.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(rem.type.label, SemanticTone.INFO)
                                StatusBadge(
                                    label = rem.status.label,
                                    tone = when (rem.status) {
                                        ReminderStatus.ACTIVE -> SemanticTone.SUCCESS
                                        ReminderStatus.SNOOZED -> SemanticTone.WARNING
                                        ReminderStatus.COMPLETED -> SemanticTone.INFO
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(rem.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Scheduled: ${dateFormat.format(Date(rem.triggerAtMillis))}" +
                                    (rem.recurrenceIntervalDays?.let { " • Repeats every ${it}d" } ?: " • One-time"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (rem.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(rem.notes, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (rem.status != ReminderStatus.COMPLETED) {
                                    OutlinedButton(onClick = { viewModel.snoozeOneDay(rem) }) {
                                        Icon(Icons.Outlined.Snooze, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Snooze 24h")
                                    }
                                    OutlinedButton(onClick = { viewModel.markCompleted(rem.id) }) {
                                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Done")
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteReminder(rem.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete reminder")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        ReminderEditorDialog(
            initial = editingReminder,
            onDismiss = { showCreateDialog = false },
            onSave = { rec ->
                viewModel.saveReminder(rec) { showCreateDialog = false }
            }
        )
    }
}

@Composable
private fun ReminderEditorDialog(
    initial: ReminderRecord?,
    onDismiss: () -> Unit,
    onSave: (ReminderRecord) -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: ReminderType.RENEWAL) }
    var title by remember { mutableStateOf(initial?.title ?: "Policy Renewal Checkup") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var daysFromNow by remember {
        val days = initial?.let {
            ((it.triggerAtMillis - System.currentTimeMillis()) / TimeUnit.DAYS.toMillis(1)).coerceAtLeast(1)
        } ?: 30L
        mutableStateOf(days.toString())
    }
    var recurrenceDays by remember { mutableStateOf<Int?>(initial?.recurrenceIntervalDays) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Reminder" else "Edit Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReminderType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reminder_title_input")
                )
                OutlinedTextField(
                    value = daysFromNow,
                    onValueChange = { daysFromNow = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Remind in how many days?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Recurrence", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(null to "One-time", 30 to "30d", 90 to "90d", 365 to "Annual").forEach { (days, lbl) ->
                        FilterChip(
                            selected = recurrenceDays == days,
                            onClick = { recurrenceDays = days },
                            label = { Text(lbl) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val d = (daysFromNow.toLongOrNull() ?: 1L).coerceAtLeast(0L)
                    val trigger = System.currentTimeMillis() + if (d == 0L) TimeUnit.MINUTES.toMillis(1) else TimeUnit.DAYS.toMillis(d)
                    onSave(
                        ReminderRecord(
                            id = initial?.id ?: 0L,
                            type = type,
                            title = title,
                            notes = notes,
                            triggerAtMillis = trigger,
                            recurrenceIntervalDays = recurrenceDays,
                            status = ReminderStatus.ACTIVE,
                            linkedDocumentId = initial?.linkedDocumentId
                        )
                    )
                },
                modifier = Modifier.testTag("reminder_save_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
