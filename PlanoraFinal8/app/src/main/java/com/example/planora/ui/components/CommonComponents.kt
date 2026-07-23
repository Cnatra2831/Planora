package com.example.planora.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.planora.R
import com.example.planora.domain.model.Plan
import com.example.planora.domain.model.PlanType
import com.example.planora.domain.model.Priority
import com.example.planora.localization.LocalAppSettings
import com.example.planora.localization.labelRes
import com.example.planora.util.formatDate
import java.util.Locale

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick = onClick, modifier = modifier, enabled = enabled) { Text(text) }
}

@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun ErrorContent(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(message, style = MaterialTheme.typography.bodyLarge)
        if (onRetry != null) {
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        }
    }
}

@Composable
fun EmptyState(title: String, message: String, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(Icons.Default.EventNote, stringResource(R.string.empty_plans_illustration), Modifier.padding(18.dp).size(48.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.height(16.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun PlanTypeChip(type: PlanType) {
    AssistChip(onClick = {}, label = { Text(stringResource(type.labelRes)) })
}

@Composable
fun PriorityChip(priority: Priority) {
    SuggestionChip(onClick = {}, label = { Text(stringResource(priority.labelRes)) })
}

@Composable
fun PlanCard(plan: Plan, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val settings = LocalAppSettings.current
    val locale = Locale.forLanguageTag(settings.language.languageTag)
    val due = plan.dueDateEpochMillis.formatDate(locale, settings.usePersianDigits, stringResource(R.string.not_set), settings.calendarSystem)
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(plan.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (plan.description.isNotBlank()) Text(plan.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { PlanTypeChip(plan.type); PriorityChip(plan.priority) }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.due_format, due), style = MaterialTheme.typography.labelMedium)
                LinearProgressIndicator(progress = { plan.progress.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            }
            Icon(if (LocalLayoutDirection.current == LayoutDirection.Rtl) Icons.Default.ChevronLeft else Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
fun FilterChipRowItem(selected: Boolean, text: String, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(text) })
}
