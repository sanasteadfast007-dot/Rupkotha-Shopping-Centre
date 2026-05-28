package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.ui.geometry.Offset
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
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EcommerceViewModel

// --- 1. Saved Wishlist Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val wishlistList by viewModel.wishlistItems.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Default.ArrowBack, "Back")
            }

            Text(
                text = if (isEnglish) "My Wishlist" else "আমার উইশলিস্ট",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.size(48.dp))
        }

        if (wishlistList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Default.FavoriteBorder, "Empty wishlist", tint = Color.Gray.copy(alpha = 0.2f), modifier = Modifier.size(80.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(if (isEnglish) "No saved items yet" else "উইশলিস্টে কোনো পণ্য নেই", fontWeight = FontWeight.Bold)
                    Text(if (isEnglish) "Tap the heart badge on any catalog to save them." else "পণ্য পছন্দ করতে হার্ট চিহ্নে ক্লিক করুন।", fontSize = 12.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(wishlistList) { wishItem ->
                    val product = allProducts.find { it.id == wishItem.productId }
                    if (product != null) {
                        Card(
                            onClick = { viewModel.selectProduct(product) },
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
                                Card(modifier = Modifier.size(60.dp), shape = RoundedCornerShape(10.dp)) {
                                    AsyncImage(
                                        model = product.getImages().firstOrNull() ?: "",
                                        contentDescription = product.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(product.category, fontSize = 10.sp, color = Color.Gray)
                                    Text(viewModel.formatPrice(product.price), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                IconButton(
                                    onClick = { viewModel.toggleWishlist(product.id) }
                                ) {
                                    Icon(Icons.Default.Favorite, "Remove", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 2. Notifications Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val notifList by viewModel.notifications.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Default.ArrowBack, "Back")
            }

            Text(
                text = if (isEnglish) "Notifications Inbox" else "বিজ্ঞপ্তি ইনবক্স",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.size(48.dp))
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(notifList) { notif ->
                Card(
                    onClick = { viewModel.markNotificationAsRead(notif.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.isRead) MaterialTheme.colorScheme.surface 
                                         else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.04f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (notif.type == "ORDER") MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) 
                                    else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (notif.type == "ORDER") Icons.Default.List else Icons.Default.Notifications,
                                contentDescription = "Alert",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(notif.timeString, fontSize = 9.sp, color = Color.Gray)
                            }
                            Text(notif.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

// --- 3. Orders List & Simulated Live Progress Tracking Map Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val ordersList by viewModel.allOrders.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    var activeTrackingOrder by remember { mutableStateOf<com.example.data.OrderEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Default.ArrowBack, "Back")
            }

            Text(
                text = if (activeTrackingOrder != null) (if (isEnglish) "Live Package Tracking" else "লাইভ প্যাকেজ ট্র্যাকিং") 
                       else (if (isEnglish) "Order History" else "অর্ডার হিস্টোরি"),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.size(48.dp))
        }

        if (activeTrackingOrder != null) {
            // Live Simulated Progress tracker screen
            val tracking = activeTrackingOrder!!
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tracking Num: ${tracking.orderNumber}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(tracking.orderStatus, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom drawn micro Map route visual
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE2E2EA).copy(alpha = 0.5f))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Draw a curved simulated courier route line
                                val p1 = Offset(40f, size.height * 0.7f)
                                val p2 = Offset(size.width * 0.5f, size.height * 0.3f)
                                val p3 = Offset(size.width - 40f, size.height * 0.6f)

                                drawLine(color = Color.LightGray, start = p1, end = p2, strokeWidth = 8f)
                                drawLine(color = Color.LightGray, start = p2, end = p3, strokeWidth = 8f)

                                // Current rider position based on delivery progress range
                                val currentX = if (tracking.deliveryProgress < 0.5f) {
                                    val ratio = tracking.deliveryProgress / 0.5f
                                    p1.x + (p2.x - p1.x) * ratio
                                } else {
                                    val ratio = (tracking.deliveryProgress - 0.5f) / 0.5f
                                    p2.x + (p3.x - p2.x) * ratio
                                }

                                val currentY = if (tracking.deliveryProgress < 0.5f) {
                                    val ratio = tracking.deliveryProgress / 0.5f
                                    p1.y + (p2.y - p1.y) * ratio
                                } else {
                                    val ratio = (tracking.deliveryProgress - 0.5f) / 0.5f
                                    p2.y + (p3.y - p2.y) * ratio
                                }

                                // Courier bubble
                                drawCircle(color = Color(0xFF6750A4), radius = 16f, center = Offset(currentX, currentY))
                                drawCircle(color = Color.Black, radius = 6f, center = Offset(currentX, currentY))

                                // Base nodes
                                drawCircle(color = Color.DarkGray, radius = 8f, center = p1) // Store
                                drawCircle(color = Color.Blue, radius = 8f, center = p3) // Destination
                            }

                            Text("Store", fontSize = 11.sp, color = Color.DarkGray, modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))
                            Text("Delivery", fontSize = 11.sp, color = Color.Blue, modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp))
                        }

                        // Order tracker status stepper indices
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Delivery Progress Stages", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        DeliveryStepRow(title = "1. Order Confirmed & Secured", checked = true)
                        DeliveryStepRow(title = "2. Merchant Packed & Approved", checked = tracking.deliveryProgress >= 0.4f)
                        DeliveryStepRow(title = "3. Rupkotha Express Courier Transit", checked = tracking.deliveryProgress >= 0.7f)
                        DeliveryStepRow(title = "4. Package Delivered step", checked = tracking.deliveryProgress >= 1.0f)
                    }
                }

                // Customer Actions: return / cancel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (tracking.orderStatus == "PLACED" || tracking.orderStatus == "PROCESSING") {
                        Button(
                            onClick = {
                                viewModel.requestOrderCancel(tracking)
                                activeTrackingOrder = null
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel Order", color = Color.White)
                        }
                    }

                    if (tracking.orderStatus == "DELIVERED") {
                        Button(
                            onClick = {
                                viewModel.requestOrderReturn(tracking)
                                activeTrackingOrder = null
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Submit Return Request")
                        }
                    }

                    Button(
                        onClick = { activeTrackingOrder = null },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Back to History")
                    }
                }
            }
        } else {
            // Simulated historic orders list
            if (ordersList.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(Icons.Default.ShoppingCart, "Empty", tint = Color.Gray.copy(alpha = 0.2f), modifier = Modifier.size(80.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(if (isEnglish) "No orders placed yet" else "কোনো অর্ডার দেওয়া হয়নি")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ordersList) { ord ->
                        Card(
                            onClick = { activeTrackingOrder = ord },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Order Number: ${ord.orderNumber}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(ord.orderStatus, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Text("Items: ${ord.itemsSummary}", fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Paid: ${viewModel.formatPrice(ord.totalPrice)}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    TextButton(onClick = { activeTrackingOrder = ord }) {
                                        Text("Track Package")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeliveryStepRow(title: String, checked: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "check",
            tint = if (checked) MintSuccess else Color.Gray.copy(alpha = 0.3f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(title, fontSize = 12.sp, color = if (checked) MaterialTheme.colorScheme.onSurface else Color.Gray)
    }
}

// --- 4. User Profile Management Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val email by viewModel.currentUserEmail.collectAsState()
    val name by viewModel.currentUserName.collectAsState()
    val points by viewModel.userPoints.collectAsState()
    val referral by viewModel.referralCode.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Default.ArrowBack, "Back")
            }

            Text(
                text = if (isEnglish) "User Management" else "ইউজার প্যানেল",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            IconButton(onClick = { viewModel.logoutUser() }, modifier = Modifier.testTag("logout_profile_button")) {
                Icon(Icons.Default.ExitToApp, "Log out store", tint = MaterialTheme.colorScheme.error)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Large visual avatar
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (name ?: "U").take(1).uppercase(),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Text(name ?: "Rupkotha Member", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Text(email ?: "shopper@rupkotha.com", color = Color.Gray, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(12.dp))

            // Marketplace and moderation dashboards shortcuts
            Card(
                onClick = { viewModel.navigateTo(AppScreen.SELLER_DASHBOARD) },
                modifier = Modifier.fillMaxWidth().testTag("seller_dashboard_portal_button"),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Home, "Seller")
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Merchant Marketplace Panel", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Upload products and track revenues", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.Default.ArrowForward, "go")
                }
            }

            Card(
                onClick = { viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD) },
                modifier = Modifier.fillMaxWidth().testTag("admin_dashboard_portal_button"),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, "Admin")
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Master Administrator Operations", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Moderate user catalogs and sellers approvals", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.Default.ArrowForward, "go")
                }
            }

            // Loyalty Rewards & Referral details blocks
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isEnglish) "Loyalty & Merchant Incentives" else "লয়ালটি এবং রেফারেল বোনাস",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Available Loyalty Points", color = Color.Gray, fontSize = 11.sp)
                            Text("$points Points", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("VIP SILVER", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))

                    Column {
                        Text("Your Custom Referral Code", color = Color.Gray, fontSize = 11.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(referral, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                            TextButton(onClick = {}) {
                                Text("Share Code", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 5. App General Settings Switcher Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val isEnglish by viewModel.isEnglish.collectAsState()
    val isUsd by viewModel.isUsd.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Default.ArrowBack, "Back")
            }

            Text(
                text = if (isEnglish) "App Configuration" else "অ্যাপ কনফিগারেশন",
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
            Text(
                text = "Preferences Configuration",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            // Switch language tile
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, "lang")
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Multi-language translations", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(if (isEnglish) "Active: English" else "সক্রিয়: বাংলা", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Switch(
                        checked = isEnglish,
                        onCheckedChange = { viewModel.toggleLanguage() },
                        modifier = Modifier.testTag("language_switch_toggle")
                    )
                }
            }

            // Switch currency tile
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShoppingCart, "currency")
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Currency Switcher (USD/BDT)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(if (isUsd) "Active: USD ($)" else "সক্রিয়: BDT (৳)", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Switch(
                        checked = isUsd,
                        onCheckedChange = { viewModel.toggleCurrency() },
                        modifier = Modifier.testTag("currency_switch_toggle")
                    )
                }
            }

            // Dev app diagnostics specs metadata
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Developer Diagnostics", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("App Version: 1.0.0 Stable Pro", fontSize = 11.sp, color = Color.Gray)
                    Text("Android Sdk Build: 36 (v11 target)", fontSize = 11.sp, color = Color.Gray)
                    Text("Local SQLite Engines: Room Active", fontSize = 11.sp, color = Color.Gray)
                    Text("Powered by Server-Side Gemini API models", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }
    }
}
