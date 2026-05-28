package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    SPLASH,
    ONBOARDING,
    AUTH_LOGIN,
    AUTH_REGISTER,
    AUTH_OTP,
    AUTH_FORGOT,
    MAIN_HOME,
    PRODUCT_DETAIL,
    WISHLIST,
    CART,
    CHECKOUT,
    ORDERS,
    NOTIFICATIONS,
    CHAT_BOT,
    PROFILE,
    SELLER_DASHBOARD,
    ADMIN_DASHBOARD,
    SETTINGS
}

data class ChatMessage(
    val id: String = Random.nextInt(100000).toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeString: String,
    val isRead: Boolean = false,
    val type: String // "PROMOTION", "ORDER", "ALERT"
)

class EcommerceViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val wishlistDao = db.wishlistDao()
    private val addressDao = db.addressDao()
    private val orderDao = db.orderDao()

    // --- Screen Router Stack (Simple, solid fallback backstack) ---
    private val screenStack = mutableListOf(AppScreen.SPLASH)
    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        if (_currentScreen.value != screen) {
            screenStack.add(screen)
            _currentScreen.value = screen
        }
    }

    fun navigateBack() {
        if (screenStack.size > 1) {
            screenStack.removeAt(screenStack.lastIndex)
            _currentScreen.value = screenStack.last()
        } else {
            _currentScreen.value = AppScreen.MAIN_HOME
        }
    }

    fun clearStackAndNavigate(screen: AppScreen) {
        screenStack.clear()
        screenStack.add(screen)
        _currentScreen.value = screen
    }

    // --- Language & Currency Settings ---
    private val _isEnglish = MutableStateFlow(true)
    val isEnglish: StateFlow<Boolean> = _isEnglish.asStateFlow()

    private val _isUsd = MutableStateFlow(true)
    val isUsd: StateFlow<Boolean> = _isUsd.asStateFlow()

    fun toggleLanguage() {
        _isEnglish.value = !_isEnglish.value
    }

    fun toggleCurrency() {
        _isUsd.value = !_isUsd.value
    }

    fun formatPrice(usdPrice: Double): String {
        return if (_isUsd.value) {
            String.format("$%.2f", usdPrice)
        } else {
            // Conversion rate 1 USD = 117 BDT
            String.format("৳%.1f", usdPrice * 117.0)
        }
    }

    // --- Authentication States ---
    private val _currentUserEmail = MutableStateFlow<String?>(null)
    val currentUserEmail: StateFlow<String?> = _currentUserEmail.asStateFlow()

    private val _currentUserName = MutableStateFlow<String?>(null)
    val currentUserName: StateFlow<String?> = _currentUserName.asStateFlow()

    private val _userPoints = MutableStateFlow(1250) // Loyalty Points
    val userPoints: StateFlow<Int> = _userPoints.asStateFlow()

    private val _referralCode = MutableStateFlow("RUPK-7789")
    val referralCode: StateFlow<String> = _referralCode.asStateFlow()

    val isLoggedIn = _currentUserEmail.map { it != null }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun loginUser(email: String, name: String) {
        viewModelScope.launch {
            _currentUserEmail.value = email
            _currentUserName.value = name
            _userPoints.value = _userPoints.value + 100 // Welcome loyalty reward
            navigateTo(AppScreen.MAIN_HOME)
        }
    }

    fun logoutUser() {
        _currentUserEmail.value = null
        _currentUserName.value = null
        clearStackAndNavigate(AppScreen.AUTH_LOGIN)
    }

    // --- Product Catalog State ---
    val allProducts: StateFlow<List<ProductEntity>> = productDao.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedProduct = MutableStateFlow<ProductEntity?>(null)
    val selectedProduct: StateFlow<ProductEntity?> = _selectedProduct.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeCategory = MutableStateFlow("All")
    val activeCategory: StateFlow<String> = _activeCategory.asStateFlow()

    fun selectProduct(product: ProductEntity) {
        _selectedProduct.value = product
        navigateTo(AppScreen.PRODUCT_DETAIL)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _activeCategory.value = category
    }

    // AI suggestion tags depending on search query
    val searchSuggestions: StateFlow<List<String>> = searchQuery.map { q ->
        if (q.isBlank()) {
            listOf("Heritage Saree", "CyberPhone", "AuraSound Earbuds", "Skincare Elixir", "Smart Accessories")
        } else {
            val s = q.lowercase()
            listOf(
                "best $q deals",
                "premium $q collections",
                "discounted $q items",
                "top-rated $q products"
            ).filter { it.isNotEmpty() }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered products list
    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts, searchQuery, activeCategory
    ) { list, query, category ->
        var res = list
        if (category != "All") {
            res = res.filter { it.category.equals(category, ignoreCase = true) }
        }
        if (query.isNotBlank()) {
            res = res.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
        res
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Cart System & Pricing State ---
    val cartItems: StateFlow<List<CartItemEntity>> = cartDao.getCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _couponCode = MutableStateFlow("")
    val couponCode: StateFlow<String> = _couponCode.asStateFlow()

    private val _couponDiscountPercent = MutableStateFlow(0.0)
    val couponDiscountPercent: StateFlow<Double> = _couponDiscountPercent.asStateFlow()

    val cartPricingSummary = combine(
        cartItems, allProducts, couponDiscountPercent
    ) { items, products, discountPercent ->
        var subtotal = 0.0
        val summaryItemsList = mutableListOf<String>()

        items.forEach { cartItem ->
            val matchingProd = products.find { it.id == cartItem.productId }
            if (matchingProd != null) {
                // Calculate item price taking into account discount Percentage
                val itemFinalPrice = matchingProd.price * (1.0 - (matchingProd.discountPercentage / 100.0))
                subtotal += itemFinalPrice * cartItem.quantity
                summaryItemsList.add("${matchingProd.title} x ${cartItem.quantity} (${cartItem.selectedSize}, ${cartItem.selectedColor})")
            }
        }

        val discountAmount = subtotal * (discountPercent / 100.0)
        val afterDiscount = subtotal - discountAmount
        val shippingFee = if (subtotal > 0.0 && subtotal < 100.0) 9.99 else 0.0
        val tax = afterDiscount * 0.05 // 5% VAT
        val grandTotal = afterDiscount + shippingFee + tax

        CartPricing(
            subtotal = subtotal,
            discount = discountAmount,
            shippingFee = shippingFee,
            tax = tax,
            grandTotal = grandTotal,
            itemsSummaryJoined = summaryItemsList.joinToString(", ")
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartPricing())

    fun addToCart(productId: String, size: String, color: String, quantity: Int = 1) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = cartItems.value.find { 
                it.productId == productId && it.selectedSize == size && it.selectedColor == color 
            }
            if (existing != null) {
                cartDao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
            } else {
                cartDao.insertCartItem(CartItemEntity(
                    productId = productId,
                    quantity = quantity,
                    selectedSize = size,
                    selectedColor = color
                ))
            }
            // Trigger promotion banner order update alert
            addNotification(
                title = "Added to Cart 🛒",
                message = "You added a item to your cart! Review details & complete checkout.",
                type = "ALERT"
            )
        }
    }

    fun updateCartQuantity(item: CartItemEntity, isAddition: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val newQty = if (isAddition) item.quantity + 1 else item.quantity - 1
            if (newQty <= 0) {
                cartDao.deleteCartItem(item.id)
            } else {
                cartDao.updateCartItem(item.copy(quantity = newQty))
            }
        }
    }

    fun removeCartItem(itemId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            cartDao.deleteCartItem(itemId)
        }
    }

    fun applyCoupon(code: String): Boolean {
        val normalized = code.trim().uppercase()
        _couponCode.value = normalized
        return when (normalized) {
            "RUPKOTHA20" -> {
                _couponDiscountPercent.value = 20.0
                true
            }
            "RAMADAN50" -> {
                _couponDiscountPercent.value = 50.0
                true
            }
            else -> {
                _couponDiscountPercent.value = 0.0
                false
            }
        }
    }

    fun clearCoupon() {
        _couponCode.value = ""
        _couponDiscountPercent.value = 0.0
    }

    // --- Wishlist System ---
    val wishlistItems: StateFlow<List<WishlistItemEntity>> = wishlistDao.getWishlistItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleWishlist(productId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val exists = wishlistDao.isWishlisted(productId)
            if (exists) {
                wishlistDao.deleteWishlist(productId)
            } else {
                wishlistDao.insertWishlist(WishlistItemEntity(productId))
            }
        }
    }

    // --- Address Directory ---
    val savedAddresses: StateFlow<List<AddressEntity>> = addressDao.getAllAddresses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addShippingAddress(name: String, phone: String, address: String, city: String, isDefault: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (isDefault) addressDao.clearDefaults()
            addressDao.insertAddress(AddressEntity(
                name = name,
                phone = phone,
                addressLine = address,
                city = city,
                isDefault = isDefault
            ))
        }
    }

    // --- Orders History State ---
    val allOrders: StateFlow<List<OrderEntity>> = orderDao.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedOrder = MutableStateFlow<OrderEntity?>(null)
    val selectedOrder: StateFlow<OrderEntity?> = _selectedOrder.asStateFlow()

    fun selectOrder(order: OrderEntity) {
        _selectedOrder.value = order
        navigateTo(AppScreen.ORDERS)
    }

    fun placeOrder(paymentMethod: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val pricing = cartPricingSummary.value
            if (pricing.grandTotal <= 0.0) return@launch

            val uniqueNumber = "RK-${100000 + Random.nextInt(900000)}"
            val dummyOrder = OrderEntity(
                orderNumber = uniqueNumber,
                totalPrice = pricing.grandTotal,
                shippingFee = pricing.shippingFee,
                tax = pricing.tax,
                paymentMethod = paymentMethod,
                orderStatus = "PLACED",
                itemsSummary = pricing.itemsSummaryJoined,
                deliveryProgress = 0.1f
            )

            // Save order to Local Room database
            orderDao.insertOrder(dummyOrder)

            // Complete checkout
            cartDao.clearCart()
            _couponCode.value = ""
            _couponDiscountPercent.value = 0.0

            // Reward loyalty points
            _userPoints.value = _userPoints.value + (pricing.grandTotal.toInt() * 5)

            // Feed notifications
            addNotification(
                title = "Order Confirmed 🎉",
                message = "Your order $uniqueNumber has been successfully processed! Tap to track delivery progress.",
                type = "ORDER"
            )

            // Start order tracking simulation in background
            startSimulatedOrderDelivery(uniqueNumber)

            // Direct route to order history
            launch(Dispatchers.Main) {
                navigateTo(AppScreen.ORDERS)
            }
        }
    }

    private fun startSimulatedOrderDelivery(orderNumber: String) {
        viewModelScope.launch(Dispatchers.IO) {
            delay(8000)
            db.runInTransaction {
                viewModelScope.launch(Dispatchers.IO) {
                    val ordersList = orderDao.getAllOrders().firstOrNull() ?: emptyList()
                    val order = ordersList.find { it.orderNumber == orderNumber }
                    if (order != null) {
                        orderDao.updateOrder(order.copy(orderStatus = "PROCESSING", deliveryProgress = 0.40f))
                        addNotification(
                            title = "Order Processing ⚙️",
                            message = "Merchant approved and packed order $orderNumber. Dispatching shortly.",
                            type = "ORDER"
                        )
                    }
                }
            }

            delay(10000)
            db.runInTransaction {
                viewModelScope.launch(Dispatchers.IO) {
                    val ordersList = orderDao.getAllOrders().firstOrNull() ?: emptyList()
                    val order = ordersList.find { it.orderNumber == orderNumber }
                    if (order != null) {
                        orderDao.updateOrder(order.copy(orderStatus = "SHIPPED", deliveryProgress = 0.75f))
                        addNotification(
                            title = "Order Dispatched 🚚",
                            message = "Rupkotha Express Courier picked up package $orderNumber. View live tracking maps.",
                            type = "ORDER"
                        )
                    }
                }
            }
        }
    }

    fun requestOrderReturn(order: OrderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            orderDao.updateOrder(order.copy(orderStatus = "RETURN_REQUESTED"))
            addNotification(
                title = "Return Requested 🔄",
                message = "We submitted your return details for order ${order.orderNumber}.",
                type = "ALERT"
            )
        }
    }

    fun requestOrderCancel(order: OrderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            orderDao.updateOrder(order.copy(orderStatus = "CANCELLED", deliveryProgress = 0.0f))
            addNotification(
                title = "Order Cancelled 🚫",
                message = "Order ${order.orderNumber} was successfully cancelled and payments refunded.",
                type = "ALERT"
            )
        }
    }

    // --- Customer Live Help AI Chatbot States & Actions ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(text = "Hello! Welcome to **Rupkotha Shopping Centre**. 🌸 I'm your AI Shopping Manager. Ask me anything about our premium products, live deals, sizing charts, or help with order tracking!", isUser = false)
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    fun sendMessageToAI(queryText: String) {
        if (queryText.isBlank()) return
        val userMsg = ChatMessage(text = queryText, isUser = true)
        _chatMessages.update { it + userMsg }

        _isChatLoading.value = true
        viewModelScope.launch {
            val systemInstruction = "You are 'Rupkotha AI Helper', a highly premium conversational retail host for 'Rupkotha Shopping Centre', Bangladesh's finest e-commerce luxury app. Be extremely polite, helpful, and retail-oriented. Advise users on sizing, shipping, coupon codes ('RUPKOTHA20', 'RAMADAN50'), or local currency. Match responses to standard styles."
            val replyText = RetrofitClient.fetchGeminiResponse(queryText, systemInstruction)
            
            _chatMessages.update { it + ChatMessage(text = replyText, isUser = false) }
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(text = "Chat history cleared! How can I assist you with products or discounts today?", isUser = false)
        )
    }

    // --- Dynamic Notifications Inbox ---
    private val _notifications = MutableStateFlow<List<AppNotification>>(listOf(
        AppNotification("1", "Rupkotha Launch Deal! 💎", "Get flat 20% off on all accessories tonight with coupon RUPKOTHA20.", "2 hours ago", false, "PROMOTION"),
        AppNotification("2", "Security Code Issued 🔐", "Your OTP verification was successful. Enjoy safe shopping.", "1 day ago", true, "ALERT")
    ))
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    fun addNotification(title: String, message: String, type: String) {
        val newNotif = AppNotification(
            id = Random.nextInt(100000).toString(),
            title = title,
            message = message,
            timeString = "Just now",
            type = type
        )
        _notifications.update { listOf(newNotif) + it }
    }

    fun markNotificationAsRead(id: String) {
        _notifications.update { list ->
            list.map { if (it.id == id) it.copy(isRead = true) else it }
        }
    }

    // --- Seller Hub Dashboard Controls ---
    private val _isSellerRegistered = MutableStateFlow(false)
    val isSellerRegistered: StateFlow<Boolean> = _isSellerRegistered.asStateFlow()

    private val _sellerSales = MutableStateFlow(4210.00)
    val sellerSales: StateFlow<Double> = _sellerSales.asStateFlow()

    private val _sellerOrdersCount = MutableStateFlow(12)
    val sellerOrdersCount: StateFlow<Int> = _sellerOrdersCount.asStateFlow()

    fun registerAsSeller() {
        _isSellerRegistered.value = true
        addNotification(
            title = "Merchant Profile Active! 🏢",
            message = "Congratulations! Your marketplace store is now fully approved. You can upload products, view insights, and customize pricing.",
            type = "ALERT"
        )
    }

    fun uploadProductFromSeller(title: String, category: String, price: Double, description: String, image: String, discount: Double, sizes: String, colors: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val uniqueId = "S-${1000 + Random.nextInt(9000)}"
            val listString = if (image.trim().isNotBlank()) image.trim() else "https://picsum.photos/300"
            val fallbackSizes = if (sizes.trim().isNotBlank()) sizes.trim() else "S,M,L,XL"
            val fallbackColors = if (colors.trim().isNotBlank()) colors.trim() else "#333333,#FF4081"
            
            val newProduct = ProductEntity(
                id = uniqueId,
                title = title,
                description = description,
                price = price,
                category = category,
                imageUrlsString = listString,
                stockStatus = "IN_STOCK",
                rating = 4.8,
                reviewsCount = 1,
                isFeatured = true,
                isFlashSale = false,
                discountPercentage = discount,
                sizesString = fallbackSizes,
                colorsString = fallbackColors,
                creatorEmail = _currentUserEmail.value ?: "seller@rupkotha.com"
            )

            productDao.insertProduct(newProduct)
            
            // Adjust local dashboard metrics
            _sellerOrdersCount.value = _sellerOrdersCount.value + 1
            _sellerSales.value = _sellerSales.value + price

            addNotification(
                title = "Product Uploaded! 🚀",
                message = "The product \"$title\" has been successfully added to our primary catalogs.",
                type = "ALERT"
            )
        }
    }

    // --- Seeding Baseline Demo Products on App Boot ---
    init {
        seedInitialDemoProducts()
    }

    private fun seedInitialDemoProducts() {
        viewModelScope.launch(Dispatchers.IO) {
            // Check if products exist, seed if empty
            val initialList = listOf(
                ProductEntity(
                    id = "p1",
                    title = "Royal Rajshahi Silk Jamdani Saree",
                    description = "A breathtaking traditional hand-loomed heritage Silk Jamdani saree, featuring meticulous golden thread weaving. Exudes outstanding aesthetic luxury and comfort. Made by local veteran artisans.",
                    price = 145.00,
                    category = "Fashion",
                    imageUrlsString = "https://images.unsplash.com/photo-1610030469983-98e550d6193c",
                    stockStatus = "IN_STOCK",
                    rating = 4.9,
                    reviewsCount = 124,
                    isFeatured = true,
                    isFlashSale = true,
                    discountPercentage = 15.0,
                    sizesString = "Free Size",
                    colorsString = "#D4AF37,#800020,#000000"
                ),
                ProductEntity(
                    id = "p2",
                    title = "CyberPhone Pro Ultra Zoom",
                    description = "Next-generation smartphone with a gorgeous 6.9-inch 144Hz AMOLED screen, custom AI neural graphics chip, 200MP visual sensor, 5x optical hardware zoom, and a massive 6000mAh durable battery core.",
                    price = 899.00,
                    category = "Electronics",
                    imageUrlsString = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9",
                    stockStatus = "IN_STOCK",
                    rating = 4.8,
                    reviewsCount = 482,
                    isFeatured = true,
                    isFlashSale = false,
                    discountPercentage = 10.0,
                    sizesString = "256GB,512GB",
                    colorsString = "#0F0F0F,#CCCCCC,#1E3A8A"
                ),
                ProductEntity(
                    id = "p3",
                    title = "AuraSound Pro Max ANC Earbuds",
                    description = "Premium lightweight over-ear sound modules, delivering professional hi-res acoustic signatures. Built-in hybrid hyper-active noise cancellation with comfortable leatherette ear cushions and ultra fast charging support.",
                    price = 129.99,
                    category = "Mobile Accessories",
                    imageUrlsString = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df",
                    stockStatus = "LOW_STOCK",
                    rating = 4.7,
                    reviewsCount = 89,
                    isFeatured = false,
                    isFlashSale = true,
                    discountPercentage = 20.0,
                    sizesString = "Standard",
                    colorsString = "#FFFFFF,#0F0F0F,#FFC0CB"
                ),
                ProductEntity(
                    id = "p4",
                    title = "GlowEssence Organics Saffron Elixir",
                    description = "Traditional ancient premium skin nourishment serum, formulated from exotic pure Kashmiri saffron, sandalwood extracts, and organic rosehip oil. Restores luxurious daily youthful radiance.",
                    price = 34.00,
                    category = "Beauty",
                    imageUrlsString = "https://images.unsplash.com/photo-1608248597481-496100c80836",
                    stockStatus = "IN_STOCK",
                    rating = 4.6,
                    reviewsCount = 217,
                    isFeatured = true,
                    isFlashSale = false,
                    discountPercentage = 0.0,
                    sizesString = "30ml,50ml",
                    colorsString = "#FFA500"
                ),
                ProductEntity(
                    id = "p5",
                    title = "Rupkotha Home Bamboo Ambient Lamp",
                    description = "An environment-friendly, sustainably-sourced bamboo weave tabletop desk lamp. Emits soft ambient warm glow creating therapeutic visual zen accents in your contemporary living rooms.",
                    price = 45.00,
                    category = "Home & Living",
                    imageUrlsString = "https://images.unsplash.com/photo-1507473885765-e6ed057f782c",
                    stockStatus = "IN_STOCK",
                    rating = 4.5,
                    reviewsCount = 61,
                    isFeatured = false,
                    isFlashSale = false,
                    discountPercentage = 5.0,
                    sizesString = "Medium,Large",
                    colorsString = "#D2B48C,#8B5A2B"
                ),
                ProductEntity(
                    id = "p6",
                    title = "HyperCarbon 9D Badminton Racket",
                    description = "Ultra high-modulus graphite composite construction. Provides stellar aerodynamic swings, high frame tension support, and responsive carbon fiber handle dampening for elite athletes.",
                    price = 78.50,
                    category = "Sports",
                    imageUrlsString = "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea",
                    stockStatus = "IN_STOCK",
                    rating = 4.8,
                    reviewsCount = 34,
                    isFeatured = false,
                    isFlashSale = false,
                    discountPercentage = 15.0,
                    sizesString = "Standard",
                    colorsString = "#FF0000,#00FFFF"
                ),
                ProductEntity(
                    id = "p7",
                    title = "Fresh Organic Mango Basket (Aam)",
                    description = "Directly harvested premium fresh Rajshahi Himsagar mangoes, sweet, juicy, and 100% formaline-free. Packed fresh and delivered right to your kitchen step.",
                    price = 15.99,
                    category = "Grocery",
                    imageUrlsString = "https://images.unsplash.com/photo-1553279768-865429fa0078",
                    stockStatus = "IN_STOCK",
                    rating = 4.9,
                    reviewsCount = 312,
                    isFeatured = true,
                    isFlashSale = true,
                    discountPercentage = 10.0,
                    sizesString = "2kg Basket,5kg Basket",
                    colorsString = "#FFD700"
                )
            )
            val count = productDao.getProductById("p1")
            if (count == null) {
                productDao.insertProducts(initialList)
            }
        }
    }
}

data class CartPricing(
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val shippingFee: Double = 0.0,
    val tax: Double = 0.0,
    val grandTotal: Double = 0.0,
    val itemsSummaryJoined: String = ""
)
