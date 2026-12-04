package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GarageBlueBorder
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageEmerald
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageGreenBorder
import com.example.ui.theme.GarageIndigo
import com.example.ui.theme.GarageMonoPlateStyle
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageOrange
import com.example.ui.theme.GarageOrangeBorder
import com.example.ui.theme.GarageRedBorder
import com.example.ui.theme.GarageSkyBlue
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftGreen
import com.example.ui.theme.GarageSoftOrange
import com.example.ui.theme.GarageSoftRed
import com.example.ui.theme.GarageSoftViolet
import com.example.ui.theme.GarageSuccess
import com.example.ui.theme.GarageSunsetOrange
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageSurfaceLow
import com.example.ui.theme.GarageTeal
import com.example.ui.theme.GarageTextPrimary
import com.example.ui.theme.GarageTextSecondary
import com.example.ui.theme.GarageViolet
import com.example.ui.theme.GarageVioletBorder
import com.example.ui.theme.GarageWarningText

@Composable
fun GarageLogoMark(
    size: Dp = 44.dp,
    showStatusDot: Boolean = true,
    modifier: Modifier = Modifier
) {
    val gradient = Brush.linearGradient(
        colors = listOf(GarageNavy, GarageIndigo, GarageElectricBlue)
    )
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.28f))
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.TwoWheeler,
                contentDescription = "GarageOS Logo",
                tint = Color.White,
                modifier = Modifier.size(size * 0.54f)
            )
        }
        if (showStatusDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(size * 0.25f)
                    .clip(CircleShape)
                    .background(GarageSunsetOrange)
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
fun GarageCard(
    modifier: Modifier = Modifier,
    containerColor: Color = GarageSurface,
    borderColor: Color = GarageBorder,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    accentStripeColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        if (accentStripeColor != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        if (size.width > 0f && size.height > 0f) {
                            drawRect(
                                color = accentStripeColor,
                                topLeft = Offset.Zero,
                                size = Size(5.dp.toPx(), size.height)
                            )
                        }
                    }
                    .padding(start = 5.dp)
                    .padding(contentPadding),
                content = content
            )
        } else {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

/**
 * Authentic Indian two-wheeler HSRP-inspired registration plate badge
 * with cobalt IND strip + crisp JetBrains Mono uppercase text.
 */
@Composable
fun RegPlateBadge(
    regNumber: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(28.dp),
        shape = RoundedCornerShape(9.dp),
        color = GarageSoftBlue,
        border = BorderStroke(1.dp, GarageBlueBorder)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(28.dp)
                    .background(GarageElectricBlue)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "IND",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.3.sp
                    ),
                    color = Color.White
                )
            }
            Text(
                text = regNumber.uppercase(),
                style = GarageMonoPlateStyle,
                color = GarageNavy,
                modifier = Modifier.padding(horizontal = 9.dp),
                maxLines = 1
            )
        }
    }
}

enum class PillStyle {
    INFO, SUCCESS, WARNING, ERROR, NEUTRAL, VIOLET
}

@Composable
fun StatusPill(
    text: String,
    style: PillStyle = PillStyle.INFO,
    showDot: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (bg, fg, border) = when (style) {
        PillStyle.INFO -> Triple(GarageSoftBlue, GarageElectricBlue, GarageBlueBorder)
        PillStyle.SUCCESS -> Triple(GarageSoftGreen, GarageSuccess, GarageGreenBorder)
        PillStyle.WARNING -> Triple(GarageSoftOrange, GarageWarningText, GarageOrangeBorder)
        PillStyle.ERROR -> Triple(GarageSoftRed, GarageError, GarageRedBorder)
        PillStyle.VIOLET -> Triple(GarageSoftViolet, GarageViolet, GarageVioletBorder)
        PillStyle.NEUTRAL -> Triple(GarageSurfaceLow, GarageTextSecondary, GarageBorder)
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(0.8.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.5.dp)
                        .clip(CircleShape)
                        .background(fg)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GarageSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_input"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = GarageTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = GarageElectricBlue,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = GarageTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = GarageSurface,
            unfocusedContainerColor = GarageSurface,
            focusedBorderColor = GarageElectricBlue,
            unfocusedBorderColor = GarageBorder,
            focusedTextColor = GarageTextPrimary,
            unfocusedTextColor = GarageTextPrimary
        )
    )
}

