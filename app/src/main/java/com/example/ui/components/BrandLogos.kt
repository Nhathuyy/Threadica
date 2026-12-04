package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contracts.Marketplace
import com.example.contracts.TrendSource

@Composable
fun MarketplaceLogoMark(
    marketplace: Marketplace,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    when (marketplace) {
        Marketplace.ETSY -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFFF1641E))
            ) {
                Text(
                    text = "E",
                    color = Color.White,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.62f).sp,
                    lineHeight = (size.value * 0.65f).sp
                )
            }
        }
        Marketplace.TIKTOK -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFF0E1015))
            ) {
                Canvas(modifier = Modifier.size(size * 0.72f)) {
                    val w = this.size.width
                    val h = this.size.height
                    // Cyan offset music note
                    drawCircle(
                        color = Color(0xFF25F4EE),
                        radius = w * 0.21f,
                        center = Offset(w * 0.34f, h * 0.72f)
                    )
                    drawLine(
                        color = Color(0xFF25F4EE),
                        start = Offset(w * 0.49f, h * 0.72f),
                        end = Offset(w * 0.49f, h * 0.16f),
                        strokeWidth = w * 0.14f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF25F4EE),
                        start = Offset(w * 0.49f, h * 0.19f),
                        end = Offset(w * 0.78f, h * 0.34f),
                        strokeWidth = w * 0.14f,
                        cap = StrokeCap.Round
                    )
                    // Magenta/Red foreground note
                    drawCircle(
                        color = Color(0xFFFE2C55),
                        radius = w * 0.20f,
                        center = Offset(w * 0.41f, h * 0.75f)
                    )
                    drawLine(
                        color = Color(0xFFFE2C55),
                        start = Offset(w * 0.56f, h * 0.75f),
                        end = Offset(w * 0.56f, h * 0.21f),
                        strokeWidth = w * 0.13f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFE2C55),
                        start = Offset(w * 0.56f, h * 0.24f),
                        end = Offset(w * 0.84f, h * 0.38f),
                        strokeWidth = w * 0.13f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        Marketplace.EBAY -> {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(5.dp),
                border = BorderStroke(0.6.dp, Color(0xFFD6DBE4)),
                modifier = modifier.size(size)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "e",
                            color = Color(0xFFE53238),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (size.value * 0.48f).sp
                        )
                        Text(
                            text = "b",
                            color = Color(0xFF0064D2),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (size.value * 0.42f).sp
                        )
                    }
                }
            }
        }
        Marketplace.AMAZON -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFF232F3E))
            ) {
                Canvas(modifier = Modifier.size(size * 0.78f)) {
                    val w = this.size.width
                    val h = this.size.height
                    // Signature orange smile arc
                    val arcPath = Path().apply {
                        moveTo(w * 0.14f, h * 0.64f)
                        quadraticTo(w * 0.50f, h * 0.88f, w * 0.84f, h * 0.62f)
                    }
                    drawPath(
                        path = arcPath,
                        color = Color(0xFFFF9900),
                        style = Stroke(width = w * 0.13f, cap = StrokeCap.Round)
                    )
                    // Arrow tip
                    drawLine(
                        color = Color(0xFFFF9900),
                        start = Offset(w * 0.74f, h * 0.57f),
                        end = Offset(w * 0.86f, h * 0.62f),
                        strokeWidth = w * 0.11f,
                        cap = StrokeCap.Round
                    )
                }
                Text(
                    text = "a",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.54f).sp,
                    modifier = Modifier.padding(bottom = (size.value * 0.14f).dp)
                )
            }
        }
    }
}

