package com.hisab.assistant.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val NavyHeaderColor = Color(0xFF131C80)
private val LightBlueIndicator = Color(0xFF313EA8)
private val WhiteOnNavy = Color.White

private val DarkCanvasBg = Color(0xFF060707)
private val SageCardBg = Color(0xFF6B968D)
private val DarkCircleIconBg = Color(0xFF212423)
private val NeonLimeAccent = Color(0xFFD6F716)
private val BalanceGreenDark = Color(0xFF157A3D)
private val ExpenseRedDark = Color(0xFFC82828)
private val UnverifiedYellow = Color(0xFFFFC107)

private const val PREFS_NAME = "hisab_app_persistent_store"
private const val KEY_SIGNED_IN_GMAIL = "signed_in_gmail"
private const val KEY_SESSION_ACTIVE = "session_active"
private const val KEY_BACKUPS_JSON = "drive_backups_json"
private const val KEY_SETTINGS_JSON = "persistent_settings_json"
private const val KEY_NOTIFS_JSON = "persistent_notifications_json"
private const val KEY_USERS_JSON = "registered_users_json"

private enum class AppRoute(val title: String) {
    AUTH("লগিন / রেজিষ্ট্রেশন"),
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

private enum class TransactionType {
    EXPENSE_PURCHASE,
    EXPENSE_DEPOSIT,
    LOAN_TOOK,
    LOAN_GAVE,
    LOAN_REPAID_BY_ME,
    LOAN_REPAID_TO_ME
}

private data class RegisteredUserAccount(
    val fullName: String,
    val username: String,
    val email: String,
    val password: String,
    val isEmailVerified: Boolean
)

private data class VoiceDraft(
    val category: VoiceCategory,
    val transactionType: TransactionType,
    val partyOrSourceName: String?,
    val amount: Double?,
    val isMissingParty: Boolean,
    val summaryForUser: String,
    val finalSuccessMessage: String
)

private enum class VoiceStage {
    STANDBY_ICON_ONLY,
    LISTENING_COMMAND,
    CONFIRM_ADD_PARTY,
    CONFIRM_ENTRY
}

private data class EntryDetailItem(
    val id: Int,
    val entryUid: String,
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
    val entryUid: String,
    val title: String,
    val subtitle: String,
    val date: String,
    val amountText: String,
    val isPositive: Boolean,
    val linkedGroupKey: String? = null,
    val linkedCategoryLabel: String? = null
)

private data class AppNotificationItem(
    val id: String,
    val title: String,
    val detail: String,
    val dateTime: String
)

private data class DriveAccountBackupRecord(
    val gmail: String,
    val loginCount: Int,
    val lastBackupDateTime: String,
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

private fun currentDateTimeFormatted(): String {
    return SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(Date())
}

private fun generateSixDigitVerificationCode(): String {
    return Random.nextInt(100000, 1000000).toString()
}

private fun sendVerificationCodeViaEmailApp(
    context: Context,
    recipientGmail: String,
    code: String,
    onResult: (String) -> Unit
) {
    val subject = "HisabApp ভেরিফিকেশন কোড: $code"
    val body = "আপনার HisabApp অ্যাকাউন্ট ভেরিফাই করার ৬ ডিজিটের কোড হলো: $code\n\nসময়: ${currentDateTimeFormatted()}"

    val sendToIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:${Uri.encode(recipientGmail)}")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientGmail))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    val fallbackSendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "message/rfc822"
        putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientGmail))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        context.startActivity(sendToIntent)
        onResult("ইমেইল অ্যাপে ভেরিফিকেশন কোড ($code) পাঠানো হয়েছে। কোডটি লিখে যাচাই করুন।")
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(Intent.createChooser(fallbackSendIntent, "ইমেইল অ্যাপ নির্বাচন করুন").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            onResult("ইমেইল অ্যাপ চালু হয়েছে। কোড ($code) দেখে নিচে লিখুন।")
        } catch (_: Exception) {
            onResult("ভেরিফিকেশন কোড তৈরি হয়েছে: $code — নিচে লিখে যাচাই করুন।")
        }
    }
}

private fun buildEntryUid(
    categoryLabel: String,
    keyName: String,
    date: String,
    typeLabel: String,
    amount: Double,
    note: String
): String {
    val cleanKey = keyName.trim().lowercase(Locale.getDefault())
    return "$categoryLabel|$cleanKey|$date|${typeLabel.trim()}|$amount|${note.trim()}"
}

private fun saveUsersToPrefs(context: Context, users: List<RegisteredUserAccount>) {
    val arr = JSONArray()
    users.forEach { u ->
        arr.put(
            JSONObject().apply {
                put("fullName", u.fullName)
                put("username", u.username)
                put("email", u.email)
                put("password", u.password)
                put("isEmailVerified", u.isEmailVerified)
            }
        )
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_USERS_JSON, arr.toString())
        .apply()
}

private fun loadUsersFromPrefs(context: Context): List<RegisteredUserAccount> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_USERS_JSON, null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        val out = mutableListOf<RegisteredUserAccount>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i)
            if (obj != null) {
                out.add(
                    RegisteredUserAccount(
                        fullName = obj.optString("fullName", "ব্যবহারকারী"),
                        username = obj.optString("username", ""),
                        email = obj.optString("email", ""),
                        password = obj.optString("password", ""),
                        isEmailVerified = obj.optBoolean("isEmailVerified", false)
                    )
                )
            }
        }
        out
    } catch (_: Exception) {
        emptyList()
    }
}

private fun entryDetailToJson(item: EntryDetailItem): JSONObject {
    return JSONObject().apply {
        put("id", item.id)
        put("entryUid", item.entryUid)
        put("date", item.date)
        put("typeLabel", item.typeLabel)
        put("amount", item.amount)
        put("resultingPartyTotal", item.resultingPartyTotal)
        put("note", item.note)
    }
}

private fun entryDetailFromJson(obj: JSONObject): EntryDetailItem {
    val id = obj.optInt("id", 0)
    val date = obj.optString("date", currentDateFormatted())
    val typeLabel = obj.optString("typeLabel", "")
    val amount = obj.optDouble("amount", 0.0)
    val resulting = obj.optDouble("resultingPartyTotal", 0.0)
    val note = obj.optString("note", "")
    val uid = obj.optString("entryUid", "").ifBlank {
        buildEntryUid("", "", date, typeLabel, amount, note)
    }
    return EntryDetailItem(id, uid, date, typeLabel, amount, resulting, note)
}

private fun groupedEntryToJson(group: GroupedEntry): JSONObject {
    return JSONObject().apply {
        put("keyName", group.keyName)
        put("categoryLabel", group.categoryLabel)
        put("latestDate", group.latestDate)
        put("latestShortStatus", group.latestShortStatus)
        put("latestNumericValue", group.latestNumericValue)
        put("isPositive", group.isPositive)
        val arr = JSONArray()
        group.entries.forEach { arr.put(entryDetailToJson(it)) }
        put("entries", arr)
    }
}

private fun groupedEntryFromJson(obj: JSONObject): GroupedEntry {
    val list = mutableListOf<EntryDetailItem>()
    val arr = obj.optJSONArray("entries") ?: JSONArray()
    for (i in 0 until arr.length()) {
        val itemObj = arr.optJSONObject(i)
        if (itemObj != null) list.add(entryDetailFromJson(itemObj))
    }
    return GroupedEntry(
        keyName = obj.optString("keyName", ""),
        categoryLabel = obj.optString("categoryLabel", ""),
        latestDate = obj.optString("latestDate", currentDateFormatted()),
        latestShortStatus = obj.optString("latestShortStatus", ""),
        latestNumericValue = obj.optDouble("latestNumericValue", 0.0),
        isPositive = obj.optBoolean("isPositive", false),
        entries = list
    )
}

private fun recentActivityToJson(item: RecentActivityItem): JSONObject {
    return JSONObject().apply {
        put("id", item.id)
        put("entryUid", item.entryUid)
        put("title", item.title)
        put("subtitle", item.subtitle)
        put("date", item.date)
        put("amountText", item.amountText)
        put("isPositive", item.isPositive)
        put("linkedGroupKey", item.linkedGroupKey ?: "")
        put("linkedCategoryLabel", item.linkedCategoryLabel ?: "")
    }
}

private fun recentActivityFromJson(obj: JSONObject): RecentActivityItem {
    val title = obj.optString("title", "")
    val subtitle = obj.optString("subtitle", "")
    val date = obj.optString("date", currentDateFormatted())
    val amountText = obj.optString("amountText", "")
    val uid = obj.optString("entryUid", "").ifBlank { "$title|$subtitle|$date|$amountText" }
    return RecentActivityItem(
        id = obj.optInt("id", 0),
        entryUid = uid,
        title = title,
        subtitle = subtitle,
        date = date,
        amountText = amountText,
        isPositive = obj.optBoolean("isPositive", false),
        linkedGroupKey = obj.optString("linkedGroupKey", "").takeIf { it.isNotBlank() },
        linkedCategoryLabel = obj.optString("linkedCategoryLabel", "").takeIf { it.isNotBlank() }
    )
}

private fun stringListToJsonArray(list: List<String>): JSONArray {
    return JSONArray().apply { list.forEach { put(it) } }
}

private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
    if (arr == null) return emptyList()
    val out = mutableListOf<String>()
    for (i in 0 until arr.length()) {
        val v = arr.optString(i, "").trim()
        if (v.isNotBlank()) out.add(v)
    }
    return out
}

private fun groupListToJsonArray(list: List<GroupedEntry>): JSONArray {
    return JSONArray().apply { list.forEach { put(groupedEntryToJson(it)) } }
}

private fun jsonArrayToGroupList(arr: JSONArray?): List<GroupedEntry> {
    if (arr == null) return emptyList()
    val out = mutableListOf<GroupedEntry>()
    for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i)
        if (obj != null) out.add(groupedEntryFromJson(obj))
    }
    return out
}

private fun backupRecordToJson(rec: DriveAccountBackupRecord): JSONObject {
    return JSONObject().apply {
        put("gmail", rec.gmail)
        put("loginCount", rec.loginCount)
        put("lastBackupDateTime", rec.lastBackupDateTime)
        put("totalIncome", rec.totalIncome)
        put("totalExpense", rec.totalExpense)
        put("totalShopDue", rec.totalShopDue)
        put("totalLoanDue", rec.totalLoanDue)
        put("totalReceivable", rec.totalReceivable)
        put("incomeSources", stringListToJsonArray(rec.incomeSources))
        put("expenseSources", stringListToJsonArray(rec.expenseSources))
        put("shopNames", stringListToJsonArray(rec.shopNames))
        put("loanLenders", stringListToJsonArray(rec.loanLenders))
        put("receivablePersons", stringListToJsonArray(rec.receivablePersons))
        put("incomeGroups", groupListToJsonArray(rec.incomeGroups))
        put("expenseGroups", groupListToJsonArray(rec.expenseGroups))
        put("shopDueGroups", groupListToJsonArray(rec.shopDueGroups))
        put("loanGroups", groupListToJsonArray(rec.loanGroups))
        put("receivableGroups", groupListToJsonArray(rec.receivableGroups))
        val recArr = JSONArray()
        rec.recentActivities.forEach { recArr.put(recentActivityToJson(it)) }
        put("recentActivities", recArr)
    }
}

private fun backupRecordFromJson(obj: JSONObject): DriveAccountBackupRecord {
    val actList = mutableListOf<RecentActivityItem>()
    val actArr = obj.optJSONArray("recentActivities") ?: JSONArray()
    for (i in 0 until actArr.length()) {
        val itemObj = actArr.optJSONObject(i)
        if (itemObj != null) actList.add(recentActivityFromJson(itemObj))
    }
    val legacyDate = obj.optString("lastBackupDate", currentDateFormatted())
    val dateTime = obj.optString("lastBackupDateTime", "").ifBlank { "$legacyDate 12:00 PM" }
    return DriveAccountBackupRecord(
        gmail = obj.optString("gmail", ""),
        loginCount = obj.optInt("loginCount", 1),
        lastBackupDateTime = dateTime,
        totalIncome = obj.optDouble("totalIncome", 0.0),
        totalExpense = obj.optDouble("totalExpense", 0.0),
        totalShopDue = obj.optDouble("totalShopDue", 0.0),
        totalLoanDue = obj.optDouble("totalLoanDue", 0.0),
        totalReceivable = obj.optDouble("totalReceivable", 0.0),
        incomeSources = jsonArrayToStringList(obj.optJSONArray("incomeSources")),
        expenseSources = jsonArrayToStringList(obj.optJSONArray("expenseSources")),
        shopNames = jsonArrayToStringList(obj.optJSONArray("shopNames")),
        loanLenders = jsonArrayToStringList(obj.optJSONArray("loanLenders")),
        receivablePersons = jsonArrayToStringList(obj.optJSONArray("receivablePersons")),
        incomeGroups = jsonArrayToGroupList(obj.optJSONArray("incomeGroups")),
        expenseGroups = jsonArrayToGroupList(obj.optJSONArray("expenseGroups")),
        shopDueGroups = jsonArrayToGroupList(obj.optJSONArray("shopDueGroups")),
        loanGroups = jsonArrayToGroupList(obj.optJSONArray("loanGroups")),
        receivableGroups = jsonArrayToGroupList(obj.optJSONArray("receivableGroups")),
        recentActivities = actList
    )
}

private fun saveBackupsToPrefs(context: Context, records: List<DriveAccountBackupRecord>) {
    val arr = JSONArray()
    records.forEach { arr.put(backupRecordToJson(it)) }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_BACKUPS_JSON, arr.toString())
        .apply()
}

private fun loadBackupsFromPrefs(context: Context): List<DriveAccountBackupRecord> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_BACKUPS_JSON, null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        val out = mutableListOf<DriveAccountBackupRecord>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i)
            if (obj != null) out.add(backupRecordFromJson(obj))
        }
        out
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveSessionToPrefs(context: Context, active: Boolean, gmail: String?) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_SESSION_ACTIVE, active && !gmail.isNullOrBlank())
        .putString(KEY_SIGNED_IN_GMAIL, if (active) gmail else null)
        .apply()
}

private fun loadSessionFromPrefs(context: Context): Pair<Boolean, String?> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val active = prefs.getBoolean(KEY_SESSION_ACTIVE, false)
    val gmail = prefs.getString(KEY_SIGNED_IN_GMAIL, null)?.trim()?.lowercase(Locale.getDefault())
    return if (active && !gmail.isNullOrBlank()) Pair(true, gmail) else Pair(false, null)
}

private fun saveSettingsToPrefs(
    context: Context,
    fullName: String,
    username: String,
    phone: String,
    email: String,
    birthDate: String,
    voiceEnabled: Boolean,
    wakeCmd: String,
    stopCmd: String,
    isEmailVerified: Boolean,
    incomeSources: List<String>,
    expenseSources: List<String>,
    shopNames: List<String>,
    loanLenders: List<String>,
    receivablePersons: List<String>
) {
    val obj = JSONObject().apply {
        put("fullName", fullName)
        put("username", username)
        put("phone", phone)
        put("email", email)
        put("birthDate", birthDate)
        put("voiceEnabled", voiceEnabled)
        put("wakeCmd", wakeCmd)
        put("stopCmd", stopCmd)
        put("isEmailVerified", isEmailVerified)
        put("incomeSources", stringListToJsonArray(incomeSources))
        put("expenseSources", stringListToJsonArray(expenseSources))
        put("shopNames", stringListToJsonArray(shopNames))
        put("loanLenders", stringListToJsonArray(loanLenders))
        put("receivablePersons", stringListToJsonArray(receivablePersons))
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_SETTINGS_JSON, obj.toString())
        .apply()
}

private fun loadSettingsFromPrefs(context: Context): JSONObject? {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_SETTINGS_JSON, null) ?: return null
    return try {
        JSONObject(raw)
    } catch (_: Exception) {
        null
    }
}

private fun saveNotificationsToPrefs(context: Context, items: List<AppNotificationItem>) {
    val arr = JSONArray()
    items.forEach { n ->
        arr.put(
            JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("detail", n.detail)
                put("dateTime", n.dateTime)
            }
        )
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_NOTIFS_JSON, arr.toString())
        .apply()
}

