package com.hisab.assistant.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.ceil

private val NavyHeaderColor = Color(0xFF131C80)
private val LightBlueIndicator = Color(0xFF313EA8)
private val WhiteOnNavy = Color.White

private val DarkCanvasBg = Color(0xFF0A0A0B)
private val CardTaupeGray = Color(0xFF8A8582)
private val CardSubBarOlive = Color(0xFF566B52)
private val NeonLimeAccent = Color(0xFFD6FF1A)
private val BalanceGreenDark = Color(0xFF157A3D)
private val ExpenseRedDark = Color(0xFFC82828)

private enum class AppRoute(val title: String) {
    HOME("হোমপেজ"),
    INCOME("আয়"),
    EXPENSE("ব্যয়"),
    TRANSACTION("লেনদেন"),
    SETTINGS("সেটিংস"),
    PARTY_DETAIL("বিস্তারিত বিবরণ")
}

private enum class LedgerKind(val label: String) {
    SHOP_DUE("দোকানের বাকি"),
    LOAN("ঋণ"),
    RECEIVABLE("আমি পাবো")
}

private enum class EntryCategory {
    INCOME,
    EXPENSE,
    SHOP_DUE,
    LOAN,
    RECEIVABLE
}

private enum class TransactionType {
    EXPENSE_PURCHASE,
    EXPENSE_DEPOSIT,
    LOAN_TOOK,
    LOAN_GAVE,
    LOAN_REPAID_BY_ME,
    LOAN_REPAID_TO_ME
}

private data class EntryDetailItem(
    val id: Int,
    val date: String,
    val typeLabel: String,
    val amount: Double,
    val resultingPartyTotal: Double,
    val note: String = ""
)

private data class GroupedEntry(
    val keyName: String,
    val categoryLabel: String,
    val latestDate: String,
    val latestShortStatus: String,
    val latestNumericValue: Double,
    val isPositive: Boolean,
    val entries: List<EntryDetailItem>
)

private data class RecentActivityItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val date: String,
    val amountText: String,
    val isPositive: Boolean,
    val linkedGroupKey: String? = null,
    val linkedCategoryLabel: String? = null
)

private data class DriveAccountBackupRecord(
    val gmail: String,
    val loginCount: Int,
    val lastBackupDate: String,
    val totalIncome: Double,
    val totalExpense: Double,
    val totalShopDue: Double,
    val totalLoanDue: Double,
    val totalReceivable: Double,
    val incomeSources: List<String>,
    val expenseSources: List<String>,
    val shopNames: List<String>,
    val loanLenders: List<String>,
    val receivablePersons: List<String>,
    val incomeGroups: List<GroupedEntry>,
    val expenseGroups: List<GroupedEntry>,
    val shopDueGroups: List<GroupedEntry>,
    val loanGroups: List<GroupedEntry>,
    val receivableGroups: List<GroupedEntry>,
    val recentActivities: List<RecentActivityItem>
)

private fun currentDateFormatted(): String {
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

private fun formatTakaWord(value: Double): String {
    val clean = if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.getDefault(), "%.2f", value)
    }
    return "$clean টাকা"
}

private fun saveProfilePhoto(context: Context, uri: Uri): String? {
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.filesDir, "user_profile_photo.jpg")
        FileOutputStream(file).use { out ->
            input.copyTo(out)
        }
        input.close()
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

