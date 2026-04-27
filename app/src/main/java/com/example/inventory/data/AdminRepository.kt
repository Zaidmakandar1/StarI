package com.example.inventory.data

import android.graphics.Bitmap
import com.example.inventory.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class AdminDashboardStats(
    val totalProducts: Int = 0,
    val totalOrders: Int = 0,
    val totalUsers: Int = 0,
    val totalRevenue: Double = 0.0,
)

data class AdminProduct(
    val firestoreId: String = "",
    val id: Int = 0,
    val name: String = "",
    val description: String = "",
    val brand: String = "",
    val category: String = "Eyeglasses",
    val price: Double = 0.0,
    val discountPercent: Int = 0,
    val stock: Int = 0,
    val imageUrl: String = "",
    val imageUrls: String = "",
    val active: Boolean = true,
)

data class AdminOrder(
    val firestoreId: String = "",
    val orderId: String = "",
    val userId: String = "",
    val status: String = "Placed",
    val total: Double = 0.0,
    val createdAt: String = "",
)

data class AdminUser(
    val firestoreId: String = "",
    val email: String = "",
    val name: String = "",
    val role: String = "user",
)

class AdminRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
    suspend fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return try {
            val uidDoc = firestore.collection(USERS_COLLECTION).document(user.uid).get().await()
            if (uidDoc.exists() && uidDoc.hasAdminRole()) {
                return true
            }

            val email = user.email?.trim().orEmpty()
            if (email.isBlank()) return false

            val emailDoc = firestore.collection(USERS_COLLECTION)
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .await()
                .documents
                .firstOrNull()

            emailDoc?.hasAdminRole() == true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun getDashboardStats(): AdminDashboardStats {
        return try {
            val products = firestore.collection(PRODUCTS_COLLECTION).get().await()
            val orders = firestore.collection(ORDERS_COLLECTION).get().await()
            val users = firestore.collection(USERS_COLLECTION).get().await()
            val revenue = orders.documents.sumOf {
                it.getNumberAsDouble("total") ?: it.getNumberAsDouble("totalAmount") ?: 0.0
            }

            AdminDashboardStats(
                totalProducts = products.size(),
                totalOrders = orders.size(),
                totalUsers = users.size(),
                totalRevenue = revenue,
            )
        } catch (_: Exception) {
            AdminDashboardStats()
        }
    }

    fun observeProducts(): Flow<List<AdminProduct>> = callbackFlow {
        val registration: ListenerRegistration = firestore
            .collection(PRODUCTS_COLLECTION)
            .orderBy("name")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val products = snapshot?.documents
                    ?.map { doc ->
                        AdminProduct(
                            firestoreId = doc.id,
                            id = doc.getNumberAsInt("id") ?: 0,
                            name = doc.getString("name").orEmpty(),
                            description = doc.getString("description").orEmpty(),
                            brand = doc.getString("brand").orEmpty(),
                            category = doc.getString("category") ?: "Eyeglasses",
                            price = doc.getNumberAsDouble("price") ?: 0.0,
                            discountPercent = doc.getNumberAsInt("discountPercent") ?: 0,
                            stock = doc.getNumberAsInt("inStock") ?: doc.getNumberAsInt("stock") ?: 0,
                            imageUrl = doc.getString("imageUrl").orEmpty(),
                            imageUrls = doc.getImageUrlsString(),
                            active = doc.getBoolean("active") ?: true,
                        )
                    }
                    .orEmpty()

                trySend(products)
            }

        awaitClose { registration.remove() }
    }

    suspend fun getProductById(firestoreId: String): AdminProduct? {
        return try {
            val doc = firestore.collection(PRODUCTS_COLLECTION).document(firestoreId).get().await()
            if (!doc.exists()) return null

            AdminProduct(
                firestoreId = doc.id,
                id = doc.getNumberAsInt("id") ?: 0,
                name = doc.getString("name").orEmpty(),
                description = doc.getString("description").orEmpty(),
                brand = doc.getString("brand").orEmpty(),
                category = doc.getString("category") ?: "Eyeglasses",
                price = doc.getNumberAsDouble("price") ?: 0.0,
                discountPercent = doc.getNumberAsInt("discountPercent") ?: 0,
                stock = doc.getNumberAsInt("inStock") ?: doc.getNumberAsInt("stock") ?: 0,
                imageUrl = doc.getString("imageUrl").orEmpty(),
                imageUrls = doc.getImageUrlsString(),
                active = doc.getBoolean("active") ?: true,
            )
        } catch (_: Exception) {
            null
        }
    }

    fun newProductDocumentId(): String = firestore.collection(PRODUCTS_COLLECTION).document().id

    suspend fun uploadProductImages(productId: String, images: List<Bitmap>): List<String> {
        if (images.isEmpty()) return emptyList()

        return images.mapIndexed { index, bitmap ->
            val objectName = "$productId/${System.currentTimeMillis()}_$index.jpg"
            val uploadUrl = "${BuildConfig.SUPABASE_URL}/storage/v1/object/${BuildConfig.SUPABASE_BUCKET}/$objectName"

            withContext(Dispatchers.IO) {
                val connection = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
                    setRequestProperty("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    setRequestProperty("Content-Type", "image/jpeg")
                    setRequestProperty("x-upsert", "true")
                }

                connection.outputStream.use { outputStream ->
                    outputStream.write(bitmap.toJpegBytes())
                }

                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    throw IllegalStateException("Supabase upload failed ($responseCode): ${errorBody.ifBlank { connection.responseMessage }}")
                }
            }

            "${BuildConfig.SUPABASE_URL}/storage/v1/object/public/${BuildConfig.SUPABASE_BUCKET}/$objectName"
        }
    }

    suspend fun upsertProduct(product: AdminProduct) {
        val docRef = if (product.firestoreId.isBlank()) {
            firestore.collection(PRODUCTS_COLLECTION).document()
        } else {
            firestore.collection(PRODUCTS_COLLECTION).document(product.firestoreId)
        }

        val generatedId = if (product.id > 0) product.id else (System.currentTimeMillis() % Int.MAX_VALUE).toInt()

        val payload = mapOf(
            "id" to generatedId,
            "name" to product.name,
            "description" to product.description,
            "brand" to product.brand,
            "category" to product.category,
            "price" to product.price,
            "discountPercent" to product.discountPercent,
            "inStock" to product.stock,
            "stock" to product.stock,
            "imageUrl" to product.imageUrl,
            "imageUrls" to product.imageUrls,
            "active" to product.active,
        )

        docRef.set(payload).await()
        return
    }

    suspend fun deleteProduct(firestoreId: String) {
        firestore.collection(PRODUCTS_COLLECTION).document(firestoreId).delete().await()
    }

    suspend fun updateProductActive(firestoreId: String, active: Boolean) {
        firestore.collection(PRODUCTS_COLLECTION).document(firestoreId)
            .update("active", active)
            .await()
    }

    fun observeOrders(): Flow<List<AdminOrder>> = callbackFlow {
        val registration: ListenerRegistration = firestore
            .collection(ORDERS_COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val orders = snapshot?.documents
                    ?.map { doc ->
                        AdminOrder(
                            firestoreId = doc.id,
                            orderId = doc.getString("orderId") ?: doc.id,
                            userId = doc.getString("userId").orEmpty(),
                            status = doc.getString("status") ?: "Placed",
                            total = doc.getNumberAsDouble("total") ?: doc.getNumberAsDouble("totalAmount") ?: 0.0,
                            createdAt = doc.getString("createdAt").orEmpty(),
                        )
                    }
                    .orEmpty()

                trySend(orders)
            }

        awaitClose { registration.remove() }
    }

    suspend fun updateOrderStatus(orderFirestoreId: String, status: String) {
        firestore.collection(ORDERS_COLLECTION).document(orderFirestoreId)
            .update("status", status)
            .await()
    }

    fun observeUsers(): Flow<List<AdminUser>> = callbackFlow {
        val registration: ListenerRegistration = firestore
            .collection(USERS_COLLECTION)
            .orderBy("email")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val users = snapshot?.documents
                    ?.map { doc ->
                        AdminUser(
                            firestoreId = doc.id,
                            email = doc.getString("email").orEmpty(),
                            name = doc.getString("name").orEmpty(),
                            role = doc.getString("role") ?: "user",
                        )
                    }
                    .orEmpty()

                trySend(users)
            }

        awaitClose { registration.remove() }
    }

    suspend fun updateUserRole(userFirestoreId: String, role: String) {
        firestore.collection(USERS_COLLECTION).document(userFirestoreId)
            .update("role", role)
            .await()
    }

    companion object {
        private const val USERS_COLLECTION = "users"
        private const val PRODUCTS_COLLECTION = "products"
        private const val ORDERS_COLLECTION = "orders"
    }
}

