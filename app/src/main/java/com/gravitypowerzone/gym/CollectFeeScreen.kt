package com.gravitypowerzone.gym

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun CollectFeeScreen(vm: GymViewModel, nav: NavController, preId: Long) {
    val ctx = LocalContext.current
    val members by vm.members.collectAsStateWithLifecycle()
    val plans by vm.plans.collectAsStateWithLifecycle()
    var memberIdx by remember { mutableIntStateOf(members.indexOfFirst { it.id == preId }) }
    var renewIdx by remember { mutableIntStateOf(0) }   // 0 = no renewal
    var amount by remember { mutableStateOf("") }
    var methodIdx by remember { mutableIntStateOf(0) }

    val methods = listOf("Cash", "UPI", "Bank Transfer")
    val methodLabels = listOf(stringResource(R.string.cash), stringResource(R.string.upi), stringResource(R.string.bank_transfer))
    val member = members.getOrNull(memberIdx)
    val renewPlan = if (renewIdx > 0) plans.getOrNull(renewIdx - 1) else null
    val due = (member?.pendingBalance ?: 0.0) + (renewPlan?.price ?: 0.0)
    val noRenewal = stringResource(R.string.no_renewal)

    ScreenScaffold(stringResource(R.string.collect_fee), nav) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Picker(stringResource(R.string.select_member), members.map { "${it.name} (${it.mobile})" },
                memberIdx, { memberIdx = it })
            if (member != null) {
                Text("${stringResource(R.string.pending)}: ${money(member.pendingBalance)}  •  " +
                        "${stringResource(R.string.expires_on)}: ${fmtDate(member.expiryDate)}")
            }
            Picker(stringResource(R.string.renew_plan),
                listOf(noRenewal) + plans.map { "${it.name} (${money(it.price)})" },
                renewIdx, { renewIdx = it })
            if (member != null) {
                Text("${stringResource(R.string.total_due)}: ${money(due)}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium)
            }
            OutlinedTextField(amount, { amount = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(stringResource(R.string.amount) + " (₹)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth())
            Picker(stringResource(R.string.payment_method), methodLabels, methodIdx, { methodIdx = it })
            Button(onClick = {
                val amt = if (amount.isBlank()) 0.0 else amount.toDoubleOrNull()
                when {
                    member == null -> toast(ctx, R.string.select_member_first)
                    amt == null || amt < 0 || (amt == 0.0 && renewPlan == null) -> toast(ctx, R.string.invalid_amount)
                    amt > due -> toast(ctx, R.string.amount_exceeds)
                    else -> vm.collectFee(member.id, renewPlan, amt, methods[methodIdx]) {
                        toast(ctx, R.string.saved); nav.popBackStack()
                    }
                }
            }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.save)) }
        }
    }
}
