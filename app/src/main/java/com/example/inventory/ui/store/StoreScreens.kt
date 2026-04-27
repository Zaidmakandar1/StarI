package com.example.inventory.ui.store

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.inventory.R
import com.example.inventory.data.Product
import com.example.inventory.data.galleryUrls
import com.example.inventory.ui.navigation.NavigationDestination

object StoreCatalogDestination : NavigationDestination {
    override val route = "store_catalog"
    override val titleRes: Int = R.string.app_name
}

object StoreProductDetailsDestination : NavigationDestination {
    override val route = "store_product"
    override val titleRes: Int = R.string.app_name
    const val productIdArg = "productId"
    val routeWithArgs = "$route/{$productIdArg}"
}

object StoreCartDestination : NavigationDestination {
    override val route = "store_cart"
    override val titleRes: Int = R.string.app_name
}

object StoreCheckoutDestination : NavigationDestination {
    override val route = "store_checkout"
    override val titleRes: Int = R.string.app_name
}

object StoreOrdersDestination : NavigationDestination {
    override val route = "store_orders"
    override val titleRes: Int = R.string.app_name
}

private data class QuickCard(val title: String, val badge: String, val color: Color)
private data class CategoryTile(val id: String, val title: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreCatalogScreen(
    products: List<Product>,
    cartItemCount: Int,
    orderCount: Int,
    onProductClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        products.filter { product ->
            val inCategory = selectedCategory == "All" || product.category.equals(selectedCategory, ignoreCase = true)
            val query = searchQuery.trim()
            val inSearch = query.isEmpty() ||
                product.name.contains(query, ignoreCase = true) ||
                product.brand.contains(query, ignoreCase = true) ||
                product.category.contains(query, ignoreCase = true)
            inCategory && inSearch
        }
    }

    val quickCards = listOf(
        QuickCard("Summer Sale", "UP TO 50% OFF", Color(0xFF3159D8)),
        QuickCard("Blue Cut", "BEST SELLER", Color(0xFF2C7BE5)),
        QuickCard("New Frames", "JUST IN", Color(0xFF2E3A59)),
        QuickCard("Try On", "AR READY", Color(0xFF1D8260)),
    )

    val categories = listOf(
        CategoryTile("Eyeglasses", "Eyeglasses"),
        CategoryTile("Sunglasses", "Sunglasses"),
        CategoryTile("Contact Lenses", "Lenses"),
        CategoryTile("Accessories", "Accessories"),
    )

    Scaffold(modifier = modifier) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                "Z",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Column {
                            Text("Deliver to", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = "Location", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                Text("Bangalore, 560001", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search", modifier = Modifier.padding(10.dp).size(16.dp))
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", modifier = Modifier.padding(10.dp).size(16.dp))
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search frames, brands, styles...") },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(quickCards) { card ->
                        Card(
                            modifier = Modifier
                                .size(width = 190.dp, height = 110.dp),
                            colors = CardDefaults.cardColors(containerColor = card.color.copy(alpha = 0.2f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(card.badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(card.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text("Categories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
                    items(categories) { category ->
                        val selected = selectedCategory == category.id
                        Card(
                            onClick = { selectedCategory = if (selected) "All" else category.id },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(16.dp),
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = categoryIcon(category.id),
                                            contentDescription = category.title,
                                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Text(category.title, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (selectedCategory == "All") "Featured Products" else selectedCategory,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (selectedCategory == "All") "See all" else "Clear",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            item {
                if (filteredProducts.isEmpty()) {
                    EmptyStateCard(
                        title = "No products found",
                        subtitle = "Try another category or search term",
                    )
                } else {
                    ProductGrid(
                        products = filteredProducts,
                        onProductClick = onProductClick,
                        onAddToCart = onAddToCart,
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onCartClick, modifier = Modifier.weight(1f)) { Text("Cart ($cartItemCount)") }
                    FilledTonalButton(onClick = onOrdersClick, modifier = Modifier.weight(1f)) { Text("Orders ($orderCount)") }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(onClick = onProfileClick, modifier = Modifier.weight(1f)) { Text("Profile") }
                    OutlinedButton(onClick = onLogoutClick, modifier = Modifier.weight(1f)) { Text("Logout") }
                }
            }
        }
    }
}

private fun categoryIcon(categoryId: String) = when (categoryId) {
    "Eyeglasses" -> Icons.Outlined.Search
    "Sunglasses" -> Icons.Outlined.Notifications
    "Contact Lenses" -> Icons.Outlined.LocationOn
    else -> Icons.Outlined.KeyboardArrowDown
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    onProductClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val minCellWidth = 175.dp
        val columns = maxOf(1, (maxWidth / minCellWidth).toInt())

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            products.chunked(columns).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEach { product ->
                        ProductTile(
                            product = product,
                            onViewDetails = { onProductClick(product.id) },
                            onAddToCart = { onAddToCart(product) },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    repeat(columns - rowItems.size) {
                        SpacerCard(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductTile(
    product: Product,
    onViewDetails: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier, elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            ) {
                AsyncImage(
                    model = product.galleryUrls().firstOrNull(),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
                ) {
                    Text("-18%", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(product.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(formatCurrency(product.price), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(if (product.galleryUrls().isEmpty()) "No preview" else "4.8 ★ | Trending", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onViewDetails, modifier = Modifier.fillMaxWidth()) { Text("Details") }
            Button(onClick = onAddToCart, modifier = Modifier.fillMaxWidth()) { Text("Add") }
        }
    }
}

@Composable
private fun SpacerCard(modifier: Modifier = Modifier) {
    Box(modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    product: Product?,
    onAddToCart: (Product, LensType, LensCoating) -> Unit,
    onCartClick: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedLensType by rememberSaveable { mutableStateOf(LensType.STANDARD.name) }
    var selectedCoating by rememberSaveable { mutableStateOf(LensCoating.NONE.name) }
    var selectedTab by rememberSaveable { mutableStateOf("Description") }

    val tabs = listOf("Description", "Reviews", "Specs")

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (product != null) {
                val lensType = LensType.valueOf(selectedLensType)
                val coating = LensCoating.valueOf(selectedCoating)
                Surface(tonalElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(onClick = { onAddToCart(product, lensType, coating) }, modifier = Modifier.weight(1f)) {
                            Text("Add to Cart")
                        }
                        FilledTonalButton(onClick = onCartClick, modifier = Modifier.weight(1f)) {
                            Text("Buy Now")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (product == null) {
            EmptyStateCard(
                title = "Product unavailable",
                subtitle = "Try browsing another product",
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp)
            )
            return@Scaffold
        }

        val lensType = LensType.valueOf(selectedLensType)
        val coating = LensCoating.valueOf(selectedCoating)
        val finalPrice = product.price + lensType.extraPrice + coating.extraPrice
        val gallery = product.galleryUrls().ifEmpty { listOf("") }
        val pagerState = rememberPagerState(pageCount = { gallery.size })

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surface)
                                    ),
                                    MaterialTheme.shapes.large,
                                )
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize(),
                            ) { page ->
                                AsyncImage(
                                    model = gallery[page],
                                    contentDescription = "${product.name} image ${page + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            OutlinedButton(onClick = onNavigateBack, modifier = Modifier.padding(10.dp)) { Text("Back") }
                            Text(
                                text = product.category,
                                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }

                        if (gallery.size > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                repeat(gallery.size) { index ->
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 4.dp)
                                            .size(if (pagerState.currentPage == index) 10.dp else 8.dp)
                                            .background(
                                                color = if (pagerState.currentPage == index) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.outlineVariant
                                                },
                                                shape = CircleShape,
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(product.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            item {
                Text("${formatCurrency(finalPrice)} • 4.8 (120 ratings)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tabs.forEach { tab ->
                        FilterChip(selected = selectedTab == tab, onClick = { selectedTab = tab }, label = { Text(tab) })
                    }
                }
            }

            item {
                Card {
                    Text(
                        text = when (selectedTab) {
                            "Reviews" -> "Loved by users for comfort and premium finish."
                            "Specs" -> "Brand: ${product.brand}\nCategory: ${product.category}\nStock: ${product.inStock}"
                            else -> product.description
                        },
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            item {
                Text("Lens type", style = MaterialTheme.typography.titleMedium)
            }
            items(LensType.entries) { option ->
                SelectionCard(
                    label = option.label,
                    amount = option.extraPrice,
                    selected = selectedLensType == option.name,
                    onSelect = { selectedLensType = option.name },
                )
            }

            item {
                Text("Frame coating", style = MaterialTheme.typography.titleMedium)
            }
            items(LensCoating.entries) { option ->
                SelectionCard(
                    label = option.label,
                    amount = option.extraPrice,
                    selected = selectedCoating == option.name,
                    onSelect = { selectedCoating = option.name },
                )
            }
        }
    }
}

@Composable
private fun SelectionCard(
    label: String,
    amount: Double,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Card(onClick = onSelect) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selected, onClick = onSelect)
                Text(label)
            }
            Text("+ ${formatCurrency(amount)}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreCartScreen(
    cartItems: List<CartItem>,
    onIncreaseQuantity: (String) -> Unit,
    onDecreaseQuantity: (String) -> Unit,
    onCheckoutClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val subtotal = cartItems.sumOf { it.lineTotal }
    val discount = subtotal * 0.1
    val delivery = if (subtotal > 3000) 0.0 else 99.0
    val total = subtotal - discount + delivery

    Scaffold(modifier = modifier) { innerPadding ->
        if (cartItems.isEmpty()) {
            EmptyStateCard(
                title = "Cart is empty",
                subtitle = "Add products to continue",
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("My Cart", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${cartItems.size} items", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = onNavigateBack, shape = RoundedCornerShape(12.dp)) { Text("Back") }
            }

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cartItems, key = { it.key }) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = item.product.imageUrl,
                                contentDescription = item.product.name,
                                modifier = Modifier
                                    .size(70.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.product.name, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(item.product.brand, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatCurrency(item.unitPrice), color = MaterialTheme.colorScheme.primary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = { onDecreaseQuantity(item.key) }, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(34.dp), contentPadding = PaddingValues(0.dp)) {
                                    Text("-")
                                }
                                Text(item.quantity.toString(), style = MaterialTheme.typography.titleSmall)
                                OutlinedButton(onClick = { onIncreaseQuantity(item.key) }, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(34.dp), contentPadding = PaddingValues(0.dp)) {
                                    Text("+")
                                }
                            }
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PriceLine("Subtotal", subtotal)
                    PriceLine("Discount", -discount)
                    PriceLine("Delivery", delivery)
                    HorizontalDivider()
                    PriceLine("Total", total, emphasized = true)
                }
            }

            Button(onClick = onCheckoutClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("Proceed to Checkout") }
            OutlinedButton(onClick = onOrdersClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("View Orders") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreCheckoutScreen(
    cartItems: List<CartItem>,
    onPlaceOrder: (CheckoutDetails) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var postalCode by rememberSaveable { mutableStateOf("") }
    var paymentMethod by rememberSaveable { mutableStateOf("UPI") }

    val total = cartItems.sumOf { it.lineTotal }
    val isValid = fullName.isNotBlank() && phone.isNotBlank() && address.isNotBlank() && city.isNotBlank()

    Scaffold(modifier = modifier) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Checkout", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("Address, payment and review", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = onNavigateBack, shape = RoundedCornerShape(12.dp)) { Text("Back") }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Address", "Payment", "Review").forEachIndexed { index, title ->
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (index == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            ),
                        ) {
                            Text(
                                text = "${index + 1}. $title",
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            item { CheckoutStepCard(title = "1. Address") {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = postalCode, onValueChange = { postalCode = it }, label = { Text("Postal") }, modifier = Modifier.weight(1f))
                }
            } }
            item { CheckoutStepCard(title = "2. Payment") {
                listOf("UPI", "Card", "COD").forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = paymentMethod == option, onClick = { paymentMethod = option })
                        Text(option)
                    }
                }
            } }
            item { CheckoutStepCard(title = "3. Review") {
                PriceLine("Items total", total)
                PriceLine("Delivery", if (total > 3000) 0.0 else 99.0)
            } }
            item {
                Button(
                    onClick = {
                        onPlaceOrder(
                            CheckoutDetails(fullName, phone, address, city, postalCode, paymentMethod)
                        )
                    },
                    enabled = isValid && cartItems.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Place Order") }
            }
        }
    }
}

@Composable
private fun CheckoutStepCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreOrdersScreen(
    orders: List<OrderRecord>,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        if (orders.isEmpty()) {
            EmptyStateCard(
                title = "No orders yet",
                subtitle = "Your orders timeline will appear here",
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text("My Orders", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${orders.size} orders", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { OutlinedButton(onClick = onNavigateBack, shape = RoundedCornerShape(12.dp)) { Text("Back") } }
            items(orders, key = { it.orderId }) { order ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Order #${order.orderId}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            OrderStatusPill(order.status)
                        }
                        Text("Recipient: ${order.checkoutDetails.fullName}")
                        OrderTimeline(order.status)
                        Text("Total: ${formatCurrency(order.totalAmount)}", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderStatusPill(status: String) {
    val color = when (status.lowercase()) {
        "delivered" -> Color(0xFF1D8260)
        "shipped" -> Color(0xFF2C7BE5)
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(color = color.copy(alpha = 0.18f), shape = RoundedCornerShape(999.dp)) {
        Text(
            text = status,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun OrderTimeline(status: String) {
    val states = listOf("Placed", "Packed", "Shipped", "Delivered")
    val index = states.indexOfFirst { it.equals(status, ignoreCase = true) }.let { if (it < 0) 0 else it }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        states.forEachIndexed { i, item ->
            val active = i <= index
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            CircleShape,
                        )
                )
                Text(item, color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PriceLine(label: String, amount: Double, emphasized: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
        )
        Text(
            text = formatCurrency(amount),
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun EmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                )
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun formatCurrency(amount: Double): String = "Rs ${amount.toInt()}"
