package com.example.inventory.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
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
import com.example.inventory.ui.profile.ProfileDestination
import com.example.inventory.ui.store.ExploreDestination
import com.example.inventory.ui.store.StoreCartDestination
import com.example.inventory.ui.store.StoreCatalogDestination
import com.example.inventory.ui.store.WishlistDestination

data class ShopTabDestination(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit,
)

private val tabs = listOf(
    ShopTabDestination(
        route = StoreCatalogDestination.route,
        label = "Home",
        icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") },
    ),
    ShopTabDestination(
        route = ExploreDestination.route,
        label = "Explore",
        icon = { Icon(Icons.Outlined.Search, contentDescription = "Explore") },
    ),
    ShopTabDestination(
        route = StoreCartDestination.route,
        label = "Cart",
        icon = { Icon(Icons.Outlined.ShoppingCart, contentDescription = "Cart") },
    ),
    ShopTabDestination(
        route = WishlistDestination.route,
        label = "Wishlist",
        icon = { Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Wishlist") },
    ),
    ShopTabDestination(
        route = ProfileDestination.route,
        label = "Profile",
        icon = { Icon(Icons.Outlined.Person, contentDescription = "Profile") },
    ),
)

@Composable
fun ShopBottomBar(
    navController: NavHostController,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        tabs.forEach { tab ->
            val selected = currentDestination
                ?.hierarchy
                ?.any { it.route == tab.route } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(StoreCatalogDestination.route) { saveState = true }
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
