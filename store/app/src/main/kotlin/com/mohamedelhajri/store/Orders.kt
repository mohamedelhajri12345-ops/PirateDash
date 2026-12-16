package com.mohamedelhajri.store

import android.content.Context
import android.content.Intent
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A cash-on-delivery order captured on the device. */
data class Order(
    val number: String,
    val productId: String,
    val productName: String,
    val price: Int,
    val quantity: Int,
    val name: String,
    val phone: String,
    val city: String,
    val address: String,
    val notes: String,
    val createdAt: String
) {
    val total: Int get() = price * quantity
}

/**
 * Orders are stored locally as JSON in SharedPreferences: no backend, no
 * account, no cost. They can be forwarded to the merchant over WhatsApp
 * straight from the order screen.
 */
object OrderStore {
    private const val PREFS = "store_orders"
    private const val KEY = "orders"

    fun load(context: Context): List<Order> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Order(
                    number = o.getString("number"),
                    productId = o.optString("productId"),
                    productName = o.optString("productName"),
                    price = o.optInt("price"),
                    quantity = o.optInt("quantity", 1),
                    name = o.optString("name"),
                    phone = o.optString("phone"),
                    city = o.optString("city"),
                    address = o.optString("address"),
                    notes = o.optString("notes"),
                    createdAt = o.optString("createdAt")
                )
            }.reversed()
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, order: Order) {
        val existing = load(context).reversed().toMutableList()
        existing.add(order)
        val arr = JSONArray()
        existing.forEach { o ->
            arr.put(
                JSONObject()
                    .put("number", o.number)
                    .put("productId", o.productId)
                    .put("productName", o.productName)
                    .put("price", o.price)
                    .put("quantity", o.quantity)
                    .put("name", o.name)
                    .put("phone", o.phone)
                    .put("city", o.city)
                    .put("address", o.address)
                    .put("notes", o.notes)
                    .put("createdAt", o.createdAt)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }

    fun newNumber(): String =
        "ORD-" + SimpleDateFormat("yyMMdd-HHmmss", Locale.US).format(Date())

    /** Opens WhatsApp with the order pre-filled, so the merchant receives it instantly. */
    fun shareOnWhatsApp(context: Context, order: Order, merchantNumber: String) {
        val text = buildString {
            appendLine("طلب جديد من التطبيق")
            appendLine("رقم الطلب: ${order.number}")
            appendLine("المنتج: ${order.productName}")
            appendLine("الكمية: ${order.quantity}")
            appendLine("المجموع: ${order.total} درهم")
            appendLine("الاسم: ${order.name}")
            appendLine("الهاتف: ${order.phone}")
            appendLine("المدينة: ${order.city}")
            appendLine("العنوان: ${order.address}")
            if (order.notes.isNotBlank()) appendLine("ملاحظات: ${order.notes}")
            append("الدفع: عند الاستلام")
        }
        val digits = merchantNumber.filter { it.isDigit() }
        val url = "https://wa.me/$digits?text=" + Uri.encode(text)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