private fun loadProfilePhoto(path: String?): ImageBitmap? {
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
    var previousRouteBeforeDetail by remember { mutableStateOf(AppRoute.HOME) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var fullName by remember { mutableStateOf("ব্যবহারকারী") }
    var username by remember { mutableStateOf("hisab_user") }
    var phoneNumber by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    val accountCreatedDate by remember { mutableStateOf(currentDateFormatted()) }

    // গুগল সাইন-ইন ও ড্রাইভ ব্যাকআপ স্টেট
    var signedInGmail by remember { mutableStateOf<String?>(null) }
    var showGoogleSignInDialog by remember { mutableStateOf(false) }
    var gmailInput by remember { mutableStateOf("") }
    var gmailError by remember { mutableStateOf<String?>(null) }

    // প্রতিটি জিমেইলের জন্য সংরক্ষিত ড্রাইভ ব্যাকআপ রেকর্ড (প্রথম লগিনে তৈরি হয়, পরবর্তী লগিনে ইমপোর্ট বা নতুন শুরু করা যায়)
    val driveBackupsByGmail = remember { mutableStateOf>(emptyMap()) }
    var pendingImportBackup by remember { mutableStateOf<DriveAccountBackupRecord?>(null) }
    var showImportConfirmDialog by remember { mutableStateOf(false) }

    var profilePhotoPath by remember {
        mutableStateOf<String?>(
            File(context.filesDir, "user_profile_photo.jpg").takeIf { it.exists() }?.absolutePath
        )
    }
    val profileBitmap = remember(profilePhotoPath) { loadProfilePhoto(profilePhotoPath) }

    val incomeSources = remember { mutableStateListOf("বিক্রয়", "বেতন", "কমিশন", "ভাড়া") }
    val expenseSources = remember { mutableStateListOf("খাবার", "যাতায়াত", "দোকান ভাড়া", "বিদ্যুৎ বিল") }
    val shopNames = remember { mutableStateListOf("রাব্বি স্টোর", "বিসমিল্লাহ স্টোর", "মদিনা ট্রেডার্স") }
    val loanLenders = remember { mutableStateListOf("করিম সাহেব", "রহিম ভাই") }
    val receivablePersons = remember { mutableStateListOf("সুমন", "জাহিদ", "ফাহিম") }

    val incomeGroups = remember { mutableStateListOf<GroupedEntry>() }
    val expenseGroups = remember { mutableStateListOf<GroupedEntry>() }
    val shopDueGroups = remember { mutableStateListOf<GroupedEntry>() }
    val loanGroups = remember { mutableStateListOf<GroupedEntry>() }
    val receivableGroups = remember { mutableStateListOf<GroupedEntry>() }

    val recentActivities = remember { mutableStateListOf<RecentActivityItem>() }
    var nextActivityId by remember { mutableIntStateOf(1) }

    var selectedDetailGroup by remember { mutableStateOf<GroupedEntry?>(null) }
    var nextEntryId by remember { mutableIntStateOf(1) }

    var totalIncome by remember { mutableStateOf(0.0) }
    var totalExpense by remember { mutableStateOf(0.0) }
    var totalShopDue by remember { mutableStateOf(0.0) }
    var totalLoanDue by remember { mutableStateOf(0.0) }
    var totalReceivable by remember { mutableStateOf(0.0) }

    val currentBalance = (totalIncome - totalExpense).coerceAtLeast(0.0)

    fun appendRecentActivity(
        title: String,
        subtitle: String,
        date: String,
        amountText: String,
        isPositive: Boolean,
        linkedGroupKey: String? = null,
        linkedCategoryLabel: String? = null
    ) {
        recentActivities.add(
            0,
            RecentActivityItem(
                id = nextActivityId++,
                title = title,
                subtitle = subtitle,
                date = date,
                amountText = amountText,
                isPositive = isPositive,
                linkedGroupKey = linkedGroupKey,
                linkedCategoryLabel = linkedCategoryLabel
            )
        )
    }

    fun syncCurrentBackupToDrive(gmail: String, newLoginCount: Int? = null) {
        val cleanMail = gmail.trim().lowercase(Locale.getDefault())
        if (cleanMail.isBlank()) return
        val existing = driveBackupsByGmail.value[cleanMail]
        val updatedRecord = DriveAccountBackupRecord(
            gmail = cleanMail,
            loginCount = newLoginCount ?: (existing?.loginCount ?: 1),
            lastBackupDate = currentDateFormatted(),
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            totalShopDue = totalShopDue,
            totalLoanDue = totalLoanDue,
            totalReceivable = totalReceivable,
            incomeSources = incomeSources.toList(),
            expenseSources = expenseSources.toList(),
            shopNames = shopNames.toList(),
            loanLenders = loanLenders.toList(),
            receivablePersons = receivablePersons.toList(),
            incomeGroups = incomeGroups.toList(),
            expenseGroups = expenseGroups.toList(),
            shopDueGroups = shopDueGroups.toList(),
            loanGroups = loanGroups.toList(),
            receivableGroups = receivableGroups.toList(),
            recentActivities = recentActivities.toList()
        )
        driveBackupsByGmail.value = driveBackupsByGmail.value + (cleanMail to updatedRecord)
    }

    fun updateTotalsAndGroups(
        category: EntryCategory,
        transType: TransactionType,
        partyName: String,
        amount: Double,
        date: String = currentDateFormatted(),
        note: String = ""
    ) {
        val cleanName = partyName.trim().ifBlank { "অজ্ঞাত পক্ষ" }
        when (category) {
            EntryCategory.INCOME -> {
                totalIncome += amount
                val idx = incomeGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                val newTotal = if (idx >= 0) incomeGroups[idx].latestNumericValue + amount else amount
                val detail = EntryDetailItem(nextEntryId++, date, "আয়", amount, newTotal, note)
                if (idx >= 0) {
                    incomeGroups[idx] = incomeGroups[idx].copy(
                        latestDate = date,
                        latestShortStatus = "মোট আয়: ${formatTk(newTotal)}",
                        latestNumericValue = newTotal,
                        entries = listOf(detail) + incomeGroups[idx].entries
                    )
                } else {
                    incomeGroups.add(
                        0,
                        GroupedEntry(cleanName, "আয়", date, "মোট আয়: ${formatTk(newTotal)}", newTotal, true, listOf(detail))
                    )
                }
                appendRecentActivity(cleanName, note.ifBlank { "আয় যুক্ত হয়েছে" }, date, "+${formatTk(amount)}", true, cleanName, "আয়")
            }
            EntryCategory.EXPENSE -> {
                totalExpense += amount
                val idx = expenseGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                val newTotal = if (idx >= 0) expenseGroups[idx].latestNumericValue + amount else amount
                val detail = EntryDetailItem(nextEntryId++, date, "ব্যয়", amount, newTotal, note)
                if (idx >= 0) {
                    expenseGroups[idx] = expenseGroups[idx].copy(
                        latestDate = date,
                        latestShortStatus = "মোট ব্যয়: ${formatTk(newTotal)}",
                        latestNumericValue = newTotal,
                        entries = listOf(detail) + expenseGroups[idx].entries
                    )
                } else {
                    expenseGroups.add(
                        0,
                        GroupedEntry(cleanName, "ব্যয়", date, "মোট ব্যয়: ${formatTk(newTotal)}", newTotal, false, listOf(detail))
                    )
                }
                appendRecentActivity(cleanName, note.ifBlank { "ব্যয় যুক্ত হয়েছে" }, date, "-${formatTk(amount)}", false, cleanName, "ব্যয়")
            }
            EntryCategory.SHOP_DUE -> {
                val idx = shopDueGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                val currentDue = if (idx >= 0) shopDueGroups[idx].latestNumericValue else 0.0
                val newDue = if (transType == TransactionType.EXPENSE_PURCHASE) {
                    currentDue + amount
                } else {
                    (currentDue - amount).coerceAtLeast(0.0)
                }
                totalShopDue = (totalShopDue + (newDue - currentDue)).coerceAtLeast(0.0)
                val typeLabel = if (transType == TransactionType.EXPENSE_PURCHASE) "নতুন বাকি" else "জমা"
                val detail = EntryDetailItem(nextEntryId++, date, typeLabel, amount, newDue, note)
                val statusText = if (newDue > 0.0) "মোট বাকি: ${formatTk(newDue)}" else "হিসাব শোধ (ব্যালেন্স ০)"
                if (idx >= 0) {
                    shopDueGroups[idx] = shopDueGroups[idx].copy(
                        latestDate = date,
                        latestShortStatus = statusText,
                        latestNumericValue = newDue,
                        entries = listOf(detail) + shopDueGroups[idx].entries
                    )
                } else {
                    shopDueGroups.add(
                        0,
                        GroupedEntry(cleanName, "দোকানের বাকি", date, statusText, newDue, false, listOf(detail))
                    )
                }
                appendRecentActivity(cleanName, "$typeLabel • মোট বাকি ${formatTk(newDue)}", date, formatTk(amount), transType == TransactionType.EXPENSE_DEPOSIT, cleanName, "দোকানের বাকি")
            }
            EntryCategory.LOAN -> {
                val idx = loanGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                val currentLoan = if (idx >= 0) loanGroups[idx].latestNumericValue else 0.0
                val newLoan = if (transType == TransactionType.LOAN_TOOK) {
                    currentLoan + amount
                } else {
                    (currentLoan - amount).coerceAtLeast(0.0)
                }
                totalLoanDue = (totalLoanDue + (newLoan - currentLoan)).coerceAtLeast(0.0)
                val typeLabel = if (transType == TransactionType.LOAN_TOOK) "ঋণ নিলেন" else "ঋণ পরিশোধ"
                val detail = EntryDetailItem(nextEntryId++, date, typeLabel, amount, newLoan, note)
                val statusText = if (newLoan > 0.0) "মোট ঋণ: ${formatTk(newLoan)}" else "ঋণ শোধ (ব্যালেন্স ০)"
                if (idx >= 0) {
                    loanGroups[idx] = loanGroups[idx].copy(
                        latestDate = date,
                        latestShortStatus = statusText,
                        latestNumericValue = newLoan,
                        entries = listOf(detail) + loanGroups[idx].entries
                    )
                } else {
                    loanGroups.add(
                        0,
                        GroupedEntry(cleanName, "ঋণ", date, statusText, newLoan, false, listOf(detail))
                    )
                }
                appendRecentActivity(cleanName, "$typeLabel • মোট ঋণ ${formatTk(newLoan)}", date, formatTk(amount), transType == TransactionType.LOAN_REPAID_BY_ME, cleanName, "ঋণ")
            }
            EntryCategory.RECEIVABLE -> {
                val idx = receivableGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                val currentRec = if (idx >= 0) receivableGroups[idx].latestNumericValue else 0.0
                val newRec = if (transType == TransactionType.LOAN_REPAID_TO_ME) {
                    (currentRec - amount).coerceAtLeast(0.0)
                } else {
                    currentRec + amount
                }
                totalReceivable = (totalReceivable + (newRec - currentRec)).coerceAtLeast(0.0)
                val typeLabel = if (transType == TransactionType.LOAN_GAVE) "পাওনা যোগ" else "পাওনা আদায়"
                val detail = EntryDetailItem(nextEntryId++, date, typeLabel, amount, newRec, note)
                val statusText = if (newRec > 0.0) "মোট পাওনা: ${formatTk(newRec)}" else "পাওনা শোধ (ব্যালেন্স ০)"
                if (idx >= 0) {
                    receivableGroups[idx] = receivableGroups[idx].copy(
                        latestDate = date,
                        latestShortStatus = statusText,
                        latestNumericValue = newRec,
                        entries = listOf(detail) + receivableGroups[idx].entries
                    )
                } else {
                    receivableGroups.add(
                        0,
                        GroupedEntry(cleanName, "আমি পাবো", date, statusText, newRec, true, listOf(detail))
                    )
                }
                appendRecentActivity(cleanName, "$typeLabel • মোট পাওনা ${formatTk(newRec)}", date, formatTk(amount), true, cleanName, "আমি পাবো")
            }
        }

        // সাইন-ইন করা থাকলে নতুন হিসাব স্বয়ংক্রিয়ভাবে গুগল ড্রাইভ ব্যাকআপে যুক্ত হবে
        signedInGmail?.let { syncCurrentBackupToDrive(it) }
    }

    fun ensurePartyOrSourceExists(category: EntryCategory, name: String) {
        val clean = name.trim()
        if (clean.isBlank()) return
        when (category) {
            EntryCategory.INCOME -> if (incomeSources.none { it.equals(clean, ignoreCase = true) }) incomeSources.add(clean)
            EntryCategory.EXPENSE -> if (expenseSources.none { it.equals(clean, ignoreCase = true) }) expenseSources.add(clean)
            EntryCategory.SHOP_DUE -> if (shopNames.none { it.equals(clean, ignoreCase = true) }) shopNames.add(clean)
            EntryCategory.LOAN -> if (loanLenders.none { it.equals(clean, ignoreCase = true) }) loanLenders.add(clean)
            EntryCategory.RECEIVABLE -> if (receivablePersons.none { it.equals(clean, ignoreCase = true) }) receivablePersons.add(clean)
        }
        signedInGmail?.let { syncCurrentBackupToDrive(it) }
    }

    fun mergeBackupIntoCurrentLedger(backup: DriveAccountBackupRecord) {
        // উৎস ও নাম তালিকা মার্জ
        backup.incomeSources.forEach { ensurePartyOrSourceExists(EntryCategory.INCOME, it) }
        backup.expenseSources.forEach { ensurePartyOrSourceExists(EntryCategory.EXPENSE, it) }
        backup.shopNames.forEach { ensurePartyOrSourceExists(EntryCategory.SHOP_DUE, it) }
        backup.loanLenders.forEach { ensurePartyOrSourceExists(EntryCategory.LOAN, it) }
        backup.receivablePersons.forEach { ensurePartyOrSourceExists(EntryCategory.RECEIVABLE, it) }

        // পুরোনো হিসাবের এন্ট্রিগুলো বর্তমান হিসাবের সাথে যুক্ত করা
        backup.incomeGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                updateTotalsAndGroups(
                    category = EntryCategory.INCOME,
                    transType = TransactionType.EXPENSE_PURCHASE,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" }
                )
            }
        }

        backup.expenseGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                updateTotalsAndGroups(
                    category = EntryCategory.EXPENSE,
                    transType = TransactionType.EXPENSE_PURCHASE,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" }
                )
            }
        }

        backup.shopDueGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                val isDeposit = entry.typeLabel.contains("জমা")
                updateTotalsAndGroups(
                    category = EntryCategory.SHOP_DUE,
                    transType = if (isDeposit) TransactionType.EXPENSE_DEPOSIT else TransactionType.EXPENSE_PURCHASE,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" }
                )
            }
        }

        backup.loanGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                val isRepaid = entry.typeLabel.contains("পরিশোধ")
                updateTotalsAndGroups(
                    category = EntryCategory.LOAN,
                    transType = if (isRepaid) TransactionType.LOAN_REPAID_BY_ME else TransactionType.LOAN_TOOK,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" }
                )
            }
        }

        backup.receivableGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                val isRepaid = entry.typeLabel.contains("আদায়") || entry.typeLabel.contains("পরিশোধ")
                updateTotalsAndGroups(
                    category = EntryCategory.RECEIVABLE,
                    transType = if (isRepaid) TransactionType.LOAN_REPAID_TO_ME else TransactionType.LOAN_GAVE,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" }
                )
            }
        }

        syncCurrentBackupToDrive(backup.gmail)
    }

    fun handleGoogleSignIn(rawGmail: String) {
        val cleanMail = rawGmail.trim().lowercase(Locale.getDefault())
        if (cleanMail.isBlank() || !cleanMail.contains("@")) {
            gmailError = "সঠিক জিমেইল ঠিকানা লিখুন।"
            return
        }

        gmailError = null
        emailAddress = cleanMail
        signedInGmail = cleanMail
        showGoogleSignInDialog = false

        val existingBackup = driveBackupsByGmail.value[cleanMail]
        if (existingBackup == null) {
            // প্রথমবার লগিন: কিছু চেক করবে না, শুধু ব্যাকআপ প্রসেস তৈরি করবে
            syncCurrentBackupToDrive(gmail = cleanMail, newLoginCount = 1)
            scope.launch {
                snackbarHostState.showSnackbar("$cleanMail দিয়ে প্রথমবার লগিন হয়েছে। গুগল ড্রাইভ ব্যাকআপ প্রসেস তৈরি করা হয়েছে।")
            }
        } else {
            // দ্বিতীয় ও পরবর্তী লগিন: লগিন কাউন্ট বাড়িয়ে পুরোনো ব্যাকআপ ইমপোর্টের অপশন দেখাবে
            val updatedCount = existingBackup.loginCount + 1
            driveBackupsByGmail.value = driveBackupsByGmail.value + (cleanMail to existingBackup.copy(loginCount = updatedCount))
            pendingImportBackup = existingBackup
            showImportConfirmDialog = true
        }
    }

    fun openPartyDetail(group: GroupedEntry, fromRoute: AppRoute) {
        selectedDetailGroup = group
        previousRouteBeforeDetail = fromRoute
        currentRoute = AppRoute.PARTY_DETAIL
    }

    fun openDetailByActivity(item: RecentActivityItem) {
        if (item.linkedGroupKey != null && item.linkedCategoryLabel != null) {
            val allGroups = incomeGroups + expenseGroups + shopDueGroups + loanGroups + receivableGroups
            val found = allGroups.firstOrNull {
                it.keyName == item.linkedGroupKey && it.categoryLabel == item.linkedCategoryLabel
            }
            if (found != null) {
                openPartyDetail(found, AppRoute.HOME)
            }
        }
    }

    if (showGoogleSignInDialog) {
        AlertDialog(
            onDismissRequest = { showGoogleSignInDialog = false },
            title = { Text("গুগল দিয়ে সাইন ইন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "আপনার হিসাব গুগল ড্রাইভে ব্যাকআপ রাখতে জিমেইল ঠিকানা দিন:",
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = gmailInput,
                        onValueChange = {
                            gmailInput = it
                            gmailError = null
                        },
                        label = { Text("জিমেইল (example@gmail.com)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (gmailError != null) {
                        Text(text = gmailError!!, color = ExpenseRedDark, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { handleGoogleSignIn(gmailInput) }) {
                    Text("সাইন ইন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoogleSignInDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (showImportConfirmDialog && pendingImportBackup != null) {
        val backup = pendingImportBackup!!
        AlertDialog(
            onDismissRequest = {
                showImportConfirmDialog = false
                pendingImportBackup = null
            },
            title = { Text("পুরোনো হিসাব ইমপোর্ট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "${backup.gmail} অ্যাকাউন্টের গুগল ড্রাইভে পুরোনো ব্যাকআপ (${backup.lastBackupDate}) পাওয়া গেছে। পুরোনো হিসাব ইমপোর্ট করতে চান? ইমপোর্ট করলে নতুন হিসাব এর সাথে যুক্ত হতে থাকবে, না চাইলে নতুন হিসাব শুরু হবে।",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mergeBackupIntoCurrentLedger(backup)
                        showImportConfirmDialog = false
                        pendingImportBackup = null
                        scope.launch {
                            snackbarHostState.showSnackbar("পুরোনো হিসাব ইমপোর্ট করা হয়েছে। নতুন হিসাব এর সাথে যুক্ত হবে।")
                        }
                    }
                ) {
                    Text("ইমপোর্ট করুন")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showImportConfirmDialog = false
                        pendingImportBackup = null
                        syncCurrentBackupToDrive(backup.gmail)
                        scope.launch {
                            snackbarHostState.showSnackbar("নতুন হিসাব শুরু করা হয়েছে এবং ড্রাইভ ব্যাকআপ সক্রিয় আছে।")
                        }
                    }
                ) {
                    Text("নতুন হিসাব শুরু")
                }
            }
        )
    }

    Scaffold(
        containerColor = if (currentRoute == AppRoute.HOME) DarkCanvasBg else MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyHeaderColor,
                    titleContentColor = WhiteOnNavy,
                    navigationIconContentColor = WhiteOnNavy,
                    actionIconContentColor = WhiteOnNavy
                ),
                navigationIcon = {
                    if (currentRoute == AppRoute.PARTY_DETAIL) {
                        IconButton(onClick = { currentRoute = previousRouteBeforeDetail }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    }
                },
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "User ঃ $username",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = WhiteOnNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = signedInGmail ?: "হিসাব শুরুঃ $accountCreatedDate",
                                fontSize = 11.sp,
                                color = WhiteOnNavy.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            gmailInput = signedInGmail ?: emailAddress
                            gmailError = null
                            showGoogleSignInDialog = true
                        }
                    ) {
                        Icon(
                            imageVector = if (signedInGmail != null) Icons.Filled.CloudDone else Icons.Filled.Login,
                            contentDescription = "গুগল সাইন ইন"
                        )
                    }
                    IconButton(onClick = { scope.launch { snackbarHostState.showSnackbar("কোনো নোটিফিকেশন নেই") } }) {
                        Icon(Icons.Filled.Notifications, contentDescription = "নোটিফিকেশন")
                    }
                    IconButton(
                        onClick = {
                            signedInGmail = null
                            scope.launch { snackbarHostState.showSnackbar("সাইন আউট সম্পন্ন হয়েছে") }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "লগআউট")
                    }
                }
            )
        },
        bottomBar = {
            if (currentRoute != AppRoute.PARTY_DETAIL) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = WhiteOnNavy,
                    selectedTextColor = WhiteOnNavy,
                    indicatorColor = LightBlueIndicator,
                    unselectedIconColor = WhiteOnNavy.copy(alpha = 0.72f),
                    unselectedTextColor = WhiteOnNavy.copy(alpha = 0.72f)
                )
                NavigationBar(
                    containerColor = NavyHeaderColor,
                    contentColor = WhiteOnNavy
                ) {
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.HOME,
                        onClick = { currentRoute = AppRoute.HOME },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("হোমপেজ", maxLines = 1) },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.INCOME,
                        onClick = { currentRoute = AppRoute.INCOME },
                        icon = { Icon(Icons.Filled.RemoveCircleOutline, contentDescription = null) },
                        label = { Text("আয়", maxLines = 1) },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.EXPENSE,
                        onClick = { currentRoute = AppRoute.EXPENSE },
                        icon = { Icon(Icons.Filled.RemoveCircleOutline, contentDescription = null) },
                        label = { Text("ব্যয়", maxLines = 1) },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.TRANSACTION,
                        onClick = { currentRoute = AppRoute.TRANSACTION },
                        icon = { Icon(Icons.Filled.SwapHoriz, contentDescription = null) },
                        label = { Text("লেনদেন", maxLines = 1) },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.SETTINGS,
                        onClick = { currentRoute = AppRoute.SETTINGS },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                        label = { Text("সেটিংস", maxLines = 1) },
                        colors = navColors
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
                    HomeDashboardScreen(
                        fullName = fullName,
                        startDate = accountCreatedDate,
                        currentBalance = currentBalance,
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        totalShopDue = totalShopDue,
                        totalLoanDue = totalLoanDue,
                        totalReceivable = totalReceivable,
                        recentActivities = recentActivities,
                        onNavigate = { currentRoute = it },
                        onOpenActivityDetail = { openDetailByActivity(it) }
                    )
                }

                AppRoute.INCOME -> {
                    HiddenFormWithPaginatedListScreen(
                        addButtonTitle = "আয় যুক্ত করুন",
                        listSectionTitle = "আয়ের লিস্ট",
                        selectorLabel = "আয়ের উৎস নির্বাচন করুন",
                        amountLabel = "টাকার পরিমাণ",
                        submitButtonLabel = "আয় জমা দিন",
                        options = incomeSources,
                        groups = incomeGroups,
                        onAddOption = { ensurePartyOrSourceExists(EntryCategory.INCOME, it) },
                        onSubmitSimpleEntry = { src, amt, note ->
                            updateTotalsAndGroups(EntryCategory.INCOME, TransactionType.EXPENSE_PURCHASE, src, amt, currentDateFormatted(), note)
                            scope.launch { snackbarHostState.showSnackbar("আয় যুক্ত হয়েছে") }
                        },
                        onSelectGroup = { openPartyDetail(it, AppRoute.INCOME) }
                    )
                }

                AppRoute.EXPENSE -> {
                    HiddenFormWithPaginatedListScreen(
                        addButtonTitle = "ব্যয় যুক্ত করুন",
                        listSectionTitle = "ব্যয়ের লিস্ট",
                        selectorLabel = "ব্যয়ের খাত নির্বাচন করুন",
                        amountLabel = "টাকার পরিমাণ",
                        submitButtonLabel = "ব্যয় জমা দিন",
                        options = expenseSources,
                        groups = expenseGroups,
                        onAddOption = { ensurePartyOrSourceExists(EntryCategory.EXPENSE, it) },
                        onSubmitSimpleEntry = { src, amt, note ->
                            updateTotalsAndGroups(EntryCategory.EXPENSE, TransactionType.EXPENSE_PURCHASE, src, amt, currentDateFormatted(), note)
                            scope.launch { snackbarHostState.showSnackbar("ব্যয় যুক্ত হয়েছে") }
                        },
                        onSelectGroup = { openPartyDetail(it, AppRoute.EXPENSE) }
                    )
                }

                AppRoute.TRANSACTION -> {
                    TransactionPageScreen(
                        shopNames = shopNames,
                        loanLenders = loanLenders,
                        receivablePersons = receivablePersons,
                        shopDueGroups = shopDueGroups,
                        loanGroups = loanGroups,
                        receivableGroups = receivableGroups,
                        onAddParty = { kind, name ->
                            val cat = when (kind) {
                                LedgerKind.SHOP_DUE -> EntryCategory.SHOP_DUE
                                LedgerKind.LOAN -> EntryCategory.LOAN
                                LedgerKind.RECEIVABLE -> EntryCategory.RECEIVABLE
                            }
                            ensurePartyOrSourceExists(cat, name)
                        },
                        onSaveShopDue = { shop, dueAmt, isDeposit, note ->
                            val tType = if (isDeposit) TransactionType.EXPENSE_DEPOSIT else TransactionType.EXPENSE_PURCHASE
                            updateTotalsAndGroups(EntryCategory.SHOP_DUE, tType, shop, dueAmt, currentDateFormatted(), note)
                            scope.launch { snackbarHostState.showSnackbar("দোকানের হিসাব যুক্ত হয়েছে") }
                        },
                        onSaveLoanOrReceivable = { kind, person, amt, isRepayment, note ->
                            val cat = if (kind == LedgerKind.LOAN) EntryCategory.LOAN else EntryCategory.RECEIVABLE
                            val tType = if (kind == LedgerKind.LOAN) {
                                if (isRepayment) TransactionType.LOAN_REPAID_BY_ME else TransactionType.LOAN_TOOK
                            } else {
                                if (isRepayment) TransactionType.LOAN_REPAID_TO_ME else TransactionType.LOAN_GAVE
                            }
                            updateTotalsAndGroups(cat, tType, person, amt, currentDateFormatted(), note)
                            scope.launch { snackbarHostState.showSnackbar("লেনদেন যুক্ত হয়েছে") }
                        },
                        onSelectGroup = { openPartyDetail(it, AppRoute.TRANSACTION) }
                    )
                }

                AppRoute.SETTINGS -> {
                    SettingsManagementScreen(
                        fullName = fullName,
                        username = username,
                        phoneNumber = phoneNumber,
                        emailAddress = emailAddress,
                        birthDate = birthDate,
                        signedInGmail = signedInGmail,
                        backupRecord = signedInGmail?.let { driveBackupsByGmail.value[it.lowercase(Locale.getDefault())] },
                        profileBitmap = profileBitmap,
                        onOpenGoogleSignIn = {
                            gmailInput = signedInGmail ?: emailAddress
                            gmailError = null
                            showGoogleSignInDialog = true
                        },
                        onBackupNow = {
                            val activeMail = signedInGmail ?: emailAddress
                            if (activeMail.isBlank() || !activeMail.contains("@")) {
                                scope.launch { snackbarHostState.showSnackbar("আগে গুগল দিয়ে সাইন ইন করুন।") }
                            } else {
                                syncCurrentBackupToDrive(activeMail)
                                scope.launch { snackbarHostState.showSnackbar("$activeMail-এর গুগল ড্রাইভ ব্যাকআপ আপডেট হয়েছে।") }
                            }
                        },
                        onCheckImportFromDrive = {
                            val activeMail = signedInGmail ?: emailAddress
                            val saved = driveBackupsByGmail.value[activeMail.trim().lowercase(Locale.getDefault())]
                            if (saved != null) {
                                pendingImportBackup = saved
                                showImportConfirmDialog = true
                            } else {
                                scope.launch { snackbarHostState.showSnackbar("এই জিমেইলের জন্য কোনো পুরোনো ব্যাকআপ পাওয়া যায়নি।") }
                            }
                        },
                        onPickPhoto = { uri ->
                            val saved = saveProfilePhoto(context, uri)
                            if (saved != null) {
                                profilePhotoPath = saved
                                scope.launch { snackbarHostState.showSnackbar("ছবি যুক্ত করা হয়েছে") }
                            }
                        },
                        onRemovePhoto = {
                            profilePhotoPath?.let { path -> runCatching { File(path).delete() } }
                            profilePhotoPath = null
                            scope.launch { snackbarHostState.showSnackbar("ছবি সরানো হয়েছে") }
                        },
                        onSaveProfile = { n, u, p, e, b ->
                            fullName = n.trim().ifBlank { "ব্যবহারকারী" }
                            username = u.trim().ifBlank { "hisab_user" }
                            phoneNumber = p.trim()
                            emailAddress = e.trim()
                            birthDate = b.trim()
                            signedInGmail?.let { syncCurrentBackupToDrive(it) }
                            scope.launch { snackbarHostState.showSnackbar("সেটিংস সংরক্ষণ করা হয়েছে") }
                        },
                        incomeSources = incomeSources,
                        expenseSources = expenseSources,
                        shopNames = shopNames,
                        loanLenders = loanLenders,
                        receivablePersons = receivablePersons,
                        onAddIncomeSource = { ensurePartyOrSourceExists(EntryCategory.INCOME, it) },
                        onAddExpenseSource = { ensurePartyOrSourceExists(EntryCategory.EXPENSE, it) },
                        onAddShopName = { ensurePartyOrSourceExists(EntryCategory.SHOP_DUE, it) },
                        onAddLoanLender = { ensurePartyOrSourceExists(EntryCategory.LOAN, it) },
                        onAddReceivablePerson = { ensurePartyOrSourceExists(EntryCategory.RECEIVABLE, it) },
                        onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                    )
                }

                AppRoute.PARTY_DETAIL -> {
                    val activeGroup = selectedDetailGroup
                    if (activeGroup == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("কোনো বিবরণ পাওয়া যায়নি")
                        }
                    } else {
                        val latestGroup = (incomeGroups + expenseGroups + shopDueGroups + loanGroups + receivableGroups)
                            .firstOrNull {
                                it.keyName == activeGroup.keyName && it.categoryLabel == activeGroup.categoryLabel
                            } ?: activeGroup

                        PartyDetailHistoryScreen(group = latestGroup)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDashboardScreen(
    fullName: String,
    startDate: String,
    currentBalance: Double,
    totalIncome: Double,
    totalExpense: Double,
    totalShopDue: Double,
    totalLoanDue: Double,
    totalReceivable: Double,
    recentActivities: List<RecentActivityItem>,
    onNavigate: (AppRoute) -> Unit,
    onOpenActivityDetail: (RecentActivityItem) -> Unit
) {
    var currentPage by remember { mutableIntStateOf(0) }
    val pageSize = 10
    val totalPages = maxOf(1, ceil(recentActivities.size.toDouble() / pageSize).toInt())
    if (currentPage >= totalPages) currentPage = totalPages - 1
    val pagedActivities = recentActivities.drop(currentPage * pageSize).take(pageSize)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvasBg),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "স্বাগতম, $fullName",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "আপনার দৈনিক হিসাব $startDate থেকে সংরক্ষিত হচ্ছে।",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        item {
            CompactImageCardDesign(
                currentBalance = currentBalance,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                totalShopDue = totalShopDue,
                totalLoanDue = totalLoanDue,
                totalReceivable = totalReceivable,
                onIncomeClick = { onNavigate(AppRoute.INCOME) },
                onExpenseClick = { onNavigate(AppRoute.EXPENSE) },
                onShopDueClick = { onNavigate(AppRoute.TRANSACTION) },
                onLoanClick = { onNavigate(AppRoute.TRANSACTION) },
                onReceivableClick = { onNavigate(AppRoute.TRANSACTION) }
            )
        }

        item {
            Text(
                text = "সাম্প্রতিক হিসাব",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeonLimeAccent,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        if (pagedActivities.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1B1E)),
                    border = BorderStroke(1.dp, Color(0xFF2D2F34))
                ) {
                    Text(
                        text = "এখনো কোনো সাম্প্রতিক হিসাব যুক্ত করা হয়নি।",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else {
            items(pagedActivities, key = { it.id }) { item ->
                RecentActivityRowCard(
                    item = item,
                    onClick = { onOpenActivityDetail(item) }
                )
            }
        }

        if (recentActivities.size > pageSize) {
            item {
                PaginationBar(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onPrev = { if (currentPage > 0) currentPage-- },
                    onNext = { if (currentPage < totalPages - 1) currentPage++ }
                )
            }
        }
    }
}

@Composable
private fun CompactImageCardDesign(
    currentBalance: Double,
    totalIncome: Double,
    totalExpense: Double,
    totalShopDue: Double,
    totalLoanDue: Double,
    totalReceivable: Double,
    onIncomeClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onShopDueClick: () -> Unit,
    onLoanClick: () -> Unit,
    onReceivableClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardTaupeGray),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "বর্তমান ব্যালেন্স",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formatTk(currentBalance),
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NeonLimeAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(NeonLimeAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        MoneyBagIconMark(
                            tint = Color(0xFF111214),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = Color.White.copy(alpha = 0.22f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onIncomeClick)
                        .padding(vertical = 1.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3E3B39)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "মোট আয়",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }

                    Text(
                        text = formatTakaWord(totalIncome),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = Color.White.copy(alpha = 0.22f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onExpenseClick)
                        .padding(vertical = 1.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3E3B39)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "মোট ব্যয়",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }

                    Text(
                        text = formatTakaWord(totalExpense),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardSubBarOlive),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onShopDueClick)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "দোকানের বাকি",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = formatTk(totalShopDue),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                VerticalDivider(
                    modifier = Modifier.height(32.dp),
                    thickness = 0.8.dp,
                    color = Color.White.copy(alpha = 0.22f)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onLoanClick)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "ঋণ (পাবে)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = formatTk(totalLoanDue),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                VerticalDivider(
                    modifier = Modifier.height(32.dp),
                    thickness = 0.8.dp,
                    color = Color.White.copy(alpha = 0.22f)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onReceivableClick)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        HandCoinMark(
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "আমি পাবো",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = formatTk(totalReceivable),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MoneyBagIconMark(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tiePath = Path().apply {
            moveTo(w * 0.34f, h * 0.14f)
            lineTo(w * 0.66f, h * 0.14f)
            lineTo(w * 0.56f, h * 0.28f)
            lineTo(w * 0.44f, h * 0.28f)
            close()
        }
        drawPath(path = tiePath, color = tint)

        val bagPath = Path().apply {
            moveTo(w * 0.42f, h * 0.30f)
            quadraticTo(w * 0.14f, h * 0.44f, w * 0.18f, h * 0.76f)
            quadraticTo(w * 0.21f, h * 0.90f, w * 0.50f, h * 0.90f)
            quadraticTo(w * 0.79f, h * 0.90f, w * 0.82f, h * 0.76f)
            quadraticTo(w * 0.86f, h * 0.44f, w * 0.58f, h * 0.30f)
            close()
        }
        drawPath(path = bagPath, color = tint)

        drawLine(
            color = NeonLimeAccent,
            start = Offset(w * 0.50f, h * 0.44f),
            end = Offset(w * 0.50f, h * 0.74f),
            strokeWidth = w * 0.07f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = NeonLimeAccent,
            start = Offset(w * 0.40f, h * 0.52f),
            end = Offset(w * 0.60f, h * 0.52f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun HandCoinMark(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val handPath = Path().apply {
            moveTo(w * 0.10f, h * 0.72f)
            lineTo(w * 0.34f, h * 0.64f)
            lineTo(w * 0.68f, h * 0.68f)
            lineTo(w * 0.90f, h * 0.58f)
            lineTo(w * 0.85f, h * 0.74f)
            lineTo(w * 0.56f, h * 0.88f)
            lineTo(w * 0.10f, h * 0.84f)
            close()
        }
        drawPath(path = handPath, color = tint)

        val coinCenter = Offset(w * 0.50f, h * 0.30f)
        val coinRadius = w * 0.18f
        drawCircle(
            color = tint,
            radius = coinRadius,
            center = coinCenter,
            style = Stroke(width = w * 0.08f)
        )
        drawLine(
            color = tint,
            start = Offset(coinCenter.x, coinCenter.y - coinRadius * 0.75f),
            end = Offset(coinCenter.x, coinCenter.y + coinRadius * 0.75f),
            strokeWidth = w * 0.07f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun RecentActivityRowCard(
    item: RecentActivityItem,
    onClick: () -> Unit
) {
    val amountColor = if (item.isPositive) NeonLimeAccent else Color(0xFFFF8A8A)
    val hasDetail = item.linkedGroupKey != null && item.linkedCategoryLabel != null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (hasDetail) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1B1E)),
        border = BorderStroke(1.dp, Color(0xFF2C2E33))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.subtitle} • ${item.date}",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.70f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = item.amountText,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = amountColor,
                maxLines = 1
            )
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
            .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape)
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
                tint = NavyHeaderColor,
                modifier = Modifier.size(size * 0.62f)
            )
        }
    }
}