private fun loadNotificationsFromPrefs(context: Context): List<AppNotificationItem> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_NOTIFS_JSON, null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        val out = mutableListOf<AppNotificationItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i)
            if (obj != null) {
                out.add(
                    AppNotificationItem(
                        id = obj.optString("id", "n_$i"),
                        title = obj.optString("title", ""),
                        detail = obj.optString("detail", ""),
                        dateTime = obj.optString("dateTime", currentDateTimeFormatted())
                    )
                )
            }
        }
        out
    } catch (_: Exception) {
        emptyList()
    }
}

private fun findDriveBackup(
    records: List<DriveAccountBackupRecord>,
    gmail: String
): DriveAccountBackupRecord? {
    val clean = gmail.trim().lowercase(Locale.getDefault())
    if (clean.isBlank()) return null
    return records.firstOrNull { it.gmail.lowercase(Locale.getDefault()) == clean }
}

private fun upsertDriveBackup(
    records: MutableList<DriveAccountBackupRecord>,
    record: DriveAccountBackupRecord,
    context: Context
) {
    val idx = records.indexOfFirst { it.gmail.equals(record.gmail, ignoreCase = true) }
    if (idx >= 0) {
        records[idx] = record
    } else {
        records.add(record)
    }
    saveBackupsToPrefs(context, records)
}

private fun formatBalanceCommaTk(value: Double): String {
    val formatter = if (value % 1.0 == 0.0) {
        DecimalFormat("#,##0")
    } else {
        DecimalFormat("#,##0.##")
    }
    return "৳${formatter.format(value)}"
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

private fun normalizeBanglaDigits(input: String): String {
    val map = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )
    return input.map { map[it] ?: it }.joinToString("")
}

private fun normalizeCommandText(raw: String): String {
    val canonical = raw
        .replace("\u09DC", "\u09A1\u09BC")
        .replace("\u09DD", "\u09A2\u09BC")
        .replace("\u09DF", "\u09AF\u09BC")
    return normalizeBanglaDigits(canonical)
        .lowercase(Locale.getDefault())
        .replace(Regex("""[^\p{L}\p{M}\p{N}\s]"""), " ")
        .replace(Regex("""\s+"""), " ")
        .trim()
}

private fun containsKeyword(normalized: String, vararg keywords: String): Boolean {
    for (keyword in keywords) {
        val nk = normalizeCommandText(keyword)
        if (nk.isNotEmpty() && normalized.contains(nk)) {
            return true
        }
    }
    return false
}

private fun matchesStopCommand(spokenNorm: String, configuredStopCommand: String): Boolean {
    val stopNorm = normalizeCommandText(configuredStopCommand.ifBlank { "হিসাব বন্ধ কর" })
    if (stopNorm.isNotEmpty() && spokenNorm.contains(stopNorm)) return true
    return containsKeyword(spokenNorm, "বন্ধ কর", "বন্ধ করো", "হিসাব শেষ", "হিসাব বন্ধ")
}

private fun isAffirmativeReply(norm: String): Boolean {
    return norm == "হ্যাঁ" || norm == "হ্যা" || norm == "ঠিক আছে" ||
        containsKeyword(norm, "হ্যাঁ", "ঠিক আছে", "ঠিক", "কনফার্ম", "সেভ", "সংরক্ষণ", "যোগ কর", "অবশ্যই", "এন্ট্রি কর")
}

private fun isNegativeReply(norm: String): Boolean {
    return norm == "না" || norm.startsWith("না ") ||
        containsKeyword(norm, "বাতিল", "ক্যানসেল", "উল্টো", "না না")
}

private fun findCategoryFromSettingsLists(
    normalized: String,
    shopNames: List<String>,
    loanLenders: List<String>,
    receivablePersons: List<String>,
    incomeSources: List<String>,
    expenseSources: List<String>
): Pair<VoiceCategory, String?> {
    val pools = listOf(
        VoiceCategory.SHOP_DUE to shopNames,
        VoiceCategory.LOAN to loanLenders,
        VoiceCategory.RECEIVABLE to receivablePersons,
        VoiceCategory.INCOME to incomeSources,
        VoiceCategory.EXPENSE to expenseSources
    )

    for ((category, names) in pools) {
        for (candidate in names) {
            val cleanCand = normalizeCommandText(candidate)
            if (cleanCand.length >= 2 && normalized.contains(cleanCand)) {
                return Pair(category, candidate)
            }
        }
    }
    for ((category, names) in pools) {
        for (candidate in names) {
            val cleanCand = normalizeCommandText(candidate)
            if (cleanCand.length < 2) continue
            val firstWord = cleanCand.split(" ").firstOrNull() ?: continue
            if (firstWord.length >= 2 && normalized.contains(firstWord)) {
                return Pair(category, candidate)
            }
            val lastWord = cleanCand.split(" ").lastOrNull() ?: continue
            if (lastWord.length >= 3 && normalized.contains(lastWord)) {
                return Pair(category, candidate)
            }
        }
    }
    return Pair(VoiceCategory.UNKNOWN, null)
}

private fun parseCategoryFromKeywords(normalized: String): VoiceCategory {
    if (containsKeyword(normalized, "দোকান", "দোকানে", "দোকানদার", "স্টোর", "বাকি")) {
        return VoiceCategory.SHOP_DUE
    }
    if (containsKeyword(normalized, "ধার", "ধারে", "হাওলাত", "হাওলাদ", "ঋণ", "ঋন", "লোন")) {
        return VoiceCategory.LOAN
    }
    if (containsKeyword(normalized, "পাবো", "পাবে", "পাই", "পাওনা", "দিলাম", "দিয়েছি")) {
        return VoiceCategory.RECEIVABLE
    }
    if (containsKeyword(normalized, "আয়", "পেয়েছি", "পেয়েছে", "বেতন", "ইনকাম", "আয়ের")) {
        return VoiceCategory.INCOME
    }
    if (containsKeyword(normalized, "ব্যয়", "খরচ", "কিনেছি", "খরচের")) {
        return VoiceCategory.EXPENSE
    }
    return VoiceCategory.UNKNOWN
}

private fun parseTransactionType(normalized: String, category: VoiceCategory): TransactionType {
    return when (category) {
        VoiceCategory.SHOP_DUE -> {
            if (containsKeyword(normalized, "জমা", "পরিশোধ")) {
                TransactionType.EXPENSE_DEPOSIT
            } else {
                TransactionType.EXPENSE_PURCHASE
            }
        }
        VoiceCategory.LOAN -> {
            if (containsKeyword(normalized, "পরিশোধ", "শোধ")) {
                TransactionType.LOAN_REPAID_BY_ME
            } else {
                TransactionType.LOAN_TOOK
            }
        }
        VoiceCategory.RECEIVABLE -> {
            if (containsKeyword(normalized, "পরিশোধ", "শোধ", "দিয়ে দিল", "দিয়েছে")) {
                TransactionType.LOAN_REPAID_TO_ME
            } else {
                TransactionType.LOAN_GAVE
            }
        }
        else -> TransactionType.EXPENSE_PURCHASE
    }
}

private fun extractFirstNumberOrNull(normalized: String): Double? {
    val spoken = banglaSpokenNumberToDigits(normalized)
    val match = Regex("""\d+(?:\.\d+)?""").find(spoken)
    return match?.value?.toDoubleOrNull()?.takeIf { it > 0.0 }
}

private fun banglaSpokenNumberToDigits(input: String): String {
    if (Regex("""\d""").containsMatchIn(input)) return input

    val hundredCompounds = mapOf(
        "একশো" to 100.0, "একশত" to 100.0, "একশ" to 100.0, "শত" to 100.0, "শো" to 100.0,
        "দুইশো" to 200.0, "দুইশত" to 200.0, "দুইশ" to 200.0,
        "তিনশো" to 300.0, "তিনশত" to 300.0, "তিনশ" to 300.0,
        "চারশো" to 400.0, "চারশত" to 400.0, "চারশ" to 400.0,
        "পাঁচশো" to 500.0, "পাঁচশত" to 500.0, "পাঁচশ" to 500.0,
        "ছয়শো" to 600.0, "ছয়শত" to 600.0, "ছয়শ" to 600.0,
        "সাতশো" to 700.0, "সাতশত" to 700.0, "সাতশ" to 700.0,
        "আটশো" to 800.0, "আটশত" to 800.0, "আটশ" to 800.0,
        "নয়শো" to 900.0, "নয়শত" to 900.0, "নয়শ" to 900.0, "নশো" to 900.0,
        "আড়াইশ" to 250.0, "আধশো" to 50.0
    )
    val digitWords = mapOf(
        "শূন্য" to 0.0, "এক" to 1.0, "দুই" to 2.0, "তিন" to 3.0, "চার" to 4.0,
        "পাঁচ" to 5.0, "ছয়" to 6.0, "সাত" to 7.0, "আট" to 8.0, "নয়" to 9.0,
        "দশ" to 10.0, "এগারো" to 11.0, "বারো" to 12.0, "তেরো" to 13.0, "চৌদ্দ" to 14.0,
        "পনেরো" to 15.0, "ষোলো" to 16.0, "সতেরো" to 17.0, "আঠারো" to 18.0, "ঊনিশ" to 19.0,
        "বিশ" to 20.0, "ত্রিশ" to 30.0, "চল্লিশ" to 40.0, "পঞ্চাশ" to 50.0,
        "ষাট" to 60.0, "সত্তর" to 70.0, "আশি" to 80.0, "নব্বই" to 90.0,
        "আড়াই" to 2.5, "সাড়ে" to 0.5
    )
    val unitWords = mapOf(
        "হাজার" to 1000.0, "সহস্র" to 1000.0, "লাখ" to 100000.0, "কোটি" to 10000000.0
    )

    fun convertRun(run: List<String>): Double? {
        var total = 0.0
        var current = 0.0
        var matched = false
        for (token in run) {
            when {
                hundredCompounds.containsKey(token) -> {
                    current += hundredCompounds[token]!!
                    matched = true
                }
                digitWords.containsKey(token) -> {
                    val v = digitWords[token]!!
                    current += v
                    matched = true
                }
                unitWords.containsKey(token) -> {
                    current = (if (current == 0.0) 1.0 else current) * unitWords[token]!!
                    total += current
                    current = 0.0
                    matched = true
                }
                else -> return if (matched) null else null
            }
        }
        total += current
        return if (matched && total > 0.0) total else null
    }

    val tokens = input.split(" ").filter { it.isNotBlank() }
    val out = mutableListOf<String>()
    val run = mutableListOf<String>()

    fun flushRun() {
        if (run.isEmpty()) return
        val value = convertRun(run)
        if (value != null && value == value.toLong().toDouble()) {
            out.add(value.toLong().toString())
        } else if (value != null) {
            out.add(value.toString())
        } else {
            out.addAll(run)
        }
        run.clear()
    }

    for (token in tokens) {
        val isNumberToken = hundredCompounds.containsKey(token) ||
            digitWords.containsKey(token) || unitWords.containsKey(token)
        if (isNumberToken) {
            run.add(token)
        } else {
            flushRun()
            out.add(token)
        }
    }
    flushRun()

    return out.joinToString(" ")
}

private fun extractCandidateNameOrNull(normalized: String): String? {
    val numberWords = setOf(
        "শূন্য", "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ",
        "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোলো", "সতেরো", "আঠারো", "ঊনিশ", "বিশ",
        "ত্রিশ", "চল্লিশ", "পঞ্চাশ", "ষাট", "সত্তর", "আশি", "নব্বই",
        "একশো", "দুইশো", "তিনশো", "চারশো", "পাঁচশো", "ছয়শো", "সাতশো", "আটশো", "নয়শো",
        "শো", "শত", "হাজার", "লাখ", "কোটি", "আড়াই", "সাড়ে", "আধ"
    )
    val stripped = normalized
        .replace(Regex("""\d+(?:\.\d+)?"""), " ")
        .replace(Regex("""[^\p{L}\p{M}\p{N}\s\-]"""), " ")
        .split(" ")
        .filter { it.length >= 2 && it !in numberWords }
        .filterNot { token ->
            containsKeyword(
                token,
                "টাকা", "আয়", "ব্যয়", "খরচ", "বাকি", "দোকান", "দোকানে", "দোকানদার",
                "ঋণ", "ঋন", "হাওলাত", "হাওলাদ", "ধার", "পাবো", "পাবে", "পাওনা", "জমা", "পরিশোধ",
                "শোধ", "দিলাম", "দিয়েছি", "পেয়েছি", "পেয়েছে", "নিলাম", "নিয়েছি", "দেনা", "পাব",
                "পাই", "কাছে", "কাছ", "আমার", "আমি", "করে", "দিয়ে", "হিসাব", "শুরু", "কর", "করো",
                "হ্যাঁ", "ঠিক", "আছে", "কনফার্ম", "সেভ", "সংরক্ষণ", "বাতিল", "না", "স্টোর", "স্টোরে",
                "লোন", "বেতন", "ইনকাম", "খাত", "উৎস", "থেকে", "ছিল", "যোগ", "বন্ধ"
            )
        }
        .joinToString(" ")
        .trim()

    if (stripped.isBlank()) return null
    return stripped
}

