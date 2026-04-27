package com.example.inventory.ui.admin

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.example.inventory.InventoryTopAppBar
import com.example.inventory.R
import com.example.inventory.data.AdminDashboardStats
import com.example.inventory.data.AdminOrder
import com.example.inventory.data.AdminProduct
import com.example.inventory.data.AdminRepository
import com.example.inventory.ui.navigation.NavigationDestination
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors

object AdminDashboardDestination : NavigationDestination {
    override val route: String = "admin_dashboard"
    override val titleRes: Int = R.string.app_name
}

object AdminProfileDestination : NavigationDestination {
    override val route: String = "admin_profile"
    override val titleRes: Int = R.string.app_name
}

object AdminProductsDestination : NavigationDestination {
    override val route: String = "admin_products"
    override val titleRes: Int = R.string.app_name
}

object AdminProductEditorDestination : NavigationDestination {
    override val route: String = "admin_product_editor"
    override val titleRes: Int = R.string.app_name
    const val productIdArg = "productId"
    val routeWithArgs = "$route/{$productIdArg}"
}

object AdminOrdersDestination : NavigationDestination {
    override val route: String = "admin_orders"
    override val titleRes: Int = R.string.app_name
}

object AdminUsersDestination : NavigationDestination {
    override val route: String = "admin_users"
    override val titleRes: Int = R.string.app_name
}

object AdminReportsDestination : NavigationDestination {
    override val route: String = "admin_reports"
    override val titleRes: Int = R.string.app_name
}

object AdminSettingsDestination : NavigationDestination {
    override val route: String = "admin_settings"
    override val titleRes: Int = R.string.app_name
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onNavigateBack: () -> Unit,
    onManageProducts: () -> Unit,
    onManageOrders: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    var stats by remember { mutableStateOf(AdminDashboardStats()) }