@Composable
private fun HiddenFormWithPaginatedListScreen(
    addButtonTitle: String,
    listSectionTitle: String,
    selectorLabel: String,
    amountLabel: String,
    submitButtonLabel: String,
    options: List<String>,
    groups: List<GroupedEntry>,
    onAddOption: (String) -> Unit,
    onSubmitSimpleEntry: (selectedOption: String, amount: Double, note: String) -> Unit,
    onSelectGroup: (GroupedEntry) -> Unit
) {
    var isFormExpanded by remember { mutableStateOf(false) }
    var selectedOption by remember(options) { mutableStateOf(options.firstOrNull() ?: "") }
    var showAddInline by remember { mutableStateOf(false) }
    var newOptionText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var currentPage by remember { mutableIntStateOf(0) }
    val pageSize = 10
    val totalPages = maxOf(1, ceil(groups.size.toDouble() / pageSize).toInt())
    if (currentPage >= totalPages) currentPage = totalPages - 1
    val pagedGroups = groups.drop(currentPage * pageSize).take(pageSize)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = {
                    isFormExpanded = !isFormExpanded
                    errorMsg = null
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyHeaderColor,
                    contentColor = WhiteOnNavy
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(
                    imageVector = if (isFormExpanded) Icons.Filled.Close else Icons.Filled.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isFormExpanded) "ফরম লুকান" else addButtonTitle,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isFormExpanded) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DropdownWithAddOption(
                            label = selectorLabel,
                            items = options,
                            selectedItem = selectedOption,
                            addOptionText = "নতুন যুক্ত করুন",
                            onSelectItem = {
                                selectedOption = it
                                showAddInline = false
                                errorMsg = null
                            },
                            onClickAddOption = { showAddInline = true }
                        )

                        if (showAddInline) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newOptionText,
                                    onValueChange = { newOptionText = it },
                                    label = { Text("নতুন নাম লিখুন") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val clean = newOptionText.trim()
                                        if (clean.isNotEmpty()) {
                                            onAddOption(clean)
                                            selectedOption = clean
                                            newOptionText = ""
                                            showAddInline = false
                                        }
                                    }
                                ) {
                                    Text("যোগ")
                                }
                            }
                        }

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = {
                                amountText = it
                                errorMsg = null
                            },
                            label = { Text(amountLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text("নোট (ঐচ্ছিক)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val amt = amountText.trim().toDoubleOrNull()
                                if (selectedOption.isBlank()) {
                                    errorMsg = "অনুগ্রহ করে একটি নাম বা উৎস নির্বাচন করুন।"
                                    return@Button
                                }
                                if (amt == null || amt <= 0.0) {
                                    errorMsg = "সঠিক টাকার পরিমাণ লিখুন।"
                                    return@Button
                                }
                                onSubmitSimpleEntry(selectedOption, amt, noteText.trim())
                                amountText = ""
                                noteText = ""
                                isFormExpanded = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text(submitButtonLabel, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = listSectionTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyHeaderColor
            )
        }

        if (pagedGroups.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "এখনো কোনো এন্ট্রি যুক্ত করা হয়নি।",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else {
            items(pagedGroups, key = { "${it.categoryLabel}_${it.keyName}" }) { group ->
                GroupedSummaryRowCard(
                    group = group,
                    onClick = { onSelectGroup(group) }
                )
            }
        }

        if (groups.size > pageSize) {
            item {
                PaginationBar(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onPrev = { if (currentPage > 0) currentPage-- },
                    onNext = { if (currentPage < totalPages - 1) currentPage++ }
                )
            }
        }
    }
}

@Composable
private fun TransactionPageScreen(
    shopNames: List<String>,
    loanLenders: List<String>,
    receivablePersons: List<String>,
    shopDueGroups: List<GroupedEntry>,
    loanGroups: List<GroupedEntry>,
    receivableGroups: List<GroupedEntry>,
    onAddParty: (LedgerKind, String) -> Unit,
    onSaveShopDue: (shop: String, dueAmt: Double, isDeposit: Boolean, note: String) -> Unit,
    onSaveLoanOrReceivable: (kind: LedgerKind, person: String, amt: Double, isRepayment: Boolean, note: String) -> Unit,
    onSelectGroup: (GroupedEntry) -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("দোকানদার", "ঋণ", "আমি পাবো")

    val currentKind = when (selectedTabIndex) {
        0 -> LedgerKind.SHOP_DUE
        1 -> LedgerKind.LOAN
        else -> LedgerKind.RECEIVABLE
    }

    val partyOptions = when (currentKind) {
        LedgerKind.SHOP_DUE -> shopNames
        LedgerKind.LOAN -> loanLenders
        LedgerKind.RECEIVABLE -> receivablePersons
    }

    val activeGroups = when (currentKind) {
        LedgerKind.SHOP_DUE -> shopDueGroups
        LedgerKind.LOAN -> loanGroups
        LedgerKind.RECEIVABLE -> receivableGroups
    }

    var isFormExpanded by remember(selectedTabIndex) { mutableStateOf(false) }
    var selectedParty by remember(currentKind, partyOptions) {
        mutableStateOf(partyOptions.firstOrNull() ?: "")
    }
    var showAddPartyBox by remember { mutableStateOf(false) }
    var newPartyName by remember { mutableStateOf("") }

    var primaryAmountText by remember { mutableStateOf("") }
    var isRepaymentCheckbox by remember { mutableStateOf(false) }
    var isDepositCheckbox by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var currentPage by remember(selectedTabIndex) { mutableIntStateOf(0) }
    val pageSize = 10
    val totalPages = maxOf(1, ceil(activeGroups.size.toDouble() / pageSize).toInt())
    if (currentPage >= totalPages) currentPage = totalPages - 1
    val pagedGroups = activeGroups.drop(currentPage * pageSize).take(pageSize)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title, fontWeight = FontWeight.Bold, maxLines = 1) }
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    isFormExpanded = !isFormExpanded
                    errorMsg = null
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyHeaderColor,
                    contentColor = WhiteOnNavy
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(
                    imageVector = if (isFormExpanded) Icons.Filled.Close else Icons.Filled.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isFormExpanded) "ফরম লুকান" else "${tabs[selectedTabIndex]} লেনদেন যুক্ত করুন",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isFormExpanded) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DropdownWithAddOption(
                            label = "${tabs[selectedTabIndex]} নির্বাচন করুন",
                            items = partyOptions,
                            selectedItem = selectedParty,
                            addOptionText = "নতুন নাম যোগ করুন",
                            onSelectItem = {
                                selectedParty = it
                                showAddPartyBox = false
                                errorMsg = null
                            },
                            onClickAddOption = { showAddPartyBox = true }
                        )

                        if (showAddPartyBox) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newPartyName,
                                    onValueChange = { newPartyName = it },
                                    label = { Text("নতুন নাম লিখুন") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val clean = newPartyName.trim()
                                        if (clean.isNotEmpty()) {
                                            onAddParty(currentKind, clean)
                                            selectedParty = clean
                                            newPartyName = ""
                                            showAddPartyBox = false
                                        }
                                    }
                                ) {
                                    Text("যোগ")
                                }
                            }
                        }

                        OutlinedTextField(
                            value = primaryAmountText,
                            onValueChange = {
                                primaryAmountText = it
                                errorMsg = null
                            },
                            label = { Text("টাকার পরিমাণ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (currentKind == LedgerKind.SHOP_DUE) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isDepositCheckbox, onCheckedChange = { isDepositCheckbox = it })
                                Text("এটি পূর্বের বাকি বাবদ জমাকৃত টাকা")
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isRepaymentCheckbox, onCheckedChange = { isRepaymentCheckbox = it })
                                Text("এটি ঋণ বা পাওনা পরিশোধের টাকা")
                            }
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text("নোট (ঐচ্ছিক)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                if (selectedParty.isBlank()) {
                                    errorMsg = "অনুগ্রহ করে একটি নাম নির্বাচন বা যোগ করুন।"
                                    return@Button
                                }
                                val pAmt = primaryAmountText.trim().toDoubleOrNull() ?: 0.0
                                if (pAmt <= 0.0) {
                                    errorMsg = "সঠিক টাকার পরিমাণ লিখুন।"
                                    return@Button
                                }

                                if (currentKind == LedgerKind.SHOP_DUE) {
                                    onSaveShopDue(selectedParty, pAmt, isDepositCheckbox, noteText.trim())
                                } else {
                                    onSaveLoanOrReceivable(currentKind, selectedParty, pAmt, isRepaymentCheckbox, noteText.trim())
                                }

                                primaryAmountText = ""
                                isDepositCheckbox = false
                                isRepaymentCheckbox = false
                                noteText = ""
                                isFormExpanded = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("লেনদেন সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "${tabs[selectedTabIndex]} লিস্ট",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NavyHeaderColor
            )
        }

        if (pagedGroups.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${tabs[selectedTabIndex]} বিভাগে কোনো লেনদেন এখনো নেই।",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else {
            items(pagedGroups, key = { "${it.categoryLabel}_${it.keyName}" }) { group ->
                GroupedSummaryRowCard(
                    group = group,
                    onClick = { onSelectGroup(group) }
                )
            }
        }

        if (activeGroups.size > pageSize) {
            item {
                PaginationBar(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onPrev = { if (currentPage > 0) currentPage-- },
                    onNext = { if (currentPage < totalPages - 1) currentPage++ }
                )
            }
        }
    }
}

