package com.hisab.assistant.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private val LightGreenHeaderFooter = Color(0xFFDCFCE7)
private val LightGreenIndicator = Color(0xFFBBF7D0)
private val DarkGreenText = Color(0xFF14532D)

private enum class AppRoute(val title: String) {
    HOME("হোমপেজ"),
    INCOME("আয়"),
    EXPENSE("ব্যয়"),
    TRANSACTION("লেনদেন"),
    SETTINGS("সেটিংস"),
    LEDGER_LIST("দোকানদার ও লেনদেনের তালিকা")
}

private enum class LedgerKind(val label: String) {
    SHOP_DUE("দোকানের বাকি"),
    LOAN("ঋণ"),
    RECEIVABLE("আমি পাবো")
}

private data class RecentEntry(
    val id: Int,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val tag: String,
    val isPositive: Boolean,
    val date: String
)

private data class LedgerRecord(
    val id: Int,
    val kind: LedgerKind,
    val partyName: String,
    val date: String,
    val totalCostOrAmount: Double,
    val paidOrDeposit: Double,
    val previousDue: Double,
    val finalTotal: Double,
    val note: String = ""
)

private fun todayBanglaOrIso(): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
}

private fun formatTk(value: Double): String {
    val clean = if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.getDefault(), "%.2f", value)
    }
    return "৳$clean"
}

private fun savePickedImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        val outFile = File(context.filesDir, "profile_avatar.jpg")
        FileOutputStream(outFile).use { output ->
            input.copyTo(output)
        }
        input.close()
        outFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

