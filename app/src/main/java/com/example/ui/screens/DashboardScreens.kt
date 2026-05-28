package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import com.example.ui.theme.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ProductEntity
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EcommerceViewModel
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboardScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val isEnglish by viewModel.isEnglish.collectAsState()
    val isSellerRegistered by viewModel.isSellerRegistered.collectAsState()
    val totalRevenue by viewModel.sellerSales.collectAsState()
    val ordersCount by viewModel.sellerOrdersCount.collectAsState()
    val productsList by viewModel.allProducts.collectAsState()

    // Form states for creating/uploading custom products
    var showUploadDialog by remember { mutableStateOf(false) }
    var itemTitle by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf("Fashion") }
    var itemPrice by remember { mutableStateOf("") }
    var itemPromoDiscount by remember { mutableStateOf("") }
    var itemDesc by remember { mutableStateOf("") }
    var itemImgUrl by remember { mutableStateOf("") }
    var itemSizes by remember { mutableStateOf("") }
    var itemColors by remember { mutableStateOf("") }

    val categories = listOf("Fashion", "Electronics", "Grocery", "Beauty", "Home & Living", "Sports", "Mobile Accessories")
    var categoryExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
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
                text = if (isEnglish) "Seller Merchant Hub" else "সেলার মার্চেন্ট হাব",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            IconButton(onClick = { viewModel.navigateTo(AppScreen.SETTINGS) }) {
                Icon(Icons.Default.Settings, "Settings")
            }
        }

        if (!isSellerRegistered) {
            // Seller Register Onboarding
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
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Merchant icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = if (isEnglish) "Activate Seller Storefront" else "সেলার অ্যাকাউন্ট চালু করুন",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isEnglish) "Upload inventory, track sales analytics, configure custom coupon campaigns, and build revenue representing Rupkotha Centre!" 
                               else "আপনার নিজস্ব পণ্য আপলোড করুন, বিক্রয় চার্ট ট্র্যাক করুন এবং উপার্জনের ট্র্যাক খতিয়ান করুন!",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { viewModel.registerAsSeller() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("register_seller_submit")
                    ) {
                        Text(if (isEnglish) "Register Merchant Store" else "নতুন মার্চেন্ট রেজিস্টার করুন")
                    }
                }
            }
        } else {
            // Main Seller Dashboard Workspace
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sales Summary tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Revenue", fontSize = 11.sp, color = SoftGrey)
                            Text(viewModel.formatPrice(totalRevenue), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Orders", fontSize = 11.sp, color = SoftGrey)
                            Text("$ordersCount processing", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Interactive Canvas Sales Vector Chart
                Text(
                    text = "Weekly Revenue Insights",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Outflow Trends", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Box(
                                modifier = Modifier
                                    .background(MintSuccess.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("+18.4% Up", fontSize = 10.sp, color = MintSuccess, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom vector sales chart drawing
                        val chartPrimaryColor = MaterialTheme.colorScheme.primary
                        val chartSecondaryColor = MaterialTheme.colorScheme.tertiary
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        ) {
                            val points = listOf(20f, 60f, 40f, 80f, 50f, 100f, 85f)
                            val stepX = size.width / (points.size - 1)
                            val maxValue = 110f

                            // Draw grid lines
                            drawLine(color = Color.Gray.copy(alpha = 0.12f), start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 2f)
                            drawLine(color = Color.Gray.copy(alpha = 0.12f), start = Offset(0f, size.height / 2), end = Offset(size.width, size.height / 2), strokeWidth = 2f)
                            drawLine(color = Color.Gray.copy(alpha = 0.12f), start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = 2f)

                            // Plot path line
                            for (i in 0 until points.size - 1) {
                                val x1 = i * stepX
                                val y1 = size.height - (points[i] / maxValue * size.height)
                                val x2 = (i + 1) * stepX
                                val y2 = size.height - (points[i + 1] / maxValue * size.height)

                                drawLine(
                                    color = chartPrimaryColor,
                                    start = Offset(x1, y1),
                                    end = Offset(x2, y2),
                                    strokeWidth = 6f
                                )
                                drawCircle(
                                    color = chartSecondaryColor,
                                    radius = 8f,
                                    center = Offset(x1, y1)
                                )
                            }
                            // Draw final dot
                            drawCircle(
                                color = chartSecondaryColor,
                                radius = 8f,
                                center = Offset(size.width, size.height - (points.last() / maxValue * size.height))
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
                                Text(it, fontSize = 10.sp, color = SoftGrey)
                            }
                        }
                    }
                }

                // Inventory and Product uploads management rows
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Store Inventory",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    Button(
                        onClick = { showUploadDialog = true },
                        modifier = Modifier.testTag("write_product_trigger")
                    ) {
                        Text("+ New Item", fontSize = 11.sp, color = Color.Black)
                    }
                }

                // Filter seller uploaded products only
                val sellerAddedItems = productsList.filter { it.creatorEmail != "admin@rupkotha.com" }

                if (sellerAddedItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No custom uploaded products yet. Tap New Item to add!", color = SoftGrey, fontSize = 12.sp)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        sellerAddedItems.forEach { item ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Card(
                                        modifier = Modifier.size(50.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        AsyncImage(
                                            model = item.getImages().firstOrNull() ?: "",
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(item.category, fontSize = 10.sp, color = SoftGrey)
                                    }
                                    Text(viewModel.formatPrice(item.price), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // New custom product creation popup dialog
    if (showUploadDialog) {
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Upload New Product") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(value = itemTitle, onValueChange = { itemTitle = it }, label = { Text("Item Title") })
                    
                    Box {
                        OutlinedTextField(
                            value = itemCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = {
                                IconButton(onClick = { categoryExpanded = !categoryExpanded }) {
                                    Icon(Icons.Default.ArrowDropDown, "expand")
                                }
                            }
                        )
                        DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        itemCategory = cat
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(value = itemPrice, onValueChange = { itemPrice = it }, label = { Text("Base Price ($)") })
                    OutlinedTextField(value = itemPromoDiscount, onValueChange = { itemPromoDiscount = it }, label = { Text("Promo Discount (%)") })
                    OutlinedTextField(value = itemDesc, onValueChange = { itemDesc = it }, label = { Text("Item Description") })
                    OutlinedTextField(value = itemImgUrl, onValueChange = { itemImgUrl = it }, label = { Text("Image URL") })
                    OutlinedTextField(value = itemSizes, onValueChange = { itemSizes = it }, label = { Text("Sizes (comma separated)") })
                    OutlinedTextField(value = itemColors, onValueChange = { itemColors = it }, label = { Text("Colors Hex (comma separated)") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val basePrice = itemPrice.toDoubleOrNull() ?: 0.0
                        val discount = itemPromoDiscount.toDoubleOrNull() ?: 0.0
                        if (itemTitle.isNotBlank() && basePrice > 0) {
                            viewModel.uploadProductFromSeller(
                                title = itemTitle,
                                category = itemCategory,
                                price = basePrice,
                                description = itemDesc,
                                image = itemImgUrl,
                                discount = discount,
                                sizes = itemSizes,
                                colors = itemColors
                            )
                            showUploadDialog = false
                            // Clear fields
                            itemTitle = ""
                            itemPrice = ""
                            itemPromoDiscount = ""
                            itemDesc = ""
                            itemImgUrl = ""
                            itemSizes = ""
                            itemColors = ""
                        }
                    },
                    modifier = Modifier.testTag("upload_product_dialog_button")
                ) {
                    Text("Upload Inventory")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --- Admin Control Panel Dashboard ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val productsList by viewModel.allProducts.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    var approveMerchantQueue by remember { mutableStateOf(listOf(
        "Hamsagar Mango Gardens Ltd" to "Grocery Seller",
        "Bengal Organic Cosmetics" to "skincare beauty merchant",
        "Royal Saree Handloom" to "Traditional Apparel Merchant"
    )) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App top Header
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
                text = if (isEnglish) "Master Admin Panel" else "মাস্টার এডমিন প্যানেল",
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
            // General metrics counts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Active Stores", fontSize = 10.sp, color = Color.Gray)
                        Text("38 Active", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Moderators", fontSize = 10.sp, color = Color.Gray)
                        Text("Total 4", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Moderation approve cues list
            Text(
                text = "Seller Moderation Queue",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            if (approveMerchantQueue.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text("All merchants approved!", color = MintSuccess, fontSize = 12.sp)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    approveMerchantQueue.forEach { (title, sub) ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(sub, fontSize = 10.sp, color = SoftGrey)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = {
                                            approveMerchantQueue = approveMerchantQueue.filter { it.first != title }
                                            viewModel.addNotification(
                                                title = "Merchant store approved",
                                                message = "Your store review ended. Enjoy selling products on Rupkotha.",
                                                type = "ALERT"
                                            )
                                        },
                                        modifier = Modifier.background(MintSuccess.copy(alpha = 0.15f), CircleShape).size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Check, "Approve", tint = MintSuccess, modifier = Modifier.size(16.dp))
                                    }

                                    IconButton(
                                        onClick = { approveMerchantQueue = approveMerchantQueue.filter { it.first != title } },
                                        modifier = Modifier.background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f), CircleShape).size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Close, "Reject", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // System inventories manager
            Text(
                text = "Primary Products Catalog (${productsList.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                productsList.forEach { p ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Card(
                                modifier = Modifier.size(45.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                AsyncImage(
                                    model = p.getImages().firstOrNull() ?: "",
                                    contentDescription = p.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(p.category, fontSize = 9.sp, color = SoftGrey)
                            }

                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Active", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