private fun DocumentSnapshot.getNumberAsInt(field: String): Int? {
    val value = get(field) ?: return null
    return when (value) {
        is Number -> value.toInt()
        is String -> value.toDoubleOrNull()?.toInt()
        else -> null
    }
}

private fun DocumentSnapshot.getNumberAsDouble(field: String): Double? {
    val value = get(field) ?: return null
    return when (value) {
        is Number -> value.toDouble()
        is String -> value.toDoubleOrNull()
        else -> null
    }
}

private fun DocumentSnapshot.getImageUrlsString(): String {
    val rawValue = get("imageUrls") ?: return ""
    return when (rawValue) {
        is String -> rawValue
        is Collection<*> -> rawValue.joinToString(",") { it?.toString().orEmpty() }
        else -> rawValue.toString()
    }
}

private fun DocumentSnapshot.hasAdminRole(): Boolean {
    val role = getString("role")?.trim().orEmpty()
    if (role.equals("admin", ignoreCase = true)) return true

    val roleAlt = getString("userRole")?.trim().orEmpty()
    if (roleAlt.equals("admin", ignoreCase = true)) return true

    return getBoolean("isAdmin") == true
}

private fun Bitmap.toJpegBytes(): ByteArray {
    val outputStream = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
    return outputStream.toByteArray()
}
