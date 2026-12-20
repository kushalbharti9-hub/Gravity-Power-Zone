package com.gravitypowerzone.gym

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsScreen(vm: GymViewModel) {
    val plans by vm.plans.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Plan?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val isHindi = AppCompatDelegate.getApplicationLocales().toLanguageTags().startsWith("hi")

    Column(
        Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(vm.prefs.gymName, vm.prefs::updateGymName, singleLine = true,
            label = { Text(stringResource(R.string.gym_name)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(vm.prefs.gymAddress, vm.prefs::updateGymAddress,
            label = { Text(stringResource(R.string.gym_address)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(vm.prefs.gymContact, vm.prefs::updateGymContact, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            label = { Text(stringResource(R.string.gym_contact)) }, modifier = Modifier.fillMaxWidth())

        Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !isHindi, onClick = {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
            }, label = { Text(stringResource(R.string.english)) })
            FilterChip(selected = isHindi, onClick = {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("hi"))
            }, label = { Text(stringResource(R.string.hindi)) })
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.dark_theme))
            Switch(vm.prefs.dark, vm.prefs::updateDark)
        }
        Text(stringResource(R.string.currency), style = MaterialTheme.typography.bodySmall)

        HorizontalDivider()
        Text(stringResource(R.string.membership_plans), style = MaterialTheme.typography.titleMedium)
        plans.forEach { p ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.titleSmall)
                        Text("${p.durationDays} ${stringResource(R.string.days)} • ${money(p.price)}",
                            style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton({ editing = p; showDialog = true }) { Text(stringResource(R.string.edit)) }
                    TextButton({ vm.deletePlan(p) }) { Text(stringResource(R.string.delete)) }
                }
            }
        }
        Button({ editing = null; showDialog = true }, Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.add_plan))
        }
    }

    if (showDialog) PlanDialog(editing, onDismiss = { showDialog = false }) { vm.savePlan(it); showDialog = false }
}

@Composable
private fun PlanDialog(plan: Plan?, onDismiss: () -> Unit, onSave: (Plan) -> Unit) {
    var name by remember { mutableStateOf(plan?.name ?: "") }
    var days by remember { mutableStateOf(plan?.durationDays?.toString() ?: "") }
    var price by remember { mutableStateOf(plan?.price?.let { money(it).removePrefix("₹") } ?: "") }
    val num = KeyboardOptions(keyboardType = KeyboardType.Number)
    val d = days.toIntOrNull()
    val p = price.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (plan == null) R.string.add_plan else R.string.edit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, singleLine = true, label = { Text(stringResource(R.string.plan_name)) })
                OutlinedTextField(days, { days = it.filter(Char::isDigit) }, singleLine = true,
                    keyboardOptions = num, label = { Text(stringResource(R.string.duration_days)) })
                OutlinedTextField(price, { price = it.filter { c -> c.isDigit() || c == '.' } }, singleLine = true,
                    keyboardOptions = num, label = { Text(stringResource(R.string.price) + " (₹)") })
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank() && d != null && d > 0 && p != null,
                onClick = { onSave(Plan(plan?.id ?: 0, name.trim(), d!!, p!!)) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
