package com.mohamedelhajri.store

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Product card used in every grid and row. */
@Composable
fun ProductCard(product: Product, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, BrandLine, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        ProductThumb(
            label = product.name,
            seed = product.id,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            product.name,
            color = BrandInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${product.price}",
                color = BrandGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.width(3.dp))
            Text("درهم", color = BrandGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            if (product.oldPrice > product.price) {
                Text(
                    "${product.oldPrice}",
                    color = BrandMuted,
                    fontSize = 10.sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("★ ${product.rating}", color = BrandAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Text("${product.sold} مبيع", color = BrandMuted, fontSize = 9.sp)
        }
    }
}

/** Compact horizontal card for the "new arrivals" rail. */
@Composable
fun ProductRowCard(product: Product, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(132.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, BrandLine, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        ProductThumb(
            label = product.name,
            seed = product.id,
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        )
        Spacer(Modifier.height(7.dp))
        Text(
            product.name,
            color = BrandInk,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.sp
        )
        Spacer(Modifier.height(5.dp))
        Text(
            "${product.price} درهم",
            color = BrandGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black
        )
    }
}

/** Category chip with emoji icon. */
@Composable
fun CategoryChip(category: Category, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (selected) BrandGreen else Color.White)
                .border(1.dp, if (selected) BrandGreen else BrandLine, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(category.icon, fontSize = 22.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            category.name,
            color = if (selected) BrandGreen else BrandInk,
            fontSize = 9.5.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
            maxLines = 2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 12.sp
        )
    }
}

/** Small rounded label. */
@Composable
fun Pill(text: String, bg: Color = BrandMint, fg: Color = BrandGreen) {
    Text(
        text,
        color = fg,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    )
}

/** Two-column product grid rendered inside a LazyColumn. */
fun LazyListScope.productGrid(items: List<Product>, onOpen: (Product) -> Unit) {
    items(items.chunked(2)) { row ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            row.forEach { p ->
                ProductCard(
                    product = p,
                    onClick = { onOpen(p) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

/** Horizontal rail of product cards. */
@Composable
fun ProductRail(items: List<Product>, onOpen: (Product) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items) { p -> ProductRowCard(p) { onOpen(p) } }
    }
}

@Composable
fun EmptyState(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = BrandInk, fontSize = 14.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = BrandMuted, fontSize = 12.sp)
    }
}

fun LazyListScope.categoryHeaderRow(
    catalog: Catalog,
    selected: String,
    onSelect: (String) -> Unit
) {
    item {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(catalog.categories) { c ->
                CategoryChip(c, c.id == selected) { onSelect(c.id) }
            }
        }
    }
}

fun LazyListScope.spacer(height: Int) {
    item { Spacer(Modifier.height(height.dp)) }
}
