package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val category: String,
    val imageUrlsString: String, // Comma-separated image URLs
    val stockStatus: String, // "IN_STOCK", "LOW_STOCK", "OUT_OF_STOCK"
    val rating: Double,
    val reviewsCount: Int,
    val isFeatured: Boolean,
    val isFlashSale: Boolean,
    val discountPercentage: Double,
    val sizesString: String, // Comma-separated sizes e.g. "S,M,L,XL"
    val colorsString: String, // Comma-separated hex colors e.g. "#FF0000,#00FF00"
    val creatorEmail: String = "admin@rupkotha.com" // To filter seller uploaded products
) {
    fun getImages(): List<String> = imageUrlsString.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    fun getSizes(): List<String> = sizesString.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    fun getColors(): List<String> = colorsString.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val quantity: Int,
    val selectedSize: String,
    val selectedColor: String
)

@Entity(tableName = "wishlist")
data class WishlistItemEntity(
    @PrimaryKey val productId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val addressLine: String,
    val city: String,
    val isDefault: Boolean
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNumber: String,
    val totalPrice: Double,
    val shippingFee: Double,
    val tax: Double,
    val paymentMethod: String, // "bKash", "Nagad", "Rocket", "Stripe", "Cash on Delivery"
    val orderStatus: String, // "PLACED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED", "RETURN_REQUESTED"
    val timestamp: Long = System.currentTimeMillis(),
    val itemsSummary: String, // Comma separated items summary: "Samsung Ultra x 1 (M, Black)"
    val deliveryProgress: Float = 0.1f // 0f to 1f for live visual tracking
)
