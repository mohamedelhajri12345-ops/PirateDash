package com.mohamedelhajri.store

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ------------------------------------------------------------------ */
/* Home                                                                */
/* ------------------------------------------------------------------ */
@Composable
fun HomeScreen(catalog: Catalog, onOpen: (Product) -> Unit, onSeeAll: () -> Unit) {
    var selected by remember { mutableStateOf("all") }
    val visible = remember(selected) { catalog.byCategory(selected) }
    val newest = remember { catalog.products.take(10) }
    val featured = remember { catalog.products.sortedByDescending { it.sold }.take(6) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            HeaderBar(catalog.store.name, "المغرب")
        }
        spacer(10)
        categoryHeaderRow(catalog, selected) { selected = it }
        spacer(14)
        item {
            Column(Modifier.padding(horizontal = 14.dp)) {
                SectionHeader("وصل حديثاً", "عرض المزيد", onSeeAll)
            }
        }
        item {
            Spacer(Modifier.height(10.dp))
            ProductRail(newest, onOpen)
        }
        spacer(16)
        item {
            Column(Modifier.padding(horizontal = 14.dp)) {
                SectionHeader("منتجات مميزة", "عرض المزيد", onSeeAll)
            }
        }
        spacer(8)
        productGrid(featured, onOpen)
        spacer(14)
        item {
            Column(Modifier.padding(horizontal = 14.dp)) {
                SectionHeader(
                    if (selected == "all") "كل المنتجات" else catalog.categories.firstOrNull { it.id == selected }?.name ?: "",
                    null,
                    null
                )
            }
        }
        spacer(6)
        productGrid(visible, onOpen)
    }
}

@Composable
fun HeaderBar(storeName: String, country: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrandGreen)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(storeName, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text("🇲🇦", fontSize = 12.sp)
                Spacer(Modifier.width(5.dp))
                Text(country, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.16f))
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Text("🔍", fontSize = 12.sp)
            Spacer(Modifier.width(8.dp))
            Text("ابحث عن منتج أو قسم…", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
        }
    }
}

/* ------------------------------------------------------------------ */
/* Categories                                                          */
/* ------------------------------------------------------------------ */
@Composable
fun CategoriesScreen(catalog: Catalog, onOpenCategory: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
    ) {
        ScreenTitle("التصنيفات")
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(catalog.categories) { c ->
                val count = catalog.products.count { it.category == c.id }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, BrandLine, RoundedCornerShape(16.dp))
                        .clickable { onOpenCategory(c.id) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrandMint),
                        contentAlignment = Alignment.Center
                    ) { Text(c.icon, fontSize = 20.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(c.name, color = BrandInk, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                        Text("$count منتج", color = BrandMuted, fontSize = 11.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("‹", color = BrandMuted, fontSize = 20.sp)
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Explore (search)                                                    */
/* ------------------------------------------------------------------ */
@Composable
fun ExploreScreen(catalog: Catalog, onOpen: (Product) -> Unit) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { catalog.search(query) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
    ) {
        ScreenTitle("استكشف")
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("اكتب اسم المنتج", fontSize = 12.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = BrandGreen,
                unfocusedIndicatorColor = BrandLine
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        )
        Spacer(Modifier.height(10.dp))
        if (query.isBlank()) {
            EmptyState("ابحث في ${catalog.products.size} منتج", "اكتب كلمة واحدة على الأقل")
        } else if (results.isEmpty()) {
            EmptyState("ما لقيناش نتائج", "جرب كلمة أخرى")
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 20.dp)) {
                productGrid(results, onOpen)
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Orders                                                              */
/* ------------------------------------------------------------------ */
@Composable
fun OrdersScreen(orders: List<Order>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
    ) {
        ScreenTitle("الطلبات")
        if (orders.isEmpty()) {
            EmptyState("ما عندك حتى طلب", "الطلبات اللي كتدير غادي تبان هنا")
        } else {
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(orders) { o ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, BrandLine, RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(o.number, color = BrandMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Pill("الدفع عند الاستلام")
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(o.productName, color = BrandInk, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(4.dp))
                        Text("${o.quantity} × ${o.price} = ${o.total} درهم", color = BrandGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("${o.name} · ${o.phone}", color = BrandMuted, fontSize = 11.sp)
                        Text("${o.city} · ${o.address}", color = BrandMuted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* More                                                                */
/* ------------------------------------------------------------------ */
@Composable
fun MoreScreen(catalog: Catalog, ordersCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
            .verticalScroll(rememberScrollState())
    ) {
        ScreenTitle("المزيد")
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoCard("المتجر", catalog.store.name)
            InfoCard("العملة", "الدرهم المغربي")
            InfoCard("طريقة الدفع", if (catalog.store.cod) "الدفع عند الاستلام" else "دفع إلكتروني")
            InfoCard("التوصيل", "24 إلى 48 ساعة داخل المغرب")
            InfoCard("عدد الطلبات", "$ordersCount")
            InfoCard("واتساب", catalog.store.whatsapp)
            Spacer(Modifier.height(6.dp))
            Text(
                "الإصدار 1.0.0 · الكتالوج محلي ويعمل بلا إنترنت",
                color = BrandMuted,
                fontSize = 10.5.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
fun InfoCard(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, BrandLine, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = BrandMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text(value, color = BrandInk, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun ScreenTitle(text: String) {
    Text(
        text,
        color = BrandInk,
        fontSize = 18.sp,
        fontWeight = FontWeight.Black,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    )
}
