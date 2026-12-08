package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object WhatsAppHelper {

    /**
     * Normalizes Bangladesh local numbers like "01712345678" or "+880 1712-345678"
     * into international E.164 digits without '+' (e.g. "8801712345678") for wa.me links.
     */
    fun normalizePhoneDigits(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.startsWith("01") && digits.length == 11 -> "88$digits"
            digits.startsWith("8801") && digits.length == 13 -> digits
            else -> digits
        }
    }

    fun isValidWhatsAppPhone(rawPhone: String): Boolean {
        val normalized = normalizePhoneDigits(rawPhone)
        return normalized.matches(Regex("^8801[3-9]\\d{8}$")) || normalized.length in 10..15
    }

    fun openWhatsApp(context: Context, rawPhone: String, message: String): Boolean {
        val normalized = normalizePhoneDigits(rawPhone)
        if (normalized.length < 10) return false

        val encodedMsg = Uri.encode(message)
        val waUri = Uri.parse("https://wa.me/$normalized?text=$encodedMsg")

        val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in packages) {
            val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
                setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                return runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
            }
        }

        val fallbackIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(fallbackIntent)
            true
        }.getOrDefault(false)
    }

    fun openPhoneDialer(context: Context, rawPhone: String): Boolean {
        val normalized = normalizePhoneDigits(rawPhone)
        if (normalized.length < 10) return false
        val dialUri = Uri.parse("tel:+$normalized")
        val intent = Intent(Intent.ACTION_DIAL, dialUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
