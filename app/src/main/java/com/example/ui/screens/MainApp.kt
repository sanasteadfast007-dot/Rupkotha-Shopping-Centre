package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EcommerceViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainAppContent(
    viewModel: EcommerceViewModel
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()

    // Determine bottom nav visibility
    val showBottomBar = currentScreen in listOf(
        AppScreen.MAIN_HOME,
        AppScreen.WISHLIST,
        AppScreen.CHAT_BOT,
        AppScreen.ORDERS,
        AppScreen.PROFILE,
        AppScreen.SETTINGS
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars), // Safely pad top notches
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavigationBar(
                    currentScreen = currentScreen,
                    onNavigate = { viewModel.navigateTo(it) },
                    isEnglish = isEnglish
                )
            }
        },
        floatingActionButton = {
            // Floating Support Bot Shortcut helper when on home
            if (currentScreen == AppScreen.MAIN_HOME) {
                FloatingActionButton(
                    onClick = { viewModel.navigateTo(AppScreen.CHAT_BOT) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.Black,
                    shape = CircleShape,
                    modifier = Modifier.testTag("floating_chatbot_trigger")
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Active Support",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Spring animated transition between screen flows
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250))
                },
                label = "ScreenTransitionAnimation"
            ) { screen ->
                when (screen) {
                    AppScreen.SPLASH -> SplashScreen(viewModel = viewModel)
                    AppScreen.ONBOARDING -> OnboardingScreen(viewModel = viewModel)
                    
                    AppScreen.AUTH_LOGIN -> LoginScreen(viewModel = viewModel)
                    AppScreen.AUTH_REGISTER -> SignupScreen(viewModel = viewModel)
                    AppScreen.AUTH_OTP -> OtpVerificationScreen(viewModel = viewModel)
                    AppScreen.AUTH_FORGOT -> ForgotPasswordScreen(viewModel = viewModel)
                    
                    AppScreen.MAIN_HOME -> HomeScreen(viewModel = viewModel)
                    AppScreen.PRODUCT_DETAIL -> ProductDetailsScreen(viewModel = viewModel)
                    AppScreen.WISHLIST -> WishlistScreen(viewModel = viewModel)
                    AppScreen.CART -> CartScreen(viewModel = viewModel)
                    AppScreen.CHECKOUT -> CheckoutScreen(viewModel = viewModel)
                    AppScreen.ORDERS -> OrdersScreen(viewModel = viewModel)
                    AppScreen.NOTIFICATIONS -> NotificationsScreen(viewModel = viewModel)
                    AppScreen.CHAT_BOT -> AIChatSupportScreen(viewModel = viewModel)
                    AppScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                    AppScreen.SELLER_DASHBOARD -> SellerDashboardScreen(viewModel = viewModel)
                    AppScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(viewModel = viewModel)
                    AppScreen.SETTINGS -> SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}

// --- Dynamic Modern Bottom Navigation Bar (Respects navigationBars padding!) ---
@Composable
fun AppBottomNavigationBar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    isEnglish: Boolean
) {
    NavigationBar(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars) // Strict visual safety padding for android gesture pills!
            .testTag("app_bottom_nav_bar"),
        tonalElevation = 8.dp
    ) {
        val navItems = listOf(
            Triple(AppScreen.MAIN_HOME, Icons.Default.Home, if (isEnglish) "Home" else "হোম"),
            Triple(AppScreen.WISHLIST, Icons.Default.Favorite, if (isEnglish) "Wishlist" else "পছন্দ"),
            Triple(AppScreen.CHAT_BOT, Icons.Default.Info, if (isEnglish) "AI Chat" else "চ্যাট"),
            Triple(AppScreen.ORDERS, Icons.Default.List, if (isEnglish) "Orders" else "অর্ডার"),
            Triple(AppScreen.PROFILE, Icons.Default.Person, if (isEnglish) "Profile" else "প্রোফাইল")
        )

        navItems.forEach { (screen, icon, title) ->
            val isSelected = currentScreen == screen || 
                (screen == AppScreen.MAIN_HOME && currentScreen == AppScreen.SETTINGS)
            
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text(title, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.secondary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                ),
                modifier = Modifier.testTag("nav_item_${screen.name.lowercase()}")
            )
        }
    }
}

