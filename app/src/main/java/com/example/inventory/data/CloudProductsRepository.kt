package com.example.inventory.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.tasks.await

class CloudProductsRepository(
    context: Context,
    private val fallbackRepository: ProductsRepository,
) : ProductsRepository {

    private val firestore: FirebaseFirestore? = createFirestoreOrNull(context)

    override fun getAllProductsStream(): Flow<List<Product>> {
        val cloudDb = firestore ?: return fallbackRepository.getAllProductsStream()

        return callbackFlow {
            val registration: ListenerRegistration = cloudDb
                .collection(PRODUCTS_COLLECTION)
                .orderBy("name")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val products = snapshot?.documents
                        ?.mapNotNull { document ->
                            document.toObject(FirebaseProduct::class.java)
                                ?.takeIf { it.active }
                                ?.toProduct()
                        }
                        .orEmpty()

                    trySend(products)
                }

            awaitClose { registration.remove() }
        }.catch {
            emitAll(fallbackRepository.getAllProductsStream())
        }
    }

    override fun getProductStream(id: Int): Flow<Product?> {
        val cloudDb = firestore ?: return fallbackRepository.getProductStream(id)

        return callbackFlow {
            val registration: ListenerRegistration = cloudDb
                .collection(PRODUCTS_COLLECTION)
                .whereEqualTo("id", id)
                .limit(1)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val product = snapshot?.documents
                        ?.firstOrNull()
                        ?.toObject(FirebaseProduct::class.java)
                        ?.toProduct()

                    trySend(product)
                }

            awaitClose { registration.remove() }
        }.catch {
            emitAll(fallbackRepository.getProductStream(id))
        }
    }

    override suspend fun seedProductsIfEmpty() {
        val cloudDb = firestore ?: return fallbackRepository.seedProductsIfEmpty()

        try {
            val hasProducts = cloudDb.collection(PRODUCTS_COLLECTION).limit(1).get().await().documents.isNotEmpty()
            if (hasProducts) return

            val batch = cloudDb.batch()
            seedProducts.forEach { product ->
                val docRef = cloudDb.collection(PRODUCTS_COLLECTION).document(product.name.lowercase().replace(" ", "-"))
                batch.set(docRef, product.toFirebaseProduct())
            }
            batch.commit().await()
        } catch (_: Exception) {
            fallbackRepository.seedProductsIfEmpty()
        }
    }

    private fun createFirestoreOrNull(context: Context): FirebaseFirestore? {
        return try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseFirestore.getInstance()
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun Product.toFirebaseProduct(): FirebaseProduct =
        FirebaseProduct(
            id = id,
            name = name,
            brand = brand,
            category = category,
            price = price,
            description = description,
            inStock = inStock,
            imageUrl = imageUrl,
            imageUrls = imageUrls,
        )

    companion object {
        private const val PRODUCTS_COLLECTION = "products"
    }
}

data class FirebaseProduct(
    val id: Int = 0,
    val name: String = "",
    val brand: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val description: String = "",
    val inStock: Int = 0,
    val imageUrl: String = "",
    val imageUrls: String = "",
    val active: Boolean = true,
) {
    fun toProduct(): Product = Product(
        id = id,
        name = name,
        brand = brand,
        category = category,
        price = price,
        description = description,
        inStock = inStock,
        imageUrl = imageUrl,
        imageUrls = imageUrls,
    )
}
