package com.example.inventory.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val brand: String,
    val category: String,
    val price: Double,
    val description: String,
    val inStock: Int,
    val imageUrl: String = "",
    val imageUrls: String = "",
)

val seedProducts = emptyList<Product>()

fun parseGalleryUrls(rawValue: String): List<String> = rawValue
    .split(",", "\n", "|")
    .map { it.trim() }
    .filter { it.isNotBlank() }
    .distinct()

fun Product.galleryUrls(): List<String> = buildList {
    if (imageUrl.isNotBlank()) add(imageUrl.trim())
    addAll(parseGalleryUrls(imageUrls))
}.distinct()
