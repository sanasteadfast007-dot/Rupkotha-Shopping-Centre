package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import com.example.ui.theme.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ProductEntity
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EcommerceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val selectedProduct by viewModel.selectedProduct.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()
    val isUsd by viewModel.isUsd.collectAsState()

    val product = selectedProduct ?: return

    var selectedImage by remember { mutableStateOf(product.getImages().firstOrNull() ?: "") }
    var selectedSize by remember { mutableStateOf(product.getSizes().firstOrNull() ?: "Standard") }
    var selectedHexColor by remember { mutableStateOf(product.getColors().firstOrNull() ?: "#6750A4") }
    var purchaseQty by remember { mutableStateOf(1) }

    var isZoomed by remember { mutableStateOf(false) }
    val imageScale by animateFloatAsState(if (isZoomed) 1.6f else 1f, label = "imageScaleAnimation")

    val finalPrice = product.price * (1.0 - (product.discountPercentage / 100.0))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Custom interactive top header (Wishlist / Back links)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("details_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Return to Home",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            Text(
                text = if (isEnglish) "Product Details" else "পণ্য বিবরণী",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            // Direct Cart Shortcut
            IconButton(onClick = { viewModel.navigateTo(AppScreen.CART) }) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Bag",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Core details layout scroll container
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // --- 1. Product Zoom Canvas Image Frame ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                    .clickable { isZoomed = !isZoomed },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = selectedImage,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = imageScale,
                            scaleY = imageScale
                        )
                )

                // FlashSale discount badge
                if (product.discountPercentage > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = CoralFlash
                    ) {
                        Text(
                            text = "-${product.discountPercentage.toInt()}% OFF",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Double click hint
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Tap to Zoom" else "ট্যাপ করে বড় করুন",
                        color = Color.White,
                        fontSize = 10.sp
                    )
                }
            }

            // --- 2. Multiple Images Thumbnails row ---
            val images = product.getImages()
            if (images.size > 1) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(images) { imgUrl ->
                        val isMatched = selectedImage == imgUrl
                        Card(
                            onClick = { selectedImage = imgUrl },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                2.dp,
                                if (isMatched) MaterialTheme.colorScheme.primary else Color.Transparent
                            ),
                            modifier = Modifier.size(60.dp)
                        ) {
                            AsyncImage(
                                model = imgUrl,
                                contentDescription = "Saree thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            // --- 3. Name, Category, Stock rating block ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    // Stock status
                    val stockColor = when (product.stockStatus) {
                        "IN_STOCK" -> MintSuccess
                        "LOW_STOCK" -> CoralFlash
                        else -> MaterialTheme.colorScheme.error
                    }
                    val stockText = when (product.stockStatus) {
                        "IN_STOCK" -> if (isEnglish) "In Stock" else "স্টকে আছে"
                        "LOW_STOCK" -> if (isEnglish) "Low Stock" else "সীমিত স্টক"
                        else -> if (isEnglish) "Out of Stock" else "স্টক শেষ"
                    }

                    Box(
                        modifier = Modifier
                            .background(stockColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stockText,
                            fontSize = 11.sp,
                            color = stockColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Ratings and reviews counts
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Star review count",
                        tint = GoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${product.rating}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEnglish) "(${product.reviewsCount} customer reviews)" else "(${product.reviewsCount} জন ক্রেতার মতামত)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }

                // Dynamic pricing converted row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    Text(
                        text = viewModel.formatPrice(finalPrice),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (product.discountPercentage > 0) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = viewModel.formatPrice(product.price),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- 4. Interactive Attributes choice ---
                // Colors select list
                val colors = product.getColors()
                if (colors.isNotEmpty()) {
                    Text(
                        text = if (isEnglish) "Select Color" else "রং নির্বাচন করুন",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        colors.forEach { hex ->
                            val colorValue = try {
                                Color(android.graphics.Color.parseColor(hex))
                            } catch (e: Exception) {
                                MaterialTheme.colorScheme.primary
                            }
                            val isChosen = selectedHexColor == hex
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colorValue)
                                    .border(
                                        width = 3.dp,
                                        color = if (isChosen) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedHexColor = hex }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Apparel sizes select list
                val sizes = product.getSizes()
                if (sizes.isNotEmpty()) {
                    Text(
                        text = if (isEnglish) "Select Size" else "সাইজ চয়ন করুন",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        sizes.forEach { sz ->
                            val isChosen = selectedSize == sz
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedSize = sz },
                                border = BorderStroke(
                                    1.dp,
                                    if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                                ),
                                color = if (isChosen) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                            ) {
                                Text(
                                    text = sz,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isChosen) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // --- 5. Descriptions details ---
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isEnglish) "Description" else "পণ্যের বিবরণ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.description,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )

                // Quantity selector
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEnglish) "Quantity:" else "পরিমাণ:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(4.dp)
                    ) {
                        IconButton(
                            onClick = { if (purchaseQty > 1) purchaseQty-- },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("-", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = purchaseQty.toString(),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        IconButton(
                            onClick = { purchaseQty++ },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, "More")
                        }
                    }
                }
            }
        }

        // --- Bottom action triggers dock panel ---
        Surface(
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Add to Cart
                Button(
                    onClick = {
                        viewModel.addToCart(
                            productId = product.id,
                            size = selectedSize,
                            color = selectedHexColor,
                            quantity = purchaseQty
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("add_to_cart_detailed_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(12.dp)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Bag Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEnglish) "Add to Cart" else "কার্টে যুক্ত করুন",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Buy Now
                Button(
                    onClick = {
                        viewModel.addToCart(
                            productId = product.id,
                            size = selectedSize,
                            color = selectedHexColor,
                            quantity = purchaseQty
                        )
                        viewModel.navigateTo(AppScreen.CART)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("buy_now_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (isEnglish) "Buy Now" else "সব কিনুন",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}
