package com.gravitypowerzone.gym

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun MemberFormScreen(vm: GymViewModel, nav: NavController, id: Long) {
    val ctx = LocalContext.current
    val plans by vm.plans.collectAsStateWithLifecycle()
    val existing = remember(id) { vm.members.value.find { it.id == id } }
    val isEdit = existing != null
    val today = todayEpoch()

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var mobile by remember { mutableStateOf(existing?.mobile ?: "") }
    var address by remember { mutableStateOf(existing?.address ?: "") }
    var genderIdx by remember { mutableIntStateOf(if (existing?.gender == "Female") 1 else 0) }
    var age by remember { mutableStateOf(existing?.age?.takeIf { it > 0 }?.toString() ?: "") }
    var joining by remember { mutableLongStateOf(existing?.joiningDate ?: today) }
    var start by remember { mutableLongStateOf(existing?.startDate ?: today) }
    var planIdx by remember {
        mutableIntStateOf(existing?.let { e -> plans.indexOfFirst { it.id == e.planId }.coerceAtLeast(0) } ?: 0)
    }
    var fee by remember { mutableStateOf(existing?.monthlyFee?.let { money(it).removePrefix("₹") } ?: "") }
    var paid by remember { mutableStateOf("") }
    var methodIdx by remember { mutableIntStateOf(0) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var photoPath by remember { mutableStateOf(existing?.photoPath) }

    val plan = plans.getOrNull(planIdx)
    // Pre-fill fee for a new member once plans are available
    LaunchedEffect(plan?.id) { if (!isEdit && fee.isBlank() && plan != null) fee = money(plan.price).removePrefix("₹") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) copyPhoto(ctx, uri)?.let { photoPath = it }
    }
    val methods = listOf("Cash", "UPI", "Bank Transfer")
    val methodLabels = listOf(stringResource(R.string.cash), stringResource(R.string.upi), stringResource(R.string.bank_transfer))
    val genders = listOf("Male", "Female")
    val genderLabels = listOf(stringResource(R.string.male), stringResource(R.string.female))
    val num = KeyboardOptions(keyboardType = KeyboardType.Number)

    ScreenScaffold(stringResource(if (isEdit) R.string.edit_member else R.string.new_member), nav) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.name)) },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(mobile, { mobile = it.filter(Char::isDigit).take(10) },
                label = { Text(stringResource(R.string.mobile)) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(address, { address = it }, label = { Text(stringResource(R.string.address)) },
                modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Picker(stringResource(R.string.gender), genderLabels, genderIdx, { genderIdx = it }, Modifier.weight(1f))
                OutlinedTextField(age, { age = it.filter(Char::isDigit).take(3) },
                    label = { Text(stringResource(R.string.age)) }, singleLine = true,
                    keyboardOptions = num, modifier = Modifier.weight(1f))
            }
            DatePickerButton(stringResource(R.string.joining_date), joining, { joining = it })
            Picker(stringResource(R.string.plan),
                plans.map { "${it.name} (${money(it.price)})" }, planIdx,
                { planIdx = it; plans.getOrNull(it)?.let { p -> fee = money(p.price).removePrefix("₹") } })
            DatePickerButton(stringResource(R.string.start_date), start, { start = it })
            if (plan != null) {
                Text("${stringResource(R.string.expiry_date)}: ${fmtDate(start + plan.durationDays)}",
                    color = MaterialTheme.colorScheme.primary)
            }
            OutlinedTextField(fee, { fee = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(stringResource(R.string.monthly_fee) + " (₹)") }, singleLine = true,
                keyboardOptions = num, modifier = Modifier.fillMaxWidth())
            if (!isEdit) {
                OutlinedTextField(paid, { paid = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(stringResource(R.string.paid_now) + " (₹)") }, singleLine = true,
                    keyboardOptions = num, modifier = Modifier.fillMaxWidth())
                Picker(stringResource(R.string.payment_method), methodLabels, methodIdx, { methodIdx = it })
            }
            OutlinedTextField(notes, { notes = it }, label = { Text(stringResource(R.string.notes)) },
                modifier = Modifier.fillMaxWidth())
            OutlinedButton({
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }, Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.choose_photo) + if (photoPath != null) " ✓" else "")
            }

            Button(onClick = {
                val feeVal = fee.toDoubleOrNull()
                val paidVal = if (paid.isBlank()) 0.0 else paid.toDoubleOrNull()
                when {
                    name.isBlank() -> toast(ctx, R.string.invalid_name)
                    mobile.length != 10 -> toast(ctx, R.string.invalid_mobile)
                    plan == null -> toast(ctx, R.string.no_plan)
                    feeVal == null || feeVal < 0 || paidVal == null || paidVal < 0 -> toast(ctx, R.string.invalid_amount)
                    paidVal > feeVal -> toast(ctx, R.string.amount_exceeds)
                    else -> {
                        val member = Member(
                            id = existing?.id ?: 0, name = name.trim(), mobile = mobile,
                            address = address.trim(), gender = genders[genderIdx],
                            age = age.toIntOrNull() ?: 0, joiningDate = joining,
                            planId = plan.id, planName = plan.name,
                            startDate = start, expiryDate = start + plan.durationDays,
                            monthlyFee = feeVal, pendingBalance = existing?.pendingBalance ?: 0.0,
                            photoPath = photoPath, notes = notes.trim()
                        )
                        vm.saveMember(member, paidVal, methods[methodIdx]) {
                            toast(ctx, R.string.saved); nav.popBackStack()
                        }
                    }
                }
            }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.save)) }
        }
    }
}

fun toast(ctx: android.content.Context, res: Int) =
    Toast.makeText(ctx, ctx.getString(res), Toast.LENGTH_SHORT).show()
