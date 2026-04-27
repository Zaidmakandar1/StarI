package com.example.inventory.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import com.example.inventory.ui.admin.AdminDashboardDestination
import com.example.inventory.ui.admin.AdminOrdersDestination
import com.example.inventory.ui.admin.AdminProfileDestination
import com.example.inventory.ui.admin.AdminProductsDestination
import com.example.inventory.ui.admin.AdminReportsDestination
import com.example.inventory.ui.admin.AdminSettingsDestination

data class AdminTabDestination(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit,
)

private val adminTabs = listOf(
    AdminTabDestination(
        route = AdminDashboardDestination.route,
        label = "Dashboard",
        icon = { Icon(Icons.Outlined.Home, contentDescription = "Dashboard") },
    ),
    AdminTabDestination(
        route = AdminProfileDestination.route,
        label = "Profile",
        icon = { Icon(Icons.Outlined.Person, contentDescription = "Profile") },
    ),
    AdminTabDestination(
        route = AdminProductsDestination.route,
        label = "Products",
        icon = { Icon(Icons.Outlined.ShoppingCart, contentDescription = "Products") },
    ),
    AdminTabDestination(
        route = AdminOrdersDestination.route,
        label = "Orders",
        icon = { Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Orders") },
    ),
    AdminTabDestination(
        route = AdminReportsDestination.route,
        label = "Reports",
        icon = { Icon(Icons.Outlined.Settings, contentDescription = "Reports") },
    ),
    AdminTabDestination(
        route = AdminSettingsDestination.route,
        label = "Settings",
        icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
    ),
)

@Composable
fun AdminBottomBar(
    navController: NavHostController,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        adminTabs.forEach { tab ->
            val selected = currentDestination
                ?.hierarchy
                ?.any { it.route == tab.route } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(AdminDashboardDestination.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = tab.icon,
                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
        }
    }
}