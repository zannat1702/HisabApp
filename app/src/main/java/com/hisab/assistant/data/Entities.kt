package com.hisab.assistant.data

import androidx.room.*

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val email: String?,
    val photoUrl: String?,
    val isGuest: Boolean,
    val professionType: String, // দৈনিক, সাপ্তাহিক, মাসিক
    val subscriptionPlan: String = "ফ্রি প্ল্যান", // ভবিষ্যতে পেইড আপগ্রেডের জন্য
    val wakeCommand: String = "হিসাব চালু করো",
    val sleepCommand: String = "হিসাব বন্ধ করো"
)

@Entity(tableName = "categories")
data class CategoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "INCOME", "EXPENSE", "SHOP", "PERSON"
    val name: String,
    val totalDue: Double = 0.0 // দোকান বা ব্যক্তির পূর্বের মোট বাকি
)

@Entity(tableName = "transactions")
data class TransactionItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long,
    val type: String, // "INCOME", "EXPENSE", "SHOP_DUE", "PERSON_TX"
    val categoryOrName: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val dueAmount: Double,
    val note: String = ""
)
