package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.contracts.AppLanguage
import com.example.contracts.BadgeTone
import com.example.contracts.DataState
import com.example.contracts.DemoNetworkState
import com.example.contracts.DisplayCurrency
import com.example.contracts.FreshnessMeta
import com.example.contracts.FreshnessState
import com.example.contracts.MetricValue
import com.example.contracts.RiskSignal
import com.example.contracts.SignalBadge
import com.example.i18n.ThreadicaStrings
import com.example.ui.state.BannerAlert
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.MetricCompactStyle
import com.example.ui.theme.MetricNumberStyle
import com.example.ui.theme.ThreadicaTheme

@Composable
fun SignalPill(
    text: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    val ext = ThreadicaTheme.colors
    val (bg, fg, borderCol) = when (tone) {
        BadgeTone.OPPORTUNITY -> Triple(ext.opportunitySubtle, ext.opportunity, ext.opportunity.copy(alpha = 0.22f))
        BadgeTone.MOMENTUM -> Triple(ext.momentumSubtle, ext.momentum, ext.momentum.copy(alpha = 0.22f))
        BadgeTone.RISK -> Triple(ext.riskSubtle, ext.risk, ext.risk.copy(alpha = 0.25f))
        BadgeTone.NEUTRAL -> Triple(ext.surfaceSubtle, ext.inkMuted, ext.border)
    }
    Surface(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.8.dp, borderCol)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(13.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SignalBadgeChip(
    badge: SignalBadge,
    lang: AppLanguage,
    onClick: (() -> Unit)? = null
) {
    val icon = when (badge.tone) {
        BadgeTone.OPPORTUNITY -> Icons.AutoMirrored.Outlined.TrendingUp
        BadgeTone.MOMENTUM -> Icons.Outlined.Schedule
        BadgeTone.RISK -> Icons.Outlined.WarningAmber
        BadgeTone.NEUTRAL -> Icons.Outlined.Info
    }
    SignalPill(
        text = ThreadicaStrings.t(lang, badge.textVi, badge.textEn),
        tone = badge.tone,
        icon = icon,
        onClick = onClick
    )
}

@Composable
fun FreshnessPill(freshness: FreshnessMeta, lang: AppLanguage, modifier: Modifier = Modifier) {
    val ext = ThreadicaTheme.colors
    val (dotColor, tone) = when (freshness.state) {
        FreshnessState.FRESH -> ext.opportunity to BadgeTone.OPPORTUNITY
        FreshnessState.PARTIAL -> ext.momentum to BadgeTone.MOMENTUM
        FreshnessState.STALE -> ext.risk to BadgeTone.RISK
    }
    val label = "${ThreadicaStrings.freshnessLabel(lang, freshness.state)} • ${freshness.asOf}"
    Surface(
        modifier = modifier,
        color = when (tone) {
            BadgeTone.OPPORTUNITY -> ext.opportunitySubtle
            BadgeTone.MOMENTUM -> ext.momentumSubtle
            BadgeTone.RISK -> ext.riskSubtle
            BadgeTone.NEUTRAL -> ext.surfaceSubtle
        },
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.8.dp, dotColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = CodeMetaStyle,
                color = dotColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EvidenceMetricTile(
    metric: MetricValue,
    lang: AppLanguage,
    currency: DisplayCurrency,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val ext = ThreadicaTheme.colors
    val valueStr = ThreadicaStrings.formatMetricValue(metric, lang, currency)
    val label = ThreadicaStrings.t(lang, metric.labelVi, metric.labelEn)
    val sourceLabel = ThreadicaStrings.sourceClassLabel(lang, metric.sourceClass)
    val stateHint = ThreadicaStrings.dataStateHint(lang, metric.state)
    val accentColor = when {
        metric.state != DataState.AVAILABLE -> ext.momentum
        metric.directionPositive == true -> ext.opportunity
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = ext.surfaceSubtle,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 11.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(accentColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = valueStr,
                    style = MetricNumberStyle,
                    color = when {
                        metric.state != DataState.AVAILABLE -> ext.inkMuted
                        metric.directionPositive == true -> ext.opportunity
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (metric.state == DataState.AVAILABLE && metric.directionPositive == true) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                        contentDescription = null,
                        tint = ext.opportunity,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Surface(
                color = if (stateHint != null) ext.momentumSubtle else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = if (stateHint != null) {
                        if (metric.state == DataState.INSUFFICIENT_HISTORY) {
                            ThreadicaStrings.t(lang, "<2 bản chụp", "<2 snaps")
                        } else {
                            ThreadicaStrings.t(lang, "Thiếu DL", "Missing")
                        }
                    } else sourceLabel,
                    style = CodeMetaStyle,
                    color = if (stateHint != null) ext.momentum else ext.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun ScoreGaugeBadge(
    score: Int?,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    val trackColor = ext.surfaceSubtle
    val activeColor = when {
        score == null -> ext.inkMuted
        score >= 82 -> ext.opportunity
        score >= 70 -> MaterialTheme.colorScheme.primary
        else -> ext.momentum
    }
    val sweep = ((score ?: 0).coerceIn(0, 100) / 100f) * 360f

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeW = 4.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            if (score != null) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = score?.toString() ?: "—",
            style = MetricCompactStyle,
            color = activeColor
        )
    }
}

@Composable
fun RiskCautionCard(risk: RiskSignal, lang: AppLanguage, modifier: Modifier = Modifier) {
    val ext = ThreadicaTheme.colors
    val isCaution = risk.level == "CAUTION"
    val bg = if (isCaution) ext.riskSubtle else ext.surfaceSubtle.copy(alpha = 0.7f)
    val fg = if (isCaution) ext.risk else ext.inkMuted
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isCaution) ext.risk.copy(alpha = 0.35f) else ext.border)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = fg.copy(alpha = 0.12f),
                shape = CircleShape,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isCaution) Icons.Outlined.WarningAmber else Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (isCaution) {
                        ThreadicaStrings.t(lang, "Cảnh báo tín hiệu nhãn hiệu (không phải kết luận pháp lý)", "Trademark caution signal (not a legal verdict)")
                    } else {
                        ThreadicaStrings.t(lang, "Kiểm tra tín hiệu nhãn hiệu", "Trademark signal watch")
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = fg
                )
                Text(
                    text = ThreadicaStrings.t(lang, risk.summaryVi, risk.summaryEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${risk.source} • ${risk.asOf}",
                    style = CodeMetaStyle,
                    color = ext.inkMuted
                )
            }
        }
    }
}

@Composable
fun StateBannerCard(
    banner: BannerAlert,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val ext = ThreadicaTheme.colors
    val (bg, fg, icon) = when {
        banner.isRestricted -> Triple(ext.riskSubtle, ext.risk, Icons.Outlined.Lock)
        banner.isOffline -> Triple(ext.surfaceSubtle, MaterialTheme.colorScheme.onSurface, Icons.Outlined.CloudOff)
        else -> Triple(ext.momentumSubtle, ext.momentum, Icons.Outlined.WarningAmber)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            Text(
                text = banner.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (actionLabel != null && onAction != null) {
                OutlinedButton(onClick = onAction) {
                    Text(actionLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun SkeletonCardPlaceholder(modifier: Modifier = Modifier) {
    val ext = ThreadicaTheme.colors
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            ext.surfaceSubtle,
            ext.surfaceSubtle.copy(alpha = 0.45f),
            ext.surfaceSubtle
        ),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 260f, 180f)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(shimmerBrush)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerBrush)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(shimmerBrush)
                    )
                }
            }
        }
    }
}