    LaunchedEffect(Unit) {
        stats = repository.getDashboardStats()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "Admin Dashboard",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding: PaddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Store Insights", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Track revenue, new orders, and inventory health from one dashboard.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = true, onClick = {}, label = { Text("Live") })
                            FilterChip(selected = false, onClick = {}, label = { Text("This Week") })
                            FilterChip(selected = false, onClick = {}, label = { Text("Inventory") })
                        }
                    }
                }
            }
            item {
                Text("Performance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard("Products", stats.totalProducts.toString(), Modifier.weight(1f))
                    StatCard("Orders", stats.totalOrders.toString(), Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard("Users", stats.totalUsers.toString(), Modifier.weight(1f))
                    StatCard("Revenue", "Rs ${stats.totalRevenue.toInt()}", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onManageProducts, modifier = Modifier.weight(1f)) {
                        Text("Products")
                    }
                    Button(onClick = onManageOrders, modifier = Modifier.weight(1f)) {
                        Text("Orders")
                    }
                }
            }
            item {
                OutlinedButton(onClick = onManageProducts, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Product Manager")
                }
            }
            item {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            stats = repository.getDashboardStats()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Refresh Stats")
                }
            }
            item {
                OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Admin Profile")
                }
            }
            item { Spacer(modifier = Modifier.height(4.dp)) }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductsScreen(
    onNavigateBack: () -> Unit,
    onAddProduct: () -> Unit,
    onEditProduct: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    val products by repository.observeProducts().collectAsState(initial = emptyList())

    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "Product Management",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding: PaddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Product Library", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Add, disable, or update items in your live catalog.")
                        Button(onClick = onAddProduct, modifier = Modifier.fillMaxWidth()) {
                            Text("Add New Product")
                        }
                    }
                }
            }

            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val minCellWidth = 180.dp
                    val columns = maxOf(1, (maxWidth / minCellWidth).toInt())

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        products.chunked(columns).forEach { rowItems ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                rowItems.forEach { product ->
                                    Card(modifier = Modifier.weight(1f)) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(120.dp)
                                            ) {
                                                AsyncImage(
                                                    model = product.imageUrl.ifBlank { null },
                                                    contentDescription = product.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            }
                                            Text(product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            Text("${product.brand} • ${product.category}")
                                            Text("Price: Rs ${product.price.toInt()} | Stock: ${product.stock}")
                                            Text("Status: ${if (product.active) "Active" else "Inactive"}")

                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                OutlinedButton(onClick = { onEditProduct(product.firestoreId) }, modifier = Modifier.weight(1f)) {
                                                    Text("Edit")
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        scope.launch {
                                                            repository.updateProductActive(product.firestoreId, !product.active)
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                ) {
                                                    Text(if (product.active) "Disable" else "Enable")
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        repository.deleteProduct(product.firestoreId)
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text("Delete")
                                            }
                                        }
                                    }
                                }

                                repeat(columns - rowItems.size) {
                                    Box(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductEditorScreen(
    productId: String?,
    onNavigateBack: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    val capturedImages = remember { mutableStateListOf<Bitmap>() }
    val context = LocalContext.current
    val messageState = rememberSaveable { mutableStateOf("") }
    var message by messageState
    var hasCameraPermission by rememberSaveable {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            messageState.value = "Camera permission is required to take product photos"
        }
    }

    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var brand by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Eyeglasses") }
    var price by rememberSaveable { mutableStateOf("") }
    var discountPercent by rememberSaveable { mutableStateOf("0") }
    var stock by rememberSaveable { mutableStateOf("") }
    var existingImageUrls by rememberSaveable { mutableStateOf("") }
    var active by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(productId) {
        if (!productId.isNullOrBlank()) {
            val product = repository.getProductById(productId) ?: return@LaunchedEffect
            name = product.name
            description = product.description
            brand = product.brand
            category = product.category
            price = product.price.toString()
            discountPercent = product.discountPercent.toString()
            stock = product.stock.toString()
            existingImageUrls = listOf(product.imageUrl, product.imageUrls)
                .filter { it.isNotBlank() }
                .joinToString(", ")
            active = product.active
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = if (productId.isNullOrBlank()) "Add Product" else "Edit Product",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding: PaddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand") }, modifier = Modifier.fillMaxWidth()) }

            item {
                Text("Category", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Eyeglasses", "Sunglasses", "Contact Lenses", "Accessories").forEach { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = { category = option },
                            label = { Text(option) },
                        )
                    }
                }
            }

            item { OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(value = discountPercent, onValueChange = { discountPercent = it }, label = { Text("Discount %") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, modifier = Modifier.fillMaxWidth()) }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Product Images", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Take photos inside the app and attach them to this product.")
                        if (!hasCameraPermission) {
                            Button(onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Allow Camera Access")
                            }
                        } else {
                            InAppCameraCapture(
                                onPhotoCaptured = { bitmap -> capturedImages.add(bitmap) },
                                onPermissionLost = {
                                    hasCameraPermission = false
                                    message = "Camera permission is required to continue"
                                },
                            )
                        }
                        OutlinedButton(
                            onClick = { capturedImages.clear() },
                            enabled = capturedImages.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Clear New Photos")
                        }
                        val combinedGallery = buildList {
                            addAll(existingImageUrls.split(",", "\n", "|").map { it.trim() }.filter { it.isNotBlank() })
                            addAll(capturedImages.mapIndexed { index, _ -> "captured-$index" })
                        }
                        if (combinedGallery.isEmpty()) {
                            Text("No images added yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(combinedGallery) { item ->
                                    Card(modifier = Modifier.size(width = 160.dp, height = 120.dp)) {
                                        when {
                                            item.startsWith("captured-") -> {
                                                val index = item.removePrefix("captured-").toIntOrNull() ?: 0
                                                val bitmap = capturedImages.getOrNull(index)
                                                if (bitmap != null) {
                                                    Image(
                                                        bitmap = bitmap.asImageBitmap(),
                                                        contentDescription = name.ifBlank { "Captured product image" },
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize(),
                                                    )
                                                }
                                            }
                                            else -> {
                                                AsyncImage(
                                                    model = item,
                                                    contentDescription = name.ifBlank { "Saved product image" },
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                FilterChip(selected = active, onClick = { active = !active }, label = { Text(if (active) "Active" else "Inactive") })
            }

            if (message.isNotBlank()) {
                item {
                    Text(message, color = MaterialTheme.colorScheme.error)
                }
            }

            item {
                Button(
                    onClick = {
                        val cleanedName = name.trim()
                        val cleanedBrand = brand.trim()
                        val cleanedDescription = description.trim()
                        val parsedPrice = price.toCleanDoubleOrNull()
                        val parsedDiscount = discountPercent.trim().toIntOrNull()
                        val parsedStock = stock.trim().toIntOrNull()

                        val invalidFields = buildList {
                            if (cleanedName.isBlank()) add("product name")
                            if (cleanedBrand.isBlank()) add("brand")
                            if (cleanedDescription.isBlank()) add("description")
                            if (parsedPrice == null) add("price")
                            if (parsedDiscount == null) add("discount %")
                            if (parsedStock == null) add("stock")
                        }

                        if (invalidFields.isNotEmpty()) {
                            message = "Please enter valid ${invalidFields.joinToString(", ")}."
                            return@Button
                        }

                        val requiredPrice = parsedPrice ?: return@Button
                        val requiredDiscount = parsedDiscount ?: return@Button
                        val requiredStock = parsedStock ?: return@Button

                        scope.launch {
                            try {
                                val productDocumentId = if (productId.isNullOrBlank()) {
                                    repository.newProductDocumentId()
                                } else {
                                    productId
                                }

                                val uploadedUrls = try {
                                    repository.uploadProductImages(productDocumentId, capturedImages)
                                } catch (exception: Exception) {
                                    val baseMessage = exception.message.orEmpty()
                                    messageState.value = if (baseMessage.contains("Supabase upload failed", ignoreCase = true)) {
                                        "Image upload failed on Supabase. Product will be saved without new photos."
                                    } else {
                                        "Image upload failed. Product will be saved without new photos."
                                    }
                                    emptyList()
                                }
                                val existingUrls = existingImageUrls
                                    .split(",", "\n", "|")
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }
                                val finalUrls = (existingUrls + uploadedUrls).distinct()

                                val payload = AdminProduct(
                                    firestoreId = productDocumentId,
                                    name = cleanedName,
                                    description = cleanedDescription,
                                    brand = cleanedBrand,
                                    category = category,
                                    price = requiredPrice,
                                    discountPercent = requiredDiscount,
                                    stock = requiredStock,
                                    imageUrl = finalUrls.firstOrNull().orEmpty(),
                                    imageUrls = finalUrls.joinToString(", "),
                                    active = active,
                                )
                                repository.upsertProduct(payload)
                                if (messageState.value.isBlank()) {
                                    messageState.value = "Product saved successfully"
                                }
                                onSaved()
                            } catch (exception: Exception) {
                                messageState.value = exception.toFriendlyAdminSaveMessage()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save Product")
                }
            }
        }
    }
}

@Composable
private fun InAppCameraCapture(
    onPhotoCaptured: (Bitmap) -> Unit,
    onPermissionLost: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            onPermissionLost()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        update = { view ->
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(view.surfaceProvider)
            }

            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener(
                {
                    val cameraProvider = cameraProviderFuture.get()
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageCapture,
                        )
                    } catch (_: Exception) {
                        onPermissionLost()
                    }
                },
                ContextCompat.getMainExecutor(context),
            )
        }
    )

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
            onClick = {
                val outputFile = File(context.cacheDir, "product_${System.currentTimeMillis()}.jpg")
                val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
                imageCapture.takePicture(
                    outputOptions,
                    cameraExecutor,
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            val bitmap = BitmapFactory.decodeFile(outputFile.absolutePath)
                            if (bitmap != null) {
                                onPhotoCaptured(bitmap)
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            onPermissionLost()
                        }
                    }
                )
            },
            modifier = Modifier.weight(1f),
        ) {
            Text("Capture")
        }
        OutlinedButton(onClick = onPermissionLost, modifier = Modifier.weight(1f)) {
            Text("Reset")
        }
    }
}

