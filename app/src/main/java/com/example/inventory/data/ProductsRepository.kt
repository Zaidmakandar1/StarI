package com.example.inventory.data

import kotlinx.coroutines.flow.Flow

interface ProductsRepository {
    fun getAllProductsStream(): Flow<List<Product>>

    fun getProductStream(id: Int): Flow<Product?>

    suspend fun seedProductsIfEmpty()
}

class OfflineProductsRepository(private val productDao: ProductDao) : ProductsRepository {
    override fun getAllProductsStream(): Flow<List<Product>> = productDao.getAllProducts()

    override fun getProductStream(id: Int): Flow<Product?> = productDao.getProduct(id)

    override suspend fun seedProductsIfEmpty() {
        if (productDao.getProductCount() == 0) {
            productDao.insertAll(seedProducts)
        }
    }
}
