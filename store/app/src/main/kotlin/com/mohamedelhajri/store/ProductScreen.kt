package com.mohamedelhajri.store

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Product page = landing page: gallery, price block, bullets, description
 * and the cash-on-delivery form. Submitting saves the order locally and
 * offers to forward it to the merchant on WhatsApp.
 */
@Composable
fun ProductScreen(
    product: Product,
    merchantWhatsApp: String,
    onBack: () -> Unit,
    onOrderPlaced: (Order) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var quantity by remember { mutableIntStateOf(1) }
    var error by remember { mutableStateOf<String?>(null) }
    var placed by remember { mutableStateOf<Order?>(null) }

    fun submit() {
        val problem = when {
            name.isBlank() -> "خاصك تكتب الاسم"
            phone.filter { it.isDigit() }.length < 9 -> "رقم الهاتف ماشي صحيح"
            city.isBlank() -> "خاصك تكتب المدينة"
            address.isBlank() -> "خاصك تكتب العنوان"
            else -> null
        }
        error = problem
        if (problem != null) return

        val order = Order(
            number = OrderStore.newNumber(),
            productId = product.id,
            productName = product.name,
            price = product.price,
            quantity = quantity,
            name = name.trim(),
            phone = phone.trim(),
            city = city.trim(),
            address = address.trim(),
            notes = notes.trim(),
            createdAt = System.currentTimeMillis().toString()
        )
        OrderStore.save(context, order)
        placed = order
        onOrderPlaced(order)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
            .verticalScroll(rememberScrollState())
    ) {
        // ---- gallery ----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(BrandMint)
        ) {
            ProductThumb(
                label = product.name,
                seed = product.id,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                corner = 0
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "‹",
                    color = BrandInk,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .clickable { onBack() }
                        .padding(horizontal = 14.dp, vertical = 0.dp)
                )
                Spacer(Modifier.weight(1f))
                Pill("الدفع عند الاستلام")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(product.name, color = BrandInk, fontSize = 18.sp, fontWeight = FontWeight.Black, lineHeight = 24.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${product.price}", color = BrandGreen, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.width(4.dp))
                Text("درهم", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                if (product.oldPrice > product.price) {
                    Text(
                        "${product.oldPrice} درهم",
                        color = BrandMuted,
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("★ ${product.rating}", color = BrandAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text("${product.sold} عملية بيع", color = BrandMuted, fontSize = 11.sp)
            }

            Spacer(Modifier.height(14.dp))
            product.bullets.forEach { b ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                    Text("✓", color = BrandGreen, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(8.dp))
                    Text(b, color = BrandInk, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(product.description, color = BrandMuted, fontSize = 12.sp, lineHeight = 19.sp)

            Spacer(Modifier.height(18.dp))
            Text("أكمل طلبك", color = BrandInk, fontSize = 15.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(10.dp))

            FormField("الاسم الكامل", name) { name = it }
            FormField("رقم الهاتف", phone, KeyboardType.Phone) { phone = it }
            FormField("المدينة", city) { city = it }
            FormField("العنوان بالتفصيل", address) { address = it }
            FormField("ملاحظات (اختياري)", notes) { notes = it }

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("الكمية", color = BrandMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(12.dp))
                StepButton("−") { if (quantity > 1) quantity-- }
                Text(
                    "$quantity",
                    color = BrandInk,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                StepButton("+") { if (quantity < 20) quantity++ }
                Spacer(Modifier.weight(1f))
                Text("${product.price * quantity} درهم", color = BrandGreen, fontSize = 14.sp, fontWeight = FontWeight.Black)
            }

            error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color(0xFFCC0C29), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(14.dp))
            Text(
                "اطلب الآن · الدفع عند الاستلام",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BrandGreen)
                    .clickable { submit() }
                    .padding(vertical = 15.dp)
            )

            placed?.let { order ->
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BrandMint)
                        .padding(14.dp)
                ) {
                    Text("تسجل الطلب ${order.number}", color = BrandGreenDark, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(4.dp))
                    Text("صيفطو للمتجر فواتساب باش يتأكد", color = BrandMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "إرسال على واتساب",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandGreenDark)
                            .clickable { OrderStore.shareOnWhatsApp(context, order, merchantWhatsApp) }
                            .padding(vertical = 12.dp)
                    )
                }
            }

            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    keyboard: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit
) {
    Column(Modifier.padding(bottom = 8.dp)) {
        TextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(label, fontSize = 12.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = BrandGreen,
                unfocusedIndicatorColor = BrandLine
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BrandLine, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
        )
    }
}

@Composable
private fun StepButton(sign: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(BrandMint)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(sign, color = BrandGreen, fontSize = 16.sp, fontWeight = FontWeight.Black)
    }
}