private fun String.toCleanDoubleOrNull(): Double? {
    val cleaned = trim()
        .replace("Rs", "", ignoreCase = true)
        .replace("₹", "")
        .replace(",", "")
        .trim()
    return cleaned.toDoubleOrNull()
}

private fun Exception.toFriendlyAdminSaveMessage(): String {
    val raw = message.orEmpty()
    return when {
        raw.contains("storage", ignoreCase = true) ||
            raw.contains("supabase upload failed", ignoreCase = true) ||
            raw.contains("bucket", ignoreCase = true) -> {
            "Supabase Storage is not configured correctly. Product data can be saved, but image upload requires a public bucket and upload access."
        }
        raw.contains("permission", ignoreCase = true) ||
            raw.contains("insufficient permissions", ignoreCase = true) ||
            raw.contains("firestore", ignoreCase = true) -> {
            "Firestore permission denied. Update your Firestore rules to allow admin users to create and update products."
        }
        else -> {
            raw.ifBlank { "Unable to save product" }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrdersScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    val orders by repository.observeOrders().collectAsState(initial = emptyList())

    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "Order Management",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding: PaddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Order Queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Update fulfillment states with one tap.")
                    }
                }
            }
            if (orders.isEmpty()) {
                item {
                    Card {
                        Text(
                            text = "No admin orders available yet.",
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }

            items(orders, key = { it.firestoreId }) { order ->
                AdminOrderCard(order = order, onStatusChange = { nextStatus ->
                    scope.launch {
                        repository.updateOrderStatus(order.firestoreId, nextStatus)
                    }
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    val users by repository.observeUsers().collectAsState(initial = emptyList())

    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "User Management",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding: PaddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Users", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Promote or demote accounts by changing their Firestore role.")
                    }
                }
            }

            items(users, key = { it.firestoreId }) { user ->
                Card {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(user.name.ifBlank { "Unnamed User" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(user.email.ifBlank { "No email" })
                        Text("Role: ${user.role}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        repository.updateUserRole(user.firestoreId, "user")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Set User")
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        repository.updateUserRole(user.firestoreId, "admin")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Set Admin")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    var stats by remember { mutableStateOf(AdminDashboardStats()) }

    LaunchedEffect(Unit) {
        stats = repository.getDashboardStats()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "Reports",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding: PaddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Sales Snapshot", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("Quick business metrics for daily review.", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard("Revenue", "Rs ${stats.totalRevenue.toInt()}", Modifier.weight(1f))
                    StatCard("Orders", stats.totalOrders.toString(), Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard("Products", stats.totalProducts.toString(), Modifier.weight(1f))
                    StatCard("Users", stats.totalUsers.toString(), Modifier.weight(1f))
                }
            }
            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enterprise Reports Typically Include", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Revenue trends, order funnel, best sellers, inventory alerts, customer growth, refund tracking, and marketing performance.")
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            stats = repository.getDashboardStats()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Refresh Reports")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSettingsScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var businessName by rememberSaveable { mutableStateOf("StarI Optics") }
    var supportEmail by rememberSaveable { mutableStateOf("support@stari.com") }
    var lowStockAlert by rememberSaveable { mutableStateOf(true) }
    var orderNotifications by rememberSaveable { mutableStateOf(true) }

    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "Settings",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Admin Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Configure store identity, alerting, and support behavior.")
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("Business Name") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                OutlinedTextField(
                    value = supportEmail,
                    onValueChange = { supportEmail = it },
                    label = { Text("Support Email") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Operational toggles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Low-stock alerts: ${if (lowStockAlert) "Enabled" else "Disabled"}")
                        Text("Order notifications: ${if (orderNotifications) "Enabled" else "Disabled"}")
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { lowStockAlert = !lowStockAlert }, modifier = Modifier.weight(1f)) {
                        Text("Toggle Stock Alert")
                    }
                    OutlinedButton(onClick = { orderNotifications = !orderNotifications }, modifier = Modifier.weight(1f)) {
                        Text("Toggle Orders")
                    }
                }
            }

            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enterprise Settings usually include", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Profile branding, support contacts, tax/shipping rules, permissions, notification preferences, integrations, and security controls.")
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onNavigateBack, modifier = Modifier.weight(1f)) {
                        Text("Back")
                    }
                    Button(onClick = onLogout, modifier = Modifier.weight(1f)) {
                        Text("Logout")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(order: AdminOrder, onStatusChange: (String) -> Unit) {
    val statusOptions = listOf("Confirmed", "Packed", "Shipped", "Delivered")

    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Order #${order.orderId}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("User: ${order.userId.ifBlank { "unknown" }}")
            Text("Total: Rs ${order.total.toInt()}")
            Text("Current status: ${order.status}")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                statusOptions.forEach { option ->
                    FilterChip(
                        selected = order.status.equals(option, ignoreCase = true),
                        onClick = { onStatusChange(option) },
                        label = { Text(option) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProfileScreen(
    onNavigateBack: () -> Unit,
    onManageProducts: () -> Unit,
    onManageOrders: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val authUser = FirebaseAuth.getInstance().currentUser
    val userEmail = authUser?.email ?: "admin@stari.com"
    val userName = authUser?.displayName ?: "Store Administrator"
    val userId = authUser?.uid ?: "Unknown"

    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "Admin Profile",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Enterprise Admin", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("Your dedicated control panel for business operations.", color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(selected = true, onClick = {}, label = { Text("Admin") })
                            FilterChip(selected = false, onClick = {}, label = { Text("Verified") })
                        }
                    }
                }
            }

            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Account Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Name: $userName")
                        Text("Email: $userEmail")
                        Text("UID: $userId")
                        Text("Role: Admin")
                    }
                }
            }

            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enterprise Modules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Common admin panels usually include dashboard, catalog management, orders, users, reports, settings, support, and audit logs.")
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onManageProducts, modifier = Modifier.weight(1f)) {
                        Text("Products")
                    }
                    Button(onClick = onManageOrders, modifier = Modifier.weight(1f)) {
                        Text("Orders")
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onNavigateBack, modifier = Modifier.weight(1f)) {
                        Text("Back to Dashboard")
                    }
                    OutlinedButton(onClick = onLogout, modifier = Modifier.weight(1f)) {
                        Text("Logout")
                    }
                }
            }
        }
    }
}
