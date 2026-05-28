package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import com.example.ui.theme.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ProductEntity
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EcommerceViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()
    val currentCategory by viewModel.activeCategory.collectAsState()
    val productsList by viewModel.filteredProducts.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val querySuggestions by viewModel.searchSuggestions.collectAsState()
    val isUsd by viewModel.isUsd.collectAsState()

    var isMicListening by remember { mutableStateOf(false) }
    var micWaveScale by remember { mutableStateOf(1f) }

    var isSuggestionsExpanded by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "micAnimation")
    if (isMicListening) {
        val scaleAnim by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mic_scale"
        )
        micWaveScale = scaleAnim
    }

    // Promo banner page simulator auto transitions
    var currentBannerIndex by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            currentBannerIndex = (currentBannerIndex + 1) % 3
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- 1. Custom Hero Header & Welcome Block ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Soft organic gradient behind key header
                    val gradient = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6750A4).copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                    drawRect(brush = gradient)
                }
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Rupkotha ",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
                            color = DeepViolet
                        )
                        Text(
                            text = if (isEnglish) "Shopping" else "শপিং",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal, fontSize = 22.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = if (isEnglish) "PREMIUM MARKETPLACE" else "প্রিমিয়াম অন্বেষণ",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp),
                        color = SoftGrey.copy(alpha = 0.8f)
                    )
                }

                // Currency and Language Toggle Panel
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { viewModel.toggleCurrency() },
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                        ),
                        modifier = Modifier.clip(RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = if (isUsd) "$" else "৳",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    TextButton(
                        onClick = { viewModel.toggleLanguage() },
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                        ),
                        modifier = Modifier.clip(RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = if (isEnglish) "EN" else "বাং",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp
                        )
                    }

                    // Alerts Bell Indicator
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.NOTIFICATIONS) },
                        modifier = Modifier.testTag("notification_bell_button")
                    ) {
                        BadgedBox(
                            badge = { Badge { Text("2") } }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Active Notifications Menu",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // --- 2. Advanced AI Search & Voice Assistant Box ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .zIndex(20f)
        ) {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        viewModel.updateSearchQuery(it)
                        isSuggestionsExpanded = it.isNotEmpty()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input_field"),
                    placeholder = {
                        Text(
                            text = if (isEnglish) "Search with AI smart tags..." else "এআই স্মার্ট অনুসন্ধান...",
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                isMicListening = !isMicListening
                                if (isMicListening) {
                                    // Simulate Voice Search AI Input after delay
                                    scope.launch {
                                        delay(3000)
                                        viewModel.updateSearchQuery("Jamdani Saree")
                                        isMicListening = false
                                        isSuggestionsExpanded = true
                                    }
                                }
                            },
                            modifier = Modifier.testTag("ai_mic_voice_search")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(36.dp)
                            ) {
                                if (isMicListening) {
                                    Box(
                                        modifier = Modifier
                                            .size((28 * micWaveScale).dp)
                                            .background(
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                                shape = CircleShape
                                            )
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "AI Voice Search Assistant",
                                    tint = if (isMicListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                    ),
                    singleLine = true
                )

                // Dynamic AI Suggestions Dropdown Overlay
                AnimatedVisibility(
                    visible = isSuggestionsExpanded && querySuggestions.isNotEmpty(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Smart AI Icon",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "AI SMART SUGGESTIONS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                TextButton(onClick = { isSuggestionsExpanded = false }) {
                                    Text("Dismiss", fontSize = 11.sp)
                                }
                            }
                            Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
                            querySuggestions.forEach { suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.updateSearchQuery(
                                                suggestion
                                                    .replace("best ", "")
                                                    .replace(" deals", "")
                                                    .replace("premium ", "")
                                                    .replace(" collections", "")
                                            )
                                            isSuggestionsExpanded = false
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Suggestion item icon",
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = suggestion,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Voice Search Listening Overlay Notification
        AnimatedVisibility(visible = isMicListening) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isEnglish) "Listening to voice input... Say \"Heritage Saree\"" else "ভয়েস শুনছি... \"হেরিটেজ শাড়ি\" বলুন",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // --- Core Scrollable Layout ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp) // Offset for bottom navigation bar safety area
        ) {
            // --- 3. Premium Hand-Drawn Hero Promo Banners ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(130.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary
                            )
                        )
                    )
            ) {
                // Background visual simulation
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                )

                AnimatedContent(
                    targetState = currentBannerIndex,
                    transitionSpec = {
                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width } + fadeOut()
                    },
                    label = "bannerSlideAnimation"
                ) { index ->
                    when (index) {
                        0 -> PromoBannerItem(
                            title = if (isEnglish) "20% OFF ALL HERITAGE" else "হেরিটেজ আইটেমে ২০% ছাড়",
                            tagline = if (isEnglish) "Traditional Jamdani & Silk Sarees premium edit." else "ঐতিহ্যবাহী জামদানি এবং সিল্ক শাড়ি সংগ্রহ।",
                            promoCode = "RUPKOTHA20",
                            illustrationUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c"
                        )
                        1 -> PromoBannerItem(
                            title = if (isEnglish) "AURA PREMIUM SOUND" else "আউরা প্রিমিয়াম সাউন্ড",
                            tagline = if (isEnglish) "Immersive Active Noise Cancellation acoustics." else "প্রিমিয়াম পরিবেষ্টিত গোলমাল-বাতিলকারী অডিও।",
                            promoCode = "FREESHIP",
                            illustrationUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df"
                        )
                        else -> PromoBannerItem(
                            title = if (isEnglish) "BOOST LOYAL REWARDS!" else "লয়ালটি রিওয়ার্ড দ্বিগুণ!",
                            tagline = if (isEnglish) "Earn 5x loyalty points on checkout checkins." else "প্রতিটি ক্রয়ে ৫ গুণ লয়ালটি পয়েন্ট অর্জন করুন।",
                            promoCode = "RAMADAN50",
                            illustrationUrl = "https://images.unsplash.com/photo-1608248597481-496100c80836"
                        )
                    }
                }

                // Banner Dots indicator
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == currentBannerIndex) 12.dp else 6.dp, 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == currentBannerIndex) MaterialTheme.colorScheme.primary else Color.White.copy(
                                        alpha = 0.5f
                                    )
                                )
                        )
                    }
                }
            }

            // --- 4. Curated Micro Category Section Scroll ---
            CategorySelectionRow(
                isEnglish = isEnglish,
                activeCategory = currentCategory,
                onCategorySelected = { viewModel.selectCategory(it) }
            )

            // --- 5. High Tension Flash Sale Module (With real countdown timer!) ---
            FlashSaleCounterSection(
                isEnglish = isEnglish,
                viewModel = viewModel,
                allProducts = allProducts
            )

            // --- 6. Trending Catalog Grid List ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish) "Trending Collection" else "ট্রেন্ডিং কালেকশন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isEnglish) "Explore All" else "সব দেখুন",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { viewModel.selectCategory("All") }
                )
            }

            if (productsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Empty",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isEnglish) "No matching products found." else "কোনো পণ্য খুঁজে পাওয়া যায়নি।",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                // Since this sits within verticalScroll, we can list items in staggered layout chunks or a beautiful loop
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Let's print out in double column cards
                    val chunked = productsList.chunked(2)
                    chunked.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            pair.forEach { product ->
                                Box(modifier = Modifier.weight(1f)) {
                                    ProductGridCard(
                                        product = product,
                                        isEnglish = isEnglish,
                                        viewModel = viewModel
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Promo Banner Sub-Component ---
@Composable
fun PromoBannerItem(
    title: String,
    tagline: String,
    promoCode: String,
    illustrationUrl: String
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.2f)) {
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "HOT OFFER",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tagline,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Use Code: $promoCode",
                color = GoldSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Card(
            modifier = Modifier
                .size(80.dp)
                .weight(0.8f),
            shape = RoundedCornerShape(16.dp)
        ) {
            AsyncImage(
                model = illustrationUrl,
                contentDescription = "Promo Illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// --- Categories Horizontal Selection ---
@Composable
fun CategorySelectionRow(
    isEnglish: Boolean,
    activeCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf(
        "All" to "সবগুলা",
        "Fashion" to "ফ্যাশন",
        "Electronics" to "ইলেকট্রনিক্স",
        "Grocery" to "মুদি বাজার",
        "Beauty" to "সৌন্দর্য",
        "Home & Living" to "গৃহস্থালী",
        "Sports" to "খেলাধুলা",
        "Mobile Accessories" to "অনুষঙ্গ"
    )

    Column(
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        PaddingValues(horizontal = 16.dp)
        Text(
            text = if (isEnglish) "Premium Categories" else "প্রিমিয়াম ক্যাটাগরি",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            color = MaterialTheme.colorScheme.onBackground
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories) { (eng, bng) ->
                val label = if (isEnglish) eng else bng
                val isSelected = activeCategory.equals(eng, ignoreCase = true)

                Card(
                    onClick = { onCategorySelected(eng) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary 
                                         else MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                    ),
                    modifier = Modifier.testTag("category_bubble_$eng")
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary 
                                else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

// --- Countdown Flash Sale Container ---
@Composable
fun FlashSaleCounterSection(
    isEnglish: Boolean,
    viewModel: EcommerceViewModel,
    allProducts: List<ProductEntity>
) {
    var ticksSeconds by remember { mutableStateOf(14400) } // 4 Hours countdown timer
    LaunchedEffect(Unit) {
        while (ticksSeconds > 0) {
            delay(1000)
            ticksSeconds--
        }
    }

    val hrs = ticksSeconds / 3600
    val mins = (ticksSeconds % 3600) / 60
    val secs = ticksSeconds % 60
    val countdownString = String.format("%02d : %02d : %02d", hrs, mins, secs)

    val flashSaleProducts = allProducts.filter { it.isFlashSale }

    if (flashSaleProducts.isNotEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(CoralFlash, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "FLASH SALE",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = countdownString,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = CoralFlash
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Flash Icon",
                        tint = CoralFlash
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(flashSaleProducts) { product ->
                        Card(
                            onClick = { viewModel.selectProduct(product) },
                            modifier = Modifier
                                .width(130.dp)
                                .height(210.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                ) {
                                    AsyncImage(
                                        model = product.getImages().firstOrNull() ?: "",
                                        contentDescription = product.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    // Discount Bubble
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp)
                                            .background(CoralFlash, RoundedCornerShape(5.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "-${product.discountPercentage.toInt()}%",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = product.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = product.category,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = viewModel.formatPrice(product.price),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Classic Curved Product Grid Card ---
@Composable
fun ProductGridCard(
    product: ProductEntity,
    isEnglish: Boolean,
    viewModel: EcommerceViewModel
) {
    Card(
        onClick = { viewModel.selectProduct(product) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                AsyncImage(
                    model = product.getImages().firstOrNull() ?: "",
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Rating overlay
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.6f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating Star",
                            tint = GoldPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = product.rating.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Quick Wishlist toggle
                var isWishlisted by remember { mutableStateOf(false) }
                val wishlistItems by viewModel.wishlistItems.collectAsState(initial = emptyList())
                isWishlisted = wishlistItems.any { it.productId == product.id }

                IconButton(
                    onClick = { viewModel.toggleWishlist(product.id) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Add to Wishlist",
                        tint = if (isWishlisted) RoseAccent else Color.DarkGray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.category,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = viewModel.formatPrice(product.price),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = {
                            viewModel.addToCart(
                                productId = product.id,
                                size = product.getSizes().firstOrNull() ?: "Free Size",
                                color = product.getColors().firstOrNull() ?: "#6750A4"
                            )
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                            .size(32.dp)
                            .testTag("add_to_cart_quick_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Quick Add to Cart",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
