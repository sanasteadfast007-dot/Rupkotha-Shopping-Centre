package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import com.example.ui.theme.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EcommerceViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val isEnglish by viewModel.isEnglish.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6750A4).copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Brand Logo Visual Accent
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "R",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Rupkotha Centre",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isEnglish) "Enter the world of luxury retail" else "বিলাসবহুল রিটেইল জগতে প্রবেশ করুন",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // TextFields
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(if (isEnglish) "Email Address" else "ইমেইল অ্যাড্রেস") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_email_field"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(if (isEnglish) "Password" else "পাসওয়ার্ড") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_password_field"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Forgot password click link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = if (isEnglish) "Forgot Password?" else "পাসওয়ার্ড ভুলে গেছেন?",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.AUTH_FORGOT) }
                )
            }

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Primary Log In control
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = if (isEnglish) "Please fill in all details." else "অনুগ্রহ করে সব তথ্য পূরণ করুন।"
                    } else if (!email.contains("@")) {
                        errorMessage = if (isEnglish) "Invalid email format." else "ইমেইল ফরম্যাট সঠিক নয়।"
                    } else {
                        errorMessage = ""
                        // Open simulated OTP code verification for double MFA protection!
                        viewModel.navigateTo(AppScreen.AUTH_OTP)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("login_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = if (isEnglish) "Log In" else "প্রবেশ করুন",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Register option
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish) "Don't have an account? " else "অ্যাকাউন্ট নেই? ",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Text(
                    text = if (isEnglish) "Sign Up" else "নতুন অ্যাকাউন্ট",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.AUTH_REGISTER) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Divider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                Text(
                    text = if (isEnglish) " OR CONTINUE WITH " else " অথবা লগইন করুন ",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Divider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Multi social logins
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SocialLoginCard(
                    title = "Google",
                    onClick = {
                        // Quick google logins simulation
                        viewModel.loginUser("guest_google@rupkotha.com", "Google Shopper")
                    },
                    modifier = Modifier.weight(1f)
                )

                SocialLoginCard(
                    title = "Facebook",
                    onClick = {
                        // Quick FB logins simulation
                        viewModel.loginUser("guest_fb@rupkotha.com", "Facebook User")
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun SocialLoginCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)),
        modifier = modifier.height(48.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var termsAgreed by remember { mutableStateOf(true) }
    var erMessage by remember { mutableStateOf("") }

    val isEnglish by viewModel.isEnglish.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { viewModel.navigateBack() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(Icons.Default.ArrowBack, "Back")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isEnglish) "Create Account" else "নতুন অ্যাকাউন্ট তৈরি",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (isEnglish) "Join Rupkotha luxury market today" else "আজই রূপকথা প্রিমিয়াম মার্কেটে যোগ দিন",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(if (isEnglish) "Full Name" else "আপনার পূর্ণ নাম") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_name_field"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(if (isEnglish) "Email Address" else "ইমেইল এড্রেস") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_email_field"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(if (isEnglish) "Password" else "পাসওয়ার্ড") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_password_field"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = termsAgreed, onCheckedChange = { termsAgreed = it })
            Text(
                text = if (isEnglish) "I agree on legal terms & licenses." else "আমি ব্যবহারের শর্তাবলী মেনে নিচ্ছি।",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        if (erMessage.isNotEmpty()) {
            Text(
                text = erMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.isBlank() || email.isBlank() || password.isBlank()) {
                    erMessage = if (isEnglish) "Please complete all fields." else "সব ঘর পূরণ করুন।"
                } else if (!termsAgreed) {
                    erMessage = if (isEnglish) "Terms agreement required." else "শর্তাবলি সম্মত হওয়া আবশ্যক।"
                } else {
                    erMessage = ""
                    // Advance to OTP step as simulated security
                    viewModel.navigateTo(AppScreen.AUTH_OTP)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("signup_submit_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = if (isEnglish) "Sign Up Store" else "স্টোর অ্যাকাউন্ট খুলুন",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEnglish) "Already member? " else "পূর্বেই অ্যাকাউন্ট আছে? ",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            Text(
                text = if (isEnglish) "Log In" else "প্রবেশ করুন",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.AUTH_LOGIN) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpVerificationScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    var otpDigit1 by remember { mutableStateOf("") }
    var otpDigit2 by remember { mutableStateOf("") }
    var otpDigit3 by remember { mutableStateOf("") }
    var otpDigit4 by remember { mutableStateOf("") }

    var ticksResend by remember { mutableStateOf(59) }
    val isEnglish by viewModel.isEnglish.collectAsState()

    LaunchedEffect(Unit) {
        while (ticksResend > 0) {
            delay(1000)
            ticksResend--
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { viewModel.navigateBack() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(Icons.Default.ArrowBack, "Back")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "OTP Code MFA 🔐",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isEnglish) "We sent a 4-digit security code to your carrier." else "আপনার মোবাইলে ৪ ডিজিটের একটি সিকিউরিটি কোড প্রেরণ করা হয়েছে।",
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(40.dp))

        // OTP inputs cells row
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OtpValueCell(value = otpDigit1, onValueChange = { if (it.length <= 1) otpDigit1 = it })
            OtpValueCell(value = otpDigit2, onValueChange = { if (it.length <= 1) otpDigit2 = it })
            OtpValueCell(value = otpDigit3, onValueChange = { if (it.length <= 1) otpDigit3 = it })
            OtpValueCell(value = otpDigit4, onValueChange = { if (it.length <= 1) otpDigit4 = it })
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = if (ticksResend > 0) "Resend in $ticksResend s" else (if (isEnglish) "Resend OTP SMS" else "পুনরায় ওটিপি পাঠান"),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (ticksResend > 0) SoftGrey else MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(enabled = ticksResend == 0) {
                ticksResend = 59
            }
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                // Instantly confirm user login
                viewModel.loginUser("sanasteadfast007@gmail.com", "Rupkotha Member")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("otp_confirm_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = if (isEnglish) "Verify Securely" else "ওটিপি মিলান",
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpValueCell(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(12.dp)),
        textStyle = LocalTextStyle.current.copy(
            textAlign = TextAlign.Center,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    viewModel: EcommerceViewModel,
    modifier: Modifier = Modifier
) {
    var emailAddress by remember { mutableStateOf("") }
    var messageConfirm by remember { mutableStateOf("") }
    val isEnglish by viewModel.isEnglish.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { viewModel.navigateBack() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(Icons.Default.ArrowBack, "Back")
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Reset Password 🔮",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isEnglish) "Enter your registered email below to receive instructions." else "পাসওয়ার্ড পুনরায় সেট করার নির্দেশনা পেতে ইমেইলটি নিচে খতিয়ান করুন।",
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = emailAddress,
            onValueChange = { emailAddress = it },
            label = { Text("Registered Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        if (messageConfirm.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = messageConfirm,
                color = MintSuccess,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                if (emailAddress.isNotBlank()) {
                    messageConfirm = if (isEnglish) "We dispatched recovery links to your inbox!" else "আমরা আপনার ইনবক্সে পাসওয়ার্ড পুনরুদ্ধারের লিংক পাঠিয়েছি!"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = if (isEnglish) "Recover Store" else "পুনরুদ্ধার করুন",
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}
