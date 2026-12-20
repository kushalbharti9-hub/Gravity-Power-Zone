package com.gravitypowerzone.gym

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun MembersScreen(vm: GymViewModel, nav: NavController) {
    val members by vm.members.collectAsStateWithLifecycle()
    var q by remember { mutableStateOf("") }
    val today = todayEpoch()
    val filtered = members.filter {
        q.isBlank() || it.name.contains(q.trim(), ignoreCase = true) || it.mobile.contains(q.trim())
    }
    Scaffold(floatingActionButton = {
        FloatingActionButton(onClick = { nav.navigate("member_form/0") }) { Icon(Icons.Default.Add, null) }
    }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {
            OutlinedTextField(
                value = q, onValueChange = { q = it }, singleLine = true,
                label = { Text(stringResource(R.string.search_hint)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            if (filtered.isEmpty()) Text(stringResource(R.string.no_members))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { m ->
                    MemberRow(m, today) { nav.navigate("member/${m.id}") }
                }
            }
        }
    }
}

@Composable
fun MemberDetailScreen(vm: GymViewModel, nav: NavController, id: Long) {
    val members by vm.members.collectAsStateWithLifecycle()
    val m = members.find { it.id == id }
    var confirm by remember { mutableStateOf(false) }
    ScreenScaffold(m?.name ?: "", nav) { pad ->
        if (m == null) return@ScreenScaffold
        val photo = rememberPhoto(m.photoPath)
        Column(
            Modifier.padding(pad).padding(16.dp).fillMaxSize()
                .then(Modifier),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (photo != null) {
                Image(photo, null, Modifier.size(110.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            }
            InfoRow(stringResource(R.string.name), m.name)
            InfoRow(stringResource(R.string.mobile), m.mobile)
            InfoRow(stringResource(R.string.address), m.address.ifBlank { "-" })
            InfoRow(stringResource(R.string.gender), m.gender)
            InfoRow(stringResource(R.string.age), if (m.age > 0) m.age.toString() else "-")
            InfoRow(stringResource(R.string.joining_date), fmtDate(m.joiningDate))
            InfoRow(stringResource(R.string.plan), m.planName)
            InfoRow(stringResource(R.string.start_date), fmtDate(m.startDate))
            InfoRow(stringResource(R.string.expiry_date), fmtDate(m.expiryDate))
            InfoRow(stringResource(R.string.monthly_fee), money(m.monthlyFee))
            InfoRow(stringResource(R.string.pending), money(m.pendingBalance))
            InfoRow(stringResource(R.string.notes), m.notes.ifBlank { "-" })
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button({ nav.navigate("collect/${m.id}") }, Modifier.weight(1f)) { Text(stringResource(R.string.collect_fee), maxLines = 1) }
                OutlinedButton({ nav.navigate("member_form/${m.id}") }, Modifier.weight(1f)) { Text(stringResource(R.string.edit)) }
                OutlinedButton({ confirm = true }, Modifier.weight(1f)) { Text(stringResource(R.string.delete)) }
            }
        }
        if (confirm) {
            AlertDialog(
                onDismissRequest = { confirm = false },
                title = { Text(stringResource(R.string.delete_title)) },
                text = { Text(stringResource(R.string.delete_msg)) },
                confirmButton = {
                    TextButton({ confirm = false; vm.deleteMember(m) { nav.popBackStack() } }) {
                        Text(stringResource(R.string.delete))
                    }
                },
                dismissButton = { TextButton({ confirm = false }) { Text(stringResource(R.string.cancel)) } }
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, modifier = Modifier.padding(start = 16.dp))
    }
}
