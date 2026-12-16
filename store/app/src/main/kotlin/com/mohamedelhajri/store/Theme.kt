package com.mohamedelhajri.store

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Brand palette: deep green commerce identity, warm sand accents.
val BrandGreen = Color(0xFF0F7B5F)
val BrandGreenDark = Color(0xFF0A5541)
val BrandMint = Color(0xFFE9F7F1)
val BrandSand = Color(0xFFF6F7FB)
val BrandInk = Color(0xFF141B28)
val BrandMuted = Color(0xFF7B8698)
val BrandLine = Color(0xFFE4E9F2)
val BrandAmber = Color(0xFFE0A623)

/**
 * Product thumbnail without network images: a deterministic gradient tile
 * with the product initial. Keeps the APK small and fully offline, and makes
 * the placeholder obviously a placeholder until real photos are added.
 */
@Composable
fun ProductThumb(
    label: String,
    seed: String,
    modifier: Modifier = Modifier,
    corner: Int = 14
) {
    val palette = listOf(
        Color(0xFFBFE3D6) to Color(0xFF7FC6AC),
        Color(0xFFD9DDF5) to Color(0xFF9AA6DE),
        Color(0xFFF6E2C3) to Color(0xFFE3BF84),
        Color(0xFFF3D6DC) to Color(0xFFDDA6B2),
        Color(0xFFD6E7F5) to Color(0xFF93BCDE)
    )
    val pair = palette[Math.floorMod(seed.hashCode(), palette.size)]
    val initial = label.trim().firstOrNull()?.toString() ?: "•"
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner.dp))
            .background(Brush.linearGradient(listOf(pair.first, pair.second))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initial,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 26.sp,
            fontWeight = FontWeight.Black
        )
    }
}

/** Section title with an optional trailing action pill. */
@Composable
fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = BrandInk, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(
                action,
                color = BrandGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(BrandMint)
                    .clickable { onAction() }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