@Composable
private fun GroupedSummaryRowCard(
    group: GroupedEntry,
    onClick: () -> Unit
) {
    val statusColor = if (group.isPositive) BalanceGreenDark else ExpenseRedDark

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = group.keyName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "সর্বশেষ তারিখ: ${group.latestDate}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = group.latestShortStatus,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = statusColor,
                    maxLines = 1
                )
                Text(
                    text = "${group.entries.size}টি এন্ট্রি",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun PartyDetailHistoryScreen(group: GroupedEntry) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E7FF))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = group.keyName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyHeaderColor
                    )
                    Text(
                        text = "বিভাগ: ${group.categoryLabel} • ${group.latestShortStatus}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        items(group.entries, key = { it.id }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "তারিখ: ${item.date}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${item.typeLabel}: ${formatTk(item.amount)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyHeaderColor
                        )
                    }
                    Text(
                        text = "লেনদেন পরবর্তী ব্যালেন্স: ${formatTk(item.resultingPartyTotal)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (item.note.isNotBlank()) {
                        Text(
                            text = item.note,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaginationBar(
    currentPage: Int,
    totalPages: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onPrev,
            enabled = currentPage > 0
        ) {
            Text("আগের পৃষ্ঠা", fontSize = 12.sp, color = NeonLimeAccent)
        }
        Text(
            text = "পৃষ্ঠা ${currentPage + 1} / $totalPages",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        OutlinedButton(
            onClick = onNext,
            enabled = currentPage < totalPages - 1
        ) {
            Text("পরের পৃষ্ঠা", fontSize = 12.sp, color = NeonLimeAccent)
        }
    }
}

@Composable
private fun SettingsManagementScreen(
    fullName: String,
    username: String,
    phoneNumber: String,
    emailAddress: String,
    birthDate: String,
    signedInGmail: String?,
    backupRecord: DriveAccountBackupRecord?,
    profileBitmap: ImageBitmap?,
    onOpenGoogleSignIn: () -> Unit,
    onBackupNow: () -> Unit,
    onCheckImportFromDrive: () -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onSaveProfile: (name: String, user: String, phone: String, email: String, dob: String) -> Unit,
    incomeSources: List<String>,
    expenseSources: List<String>,
    shopNames: List<String>,
    loanLenders: List<String>,
    receivablePersons: List<String>,
    onAddIncomeSource: (String) -> Unit,
    onAddExpenseSource: (String) -> Unit,
    onAddShopName: (String) -> Unit,
    onAddLoanLender: (String) -> Unit,
    onAddReceivablePerson: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    var nameInput by remember(fullName) { mutableStateOf(fullName) }
    var usernameInput by remember(username) { mutableStateOf(username) }
    var phoneInput by remember(phoneNumber) { mutableStateOf(phoneNumber) }
    var emailInput by remember(emailAddress) { mutableStateOf(emailAddress) }
    var dobInput by remember(birthDate) { mutableStateOf(birthDate) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "গুগল সাইন-ইন ও ড্রাইভ ব্যাকআপ",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyHeaderColor
                    )
                    Text(
                        text = if (signedInGmail != null) {
                            "সাইন ইন করা জিমেইল: $signedInGmail (লগিন সংখ্যা: ${backupRecord?.loginCount ?: 1})"
                        } else {
                            "গুগল দিয়ে সাইন ইন করুন যাতে হিসাব গুগল ড্রাইভে ব্যাকআপ থাকে।"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (backupRecord != null) {
                        Text(
                            text = "সর্বশেষ ব্যাকআপ: ${backupRecord.lastBackupDate}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenGoogleSignIn,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (signedInGmail != null) "অ্যাকাউন্ট বদলান" else "গুগল সাইন ইন", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onBackupNow,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ব্যাকআপ সেভ", fontSize = 12.sp)
                        }
                    }
                    if (signedInGmail != null) {
                        OutlinedButton(
                            onClick = onCheckImportFromDrive,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ড্রাইভ থেকে পুরোনো হিসাব ইমপোর্ট করুন", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "প্রোফাইল সেটিংস", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        HeaderProfileAvatar(bitmap = profileBitmap, size = 64.dp, onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ছবি যোগ/এডিট", fontSize = 12.sp)
                            }
                            if (profileBitmap != null) {
                                OutlinedButton(onClick = onRemovePhoto) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("সরান", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = usernameInput, onValueChange = { usernameInput = it }, label = { Text("ইউজার নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phoneInput, onValueChange = { phoneInput = it }, label = { Text("ফোন নাম্বার") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = emailInput, onValueChange = { emailInput = it }, label = { Text("ইমেইল") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dobInput, onValueChange = { dobInput = it }, label = { Text("জন্মতারিখ (যেমন: 01/01/1995)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = { onSaveProfile(nameInput, usernameInput, phoneInput, emailInput, dobInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text("সেটিংস সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            CommaListWithCheckedDropdownBox(
                sectionTitle = "আয়ের উৎস সেটিংস", commaListLabel = "আপনার আয়ের উৎসঃ", dropdownLabel = "আয়ের উৎস ড্রপডাউন", customInputLabel = "নতুন আয়ের উৎস লিখুন", items = incomeSources,
                onAddItem = { newItem -> onAddIncomeSource(newItem); onNotify("'$newItem' আয়ের উৎসে যুক্ত হয়েছে") }
            )
        }

        item {
            CommaListWithCheckedDropdownBox(
                sectionTitle = "ব্যয়ের খাত সেটিংস", commaListLabel = "আপনার ব্যয়ের খাতঃ", dropdownLabel = "ব্যয়ের খাত ড্রপডাউন", customInputLabel = "নতুন ব্যয়ের খাত লিখুন", items = expenseSources,
                onAddItem = { newItem -> onAddExpenseSource(newItem); onNotify("'$newItem' ব্যয়ের খাতে যুক্ত হয়েছে") }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "লেনদেনের সেটিংস", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
                    CommaListWithCheckedDropdownBox(sectionTitle = "দোকানদারের তালিকা", commaListLabel = "আপনার দোকানসমূহঃ", dropdownLabel = "দোকান ড্রপডাউন", customInputLabel = "নতুন দোকানের নাম লিখুন", items = shopNames, onAddItem = { onAddShopName(it); onNotify("'$it' দোকানের তালিকায় যুক্ত হয়েছে") }, wrapInCard = false)
                    HorizontalDivider()
                    CommaListWithCheckedDropdownBox(sectionTitle = "ঋণের তালিকা", commaListLabel = "আপনার ঋণদাতাসমূহঃ", dropdownLabel = "ঋণদাতা ড্রপডাউন", customInputLabel = "নতুন ঋণদাতার নাম লিখুন", items = loanLenders, onAddItem = { onAddLoanLender(it); onNotify("'$it' ঋণের তালিকায় যুক্ত হয়েছে") }, wrapInCard = false)
                    HorizontalDivider()
                    CommaListWithCheckedDropdownBox(sectionTitle = "আমি পাবো তালিকা", commaListLabel = "যাদের কাছে পাবোঃ", dropdownLabel = "ব্যক্তির নাম ড্রপডাউন", customInputLabel = "নতুন ব্যক্তির নাম লিখুন", items = receivablePersons, onAddItem = { onAddReceivablePerson(it); onNotify("'$it' আমি পাবো তালিকায় যুক্ত হয়েছে") }, wrapInCard = false)
                }
            }
        }
    }
}

@Composable
private fun CommaListWithCheckedDropdownBox(
    sectionTitle: String,
    commaListLabel: String,
    dropdownLabel: String,
    customInputLabel: String,
    items: List<String>,
    onAddItem: (String) -> Unit,
    wrapInCard: Boolean = true
) {
    var showSelectorPanel by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var selectedFromDropdown by remember(items) { mutableStateOf(items.firstOrNull() ?: "") }
    var customInput by remember { mutableStateOf("") }
    var duplicateWarning by remember { mutableStateOf<String?>(null) }

    val commaFormatted = if (items.isEmpty()) "কোনো তথ্য যুক্ত করা হয়নি" else items.joinToString(", ")

    val contentBlock: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = sectionTitle,
                fontSize = if (wrapInCard) 15.sp else 13.sp,
                fontWeight = FontWeight.Bold,
                color = NavyHeaderColor
            )
            Text(
                text = "$commaListLabel $commaFormatted",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Button(
                onClick = {
                    showSelectorPanel = !showSelectorPanel
                    duplicateWarning = null
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("যোগ করুন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            if (showSelectorPanel) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedFromDropdown,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(dropdownLabel) },
                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { dropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        items.forEach { entry ->
                            DropdownMenuItem(
                                leadingIcon = { Checkbox(checked = true, onCheckedChange = null) },
                                text = { Text(text = "$entry (যুক্ত আছে)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                onClick = {
                                    selectedFromDropdown = entry
                                    dropdownExpanded = false
                                    duplicateWarning = "'$entry' ইতিপূর্বে যুক্ত আছে।"
                                }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = {
                            customInput = it
                            duplicateWarning = null
                        },
                        label = { Text(customInputLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val clean = customInput.trim()
                            if (clean.isNotEmpty() && items.none { it.equals(clean, ignoreCase = true) }) {
                                onAddItem(clean)
                                selectedFromDropdown = clean
                                customInput = ""
                                duplicateWarning = null
                            } else if (clean.isNotEmpty() && items.any { it.equals(clean, ignoreCase = true) }) {
                                duplicateWarning = "'$clean' ইতিপূর্বে যুক্ত আছে।"
                            }
                        }
                    ) {
                        Text("যুক্ত করুন", fontSize = 12.sp)
                    }
                }
                if (duplicateWarning != null) {
                    Text(
                        text = duplicateWarning!!,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (wrapInCard) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(modifier = Modifier.padding(12.dp)) { contentBlock() }
        }
    } else {
        contentBlock()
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
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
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
                leadingIcon = { Icon(imageVector = Icons.Filled.Add, contentDescription = null, tint = NavyHeaderColor) },
                text = { Text(text = addOptionText, fontWeight = FontWeight.Bold, color = NavyHeaderColor) },
                onClick = {
                    expanded = false
                    onClickAddOption()
                }
            )
        }
    }
}
