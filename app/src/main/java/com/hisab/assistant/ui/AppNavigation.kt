package com.hisab.assistant.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.core.content.ContextCompat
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

private enum class VoiceCategory(val banglaLabel: String) {
    INCOME("আয়"),
    EXPENSE("ব্যয়"),
    SHOP_DUE("দোকানের বাকি"),
    LOAN("ঋণ"),
    RECEIVABLE("আমি পাবো"),
    UNKNOWN("অনির্ধারিত")
}

private data class VoiceDraft(
    val category: VoiceCategory,
    val partyOrSourceName: String,
    val primaryAmount: Double,
    val depositAmount: Double,
    val settlementAmount: Double,
    val isMissingParty: Boolean,
    val summaryForConfirmation: String,
    val finalAddedMessage: String
)

private enum class VoiceStage {
    IDLE,
    LISTENING_COMMAND,
    CONFIRM_ADD_PARTY,
    CONFIRM_ENTRY,
    DONE_MESSAGE
}

private data class EntryDetailItem(
    val id: Int,
    val date: String,
    val primaryAmount: Double,
    val depositAmount: Double = 0.0,
    val settlementAmount: Double = 0.0,
    val resultingBalance: Double,
    val note: String = ""
)

private data class GroupedEntry(
    val keyName: String,
    val categoryLabel: String,
    val latestDate: String,
    val latestStatusText: String,
    val latestNumericValue: Double,
    val isPositive: Boolean,
    val entries: List<EntryDetailItem>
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

private fun normalizeBanglaDigits(input: String): String {
    val map = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )
    return input.map { map[it] ?: it }.joinToString("")
}

private fun detectVoiceCategory(text: String): VoiceCategory {
    return when {
        text.contains("বাকি") || text.contains("দোকান") -> VoiceCategory.SHOP_DUE
        text.contains("ঋণ") || text.contains("পাবে") -> VoiceCategory.LOAN
        text.contains("পাবো") -> VoiceCategory.RECEIVABLE
        text.contains("আয়") || text.contains("বিক্রয়") || text.contains("বেতন") || text.contains("কমিশন") -> VoiceCategory.INCOME
        text.contains("ব্যয়") || text.contains("খরচ") || text.contains("পরিশোধ") -> VoiceCategory.EXPENSE
        else -> VoiceCategory.UNKNOWN
    }
}

private fun extractLabeledAmount(normalized: String, keywords: List<String>): Double {
    for (kw in keywords) {
        val afterRegex = Regex("""$kw\s*(?:টাকা|tk)?\s*[:\-]?\s*(\d+(?:\.\d+)?)""")
        val beforeRegex = Regex("""(\d+(?:\.\d+)?)\s*(?:টাকা|tk)?\s*$kw""")
        afterRegex.find(normalized)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.let { return it }
        beforeRegex.find(normalized)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.let { return it }
    }
    return 0.0
}

private fun matchKnownName(
    normalized: String,
    candidates: List<String>
): String? {
    val sorted = candidates.sortedByDescending { it.length }
    for (name in sorted) {
        val cleanName = name.lowercase(Locale.getDefault()).trim()
        if (cleanName.isNotEmpty() && normalized.contains(cleanName)) {
            return name
        }
    }
    return null
}

private fun extractCandidateName(normalized: String): String {
    val stripped = normalized
        .replace(Regex("""\d+(?:\.\d+)?"""), " ")
        .replace(
            Regex(
                """\b(টাকা|আয়|ব্যয়|খরচ|বাকি|দোকান|দোকানে|ঋণ|পাবো|পাবে|জমা|পরিশোধ|দিয়েছি|দিলাম|নিয়েছি|নিলাম|হিসেবে|নামে|যুক্ত|করুন|করো|হলো|হয়েছে|আজ|আজকে|তারিখ|এবং|আর|ও)\b"""
            ),
            " "
        )
        .replace(Regex("""[^\p{L}\p{N}\s\-]"""), " ")
        .replace(Regex("""\s+"""), " ")
        .trim()

    if (stripped.isBlank()) return ""
    val tokens = stripped.split(" ").filter { it.length >= 2 }
    return if (tokens.isEmpty()) "" else tokens.take(3).joinToString(" ")
}

