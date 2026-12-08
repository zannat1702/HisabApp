package com.hisab.assistant.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.*

data class UiEntry(
    val id: Int,
    val type: String, // "INCOME", "EXPENSE", "TRANSACTION"
    val title: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val dueAmount: Double,
    val note: String,
    val dateMillis: Long
)

data class PartyDueItem(
    val name: String,
    val kind: String, // "দোকানদার" বা "লেনদেন"
    val totalDue: Double
)

private fun formatDateBn(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showVoiceChatDialog by remember { mutableStateOf(false) }
    var isGuest by remember { mutableStateOf(false) }
    var isLoggedIn by remember { mutableStateOf(false) }

    var userName by remember { mutableStateOf("আপনার নাম") }
    var selectedProfession by remember { mutableStateOf("দৈনিক") }
    var wakeCommand by remember { mutableStateOf("হিসাব চালু করো") }
    var sleepCommand by remember { mutableStateOf("হিসাব বন্ধ করো") }

    val incomeSources = remember { mutableStateListOf("ব্যবসা", "ফ্রিল্যান্সিং", "বেতন", "অন্যান্য") }
    val expenseCategories = remember { mutableStateListOf("খাবার", "যাতায়াত", "বাজার", "বাড়ি ভাড়া", "বিল") }
    val partyList = remember {
        mutableStateListOf(
            PartyDueItem("রাব্বি স্টোর", "দোকানদার", 0.0),
            PartyDueItem("করিম ভাই", "লেনদেন", 0.0)
        )
    }

    val entries = remember { mutableStateListOf<UiEntry>() }
    var nextId by remember { mutableIntStateOf(1) }

    fun addIncome(source: String, amount: Double, note: String) {
        if (source.isBlank() || amount <= 0.0) return
        entries.add(
            0,
            UiEntry(
                id = nextId++,
                type = "INCOME",
                title = source.trim(),
                totalAmount = amount,
                paidAmount = amount,
                dueAmount = 0.0,
                note = note.trim(),
                dateMillis = System.currentTimeMillis()
            )
        )
    }

    fun addExpense(category: String, amount: Double, note: String) {
        if (category.isBlank() || amount <= 0.0) return
        entries.add(
            0,
            UiEntry(
                id = nextId++,
                type = "EXPENSE",
                title = category.trim(),
                totalAmount = amount,
                paidAmount = amount,
                dueAmount = 0.0,
                note = note.trim(),
                dateMillis = System.currentTimeMillis()
            )
        )
    }

    fun addTransaction(partyName: String, totalCost: Double, paid: Double, note: String) {
        if (partyName.isBlank() || totalCost <= 0.0) return
        val safePaid = paid.coerceAtLeast(0.0)
        val deltaDue = totalCost - safePaid

        val idx = partyList.indexOfFirst { it.name.equals(partyName.trim(), ignoreCase = true) }
        if (idx >= 0) {
            val current = partyList[idx]
            val updatedDue = (current.totalDue + deltaDue).coerceAtLeast(0.0)
            partyList[idx] = current.copy(totalDue = updatedDue)
        } else {
            partyList.add(
                PartyDueItem(
                    name = partyName.trim(),
                    kind = "দোকানদার",
                    totalDue = deltaDue.coerceAtLeast(0.0)
                )
            )
        }

        val currentTotalDueAfter = partyList.firstOrNull {
            it.name.equals(partyName.trim(), ignoreCase = true)
        }?.totalDue ?: deltaDue.coerceAtLeast(0.0)

        entries.add(
            0,
            UiEntry(
                id = nextId++,
                type = "TRANSACTION",
                title = partyName.trim(),
                totalAmount = totalCost,
                paidAmount = safePaid,
                dueAmount = deltaDue.coerceAtLeast(0.0),
                note = if (note.isNotBlank()) note.trim() else "মোট বাকি: ${currentTotalDueAfter.toInt()} টাকা",
                dateMillis = System.currentTimeMillis()
            )
        )
    }

    if (!isLoggedIn && !isGuest) {
        LocalAccountScreen(
            initialSources = incomeSources,
            initialExpenses = expenseCategories,
            initialParties = partyList,
            onCreateAccount = { name, profession ->
                userName = if (name.isNotBlank()) name.trim() else "ব্যবহারকারী"
                selectedProfession = profession
                isGuest = false
                isLoggedIn = true
            },
            onGuestMode = {
                userName = "গেস্ট ইউজার"
                isGuest = true
                isLoggedIn = false
            }
        )
        return
    }

    val totalIncome = entries.filter { it.type == "INCOME" }.sumOf { it.totalAmount }
    val totalExpense = entries.filter { it.type == "EXPENSE" }.sumOf { it.totalAmount }
    val totalPartyDue = partyList.sumOf { it.totalDue }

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
                                text = userName,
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
                    IconButton(onClick = { selectedTab = 3 }) {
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
                0 -> DashboardTab(
                    userName = userName,
                    profession = selectedProfession,
                    totalIncome = totalIncome,
                    totalExpense = totalExpense,
                    totalPartyDue = totalPartyDue,
                    recentEntries = entries.take(10),
                    onOpenVoice = { showVoiceChatDialog = true }
                )
                1 -> IncomeTab(
                    sources = incomeSources,
                    incomeEntries = entries.filter { it.type == "INCOME" },
                    onAddSource = { newSrc ->
                        if (newSrc.isNotBlank() && !incomeSources.contains(newSrc.trim())) {
                            incomeSources.add(newSrc.trim())
                        }
                    },
                    onSaveIncome = { src, amt, note -> addIncome(src, amt, note) }
                )
                2 -> ExpenseTab(
                    categories = expenseCategories,
                    expenseEntries = entries.filter { it.type == "EXPENSE" },
                    onAddCategory = { newCat ->
                        if (newCat.isNotBlank() && !expenseCategories.contains(newCat.trim())) {
                            expenseCategories.add(newCat.trim())
                        }
                    },
                    onSaveExpense = { cat, amt, note -> addExpense(cat, amt, note) }
                )
                3 -> TransactionTab(
                    parties = partyList,
                    txEntries = entries.filter { it.type == "TRANSACTION" },
                    onSaveTransaction = { party, total, paid, note ->
                        addTransaction(party, total, paid, note)
                    }
                )
                4 -> SettingsTab(
                    userName = userName,
                    profession = selectedProfession,
                    wakeCommand = wakeCommand,
                    sleepCommand = sleepCommand,
                    incomeSources = incomeSources,
                    expenseCategories = expenseCategories,
                    parties = partyList,
                    onUpdateProfile = { name, prof, wake, sleep ->
                        if (name.isNotBlank()) userName = name.trim()
                        selectedProfession = prof
                        if (wake.isNotBlank()) wakeCommand = wake.trim()
                        if (sleep.isNotBlank()) sleepCommand = sleep.trim()
                    },
                    onAddIncomeSource = { if (it.isNotBlank()) incomeSources.add(it.trim()) },
                    onRemoveIncomeSource = { incomeSources.remove(it) },
                    onAddExpenseCategory = { if (it.isNotBlank()) expenseCategories.add(it.trim()) },
                    onRemoveExpenseCategory = { expenseCategories.remove(it) },
                    onAddParty = { name, kind ->
                        if (name.isNotBlank()) partyList.add(PartyDueItem(name.trim(), kind, 0.0))
                    },
                    onRemoveParty = { partyList.remove(it) }
                )
            }
        }
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("প্রোফাইল ও সংরক্ষিত তথ্য") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("নাম: $userName")
                    Text("পেশা: $selectedProfession")
                    Text("আয়ের উৎস: ${incomeSources.joinToString(", ")}")
                    Text("ব্যয়ের খাত: ${expenseCategories.joinToString(", ")}")
                    Text("দোকান ও লেনদেন: ${partyList.joinToString(", ") { "${it.name} (বাকি ${it.totalDue.toInt()}৳)" }}")
                    Text("সাবস্ক্রিপশন: ফ্রি প্ল্যান (পেইড আপগ্রেড পরে যুক্ত হবে)")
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

    if (showVoiceChatDialog) {
        VoiceSessionDialog(
            wakeCommand = wakeCommand,
            sleepCommand = sleepCommand,
            knownIncomeSources = incomeSources,
            knownExpenseCategories = expenseCategories,
            knownParties = partyList.map { it.name },
            onDismiss = { showVoiceChatDialog = false },
            onApplyIncome = { source, amount, rawText ->
                addIncome(source, amount, "ভয়েস: $rawText")
            },
            onApplyExpense = { category, amount, rawText ->
                addExpense(category, amount, "ভয়েস: $rawText")
            },
            onApplyVoiceTransaction = { party, total, paid ->
                addTransaction(party, total, paid, "ভয়েস অ্যাসিস্ট্যান্ট থেকে সংরক্ষিত")
            }
        )
    }
}