// --- Beautiful Organic App Launch Splash Screen ---
@Composable
fun SplashScreen(
    viewModel: EcommerceViewModel
) {
    val isEnglish by viewModel.isEnglish.collectAsState()

    LaunchedEffect(Unit) {
        delay(3000) // 3 seconds brand highlight
        viewModel.navigateTo(AppScreen.ONBOARDING)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0C0E)),
        contentAlignment = Alignment.Center
    ) {
        // Deep linear gradient visual
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF6750A4).copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated logo icon container
            Surface(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(26.dp)),
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("R", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Rupkotha",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = if (isEnglish) "Premium Luxury Retail" else "বিলাসবহুল ডিজিটাল রিটেইল",
                fontSize = 12.sp,
                color = Color.Gray,
                letterSpacing = 3.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// --- Interactive 3-Page Onboarding Introduction Slides ---
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    viewModel: EcommerceViewModel
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val isEnglish by viewModel.isEnglish.collectAsState()

    val onboardingSlides = listOf(
        Triple(
            "https://images.unsplash.com/photo-1610030469983-98e550d6193c",
            if (isEnglish) "Heritage Shari Crafts" else "ঐতিহ্যবাহী জামদানি শাড়ি",
            if (isEnglish) "Curated Rajshahi Silk & handloomed Jamdanis, sourced directly from local master looms for absolute premium authenticity." 
            else "সরাসরি মাঠ পর্যায়ের তাঁতি এবং বুনকদের থেকে সংগৃহীত রাজকীয় রেশম এবং সুনিপুণ কারুকার্যখচিত রূপসী জামদানি সংগ্রহ।"
        ),
        Triple(
            "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9",
            if (isEnglish) "Elite Electronics & Gadgets" else "প্রিমিয়াম প্রযুক্তি ও গ্যাজেটস",
            if (isEnglish) "Next-level smartphones, ANC acoustics, high-modulus sports gear, and organic skincare selections in lightspeed deliveries." 
            else "নতুন ডাইমেনশনের ফ্ল্যাগশিপ স্মার্টফোন, পরিবেষ্টিত গোলমাল-বাতিলকারী তীব্র অডিও গেজেটস এবং অনন্য রাজকীয় স্কিনকেয়ার।"
        ),
        Triple(
            "https://images.unsplash.com/photo-1553279768-865429fa0078",
            if (isEnglish) "AI-Powered Shopping Smart" else "এআই অ্যাসিস্ট্যান্ট স্মার্ট শপিং",
            if (isEnglish) "Enjoy personal butler support guides, speech searches, active digital checkouts, and 5-tier simulated delivery trackers." 
            else "মুহূর্তেই আপনার সুবিধামত রূপকথা এআই অ্যাসিস্ট্যান্ট বাটলর থেকে পণ্য সাজেশন, ভয়েস সার্চ এবং সহজে বিকাশে পেমেন্ট করুন।"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0C0E))
    ) {
        // Horizontal swipable sliders
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            val (illust, title, info) = onboardingSlides[page]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    shape = RoundedCornerShape(32.dp)
                ) {
                    AsyncImage(
                        model = illust,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = info,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Stepper dots indicator and Advance link tools
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Page stepper indicators
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == pagerState.currentPage) 16.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(if (index == pagerState.currentPage) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f))
                    )
                }
            }

            // CTA Button
            Button(
                onClick = {
                    if (pagerState.currentPage < 2) {
                        // Swipe next
                        val next = pagerState.currentPage + 1
                        scope.launch {
                            pagerState.animateScrollToPage(next)
                        }
                    } else {
                        // Finish onboarding and launch Store authorizations login screen
                        viewModel.clearStackAndNavigate(AppScreen.AUTH_LOGIN)
                    }
                },
                modifier = Modifier.testTag("onboarding_cta_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (pagerState.currentPage == 2) (if (isEnglish) "Get Started" else "শুরু করুন") else (if (isEnglish) "Next" else "পরবর্তী"),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
