package com.example.inventory.ui.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.inventory.InventoryApplication
import com.example.inventory.data.SessionManager
import com.example.inventory.data.AdminRepository
import com.example.inventory.ui.auth.AuthDestination
import com.example.inventory.ui.auth.AuthScreen
import com.example.inventory.ui.auth.GoogleAuthDestination
import com.example.inventory.ui.auth.GoogleAuthPlaceholderScreen
import com.example.inventory.ui.auth.OtpAuthDestination
import com.example.inventory.ui.auth.OtpAuthPlaceholderScreen
import com.example.inventory.ui.auth.SplashDestination
import com.example.inventory.ui.auth.SplashScreen
import com.example.inventory.ui.store.CartItem
import com.example.inventory.ui.store.CheckoutDetails
import com.example.inventory.ui.store.LensCoating
import com.example.inventory.ui.store.LensType
import com.example.inventory.ui.store.OrderRecord
import com.example.inventory.ui.store.ProductDetailsScreen
import com.example.inventory.ui.store.StoreCartDestination
import com.example.inventory.ui.store.StoreCartScreen
import com.example.inventory.ui.store.StoreCatalogDestination
import com.example.inventory.ui.store.StoreCatalogScreen
import com.example.inventory.ui.store.StoreCheckoutDestination
import com.example.inventory.ui.store.StoreCheckoutScreen
import com.example.inventory.ui.store.StoreOrdersDestination
import com.example.inventory.ui.store.StoreOrdersScreen
import com.example.inventory.ui.store.StoreProductDetailsDestination
import com.example.inventory.ui.store.ExploreDestination
import com.example.inventory.ui.store.ExploreScreen
import com.example.inventory.ui.store.WishlistDestination
import com.example.inventory.ui.store.WishlistScreen
import com.example.inventory.ui.profile.ProfileDestination
import com.example.inventory.ui.profile.ProfileScreen
import com.example.inventory.ui.admin.AdminDashboardDestination
import com.example.inventory.ui.admin.AdminDashboardScreen
import com.example.inventory.ui.admin.AdminProfileDestination
import com.example.inventory.ui.admin.AdminProfileScreen
import com.example.inventory.ui.admin.AdminOrdersDestination
import com.example.inventory.ui.admin.AdminOrdersScreen
import com.example.inventory.ui.admin.AdminProductEditorDestination
import com.example.inventory.ui.admin.AdminProductEditorScreen
import com.example.inventory.ui.admin.AdminProductsDestination
import com.example.inventory.ui.admin.AdminProductsScreen
import com.example.inventory.ui.admin.AdminReportsDestination
import com.example.inventory.ui.admin.AdminReportsScreen
import com.example.inventory.ui.admin.AdminSettingsDestination
import com.example.inventory.ui.admin.AdminSettingsScreen
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import org.json.JSONArray
import org.json.JSONObject

/**
 * Provides Navigation graph for the application.
 */