@Composable
fun LocalAccountScreen(
    initialSources: MutableList<String>,
    initialExpenses: MutableList<String>,
    initialParties: MutableList<PartyDueItem>,
    onCreateAccount: (name: String, profession: String) -> Unit,
    onGuestMode: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedProfession by remember { mutableStateOf("দৈনিক") }
    var customSource by remember { mutableStateOf("") }
    var customExpense by remember { mutableStateOf("") }
    var shopName by remember { mutableStateOf("") }
    var personName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("হিসাব অ্যাসিস্ট্যান্টে স্বাগতম", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("শুরু করার আগে আপনার তথ্য সেট করুন অথবা গেস্ট হিসেবে চালু করুন।", fontSize = 13.sp)
        }

        item {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("আপনার নাম") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("পেশা সিলেক্ট করুন:", fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("দৈনিক", "সাপ্তাহিক", "মাসিক").forEach { prof ->
                    FilterChip(
                        selected = selectedProfession == prof,
                        onClick = { selectedProfession = prof },
                        label = { Text(prof) }
                    )
                }
            }
        }

        item {
            Text("আয়ের উৎস নির্বাচন বা যোগ করুন:", fontWeight = FontWeight.Medium)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customSource,
                    onValueChange = { customSource = it },
                    label = { Text("নতুন আয়ের উৎস") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (customSource.isNotBlank() && !initialSources.contains(customSource.trim())) {
                        initialSources.add(customSource.trim())
                        customSource = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = "Add Source") }
            }
            Text("বর্তমান উৎস: ${initialSources.joinToString(", ")}", fontSize = 12.sp)
        }

        item {
            Text("ব্যয়ের খাতসমূহ:", fontWeight = FontWeight.Medium)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customExpense,
                    onValueChange = { customExpense = it },
                    label = { Text("নতুন ব্যয়ের খাত") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (customExpense.isNotBlank() && !initialExpenses.contains(customExpense.trim())) {
                        initialExpenses.add(customExpense.trim())
                        customExpense = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = "Add Expense") }
            }
            Text("বর্তমান খাত: ${initialExpenses.joinToString(", ")}", fontSize = 12.sp)
        }

        item {
            OutlinedTextField(
                value = shopName,
                onValueChange = { shopName = it },
                label = { Text("বাকি করেন এমন দোকানের নাম (যেমন: রাব্বি স্টোর)") },
                trailingIcon = {
                    IconButton(onClick = {
                        if (shopName.isNotBlank()) {
                            initialParties.add(PartyDueItem(shopName.trim(), "দোকানদার", 0.0))
                            shopName = ""
                        }
                    }) { Icon(Icons.Default.Add, contentDescription = "Add Shop") }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = personName,
                onValueChange = { personName = it },
                label = { Text("যাদের সাথে লেনদেন আছে তাদের নাম") },
                trailingIcon = {
                    IconButton(onClick = {
                        if (personName.isNotBlank()) {
                            initialParties.add(PartyDueItem(personName.trim(), "লেনদেন", 0.0))
                            personName = ""
                        }
                    }) { Icon(Icons.Default.Add, contentDescription = "Add Person") }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { onCreateAccount(name, selectedProfession) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("অ্যাকাউন্ট তৈরি করুন")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onGuestMode,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("গেস্ট হিসেবে ব্যবহার করুন")
            }
        }
    }
}

@Composable
fun DashboardTab(
    userName: String,
    profession: String,
    totalIncome: Double,
    totalExpense: Double,
    totalPartyDue: Double,
    recentEntries: List<UiEntry>,
    onOpenVoice: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("স্বাগতম, $userName ($profession)", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryCard("মোট আয়", "${totalIncome.toInt()} ৳", Modifier.weight(1f))
                SummaryCard("মোট ব্যয়", "${totalExpense.toInt()} ৳", Modifier.weight(1f))
            }
        }

        item {
            SummaryCard("মোট বাকি (দোকান ও লেনদেন)", "${totalPartyDue.toInt()} ৳", Modifier.fillMaxWidth())
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenVoice() },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("ভয়েস দিয়ে দ্রুত হিসাব লিখতে এখানে চাপুন", fontWeight = FontWeight.Medium)
                }
            }
        }

        item {
            Text("সাম্প্রতিক হিসাবসমূহ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        if (recentEntries.isEmpty()) {
            item { Text("এখনও কোনো হিসাব যোগ করা হয়নি।", fontSize = 13.sp) }
        } else {
            items(recentEntries) { item ->
                EntryRowCard(item)
            }
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeTab(
    sources: List<String>,
    incomeEntries: List<UiEntry>,
    onAddSource: (String) -> Unit,
    onSaveIncome: (source: String, amount: Double, note: String) -> Unit
) {
    var selectedSource by remember { mutableStateOf(sources.firstOrNull() ?: "ব্যবসা") }
    var newSource by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("আয়ের হিসাব", fontSize = 20.sp, fontWeight = FontWeight.Bold) }

        item {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedSource,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("আয়ের উৎস") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    sources.forEach { src ->
                        DropdownMenuItem(
                            text = { Text(src) },
                            onClick = {
                                selectedSource = src
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newSource,
                    onValueChange = { newSource = it },
                    label = { Text("নতুন উৎস যুক্ত করুন") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (newSource.isNotBlank()) {
                        onAddSource(newSource)
                        selectedSource = newSource.trim()
                        newSource = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = "Add Source") }
            }
        }

        item {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("আয়ের পরিমাণ (টাকা)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("নোট (ঐচ্ছিক)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        onSaveIncome(selectedSource, amt, noteText)
                        amountText = ""
                        noteText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("আয় সংরক্ষণ করুন") }
        }

        items(incomeEntries) { EntryRowCard(it) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTab(
    categories: List<String>,
    expenseEntries: List<UiEntry>,
    onAddCategory: (String) -> Unit,
    onSaveExpense: (category: String, amount: Double, note: String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull() ?: "খাবার") }
    var newCategory by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("ব্যয়ের হিসাব", fontSize = 20.sp, fontWeight = FontWeight.Bold) }

        item {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("ব্যয়ের খাত") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                selectedCategory = cat
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newCategory,
                    onValueChange = { newCategory = it },
                    label = { Text("নতুন ব্যয়ের খাত") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (newCategory.isNotBlank()) {
                        onAddCategory(newCategory)
                        selectedCategory = newCategory.trim()
                        newCategory = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = "Add Category") }
            }
        }

        item {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("ব্যয়ের পরিমাণ (টাকা)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("নোট (ঐচ্ছিক)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        onSaveExpense(selectedCategory, amt, noteText)
                        amountText = ""
                        noteText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("ব্যয় সংরক্ষণ করুন") }
        }

        items(expenseEntries) { EntryRowCard(it) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionTab(
    parties: List<PartyDueItem>,
    txEntries: List<UiEntry>,
    onSaveTransaction: (party: String, totalCost: Double, paid: Double, note: String) -> Unit
) {
    var selectedParty by remember { mutableStateOf(parties.firstOrNull()?.name ?: "রাব্বি স্টোর") }
    var expanded by remember { mutableStateOf(false) }
    var totalCostText by remember { mutableStateOf("") }
    var paidText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    val previewTotal = totalCostText.toDoubleOrNull() ?: 0.0
    val previewPaid = paidText.toDoubleOrNull() ?: 0.0
    val previewDue = (previewTotal - previewPaid).coerceAtLeast(0.0)
    val currentPartyDue = parties.firstOrNull { it.name == selectedParty }?.totalDue ?: 0.0
    val updatedTotalDue = (currentPartyDue + (previewTotal - previewPaid)).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("বাকি ও লেনদেনের হিসাব", fontSize = 20.sp, fontWeight = FontWeight.Bold) }

        item {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedParty,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("দোকানদার / লেনদেনের নাম") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    parties.forEach { p ->
                        DropdownMenuItem(
                            text = { Text("${p.name} (মোট বাকি: ${p.totalDue.toInt()} ৳)") },
                            onClick = {
                                selectedParty = p.name
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = totalCostText,
                onValueChange = { totalCostText = it },
                label = { Text("মোট খরচ / লেনদেন (টাকা)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = paidText,
                onValueChange = { paidText = it },
                label = { Text("জমা দিয়েছেন (টাকা)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("বিবরণ / নোট") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("আজকের বাকি: ${previewDue.toInt()} ৳")
                    Text("পূর্বের বাকি: ${currentPartyDue.toInt()} ৳")
                    Text("নতুন মোট বাকি: ${updatedTotalDue.toInt()} ৳", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (previewTotal > 0.0) {
                        onSaveTransaction(selectedParty, previewTotal, previewPaid, noteText)
                        totalCostText = ""
                        paidText = ""
                        noteText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("লেনদেন সংরক্ষণ করুন") }
        }

        items(txEntries) { EntryRowCard(it) }
    }
}

@Composable
fun SettingsTab(
    userName: String,
    profession: String,
    wakeCommand: String,
    sleepCommand: String,
    incomeSources: List<String>,
    expenseCategories: List<String>,
    parties: List<PartyDueItem>,
    onUpdateProfile: (name: String, profession: String, wake: String, sleep: String) -> Unit,
    onAddIncomeSource: (String) -> Unit,
    onRemoveIncomeSource: (String) -> Unit,
    onAddExpenseCategory: (String) -> Unit,
    onRemoveExpenseCategory: (String) -> Unit,
    onAddParty: (name: String, kind: String) -> Unit,
    onRemoveParty: (PartyDueItem) -> Unit
) {
    var editName by remember(userName) { mutableStateOf(userName) }
    var editProfession by remember(profession) { mutableStateOf(profession) }
    var editWake by remember(wakeCommand) { mutableStateOf(wakeCommand) }
    var editSleep by remember(sleepCommand) { mutableStateOf(sleepCommand) }

    var newSrc by remember { mutableStateOf("") }
    var newCat by remember { mutableStateOf("") }
    var newPartyName by remember { mutableStateOf("") }
    var newPartyKind by remember { mutableStateOf("দোকানদার") }
    var savedMsg by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("সেটিংস", fontSize = 20.sp, fontWeight = FontWeight.Bold) }

        item {
            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text("নাম") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("পেশা:")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("দৈনিক", "সাপ্তাহিক", "মাসিক").forEach { prof ->
                    FilterChip(
                        selected = editProfession == prof,
                        onClick = { editProfession = prof },
                        label = { Text(prof) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = editWake,
                onValueChange = { editWake = it },
                label = { Text("ভয়েস চালু করার কমান্ড") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = editSleep,
                onValueChange = { editSleep = it },
                label = { Text("ভয়েস বন্ধ করার কমান্ড") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    onUpdateProfile(editName, editProfession, editWake, editSleep)
                    savedMsg = "সেটিংস সংরক্ষিত হয়েছে!"
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("প্রোফাইল ও ভয়েস কমান্ড সেভ করুন") }
            if (savedMsg.isNotEmpty()) {
                Text(savedMsg, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
            }
        }

        item {
            Text("আয়ের উৎসসমূহ", fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newSrc,
                    onValueChange = { newSrc = it },
                    label = { Text("নতুন আয়ের উৎস") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (newSrc.isNotBlank()) {
                        onAddIncomeSource(newSrc)
                        newSrc = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = null) }
            }
            incomeSources.forEach { src ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(src)
                    IconButton(onClick = { onRemoveIncomeSource(src) }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                }
            }
        }

        item {
            Text("ব্যয়ের খাতসমূহ", fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newCat,
                    onValueChange = { newCat = it },
                    label = { Text("নতুন ব্যয়ের খাত") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (newCat.isNotBlank()) {
                        onAddExpenseCategory(newCat)
                        newCat = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = null) }
            }
            expenseCategories.forEach { cat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(cat)
                    IconButton(onClick = { onRemoveExpenseCategory(cat) }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                }
            }
        }

        item {
            Text("দোকানদার ও লেনদেনের তালিকা", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("দোকানদার", "লেনদেন").forEach { kind ->
                    FilterChip(
                        selected = newPartyKind == kind,
                        onClick = { newPartyKind = kind },
                        label = { Text(kind) }
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newPartyName,
                    onValueChange = { newPartyName = it },
                    label = { Text("নাম যোগ করুন") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (newPartyName.isNotBlank()) {
                        onAddParty(newPartyName, newPartyKind)
                        newPartyName = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = null) }
            }
            parties.forEach { p ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${p.name} (${p.kind}) — বাকি: ${p.totalDue.toInt()} ৳")
                    IconButton(onClick = { onRemoveParty(p) }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceSessionDialog(
    wakeCommand: String,
    sleepCommand: String,
    knownIncomeSources: List<String>,
    knownExpenseCategories: List<String>,
    knownParties: List<String>,
    onDismiss: () -> Unit,
    onApplyIncome: (source: String, amount: Double, rawText: String) -> Unit,
    onApplyExpense: (category: String, amount: Double, rawText: String) -> Unit,
    onApplyVoiceTransaction: (party: String, total: Double, paid: Double) -> Unit
) {
    val context = LocalContext.current

    var spokenInput by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("মাইক্রোফোনে চাপ দিয়ে কথা বলুন") }

    var chatMessages by remember {
        mutableStateOf(
            listOf(
                "অ্যাসিস্ট্যান্ট: আয়, ব্যয় বা বাকি লেনদেন বলুন। (চালু কমান্ড: \"$wakeCommand\", বন্ধ কমান্ড: \"$sleepCommand\")"
            )
        )
    }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale("bn", "BD")
            }
        }
        engine
    }

    fun speakReply(text: String) {
        isSpeaking = true
        statusText = "অ্যাসিস্ট্যান্ট বলছে..."
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "hisab_tts")
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                Handler(Looper.getMainLooper()).post {
                    isSpeaking = false
                    statusText = "মাইক্রোফোনে চাপ দিয়ে কথা বলুন"
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                Handler(Looper.getMainLooper()).post {
                    isSpeaking = false
                    statusText = "মাইক্রোফোনে চাপ দিয়ে কথা বলুন"
                }
            }
        })
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "hisab_tts")
    }

    fun handleUtterance(rawInput: String) {
        val raw = rawInput.trim()
        if (raw.isEmpty()) return

        if (raw.equals(sleepCommand, ignoreCase = true) || raw.contains("বন্ধ করো")) {
            val byeMsg = "ভয়েস সেশন বন্ধ করা হচ্ছে।"
            speakReply(byeMsg)
            onDismiss()
            return
        }

        val normalized = convertBnDigits(raw)
        val nums = Regex("\\d+(\\.\\d+)?").findAll(normalized).map { it.value.toDouble() }.toList()
        val matchedParty = knownParties.firstOrNull { normalized.contains(it, ignoreCase = true) }
        val matchedIncomeSrc = knownIncomeSources.firstOrNull { normalized.contains(it, ignoreCase = true) }
        val matchedExpenseCat = knownExpenseCategories.firstOrNull { normalized.contains(it, ignoreCase = true) }

        val updated = chatMessages.toMutableList()
        updated.add("আপনি: $raw")

        val hasIncomeKeyword = normalized.contains("আয়") || normalized.contains("ইনকাম") ||
            normalized.contains("পেয়েছি") || normalized.contains("লাভ") || matchedIncomeSrc != null
        val hasTxKeyword = matchedParty != null || normalized.contains("বাকি") || normalized.contains("জমা")

        val replyText: String
        if (nums.isEmpty()) {
            replyText = "কত টাকা হয়েছে তা স্পষ্ট করে বলুন।"
        } else if (hasIncomeKeyword && !hasTxKeyword) {
            val amount = nums[0]
            val src = matchedIncomeSrc ?: knownIncomeSources.firstOrNull() ?: "অন্যান্য"
            onApplyIncome(src, amount, raw)
            replyText = "আয় হিসেবে সংরক্ষিত হয়েছে: উৎস $src, পরিমাণ ${amount.toInt()} টাকা।"
        } else if (!hasTxKeyword && (normalized.contains("খরচ") || normalized.contains("ব্যয়") || matchedExpenseCat != null)) {
            val amount = nums[0]
            val cat = matchedExpenseCat ?: knownExpenseCategories.firstOrNull() ?: "খাবার"
            onApplyExpense(cat, amount, raw)
            replyText = "ব্যয় হিসেবে সংরক্ষিত হয়েছে: খাত $cat, পরিমাণ ${amount.toInt()} টাকা।"
        } else if (matchedParty == null) {
            replyText = "কোন দোকান বা ব্যক্তির কথা বলছেন? নামটি স্পষ্ট করে বলুন।"
        } else {
            val total = nums[0]
            val paid = if (
                nums.size > 1 &&
                (normalized.contains("জমা") || normalized.contains("দিয়েছি") || normalized.contains("দিলাম") || normalized.contains("পেয়েছি"))
            ) {
                nums[1]
            } else if (normalized.contains("বাকি")) {
                0.0
            } else if (nums.size > 1) {
                nums[1]
            } else {
                0.0
            }
            val due = (total - paid).coerceAtLeast(0.0)
            onApplyVoiceTransaction(matchedParty, total, paid)
            replyText = "তারিখ ${formatDateBn(System.currentTimeMillis())} — $matchedParty: মোট ${total.toInt()} টাকা, জমা ${paid.toInt()} টাকা এবং আজকের বাকি ${due.toInt()} টাকা সংরক্ষণ করা হয়েছে।"
        }

        updated.add("অ্যাসিস্ট্যান্ট: $replyText")
        chatMessages = updated
        spokenInput = ""
        speakReply(replyText)
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    fun startListening() {
        if (speechRecognizer == null) {
            statusText = "এই ডিভাইসে SpeechRecognizer সাপোর্ট নেই"
            return
        }
        tts?.stop()
        isSpeaking = false

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                statusText = "শুনছি... কথা বলুন"
            }

            override fun onBeginningOfSpeech() {
                statusText = "কথা রেকর্ড হচ্ছে..."
            }

            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
                statusText = "কথা থেমেছে, প্রসেস হচ্ছে..."
            }

            override fun onError(error: Int) {
                isListening = false
                val errMsg = "দুঃখিত, কথা স্পষ্ট বুঝিনি। আবার বলবেন কি?"
                statusText = errMsg
                chatMessages = chatMessages + "অ্যাসিস্ট্যান্ট: $errMsg"
                speakReply(errMsg)
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val finalText = matches?.firstOrNull().orEmpty()
                if (finalText.isNotBlank()) {
                    handleUtterance(finalText)
                } else {
                    val retry = "কিছু শোনা যায়নি, আবার বলুন।"
                    statusText = retry
                    speakReply(retry)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    spokenInput = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer.startListening(intent)
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
            tts?.stop()
            tts?.shutdown()
        }
    }

    Dialog(onDismissRequest = {
        speechRecognizer?.stopListening()
        tts?.stop()
        onDismiss()
    }) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ভয়েস সেশন (চ্যাট ভিউ)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    IconButton(onClick = {
                        speechRecognizer?.stopListening()
                        tts?.stop()
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )

                LazyColumn(
                    modifier = Modifier.heightIn(max = 220.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(chatMessages) { msg ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(msg, modifier = Modifier.padding(10.dp), fontSize = 13.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = spokenInput,
                    onValueChange = { spokenInput = it },
                    label = { Text("কথা বা টেক্সট লিখুন") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FloatingActionButton(
                        onClick = {
                            if (isListening) {
                                speechRecognizer?.stopListening()
                                isListening = false
                            } else {
                                startListening()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = "Mic"
                        )
                    }

                    Button(
                        onClick = { handleUtterance(spokenInput) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("পাঠান / সেভ করুন")
                    }
                }
            }
        }
    }
}

private fun convertBnDigits(input: String): String {
    val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    val en = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
    var out = input
    for (i in bn.indices) {
        out = out.replace(bn[i], en[i])
    }
    return out
}

@Composable
fun EntryRowCard(item: UiEntry) {
    val tag = when (item.type) {
        "INCOME" -> "আয়"
        "EXPENSE" -> "ব্যয়"
        else -> "লেনদেন/বাকি"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${item.title} ($tag)", fontWeight = FontWeight.Bold)
                Text("${item.totalAmount.toInt()} ৳", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            if (item.type == "TRANSACTION") {
                Text("জমা: ${item.paidAmount.toInt()} ৳ | বাকি: ${item.dueAmount.toInt()} ৳", fontSize = 12.sp)
            }
            if (item.note.isNotBlank()) {
                Text(item.note, fontSize = 12.sp)
            }
            Text(formatDateBn(item.dateMillis), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