private fun buildOrUpdateVoiceDraft(
    rawSpokenText: String,
    existingPartialDraft: VoiceDraft?,
    incomeSources: List<String>,
    expenseSources: List<String>,
    shopNames: List<String>,
    loanLenders: List<String>,
    receivablePersons: List<String>,
    currentBalanceProvider: (VoiceCategory, String) -> Double
): Pair<VoiceDraft, String?> {
    val normalized = banglaSpokenNumberToDigits(normalizeCommandText(rawSpokenText))

    val (matchedCatFromList, matchedNameFromList) = findCategoryFromSettingsLists(
        normalized = normalized,
        shopNames = shopNames,
        loanLenders = loanLenders,
        receivablePersons = receivablePersons,
        incomeSources = incomeSources,
        expenseSources = expenseSources
    )

    val keywordCat = parseCategoryFromKeywords(normalized)

    val resolvedCategory = when {
        matchedCatFromList != VoiceCategory.UNKNOWN -> matchedCatFromList
        keywordCat != VoiceCategory.UNKNOWN -> keywordCat
        existingPartialDraft != null && existingPartialDraft.category != VoiceCategory.UNKNOWN -> existingPartialDraft.category
        else -> VoiceCategory.UNKNOWN
    }

    val transType = if (
        containsKeyword(normalized, "জমা", "পরিশোধ", "শোধ", "নিয়েছি", "নিলাম", "পাবো", "পাবে", "পাব", "বাকি")
    ) {
        parseTransactionType(normalized, resolvedCategory)
    } else {
        existingPartialDraft?.transactionType ?: parseTransactionType(normalized, resolvedCategory)
    }

    val amount = extractFirstNumberOrNull(normalized) ?: existingPartialDraft?.amount

    val resolvedName = matchedNameFromList
        ?: extractCandidateNameOrNull(normalized)
        ?: existingPartialDraft?.partyOrSourceName

    if (resolvedCategory == VoiceCategory.UNKNOWN) {
        val draft = VoiceDraft(
            category = VoiceCategory.UNKNOWN,
            transactionType = transType,
            partyOrSourceName = resolvedName,
            amount = amount,
            isMissingParty = false,
            summaryForUser = "",
            finalSuccessMessage = "সেভ করেছি।"
        )
        return Pair(draft, "কোথায় যোগ হবে?")
    }

    if (resolvedName.isNullOrBlank()) {
        val draft = VoiceDraft(
            category = resolvedCategory,
            transactionType = transType,
            partyOrSourceName = null,
            amount = amount,
            isMissingParty = false,
            summaryForUser = "",
            finalSuccessMessage = "সেভ করেছি।"
        )
        return Pair(draft, "নাম বলুন।")
    }

    if (amount == null || amount <= 0.0) {
        val draft = VoiceDraft(
            category = resolvedCategory,
            transactionType = transType,
            partyOrSourceName = resolvedName,
            amount = null,
            isMissingParty = matchedNameFromList == null &&
                resolvedCategory != VoiceCategory.INCOME &&
                resolvedCategory != VoiceCategory.EXPENSE,
            summaryForUser = "",
            finalSuccessMessage = "সেভ করেছি।"
        )
        return Pair(draft, "কত টাকা?")
    }

    val isMissingParty = matchedNameFromList == null &&
        resolvedCategory != VoiceCategory.INCOME &&
        resolvedCategory != VoiceCategory.EXPENSE

    val prevBalance = currentBalanceProvider(resolvedCategory, resolvedName)
    val newBalance = when (transType) {
        TransactionType.EXPENSE_PURCHASE -> prevBalance + amount
        TransactionType.EXPENSE_DEPOSIT -> (prevBalance - amount).coerceAtLeast(0.0)
        TransactionType.LOAN_TOOK -> prevBalance + amount
        TransactionType.LOAN_GAVE -> prevBalance + amount
        TransactionType.LOAN_REPAID_BY_ME -> (prevBalance - amount).coerceAtLeast(0.0)
        TransactionType.LOAN_REPAID_TO_ME -> (prevBalance - amount).coerceAtLeast(0.0)
    }

    val summaryText = when (transType) {
        TransactionType.EXPENSE_PURCHASE -> {
            if (resolvedCategory == VoiceCategory.SHOP_DUE) {
                "$resolvedName-এ ${formatTk(amount)} বাকি, মোট ${formatTk(newBalance)}। সেভ করব?"
            } else {
                "$resolvedName খাতে ${formatTk(amount)} ব্যয়। সেভ করব?"
            }
        }
        TransactionType.EXPENSE_DEPOSIT -> {
            "$resolvedName-এ ${formatTk(amount)} জমা, অবশিষ্ট ${formatTk(newBalance)}। সেভ করব?"
        }
        TransactionType.LOAN_TOOK -> {
            "$resolvedName-এর কাছে ${formatTk(amount)} ধার, মোট ${formatTk(newBalance)}। সেভ করব?"
        }
        TransactionType.LOAN_GAVE -> {
            "$resolvedName-কে ${formatTk(amount)} দিলাম, মোট পাওনা ${formatTk(newBalance)}। সেভ করব?"
        }
        TransactionType.LOAN_REPAID_BY_ME -> {
            "$resolvedName-কে ${formatTk(amount)} শোধ, বাকি ${formatTk(newBalance)}। সেভ করব?"
        }
        TransactionType.LOAN_REPAID_TO_ME -> {
            "$resolvedName দিল ${formatTk(amount)}, এখন পাব ${formatTk(newBalance)}। সেভ করব?"
        }
    }

    val completedSummary = if (resolvedCategory == VoiceCategory.INCOME) {
        "আয় ${formatTk(amount)}, বিবরণ: $resolvedName। সেভ করব?"
    } else {
        summaryText
    }

    val completedDraft = VoiceDraft(
        category = resolvedCategory,
        transactionType = transType,
        partyOrSourceName = resolvedName,
        amount = amount,
        isMissingParty = isMissingParty,
        summaryForUser = completedSummary,
        finalSuccessMessage = "সেভ করেছি।"
    )

    return Pair(completedDraft, null)
}

private fun buildDraftSummaryRows(draft: VoiceDraft?): List<VoiceDraftSummaryRow> {
    if (draft == null) return emptyList()
    val rows = mutableListOf<VoiceDraftSummaryRow>()
    rows.add(VoiceDraftSummaryRow("খাত", draft.category.banglaLabel))
    if (!draft.partyOrSourceName.isNullOrBlank()) {
        rows.add(VoiceDraftSummaryRow("নাম / উৎস", draft.partyOrSourceName))
    }
    if (draft.amount != null && draft.amount > 0.0) {
        rows.add(VoiceDraftSummaryRow("টাকার পরিমাণ", formatTk(draft.amount)))
    }
    return rows
}

