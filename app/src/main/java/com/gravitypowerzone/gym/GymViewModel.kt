package com.gravitypowerzone.gym

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GymViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    val prefs = Prefs(app)

    val members: StateFlow<List<Member>> =
        db.memberDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val plans: StateFlow<List<Plan>> =
        db.planDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val payments: StateFlow<List<Payment>> =
        db.paymentDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            if (db.planDao().count() == 0) {
                listOf(
                    Plan(name = "15 Days", durationDays = 15, price = 500.0),
                    Plan(name = "1 Month", durationDays = 30, price = 800.0),
                    Plan(name = "3 Months", durationDays = 90, price = 2100.0),
                    Plan(name = "6 Months", durationDays = 180, price = 3800.0),
                    Plan(name = "1 Year", durationDays = 365, price = 6500.0)
                ).forEach { db.planDao().insert(it) }
            }
        }
    }

    /** New member: records optional first payment. Edit: updates details only (pending balance untouched). */
    fun saveMember(m: Member, paidNow: Double, method: String, onDone: () -> Unit) {
        viewModelScope.launch {
            if (m.id == 0L) {
                val pending = (m.monthlyFee - paidNow).coerceAtLeast(0.0)
                val id = db.memberDao().insert(m.copy(pendingBalance = pending))
                if (paidNow > 0) {
                    db.paymentDao().insert(
                        Payment(memberId = id, memberName = m.name, amount = paidNow,
                            method = method, timestamp = System.currentTimeMillis(), note = m.planName)
                    )
                }
            } else {
                db.memberDao().update(m)
            }
            onDone()
        }
    }

    fun deleteMember(m: Member, onDone: () -> Unit) {
        viewModelScope.launch { db.memberDao().delete(m); onDone() }
    }

    fun savePlan(p: Plan) {
        viewModelScope.launch { if (p.id == 0L) db.planDao().insert(p) else db.planDao().update(p) }
    }

    fun deletePlan(p: Plan) {
        viewModelScope.launch { db.planDao().delete(p) }
    }

    /**
     * Collect a fee. If [plan] is given the membership is renewed: new expiry is counted from the
     * old expiry (if still running) or from today, and the plan price is added to the pending balance.
     * Then [amount] is subtracted (partial payments supported). Payment rows are only ever added.
     */
    fun collectFee(memberId: Long, plan: Plan?, amount: Double, method: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val m = db.memberDao().get(memberId) ?: return@launch
            val today = todayEpoch()
            var updated = m
            if (plan != null) {
                val start = if (m.expiryDate >= today) m.expiryDate else today
                updated = updated.copy(
                    planId = plan.id, planName = plan.name,
                    startDate = start, expiryDate = start + plan.durationDays,
                    monthlyFee = plan.price,
                    pendingBalance = m.pendingBalance + plan.price
                )
            }
            updated = updated.copy(pendingBalance = (updated.pendingBalance - amount).coerceAtLeast(0.0))
            db.memberDao().update(updated)
            if (amount > 0) {
                db.paymentDao().insert(
                    Payment(memberId = m.id, memberName = m.name, amount = amount, method = method,
                        timestamp = System.currentTimeMillis(), note = plan?.name ?: "")
                )
            }
            onDone()
        }
    }
}
