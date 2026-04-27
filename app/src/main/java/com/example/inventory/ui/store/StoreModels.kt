package com.example.inventory.ui.store

import com.example.inventory.data.Product

enum class LensType(val label: String, val extraPrice: Double) {
    STANDARD("Standard", 0.0),
    SINGLE_VISION("Single Vision", 1200.0),
    PROGRESSIVE("Progressive", 2800.0),
}

enum class LensCoating(val label: String, val extraPrice: Double) {
    NONE("None", 0.0),
    BLUE_CUT("Blue Cut", 700.0),
    ANTI_GLARE("Anti Glare", 500.0),
    PHOTOCHROMIC("Photochromic", 1500.0),
}

data class CartItem(
    val product: Product,
    val lensType: LensType = LensType.STANDARD,
    val coating: LensCoating = LensCoating.NONE,
    val quantity: Int,
) {
    val key: String = "${product.id}-${lensType.name}-${coating.name}"
    val unitPrice: Double = product.price + lensType.extraPrice + coating.extraPrice
    val lineTotal: Double = unitPrice * quantity
}

data class CheckoutDetails(
    val fullName: String,
    val phone: String,
    val address: String,
    val city: String,
    val postalCode: String,
    val paymentMethod: String,
)

data class OrderRecord(
    val orderId: String,
    val createdAt: String,
    val items: List<CartItem>,
    val checkoutDetails: CheckoutDetails,
    val totalAmount: Double,
    val status: String = "Placed",
)