@Composable
private fun ActiveVoicePanel(
    messages: List<VoiceChatMessage>,
    isAssistantSpeaking: Boolean,
    draftSummaryRows: List<VoiceDraftSummaryRow>,
    draftReady: Boolean,
    draftIsNewParty: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onStop: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141824)),
        border = BorderStroke(1.dp, NeonLimeAccent.copy(alpha = 0.45f))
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
                        tint = NeonLimeAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isAssistantSpeaking) "ভয়েস এসিস্ট্যান্ট বলছে..." else "ভয়েস এসিস্ট্যান্ট শুনছে...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonLimeAccent
                    )
                }
                IconButton(
                    onClick = onStop,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = "বন্ধ করুন",
                        tint = Color(0xFFFF8A8A),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (messages.isNotEmpty()) {
                val visibleMsgs = messages.takeLast(4)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    visibleMsgs.forEach { msg ->
                        val isUser = msg.fromUser
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isUser) LightBlueIndicator else Color(0xFF23293A),
                                contentColor = Color.White,
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(text = msg.text, fontSize = 12.sp, lineHeight = 16.sp)
                                    Text(
                                        text = msg.time,
                                        fontSize = 9.sp,
                                        color = Color.White.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (draftSummaryRows.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1D2436),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (draftIsNewParty) {
                            Text(
                                text = "নতুন নাম তালিকায় যুক্ত হবে",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonLimeAccent
                            )
                        }
                        draftSummaryRows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = row.label,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                                Text(
                                    text = row.value,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (draftReady) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BalanceGreenDark,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("সেভ করুন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        border = BorderStroke(1.dp, Color(0xFFFF8A8A)),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = Color(0xFFFF8A8A), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("বাতিল", fontSize = 12.sp, color = Color(0xFFFF8A8A), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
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
    val initialSession = remember { loadSessionFromPrefs(context) }
    val initialBackups = remember { loadBackupsFromPrefs(context) }
    val initialSettings = remember { loadSettingsFromPrefs(context) }
    val initialNotifs = remember { loadNotificationsFromPrefs(context) }
    val initialUsers = remember { loadUsersFromPrefs(context) }

    val registeredUsers = remember {
        mutableStateListOf<RegisteredUserAccount>().apply { addAll(initialUsers) }
    }

    var isLoggedIn by remember { mutableStateOf<Boolean>(initialSession.first) }
    var signedInGmail by remember {
        mutableStateOf<String?>(if (initialSession.first) initialSession.second else null)
    }

    var currentRoute by remember {
        mutableStateOf<AppRoute>(if (initialSession.first) AppRoute.HOME else AppRoute.AUTH)
    }
    var previousRouteBeforeDetail by remember { mutableStateOf<AppRoute>(AppRoute.HOME) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var fullName by remember { mutableStateOf<String>(initialSettings?.optString("fullName", "ব্যবহারকারী") ?: "ব্যবহারকারী") }
    var username by remember { mutableStateOf<String>(initialSettings?.optString("username", "hisab_user") ?: "hisab_user") }
    var phoneNumber by remember { mutableStateOf<String>(initialSettings?.optString("phone", "") ?: "") }
    var emailAddress by remember { mutableStateOf<String>(initialSettings?.optString("email", initialSession.second ?: "") ?: (initialSession.second ?: "")) }
    var birthDate by remember { mutableStateOf<String>(initialSettings?.optString("birthDate", "") ?: "") }
    var voiceCommandEnabled by remember { mutableStateOf<Boolean>(initialSettings?.optBoolean("voiceEnabled", true) ?: true) }
    var wakeCommandSetting by remember { mutableStateOf<String>(initialSettings?.optString("wakeCmd", "হিসাব শুরু কর") ?: "হিসাব শুরু কর") }
    var stopCommandSetting by remember { mutableStateOf<String>(initialSettings?.optString("stopCmd", "হিসাব বন্ধ কর") ?: "হিসাব বন্ধ কর") }
    var isEmailVerified by remember { mutableStateOf<Boolean>(initialSettings?.optBoolean("isEmailVerified", false) ?: false) }

    var showEmailVerifyDialog by remember { mutableStateOf<Boolean>(false) }
    var verifyTargetEmailInput by remember { mutableStateOf<String>(emailAddress) }
    var verifyErrorMsg by remember { mutableStateOf<String?>(null) }
    var generatedVerifyCode by remember { mutableStateOf<String?>(null) }
    var verifyCodeSentTime by remember { mutableStateOf<String>("") }
    var userEnteredVerifyCode by remember { mutableStateOf<String>("") }
    var codeCheckError by remember { mutableStateOf<String?>(null) }

    val driveBackupsList = remember {
        mutableStateListOf<DriveAccountBackupRecord>().apply { addAll(initialBackups) }
    }
    var pendingImportBackup by remember { mutableStateOf<DriveAccountBackupRecord?>(null) }
    var showImportConfirmDialog by remember { mutableStateOf<Boolean>(false) }

    val notificationsList = remember {
        mutableStateListOf<AppNotificationItem>().apply { addAll(initialNotifs) }
    }
    var showNotificationsDialog by remember { mutableStateOf<Boolean>(false) }
    var unreadNotifCount by remember { mutableIntStateOf(initialNotifs.size) }

    var profilePhotoPath by remember {
        mutableStateOf<String?>(
            File(context.filesDir, "user_profile_photo.jpg").takeIf { it.exists() }?.absolutePath
        )
    }
    val profileBitmap = remember(profilePhotoPath) { loadProfilePhoto(profilePhotoPath) }

    val incomeSources = remember {
        mutableStateListOf<String>().apply {
            val saved = jsonArrayToStringList(initialSettings?.optJSONArray("incomeSources"))
            addAll(saved.ifEmpty { listOf("বিক্রয়", "বেতন", "কমিশন", "ভাড়া") })
        }
    }
    val expenseSources = remember {
        mutableStateListOf<String>().apply {
            val saved = jsonArrayToStringList(initialSettings?.optJSONArray("expenseSources"))
            addAll(saved.ifEmpty { listOf("খাবার", "যাতায়াত", "দোকান ভাড়া", "বিদ্যুৎ বিল") })
        }
    }
    val shopNames = remember {
        mutableStateListOf<String>().apply {
            val saved = jsonArrayToStringList(initialSettings?.optJSONArray("shopNames"))
            addAll(saved.ifEmpty { listOf("রাব্বি স্টোর", "বিসমিল্লাহ স্টোর", "মদিনা ট্রেডার্স") })
        }
    }
    val loanLenders = remember {
        mutableStateListOf<String>().apply {
            val saved = jsonArrayToStringList(initialSettings?.optJSONArray("loanLenders"))
            addAll(saved.ifEmpty { listOf("করিম সাহেব", "রহিম ভাই") })
        }
    }
    val receivablePersons = remember {
        mutableStateListOf<String>().apply {
            val saved = jsonArrayToStringList(initialSettings?.optJSONArray("receivablePersons"))
            addAll(saved.ifEmpty { listOf("সুমন", "জাহিদ", "ফাহিম") })
        }
    }

    val incomeGroups = remember { mutableStateListOf<GroupedEntry>() }
    val expenseGroups = remember { mutableStateListOf<GroupedEntry>() }
    val shopDueGroups = remember { mutableStateListOf<GroupedEntry>() }
    val loanGroups = remember { mutableStateListOf<GroupedEntry>() }
    val receivableGroups = remember { mutableStateListOf<GroupedEntry>() }

    val recentActivities = remember { mutableStateListOf<RecentActivityItem>() }
    var nextActivityId by remember { mutableIntStateOf(1) }

    var selectedDetailGroup by remember { mutableStateOf<GroupedEntry?>(null) }
    var nextEntryId by remember { mutableIntStateOf(1) }

    var totalIncome by remember { mutableStateOf<Double>(0.0) }
    var totalExpense by remember { mutableStateOf<Double>(0.0) }
    var totalShopDue by remember { mutableStateOf<Double>(0.0) }
    var totalLoanDue by remember { mutableStateOf<Double>(0.0) }
    var totalReceivable by remember { mutableStateOf<Double>(0.0) }

    val currentBalance = (totalIncome - totalExpense).coerceAtLeast(0.0)

    fun persistAllSettings() {
        saveSettingsToPrefs(
            context = context,
            fullName = fullName,
            username = username,
            phone = phoneNumber,
            email = emailAddress,
            birthDate = birthDate,
            voiceEnabled = voiceCommandEnabled,
            wakeCmd = wakeCommandSetting,
            stopCmd = stopCommandSetting,
            isEmailVerified = isEmailVerified,
            incomeSources = incomeSources.toList(),
            expenseSources = expenseSources.toList(),
            shopNames = shopNames.toList(),
            loanLenders = loanLenders.toList(),
            receivablePersons = receivablePersons.toList()
        )
    }

    fun pushNotification(title: String, detail: String) {
        val stamp = currentDateTimeFormatted()
        val item = AppNotificationItem(
            id = "notif_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            title = title,
            detail = detail,
            dateTime = stamp
        )
        notificationsList.add(0, item)
        unreadNotifCount += 1
        saveNotificationsToPrefs(context, notificationsList)
    }

    var hasMicPermission by remember {
        mutableStateOf<Boolean>(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var voiceStage by remember { mutableStateOf<VoiceStage>(VoiceStage.STANDBY_ICON_ONLY) }
    var heardTranscript by remember { mutableStateOf<String>("") }
    var pendingDraft by remember { mutableStateOf<VoiceDraft?>(null) }
    var awaitingFollowUpQuestion by remember { mutableStateOf<Boolean>(false) }
    var voiceStatusMessage by remember { mutableStateOf<String>("") }
    val voiceChatMessages = remember { mutableStateListOf<VoiceChatMessage>() }
    var isAssistantSpeaking by remember { mutableStateOf<Boolean>(false) }
    // শুধুমাত্র মাইক্রোফোন আইকনে চাপ দিলে true হবে; হিসাব সেভ/বন্ধ হলে false হয়ে মাইক্রোফোন সম্পূর্ণ বন্ধ হবে
    var isMicSessionRequested by remember { mutableStateOf<Boolean>(false) }

    var ttsReady by remember { mutableStateOf<Boolean>(false) }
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

    val speechMainHandler = remember { Handler(Looper.getMainLooper()) }
    var speechListenerInstalled by remember { mutableStateOf<Boolean>(false) }

    fun speakBangla(text: String) {
        if (ttsReady && voiceCommandEnabled) {
            isAssistantSpeaking = true
            if (!speechListenerInstalled) {
                try {
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}
                        override fun onDone(utteranceId: String?) {
                            speechMainHandler.post { isAssistantSpeaking = false }
                        }
                        override fun onError(utteranceId: String?) {
                            speechMainHandler.post { isAssistantSpeaking = false }
                        }
                    })
                    speechListenerInstalled = true
                } catch (_: Exception) {
                }
            }
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "hisab_tts_${System.currentTimeMillis()}")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun recalculateGroupSummary(categoryLabel: String, keyName: String, entries: List<EntryDetailItem>): GroupedEntry? {
        if (entries.isEmpty()) return null
        val latest = entries.first()
        return when (categoryLabel) {
            "আয়" -> {
                val sum = entries.sumOf { it.amount }
                GroupedEntry(keyName, categoryLabel, latest.date, "মোট আয়: ${formatTk(sum)}", sum, true, entries)
            }
            "ব্যয়" -> {
                val sum = entries.sumOf { it.amount }
                GroupedEntry(keyName, categoryLabel, latest.date, "মোট ব্যয়: ${formatTk(sum)}", sum, false, entries)
            }
            "দোকানের বাকি" -> {
                val bal = latest.resultingPartyTotal
                val status = if (bal > 0.0) "মোট বাকি: ${formatTk(bal)}" else "হিসাব শোধ (ব্যালেন্স ০)"
                GroupedEntry(keyName, categoryLabel, latest.date, status, bal, false, entries)
            }
            "ঋণ" -> {
                val bal = latest.resultingPartyTotal
                val status = if (bal > 0.0) "মোট ঋণ: ${formatTk(bal)}" else "ঋণ শোধ (ব্যালেন্স ০)"
                GroupedEntry(keyName, categoryLabel, latest.date, status, bal, false, entries)
            }
            else -> {
                val bal = latest.resultingPartyTotal
                val status = if (bal > 0.0) "মোট পাওনা: ${formatTk(bal)}" else "পাওনা শোধ (ব্যালেন্স ০)"
                GroupedEntry(keyName, categoryLabel, latest.date, status, bal, true, entries)
            }
        }
    }

    fun recomputeAllTotals() {
        totalIncome = incomeGroups.sumOf { grp -> grp.entries.sumOf { it.amount } }
        totalExpense = expenseGroups.sumOf { grp -> grp.entries.sumOf { it.amount } }
        totalShopDue = shopDueGroups.sumOf { grp -> grp.entries.firstOrNull()?.resultingPartyTotal ?: 0.0 }
        totalLoanDue = loanGroups.sumOf { grp -> grp.entries.firstOrNull()?.resultingPartyTotal ?: 0.0 }
        totalReceivable = receivableGroups.sumOf { grp -> grp.entries.firstOrNull()?.resultingPartyTotal ?: 0.0 }
    }

    fun appendRecentActivity(
        entryUid: String,
        title: String,
        subtitle: String,
        date: String,
        amountText: String,
        isPositive: Boolean,
        linkedGroupKey: String? = null,
        linkedCategoryLabel: String? = null
    ) {
        if (recentActivities.any { it.entryUid == entryUid }) return
        recentActivities.add(
            0,
            RecentActivityItem(
                id = nextActivityId++,
                entryUid = entryUid,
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

    fun syncCurrentBackupToDrive(gmail: String, forcedLoginCount: Int? = null, logNotif: Boolean = false) {
        val cleanMail = gmail.trim().lowercase(Locale.getDefault())
        if (cleanMail.isBlank()) return
        val existing: DriveAccountBackupRecord? = findDriveBackup(driveBackupsList, cleanMail)
        val resolvedLoginCount: Int = forcedLoginCount ?: (existing?.loginCount ?: 1)
        val stamp = currentDateTimeFormatted()
        val updatedRecord = DriveAccountBackupRecord(
            gmail = cleanMail,
            loginCount = resolvedLoginCount,
            lastBackupDateTime = stamp,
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
        upsertDriveBackup(driveBackupsList, updatedRecord, context)
        if (logNotif) {
            pushNotification(
                title = "ড্রাইভ ব্যাকআপ সম্পন্ন",
                detail = "$cleanMail অ্যাকাউন্টে হিসাব ব্যাকআপ সেভ হয়েছে।"
            )
        }
    }

    fun updateTotalsAndGroups(
        category: VoiceCategory,
        transType: TransactionType,
        partyName: String,
        amount: Double,
        date: String = currentDateFormatted(),
        note: String = "",
        explicitUid: String? = null
    ) {
        val cleanName = partyName.trim().ifBlank { "অজ্ঞাত পক্ষ" }
        val typeLabelForUid = when (category) {
            VoiceCategory.INCOME -> "আয়"
            VoiceCategory.EXPENSE -> "ব্যয়"
            VoiceCategory.SHOP_DUE -> if (transType == TransactionType.EXPENSE_PURCHASE) "নতুন বাকি" else "জমা"
            VoiceCategory.LOAN -> if (transType == TransactionType.LOAN_TOOK) "ঋণ নিলেন" else "ঋণ পরিশোধ"
            VoiceCategory.RECEIVABLE -> if (transType == TransactionType.LOAN_GAVE) "পাওনা যোগ" else "পাওনা আদায়"
            VoiceCategory.UNKNOWN -> ""
        }
        val uid = explicitUid ?: buildEntryUid(category.banglaLabel, cleanName, date, typeLabelForUid, amount, note)

        when (category) {
            VoiceCategory.INCOME -> {
                val idx = incomeGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                if (idx >= 0 && incomeGroups[idx].entries.any { it.entryUid == uid }) return
                val newTotal = if (idx >= 0) incomeGroups[idx].latestNumericValue + amount else amount
                val detail = EntryDetailItem(nextEntryId++, uid, date, "আয়", amount, newTotal, note)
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
                appendRecentActivity(uid, cleanName, note.ifBlank { "আয় যুক্ত হয়েছে" }, date, "+${formatTk(amount)}", true, cleanName, "আয়")
            }
            VoiceCategory.EXPENSE -> {
                val idx = expenseGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                if (idx >= 0 && expenseGroups[idx].entries.any { it.entryUid == uid }) return
                val newTotal = if (idx >= 0) expenseGroups[idx].latestNumericValue + amount else amount
                val detail = EntryDetailItem(nextEntryId++, uid, date, "ব্যয়", amount, newTotal, note)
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
                appendRecentActivity(uid, cleanName, note.ifBlank { "ব্যয় যুক্ত হয়েছে" }, date, "-${formatTk(amount)}", false, cleanName, "ব্যয়")
            }
            VoiceCategory.SHOP_DUE -> {
                val idx = shopDueGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                if (idx >= 0 && shopDueGroups[idx].entries.any { it.entryUid == uid }) return
                val currentDue = if (idx >= 0) shopDueGroups[idx].latestNumericValue else 0.0
                val newDue = if (transType == TransactionType.EXPENSE_PURCHASE) {
                    currentDue + amount
                } else {
                    (currentDue - amount).coerceAtLeast(0.0)
                }
                val typeLabel = if (transType == TransactionType.EXPENSE_PURCHASE) "নতুন বাকি" else "জমা"
                val detail = EntryDetailItem(nextEntryId++, uid, date, typeLabel, amount, newDue, note)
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
                appendRecentActivity(uid, cleanName, "$typeLabel • মোট বাকি ${formatTk(newDue)}", date, formatTk(amount), transType == TransactionType.EXPENSE_DEPOSIT, cleanName, "দোকানের বাকি")
            }
            VoiceCategory.LOAN -> {
                val idx = loanGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                if (idx >= 0 && loanGroups[idx].entries.any { it.entryUid == uid }) return
                val currentLoan = if (idx >= 0) loanGroups[idx].latestNumericValue else 0.0
                val newLoan = if (transType == TransactionType.LOAN_TOOK) {
                    currentLoan + amount
                } else {
                    (currentLoan - amount).coerceAtLeast(0.0)
                }
                val typeLabel = if (transType == TransactionType.LOAN_TOOK) "ঋণ নিলেন" else "ঋণ পরিশোধ"
                val detail = EntryDetailItem(nextEntryId++, uid, date, typeLabel, amount, newLoan, note)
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
                appendRecentActivity(uid, cleanName, "$typeLabel • মোট ঋণ ${formatTk(newLoan)}", date, formatTk(amount), transType == TransactionType.LOAN_REPAID_BY_ME, cleanName, "ঋণ")
            }
            VoiceCategory.RECEIVABLE -> {
                val idx = receivableGroups.indexOfFirst { it.keyName.equals(cleanName, ignoreCase = true) }
                if (idx >= 0 && receivableGroups[idx].entries.any { it.entryUid == uid }) return
                val currentRec = if (idx >= 0) receivableGroups[idx].latestNumericValue else 0.0
                val newRec = if (transType == TransactionType.LOAN_REPAID_TO_ME) {
                    (currentRec - amount).coerceAtLeast(0.0)
                } else {
                    currentRec + amount
                }
                val typeLabel = if (transType == TransactionType.LOAN_GAVE) "পাওনা যোগ" else "পাওনা আদায়"
                val detail = EntryDetailItem(nextEntryId++, uid, date, typeLabel, amount, newRec, note)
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
                appendRecentActivity(uid, cleanName, "$typeLabel • মোট পাওনা ${formatTk(newRec)}", date, formatTk(amount), true, cleanName, "আমি পাবো")
            }
            VoiceCategory.UNKNOWN -> Unit
        }

        recomputeAllTotals()
        if (isLoggedIn) {
            signedInGmail?.let { syncCurrentBackupToDrive(it) }
        }
    }

    fun editSingleEntry(
        categoryLabel: String,
        groupKeyName: String,
        entryUid: String,
        newAmount: Double,
        newNote: String
    ) {
        val targetList = when (categoryLabel) {
            "আয়" -> incomeGroups
            "ব্যয়" -> expenseGroups
            "দোকানের বাকি" -> shopDueGroups
            "ঋণ" -> loanGroups
            else -> receivableGroups
        }
        val gIdx = targetList.indexOfFirst { it.keyName == groupKeyName }
        if (gIdx < 0) return
        val grp = targetList[gIdx]
        val updatedEntries = grp.entries.map { item ->
            if (item.entryUid == entryUid) {
                val delta = newAmount - item.amount
                item.copy(
                    amount = newAmount,
                    note = newNote,
                    resultingPartyTotal = (item.resultingPartyTotal + delta).coerceAtLeast(0.0)
                )
            } else {
                item
            }
        }
        val rebuilt = recalculateGroupSummary(categoryLabel, groupKeyName, updatedEntries) ?: return
        targetList[gIdx] = rebuilt
        recentActivities.removeAll { it.entryUid == entryUid }
        recomputeAllTotals()
        pushNotification("হিসাব এডিট করা হয়েছে", "$groupKeyName ($categoryLabel) এন্ট্রি ${formatTk(newAmount)} এ আপডেট হয়েছে।")
        if (isLoggedIn) signedInGmail?.let { syncCurrentBackupToDrive(it) }
    }

    fun deleteSingleEntry(
        categoryLabel: String,
        groupKeyName: String,
        entryUid: String
    ) {
        val targetList = when (categoryLabel) {
            "আয়" -> incomeGroups
            "ব্যয়" -> expenseGroups
            "দোকানের বাকি" -> shopDueGroups
            "ঋণ" -> loanGroups
            else -> receivableGroups
        }
        val gIdx = targetList.indexOfFirst { it.keyName == groupKeyName }
        if (gIdx < 0) return
        val grp = targetList[gIdx]
        val remaining = grp.entries.filterNot { it.entryUid == entryUid }
        if (remaining.isEmpty()) {
            targetList.removeAt(gIdx)
        } else {
            val rebuilt = recalculateGroupSummary(categoryLabel, groupKeyName, remaining)
            if (rebuilt != null) targetList[gIdx] = rebuilt
        }
        recentActivities.removeAll { it.entryUid == entryUid }
        recomputeAllTotals()
        pushNotification("হিসাব ডিলেট করা হয়েছে", "$groupKeyName ($categoryLabel) থেকে একটি এন্ট্রি মুছে ফেলা হয়েছে।")
        if (isLoggedIn) signedInGmail?.let { syncCurrentBackupToDrive(it) }
    }

    fun renameSettingName(category: VoiceCategory, oldName: String, newName: String) {
        val cleanNew = newName.trim()
        if (cleanNew.isBlank()) return
        val list = when (category) {
            VoiceCategory.INCOME -> incomeSources
            VoiceCategory.EXPENSE -> expenseSources
            VoiceCategory.SHOP_DUE -> shopNames
            VoiceCategory.LOAN -> loanLenders
            VoiceCategory.RECEIVABLE -> receivablePersons
            VoiceCategory.UNKNOWN -> return
        }
        val idx = list.indexOfFirst { it.equals(oldName, ignoreCase = true) }
        if (idx >= 0) {
            list[idx] = cleanNew
            persistAllSettings()
            pushNotification("নাম এডিট করা হয়েছে", "${category.banglaLabel} খাতে '$oldName' পরিবর্তন করে '$cleanNew' করা হয়েছে।")
            if (isLoggedIn) signedInGmail?.let { syncCurrentBackupToDrive(it) }
        }
    }

    fun removeSettingName(category: VoiceCategory, nameToRemove: String) {
        val list = when (category) {
            VoiceCategory.INCOME -> incomeSources
            VoiceCategory.EXPENSE -> expenseSources
            VoiceCategory.SHOP_DUE -> shopNames
            VoiceCategory.LOAN -> loanLenders
            VoiceCategory.RECEIVABLE -> receivablePersons
            VoiceCategory.UNKNOWN -> return
        }
        if (list.removeAll { it.equals(nameToRemove, ignoreCase = true) }) {
            persistAllSettings()
            pushNotification("নাম ডিলেট করা হয়েছে", "${category.banglaLabel} খাত থেকে '$nameToRemove' বাদ দেওয়া হয়েছে।")
            if (isLoggedIn) signedInGmail?.let { syncCurrentBackupToDrive(it) }
        }
    }

    fun ensurePartyOrSourceExists(category: VoiceCategory, name: String, notifyOnAdd: Boolean = true) {
        val clean = name.trim()
        if (clean.isBlank()) return
        val targetList = when (category) {
            VoiceCategory.INCOME -> incomeSources
            VoiceCategory.EXPENSE -> expenseSources
            VoiceCategory.SHOP_DUE -> shopNames
            VoiceCategory.LOAN -> loanLenders
            VoiceCategory.RECEIVABLE -> receivablePersons
            VoiceCategory.UNKNOWN -> return
        }
        if (targetList.none { it.equals(clean, ignoreCase = true) }) {
            targetList.add(clean)
            persistAllSettings()
            if (notifyOnAdd) {
                pushNotification(
                    title = "নতুন নাম যুক্ত হয়েছে",
                    detail = "${category.banglaLabel} খাতে '$clean' নতুন নাম যোগ করা হয়েছে।"
                )
            }
            if (isLoggedIn) {
                signedInGmail?.let { syncCurrentBackupToDrive(it) }
            }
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

    fun commitDraftToLedger(draft: VoiceDraft) {
        val amt = draft.amount ?: return
        val name = draft.partyOrSourceName ?: return
        updateTotalsAndGroups(
            category = draft.category,
            transType = draft.transactionType,
            partyName = name,
            amount = amt,
            date = currentDateFormatted(),
            note = "ভয়েস এন্ট্রি"
        )
    }

    fun importBackupWithoutDuplicates(backup: DriveAccountBackupRecord, notifyOnImport: Boolean = true) {
        backup.incomeSources.forEach { ensurePartyOrSourceExists(VoiceCategory.INCOME, it, notifyOnAdd = false) }
        backup.expenseSources.forEach { ensurePartyOrSourceExists(VoiceCategory.EXPENSE, it, notifyOnAdd = false) }
        backup.shopNames.forEach { ensurePartyOrSourceExists(VoiceCategory.SHOP_DUE, it, notifyOnAdd = false) }
        backup.loanLenders.forEach { ensurePartyOrSourceExists(VoiceCategory.LOAN, it, notifyOnAdd = false) }
        backup.receivablePersons.forEach { ensurePartyOrSourceExists(VoiceCategory.RECEIVABLE, it, notifyOnAdd = false) }

        backup.incomeGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                updateTotalsAndGroups(
                    category = VoiceCategory.INCOME,
                    transType = TransactionType.EXPENSE_PURCHASE,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" },
                    explicitUid = entry.entryUid
                )
            }
        }
        backup.expenseGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                updateTotalsAndGroups(
                    category = VoiceCategory.EXPENSE,
                    transType = TransactionType.EXPENSE_PURCHASE,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" },
                    explicitUid = entry.entryUid
                )
            }
        }
        backup.shopDueGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                val isDeposit = entry.typeLabel.contains("জমা")
                updateTotalsAndGroups(
                    category = VoiceCategory.SHOP_DUE,
                    transType = if (isDeposit) TransactionType.EXPENSE_DEPOSIT else TransactionType.EXPENSE_PURCHASE,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" },
                    explicitUid = entry.entryUid
                )
            }
        }
        backup.loanGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                val isRepaid = entry.typeLabel.contains("পরিশোধ")
                updateTotalsAndGroups(
                    category = VoiceCategory.LOAN,
                    transType = if (isRepaid) TransactionType.LOAN_REPAID_BY_ME else TransactionType.LOAN_TOOK,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" },
                    explicitUid = entry.entryUid
                )
            }
        }
        backup.receivableGroups.forEach { grp ->
            grp.entries.asReversed().forEach { entry ->
                val isRepaid = entry.typeLabel.contains("আদায়") || entry.typeLabel.contains("পরিশোধ")
                updateTotalsAndGroups(
                    category = VoiceCategory.RECEIVABLE,
                    transType = if (isRepaid) TransactionType.LOAN_REPAID_TO_ME else TransactionType.LOAN_GAVE,
                    partyName = grp.keyName,
                    amount = entry.amount,
                    date = entry.date,
                    note = entry.note.ifBlank { "ড্রাইভ থেকে ইমপোর্ট" },
                    explicitUid = entry.entryUid
                )
            }
        }
        syncCurrentBackupToDrive(backup.gmail)
        if (notifyOnImport) {
            pushNotification(
                title = "হিসাব ইমপোর্ট সম্পন্ন",
                detail = "${backup.gmail} এর ব্যাকআপ ডুপ্লিকেট ছাড়া ইমপোর্ট করা হয়েছে।"
            )
        }
    }

    LaunchedEffect(Unit) {
        if (initialSession.first && !initialSession.second.isNullOrBlank()) {
            val savedBackup = findDriveBackup(driveBackupsList, initialSession.second!!)
            if (savedBackup != null) {
                importBackupWithoutDuplicates(savedBackup, notifyOnImport = false)
            }
        }
    }

    fun startEmailVerificationFlow(targetMailRaw: String) {
        val cleanMail = targetMailRaw.trim().lowercase(Locale.getDefault())
        if (cleanMail.isBlank() || !cleanMail.contains("@") || !cleanMail.contains(".")) {
            verifyErrorMsg = "সঠিক ইমেইল ঠিকানা লিখুন।"
            return
        }
        verifyErrorMsg = null
        codeCheckError = null
        userEnteredVerifyCode = ""
        val code = generateSixDigitVerificationCode()
        generatedVerifyCode = code
        verifyCodeSentTime = currentDateTimeFormatted()
        sendVerificationCodeViaEmailApp(context, cleanMail, code) { statusText ->
            scope.launch { snackbarHostState.showSnackbar(statusText) }
        }
    }

    fun confirmEmailVerificationCode() {
        val expected = generatedVerifyCode ?: return
        val entered = normalizeBanglaDigits(userEnteredVerifyCode).trim()
        if (entered != expected) {
            codeCheckError = "ভেরিফিকেশন কোড সঠিক নয়। সঠিক ৬ সংখ্যার কোড দিন।"
            return
        }
        val verifiedMail = verifyTargetEmailInput.trim().lowercase(Locale.getDefault())
        isEmailVerified = true
        emailAddress = verifiedMail
        if (isLoggedIn) {
            signedInGmail = verifiedMail
            saveSessionToPrefs(context, active = true, gmail = verifiedMail)
        }
        val uIdx = registeredUsers.indexOfFirst {
            it.email.equals(verifiedMail, ignoreCase = true) || it.username.equals(username, ignoreCase = true)
        }
        if (uIdx >= 0) {
            registeredUsers[uIdx] = registeredUsers[uIdx].copy(email = verifiedMail, isEmailVerified = true)
            saveUsersToPrefs(context, registeredUsers)
        }
        persistAllSettings()
        if (isLoggedIn) {
            syncCurrentBackupToDrive(verifiedMail, logNotif = true)
        }
        generatedVerifyCode = null
        userEnteredVerifyCode = ""
        codeCheckError = null
        showEmailVerifyDialog = false
        scope.launch { snackbarHostState.showSnackbar("ইমেইল সফলভাবে ভেরিফাই হয়েছে!") }
    }

    fun completeAuthenticationAndGoSettings(
        accName: String,
        accUsername: String,
        accEmail: String,
        accVerified: Boolean,
        bannerMsg: String
    ) {
        val cleanMail = accEmail.trim().lowercase(Locale.getDefault())
        fullName = accName.trim().ifBlank { "ব্যবহারকারী" }
        username = accUsername.trim().ifBlank { "hisab_user" }
        emailAddress = cleanMail
        isEmailVerified = accVerified
        signedInGmail = cleanMail
        isLoggedIn = true

        saveSessionToPrefs(context, active = true, gmail = cleanMail)
        persistAllSettings()

        val existingBackup: DriveAccountBackupRecord? = findDriveBackup(driveBackupsList, cleanMail)
        if (existingBackup == null) {
            syncCurrentBackupToDrive(gmail = cleanMail, forcedLoginCount = 1)
        } else {
            val updated = existingBackup.copy(loginCount = existingBackup.loginCount + 1)
            upsertDriveBackup(driveBackupsList, updated, context)
            pendingImportBackup = updated
            showImportConfirmDialog = true
        }

        currentRoute = AppRoute.SETTINGS
        pushNotification("অ্যাকাউন্ট সক্রিয়", bannerMsg)
        scope.launch { snackbarHostState.showSnackbar(bannerMsg) }
    }

    fun performLogoutToAuthScreen() {
        isLoggedIn = false
        signedInGmail = null
        saveSessionToPrefs(context, active = false, gmail = null)
        currentRoute = AppRoute.AUTH
        scope.launch { snackbarHostState.showSnackbar("লগআউট সম্পন্ন হয়েছে") }
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var recognizerListening by remember { mutableStateOf<Boolean>(false) }

    // মাইক্রোফোন রিকগনিশন ও পেন্ডিং রিস্টার্ট সম্পূর্ণ বন্ধ করার ফাংশন
    fun releaseMicrophoneCompletely() {
        isMicSessionRequested = false
        mainHandler.removeCallbacksAndMessages(null)
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
        recognizerListening = false
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            releaseMicrophoneCompletely()
            speechRecognizer?.destroy()
        }
    }

    // শুধুমাত্র তখনই মাইক্রোফোন চালু হবে যখন ব্যবহারকারী আইকনে চাপ দিয়েছে এবং সেশন সক্রিয় আছে
    fun startSingleOrActiveSessionListen() {
        val recognizer = speechRecognizer ?: return
        if (!voiceCommandEnabled || !hasMicPermission || !isMicSessionRequested || recognizerListening || currentRoute == AppRoute.AUTH) {
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                recognizerListening = true
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                recognizerListening = false
            }

            override fun onError(error: Int) {
                recognizerListening = false
                if (!isMicSessionRequested || !voiceCommandEnabled) {
                    releaseMicrophoneCompletely()
                    return
                }
                val delay = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> 250L
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> 800L
                    else -> 400L
                }
                mainHandler.postDelayed({
                    if (isMicSessionRequested && voiceCommandEnabled && hasMicPermission && !recognizerListening && !isAssistantSpeaking && currentRoute != AppRoute.AUTH) {
                        startSingleOrActiveSessionListen()
                    }
                }, delay)
            }

            fun scheduleFollowUpListen(delayMillis: Long = 350L) {
                if (!isMicSessionRequested || !voiceCommandEnabled) {
                    releaseMicrophoneCompletely()
                    return
                }
                mainHandler.postDelayed({
                    if (isMicSessionRequested && voiceCommandEnabled && hasMicPermission && !recognizerListening && !isAssistantSpeaking && currentRoute != AppRoute.AUTH) {
                        startSingleOrActiveSessionListen()
                    }
                }, delayMillis)
            }

            fun addAssistantMessage(text: String) {
                val stamp = currentDateTimeFormatted()
                voiceChatMessages.add(
                    VoiceChatMessage(
                        id = "bot_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
                        text = text,
                        fromUser = false,
                        time = stamp
                    )
                )
            }

            fun addUserMessage(text: String) {
                val stamp = currentDateTimeFormatted()
                voiceChatMessages.add(
                    VoiceChatMessage(
                        id = "usr_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
                        text = text,
                        fromUser = true,
                        time = stamp
                    )
                )
            }

            fun stopHisabAndReleaseMic() {
                pendingDraft = null
                awaitingFollowUpQuestion = false
                voiceStage = VoiceStage.STANDBY_ICON_ONLY
                releaseMicrophoneCompletely()
                val closeMsg = "হিসাব বন্ধ।"
                voiceStatusMessage = closeMsg
                addAssistantMessage(closeMsg)
                speakBangla(closeMsg)
            }

            fun finalizeEntryAndReleaseMic(draft: VoiceDraft, isNewParty: Boolean) {
                if (isNewParty) {
                    draft.partyOrSourceName?.let { ensurePartyOrSourceExists(draft.category, it) }
                }
                commitDraftToLedger(draft)
                val finalMsg = draft.finalSuccessMessage
                pendingDraft = null
                awaitingFollowUpQuestion = false
                voiceStage = VoiceStage.STANDBY_ICON_ONLY
                // হিসাব যোগ করার সাথে সাথেই মাইক্রোফোন এক্সেস বন্ধ
                releaseMicrophoneCompletely()
                voiceStatusMessage = finalMsg
                addAssistantMessage(finalMsg)
                speakBangla(finalMsg)
                scope.launch { snackbarHostState.showSnackbar(finalMsg) }
            }

            override fun onResults(results: Bundle?) {
                recognizerListening = false
                if (!isMicSessionRequested || !voiceCommandEnabled) {
                    releaseMicrophoneCompletely()
                    return
                }
                val best = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (best.isNullOrBlank()) {
                    scheduleFollowUpListen(250L)
                    return
                }

                val norm = normalizeCommandText(best)

                if (matchesStopCommand(norm, stopCommandSetting)) {
                    stopHisabAndReleaseMic()
                    return
                }

                heardTranscript = best
                addUserMessage(best)

                if (voiceStage == VoiceStage.CONFIRM_ENTRY || voiceStage == VoiceStage.CONFIRM_ADD_PARTY) {
                    val draft = pendingDraft
                    if (draft != null && isAffirmativeReply(norm)) {
                        finalizeEntryAndReleaseMic(draft, draft.isMissingParty)
                        return
                    }
                    if (draft != null && isNegativeReply(norm)) {
                        pendingDraft = null
                        awaitingFollowUpQuestion = false
                        voiceStage = VoiceStage.LISTENING_COMMAND
                        val cancelMsg = "বাতিল। হিসাব বলুন।"
                        voiceStatusMessage = cancelMsg
                        addAssistantMessage(cancelMsg)
                        speakBangla(cancelMsg)
                        scheduleFollowUpListen(400L)
                        return
                    }
                    if (draft != null) {
                        val askAgain = "সেভ করব?"
                        voiceStatusMessage = askAgain
                        addAssistantMessage(askAgain)
                        speakBangla(askAgain)
                        scheduleFollowUpListen(400L)
                        return
                    }
                }

                val baseDraft = pendingDraft
                val (updatedDraft, followUpQuestion) = buildOrUpdateVoiceDraft(
                    rawSpokenText = best,
                    existingPartialDraft = if (awaitingFollowUpQuestion) baseDraft else null,
                    incomeSources = incomeSources,
                    expenseSources = expenseSources,
                    shopNames = shopNames,
                    loanLenders = loanLenders,
                    receivablePersons = receivablePersons,
                    currentBalanceProvider = { cat, nm -> getCurrentBalance(cat, nm) }
                )

                if (followUpQuestion != null) {
                    pendingDraft = updatedDraft
                    awaitingFollowUpQuestion = true
                    voiceStage = VoiceStage.LISTENING_COMMAND
                    voiceStatusMessage = followUpQuestion
                    addAssistantMessage(followUpQuestion)
                    speakBangla(followUpQuestion)
                    scheduleFollowUpListen(450L)
                } else {
                    pendingDraft = updatedDraft
                    awaitingFollowUpQuestion = true
                    voiceStage = if (updatedDraft.isMissingParty) {
                        VoiceStage.CONFIRM_ADD_PARTY
                    } else {
                        VoiceStage.CONFIRM_ENTRY
                    }
                    val promptText = if (updatedDraft.isMissingParty) {
                        "'${updatedDraft.partyOrSourceName}' নতুন নাম। যুক্ত করে " + updatedDraft.summaryForUser
                    } else {
                        updatedDraft.summaryForUser
                    }
                    voiceStatusMessage = promptText
                    addAssistantMessage(promptText)
                    speakBangla(promptText)
                    scheduleFollowUpListen(450L)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        try {
            recognizer.startListening(intent)
        } catch (_: Exception) {
            recognizerListening = false
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted && isMicSessionRequested && voiceCommandEnabled && currentRoute != AppRoute.AUTH) {
            startSingleOrActiveSessionListen()
        } else if (!granted) {
            releaseMicrophoneCompletely()
            voiceStage = VoiceStage.STANDBY_ICON_ONLY
            scope.launch { snackbarHostState.showSnackbar("ভয়েস কমান্ডের জন্য মাইক্রোফোন অনুমতি দিন।") }
        }
    }

    // ভয়েস সেটিংস বন্ধ করলে বা AUTH স্ক্রিনে গেলে মাইক্রোফোন সাথে সাথে বন্ধ হবে
    LaunchedEffect(voiceCommandEnabled, currentRoute) {
        if (!voiceCommandEnabled || currentRoute == AppRoute.AUTH) {
            releaseMicrophoneCompletely()
            pendingDraft = null
            awaitingFollowUpQuestion = false
            voiceStage = VoiceStage.STANDBY_ICON_ONLY
        }
    }

    // অ্যাসিস্ট্যান্ট কথা বললে সাময়িক বিরতি, শেষ হলে শুধু যদি ব্যবহারকারী সেশন সক্রিয় রেখে থাকে তবেই শুনবে
    LaunchedEffect(isAssistantSpeaking) {
        if (isAssistantSpeaking) {
            mainHandler.removeCallbacksAndMessages(null)
            try {
                speechRecognizer?.cancel()
                speechRecognizer?.stopListening()
            } catch (_: Exception) {
            }
            recognizerListening = false
        } else if (isMicSessionRequested && voiceCommandEnabled && hasMicPermission && !recognizerListening && currentRoute != AppRoute.AUTH) {
            mainHandler.postDelayed({
                if (isMicSessionRequested && voiceCommandEnabled && hasMicPermission && !recognizerListening && !isAssistantSpeaking && currentRoute != AppRoute.AUTH) {
                    startSingleOrActiveSessionListen()
                }
            }, 250L)
        }
    }

    // শুধু মাইক্রোফোন আইকনে চাপ দিলে ভয়েস চালু হবে
    fun activateHisabByIconTap() {
        if (!voiceCommandEnabled) {
            scope.launch { snackbarHostState.showSnackbar("সেটিংস থেকে ভয়েস কমান্ড চালু করুন।") }
            return
        }
        isMicSessionRequested = true
        if (!hasMicPermission) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        pendingDraft = null
        awaitingFollowUpQuestion = false
        heardTranscript = ""
        voiceChatMessages.clear()
        voiceStage = VoiceStage.LISTENING_COMMAND
        val msg = "হিসাব বলুন।"
        voiceStatusMessage = msg
        voiceChatMessages.add(
            VoiceChatMessage(
                id = "bot_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
                text = msg,
                fromUser = false,
                time = currentDateTimeFormatted()
            )
        )
        speakBangla(msg)
        if (!recognizerListening) {
            startSingleOrActiveSessionListen()
        }
    }

    // বন্ধ বা বাতিল করলে মাইক্রোফোন এক্সেস সাথে সাথে বন্ধ হবে
    fun deactivateHisabAndReleaseMic() {
        pendingDraft = null
        awaitingFollowUpQuestion = false
        heardTranscript = ""
        voiceStage = VoiceStage.STANDBY_ICON_ONLY
        releaseMicrophoneCompletely()
        val msg = "হিসাব বন্ধ।"
        voiceStatusMessage = msg
        voiceChatMessages.add(
            VoiceChatMessage(
                id = "bot_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
                text = msg,
                fromUser = false,
                time = currentDateTimeFormatted()
            )
        )
        speakBangla(msg)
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

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("নোটিফিকেশন সমূহ", fontWeight = FontWeight.Bold)
                    if (notificationsList.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                notificationsList.clear()
                                unreadNotifCount = 0
                                saveNotificationsToPrefs(context, emptyList())
                            }
                        ) {
                            Text("সব মুছুন", fontSize = 12.sp, color = ExpenseRedDark)
                        }
                    }
                }
            },
            text = {
                if (notificationsList.isEmpty()) {
                    Text("কোনো নোটিফিকেশন নেই।", fontSize = 13.sp)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(280.dp)
                    ) {
                        items(notificationsList, key = { it.id }) { notif ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(notif.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
                                    Text(notif.detail, fontSize = 12.sp)
                                    Text(notif.dateTime, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showNotificationsDialog = false }) {
                    Text("ঠিক আছে")
                }
            }
        )
    }

    if (showEmailVerifyDialog) {
        AlertDialog(
            onDismissRequest = { showEmailVerifyDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = NavyHeaderColor)
                    Text("ইমেইল ভেরিফিকেশন কোড", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "আপনার জিমেইলে ৬ সংখ্যার ভেরিফিকেশন কোড পাঠিয়ে যাচাই সম্পন্ন করুন।",
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = verifyTargetEmailInput,
                        onValueChange = {
                            verifyTargetEmailInput = it
                            verifyErrorMsg = null
                        },
                        label = { Text("জিমেইল ঠিকানা") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (verifyErrorMsg != null) {
                        Text(text = verifyErrorMsg!!, color = ExpenseRedDark, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { startEmailVerificationFlow(verifyTargetEmailInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (generatedVerifyCode != null) "কোড পুনরায় পাঠান" else "ইমেইলে কোড পাঠান", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    val activeCode = generatedVerifyCode
                    if (activeCode != null) {
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EEF8)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "কোড পাঠানো হয়েছে ($verifyCodeSentTime)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyHeaderColor
                                )
                                Text(
                                    text = "ভেরিফিকেশন কোড: $activeCode",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BalanceGreenDark
                                )
                            }
                        }

                        OutlinedTextField(
                            value = userEnteredVerifyCode,
                            onValueChange = {
                                userEnteredVerifyCode = it
                                codeCheckError = null
                            },
                            label = { Text("৬ ডিজিটের কোড লিখুন") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (codeCheckError != null) {
                            Text(text = codeCheckError!!, color = ExpenseRedDark, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                if (generatedVerifyCode != null) {
                    Button(
                        onClick = { confirmEmailVerificationCode() },
                        colors = ButtonDefaults.buttonColors(containerColor = BalanceGreenDark, contentColor = Color.White)
                    ) {
                        Text("কোড যাচাই করুন")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmailVerifyDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    val activeImportRecord: DriveAccountBackupRecord? = pendingImportBackup
    if (showImportConfirmDialog && activeImportRecord != null) {
        AlertDialog(
            onDismissRequest = {
                showImportConfirmDialog = false
                pendingImportBackup = null
            },
            title = { Text("পুরোনো হিসাব ইমপোর্ট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "${activeImportRecord.gmail} অ্যাকাউন্টের ড্রাইভ ব্যাকআপ (${activeImportRecord.lastBackupDateTime}) পাওয়া গেছে। ইমপোর্ট করলে ডুপ্লিকেট ছাড়া হিসাব যুক্ত হবে এবং নতুন হিসাব এর সাথে যুক্ত হতে থাকবে।",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        importBackupWithoutDuplicates(activeImportRecord, notifyOnImport = true)
                        showImportConfirmDialog = false
                        pendingImportBackup = null
                        scope.launch {
                            snackbarHostState.showSnackbar("ডুপ্লিকেট ছাড়া পুরোনো হিসাব ইমপোর্ট সম্পন্ন হয়েছে।")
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
                        syncCurrentBackupToDrive(activeImportRecord.gmail)
                        scope.launch {
                            snackbarHostState.showSnackbar("ড্রাইভ ব্যাকআপ সক্রিয় রাখা হয়েছে।")
                        }
                    }
                ) {
                    Text("পরে করবো")
                }
            }
        )
    }

    val isAuthScreen = currentRoute == AppRoute.AUTH
    val isHisabActive = voiceCommandEnabled && isMicSessionRequested && voiceStage != VoiceStage.STANDBY_ICON_ONLY

    Scaffold(
        containerColor = when {
            isAuthScreen -> Color(0xFFF3F6FB)
            currentRoute == AppRoute.HOME -> DarkCanvasBg
            else -> MaterialTheme.colorScheme.background
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!isAuthScreen) {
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeaderProfileAvatar(
                                bitmap = profileBitmap,
                                size = 42.dp,
                                onClick = { currentRoute = AppRoute.SETTINGS }
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                Text(
                                    text = fullName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WhiteOnNavy,
                                    lineHeight = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = signedInGmail ?: emailAddress.ifBlank { "ইমেইল যুক্ত নয়" },
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        color = WhiteOnNavy.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    EmailVerificationBadge(
                                        isVerified = isEmailVerified,
                                        onClick = {
                                            if (!isEmailVerified) {
                                                verifyTargetEmailInput = signedInGmail ?: emailAddress
                                                verifyErrorMsg = null
                                                codeCheckError = null
                                                showEmailVerifyDialog = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (isLoggedIn) {
                            IconButton(
                                onClick = {
                                    val mail = signedInGmail ?: emailAddress
                                    if (mail.isNotBlank()) {
                                        syncCurrentBackupToDrive(mail, logNotif = true)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("ড্রাইভে ব্যাকআপ সংরক্ষিত হয়েছে (${currentDateTimeFormatted()})")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = "ড্রাইভ ব্যাকআপ"
                                )
                            }
                            IconButton(
                                onClick = {
                                    unreadNotifCount = 0
                                    showNotificationsDialog = true
                                }
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotifCount > 0) {
                                            Badge { Text(unreadNotifCount.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Filled.Notifications, contentDescription = "নোটিফিকেশন")
                                }
                            }
                            IconButton(
                                onClick = { performLogoutToAuthScreen() }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "লগআউট")
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!isAuthScreen && currentRoute != AppRoute.PARTY_DETAIL && voiceCommandEnabled) {
                RightSideVoiceIconOnlyButton(
                    isActive = isHisabActive,
                    hasAccess = hasMicPermission,
                    onClick = {
                        if (isHisabActive) {
                            deactivateHisabAndReleaseMic()
                        } else {
                            activateHisabByIconTap()
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isAuthScreen && currentRoute != AppRoute.PARTY_DETAIL) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (currentRoute == AppRoute.HOME) DarkCanvasBg else Color.Transparent)
                ) {
                    AnimatedVisibility(
                        visible = isHisabActive,
                        enter = fadeIn(animationSpec = tween(240)) + expandVertically(animationSpec = tween(260, easing = FastOutSlowInEasing)),
                        exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(220, easing = FastOutSlowInEasing))
                    ) {
                        ActiveVoicePanel(
                            messages = voiceChatMessages,
                            isAssistantSpeaking = isAssistantSpeaking,
                            draftSummaryRows = buildDraftSummaryRows(pendingDraft),
                            draftReady = run {
                                val draft = pendingDraft
                                draft != null && draft.amount != null && draft.amount > 0.0 &&
                                    !draft.partyOrSourceName.isNullOrBlank()
                            },
                            draftIsNewParty = pendingDraft?.isMissingParty == true,
                            onConfirm = {
                                val draft = pendingDraft
                                if (draft != null) {
                                    if (draft.isMissingParty) {
                                        draft.partyOrSourceName?.let { ensurePartyOrSourceExists(draft.category, it) }
                                    }
                                    commitDraftToLedger(draft)
                                    val finalMsg = draft.finalSuccessMessage
                                    pendingDraft = null
                                    awaitingFollowUpQuestion = false
                                    voiceStage = VoiceStage.STANDBY_ICON_ONLY
                                    // হিসাব যোগ করার সাথে সাথেই মাইক্রোফোন এক্সেস বন্ধ
                                    releaseMicrophoneCompletely()
                                    voiceStatusMessage = finalMsg
                                    voiceChatMessages.add(
                                        VoiceChatMessage(
                                            id = "bot_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
                                            text = finalMsg,
                                            fromUser = false,
                                            time = currentDateTimeFormatted()
                                        )
                                    )
                                    speakBangla(finalMsg)
                                    scope.launch { snackbarHostState.showSnackbar(finalMsg) }
                                }
                            },
                            onCancel = {
                                pendingDraft = null
                                awaitingFollowUpQuestion = false
                                voiceStage = VoiceStage.STANDBY_ICON_ONLY
                                releaseMicrophoneCompletely()
                                val msg = "বাতিল। মাইক্রোফোন বন্ধ করা হয়েছে।"
                                voiceStatusMessage = msg
                                voiceChatMessages.add(
                                    VoiceChatMessage(
                                        id = "bot_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
                                        text = msg,
                                        fromUser = false,
                                        time = currentDateTimeFormatted()
                                    )
                                )
                                speakBangla(msg)
                            },
                            onStop = { deactivateHisabAndReleaseMic() }
                        )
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
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRoute) {
                AppRoute.AUTH -> {
                    AuthLoginRegisterScreen(
                        registeredUsers = registeredUsers,
                        onRegisterSuccess = { rName, rUser, rEmail, rPass ->
                            val cleanMail = rEmail.trim().lowercase(Locale.getDefault())
                            val cleanUser = rUser.trim()
                            val newAcc = RegisteredUserAccount(
                                fullName = rName.trim(),
                                username = cleanUser,
                                email = cleanMail,
                                password = rPass,
                                isEmailVerified = false
                            )
                            val existingIdx = registeredUsers.indexOfFirst {
                                it.email.equals(cleanMail, ignoreCase = true) ||
                                    it.username.equals(cleanUser, ignoreCase = true)
                            }
                            if (existingIdx >= 0) {
                                registeredUsers[existingIdx] = newAcc
                            } else {
                                registeredUsers.add(newAcc)
                            }
                            saveUsersToPrefs(context, registeredUsers)
                            completeAuthenticationAndGoSettings(
                                accName = newAcc.fullName,
                                accUsername = newAcc.username,
                                accEmail = newAcc.email,
                                accVerified = false,
                                bannerMsg = "রেজিষ্ট্রেশন সফল হয়েছে! স্বাগতম ${newAcc.fullName}।"
                            )
                        },
                        onLoginSuccess = { matchedAcc ->
                            completeAuthenticationAndGoSettings(
                                accName = matchedAcc.fullName,
                                accUsername = matchedAcc.username,
                                accEmail = matchedAcc.email,
                                accVerified = matchedAcc.isEmailVerified,
                                bannerMsg = "লগিন সফল হয়েছে! স্বাগতম ${matchedAcc.fullName}।"
                            )
                        }
                    )
                }

                AppRoute.HOME -> {
                    HomeDashboardScreen(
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
                        onAddOption = { ensurePartyOrSourceExists(VoiceCategory.INCOME, it) },
                        onSubmitSimpleEntry = { src, amt, note ->
                            updateTotalsAndGroups(VoiceCategory.INCOME, TransactionType.EXPENSE_PURCHASE, src, amt, currentDateFormatted(), note)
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
                            updateTotalsAndGroups(VoiceCategory.EXPENSE, TransactionType.EXPENSE_PURCHASE, src, amt, currentDateFormatted(), note)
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
                        onSaveShopDue = { shop, dueAmt, isDeposit, note ->
                            val tType = if (isDeposit) TransactionType.EXPENSE_DEPOSIT else TransactionType.EXPENSE_PURCHASE
                            updateTotalsAndGroups(VoiceCategory.SHOP_DUE, tType, shop, dueAmt, currentDateFormatted(), note)
                            scope.launch { snackbarHostState.showSnackbar("দোকানের হিসাব যুক্ত হয়েছে") }
                        },
                        onSaveLoanOrReceivable = { kind, person, amt, isRepayment, note ->
                            val cat = if (kind == LedgerKind.LOAN) VoiceCategory.LOAN else VoiceCategory.RECEIVABLE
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
                    val currentSignedMail: String? = if (isLoggedIn) signedInGmail else null
                    val activeBackup: DriveAccountBackupRecord? = currentSignedMail?.let {
                        findDriveBackup(driveBackupsList, it)
                    }
                    SettingsManagementScreen(
                        fullName = fullName,
                        username = username,
                        phoneNumber = phoneNumber,
                        emailAddress = emailAddress,
                        birthDate = birthDate,
                        voiceCommandEnabled = voiceCommandEnabled,
                        wakeCommand = wakeCommandSetting,
                        stopCommand = stopCommandSetting,
                        isLoggedIn = isLoggedIn,
                        isEmailVerified = isEmailVerified,
                        signedInGmail = currentSignedMail,
                        backupRecord = activeBackup,
                        profileBitmap = profileBitmap,
                        onOpenVerifyEmail = {
                            verifyTargetEmailInput = signedInGmail ?: emailAddress
                            verifyErrorMsg = null
                            codeCheckError = null
                            showEmailVerifyDialog = true
                        },
                        onLogout = { performLogoutToAuthScreen() },
                        onBackupNow = {
                            val activeMail = if (isLoggedIn) signedInGmail else emailAddress
                            if (activeMail.isNullOrBlank() || !activeMail.contains("@")) {
                                scope.launch { snackbarHostState.showSnackbar("আগে ইমেইল ঠিকানা যুক্ত ও যাচাই করুন।") }
                            } else {
                                syncCurrentBackupToDrive(activeMail, logNotif = true)
                                scope.launch { snackbarHostState.showSnackbar("$activeMail-এর গুগল ড্রাইভ ব্যাকআপ (${currentDateTimeFormatted()}) সংরক্ষিত হয়েছে।") }
                            }
                        },
                        onCheckImportFromDrive = {
                            val activeMail = if (isLoggedIn) signedInGmail else emailAddress
                            val saved: DriveAccountBackupRecord? = activeMail?.let { findDriveBackup(driveBackupsList, it) }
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
                            val newCleanMail = e.trim().lowercase(Locale.getDefault())
                            if (!newCleanMail.equals(emailAddress.trim(), ignoreCase = true)) {
                                isEmailVerified = false
                            }
                            fullName = n.trim().ifBlank { "ব্যবহারকারী" }
                            username = u.trim().ifBlank { "hisab_user" }
                            phoneNumber = p.trim()
                            emailAddress = newCleanMail
                            birthDate = b.trim()
                            if (isLoggedIn && newCleanMail.isNotBlank()) {
                                signedInGmail = newCleanMail
                                saveSessionToPrefs(context, active = true, gmail = newCleanMail)
                            }
                            persistAllSettings()
                            if (isLoggedIn) {
                                signedInGmail?.let { syncCurrentBackupToDrive(it) }
                            }
                            scope.launch { snackbarHostState.showSnackbar("প্রোফাইল সেটিংস সংরক্ষণ করা হয়েছে") }
                        },
                        onToggleVoiceCommand = { enabled ->
                            voiceCommandEnabled = enabled
                            if (!enabled) {
                                releaseMicrophoneCompletely()
                                pendingDraft = null
                                awaitingFollowUpQuestion = false
                                voiceStage = VoiceStage.STANDBY_ICON_ONLY
                            }
                            persistAllSettings()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (enabled) "ভয়েস কমান্ড চালু করা হয়েছে" else "ভয়েস কমান্ড বন্ধ করা হয়েছে"
                                )
                            }
                        },
                        onSaveVoiceCommands = { wakeCmd, stopCmd ->
                            wakeCommandSetting = wakeCmd.trim().ifBlank { "হিসাব শুরু কর" }
                            stopCommandSetting = stopCmd.trim().ifBlank { "হিসাব বন্ধ কর" }
                            persistAllSettings()
                            if (isLoggedIn) {
                                signedInGmail?.let { syncCurrentBackupToDrive(it) }
                            }
                            scope.launch { snackbarHostState.showSnackbar("হিসাব চালু ও বন্ধ করার কমান্ড সেভ হয়েছে") }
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
                        onEditItem = { cat, oldName, newName -> renameSettingName(cat, oldName, newName) },
                        onDeleteItem = { cat, targetName -> removeSettingName(cat, targetName) },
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

                        PartyDetailHistoryScreen(
                            group = latestGroup,
                            onEditEntry = { entryUid, amt, note ->
                                editSingleEntry(latestGroup.categoryLabel, latestGroup.keyName, entryUid, amt, note)
                            },
                            onDeleteEntry = { entryUid ->
                                deleteSingleEntry(latestGroup.categoryLabel, latestGroup.keyName, entryUid)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmailVerificationBadge(
    isVerified: Boolean,
    onClick: () -> Unit
) {
    if (isVerified) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerRadius = size.minDimension / 2f
                val innerRadius = outerRadius * 0.80f
                val points = 12
                val sealPath = Path()

                for (i in 0 until points * 2) {
                    val angleRad = Math.toRadians((i * (360.0 / (points * 2))) - 90.0)
                    val r = if (i % 2 == 0) outerRadius else innerRadius
                    val x = cx + (r * cos(angleRad)).toFloat()
                    val y = cy + (r * sin(angleRad)).toFloat()
                    if (i == 0) sealPath.moveTo(x, y) else sealPath.lineTo(x, y)
                }
                sealPath.close()

                drawPath(path = sealPath, color = Color(0xFF1D4ED8))
                drawPath(path = sealPath, color = Color(0xFF3B82F6), style = Stroke(width = size.minDimension * 0.04f))

                val checkPath = Path().apply {
                    moveTo(size.width * 0.30f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.66f)
                    lineTo(size.width * 0.72f, size.height * 0.36f)
                }
                drawPath(
                    path = checkPath,
                    color = Color.White,
                    style = Stroke(
                        width = size.minDimension * 0.14f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = UnverifiedYellow,
            contentColor = Color(0xFF1A1A1A),
            modifier = Modifier.clickable(onClick = onClick)
        ) {
            Text(
                text = "unverified",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun AuthLoginRegisterScreen(
    registeredUsers: List<RegisteredUserAccount>,
    onRegisterSuccess: (name: String, username: String, email: String, password: String) -> Unit,
    onLoginSuccess: (RegisteredUserAccount) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    var loginIdInput by remember { mutableStateOf<String>("") }
    var loginPasswordInput by remember { mutableStateOf<String>("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var loginSuccessBanner by remember { mutableStateOf<String?>(null) }

    var regName by remember { mutableStateOf<String>("") }
    var regUsername by remember { mutableStateOf<String>("") }
    var regEmail by remember { mutableStateOf<String>("") }
    var regPassword by remember { mutableStateOf<String>("") }
    var regConfirmPassword by remember { mutableStateOf<String>("") }
    var regError by remember { mutableStateOf<String?>(null) }
    var regSuccessBanner by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FB)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyHeaderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "আপনার দৈনিক হিসাব নিকাশ সংরক্ষণ করুন। দ্রুত ও সহজে হিসাব সংরক্ষণের জন্য ভয়েস এসিস্ট্যান্ট কে ব্যবহার করতে পারেন।",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 20.sp
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Text(
                        text = "আপনার জিমেইল দিয়ে সাইন-ইন বা রেজিষ্ট্রেশন করলে হিসাবের ব্যাকআপ সংরক্ষণ এবং প্রয়োজনে পুরোনো হিসাব সহজেই রিস্টোর করতে পারবেন।",
                        fontSize = 12.sp,
                        color = NeonLimeAccent,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        val activeBanner = if (selectedTab == 0) loginSuccessBanner else regSuccessBanner
        if (activeBanner != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BalanceGreenDark)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = activeBanner,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFD6DEEB))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color(0xFFE8EEF8),
                        contentColor = NavyHeaderColor
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = {
                                selectedTab = 0
                                loginError = null
                            },
                            text = { Text("লগিন", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = {
                                selectedTab = 1
                                regError = null
                            },
                            text = { Text("রেজিষ্ট্রেশন", fontWeight = FontWeight.Bold) }
                        )
                    }

                    if (selectedTab == 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = loginIdInput,
                                onValueChange = {
                                    loginIdInput = it
                                    loginError = null
                                },
                                label = { Text("ইউজারনেম অথবা ইমেইল") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = loginPasswordInput,
                                onValueChange = {
                                    loginPasswordInput = it
                                    loginError = null
                                },
                                label = { Text("পাসওয়ার্ড") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (loginError != null) {
                                Text(text = loginError!!, color = ExpenseRedDark, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            Button(
                                onClick = {
                                    val idTrim = loginIdInput.trim()
                                    val passTrim = loginPasswordInput
                                    if (idTrim.isBlank()) {
                                        loginError = "ইউজারনেম অথবা ইমেইল লিখুন।"
                                        return@Button
                                    }
                                    if (passTrim.isBlank()) {
                                        loginError = "পাসওয়ার্ড লিখুন।"
                                        return@Button
                                    }
                                    val matched = registeredUsers.firstOrNull { acc ->
                                        (acc.username.equals(idTrim, ignoreCase = true) ||
                                            acc.email.equals(idTrim, ignoreCase = true)) &&
                                            acc.password == passTrim
                                    }
                                    if (matched != null) {
                                        loginSuccessBanner = "লগিন সফল হয়েছে!"
                                        onLoginSuccess(matched)
                                    } else if (idTrim.contains("@") && idTrim.contains(".")) {
                                        val cleanMail = idTrim.lowercase(Locale.getDefault())
                                        val fallbackAcc = RegisteredUserAccount(
                                            fullName = cleanMail.substringBefore("@"),
                                            username = cleanMail.substringBefore("@"),
                                            email = cleanMail,
                                            password = passTrim,
                                            isEmailVerified = false
                                        )
                                        loginSuccessBanner = "লগিন সফল হয়েছে!"
                                        onLoginSuccess(fallbackAcc)
                                    } else {
                                        loginError = "ইউজারনেম/ইমেইল অথবা পাসওয়ার্ড সঠিক নয়।"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text("লগিন করুন", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = regName,
                                onValueChange = {
                                    regName = it
                                    regError = null
                                },
                                label = { Text("Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regUsername,
                                onValueChange = {
                                    regUsername = it
                                    regError = null
                                },
                                label = { Text("Username") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = {
                                    regEmail = it
                                    regError = null
                                },
                                label = { Text("Email") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = {
                                    regPassword = it
                                    regError = null
                                },
                                label = { Text("Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regConfirmPassword,
                                onValueChange = {
                                    regConfirmPassword = it
                                    regError = null
                                },
                                label = { Text("Confirm Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (regError != null) {
                                Text(text = regError!!, color = ExpenseRedDark, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }

                            Button(
                                onClick = {
                                    val n = regName.trim()
                                    val u = regUsername.trim()
                                    val e = regEmail.trim()
                                    val p = regPassword
                                    val cp = regConfirmPassword
                                    if (n.isBlank() || u.isBlank() || e.isBlank() || p.isBlank() || cp.isBlank()) {
                                        regError = "সবগুলো ঘর পূরণ করুন।"
                                        return@Button
                                    }
                                    if (!e.contains("@") || !e.contains(".")) {
                                        regError = "সঠিক ইমেইল ঠিকানা লিখুন।"
                                        return@Button
                                    }
                                    if (p.length < 4) {
                                        regError = "পাসওয়ার্ড অন্তত ৪ অক্ষরের হতে হবে।"
                                        return@Button
                                    }
                                    if (p != cp) {
                                        regError = "Password এবং Confirm Password মিলছে না।"
                                        return@Button
                                    }
                                    regSuccessBanner = "রেজিষ্ট্রেশন সফল হয়েছে!"
                                    onRegisterSuccess(n, u, e, p)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BalanceGreenDark, contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text("রেজিষ্ট্রেশন সম্পন্ন করুন", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDashboardScreen(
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
        contentPadding = PaddingValues(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "স্মার্ট হিসাব ও ভয়েস এসিস্ট্যান্ট",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonLimeAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ভয়েস কমান্ড দিয়ে হিসাব দ্রুত ও সহজ সংরক্ষণ করুন",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFD5DCE4),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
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
        }

        item {
            Text(
                text = "সাম্প্রতিক হিসাব",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeonLimeAccent,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
            )
        }

        if (pagedActivities.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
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
            items(pagedActivities, key = { it.entryUid }) { item ->
                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                    RecentActivityRowCard(
                        item = item,
                        onClick = { onOpenActivityDetail(item) }
                    )
                }
            }
        }

        if (recentActivities.size > pageSize) {
            item {
                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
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
    var isBalanceHidden by remember { mutableStateOf<Boolean>(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SageCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "বর্তমান ব্যালেন্স",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isBalanceHidden) "৳******" else formatBalanceCommaTk(currentBalance),
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonLimeAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                onClick = { isBalanceHidden = !isBalanceHidden },
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.22f),
                                contentColor = Color.White,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isBalanceHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (isBalanceHidden) "ব্যালেন্স দেখুন" else "ব্যালেন্স লুকান",
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(NeonLimeAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        MoneyBagIconMark(
                            tint = Color(0xFF141615),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = Color.White.copy(alpha = 0.25f)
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(DarkCircleIconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = "মোট আয়",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = formatTakaWord(totalIncome),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = Color.White.copy(alpha = 0.25f)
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(DarkCircleIconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = "মোট ব্যয়",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = formatTakaWord(totalExpense),
                        fontSize = 13.sp,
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
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0D1629), Color(0xFF143628))
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onShopDueClick)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "দোকানের বাকি",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = formatBalanceCommaTk(totalShopDue),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier.height(34.dp),
                        thickness = 1.dp,
                        color = Color.White.copy(alpha = 0.25f)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onLoanClick)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "ঋণ (পাবে)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = formatBalanceCommaTk(totalLoanDue),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier.height(34.dp),
                        thickness = 1.dp,
                        color = Color.White.copy(alpha = 0.25f)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onReceivableClick)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "আমি পাবো",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = formatBalanceCommaTk(totalReceivable),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoneyBagIconMark(tint: Color, modifier: Modifier = Modifier) {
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
private fun RecentActivityRowCard(item: RecentActivityItem, onClick: () -> Unit) {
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
                Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${item.subtitle} • ${item.date}", fontSize = 10.sp, color = Color.White.copy(alpha = 0.70f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(item.amountText, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = amountColor, maxLines = 1)
        }
    }
}

@Composable
private fun RightSideVoiceIconOnlyButton(
    isActive: Boolean,
    hasAccess: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isActive) 1.12f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val pressScale by animateFloatAsState(
        targetValue = if (isActive) 1.06f else 1.0f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "press_scale"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            isActive -> Color(0xFF15803D)
            hasAccess -> NavyHeaderColor
            else -> Color(0xFF475569)
        },
        animationSpec = tween(durationMillis = 280),
        label = "icon_bg_color"
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        contentColor = Color.White,
        shadowElevation = if (isActive) 8.dp else 4.dp,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
        modifier = Modifier
            .size(50.dp)
            .scale(pressScale * (if (isActive) pulseScale else 1.0f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (hasAccess) Icons.Filled.Mic else Icons.Filled.MicOff,
                contentDescription = "ভয়েস এসিস্ট্যান্ট আইকন",
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun HeaderProfileAvatar(bitmap: ImageBitmap?, size: Dp, onClick: () -> Unit) {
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
            Image(bitmap = bitmap, contentDescription = "প্রোফাইল ছবি", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Icon(Icons.Filled.Person, contentDescription = "প্রোফাইল", tint = NavyHeaderColor, modifier = Modifier.size(size * 0.62f))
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
    var isFormExpanded by remember { mutableStateOf<Boolean>(false) }
    var selectedOption by remember(options) { mutableStateOf<String>(options.firstOrNull() ?: "") }
    var showAddInline by remember { mutableStateOf<Boolean>(false) }
    var newOptionText by remember { mutableStateOf<String>("") }
    var amountText by remember { mutableStateOf<String>("") }
    var noteText by remember { mutableStateOf<String>("") }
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
                onClick = { isFormExpanded = !isFormExpanded; errorMsg = null },
                colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(if (isFormExpanded) Icons.Filled.Close else Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isFormExpanded) "ফরম লুকান" else addButtonTitle, fontWeight = FontWeight.Bold)
            }
        }

        if (isFormExpanded) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DropdownWithAddOption(
                            label = selectorLabel,
                            items = options,
                            selectedItem = selectedOption,
                            addOptionText = "নতুন যুক্ত করুন",
                            onSelectItem = { selectedOption = it; showAddInline = false; errorMsg = null },
                            onClickAddOption = { showAddInline = true }
                        )

                        if (showAddInline) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = newOptionText, onValueChange = { newOptionText = it }, label = { Text("নতুন নাম লিখুন") }, singleLine = true, modifier = Modifier.weight(1f))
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
                                ) { Text("যোগ") }
                            }
                        }

                        OutlinedTextField(value = amountText, onValueChange = { amountText = it; errorMsg = null }, label = { Text(amountLabel) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("নোট (ঐচ্ছিক)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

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
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text(submitButtonLabel, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(text = listSectionTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
        }

        if (pagedGroups.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                    Text("এখনো কোনো এন্ট্রি যুক্ত করা হয়নি।", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(12.dp))
                }
            }
        } else {
            items(pagedGroups, key = { "${it.categoryLabel}_${it.keyName}" }) { group ->
                GroupedSummaryRowCard(group = group, onClick = { onSelectGroup(group) })
            }
        }

        if (groups.size > pageSize) {
            item {
                PaginationBar(currentPage = currentPage, totalPages = totalPages, onPrev = { if (currentPage > 0) currentPage-- }, onNext = { if (currentPage < totalPages - 1) currentPage++ })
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

    var isFormExpanded by remember(selectedTabIndex) { mutableStateOf<Boolean>(false) }
    var selectedParty by remember(currentKind, partyOptions) { mutableStateOf<String>(partyOptions.firstOrNull() ?: "") }
    var showAddPartyBox by remember { mutableStateOf<Boolean>(false) }
    var newPartyName by remember { mutableStateOf<String>("") }

    var primaryAmountText by remember { mutableStateOf<String>("") }
    var isRepaymentCheckbox by remember { mutableStateOf<Boolean>(false) }
    var isDepositCheckbox by remember { mutableStateOf<Boolean>(false) }
    var noteText by remember { mutableStateOf<String>("") }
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
                    Tab(selected = selectedTabIndex == index, onClick = { selectedTabIndex = index }, text = { Text(title, fontWeight = FontWeight.Bold, maxLines = 1) })
                }
            }
        }

        item {
            Button(
                onClick = { isFormExpanded = !isFormExpanded; errorMsg = null },
                colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(if (isFormExpanded) Icons.Filled.Close else Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isFormExpanded) "ফরম লুকান" else "${tabs[selectedTabIndex]} লেনদেন যুক্ত করুন", fontWeight = FontWeight.Bold)
            }
        }

        if (isFormExpanded) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DropdownWithAddOption(
                            label = "${tabs[selectedTabIndex]} নির্বাচন করুন",
                            items = partyOptions,
                            selectedItem = selectedParty,
                            addOptionText = "নতুন নাম যোগ করুন",
                            onSelectItem = { selectedParty = it; showAddPartyBox = false; errorMsg = null },
                            onClickAddOption = { showAddPartyBox = true }
                        )

                        if (showAddPartyBox) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = newPartyName, onValueChange = { newPartyName = it }, label = { Text("নতুন নাম লিখুন") }, singleLine = true, modifier = Modifier.weight(1f))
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
                                ) { Text("যোগ") }
                            }
                        }

                        OutlinedTextField(value = primaryAmountText, onValueChange = { primaryAmountText = it; errorMsg = null }, label = { Text("টাকার পরিমাণ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())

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

                        OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("নোট (ঐচ্ছিক)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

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
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text("লেনদেন সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(text = "${tabs[selectedTabIndex]} লিস্ট", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
        }

        if (pagedGroups.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                    Text("${tabs[selectedTabIndex]} বিভাগে কোনো লেনদেন এখনো নেই।", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(12.dp))
                }
            }
        } else {
            items(pagedGroups, key = { "${it.categoryLabel}_${it.keyName}" }) { group ->
                GroupedSummaryRowCard(group = group, onClick = { onSelectGroup(group) })
            }
        }

        if (activeGroups.size > pageSize) {
            item {
                PaginationBar(currentPage = currentPage, totalPages = totalPages, onPrev = { if (currentPage > 0) currentPage-- }, onNext = { if (currentPage < totalPages - 1) currentPage++ })
            }
        }
    }
}

@Composable
private fun GroupedSummaryRowCard(group: GroupedEntry, onClick: () -> Unit) {
    val statusColor = if (group.isPositive) BalanceGreenDark else ExpenseRedDark

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(group.keyName, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("সর্বশেষ তারিখ: ${group.latestDate}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(group.latestShortStatus, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = statusColor, maxLines = 1)
                Text("${group.entries.size}টি এন্ট্রি", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun PartyDetailHistoryScreen(
    group: GroupedEntry,
    onEditEntry: (entryUid: String, newAmount: Double, newNote: String) -> Unit,
    onDeleteEntry: (entryUid: String) -> Unit
) {
    var editingItem by remember { mutableStateOf<EntryDetailItem?>(null) }
    var editAmtText by remember { mutableStateOf<String>("") }
    var editNoteText by remember { mutableStateOf<String>("") }

    val activeEdit = editingItem
    if (activeEdit != null) {
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("এন্ট্রি এডিট করুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editAmtText,
                        onValueChange = { editAmtText = it },
                        label = { Text("টাকার পরিমাণ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editNoteText,
                        onValueChange = { editNoteText = it },
                        label = { Text("নোট") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = editAmtText.trim().toDoubleOrNull()
                        if (v != null && v > 0.0) {
                            onEditEntry(activeEdit.entryUid, v, editNoteText.trim())
                            editingItem = null
                        }
                    }
                ) { Text("সেভ করুন") }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("বাতিল") }
            }
        )
    }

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
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(group.keyName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
                    Text("বিভাগ: ${group.categoryLabel} • ${group.latestShortStatus}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        items(group.entries, key = { it.entryUid }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("তারিখ: ${item.date}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row {
                            IconButton(
                                onClick = {
                                    editAmtText = if (item.amount % 1.0 == 0.0) item.amount.toLong().toString() else item.amount.toString()
                                    editNoteText = item.note
                                    editingItem = item
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "এডিট", tint = NavyHeaderColor, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { onDeleteEntry(item.entryUid) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "ডিলেট", tint = ExpenseRedDark, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Text("${item.typeLabel}: ${formatTk(item.amount)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
                    Text("লেনদেন পরবর্তী ব্যালেন্স: ${formatTk(item.resultingPartyTotal)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    if (item.note.isNotBlank()) {
                        Text(item.note, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaginationBar(currentPage: Int, totalPages: Int, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(onClick = onPrev, enabled = currentPage > 0) {
            Text("আগের পৃষ্ঠা", fontSize = 12.sp, color = NeonLimeAccent)
        }
        Text("পৃষ্ঠা ${currentPage + 1} / $totalPages", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        OutlinedButton(onClick = onNext, enabled = currentPage < totalPages - 1) {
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
    voiceCommandEnabled: Boolean,
    wakeCommand: String,
    stopCommand: String,
    isLoggedIn: Boolean,
    isEmailVerified: Boolean,
    signedInGmail: String?,
    backupRecord: DriveAccountBackupRecord?,
    profileBitmap: ImageBitmap?,
    onOpenVerifyEmail: () -> Unit,
    onLogout: () -> Unit,
    onBackupNow: () -> Unit,
    onCheckImportFromDrive: () -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onSaveProfile: (name: String, user: String, phone: String, email: String, dob: String) -> Unit,
    onToggleVoiceCommand: (Boolean) -> Unit,
    onSaveVoiceCommands: (wakeCmd: String, stopCmd: String) -> Unit,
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
    onEditItem: (VoiceCategory, String, String) -> Unit,
    onDeleteItem: (VoiceCategory, String) -> Unit,
    onNotify: (String) -> Unit
) {
    var nameInput by remember(fullName) { mutableStateOf<String>(fullName) }
    var usernameInput by remember(username) { mutableStateOf<String>(username) }
    var phoneInput by remember(phoneNumber) { mutableStateOf<String>(phoneNumber) }
    var emailInput by remember(emailAddress) { mutableStateOf<String>(emailAddress) }
    var dobInput by remember(birthDate) { mutableStateOf<String>(birthDate) }
    var wakeCmdInput by remember(wakeCommand) { mutableStateOf<String>(wakeCommand) }
    var stopCmdInput by remember(stopCommand) { mutableStateOf<String>(stopCommand) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onPickPhoto(uri) }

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
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("গুগল ড্রাইভ ব্যাকআপ ও অ্যাকাউন্ট", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
                    Text(
                        text = if (isLoggedIn && signedInGmail != null) {
                            "লগিন আছে: $signedInGmail (লগিন সংখ্যা: ${backupRecord?.loginCount ?: 1})"
                        } else {
                            "লগআউট অবস্থায় আছেন।"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (backupRecord != null) {
                        Text("সর্বশেষ ব্যাকআপ: ${backupRecord.lastBackupDateTime}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BalanceGreenDark)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onBackupNow,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ব্যাকআপ সেভ", fontSize = 12.sp)
                        }
                        if (isLoggedIn) {
                            OutlinedButton(onClick = onLogout, modifier = Modifier.weight(1f)) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("লগআউট", fontSize = 12.sp, color = ExpenseRedDark)
                            }
                        }
                    }
                    OutlinedButton(onClick = onCheckImportFromDrive, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ড্রাইভ থেকে হিসাব ইমপোর্ট করুন", fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, NavyHeaderColor.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ভয়েস কমান্ড সেটিংস",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NavyHeaderColor
                            )
                            Text(
                                text = if (voiceCommandEnabled) "আইকনে চাপ দিলে মাইক্রোফোন চালু হবে" else "ভয়েস কমান্ড বন্ধ আছে",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (voiceCommandEnabled) BalanceGreenDark else ExpenseRedDark
                            )
                        }
                        Switch(
                            checked = voiceCommandEnabled,
                            onCheckedChange = onToggleVoiceCommand,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BalanceGreenDark
                            )
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "হিসাব চালু / বন্ধ করার কমান্ড সেট করুন",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyHeaderColor
                    )

                    OutlinedTextField(
                        value = wakeCmdInput,
                        onValueChange = { wakeCmdInput = it },
                        enabled = voiceCommandEnabled,
                        label = { Text("হিসাব চালু করার কমান্ড (ডিফল্ট: হিসাব শুরু কর)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = stopCmdInput,
                        onValueChange = { stopCmdInput = it },
                        enabled = voiceCommandEnabled,
                        label = { Text("হিসাব বন্ধ করার কমান্ড (ডিফল্ট: হিসাব বন্ধ কর)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { onSaveVoiceCommands(wakeCmdInput, stopCmdInput) },
                        enabled = voiceCommandEnabled,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("কমান্ড সেট করুন", fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("প্রোফাইল সেটিংস", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("ইমেইল") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        EmailVerificationBadge(
                            isVerified = isEmailVerified,
                            onClick = onOpenVerifyEmail
                        )
                    }

                    OutlinedTextField(value = dobInput, onValueChange = { dobInput = it }, label = { Text("জন্মতারিখ (যেমন: 01/01/1995)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = { onSaveProfile(nameInput, usernameInput, phoneInput, emailInput, dobInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyHeaderColor, contentColor = WhiteOnNavy),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text("প্রোফাইল সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            CommaListWithCheckedDropdownBox(
                sectionTitle = "আয়ের উৎস সেটিংস", commaListLabel = "আপনার আয়ের উৎসঃ", dropdownLabel = "আয়ের উৎস ড্রপডাউন", customInputLabel = "নতুন আয়ের উৎস লিখুন", items = incomeSources,
                onAddItem = { newItem -> onAddIncomeSource(newItem); onNotify("'$newItem' আয়ের উৎসে যুক্ত হয়েছে") },
                onEditItem = { oldN, newN -> onEditItem(VoiceCategory.INCOME, oldN, newN) },
                onDeleteItem = { target -> onDeleteItem(VoiceCategory.INCOME, target) }
            )
        }

        item {
            CommaListWithCheckedDropdownBox(
                sectionTitle = "ব্যয়ের খাত সেটিংস", commaListLabel = "আপনার ব্যয়ের খাতঃ", dropdownLabel = "ব্যয়ের খাত ড্রপডাউন", customInputLabel = "নতুন ব্যয়ের খাত লিখুন", items = expenseSources,
                onAddItem = { newItem -> onAddExpenseSource(newItem); onNotify("'$newItem' ব্যয়ের খাতে যুক্ত হয়েছে") },
                onEditItem = { oldN, newN -> onEditItem(VoiceCategory.EXPENSE, oldN, newN) },
                onDeleteItem = { target -> onDeleteItem(VoiceCategory.EXPENSE, target) }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("লেনদেনের সেটিংস", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyHeaderColor)
                    CommaListWithCheckedDropdownBox(
                        sectionTitle = "দোকানদারের তালিকা", commaListLabel = "আপনার দোকানসমূহঃ", dropdownLabel = "দোকান ড্রপডাউন", customInputLabel = "নতুন দোকানের নাম লিখুন", items = shopNames,
                        onAddItem = { onAddShopName(it); onNotify("'$it' দোকানের তালিকায় যুক্ত হয়েছে") },
                        onEditItem = { oldN, newN -> onEditItem(VoiceCategory.SHOP_DUE, oldN, newN) },
                        onDeleteItem = { target -> onDeleteItem(VoiceCategory.SHOP_DUE, target) },
                        wrapInCard = false
                    )
                    HorizontalDivider()
                    CommaListWithCheckedDropdownBox(
                        sectionTitle = "ঋণের তালিকা", commaListLabel = "আপনার ঋণদাতাসমূহঃ", dropdownLabel = "ঋণদাতা ড্রপডাউন", customInputLabel = "নতুন ঋণদাতার নাম লিখুন", items = loanLenders,
                        onAddItem = { onAddLoanLender(it); onNotify("'$it' ঋণের তালিকায় যুক্ত হয়েছে") },
                        onEditItem = { oldN, newN -> onEditItem(VoiceCategory.LOAN, oldN, newN) },
                        onDeleteItem = { target -> onDeleteItem(VoiceCategory.LOAN, target) },
                        wrapInCard = false
                    )
                    HorizontalDivider()
                    CommaListWithCheckedDropdownBox(
                        sectionTitle = "আমি পাবো তালিকা", commaListLabel = "যাদের কাছে পাবোঃ", dropdownLabel = "ব্যক্তির নাম ড্রপডাউন", customInputLabel = "নতুন ব্যক্তির নাম লিখুন", items = receivablePersons,
                        onAddItem = { onAddReceivablePerson(it); onNotify("'$it' আমি পাবো তালিকায় যুক্ত হয়েছে") },
                        onEditItem = { oldN, newN -> onEditItem(VoiceCategory.RECEIVABLE, oldN, newN) },
                        onDeleteItem = { target -> onDeleteItem(VoiceCategory.RECEIVABLE, target) },
                        wrapInCard = false
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = NavyHeaderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "This App is Developed By - Sanaul Islam",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonLimeAccent,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private sealed interface PendingListAction {
    data class Add(val name: String) : PendingListAction
    data class Edit(val oldName: String, val newName: String) : PendingListAction
    data class Delete(val targetName: String) : PendingListAction
}

@Composable
private fun CommaListWithCheckedDropdownBox(
    sectionTitle: String,
    commaListLabel: String,
    dropdownLabel: String,
    customInputLabel: String,
    items: List<String>,
    onAddItem: (String) -> Unit,
    onEditItem: (String, String) -> Unit,
    onDeleteItem: (String) -> Unit,
    wrapInCard: Boolean = true
) {
    var showSelectorPanel by remember { mutableStateOf<Boolean>(false) }
    var dropdownExpanded by remember { mutableStateOf<Boolean>(false) }
    var selectedFromDropdown by remember(items) { mutableStateOf<String>(items.firstOrNull() ?: "") }
    var customInput by remember { mutableStateOf<String>("") }
    var duplicateWarning by remember { mutableStateOf<String?>(null) }

    var editingTarget by remember { mutableStateOf<String?>(null) }
    var editNameText by remember { mutableStateOf<String>("") }
    var pendingConfirmAction by remember { mutableStateOf<PendingListAction?>(null) }

    val activeConfirm = pendingConfirmAction
    if (activeConfirm != null) {
        val confirmPrompt = when (activeConfirm) {
            is PendingListAction.Add -> "'${activeConfirm.name}' তালিকায় যোগ করবেন?"
            is PendingListAction.Edit -> "'${activeConfirm.oldName}' পরিবর্তন করে '${activeConfirm.newName}' করবেন?"
            is PendingListAction.Delete -> "'${activeConfirm.targetName}' তালিকা থেকে ডিলেট করবেন?"
        }
        AlertDialog(
            onDismissRequest = { pendingConfirmAction = null },
            title = { Text("নিশ্চিতকরণ", fontWeight = FontWeight.Bold) },
            text = { Text(confirmPrompt, fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        when (activeConfirm) {
                            is PendingListAction.Add -> {
                                onAddItem(activeConfirm.name)
                                selectedFromDropdown = activeConfirm.name
                                customInput = ""
                                duplicateWarning = null
                            }
                            is PendingListAction.Edit -> {
                                onEditItem(activeConfirm.oldName, activeConfirm.newName)
                                selectedFromDropdown = activeConfirm.newName
                                editingTarget = null
                            }
                            is PendingListAction.Delete -> {
                                onDeleteItem(activeConfirm.targetName)
                            }
                        }
                        pendingConfirmAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BalanceGreenDark, contentColor = Color.White)
                ) {
                    Text("হ্যাঁ, নিশ্চিত", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { pendingConfirmAction = null }) {
                    Text("না, বাতিল", fontSize = 12.sp, color = ExpenseRedDark)
                }
            }
        )
    }

    val activeEditTarget = editingTarget
    if (activeEditTarget != null) {
        AlertDialog(
            onDismissRequest = { editingTarget = null },
            title = { Text("নাম এডিট করুন", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editNameText,
                    onValueChange = { editNameText = it },
                    label = { Text("নতুন নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = editNameText.trim()
                        if (clean.isNotEmpty()) {
                            pendingConfirmAction = PendingListAction.Edit(activeEditTarget, clean)
                        }
                    }
                ) { Text("পরবর্তী") }
            },
            dismissButton = {
                TextButton(onClick = { editingTarget = null }) { Text("বাতিল") }
            }
        )
    }

    val commaFormatted = if (items.isEmpty()) "কোনো তথ্য যুক্ত করা হয়নি" else items.joinToString(", ")

    val contentBlock: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = sectionTitle,
                fontSize = if (wrapInCard) 15.sp else 13.sp,
                fontWeight = FontWeight.Bold,
                color = NavyHeaderColor
            )
            Text(text = "$commaListLabel $commaFormatted", fontSize = 13.sp, fontWeight = FontWeight.Medium)

            if (items.isNotEmpty()) {
                items.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(entry, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row {
                            IconButton(
                                onClick = {
                                    editNameText = entry
                                    editingTarget = entry
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "এডিট", tint = NavyHeaderColor, modifier = Modifier.size(15.dp))
                            }
                            IconButton(
                                onClick = { pendingConfirmAction = PendingListAction.Delete(entry) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "ডিলেট", tint = ExpenseRedDark, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { showSelectorPanel = !showSelectorPanel; duplicateWarning = null },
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
                    Box(modifier = Modifier.matchParentSize().clickable { dropdownExpanded = true })
                    DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
                        items.forEach { entry ->
                            DropdownMenuItem(
                                leadingIcon = { Checkbox(checked = true, onCheckedChange = null) },
                                text = { Text("$entry (যুক্ত আছে)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                onClick = {
                                    selectedFromDropdown = entry
                                    dropdownExpanded = false
                                    duplicateWarning = "'$entry' ইতিপূর্বে যুক্ত আছে।"
                                }
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { customInput = it; duplicateWarning = null },
                        label = { Text(customInputLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val clean = customInput.trim()
                            if (clean.isNotEmpty() && items.none { it.equals(clean, ignoreCase = true) }) {
                                pendingConfirmAction = PendingListAction.Add(clean)
                            } else if (clean.isNotEmpty() && items.any { it.equals(clean, ignoreCase = true) }) {
                                duplicateWarning = "'$clean' ইতিপূর্বে যুক্ত আছে।"
                            }
                        }
                    ) { Text("যুক্ত করুন", fontSize = 12.sp) }
                }
                if (duplicateWarning != null) {
                    Text(duplicateWarning!!, fontSize = 12.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
                }
            }
        }
    }

    if (wrapInCard) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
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
    var expanded by remember { mutableStateOf<Boolean>(false) }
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
        Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
            items.forEach { item ->
                DropdownMenuItem(text = { Text(item) }, onClick = { onSelectItem(item); expanded = false })
            }
            HorizontalDivider()
            DropdownMenuItem(
                leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, tint = NavyHeaderColor) },
                text = { Text(addOptionText, fontWeight = FontWeight.Bold, color = NavyHeaderColor) },
                onClick = { expanded = false; onClickAddOption() }
            )
        }
    }
}