@Composable
fun ErrorStateCard(
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ext.riskSubtle,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.risk.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = ext.risk.copy(alpha = 0.14f), shape = CircleShape, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = ext.risk, modifier = Modifier.size(26.dp))
                }
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).testTag("retry_button")
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(retryLabel)
            }
        }
    }
}

@Composable
fun DemoWaterMarkBadge(
    roleLabel: String,
    networkState: DemoNetworkState = DemoNetworkState.NORMAL,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    val dotColor = when (networkState) {
        DemoNetworkState.NORMAL -> ext.opportunity
        DemoNetworkState.PARTIAL, DemoNetworkState.STALE, DemoNetworkState.LOADING -> ext.momentum
        DemoNetworkState.ERROR, DemoNetworkState.RESTRICTED -> ext.risk
        DemoNetworkState.EMPTY, DemoNetworkState.OFFLINE -> ext.inkMuted
    }
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("demo_controls_trigger"),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = "DEMO • $roleLabel",
                style = CodeMetaStyle,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ThreadicaFilterGroupCard(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = ThreadicaTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ext.surfaceSubtle.copy(alpha = 0.5f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                trailing?.invoke()
            }
            content()
        }
    }
}

@Composable
fun ThreadicaFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCheckWhenSelected: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val ext = ThreadicaTheme.colors
    Surface(
        color = if (selected) ext.primarySubtle else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.primary else ext.inkMuted,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.border
        ),
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (selected && showCheckWhenSelected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ThreadicaCompactInputBox(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number
) {
    val ext = ThreadicaTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ext.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.inkMuted.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = ext.border,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
