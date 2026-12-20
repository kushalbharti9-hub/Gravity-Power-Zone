package com.gravitypowerzone.gym

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("gpz_prefs", Context.MODE_PRIVATE)
    var dark by mutableStateOf(sp.getBoolean("dark", true)); private set
    var gymName by mutableStateOf(sp.getString("gymName", "Gravity Power Zone") ?: ""); private set
    var gymAddress by mutableStateOf(sp.getString("gymAddress", "") ?: ""); private set
    var gymContact by mutableStateOf(sp.getString("gymContact", "") ?: ""); private set

    fun updateDark(v: Boolean) { dark = v; sp.edit().putBoolean("dark", v).apply() }
    fun updateGymName(v: String) { gymName = v; sp.edit().putString("gymName", v).apply() }
    fun updateGymAddress(v: String) { gymAddress = v; sp.edit().putString("gymAddress", v).apply() }
    fun updateGymContact(v: String) { gymContact = v; sp.edit().putString("gymContact", v).apply() }
}
