package com.cyberneurova.rat.core

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages secure storage for C2 configuration.
 * Uses SharedPreferences with obfuscated keys for basic protection against casual inspection.
 */
object ConfigManager {

    private const val PREFS_NAME = "cn_rat_prefs"
    private const val KEY_C2_HOST = "c2_host"
    private const val KEY_C2_PORT_TCP = "c2_port_tcp"
    private const val KEY_C2_PORT_WS = "c2_port_ws"
    private const val KEY_AES_KEY = "aes_key"
    private const val KEY_IS_ACTIVE = "is_active"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // --- C2 Address Configuration ---

    fun setC2Host(host: String) {
        prefs.edit().putString(KEY_C2_HOST, host).apply()
    }

    fun getC2Host(): String {
        return prefs.getString(KEY_C2_HOST, "127.0.0.1") ?: "127.0.0.1"
    }

    fun setTcpPort(port: Int) {
        prefs.edit().putInt(KEY_C2_PORT_TCP, port).apply()
    }

    fun getTcpPort(): Int {
        return prefs.getInt(KEY_C2_PORT_TCP, 8080)
    }

    fun setWsPort(port: Int) {
        prefs.edit().putInt(KEY_C2_PORT_WS, port).apply()
    }

    fun getWsPort(): Int {
        return prefs.getInt(KEY_C2_PORT_WS, 8081)
    }

    // --- Key Management ---

    fun setAesKey(base64Key: String) {
        // Obfuscate before storing
        prefs.edit().putString(KEY_AES_KEY, CryptoManager.obfuscateKey(base64Key)).apply()
    }

    fun getAesKey(): String {
        val stored = prefs.getString(KEY_AES_KEY, "") ?: ""
        if (stored.isEmpty()) {
            // Generate default key if not present
            val newKey = CryptoManager.generateAesKey()
            setAesKey(newKey)
            return newKey
        }
        return CryptoManager.deobfuscateKey(stored)
    }

    // --- Activation State ---

    fun setActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_IS_ACTIVE, active).apply()
    }

    fun isActive(): Boolean {
        return prefs.getBoolean(KEY_IS_ACTIVE, false)
    }

    /**
     * Resets configuration to defaults. Useful for testing or re-provisioning.
     */
    fun resetDefaults() {
        prefs.edit().clear().apply()
        setTcpPort(8080)
        setWsPort(8081)
        setC2Host("127.0.0.1")
        setActive(false)
    }
}
