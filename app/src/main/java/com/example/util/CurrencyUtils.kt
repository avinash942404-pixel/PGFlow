package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.TenantEntity
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object CurrencyUtils {
    fun formatINR(amount: Int): String {
        val isNegative = amount < 0
        val digits = abs(amount.toLong()).toString()
        val formatted = if (digits.length <= 3) {
            digits
        } else {
            val lastThree = digits.takeLast(3)
            val rest = digits.dropLast(3)
            val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
            "$groupedRest,$lastThree"
        }
        return if (isNegative) "-₹$formatted" else "₹$formatted"
    }

    fun todayIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "PG"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.US)
            else -> "${parts[0].first()}${parts.last().first()}".uppercase(Locale.US)
        }
    }

    fun buildWhatsAppMessage(tenant: TenantEntity): String {
        val total = tenant.monthlyRent + tenant.electricityBill
        return buildString {
            append("Hi ${tenant.name},\n\n")
            append("This is a friendly reminder from *Laxmi Nagar PG* regarding your monthly rent for Room ${tenant.roomNumber} (Bed ${tenant.bedLabel}).\n\n")
            append("*Rent:* ${formatINR(tenant.monthlyRent)}\n")
            append("*Electricity Bill:* ${formatINR(tenant.electricityBill)}\n")
            append("*Total Due:* *${formatINR(total)}*\n\n")
            append("Please pay via UPI / GPay / PhonePe and share the screenshot. Thank you!")
        }
    }

    fun openWhatsApp(context: Context, tenant: TenantEntity): Boolean {
        val message = buildWhatsAppMessage(tenant)
        val encoded = URLEncoder.encode(message, "UTF-8")
        val phone = tenant.phone.filter { it.isDigit() }.takeLast(10)
        val uri = Uri.parse("https://wa.me/91$phone?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun openDialer(context: Context, phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }.takeLast(10)
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$digits")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
