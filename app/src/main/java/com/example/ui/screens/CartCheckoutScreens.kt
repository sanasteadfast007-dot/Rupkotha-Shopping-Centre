package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import com.example.ui.theme.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CartItemEntity
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EcommerceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val cartList by viewModel.cartItems.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val pricing by viewModel.cartPricingSummary.collectAsState()
    val couponCode by viewModel.couponCode.collectAsState()
    val discountPercent by viewModel.couponDiscountPercent.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    var couponField by remember { mutableStateOf("") }
    var showCouponMsg by remember { mutableStateOf<Pair<Boolean, String>?>(null) } // Success (T/F) to Message string

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("cart_back_button")
            ) {
                Icon(Icons.Default.ArrowBack, "Back")
            }

            Text(
                text = if (isEnglish) "Shopping Cart" else "শপিং কার্ট",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            IconButton(onClick = { viewModel.clearStackAndNavigate(AppScreen.MAIN_HOME) }) {
                Icon(Icons.Default.Home, "Home", tint = MaterialTheme.colorScheme.primary)
            }
        }

        if (cartList.isEmpty()) {
            // Empty state placeholder
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Empty Bag",
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                        modifier = Modifier.size(96.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isEnglish) "Your Cart is Empty" else "কার্ট ফাঁকা রয়েছে",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isEnglish) "Explore our elite handloomed weaves & electronic gear to fill your cart!" 
                               else "আপনার কার্ট ভরতে ঐতিহ্যবাহী শাড়ি বা চমৎকার গ্যাজেট কালেকশন দেখুন!",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.clearStackAndNavigate(AppScreen.MAIN_HOME) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isEnglish) "Shop Products Now" else "প্রোডাক্ট কিনুন")
                    }
                }
            }
        } else {
            // Cart item checklist vertical scroll list
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartList, key = { it.id }) { item ->
                    val matchedProduct = allProducts.find { it.id == item.productId }
                    if (matchedProduct != null) {
                        CartListItem(
                            cartItem = item,
                            product = matchedProduct,
                            viewModel = viewModel,
                            isEnglish = isEnglish
                        )
                    }
                }

                // Promo Coupon Code applying tile
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isEnglish) "Apply Coupon Code" else "কুপন কোড ব্যবহার করুন",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = couponField,
                                    onValueChange = { couponField = it },
                                    placeholder = { Text("e.g. RUPKOTHA20", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("coupon_input_field"),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                    )
                                )

                                Button(
                                    onClick = {
                                        val valid = viewModel.applyCoupon(couponField)
                                        if (valid) {
                                            showCouponMsg = Pair(true, if (isEnglish) "Coupon applied successfully!" else "কুপন কোডটি সফল হয়েছে!")
                                        } else {
                                            showCouponMsg = Pair(false, if (isEnglish) "Invalid code. Try RUPKOTHA20" else "অকার্যকর কোড। RUPKOTHA20 লিখুন")
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("apply_coupon_button")
                                ) {
                                    Text(if (isEnglish) "Apply" else "যোগ করুন")
                                }
                            }

                            // Active Coupon Feedback Alerts
                            if (discountPercent > 0.0) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MintSuccess.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnglish) "Active Promo: $couponCode ($discountPercent% OFF)" 
                                               else "সক্রিয় কুপন: $couponCode ($discountPercent% ছাড়)",
                                        fontSize = 12.sp,
                                        color = MintSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = {
                                            viewModel.clearCoupon()
                                            couponField = ""
                                            showCouponMsg = null
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Close, "Clear", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            } else if (showCouponMsg != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                val (isSuc, text) = showCouponMsg!!
                                Text(
                                    text = text,
                                    color = if (isSuc) MintSuccess else MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Billing Receipt calculation card item
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = if (isEnglish) "Order Billing Summary" else "বিলিং সারসংক্ষেপ",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            BillingRow(label = if (isEnglish) "Subtotal" else "উপমোট", value = viewModel.formatPrice(pricing.subtotal), isEnglish = isEnglish)
                            
                            if (discountPercent > 0) {
                                BillingRow(
                                    label = if (isEnglish) "Coupon Discount" else "কুপন ডিসকাউন্ট",
                                    value = "-${viewModel.formatPrice(pricing.discount)}",
                                    color = MintSuccess,
                                    isEnglish = isEnglish
                                )
                            }
                            
                            BillingRow(label = if (isEnglish) "Estimated Shipping" else "শিপিং ফি", value = if (pricing.shippingFee == 0.0) "FREE" else viewModel.formatPrice(pricing.shippingFee), isEnglish = isEnglish)
                            BillingRow(label = if (isEnglish) "Dynamic Tax (5% VAT)" else "কর (৫% ভ্যাট)", value = viewModel.formatPrice(pricing.tax), isEnglish = isEnglish)
                            
                            Divider(
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isEnglish) "Grand Total" else "সর্বমোট মূল্য",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = viewModel.formatPrice(pricing.grandTotal),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Bottom CTA panel to advance to Checkout
            Surface(
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.CHECKOUT) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("checkout_progress_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (isEnglish) "Proceed to Checkout" else "চেকআউটে যান",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartListItem(
    cartItem: CartItemEntity,
    product: com.example.data.ProductEntity,
    viewModel: EcommerceViewModel,
    isEnglish: Boolean
) {
    val finalSinglePrice = product.price * (1.0 - (product.discountPercentage / 100.0))

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.04f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product image
            Card(
                modifier = Modifier.size(75.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                AsyncImage(
                    model = product.getImages().firstOrNull() ?: "",
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Color and Size specifics
                Text(
                    text = "${if (isEnglish) "Size:" else "সাইজ:"} ${cartItem.selectedSize} | ${if (isEnglish) "Color:" else "রং:"} ${cartItem.selectedColor}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = viewModel.formatPrice(finalSinglePrice * cartItem.quantity),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Quantity buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(2.dp)
            ) {
                IconButton(
                    onClick = { viewModel.updateCartQuantity(cartItem, false) },
                    modifier = Modifier.size(28.dp).testTag("cart_quantity_dec_${cartItem.id}")
                ) {
                    Text("-", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = cartItem.quantity.toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                IconButton(
                    onClick = { viewModel.updateCartQuantity(cartItem, true) },
                    modifier = Modifier.size(28.dp).testTag("cart_quantity_inc_${cartItem.id}")
                ) {
                    Icon(Icons.Default.Add, "More", modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
fun BillingRow(
    label: String,
    value: String,
    color: Color = MaterialTheme.colorScheme.onBackground,
    isEnglish: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

// --- Checkout Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val savedAddresses by viewModel.savedAddresses.collectAsState()
    val pricing by viewModel.cartPricingSummary.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    var activeAddressIndex by remember { mutableStateOf(0) }
    var activePaymentMethod by remember { mutableStateOf("Cash on Delivery") }

    // Dialog for creating new custom saved addresses
    var showAddressDialog by remember { mutableStateOf(false) }
    var inName by remember { mutableStateOf("") }
    var inPhone by remember { mutableStateOf("") }
    var inAddress by remember { mutableStateOf("") }
    var inCity by remember { mutableStateOf("") }

    // Seed address list if empty
    if (savedAddresses.isEmpty()) {
        LaunchedEffect(Unit) {
            viewModel.addShippingAddress(
                name = "San Steadfast",
                phone = "+8801712345678",
                address = "Level 8, Rupkotha Heights, Banani Rd 11",
                city = "Dhaka",
                isDefault = true
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("checkout_back_button")
            ) {
                Icon(Icons.Default.ArrowBack, "Back")
            }

            Text(
                text = if (isEnglish) "Digital Checkout" else "ডিজিটাল চেকআউট",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.size(48.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- 1. Shipping Address Section ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish) "Shipping Destination" else "শিপিং ঠিকানা",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = { showAddressDialog = true },
                    modifier = Modifier.testTag("add_custom_address_trigger")
                ) {
                    Text("+ Add Custom", fontSize = 11.sp)
                }
            }

            savedAddresses.forEachIndexed { idx, addr ->
                val selected = idx == activeAddressIndex
                Card(
                    onClick = { activeAddressIndex = idx },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp) 
                                         else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { activeAddressIndex = idx }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(addr.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                if (addr.isDefault) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("DEFAULT", fontSize = 8.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(addr.addressLine, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            Text("${addr.city} | Phone: ${addr.phone}", fontSize = 11.sp, color = SoftGrey)
                        }
                    }
                }
            }

            // --- 2. Multiple Payments choice ---
            Text(
                text = if (isEnglish) "Payment Interface Core" else "পেমেন্ট গেটওয়ে নির্বাচন",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            // Dynamic grid layout of simulated payment gateways
            val gatewaysList = listOf(
                "bKash" to "বিকাশ",
                "Nagad" to "নগদ",
                "Stripe" to "Stripe Card",
                "Cash on Delivery" to "ক্যাশ অন ডেলিভারি"
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                gatewaysList.forEach { (engName, bngName) ->
                    val selected = activePaymentMethod == engName
                    val displayName = if (isEnglish) engName else bngName

                    Card(
                        onClick = { activePaymentMethod = engName },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp) 
                                             else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer 
                                            else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (engName == "Cash on Delivery") Icons.Default.ShoppingCart else Icons.Default.Check,
                                        contentDescription = "Pay Icon",
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else SoftGrey,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            RadioButton(
                                selected = selected,
                                onClick = { activePaymentMethod = engName }
                            )
                        }
                    }
                }
            }
        }

        // --- Grand Total invoice & Final Checkout Trigger ---
        Surface(
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isEnglish) "Grand Total Invoice" else "সর্বমোট প্রদেয় বিল", fontSize = 12.sp, color = SoftGrey)
                        Text(viewModel.formatPrice(pricing.grandTotal), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    }

                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (isEnglish) "Secured SSL" else "এসএসএল এনক্রিপ্টেড",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = { viewModel.placeOrder(activePaymentMethod) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("place_order_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Confirm Payment & Order" else "ট্যাপ করে অর্ডার নিশ্চিত করুন",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }

    // New Address Modal Dialog
    if (showAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddressDialog = false },
            title = { Text(if (isEnglish) "Add Shipping Address" else "শিপিং ঠিকানা তৈরি করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = inName, onValueChange = { inName = it }, label = { Text("Full Name") })
                    OutlinedTextField(value = inPhone, onValueChange = { inPhone = it }, label = { Text("Active Carrier Phone") })
                    OutlinedTextField(value = inAddress, onValueChange = { inAddress = it }, label = { Text("Address line") })
                    OutlinedTextField(value = inCity, onValueChange = { inCity = it }, label = { Text("City, Sector") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (inName.isNotBlank() && inAddress.isNotBlank()) {
                            viewModel.addShippingAddress(
                                name = inName,
                                phone = inPhone,
                                address = inAddress,
                                city = inCity,
                                isDefault = false
                            )
                            showAddressDialog = false
                            inName = ""
                            inPhone = ""
                            inAddress = ""
                            inCity = ""
                        }
                    },
                    modifier = Modifier.testTag("save_address_dialog_button")
                ) {
                    Text("Save Address")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddressDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