private fun buildVoiceDraft(
    rawSpokenText: String,
    incomeSources: List<String>,
    expenseSources: List<String>,
    shopNames: List<String>,
    loanLenders: List<String>,
    receivablePersons: List<String>,
    currentBalanceProvider: (VoiceCategory, String) -> Double
): VoiceDraft {
    val normalized = normalizeBanglaDigits(rawSpokenText).lowercase(Locale.getDefault()).trim()
    val category = detectVoiceCategory(normalized)

    val allNumbers = Regex("""\d+(?:\.\d+)?""").findAll(normalized)
        .mapNotNull { it.value.toDoubleOrNull() }
        .toList()

    val depositAmount = extractLabeledAmount(normalized, listOf("জমা", "জমাদিয়েছি", "জমাদিলাম"))
    val settlementAmount = extractLabeledAmount(normalized, listOf("পরিশোধ", "পরিশোধকরেছি", "পরিশোধদিলাম"))

    var primaryAmount = when (category) {
        VoiceCategory.SHOP_DUE -> extractLabeledAmount(normalized, listOf("বাকি", "খরচ", "বিল"))
        VoiceCategory.LOAN -> extractLabeledAmount(normalized, listOf("ঋণ", "পাবে"))
        VoiceCategory.RECEIVABLE -> extractLabeledAmount(normalized, listOf("পাবো"))
        VoiceCategory.INCOME -> extractLabeledAmount(normalized, listOf("আয়", "বিক্রয়", "বেতন", "কমিশন"))
        VoiceCategory.EXPENSE -> extractLabeledAmount(normalized, listOf("ব্যয়", "খরচ", "পরিশোধ"))
        VoiceCategory.UNKNOWN -> 0.0
    }

    if (primaryAmount <= 0.0) {
        primaryAmount = allNumbers.firstOrNull { it != depositAmount && it != settlementAmount }
            ?: allNumbers.firstOrNull()
            ?: 0.0
    }

    val knownPool = when (category) {
        VoiceCategory.INCOME -> incomeSources
        VoiceCategory.EXPENSE -> expenseSources
        VoiceCategory.SHOP_DUE -> shopNames
        VoiceCategory.LOAN -> loanLenders
        VoiceCategory.RECEIVABLE -> receivablePersons
        VoiceCategory.UNKNOWN -> incomeSources + expenseSources + shopNames + loanLenders + receivablePersons
    }

    val matchedKnown = matchKnownName(normalized, knownPool)
    val extractedName = matchedKnown ?: extractCandidateName(normalized).ifBlank {
        when (category) {
            VoiceCategory.INCOME -> "সাধারণ আয়"
            VoiceCategory.EXPENSE -> "সাধারণ খরচ"
            VoiceCategory.SHOP_DUE -> "নতুন দোকান"
            VoiceCategory.LOAN -> "নতুন ঋণদাতা"
            VoiceCategory.RECEIVABLE -> "নতুন ব্যক্তি"
            VoiceCategory.UNKNOWN -> "সাধারণ হিসাব"
        }
    }

    val isMissingParty = matchedKnown == null && extractedName.isNotBlank()
    val prevBalance = if (!isMissingParty) currentBalanceProvider(category, extractedName) else 0.0

    val projectedBalance = when (category) {
        VoiceCategory.SHOP_DUE -> (prevBalance + primaryAmount - depositAmount - settlementAmount).coerceAtLeast(0.0)
        VoiceCategory.LOAN -> (prevBalance + primaryAmount - settlementAmount).coerceAtLeast(0.0)
        VoiceCategory.RECEIVABLE -> (prevBalance + primaryAmount - settlementAmount).coerceAtLeast(0.0)
        VoiceCategory.INCOME -> prevBalance + primaryAmount
        VoiceCategory.EXPENSE -> prevBalance + primaryAmount
        VoiceCategory.UNKNOWN -> primaryAmount
    }

    val detailsParts = buildList {
        add("ধরন ${category.banglaLabel}")
        add("নাম $extractedName")
        if (primaryAmount > 0.0) add("পরিমাণ ${primaryAmount.toInt()} টাকা")
        if (depositAmount > 0.0) add("জমা ${depositAmount.toInt()} টাকা")
        if (settlementAmount > 0.0) add("পরিশোধ ${settlementAmount.toInt()} টাকা")
    }.joinToString(", ")

    val confirmPrompt = "$detailsParts। এন্ট্রিটি কি যুক্ত করব?"
    val addedMsg = "$detailsParts যুক্ত হয়েছে। বর্তমান হিসাব ${projectedBalance.toInt()} টাকা।"

    return VoiceDraft(
        category = category,
        partyOrSourceName = extractedName,
        primaryAmount = primaryAmount,
        depositAmount = depositAmount,
        settlementAmount = settlementAmount,
        isMissingParty = isMissingParty,
        summaryForConfirmation = confirmPrompt,
        finalAddedMessage = addedMsg
    )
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

    // প্রোফাইল তথ্য
    var fullName by remember { mutableStateOf("ব্যবহারকারী") }
    var username by remember { mutableStateOf("hisab_user") }
    var phoneNumber by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    val accountCreatedDate by remember { mutableStateOf(currentDateFormatted()) }

    var profilePhotoPath by remember {
        mutableStateOf<String?>(
            File(context.filesDir, "user_profile_photo.jpg").takeIf { it.exists() }?.absolutePath
        )
    }
    val profileBitmap = remember(profilePhotoPath) {
        loadProfilePhoto(profilePhotoPath)
    }

    // সেটিংস উৎস ও নামের লিস্ট
    val incomeSources = remember {
        mutableStateListOf("বিক্রয়", "বেতন", "কমিশন", "ভাড়া")
    }
    val expenseSources = remember {
        mutableStateListOf("খাবার", "যাতায়াত", "দোকান ভাড়া", "বিদ্যুৎ বিল")
    }
    val shopNames = remember {
        mutableStateListOf("রাব্বি স্টোর", "বিসমিল্লাহ স্টোর", "মদিনা ট্রেডার্স")
    }
    val loanLenders = remember {
        mutableStateListOf("করিম সাহেব", "রহিম ভাই")
    }
    val receivablePersons = remember {
        mutableStateListOf("সুমন", "জাহিদ")
    }

    // গ্রুপিং করা এন্ট্রি ম্যাপসমূহ (একই নামে একটি লিস্ট, ভেতরে আলাদা এন্ট্রি লিস্ট)
    val incomeGroups = remember { mutableStateListOf<GroupedEntry>() }
    val expenseGroups = remember { mutableStateListOf<GroupedEntry>() }
    val shopDueGroups = remember { mutableStateListOf<GroupedEntry>() }
    val loanGroups = remember { mutableStateListOf<GroupedEntry>() }
    val receivableGroups = remember { mutableStateListOf<GroupedEntry>() }

    var selectedDetailGroup by remember { mutableStateOf<GroupedEntry?>(null) }
    var nextEntryId by remember { mutableIntStateOf(1) }

    // হোমপেজ সামারি হিসাব
    var totalIncome by remember { mutableStateOf(0.0) }
    var totalExpense by remember { mutableStateOf(0.0) }
    var totalShopDue by remember { mutableStateOf(0.0) }
    var totalLoanDue by remember { mutableStateOf(0.0) }
    var totalReceivable by remember { mutableStateOf(0.0) }

    // ভয়েস অ্যাসিস্ট্যান্ট বক্স ও স্টেট
    var showVoiceBox by remember { mutableStateOf(false) }
    var voiceStage by remember { mutableStateOf(VoiceStage.IDLE) }
    var heardTranscript by remember { mutableStateOf("") }
    var pendingDraft by remember { mutableStateOf<VoiceDraft?>(null) }
    var voiceStatusMessage by remember {
        mutableStateOf("মাইক্রোফোন বাটন চাপুন এবং আয়, ব্যয়, বাকি, ঋণ বা আমি পাবো-র হিসাব বলুন।")
    }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val bnRes = engine?.setLanguage(Locale("bn", "BD"))
                if (bnRes == TextToSpeech.LANG_MISSING_DATA || bnRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.language = Locale.getDefault()
                }
                ttsReady = true
            }
        }
        engine
    }

    fun speakBangla(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "hisab_tts_${System.currentTimeMillis()}")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun getCurrentBalance(category: VoiceCategory, name: String): Double {
        if (name.isBlank()) return 0.0
        val list = when (category) {
            VoiceCategory.INCOME -> incomeGroups
            VoiceCategory.EXPENSE -> expenseGroups
            VoiceCategory.SHOP_DUE -> shopDueGroups
            VoiceCategory.LOAN -> loanGroups
            VoiceCategory.RECEIVABLE -> receivableGroups
            VoiceCategory.UNKNOWN -> return 0.0
        }
        return list.firstOrNull { it.keyName.equals(name, ignoreCase = true) }?.latestNumericValue ?: 0.0
    }

    fun ensurePartyOrSourceExists(category: VoiceCategory, name: String) {
        val clean = name.trim()
        if (clean.isBlank()) return
        when (category) {
            VoiceCategory.INCOME -> if (incomeSources.none { it.equals(clean, ignoreCase = true) }) incomeSources.add(clean)
            VoiceCategory.EXPENSE -> if (expenseSources.none { it.equals(clean, ignoreCase = true) }) expenseSources.add(clean)
            VoiceCategory.SHOP_DUE -> if (shopNames.none { it.equals(clean, ignoreCase = true) }) shopNames.add(clean)
            VoiceCategory.LOAN -> if (loanLenders.none { it.equals(clean, ignoreCase = true) }) loanLenders.add(clean)
            VoiceCategory.RECEIVABLE -> if (receivablePersons.none { it.equals(clean, ignoreCase = true) }) receivablePersons.add(clean)
            VoiceCategory.UNKNOWN -> Unit
        }
    }

    fun recordIncome(source: String, amount: Double, date: String = currentDateFormatted(), note: String = "") {
        val cleanSource = source.trim().ifBlank { "সাধারণ আয়" }
        ensurePartyOrSourceExists(VoiceCategory.INCOME, cleanSource)
        totalIncome += amount

        val existingIdx = incomeGroups.indexOfFirst { it.keyName.equals(cleanSource, ignoreCase = true) }
        val newTotalForSource = if (existingIdx >= 0) incomeGroups[existingIdx].latestNumericValue + amount else amount
        val detail = EntryDetailItem(
            id = nextEntryId++,
            date = date,
            primaryAmount = amount,
            resultingBalance = newTotalForSource,
            note = note.ifBlank { "আয় যুক্ত" }
        )

        if (existingIdx >= 0) {
            val currentGroup = incomeGroups[existingIdx]
            incomeGroups[existingIdx] = currentGroup.copy(
                latestDate = date,
                latestStatusText = "মোট আয়: ${formatTk(newTotalForSource)}",
                latestNumericValue = newTotalForSource,
                isPositive = true,
                entries = listOf(detail) + currentGroup.entries
            )
        } else {
            incomeGroups.add(
                0,
                GroupedEntry(
                    keyName = cleanSource,
                    categoryLabel = "আয়",
                    latestDate = date,
                    latestStatusText = "মোট আয়: ${formatTk(newTotalForSource)}",
                    latestNumericValue = newTotalForSource,
                    isPositive = true,
                    entries = listOf(detail)
                )
            )
        }
    }

    fun recordExpense(source: String, amount: Double, date: String = currentDateFormatted(), note: String = "") {
        val cleanSource = source.trim().ifBlank { "সাধারণ খরচ" }
        ensurePartyOrSourceExists(VoiceCategory.EXPENSE, cleanSource)
        totalExpense += amount

        val existingIdx = expenseGroups.indexOfFirst { it.keyName.equals(cleanSource, ignoreCase = true) }
        val newTotalForSource = if (existingIdx >= 0) expenseGroups[existingIdx].latestNumericValue + amount else amount
        val detail = EntryDetailItem(
            id = nextEntryId++,
            date = date,
            primaryAmount = amount,
            resultingBalance = newTotalForSource,
            note = note.ifBlank { "ব্যয় যুক্ত" }
        )

        if (existingIdx >= 0) {
            val currentGroup = expenseGroups[existingIdx]
            expenseGroups[existingIdx] = currentGroup.copy(
                latestDate = date,
                latestStatusText = "মোট ব্যয়: ${formatTk(newTotalForSource)}",
                latestNumericValue = newTotalForSource,
                isPositive = false,
                entries = listOf(detail) + currentGroup.entries
            )
        } else {
            expenseGroups.add(
                0,
                GroupedEntry(
                    keyName = cleanSource,
                    categoryLabel = "ব্যয়",
                    latestDate = date,
                    latestStatusText = "মোট ব্যয়: ${formatTk(newTotalForSource)}",
                    latestNumericValue = newTotalForSource,
                    isPositive = false,
                    entries = listOf(detail)
                )
            )
        }
    }

    fun recordShopDue(
        shopName: String,
        date: String,
        dueOrCost: Double,
        deposit: Double,
        settlement: Double = 0.0,
        note: String = ""
    ) {
        val cleanShop = shopName.trim().ifBlank { "নতুন দোকান" }
        ensurePartyOrSourceExists(VoiceCategory.SHOP_DUE, cleanShop)

        val existingIdx = shopDueGroups.indexOfFirst { it.keyName.equals(cleanShop, ignoreCase = true) }
        val prevDue = if (existingIdx >= 0) shopDueGroups[existingIdx].latestNumericValue else 0.0
        val newDue = (prevDue + dueOrCost - deposit - settlement).coerceAtLeast(0.0)
        val delta = newDue - prevDue
        totalShopDue = (totalShopDue + delta).coerceAtLeast(0.0)

        val statusDesc = when {
            settlement > 0.0 -> "${formatTk(newDue)} বাকি (পরিশোধ ${formatTk(settlement)})"
            deposit > 0.0 -> "${formatTk(newDue)} বাকি (জমা ${formatTk(deposit)})"
            else -> "${formatTk(newDue)} বাকি"
        }

        val detail = EntryDetailItem(
            id = nextEntryId++,
            date = date,
            primaryAmount = dueOrCost,
            depositAmount = deposit,
            settlementAmount = settlement,
            resultingBalance = newDue,
            note = note.ifBlank {
                "বাকি/খরচ ${formatTk(dueOrCost)} • জমা ${formatTk(deposit)} • পরিশোধ ${formatTk(settlement)}"
            }
        )

        if (existingIdx >= 0) {
            val currentGroup = shopDueGroups[existingIdx]
            shopDueGroups[existingIdx] = currentGroup.copy(
                latestDate = date,
                latestStatusText = statusDesc,
                latestNumericValue = newDue,
                isPositive = false,
                entries = listOf(detail) + currentGroup.entries
            )
        } else {
            shopDueGroups.add(
                0,
                GroupedEntry(
                    keyName = cleanShop,
                    categoryLabel = "দোকানের বাকি",
                    latestDate = date,
                    latestStatusText = statusDesc,
                    latestNumericValue = newDue,
                    isPositive = false,
                    entries = listOf(detail)
                )
            )
        }
    }

    fun recordLoanOrReceivable(
        kind: LedgerKind,
        personName: String,
        date: String,
        amount: Double,
        settlement: Double = 0.0,
        note: String = ""
    ) {
        val cleanPerson = personName.trim().ifBlank { "নতুন ব্যক্তি" }
        val voiceCat = if (kind == LedgerKind.LOAN) VoiceCategory.LOAN else VoiceCategory.RECEIVABLE
        ensurePartyOrSourceExists(voiceCat, cleanPerson)

        val targetList = if (kind == LedgerKind.LOAN) loanGroups else receivableGroups
        val existingIdx = targetList.indexOfFirst { it.keyName.equals(cleanPerson, ignoreCase = true) }
        val prevVal = if (existingIdx >= 0) targetList[existingIdx].latestNumericValue else 0.0
        val newVal = (prevVal + amount - settlement).coerceAtLeast(0.0)
        val delta = newVal - prevVal

        if (kind == LedgerKind.LOAN) {
            totalLoanDue = (totalLoanDue + delta).coerceAtLeast(0.0)
        } else {
            totalReceivable = (totalReceivable + delta).coerceAtLeast(0.0)
        }

        val labelPrefix = if (kind == LedgerKind.LOAN) "মোট ঋণ/পাবে" else "মোট পাবো"
        val statusText = if (settlement > 0.0) {
            "$labelPrefix: ${formatTk(newVal)} (পরিশোধ ${formatTk(settlement)})"
        } else {
            "$labelPrefix: ${formatTk(newVal)}"
        }

        val detail = EntryDetailItem(
            id = nextEntryId++,
            date = date,
            primaryAmount = amount,
            settlementAmount = settlement,
            resultingBalance = newVal,
            note = note.ifBlank {
                if (settlement > 0.0) {
                    "যুক্ত ${formatTk(amount)} • পরিশোধ ${formatTk(settlement)}"
                } else {
                    "যুক্ত ${formatTk(amount)}"
                }
            }
        )

        if (existingIdx >= 0) {
            val currentGroup = targetList[existingIdx]
            targetList[existingIdx] = currentGroup.copy(
                latestDate = date,
                latestStatusText = statusText,
                latestNumericValue = newVal,
                isPositive = kind == LedgerKind.RECEIVABLE,
                entries = listOf(detail) + currentGroup.entries
            )
        } else {
            targetList.add(
                0,
                GroupedEntry(
                    keyName = cleanPerson,
                    categoryLabel = kind.label,
                    latestDate = date,
                    latestStatusText = statusText,
                    latestNumericValue = newVal,
                    isPositive = kind == LedgerKind.RECEIVABLE,
                    entries = listOf(detail) + emptyList()
                )
            )
        }
    }

    fun commitDraftToLedger(draft: VoiceDraft) {
        val today = currentDateFormatted()
        when (draft.category) {
            VoiceCategory.INCOME -> recordIncome(
                source = draft.partyOrSourceName,
                amount = draft.primaryAmount,
                date = today,
                note = "ভয়েস এন্ট্রি"
            )
            VoiceCategory.EXPENSE -> recordExpense(
                source = draft.partyOrSourceName,
                amount = draft.primaryAmount,
                date = today,
                note = "ভয়েস এন্ট্রি"
            )
            VoiceCategory.SHOP_DUE -> recordShopDue(
                shopName = draft.partyOrSourceName,
                date = today,
                dueOrCost = draft.primaryAmount,
                deposit = draft.depositAmount,
                settlement = draft.settlementAmount,
                note = "ভয়েস এন্ট্রি"
            )
            VoiceCategory.LOAN -> recordLoanOrReceivable(
                kind = LedgerKind.LOAN,
                personName = draft.partyOrSourceName,
                date = today,
                amount = draft.primaryAmount,
                settlement = draft.settlementAmount,
                note = "ভয়েস এন্ট্রি"
            )
            VoiceCategory.RECEIVABLE -> recordLoanOrReceivable(
                kind = LedgerKind.RECEIVABLE,
                personName = draft.partyOrSourceName,
                date = today,
                amount = draft.primaryAmount,
                settlement = draft.settlementAmount,
                note = "ভয়েস এন্ট্রি"
            )
            VoiceCategory.UNKNOWN -> Unit
        }
    }

    fun handleSpokenInput(rawText: String) {
        heardTranscript = rawText
        val normalized = normalizeBanglaDigits(rawText).lowercase(Locale.getDefault()).trim()

        if (voiceStage == VoiceStage.CONFIRM_ADD_PARTY && pendingDraft != null) {
            val isYes = normalized.contains("হ্যা") || normalized.contains("হ্যাঁ") || normalized.contains("হুম") || normalized.contains("ঠিক") || normalized.contains("করুন") || normalized.contains("yes")
            if (isYes) {
                val draft = pendingDraft!!
                ensurePartyOrSourceExists(draft.category, draft.partyOrSourceName)
                val updatedDraft = draft.copy(isMissingParty = false)
                pendingDraft = updatedDraft
                voiceStage = VoiceStage.CONFIRM_ENTRY
                voiceStatusMessage = updatedDraft.summaryForConfirmation
                speakBangla(updatedDraft.summaryForConfirmation)
            } else {
                pendingDraft = null
                voiceStage = VoiceStage.IDLE
                val cancelMsg = "নাম যোগ করা ও এন্ট্রি বাতিল করা হয়েছে।"
                voiceStatusMessage = cancelMsg
                speakBangla(cancelMsg)
            }
            return
        }

        if (voiceStage == VoiceStage.CONFIRM_ENTRY && pendingDraft != null) {
            val isYes = normalized.contains("হ্যা") || normalized.contains("হ্যাঁ") || normalized.contains("কনফার্ম") || normalized.contains("ঠিক") || normalized.contains("যুক্ত") || normalized.contains("yes")
            val isCancel = normalized.contains("বাতিল") || normalized.contains("না") || normalized.contains("cancel") || normalized.contains("no")
            when {
                isYes -> {
                    val draft = pendingDraft!!
                    commitDraftToLedger(draft)
                    pendingDraft = null
                    voiceStage = VoiceStage.DONE_MESSAGE
                    voiceStatusMessage = draft.finalAddedMessage
                    speakBangla(draft.finalAddedMessage)
                    scope.launch { snackbarHostState.showSnackbar(draft.finalAddedMessage) }
                }
                isCancel -> {
                    pendingDraft = null
                    voiceStage = VoiceStage.IDLE
                    val msg = "এন্ট্রি বাতিল করা হয়েছে।"
                    voiceStatusMessage = msg
                    speakBangla(msg)
                }
                else -> {
                    val askAgain = "দয়া করে বলুন যুক্ত করব নাকি বাতিল করব?"
                    voiceStatusMessage = askAgain
                    speakBangla(askAgain)
                }
            }
            return
        }

        val draft = buildVoiceDraft(
            rawSpokenText = rawText,
            incomeSources = incomeSources,
            expenseSources = expenseSources,
            shopNames = shopNames,
            loanLenders = loanLenders,
            receivablePersons = receivablePersons,
            currentBalanceProvider = { cat, nm -> getCurrentBalance(cat, nm) }
        )

        if (draft.category == VoiceCategory.UNKNOWN || (draft.primaryAmount <= 0.0 && draft.depositAmount <= 0.0 && draft.settlementAmount <= 0.0)) {
            val err = "হিসাবের ধরন বা টাকার পরিমাণ স্পষ্ট বোঝা যায়নি। আবার বলুন।"
            voiceStage = VoiceStage.IDLE
            voiceStatusMessage = err
            speakBangla(err)
            return
        }

        if (draft.isMissingParty) {
            pendingDraft = draft
            voiceStage = VoiceStage.CONFIRM_ADD_PARTY
            val missingAsk = "মনে হচ্ছে এই তথ্য ${draft.category.banglaLabel} হিসেবে যুক্ত করতে হবে, কিন্তু ${draft.partyOrSourceName} নামটি হিসাবে যুক্ত করা নেই, আপনি কি যুক্ত করতে চান?"
            voiceStatusMessage = missingAsk
            speakBangla(missingAsk)
        } else {
            pendingDraft = draft
            voiceStage = VoiceStage.CONFIRM_ENTRY
            voiceStatusMessage = draft.summaryForConfirmation
            speakBangla(draft.summaryForConfirmation)
        }
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    fun beginListeningNow() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            val msg = "এই ডিভাইসে ভয়েস রিকগনিশন সাপোর্ট নেই।"
            voiceStatusMessage = msg
            speakBangla(msg)
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "হিসাব বলুন...")
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                voiceStage = VoiceStage.LISTENING_COMMAND
                voiceStatusMessage = "শুনছি... কথা বলুন"
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                if (voiceStage == VoiceStage.LISTENING_COMMAND) {
                    voiceStatusMessage = "কথা প্রসেস করা হচ্ছে..."
                }
            }
            override fun onError(error: Int) {
                if (voiceStage == VoiceStage.LISTENING_COMMAND) {
                    voiceStage = VoiceStage.IDLE
                }
                val errMsg = "ভয়েস শোনা যায়নি, আবার মাইক্রোফোন চেপে বলুন।"
                voiceStatusMessage = errMsg
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull()
                if (!best.isNullOrBlank()) {
                    handleSpokenInput(best)
                } else {
                    voiceStage = VoiceStage.IDLE
                    voiceStatusMessage = "কোনো কথা শোনা যায়নি।"
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        try {
            recognizer.startListening(intent)
        } catch (_: Exception) {
            voiceStage = VoiceStage.IDLE
            voiceStatusMessage = "ভয়েস রেকর্ডিং শুরু করা যায়নি।"
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginListeningNow()
        } else {
            voiceStatusMessage = "ভয়েস ব্যবহারের জন্য মাইক্রোফোন অনুমতি দিন।"
        }
    }

    fun triggerMicListening() {
        showVoiceBox = true
        if (voiceStage == VoiceStage.LISTENING_COMMAND) {
            speechRecognizer?.stopListening()
            voiceStage = VoiceStage.IDLE
            voiceStatusMessage = "শোনা বন্ধ করা হয়েছে।"
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            beginListeningNow()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun openVoiceAssistantBox() {
        showVoiceBox = true
        if (voiceStage == VoiceStage.IDLE || voiceStage == VoiceStage.DONE_MESSAGE) {
            voiceStatusMessage = "ভয়েস এসিস্ট্যান্ট প্রস্তুত। নিচের মাইক্রোফোন বাটন চেপে কথা বলুন।"
        }
    }

    fun openPartyDetail(group: GroupedEntry, fromRoute: AppRoute) {
        selectedDetailGroup = group
        previousRouteBeforeDetail = fromRoute
        currentRoute = AppRoute.PARTY_DETAIL
    }

    Scaffold(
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
                                text = "username : $username",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = WhiteOnNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "হিসাব শুরুঃ $accountCreatedDate",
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
                            scope.launch {
                                snackbarHostState.showSnackbar("কোনো নতুন নোটিফিকেশন নেই")
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Notifications, contentDescription = "নোটিফিকেশন")
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("লগআউট অনুরোধ গৃহীত হয়েছে")
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "লগআউট")
                    }
                }
            )
        },
        bottomBar = {
            if (currentRoute != AppRoute.PARTY_DETAIL) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (showVoiceBox) {
                        VoiceAssistantBox(
                            voiceStage = voiceStage,
                            heardTranscript = heardTranscript,
                            statusMessage = voiceStatusMessage,
                            pendingDraft = pendingDraft,
                            onMicClick = { triggerMicListening() },
                            onConfirmAddParty = {
                                val draft = pendingDraft
                                if (draft != null) {
                                    ensurePartyOrSourceExists(draft.category, draft.partyOrSourceName)
                                    val updated = draft.copy(isMissingParty = false)
                                    pendingDraft = updated
                                    voiceStage = VoiceStage.CONFIRM_ENTRY
                                    voiceStatusMessage = updated.summaryForConfirmation
                                    speakBangla(updated.summaryForConfirmation)
                                }
                            },
                            onConfirmEntry = {
                                val draft = pendingDraft
                                if (draft != null) {
                                    commitDraftToLedger(draft)
                                    pendingDraft = null
                                    voiceStage = VoiceStage.DONE_MESSAGE
                                    voiceStatusMessage = draft.finalAddedMessage
                                    speakBangla(draft.finalAddedMessage)
                                    scope.launch { snackbarHostState.showSnackbar(draft.finalAddedMessage) }
                                }
                            },
                            onCancelVoiceAction = {
                                speechRecognizer?.stopListening()
                                pendingDraft = null
                                voiceStage = VoiceStage.IDLE
                                val msg = "বাতিল করা হয়েছে।"
                                voiceStatusMessage = msg
                                speakBangla(msg)
                            },
                            onCloseBox = {
                                speechRecognizer?.stopListening()
                                if (voiceStage == VoiceStage.LISTENING_COMMAND) {
                                    voiceStage = VoiceStage.IDLE
                                }
                                showVoiceBox = false
                            }
                        )
                    }

                    // নেভিগেশন মেনুর ঠিক ওপরে ভয়েস আইকন বার
                    Surface(
                        color = NavyHeaderColor.copy(alpha = 0.96f),
                        contentColor = WhiteOnNavy,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { openVoiceAssistantBox() }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (voiceStage == VoiceStage.LISTENING_COMMAND) Icons.Filled.Stop else Icons.Filled.Mic,
                                        contentDescription = "ভয়েস এসিস্ট্যান্ট",
                                        tint = NavyHeaderColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = if (voiceStage == VoiceStage.LISTENING_COMMAND) {
                                        "শুনছি... কথা বলুন"
                                    } else {
                                        "ভয়েস এসিস্ট্যান্ট খুলুন"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WhiteOnNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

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
                            icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null) },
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
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        totalShopDue = totalShopDue,
                        totalLoanDue = totalLoanDue,
                        totalReceivable = totalReceivable,
                        onNavigate = { currentRoute = it }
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
                        onAddOption = { ensurePartyOrSourceExists(VoiceCategory.INCOME, it) },
                        onSubmitSimpleEntry = { src, amt, note ->
                            recordIncome(src, amt, currentDateFormatted(), note)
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
                        onAddOption = { ensurePartyOrSourceExists(VoiceCategory.EXPENSE, it) },
                        onSubmitSimpleEntry = { src, amt, note ->
                            recordExpense(src, amt, currentDateFormatted(), note)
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
                                LedgerKind.SHOP_DUE -> VoiceCategory.SHOP_DUE
                                LedgerKind.LOAN -> VoiceCategory.LOAN
                                LedgerKind.RECEIVABLE -> VoiceCategory.RECEIVABLE
                            }
                            ensurePartyOrSourceExists(cat, name)
                        },
                        onSaveShopDue = { shop, dueAmt, depAmt, setAmt, note ->
                            recordShopDue(shop, currentDateFormatted(), dueAmt, depAmt, setAmt, note)
                            scope.launch { snackbarHostState.showSnackbar("দোকানের হিসাব যুক্ত হয়েছে") }
                        },
                        onSaveLoanOrReceivable = { kind, person, amt, setAmt, note ->
                            recordLoanOrReceivable(kind, person, currentDateFormatted(), amt, setAmt, note)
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
                        profileBitmap = profileBitmap,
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
                            scope.launch { snackbarHostState.showSnackbar("প্রোফাইল সেটিংস সংরক্ষণ করা হয়েছে") }
                        },
                        incomeSources = incomeSources,
                        expenseSources = expenseSources,
                        shopNames = shopNames,
                        loanLenders = loanLenders,
                        receivablePersons = receivablePersons,
                        onAddIncomeSource = { ensurePartyOrSourceExists(VoiceCategory.INCOME, it) },
                        onAddExpenseSource = { ensurePartyOrSourceExists(VoiceCategory.EXPENSE, it) },
                        onAddShopName = { ensurePartyOrSourceExists(VoiceCategory.SHOP_DUE, it) },
                        onAddLoanLender = { ensurePartyOrSourceExists(VoiceCategory.LOAN, it) },
                        onAddReceivablePerson = { ensurePartyOrSourceExists(VoiceCategory.RECEIVABLE, it) },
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
private fun VoiceAssistantBox(
    voiceStage: VoiceStage,
    heardTranscript: String,
    statusMessage: String,
    pendingDraft: VoiceDraft?,
    onMicClick: () -> Unit,
    onConfirmAddParty: () -> Unit,
    onConfirmEntry: () -> Unit,
    onCancelVoiceAction: () -> Unit,
    onCloseBox: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F6FF)),
        border = BorderStroke(1.5.dp, NavyHeaderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = NavyHeaderColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "ভয়েস এসিস্ট্যান্ট",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyHeaderColor
                    )
                }
                IconButton(
                    onClick = onCloseBox,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "বন্ধ করুন",
                        tint = NavyHeaderColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (heardTranscript.isNotBlank()) {
                Text(
                    text = "শুনেছি: \"$heardTranscript\"",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = statusMessage,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onMicClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyHeaderColor,
                        contentColor = WhiteOnNavy
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (voiceStage == VoiceStage.LISTENING_COMMAND) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (voiceStage == VoiceStage.LISTENING_COMMAND) "শোনা থামান" else "কথা বলুন",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (voiceStage == VoiceStage.CONFIRM_ADD_PARTY && pendingDraft != null) {
                    Button(
                        onClick = onConfirmAddParty,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D))
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("হ্যাঁ, যোগ করুন", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onCancelVoiceAction) {
                        Text("বাতিল", fontSize = 12.sp)
                    }
                } else if (voiceStage == VoiceStage.CONFIRM_ENTRY && pendingDraft != null) {
                    Button(
                        onClick = onConfirmEntry,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D))
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("কনফার্ম", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onCancelVoiceAction) {
                        Text("বাতিল", fontSize = 12.sp)
                    }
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
private fun HomeDashboardScreen(
    fullName: String,
    totalIncome: Double,
    totalExpense: Double,
    totalShopDue: Double,
    totalLoanDue: Double,
    totalReceivable: Double,
    onNavigate: (AppRoute) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "হিসাবের সারসংক্ষেপ — $fullName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NavyHeaderColor
            )
        }

        // ১ম সারি: মোট আয় ও মোট ব্যয়
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DesignSummaryCard(
                    title = "মোট আয়",
                    amountText = formatTk(totalIncome),
                    accentColor = Color(0xFF15803D),
                    containerColor = Color(0xFFDCFCE7),
                    icon = Icons.Filled.AccountBalanceWallet,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AppRoute.INCOME) }
                )
                DesignSummaryCard(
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
                DesignSummaryCard(
                    title = "দোকানে বাকি",
                    amountText = formatTk(totalShopDue),
                    accentColor = Color(0xFFB45309),
                    containerColor = Color(0xFFFEF3C7),
                    icon = Icons.Filled.Storefront,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AppRoute.TRANSACTION) }
                )

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(116.dp)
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
    }
}

