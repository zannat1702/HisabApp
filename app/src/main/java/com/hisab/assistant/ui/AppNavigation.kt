package com.hisab.assistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showVoiceChatDialog by remember { mutableStateOf(false) }
    var isGuest by remember { mutableStateOf(false) }
    var isLoggedIn by remember { mutableStateOf(false) }

    if (!isLoggedIn && !isGuest) {
        OnboardingAndLoginScreen(
            onComplete = { guest ->
                isGuest = guest
                isLoggedIn = true
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showProfileDialog = true }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = "Profile")
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isGuest) "গেস্ট ইউজার" else "আপনার নাম",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "সাবস্ক্রিপশন: ফ্রি প্ল্যান",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { /* অ্যালার্ট লিস্ট */ }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                    }
                    IconButton(onClick = { showVoiceChatDialog = true }) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = "Voice Assistant",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    Pair("হোম", Icons.Default.Home),
                    Pair("আয়", Icons.Default.TrendingUp),
                    Pair("ব্যয়", Icons.Default.ShoppingCart),
                    Pair("লেনদেন", Icons.Default.SwapHoriz),
                    Pair("সেটিংস", Icons.Default.Settings)
                )
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(item.second, contentDescription = item.first) },
                        label = { Text(item.first, fontSize = 11.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> DashboardTab()
                1 -> IncomeTab()
                2 -> ExpenseTab()
                3 -> TransactionTab()
                4 -> SettingsTab()
            }
        }
    }

    // প্রোফাইল ছবিতে চাপ দিলে সেটিংসের তথ্য ও লগআউট পপআপ
    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("প্রোফাইল ও সংরক্ষিত তথ্য") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("পেশা: মাসিক / দৈনিক")
                    Text("আয়ের উৎস: ব্যবসা, ফ্রিল্যান্সিং")
                    Text("বাকির দোকান: রাব্বি স্টোর")
                    Text("সাবস্ক্রিপশন: ফ্রি (আপগ্রেড শীঘ্রই আসছে)")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProfileDialog = false
                        isLoggedIn = false
                        isGuest = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("লগআউট")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text("বন্ধ করুন") }
            }
        )
    }

    // মাঝামাঝিতে চ্যাট ইন্টারফেসের মতো ভয়েস অ্যাসিস্ট্যান্ট মডাল
    if (showVoiceChatDialog) {
        Dialog(onDismissRequest = { showVoiceChatDialog = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("স্মার্ট ভয়েস অ্যাসিস্ট্যান্ট", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "উদাহরণ: \"আজকে রাব্বি স্টোরে ৪০০ টাকা খরচ করে ১৭০ টাকা জমা দিয়েছি\"",
                            modifier = Modifier.padding(12.dp),
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    FloatingActionButton(onClick = { /* ভয়েস টগল */ }) {
                        Icon(Icons.Default.Mic, contentDescription = "Speak")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { showVoiceChatDialog = false }) {
                        Text("সেশন বন্ধ করুন")
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingAndLoginScreen(onComplete: (Boolean) -> Unit) {
    var selectedProfession by remember { mutableStateOf("দৈনিক") }
    var shopName by remember { mutableStateOf("") }
    val shops = remember { mutableStateListOf("রাব্বি স্টোর") }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("হিসাব অ্যাসিস্ট্যান্টে স্বাগতম", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        Text("পেশা নির্বাচন করুন:")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("দৈনিক", "সাপ্তাহিক", "মাসিক").forEach { prof ->
                FilterChip(
                    selected = selectedProfession == prof,
                    onClick = { selectedProfession = prof },
                    label = { Text(prof) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = shopName,
            onValueChange = { shopName = it },
            label = { Text("বাকি দোকানের নাম যোগ করুন") },
            trailingIcon = {
                IconButton(onClick = {
                    if (shopName.isNotBlank()) {
                        shops.add(shopName)
                        shopName = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = "Add") }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = { onComplete(false) }, modifier = Modifier.fillMaxWidth()) {
            Text("Gmail দিয়ে অ্যাকাউন্ট তৈরি ও ব্যাকআপ চালু করুন")
        }
        OutlinedButton(onClick = { onComplete(true) }, modifier = Modifier.fillMaxWidth()) {
            Text("গেস্ট হিসেবে ব্যবহার করুন")
        }
    }
}

@Composable fun DashboardTab() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("হোম ড্যাশবোর্ড (মোট আয়, ব্যয় ও বাকি)") } }
@Composable fun IncomeTab() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("আয়ের হিসাব ও উৎসসমূহ") } }
@Composable fun ExpenseTab() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("ব্যয়ের হিসাব ও খাতসমূহ") } }
@Composable fun TransactionTab() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("দোকানদার ও ব্যক্তিভিত্তিক বাকি লেনদেন") } }
@Composable fun SettingsTab() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("সেটিংস: প্রোফাইল, ভয়েস কমান্ড ও ড্রাইভ ব্যাকআপ") } }
