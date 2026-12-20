package com.gravitypowerzone.gym

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import java.time.YearMonth

@Composable
fun DashboardScreen(vm: GymViewModel, nav: NavController) {
    val members by vm.members.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val today = todayEpoch()

    val total = members.size
    val active = members.count { it.expiryDate >= today }
    val todayColl = payments.filter { tsToDate(it.timestamp).toEpochDay() == today }.sumOf { it.amount }
    val thisMonth = YearMonth.now()
    val monthColl = payments.filter { YearMonth.from(tsToDate(it.timestamp)) == thisMonth }.sumOf { it.amount }
    val pending = members.sumOf { it.pendingBalance }
    val dueToday = members.filter { it.expiryDate == today }
    val upcoming = members.filter { it.expiryDate in (today + 1)..(today + 7) }.sortedBy { it.expiryDate }

    val stats = listOf(
        stringResource(R.string.total_members) to total.toString(),
        stringResource(R.string.active_members) to active.toString(),
        stringResource(R.string.expired_members) to (total - active).toString(),
        stringResource(R.string.pending_fees) to money(pending),
        stringResource(R.string.today_collection) to money(todayColl),
        stringResource(R.string.month_collection) to money(monthColl)
    )

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(vm.prefs.gymName, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button({ nav.navigate("member_form/0") }, Modifier.weight(1f),
                    contentPadding = PaddingValues(4.dp)) { Text(stringResource(R.string.add_member), fontSize = 12.sp, maxLines = 1) }
                Button({ nav.navigate("collect/0") }, Modifier.weight(1f),
                    contentPadding = PaddingValues(4.dp)) { Text(stringResource(R.string.collect_fee), fontSize = 12.sp, maxLines = 1) }
                Button({ nav.navigate("members") }, Modifier.weight(1f),
                    contentPadding = PaddingValues(4.dp)) { Text(stringResource(R.string.view_members), fontSize = 12.sp, maxLines = 1) }
            }
        }
        items(stats.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { (l, v) -> StatCard(l, v, Modifier.weight(1f)) }
            }
        }
        item { Text(stringResource(R.string.due_today), style = MaterialTheme.typography.titleMedium) }
        if (dueToday.isEmpty()) item { Text(stringResource(R.string.none)) }
        items(dueToday) { m -> MemberRow(m, today) { nav.navigate("member/${m.id}") } }

        item { Text(stringResource(R.string.upcoming_renewals), style = MaterialTheme.typography.titleMedium) }
        if (upcoming.isEmpty()) item { Text(stringResource(R.string.none)) }
        items(upcoming) { m -> MemberRow(m, today) { nav.navigate("member/${m.id}") } }
    }
}
