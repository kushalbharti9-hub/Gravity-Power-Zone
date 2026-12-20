package com.gravitypowerzone.gym

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

@Composable
fun App(vm: GymViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tabs = listOf(
        Triple("dashboard", R.string.dashboard, Icons.Default.Home),
        Triple("members", R.string.members, Icons.Default.Person),
        Triple("settings", R.string.settings, Icons.Default.Settings)
    )
    Scaffold(bottomBar = {
        if (route in tabs.map { it.first }) {
            NavigationBar {
                tabs.forEach { (r, label, icon) ->
                    NavigationBarItem(
                        selected = route == r,
                        onClick = {
                            nav.navigate(r) {
                                popUpTo("dashboard") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, null) },
                        label = { Text(stringResource(label)) }
                    )
                }
            }
        }
    }) { pad ->
        val idArg = listOf(navArgument("id") { type = NavType.LongType })
        NavHost(nav, "dashboard", Modifier.padding(pad)) {
            composable("dashboard") { DashboardScreen(vm, nav) }
            composable("members") { MembersScreen(vm, nav) }
            composable("settings") { SettingsScreen(vm) }
            composable("member_form/{id}", idArg) { MemberFormScreen(vm, nav, it.arguments!!.getLong("id")) }
            composable("member/{id}", idArg) { MemberDetailScreen(vm, nav, it.arguments!!.getLong("id")) }
            composable("collect/{id}", idArg) { CollectFeeScreen(vm, nav, it.arguments!!.getLong("id")) }
        }
    }
}
