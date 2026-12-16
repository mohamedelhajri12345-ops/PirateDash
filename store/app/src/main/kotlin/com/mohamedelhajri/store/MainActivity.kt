package com.mohamedelhajri.store

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // The whole app is Arabic, so the layout direction is forced to RTL.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                StoreApp()
            }
        }
    }
}

private enum class Tab(val label: String, val icon: String) {
    HOME("الرئيسية", "🏠"),
    CATEGORIES("التصنيفات", "▦"),
    EXPLORE("استكشف", "🔍"),
    ORDERS("الطلبات", "📦"),
    MORE("المزيد", "☰")
}

@Composable
fun StoreApp() {
    val context = LocalContext.current
    val catalog = remember { CatalogRepository.load(context) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var openProduct by remember { mutableStateOf<Product?>(null) }
    var categoryFilter by remember { mutableStateOf("all") }
    var orders by remember { mutableStateOf(OrderStore.load(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
            .statusBarsPadding()
    ) {
        Box(Modifier.weight(1f)) {
            val product = openProduct
            if (product != null) {
                ProductScreen(
                    product = product,
                    merchantWhatsApp = catalog.store.whatsapp,
                    onBack = { openProduct = null },
                    onOrderPlaced = { orders = OrderStore.load(context) }
                )
            } else {
                when (tab) {
                    Tab.HOME -> HomeScreen(
                        catalog = catalog,
                        onOpen = { openProduct = it },
                        onSeeAll = { tab = Tab.CATEGORIES }
                    )
                    Tab.CATEGORIES -> CategoriesScreen(
                        catalog = catalog,
                        onOpenCategory = { id ->
                            categoryFilter = id
                            tab = Tab.HOME
                        }
                    )
                    Tab.EXPLORE -> ExploreScreen(catalog) { openProduct = it }
                    Tab.ORDERS -> OrdersScreen(orders)
                    Tab.MORE -> MoreScreen(catalog, orders.size)
                }
            }
        }
        BottomBar(current = tab, onSelect = { tab = it; openProduct = null })
    }
}

@Composable
private fun BottomBar(current: Tab, onSelect: (Tab) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Tab.entries.forEach { t ->
            val active = t == current
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelect(t) }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(t.icon, fontSize = 16.sp, color = if (active) BrandGreen else BrandMuted)
                Text(
                    t.label,
                    fontSize = 9.5.sp,
                    fontWeight = if (active) FontWeight.Black else FontWeight.Bold,
                    color = if (active) BrandGreen else BrandMuted
                )
            }
        }
    }
}
