package com.hisab.assistant.drive

import android.content.Context

class DriveBackupManager(private val context: Context) {

    fun isBackupEnabled(): Boolean = false

    fun getBackupStatusMessage(): String {
        return "ড্রাইভ ব্যাকআপ আপাতত বন্ধ (লোকাল মোড সক্রিয়)"
    }
}
