package com.village.mgt2026

import android.app.Application
import com.village.mgt2026.network.RetrofitClient

class VillageApplication : Application() {

    companion object {
        const val PREF_NAME = "village_mgt_prefs"
        const val KEY_TOKEN = "token"
        const val KEY_USER_INFO = "userInfo"
        const val KEY_ACCOUNT_TYPE = "accountType"
        const val KEY_TOKEN_EXPIRES_AT = "tokenExpiresAt"
        const val KEY_LAST_LOGIN_TYPE = "lastLoginType"
        const val KEY_LAST_LOGIN_ACCOUNT = "lastLoginAccount"
        const val KEY_NOTIFICATION_ENABLED = "notificationEnabled"
        const val TOKEN_EXPIRE_DURATION = 7L * 24 * 60 * 60 * 1000

        lateinit var instance: VillageApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    fun getToken(): String? {
        return getSharedPreferences(PREF_NAME, MODE_PRIVATE)
            .getString(KEY_TOKEN, null)
    }

    fun saveToken(token: String) {
        getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit()
            .putString(KEY_TOKEN, token)
            .putLong(KEY_TOKEN_EXPIRES_AT, System.currentTimeMillis() + TOKEN_EXPIRE_DURATION)
            .apply()
    }

    fun saveUserInfo(userInfo: String) {
        getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit()
            .putString(KEY_USER_INFO, userInfo)
            .apply()
    }

    fun getUserInfo(): String? {
        return getSharedPreferences(PREF_NAME, MODE_PRIVATE)
            .getString(KEY_USER_INFO, null)
    }

    fun saveAccountType(accountType: String) {
        getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit()
            .putString(KEY_ACCOUNT_TYPE, accountType)
            .apply()
    }

    fun getAccountType(): String {
        return getSharedPreferences(PREF_NAME, MODE_PRIVATE)
            .getString(KEY_ACCOUNT_TYPE, "user") ?: "user"
    }

    fun saveLastLoginType(loginType: String) {
        getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit()
            .putString(KEY_LAST_LOGIN_TYPE, loginType)
            .apply()
    }

    fun getLastLoginType(): String {
        return getSharedPreferences(PREF_NAME, MODE_PRIVATE)
            .getString(KEY_LAST_LOGIN_TYPE, "user") ?: "user"
    }

    fun saveLastLoginAccount(account: String) {
        getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit()
            .putString(KEY_LAST_LOGIN_ACCOUNT, account)
            .apply()
    }

    fun getLastLoginAccount(): String {
        return getSharedPreferences(PREF_NAME, MODE_PRIVATE)
            .getString(KEY_LAST_LOGIN_ACCOUNT, "") ?: ""
    }

    fun clearLoginStatus() {
        getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_INFO)
            .remove(KEY_ACCOUNT_TYPE)
            .remove(KEY_TOKEN_EXPIRES_AT)
            .apply()
    }

    fun isLoginValid(): Boolean {
        val prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
        val token = prefs.getString(KEY_TOKEN, null)
        val expiresAt = prefs.getLong(KEY_TOKEN_EXPIRES_AT, 0)

        if (token.isNullOrEmpty()) return false

        if (expiresAt < System.currentTimeMillis()) {
            clearLoginStatus()
            return false
        }

        return true
    }

    fun refreshTokenExpireTime() {
        val newExpiresAt = System.currentTimeMillis() + TOKEN_EXPIRE_DURATION
        getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit()
            .putLong(KEY_TOKEN_EXPIRES_AT, newExpiresAt)
            .apply()
    }

    fun getNotificationEnabled(): Boolean {
        val value = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
            .getString(KEY_NOTIFICATION_ENABLED, "true")
        return value == "true"
    }

    fun saveNotificationEnabled(enabled: Boolean) {
        getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit()
            .putString(KEY_NOTIFICATION_ENABLED, enabled.toString())
            .apply()
    }
}