@Composable
fun MarketplaceLogoBadge(
    marketplace: Marketplace,
    modifier: Modifier = Modifier,
    countLabel: String? = null,
    darkOverlay: Boolean = true,
    compact: Boolean = false
) {
    val bgColor = if (darkOverlay) Color(0xCC111318) else MaterialTheme.colorScheme.surface
    val textColor = if (darkOverlay) Color.White else MaterialTheme.colorScheme.onSurface
    val borderColor = when (marketplace) {
        Marketplace.ETSY -> Color(0xFFF1641E).copy(alpha = 0.55f)
        Marketplace.TIKTOK -> Color(0xFF25F4EE).copy(alpha = 0.50f)
        Marketplace.EBAY -> Color(0xFF0064D2).copy(alpha = 0.55f)
        Marketplace.AMAZON -> Color(0xFFFF9900).copy(alpha = 0.55f)
    }

    val name = when {
        compact && marketplace == Marketplace.TIKTOK -> "TikTok"
        marketplace == Marketplace.TIKTOK -> "TikTok"
        else -> marketplace.displayName
    }
    val finalText = if (countLabel != null) "$name $countLabel" else name

    Surface(
        color = bgColor,
        contentColor = textColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.9.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 3.5.dp else 4.5.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            MarketplaceLogoMark(
                marketplace = marketplace,
                size = if (compact) 15.dp else 17.dp
            )
            Text(
                text = finalText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TrendSourceLogoMark(
    source: TrendSource,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    when (source) {
        TrendSource.GOOGLE -> {
            Surface(
                color = Color.White,
                shape = CircleShape,
                modifier = modifier.size(size)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(size * 0.72f)) {
                        val strokeW = this.size.width * 0.24f
                        val inset = strokeW / 2f
                        val arcSize = Size(this.size.width - strokeW, this.size.height - strokeW)
                        drawArc(Color(0xFFEA4335), -145f, 95f, false, Offset(inset, inset), arcSize, style = Stroke(strokeW))
                        drawArc(Color(0xFFFBBC05), 145f, 70f, false, Offset(inset, inset), arcSize, style = Stroke(strokeW))
                        drawArc(Color(0xFF34A853), 45f, 100f, false, Offset(inset, inset), arcSize, style = Stroke(strokeW))
                        drawArc(Color(0xFF4285F4), -15f, 65f, false, Offset(inset, inset), arcSize, style = Stroke(strokeW))
                        drawLine(
                            color = Color(0xFF4285F4),
                            start = Offset(this.size.width * 0.52f, this.size.height * 0.50f),
                            end = Offset(this.size.width * 0.90f, this.size.height * 0.50f),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
        TrendSource.X -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(Color(0xFF0F1419))
            ) {
                Text(
                    text = "𝕏",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.62f).sp
                )
            }
        }
        TrendSource.NEWS -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(Color(0xFF4F46E5))
            ) {
                Text(
                    text = "N",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.56f).sp
                )
            }
        }
        TrendSource.SEASON -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(Color(0xFFF59E0B))
            ) {
                Text(
                    text = "Q4",
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.44f).sp
                )
            }
        }
    }
}

@Composable
fun TrendSourceBadge(
    sources: List<TrendSource>,
    modifier: Modifier = Modifier,
    darkOverlay: Boolean = true
) {
    val label = when {
        TrendSource.GOOGLE in sources && TrendSource.X in sources -> "Google + X"
        TrendSource.GOOGLE in sources -> "Google Trends"
        TrendSource.X in sources -> "X Viral"
        TrendSource.SEASON in sources -> "Seasonal"
        else -> "News"
    }
    val bg = if (darkOverlay) Color(0xD923264A) else Color(0xFFEEF0FF)
    val fg = if (darkOverlay) Color(0xFFC7D2FE) else Color(0xFF4338CA)
    val borderCol = if (darkOverlay) Color(0xFF818CF8).copy(alpha = 0.55f) else Color(0xFF6366F1).copy(alpha = 0.35f)

    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.9.dp, borderCol),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            sources.take(2).forEach { src ->
                TrendSourceLogoMark(source = src, size = 15.dp)
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1
            )
        }
    }
}