@Composable
fun InventoryNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appContainer = remember(context) {
        (context.applicationContext as InventoryApplication).container
    }
    val products by appContainer.productsRepository.getAllProductsStream().collectAsState(initial = emptyList())
    val cartItems = remember { mutableStateListOf<CartItem>() }
    val orders = remember { mutableStateListOf<OrderRecord>() }
    var cartRestored by remember { mutableStateOf(false) }
    val sessionManager = remember(context) { SessionManager(context) }
    val adminRepository = remember { AdminRepository() }
    val navigationScope = rememberCoroutineScope()

    fun navigateToAuthenticatedHome() {
        navigationScope.launch {
            val destination = if (adminRepository.isCurrentUserAdmin()) {
                AdminDashboardDestination.route
            } else {
                StoreCatalogDestination.route
            }

            navController.navigate(destination) {
                popUpTo(AuthDestination.route) { inclusive = true }
            }
        }
    }

    fun addToCart(
        productId: Int,
        lensType: LensType = LensType.STANDARD,
        coating: LensCoating = LensCoating.NONE,
    ) {
        val product = products.find { it.id == productId } ?: return
        val lookupKey = "${product.id}-${lensType.name}-${coating.name}"
        val existingIndex = cartItems.indexOfFirst { it.key == lookupKey }
        if (existingIndex >= 0) {
            val current = cartItems[existingIndex]
            cartItems[existingIndex] = current.copy(quantity = current.quantity + 1)
        } else {
            cartItems.add(
                CartItem(
                    product = product,
                    lensType = lensType,
                    coating = coating,
                    quantity = 1
                )
            )
        }
        saveCartSnapshot(context, cartItems)
    }

    fun updateCartQuantity(cartKey: String, increase: Boolean) {
        val existingIndex = cartItems.indexOfFirst { it.key == cartKey }
        if (existingIndex < 0) return

        val current = cartItems[existingIndex]
        val newQty = if (increase) current.quantity + 1 else current.quantity - 1
        if (newQty <= 0) {
            cartItems.removeAt(existingIndex)
        } else {
            cartItems[existingIndex] = current.copy(quantity = newQty)
        }
        saveCartSnapshot(context, cartItems)
    }

    fun placeOrder(checkoutDetails: CheckoutDetails) {
        val total = cartItems.sumOf { it.lineTotal }
        if (cartItems.isEmpty()) return

        val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val order = OrderRecord(
            orderId = Random.nextInt(100000, 999999).toString(),
            createdAt = formatter.format(Date()),
            items = cartItems.toList(),
            checkoutDetails = checkoutDetails,
            totalAmount = total,
        )
        orders.add(0, order)
        cartItems.clear()
        saveCartSnapshot(context, cartItems)
    }

    LaunchedEffect(products, cartRestored) {
        if (cartRestored || products.isEmpty()) return@LaunchedEffect
        val savedEntries = loadCartSnapshot(context)
        cartItems.clear()
        savedEntries.forEach { entry ->
            val product = products.find { it.id == entry.productId } ?: return@forEach
            val lensType = runCatching { LensType.valueOf(entry.lensType) }.getOrDefault(LensType.STANDARD)
            val coating = runCatching { LensCoating.valueOf(entry.coating) }.getOrDefault(LensCoating.NONE)
            if (entry.quantity > 0) {
                cartItems.add(
                    CartItem(
                        product = product,
                        lensType = lensType,
                        coating = coating,
                        quantity = entry.quantity,
                    )
                )
            }
        }
        cartRestored = true
    }

    val cartItemCount = cartItems.sumOf { it.quantity }
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val bottomBarRoutes = setOf(
        StoreCatalogDestination.route,
        ExploreDestination.route,
        StoreCartDestination.route,
        WishlistDestination.route,
        ProfileDestination.route,
    )
    val adminBarRoutes = setOf(
        AdminDashboardDestination.route,
        AdminProfileDestination.route,
        AdminProductsDestination.route,
        AdminProductEditorDestination.route,
        AdminProductEditorDestination.routeWithArgs,
        AdminOrdersDestination.route,
        AdminReportsDestination.route,
        AdminSettingsDestination.route,
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                ShopBottomBar(
                    navController = navController,
                    currentDestination = currentBackStackEntry?.destination,
                )
            } else if (currentRoute in adminBarRoutes) {
                AdminBottomBar(
                    navController = navController,
                    currentDestination = currentBackStackEntry?.destination,
                )
            }
        }
    ) { scaffoldPadding ->
        NavHost(
            navController = navController,
            startDestination = SplashDestination.route,
            modifier = Modifier.padding(scaffoldPadding)
        ) {
        composable(route = SplashDestination.route) {
            SplashScreen(
                isLoggedIn = FirebaseAuth.getInstance().currentUser != null || sessionManager.isDevAuthenticated(),
                onNavigateToAuth = {
                    navController.navigate(AuthDestination.route) {
                        popUpTo(SplashDestination.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navigationScope.launch {
                        val destination = if (sessionManager.isDevAuthenticated()) {
                            StoreCatalogDestination.route
                        } else if (adminRepository.isCurrentUserAdmin()) {
                            AdminDashboardDestination.route
                        } else {
                            StoreCatalogDestination.route
                        }

                        navController.navigate(destination) {
                            popUpTo(SplashDestination.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(route = AuthDestination.route) {
            AuthScreen(
                onAuthSuccess = {
                    sessionManager.setDevAuthenticated(false)
                    navigateToAuthenticatedHome()
                },
                onGoogleAuthClick = { navController.navigate(GoogleAuthDestination.route) },
                onOtpAuthClick = { navController.navigate(OtpAuthDestination.route) },
                onRecaptchaConfigMissing = {
                    sessionManager.setDevAuthenticated(true)
                    navController.navigate(StoreCatalogDestination.route) {
                        popUpTo(AuthDestination.route) { inclusive = true }
                    }
                },
            )
        }

        composable(route = GoogleAuthDestination.route) {
            GoogleAuthPlaceholderScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(route = OtpAuthDestination.route) {
            OtpAuthPlaceholderScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(route = ExploreDestination.route) {
            ExploreScreen()
        }

        composable(route = WishlistDestination.route) {
            WishlistScreen()
        }

        composable(route = StoreCatalogDestination.route) {
            StoreCatalogScreen(
                products = products,
                cartItemCount = cartItemCount,
                orderCount = orders.size,
                onProductClick = {
                    navController.navigate("${StoreProductDetailsDestination.route}/$it")
                },
                onAddToCart = { addToCart(it.id) },
                onCartClick = { navController.navigate(StoreCartDestination.route) },
                onOrdersClick = { navController.navigate(StoreOrdersDestination.route) },
                onProfileClick = { navController.navigate(ProfileDestination.route) },
                onLogoutClick = {
                    FirebaseAuth.getInstance().signOut()
                    sessionManager.setDevAuthenticated(false)
                    cartItems.clear()
                    saveCartSnapshot(context, cartItems)
                    orders.clear()
                    navController.navigate(AuthDestination.route) {
                        popUpTo(StoreCatalogDestination.route) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = StoreProductDetailsDestination.routeWithArgs,
            arguments = listOf(navArgument(StoreProductDetailsDestination.productIdArg) {
                type = NavType.IntType
            })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt(StoreProductDetailsDestination.productIdArg)
            val product = products.find { it.id == productId }
            ProductDetailsScreen(
                product = product,
                onAddToCart = { selectedProduct, lensType, coating ->
                    addToCart(selectedProduct.id, lensType, coating)
                },
                onCartClick = { navController.navigate(StoreCartDestination.route) },
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(route = StoreCartDestination.route) {
            StoreCartScreen(
                cartItems = cartItems,
                onIncreaseQuantity = { updateCartQuantity(it, increase = true) },
                onDecreaseQuantity = { updateCartQuantity(it, increase = false) },
                onCheckoutClick = { navController.navigate(StoreCheckoutDestination.route) },
                onOrdersClick = { navController.navigate(StoreOrdersDestination.route) },
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(route = StoreCheckoutDestination.route) {
            StoreCheckoutScreen(
                cartItems = cartItems,
                onPlaceOrder = {
                    placeOrder(it)
                    navController.navigate(StoreOrdersDestination.route) {
                        popUpTo(StoreCartDestination.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(route = StoreOrdersDestination.route) {
            StoreOrdersScreen(
                orders = orders,
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(route = ProfileDestination.route) {
            ProfileScreen(
                onNavigateBack = { navController.navigate(StoreCatalogDestination.route) },
                onOrdersClick = { navController.navigate(StoreOrdersDestination.route) },
                onAdminClick = { navController.navigate(AdminDashboardDestination.route) },
                onLogoutClick = {
                    FirebaseAuth.getInstance().signOut()
                    sessionManager.setDevAuthenticated(false)
                    cartItems.clear()
                    saveCartSnapshot(context, cartItems)
                    orders.clear()
                    navController.navigate(AuthDestination.route) {
                        popUpTo(StoreCatalogDestination.route) { inclusive = true }
                    }
                },
            )
        }

        composable(route = AdminDashboardDestination.route) {
            AdminDashboardScreen(
                onNavigateBack = {
                    navController.navigate(AdminProfileDestination.route) {
                        popUpTo(AdminDashboardDestination.route) { inclusive = true }
                    }
                },
                onManageProducts = { navController.navigate(AdminProductsDestination.route) },
                onManageOrders = { navController.navigate(AdminOrdersDestination.route) },
            )
        }

        composable(route = AdminProfileDestination.route) {
            AdminProfileScreen(
                onNavigateBack = {
                    navController.navigate(AdminDashboardDestination.route) {
                        popUpTo(AdminProfileDestination.route) { inclusive = true }
                    }
                },
                onManageProducts = { navController.navigate(AdminProductsDestination.route) },
                onManageOrders = { navController.navigate(AdminOrdersDestination.route) },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    sessionManager.setDevAuthenticated(false)
                    cartItems.clear()
                    saveCartSnapshot(context, cartItems)
                    orders.clear()
                    navController.navigate(AuthDestination.route) {
                        popUpTo(AdminProfileDestination.route) { inclusive = true }
                    }
                },
            )
        }

        composable(route = AdminProductsDestination.route) {
            AdminProductsScreen(
                onNavigateBack = {
                    navController.navigate(AdminDashboardDestination.route) {
                        popUpTo(AdminProductsDestination.route) { inclusive = true }
                    }
                },
                onAddProduct = { navController.navigate(AdminProductEditorDestination.route) },
                onEditProduct = { productId ->
                    navController.navigate("${AdminProductEditorDestination.route}/$productId")
                },
            )
        }

        composable(route = AdminProductEditorDestination.route) {
            AdminProductEditorScreen(
                productId = null,
                onNavigateBack = {
                    navController.navigate(AdminProductsDestination.route) {
                        popUpTo(AdminProductEditorDestination.route) { inclusive = true }
                    }
                },
                onSaved = {
                    navController.navigate(AdminProductsDestination.route) {
                        popUpTo(AdminProductsDestination.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = AdminProductEditorDestination.routeWithArgs,
            arguments = listOf(navArgument(AdminProductEditorDestination.productIdArg) {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            AdminProductEditorScreen(
                productId = backStackEntry.arguments?.getString(AdminProductEditorDestination.productIdArg),
                onNavigateBack = {
                    navController.navigate(AdminProductsDestination.route) {
                        popUpTo(AdminProductEditorDestination.routeWithArgs) { inclusive = true }
                    }
                },
                onSaved = {
                    navController.navigate(AdminProductsDestination.route) {
                        popUpTo(AdminProductsDestination.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(route = AdminOrdersDestination.route) {
            AdminOrdersScreen(
                onNavigateBack = {
                    navController.navigate(AdminDashboardDestination.route) {
                        popUpTo(AdminOrdersDestination.route) { inclusive = true }
                    }
                },
            )
        }
        composable(route = AdminReportsDestination.route) {
            AdminReportsScreen(
                onNavigateBack = {
                    navController.navigate(AdminDashboardDestination.route) {
                        popUpTo(AdminReportsDestination.route) { inclusive = true }
                    }
                },
            )
        }

        composable(route = AdminSettingsDestination.route) {
            AdminSettingsScreen(
                onNavigateBack = {
                    navController.navigate(AdminDashboardDestination.route) {
                        popUpTo(AdminSettingsDestination.route) { inclusive = true }
                    }
                },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    sessionManager.setDevAuthenticated(false)
                    cartItems.clear()
                    saveCartSnapshot(context, cartItems)
                    orders.clear()
                    navController.navigate(AuthDestination.route) {
                        popUpTo(AdminSettingsDestination.route) { inclusive = true }
                    }
                },
            )
        }
        }
    }
}

private data class PersistedCartEntry(
    val productId: Int,
    val lensType: String,
    val coating: String,
    val quantity: Int,
)

private fun saveCartSnapshot(context: android.content.Context, cartItems: List<CartItem>) {
    val payload = JSONArray().apply {
        cartItems.forEach { item ->
            put(
                JSONObject().apply {
                    put("productId", item.product.id)
                    put("lensType", item.lensType.name)
                    put("coating", item.coating.name)
                    put("quantity", item.quantity)
                }
            )
        }
    }

    context.getSharedPreferences(CART_PREFS, android.content.Context.MODE_PRIVATE)
        .edit()
        .putString(CART_ITEMS_KEY, payload.toString())
        .apply()
}

private fun loadCartSnapshot(context: android.content.Context): List<PersistedCartEntry> {
    val raw = context.getSharedPreferences(CART_PREFS, android.content.Context.MODE_PRIVATE)
        .getString(CART_ITEMS_KEY, null)
        ?: return emptyList()

    return runCatching {
        val array = JSONArray(raw)
        buildList {
            for (index in 0 until array.length()) {
                val json = array.optJSONObject(index) ?: continue
                add(
                    PersistedCartEntry(
                        productId = json.optInt("productId", -1),
                        lensType = json.optString("lensType", LensType.STANDARD.name),
                        coating = json.optString("coating", LensCoating.NONE.name),
                        quantity = json.optInt("quantity", 0),
                    )
                )
            }
        }.filter { it.productId > 0 && it.quantity > 0 }
    }.getOrElse { emptyList() }
}

private const val CART_PREFS = "inventory_cart_prefs"
private const val CART_ITEMS_KEY = "cart_items_json"