@Composable
private fun DesignSummaryCard(
    title: String,
    amountText: String,
    accentColor: Color,
    containerColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(116.dp),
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
    onSaveShopDue: (shop: String, dueAmt: Double, depAmt: Double, setAmt: Double, note: String) -> Unit,
    onSaveLoanOrReceivable: (kind: LedgerKind, person: String, amt: Double, setAmt: Double, note: String) -> Unit,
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
    var depositAmountText by remember { mutableStateOf("") }
    var settlementAmountText by remember { mutableStateOf("") }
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
                            label = {
                                Text(
                                    when (currentKind) {
                                        LedgerKind.SHOP_DUE -> "বাকি / খরচের পরিমাণ"
                                        LedgerKind.LOAN -> "ঋণের পরিমাণ"
                                        LedgerKind.RECEIVABLE -> "পাবো টাকার পরিমাণ"
                                    }
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (currentKind == LedgerKind.SHOP_DUE) {
                            OutlinedTextField(
                                value = depositAmountText,
                                onValueChange = { depositAmountText = it },
                                label = { Text("জমা (ঐচ্ছিক)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = settlementAmountText,
                            onValueChange = { settlementAmountText = it },
                            label = { Text("পরিশোধ (ঐচ্ছিক)") },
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
                                if (selectedParty.isBlank()) {
                                    errorMsg = "অনুগ্রহ করে একটি নাম নির্বাচন বা যোগ করুন।"
                                    return@Button
                                }
                                val pAmt = primaryAmountText.trim().toDoubleOrNull() ?: 0.0
                                val dAmt = depositAmountText.trim().toDoubleOrNull() ?: 0.0
                                val sAmt = settlementAmountText.trim().toDoubleOrNull() ?: 0.0
                                if (pAmt <= 0.0 && dAmt <= 0.0 && sAmt <= 0.0) {
                                    errorMsg = "অন্তত একটি টাকার পরিমাণ লিখুন।"
                                    return@Button
                                }

                                if (currentKind == LedgerKind.SHOP_DUE) {
                                    onSaveShopDue(selectedParty, pAmt, dAmt, sAmt, noteText.trim())
                                } else {
                                    onSaveLoanOrReceivable(currentKind, selectedParty, pAmt, sAmt, noteText.trim())
                                }

                                primaryAmountText = ""
                                depositAmountText = ""
                                settlementAmountText = ""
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
    val statusColor = if (group.isPositive) Color(0xFF15803D) else Color(0xFFB91C1C)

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
                    text = group.latestStatusText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    maxLines = 1
                )
                Text(
                    text = "${group.entries.size}টি এন্ট্রি • বিস্তারিত",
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
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyHeaderColor
                    )
                    Text(
                        text = "বিভাগ: ${group.categoryLabel} • সর্বশেষ: ${group.latestStatusText}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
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
                            text = "পরিমাণ: ${formatTk(item.primaryAmount)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyHeaderColor
                        )
                    }
                    if (item.depositAmount > 0.0 || item.settlementAmount > 0.0) {
                        Text(
                            text = "জমা: ${formatTk(item.depositAmount)} • পরিশোধ: ${formatTk(item.settlementAmount)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "হিসাবের অবস্থা: ${formatTk(item.resultingBalance)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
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
            Text("আগের পৃষ্ঠা", fontSize = 12.sp)
        }
        Text(
            text = "পৃষ্ঠা ${currentPage + 1} / $totalPages",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        OutlinedButton(
            onClick = onNext,
            enabled = currentPage < totalPages - 1
        ) {
            Text("পরের পৃষ্ঠা", fontSize = 12.sp)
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
    profileBitmap: ImageBitmap?,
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
        // প্রোফাইল সেটিংস সেকশন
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
                        text = "প্রোফাইল সেটিংস",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyHeaderColor
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HeaderProfileAvatar(
                            bitmap = profileBitmap,
                            size = 64.dp,
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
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

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("ইউজার নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("ফোন নাম্বার") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("ইমেইল") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dobInput,
                        onValueChange = { dobInput = it },
                        label = { Text("জন্মতারিখ (যেমন: 01/01/1995)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { onSaveProfile(nameInput, usernameInput, phoneInput, emailInput, dobInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("প্রোফাইল সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // আয়ের উৎস সেটিংস
        item {
            CommaListWithCheckedDropdownBox(
                sectionTitle = "আয়ের উৎস সেটিংস",
                commaListLabel = "আপনার আয়ের উৎসঃ",
                dropdownLabel = "আয়ের উৎস ড্রপডাউন",
                customInputLabel = "নতুন আয়ের উৎস লিখুন",
                items = incomeSources,
                onAddItem = { newItem ->
                    onAddIncomeSource(newItem)
                    onNotify("'$newItem' আয়ের উৎসে যুক্ত হয়েছে")
                }
            )
        }

        // ব্যয়ের খাত সেটিংস
        item {
            CommaListWithCheckedDropdownBox(
                sectionTitle = "ব্যয়ের খাত সেটিংস",
                commaListLabel = "আপনার ব্যয়ের খাতঃ",
                dropdownLabel = "ব্যয়ের খাত ড্রপডাউন",
                customInputLabel = "নতুন ব্যয়ের খাত লিখুন",
                items = expenseSources,
                onAddItem = { newItem ->
                    onAddExpenseSource(newItem)
                    onNotify("'$newItem' ব্যয়ের খাতে যুক্ত হয়েছে")
                }
            )
        }

        // লেনদেনের সেটিংস (দোকানদার, ঋণ, আমি পাবো)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "লেনদেনের সেটিংস",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyHeaderColor
                    )

                    CommaListWithCheckedDropdownBox(
                        sectionTitle = "দোকানদারের তালিকা",
                        commaListLabel = "আপনার দোকানসমূহঃ",
                        dropdownLabel = "দোকান ড্রপডাউন",
                        customInputLabel = "নতুন দোকানের নাম লিখুন",
                        items = shopNames,
                        onAddItem = {
                            onAddShopName(it)
                            onNotify("'$it' দোকানের তালিকায় যুক্ত হয়েছে")
                        },
                        wrapInCard = false
                    )

                    HorizontalDivider()

                    CommaListWithCheckedDropdownBox(
                        sectionTitle = "ঋণের তালিকা",
                        commaListLabel = "আপনার ঋণদাতাসমূহঃ",
                        dropdownLabel = "ঋণদাতা ড্রপডাউন",
                        customInputLabel = "নতুন ঋণদাতার নাম লিখুন",
                        items = loanLenders,
                        onAddItem = {
                            onAddLoanLender(it)
                            onNotify("'$it' ঋণের তালিকায় যুক্ত হয়েছে")
                        },
                        wrapInCard = false
                    )

                    HorizontalDivider()

                    CommaListWithCheckedDropdownBox(
                        sectionTitle = "আমি পাবো তালিকা",
                        commaListLabel = "যাদের কাছে পাবোঃ",
                        dropdownLabel = "ব্যক্তির নাম ড্রপডাউন",
                        customInputLabel = "নতুন ব্যক্তির নাম লিখুন",
                        items = receivablePersons,
                        onAddItem = {
                            onAddReceivablePerson(it)
                            onNotify("'$it' আমি পাবো তালিকায় যুক্ত হয়েছে")
                        },
                        wrapInCard = false
                    )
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
            if (wrapInCard) {
                Text(
                    text = sectionTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyHeaderColor
                )
            } else {
                Text(
                    text = sectionTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyHeaderColor
                )
            }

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
                            val alreadyAdded = true
                            DropdownMenuItem(
                                leadingIcon = {
                                    Checkbox(
                                        checked = alreadyAdded,
                                        onCheckedChange = null
                                    )
                                },
                                text = {
                                    Text(
                                        text = "$entry (যুক্ত আছে)",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                onClick = {
                                    selectedFromDropdown = entry
                                    dropdownExpanded = false
                                    duplicateWarning = "'$entry' ইতিপূর্বে যুক্ত আছে, পুনরায় যোগ করা যাবে না।"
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
                            if (clean.isEmpty()) return@Button
                            val exists = items.any { it.equals(clean, ignoreCase = true) }
                            if (exists) {
                                duplicateWarning = "'$clean' ইতিপূর্বে যুক্ত আছে, পুনরায় যোগ করা যাবে না।"
                            } else {
                                onAddItem(clean)
                                selectedFromDropdown = clean
                                customInput = ""
                                duplicateWarning = null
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
            Box(modifier = Modifier.padding(12.dp)) {
                contentBlock()
            }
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
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = NavyHeaderColor
                    )
                },
                text = {
                    Text(
                        text = addOptionText,
                        fontWeight = FontWeight.Bold,
                        color = NavyHeaderColor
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