private fun loadImageBitmapFromPath(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null
    return try {
        val file = File(path)
        if (!file.exists()) return null
        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HisabAppRoot() {
    val context = LocalContext.current
    var currentRoute by remember { mutableStateOf(AppRoute.HOME) }
    var previousRouteBeforeLedger by remember { mutableStateOf(AppRoute.HOME) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // প্রোফাইল ও সেটিংস স্টেট
    var userName by remember { mutableStateOf("ব্যবহারকারী") }
    var profileImagePath by remember {
        mutableStateOf<String?>(
            File(context.filesDir, "profile_avatar.jpg").takeIf { it.exists() }?.absolutePath
        )
    }
    val profileBitmap = remember(profileImagePath) {
        loadImageBitmapFromPath(profileImagePath)
    }

    val occupationList = remember {
        mutableStateListOf("ব্যবসায়ী", "দোকানদার", "চাকরিজীবী", "ফ্রিল্যান্সার", "কৃষক")
    }
    var selectedOccupation by remember { mutableStateOf(occupationList.first()) }

    // আয় ও ব্যয়ের উৎসের তালিকা
    val incomeSources = remember {
        mutableStateListOf("বিক্রয়", "বেতন", "কমিশন", "ভাড়া", "অন্যান্য আয়")
    }
    val expenseSources = remember {
        mutableStateListOf("খাবার", "যাতায়াত", "দোকান ভাড়া", "বিদ্যুৎ বিল", "পণ্য ক্রয়")
    }

    // দোকানের বাকি, ঋণ, আমি পাবো-এর নামের তালিকা
    val shopNames = remember {
        mutableStateListOf("বিসমিল্লাহ স্টোর", "মদিনা ট্রেডার্স", "ভাই ভাই এন্টারপ্রাইজ")
    }
    val loanLenders = remember {
        mutableStateListOf("করিম সাহেব", "রহিম ভাই", "আল-আরাফাহ ফান্ড")
    }
    val receivablePersons = remember {
        mutableStateListOf("সুমন", "জাহিদ", "নাসির")
    }

    // হিসাবের মূল স্টেট
    var totalIncome by remember { mutableStateOf(0.0) }
    var totalExpense by remember { mutableStateOf(0.0) }
    var totalShopDue by remember { mutableStateOf(0.0) }
    var totalLoanDue by remember { mutableStateOf(0.0) }
    var totalReceivable by remember { mutableStateOf(0.0) }

    val recentEntries = remember { mutableStateListOf<RecentEntry>() }
    val ledgerRecords = remember { mutableStateListOf<LedgerRecord>() }
    var nextId by remember { mutableStateOf(1) }

    fun getCurrentBalanceFor(kind: LedgerKind, name: String): Double {
        if (name.isBlank()) return 0.0
        val lastRecord = ledgerRecords.lastOrNull { it.kind == kind && it.partyName == name }
        return lastRecord?.finalTotal ?: 0.0
    }

    fun openLedgerListFrom(fromRoute: AppRoute) {
        previousRouteBeforeLedger = fromRoute
        currentRoute = AppRoute.LEDGER_LIST
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightGreenHeaderFooter,
                    titleContentColor = DarkGreenText,
                    navigationIconContentColor = DarkGreenText,
                    actionIconContentColor = DarkGreenText
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeaderProfileAvatar(
                            bitmap = profileBitmap,
                            size = 44.dp,
                            onClick = { currentRoute = AppRoute.SETTINGS }
                        )
                        Text(
                            text = currentRoute.title,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    if (currentRoute == AppRoute.LEDGER_LIST) {
                        IconButton(onClick = { currentRoute = previousRouteBeforeLedger }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    }
                },
                actions = {
                    if (currentRoute != AppRoute.LEDGER_LIST) {
                        IconButton(onClick = { openLedgerListFrom(currentRoute) }) {
                            Icon(
                                imageVector = Icons.Filled.ListAlt,
                                contentDescription = "দোকানদার ও লেনদেনের তালিকা"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (currentRoute != AppRoute.LEDGER_LIST) {
                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DarkGreenText,
                    selectedTextColor = DarkGreenText,
                    indicatorColor = LightGreenIndicator,
                    unselectedIconColor = DarkGreenText.copy(alpha = 0.7f),
                    unselectedTextColor = DarkGreenText.copy(alpha = 0.7f)
                )
                NavigationBar(
                    containerColor = LightGreenHeaderFooter,
                    contentColor = DarkGreenText
                ) {
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.HOME,
                        onClick = { currentRoute = AppRoute.HOME },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("হোমপেজ", maxLines = 1) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.INCOME,
                        onClick = { currentRoute = AppRoute.INCOME },
                        icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null) },
                        label = { Text("আয়", maxLines = 1) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.EXPENSE,
                        onClick = { currentRoute = AppRoute.EXPENSE },
                        icon = { Icon(Icons.Filled.RemoveCircleOutline, contentDescription = null) },
                        label = { Text("ব্যয়", maxLines = 1) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.TRANSACTION,
                        onClick = { currentRoute = AppRoute.TRANSACTION },
                        icon = { Icon(Icons.Filled.SwapHoriz, contentDescription = null) },
                        label = { Text("লেনদেন", maxLines = 1) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.SETTINGS,
                        onClick = { currentRoute = AppRoute.SETTINGS },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                        label = { Text("সেটিংস", maxLines = 1) },
                        colors = itemColors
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
            when (currentRoute) {
                AppRoute.HOME -> {
                    HomeScreen(
                        userName = userName,
                        occupation = selectedOccupation,
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        totalShopDue = totalShopDue,
                        totalLoanDue = totalLoanDue,
                        totalReceivable = totalReceivable,
                        recentEntries = recentEntries,
                        onOpenLedgerList = { openLedgerListFrom(AppRoute.HOME) },
                        onNavigate = { currentRoute = it }
                    )
                }

                AppRoute.INCOME -> {
                    IncomeOrExpenseScreen(
                        isIncome = true,
                        sources = incomeSources,
                        onAddSource = { newSrc ->
                            if (newSrc.isNotBlank() && !incomeSources.contains(newSrc.trim())) {
                                incomeSources.add(newSrc.trim())
                            }
                        },
                        onSaveEntry = { source, amount, note ->
                            totalIncome += amount
                            val entry = RecentEntry(
                                id = nextId++,
                                title = source,
                                subtitle = if (note.isNotBlank()) note else "আয় যুক্ত হয়েছে",
                                amount = amount,
                                tag = "আয়",
                                isPositive = true,
                                date = todayBanglaOrIso()
                            )
                            recentEntries.add(0, entry)
                            scope.launch {
                                snackbarHostState.showSnackbar("আয় সংরক্ষণ করা হয়েছে (${formatTk(amount)})")
                            }
                        }
                    )
                }

                AppRoute.EXPENSE -> {
                    IncomeOrExpenseScreen(
                        isIncome = false,
                        sources = expenseSources,
                        onAddSource = { newSrc ->
                            if (newSrc.isNotBlank() && !expenseSources.contains(newSrc.trim())) {
                                expenseSources.add(newSrc.trim())
                            }
                        },
                        onSaveEntry = { source, amount, note ->
                            totalExpense += amount
                            val entry = RecentEntry(
                                id = nextId++,
                                title = source,
                                subtitle = if (note.isNotBlank()) note else "ব্যয় যুক্ত হয়েছে",
                                amount = amount,
                                tag = "ব্যয়",
                                isPositive = false,
                                date = todayBanglaOrIso()
                            )
                            recentEntries.add(0, entry)
                            scope.launch {
                                snackbarHostState.showSnackbar("ব্যয় সংরক্ষণ করা হয়েছে (${formatTk(amount)})")
                            }
                        }
                    )
                }

                AppRoute.TRANSACTION -> {
                    TransactionScreen(
                        shopNames = shopNames,
                        loanLenders = loanLenders,
                        receivablePersons = receivablePersons,
                        getPreviousBalance = { kind, name -> getCurrentBalanceFor(kind, name) },
                        onAddParty = { kind, newName ->
                            val clean = newName.trim()
                            if (clean.isNotEmpty()) {
                                when (kind) {
                                    LedgerKind.SHOP_DUE -> if (!shopNames.contains(clean)) shopNames.add(clean)
                                    LedgerKind.LOAN -> if (!loanLenders.contains(clean)) loanLenders.add(clean)
                                    LedgerKind.RECEIVABLE -> if (!receivablePersons.contains(clean)) receivablePersons.add(clean)
                                }
                            }
                        },
                        onSaveShopDue = { shopName, date, totalCost, deposit, prevDue, finalDue ->
                            val diff = finalDue - prevDue
                            totalShopDue = (totalShopDue + diff).coerceAtLeast(0.0)
                            ledgerRecords.add(
                                LedgerRecord(
                                    id = nextId++,
                                    kind = LedgerKind.SHOP_DUE,
                                    partyName = shopName,
                                    date = date,
                                    totalCostOrAmount = totalCost,
                                    paidOrDeposit = deposit,
                                    previousDue = prevDue,
                                    finalTotal = finalDue,
                                    note = "খরচ ${formatTk(totalCost)}, জমা ${formatTk(deposit)}"
                                )
                            )
                            recentEntries.add(
                                0,
                                RecentEntry(
                                    id = nextId++,
                                    title = "$shopName (দোকানের বাকি)",
                                    subtitle = "খরচ ${formatTk(totalCost)} • জমা ${formatTk(deposit)}",
                                    amount = finalDue,
                                    tag = "দোকানে বাকি",
                                    isPositive = false,
                                    date = date
                                )
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar("$shopName-এর সর্বমোট বাকি: ${formatTk(finalDue)}")
                            }
                        },
                        onSaveLoanOrReceivable = { kind, personName, date, amount, prevAmount, finalAmount ->
                            val diff = finalAmount - prevAmount
                            if (kind == LedgerKind.LOAN) {
                                totalLoanDue = (totalLoanDue + diff).coerceAtLeast(0.0)
                            } else {
                                totalReceivable = (totalReceivable + diff).coerceAtLeast(0.0)
                            }
                            ledgerRecords.add(
                                LedgerRecord(
                                    id = nextId++,
                                    kind = kind,
                                    partyName = personName,
                                    date = date,
                                    totalCostOrAmount = amount,
                                    paidOrDeposit = 0.0,
                                    previousDue = prevAmount,
                                    finalTotal = finalAmount
                                )
                            )
                            recentEntries.add(
                                0,
                                RecentEntry(
                                    id = nextId++,
                                    title = "$personName (${kind.label})",
                                    subtitle = "নতুন যুক্ত: ${formatTk(amount)}",
                                    amount = finalAmount,
                                    tag = kind.label,
                                    isPositive = kind == LedgerKind.RECEIVABLE,
                                    date = date
                                )
                            )
                            val labelTotal = if (kind == LedgerKind.LOAN) "মোট পাবে" else "মোট পাবো"
                            scope.launch {
                                snackbarHostState.showSnackbar("$personName-এর $labelTotal: ${formatTk(finalAmount)}")
                            }
                        }
                    )
                }

                AppRoute.SETTINGS -> {
                    SettingsScreen(
                        userName = userName,
                        onNameChange = { userName = it },
                        profileBitmap = profileBitmap,
                        onPickImage = { uri ->
                            val savedPath = savePickedImageToInternalStorage(context, uri)
                            if (savedPath != null) {
                                profileImagePath = savedPath
                                scope.launch {
                                    snackbarHostState.showSnackbar("ছবি যুক্ত করা হয়েছে")
                                }
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("ছবি লোড করা যায়নি")
                                }
                            }
                        },
                        onRemoveImage = {
                            profileImagePath?.let { path ->
                                runCatching { File(path).delete() }
                            }
                            profileImagePath = null
                            scope.launch {
                                snackbarHostState.showSnackbar("ছবি সরানো হয়েছে")
                            }
                        },
                        occupations = occupationList,
                        selectedOccupation = selectedOccupation,
                        onSelectOccupation = { selectedOccupation = it },
                        onAddOccupation = { newOcc ->
                            val clean = newOcc.trim()
                            if (clean.isNotEmpty()) {
                                if (!occupationList.contains(clean)) {
                                    occupationList.add(clean)
                                }
                                selectedOccupation = clean
                            }
                        },
                        onOpenLedgerList = { openLedgerListFrom(AppRoute.SETTINGS) },
                        onSavedMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                }

                AppRoute.LEDGER_LIST -> {
                    LedgerListScreen(
                        shopNames = shopNames,
                        loanLenders = loanLenders,
                        receivablePersons = receivablePersons,
                        records = ledgerRecords,
                        getCurrentBalance = { kind, name -> getCurrentBalanceFor(kind, name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderProfileAvatar(
    bitmap: ImageBitmap?,
    size: Dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.5.dp, DarkGreenText.copy(alpha = 0.4f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "প্রোফাইল ছবি",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "প্রোফাইল",
                tint = DarkGreenText,
                modifier = Modifier.size(size * 0.62f)
            )
        }
    }
}

@Composable
private fun HomeScreen(
    userName: String,
    occupation: String,
    totalIncome: Double,
    totalExpense: Double,
    totalShopDue: Double,
    totalLoanDue: Double,
    totalReceivable: Double,
    recentEntries: List<RecentEntry>,
    onOpenLedgerList: () -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "স্বাগতম, $userName",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "পেশা: $occupation",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onOpenLedgerList,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ListAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("তালিকা", fontSize = 12.sp, maxLines = 1)
                }
            }
        }

        // ১ম সারি: মোট আয় ও মোট ব্যয়
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    title = "মোট আয়",
                    amountText = formatTk(totalIncome),
                    accentColor = Color(0xFF15803D),
                    containerColor = Color(0xFFDCFCE7),
                    icon = Icons.Filled.AccountBalanceWallet,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AppRoute.INCOME) }
                )
                SummaryCard(
                    title = "মোট ব্যয়",
                    amountText = formatTk(totalExpense),
                    accentColor = Color(0xFFB91C1C),
                    containerColor = Color(0xFFFEE2E2),
                    icon = Icons.Filled.RemoveCircleOutline,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AppRoute.EXPENSE) }
                )
            }
        }

        // ২য় সারি: দোকানে বাকি ও লেনদেন (২ ভাগে বিভক্ত: ঋণ, আমি পাবো)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    title = "দোকানে বাকি",
                    amountText = formatTk(totalShopDue),
                    accentColor = Color(0xFFB45309),
                    containerColor = Color(0xFFFEF3C7),
                    icon = Icons.Filled.Storefront,
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .clickable { onNavigate(AppRoute.TRANSACTION) }
                )

                // লেনদেন কার্ড (২ ভাগে বিভক্ত: ঋণ ও আমি পাবো)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .clickable { onNavigate(AppRoute.TRANSACTION) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E7FF)),
                    border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                tint = Color(0xFF1D4ED8),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "লেনদেন",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E3A8A),
                                maxLines = 1
                            )
                        }
                        HorizontalDivider(color = Color(0xFFA5B4FC), thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "ঋণ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF991B1B),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatTk(totalLoanDue),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7F1D1D),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            VerticalDivider(color = Color(0xFFA5B4FC), thickness = 1.dp)

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "আমি পাবো",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF065F46),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatTk(totalReceivable),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF064E3B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // সাম্প্রতিক হিসাব (ছোট কমপ্যাক্ট কার্ড)
        item {
            Text(
                text = "সাম্প্রতিক হিসাব",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (recentEntries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "এখনো কোনো হিসাব যুক্ত করা হয়নি। আয়, ব্যয় বা লেনদেন যোগ করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else {
            items(recentEntries.take(8), key = { it.id }) { item ->
                CompactRecentCard(entry = item)
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    amountText: String,
    accentColor: Color,
    containerColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(112.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = amountText,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactRecentCard(entry: RecentEntry) {
    val badgeBg = if (entry.isPositive) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
    val badgeFg = if (entry.isPositive) Color(0xFF15803D) else Color(0xFFB91C1C)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .background(badgeBg, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = entry.tag,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = "${entry.subtitle} • ${entry.date}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatTk(entry.amount),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = badgeFg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun IncomeOrExpenseScreen(
    isIncome: Boolean,
    sources: List<String>,
    onAddSource: (String) -> Unit,
    onSaveEntry: (source: String, amount: Double, note: String) -> Unit
) {
    var selectedSource by remember { mutableStateOf(sources.firstOrNull() ?: "") }
    var newSourceInput by remember { mutableStateOf("") }
    var showAddSourceBox by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val dropdownLabel = if (isIncome) "আয়ের উৎস" else "ব্যয়ের উৎস"
    val addOptionLabel = "নতুন উৎস যোগ করুন"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (isIncome) "নতুন আয় যুক্ত করুন" else "নতুন ব্যয় যুক্ত করুন",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        DropdownWithAddOption(
            label = dropdownLabel,
            items = sources,
            selectedItem = selectedSource,
            addOptionText = addOptionLabel,
            onSelectItem = { item ->
                selectedSource = item
                showAddSourceBox = false
                errorText = null
            },
            onClickAddOption = {
                showAddSourceBox = true
                errorText = null
            }
        )

        if (showAddSourceBox) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = addOptionLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = newSourceInput,
                        onValueChange = { newSourceInput = it },
                        label = { Text("নতুন উৎসের নাম লিখুন") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val trimmed = newSourceInput.trim()
                                if (trimmed.isNotEmpty()) {
                                    onAddSource(trimmed)
                                    selectedSource = trimmed
                                    newSourceInput = ""
                                    showAddSourceBox = false
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("লিস্টে যোগ করুন")
                        }
                        OutlinedButton(
                            onClick = { showAddSourceBox = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("বাতিল")
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = {
                amountText = it
                errorText = null
            },
            label = { Text("টাকার পরিমাণ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text("বিবরণ / নোট (ঐচ্ছিক)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorText != null) {
            Text(
                text = errorText!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }

        Button(
            onClick = {
                val amount = amountText.trim().toDoubleOrNull()
                if (selectedSource.isBlank() || showAddSourceBox) {
                    errorText = "অনুগ্রহ করে একটি উৎস নির্বাচন করুন বা নতুন উৎস যোগ করুন।"
                    return@Button
                }
                if (amount == null || amount <= 0.0) {
                    errorText = "সঠিক টাকার পরিমাণ লিখুন।"
                    return@Button
                }
                onSaveEntry(selectedSource, amount, noteText.trim())
                amountText = ""
                noteText = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = if (isIncome) "আয় সংরক্ষণ করুন" else "ব্যয় সংরক্ষণ করুন",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TransactionScreen(
    shopNames: List<String>,
    loanLenders: List<String>,
    receivablePersons: List<String>,
    getPreviousBalance: (LedgerKind, String) -> Double,
    onAddParty: (LedgerKind, String) -> Unit,
    onSaveShopDue: (
        shopName: String,
        date: String,
        totalCost: Double,
        deposit: Double,
        prevDue: Double,
        finalDue: Double
    ) -> Unit,
    onSaveLoanOrReceivable: (
        kind: LedgerKind,
        personName: String,
        date: String,
        amount: Double,
        prevAmount: Double,
        finalAmount: Double
    ) -> Unit
) {
    var selectedKind by remember { mutableStateOf(LedgerKind.SHOP_DUE) }

    val activeList = when (selectedKind) {
        LedgerKind.SHOP_DUE -> shopNames
        LedgerKind.LOAN -> loanLenders
        LedgerKind.RECEIVABLE -> receivablePersons
    }

    var selectedParty by remember(selectedKind) {
        mutableStateOf(activeList.firstOrNull() ?: "")
    }
    var showAddPartyBox by remember(selectedKind) { mutableStateOf(false) }
    var newPartyName by remember { mutableStateOf("") }

    var dateText by remember { mutableStateOf(todayBanglaOrIso()) }
    var primaryAmountText by remember { mutableStateOf("") }
    var depositAmountText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val previousBalance = getPreviousBalance(selectedKind, selectedParty)
    val primaryVal = primaryAmountText.trim().toDoubleOrNull() ?: 0.0
    val depositVal = depositAmountText.trim().toDoubleOrNull() ?: 0.0

    val calculatedFinal = when (selectedKind) {
        LedgerKind.SHOP_DUE -> (previousBalance + primaryVal - depositVal).coerceAtLeast(0.0)
        LedgerKind.LOAN, LedgerKind.RECEIVABLE -> (previousBalance + primaryVal).coerceAtLeast(0.0)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SimpleDropdownField(
                label = "লেনদেনের ধরন নির্বাচন করুন",
                options = listOf(
                    LedgerKind.SHOP_DUE.label,
                    LedgerKind.LOAN.label,
                    LedgerKind.RECEIVABLE.label
                ),
                selectedOption = selectedKind.label,
                onSelect = { chosen ->
                    selectedKind = when (chosen) {
                        LedgerKind.LOAN.label -> LedgerKind.LOAN
                        LedgerKind.RECEIVABLE.label -> LedgerKind.RECEIVABLE
                        else -> LedgerKind.SHOP_DUE
                    }
                    primaryAmountText = ""
                    depositAmountText = ""
                    errorMessage = null
                }
            )
        }

        item {
            val partyFieldLabel = when (selectedKind) {
                LedgerKind.SHOP_DUE -> "দোকানের নাম"
                LedgerKind.LOAN -> "পাওনাদারের নাম"
                LedgerKind.RECEIVABLE -> "যার কাছে পাবো তার নাম"
            }
            val addPartyLabel = when (selectedKind) {
                LedgerKind.SHOP_DUE -> "নতুন দোকান যোগ করুন"
                LedgerKind.LOAN -> "নতুন পাওনাদার যোগ করুন"
                LedgerKind.RECEIVABLE -> "নতুন নাম যোগ করুন"
            }

            DropdownWithAddOption(
                label = partyFieldLabel,
                items = activeList,
                selectedItem = selectedParty,
                addOptionText = addPartyLabel,
                onSelectItem = { chosenName ->
                    selectedParty = chosenName
                    showAddPartyBox = false
                    errorMessage = null
                },
                onClickAddOption = {
                    showAddPartyBox = true
                    errorMessage = null
                }
            )

            if (showAddPartyBox) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(addPartyLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = newPartyName,
                            onValueChange = { newPartyName = it },
                            label = { Text("$partyFieldLabel লিখুন") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clean = newPartyName.trim()
                                    if (clean.isNotEmpty()) {
                                        onAddParty(selectedKind, clean)
                                        selectedParty = clean
                                        newPartyName = ""
                                        showAddPartyBox = false
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("যোগ করুন")
                            }
                            OutlinedButton(
                                onClick = { showAddPartyBox = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("বাতিল")
                            }
                        }
                    }
                }
            }
        }

        item {
            when (selectedKind) {
                LedgerKind.SHOP_DUE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = primaryAmountText,
                            onValueChange = {
                                primaryAmountText = it
                                errorMessage = null
                            },
                            label = { Text("মোট খরচ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = depositAmountText,
                            onValueChange = {
                                depositAmountText = it
                                errorMessage = null
                            },
                            label = { Text("জমা") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        InfoSummaryBox(
                            rows = listOf(
                                "পূর্বের বাকি" to formatTk(previousBalance),
                                "সর্বমোট বাকি" to formatTk(calculatedFinal)
                            )
                        )
                    }
                }

                LedgerKind.LOAN -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = dateText,
                            onValueChange = { dateText = it },
                            label = { Text("তারিখ") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = primaryAmountText,
                            onValueChange = {
                                primaryAmountText = it
                                errorMessage = null
                            },
                            label = { Text("টাকার পরিমাণ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        InfoSummaryBox(
                            rows = listOf(
                                "আগের পাবে" to formatTk(previousBalance),
                                "মোট পাবে" to formatTk(calculatedFinal)
                            )
                        )
                    }
                }

                LedgerKind.RECEIVABLE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = dateText,
                            onValueChange = { dateText = it },
                            label = { Text("তারিখ") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = primaryAmountText,
                            onValueChange = {
                                primaryAmountText = it
                                errorMessage = null
                            },
                            label = { Text("টাকার পরিমাণ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        InfoSummaryBox(
                            rows = listOf(
                                "আগের পাবো" to formatTk(previousBalance),
                                "মোট পাবো" to formatTk(calculatedFinal)
                            )
                        )
                    }
                }
            }
        }

        if (errorMessage != null) {
            item {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }
        }

        item {
            Button(
                onClick = {
                    if (selectedParty.isBlank() || showAddPartyBox) {
                        errorMessage = "অনুগ্রহ করে একটি নাম নির্বাচন করুন বা নতুন নাম যোগ করুন।"
                        return@Button
                    }
                    if (selectedKind == LedgerKind.SHOP_DUE) {
                        val cost = primaryAmountText.trim().toDoubleOrNull()
                        val dep = depositAmountText.trim().toDoubleOrNull() ?: 0.0
                        if (cost == null || cost < 0.0) {
                            errorMessage = "সঠিক মোট খরচ লিখুন।"
                            return@Button
                        }
                        onSaveShopDue(
                            selectedParty,
                            dateText.ifBlank { todayBanglaOrIso() },
                            cost,
                            dep,
                            previousBalance,
                            calculatedFinal
                        )
                    } else {
                        val amt = primaryAmountText.trim().toDoubleOrNull()
                        if (amt == null || amt <= 0.0) {
                            errorMessage = "সঠিক টাকার পরিমাণ লিখুন।"
                            return@Button
                        }
                        onSaveLoanOrReceivable(
                            selectedKind,
                            selectedParty,
                            dateText.ifBlank { todayBanglaOrIso() },
                            amt,
                            previousBalance,
                            calculatedFinal
                        )
                    }
                    primaryAmountText = ""
                    depositAmountText = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("লেনদেন সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun InfoSummaryBox(rows: List<Pair<String, String>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            rows.forEachIndexed { index, (label, value) ->
                val isLast = index == rows.lastIndex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        fontSize = if (isLast) 14.sp else 13.sp,
                        fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium
                    )
                    Text(
                        text = value,
                        fontSize = if (isLast) 15.sp else 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    userName: String,
    onNameChange: (String) -> Unit,
    profileBitmap: ImageBitmap?,
    onPickImage: (Uri) -> Unit,
    onRemoveImage: () -> Unit,
    occupations: List<String>,
    selectedOccupation: String,
    onSelectOccupation: (String) -> Unit,
    onAddOccupation: (String) -> Unit,
    onOpenLedgerList: () -> Unit,
    onSavedMessage: (String) -> Unit
) {
    var nameInput by remember(userName) { mutableStateOf(userName) }
    var showAddOccupationBox by remember { mutableStateOf(false) }
    var newOccupationInput by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickImage(uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "প্রোফাইল ও সেটিংস",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("নাম") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // নামের নিচে ছবি যুক্ত করার অপশন
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeaderProfileAvatar(
                        bitmap = profileBitmap,
                        size = 64.dp,
                        onClick = {
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ছবি যুক্ত করুন",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    imagePickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ছবি বাছুন", fontSize = 12.sp, maxLines = 1)
                            }

                            if (profileBitmap != null) {
                                OutlinedButton(
                                    onClick = onRemoveImage,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("সরান", fontSize = 12.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            DropdownWithAddOption(
                label = "পেশা নির্বাচন করুন",
                items = occupations,
                selectedItem = selectedOccupation,
                addOptionText = "নতুন পেশা যোগ করুন",
                onSelectItem = { occ ->
                    onSelectOccupation(occ)
                    showAddOccupationBox = false
                },
                onClickAddOption = {
                    showAddOccupationBox = true
                }
            )

            if (showAddOccupationBox) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("নতুন পেশা যোগ করুন", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = newOccupationInput,
                            onValueChange = { newOccupationInput = it },
                            label = { Text("নতুন পেশার নাম লিখুন") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clean = newOccupationInput.trim()
                                    if (clean.isNotEmpty()) {
                                        onAddOccupation(clean)
                                        newOccupationInput = ""
                                        showAddOccupationBox = false
                                        onSavedMessage("নতুন পেশা '$clean' যুক্ত করা হয়েছে")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("যোগ করুন")
                            }
                            OutlinedButton(
                                onClick = { showAddOccupationBox = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("বাতিল")
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val finalName = nameInput.trim().ifEmpty { "ব্যবহারকারী" }
                    onNameChange(finalName)
                    onSavedMessage("সেটিংস সংরক্ষণ করা হয়েছে")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("সেটিংস সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
            }
        }

        item {
            HorizontalDivider()
        }

        item {
            OutlinedButton(
                onClick = onOpenLedgerList,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.ReceiptLong, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("দোকানদার ও লেনদেনের তালিকা", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LedgerListScreen(
    shopNames: List<String>,
    loanLenders: List<String>,
    receivablePersons: List<String>,
    records: List<LedgerRecord>,
    getCurrentBalance: (LedgerKind, String) -> Double
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("দোকানদার", "ঋণ", "আমি পাবো")

    val currentKind = when (selectedTabIndex) {
        0 -> LedgerKind.SHOP_DUE
        1 -> LedgerKind.LOAN
        else -> LedgerKind.RECEIVABLE
    }

    val partyList = when (currentKind) {
        LedgerKind.SHOP_DUE -> shopNames
        LedgerKind.LOAN -> loanLenders
        LedgerKind.RECEIVABLE -> receivablePersons
    }

    val filteredRecords = records.filter { it.kind == currentKind }.reversed()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title, fontWeight = FontWeight.Bold, maxLines = 1) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "${tabs[selectedTabIndex]} তালিকা ও বর্তমান হিসাব",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (partyList.isEmpty()) {
                item {
                    Text(
                        text = "এই বিভাগে কোনো নাম যুক্ত করা হয়নি।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(partyList, key = { "${currentKind.name}_$it" }) { name ->
                    val balance = getCurrentBalance(currentKind, name)
                    val balanceLabel = when (currentKind) {
                        LedgerKind.SHOP_DUE -> "সর্বমোট বাকি"
                        LedgerKind.LOAN -> "মোট পাবে"
                        LedgerKind.RECEIVABLE -> "মোট পাবো"
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$balanceLabel: ${formatTk(balance)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "সাম্প্রতিক ${tabs[selectedTabIndex]} লেনদেন",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (filteredRecords.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "${tabs[selectedTabIndex]} সংক্রান্ত কোনো লেনদেন এখনো নেই।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            } else {
                items(filteredRecords, key = { it.id }) { rec ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = rec.partyName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = rec.date,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (rec.kind == LedgerKind.SHOP_DUE) {
                                    "খরচ: ${formatTk(rec.totalCostOrAmount)} • জমা: ${formatTk(rec.paidOrDeposit)} • পূর্বের বাকি: ${formatTk(rec.previousDue)}"
                                } else {
                                    "নতুন: ${formatTk(rec.totalCostOrAmount)} • আগের: ${formatTk(rec.previousDue)}"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "মোট হিসাব: ${formatTk(rec.finalTotal)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleDropdownField(
    label: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DropdownWithAddOption(
    label: String,
    items: List<String>,
    selectedItem: String,
    addOptionText: String,
    onSelectItem: (String) -> Unit,
    onClickAddOption: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedItem,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("নির্বাচন করুন") },
            trailingIcon = {
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        onSelectItem(item)
                        expanded = false
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                text = {
                    Text(
                        text = addOptionText,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = {
                    expanded = false
                    onClickAddOption()
                }
            )
        }
    }
}