@Composable
fun GarageFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    required: Boolean = false,
    helperText: String? = null,
    errorText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    leadingIcon: ImageVector? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String = ""
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = GarageTextPrimary
            )
            if (required) {
                Text(
                    text = " *",
                    style = MaterialTheme.typography.labelLarge,
                    color = GarageError
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GarageTextSecondary.copy(alpha = 0.75f)
                )
            },
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = GarageElectricBlue,
                        modifier = Modifier.size(19.dp)
                    )
                }
            },
            singleLine = singleLine,
            minLines = minLines,
            isError = errorText != null,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GarageSurface,
                unfocusedContainerColor = GarageSurface,
                focusedBorderColor = GarageElectricBlue,
                unfocusedBorderColor = GarageBorder,
                errorBorderColor = GarageError,
                focusedTextColor = GarageTextPrimary,
                unfocusedTextColor = GarageTextPrimary
            )
        )
        if (errorText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = GarageError
            )
        } else if (helperText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = GarageTextSecondary
            )
        }
    }
}

@Composable
fun GarageTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (onBack != null) {
                Surface(
                    shape = CircleShape,
                    color = GarageSoftBlue,
                    border = BorderStroke(1.dp, GarageBlueBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                            tint = GarageElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = GarageNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = GarageTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingContent()
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(GarageElectricBlue, GarageOrange))
                    )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GarageNavy
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                shape = CircleShape,
                color = GarageSoftBlue,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onActionClick)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = GarageElectricBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else if (actionLabel != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.bodySmall,
                color = GarageTextSecondary
            )
        }
    }
}

/**
 * Vibrant jewel-toned gradient initials avatars for customers & authorized users.
 */
@Composable
fun InitialsAvatar(
    initials: String,
    indexSeed: Int = 0,
    size: Dp = 44.dp
) {
    val gradients = listOf(
        listOf(GarageElectricBlue, GarageIndigo),
        listOf(GarageSunsetOrange, GarageOrange),
        listOf(GarageEmerald, GarageTeal),
        listOf(GarageViolet, Color(0xFF9333EA)),
        listOf(GarageError, Color(0xFFF43F5E)),
        listOf(GarageSkyBlue, GarageElectricBlue)
    )
    val colors = gradients[kotlin.math.abs(indexSeed) % gradients.size]
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials.take(2).uppercase(),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(listOf(GarageSoftBlue, GarageSoftViolet))
                )
                .border(1.dp, GarageBlueBorder, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GarageElectricBlue,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = GarageNavy
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = GarageTextSecondary
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GarageElectricBlue)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun StickyFormActions(
    cancelLabel: String = "Cancel",
    saveLabel: String,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    saveColor: Color = GarageElectricBlue,
    saveContentColor: Color = Color.White,
    saveTestTag: String = "save_button"
) {
    Surface(
        color = GarageSurface,
        border = BorderStroke(1.dp, GarageBorder),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(0.38f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GarageBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GarageNavy)
            ) {
                Text(cancelLabel, style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onSave,
                enabled = saveEnabled,
                modifier = Modifier
                    .weight(0.62f)
                    .height(50.dp)
                    .testTag(saveTestTag),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = saveColor,
                    contentColor = saveContentColor
                )
            ) {
                Text(saveLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String = "Confirm",
    isDestructive: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GarageSurface,
        title = {
            Text(title, style = MaterialTheme.typography.titleLarge, color = GarageNavy)
        },
        text = {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = GarageTextSecondary)
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = GarageTextSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) GarageError else GarageElectricBlue
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(confirmLabel)
            }
        }
    )
}

data class BarChartPoint(
    val label: String,
    val valuePaise: Long,
    val highlight: Boolean = false
)

/**
 * Multi-tone gradient revenue bar chart with active orange-sunset highlight
 * and cobalt-to-violet gradient bars for historical periods.
 */
@Composable
fun RevenueBarChart(
    points: List<BarChartPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return
    val maxVal = (points.maxOfOrNull { it.valuePaise } ?: 1L).coerceAtLeast(1L)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
        ) {
            val count = points.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.50f).coerceAtMost(38.dp.toPx())
            val maxBarHeight = size.height - 14.dp.toPx()

            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
                val y = size.height - (maxBarHeight * fraction)
                drawLine(
                    color = Color(0xFFE2E8F0),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            points.forEachIndexed { idx, pt ->
                val ratio = (pt.valuePaise.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barHeight = (maxBarHeight * ratio).coerceAtLeast(if (pt.valuePaise > 0) 8.dp.toPx() else 3.dp.toPx())
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight
                val brush = if (pt.highlight) {
                    Brush.verticalGradient(
                        colors = listOf(GarageSunsetOrange, GarageOrange),
                        startY = top,
                        endY = size.height
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(GarageElectricBlue, GarageViolet),
                        startY = top,
                        endY = size.height
                    )
                }
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (pt.highlight) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (pt.highlight) GarageSunsetOrange else GarageTextSecondary
                )
            }
        }
    }
}
