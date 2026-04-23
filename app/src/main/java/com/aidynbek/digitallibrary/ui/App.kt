package com.aidynbek.digitallibrary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReportGmailerrorred
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aidynbek.digitallibrary.ui.screens.AdminScreen
import com.aidynbek.digitallibrary.ui.screens.LibraryScreen
import com.aidynbek.digitallibrary.ui.screens.ReportsScreen
import com.aidynbek.digitallibrary.ui.screens.SavedScreen
import com.aidynbek.digitallibrary.ui.theme.AccentEnd
import com.aidynbek.digitallibrary.ui.theme.AccentStart
import com.aidynbek.digitallibrary.ui.theme.AppBackground
import com.aidynbek.digitallibrary.ui.theme.SurfacePrimary
import com.aidynbek.digitallibrary.viewmodel.LibraryViewModel

data class NavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun DigitalLibraryApp(viewModel: LibraryViewModel) {
    val navController = rememberNavController()
    val items = listOf(
        NavItem("library", "Library", Icons.Outlined.Home),
        NavItem("saved", "Saved", Icons.Outlined.Bookmarks),
        NavItem("reports", "Report", Icons.Outlined.ReportGmailerrorred),
        NavItem("admin", "Admin", Icons.Outlined.AdminPanelSettings),
    )
    val currentRoute by navController.currentBackStackEntryAsState()

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            Row(modifier = Modifier.fillMaxWidth().background(AppBackground).padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.background(brush = Brush.linearGradient(listOf(AccentStart, AccentEnd)), shape = RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 10.dp)) { Text("DL") }
                Column { Text("Digital Library"); Text("Mobile version") }
            }
        },
        bottomBar = {
            Row(modifier = Modifier.fillMaxWidth().background(SurfacePrimary).padding(WindowInsets.navigationBars.asPaddingValues()).padding(horizontal = 8.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceAround) {
                items.forEach { item ->
                    NavigationBarItem(selected = currentRoute?.destination?.route == item.route, onClick = { navController.navigate(item.route) { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } }, icon = { Icon(item.icon, contentDescription = item.label) }, label = { Text(item.label) })
                }
            }
        },
    ) { padding ->
        NavHost(navController = navController, startDestination = "library", modifier = Modifier.padding(padding)) {
            composable("library") { LibraryScreen(viewModel) }
            composable("saved") { SavedScreen(viewModel) }
            composable("reports") { ReportsScreen(viewModel) }
            composable("admin") { AdminScreen(viewModel) }
        }
    }
}
