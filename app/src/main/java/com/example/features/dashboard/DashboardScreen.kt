package com.example.features.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.AuthConfig
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateFormatter
import com.example.data.local.entity.UserEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageLogoMark
import com.example.ui.components.GarageSearchBar
import com.example.ui.components.GarageTopBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PillStyle
import com.example.ui.components.RegPlateBadge
import com.example.ui.components.RevenueBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBlueBorder
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageEmerald
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageGreenBorder
import com.example.ui.theme.GarageIndigo
import com.example.ui.theme.GarageMonoNumericStyle
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageNavyDark
import com.example.ui.theme.GarageOrange
import com.example.ui.theme.GarageOrangeBorder
import com.example.ui.theme.GarageRedBorder
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftGreen
import com.example.ui.theme.GarageSoftOrange
import com.example.ui.theme.GarageSoftRed
import com.example.ui.theme.GarageSoftViolet
import com.example.ui.theme.GarageSuccess
import com.example.ui.theme.GarageSunsetOrange
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageSurfaceLow
import com.example.ui.theme.GarageTextSecondary
import com.example.ui.theme.GarageViolet
import com.example.ui.theme.GarageVioletBorder
import com.example.ui.theme.GarageWarningText

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    activeUser: UserEntity?,
    allUsers: List<UserEntity>,
    onOpenGlobalSearch: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenVehicles: () -> Unit,
    onOpenServices: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenPendingInvoices: () -> Unit,
    onNewService: () -> Unit,
    onNewInvoice: () -> Unit,
    onAddCustomer: () -> Unit,
    onAddVehicle: () -> Unit,
    onOpenVehicleDetail: (Long) -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit,
    onSwitchUser: (Long) -> Unit,
    onLockApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showUserMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GarageBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GarageLogoMark(size = 40.dp, showStatusDot = true)
                        Column {
                            Text(
                                text = "GarageOS",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GarageNavy
                            )
                            Text(
                                text = state.settings.businessName,
                                style = MaterialTheme.typography.bodySmall,
                                color = GarageTextSecondary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = GarageSoftBlue,
                            border = BorderStroke(1.dp, GarageBlueBorder),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenGlobalSearch)
                                .testTag("dashboard_search_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Global search",
                                    tint = GarageElectricBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showUserMenu = true }
                                .testTag("dashboard_user_avatar")
                        ) {
                            InitialsAvatar(
                                initials = activeUser?.initials ?: "AR",
                                indexSeed = (activeUser?.id?.toInt() ?: 1) - 1,
                                size = 40.dp
                            )
                        }
                    }
                }
            }

            // Greeting Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val firstName = activeUser?.name?.substringBefore(" ") ?: "Aryan"
                        Text(
                            text = "${DateFormatter.greetingPrefix()}, $firstName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = GarageNavy
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = DateFormatter.formatFullDate(System.currentTimeMillis()),
                            style = MaterialTheme.typography.bodySmall,
                            color = GarageTextSecondary
                        )
                    }
                    StatusPill(
                        text = "${state.todayJobsCount} Jobs Today",
                        style = PillStyle.WARNING,
                        showDot = true,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenServices)
                    )
                }
            }

            // Rich Gradient Hero Revenue Card with Subtle Concentric Glow Motif
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(GarageNavyDark, GarageNavy, GarageIndigo)
                            )
                        )
                        .drawBehind {
                            if (size.width > 0f && size.height > 0f) {
                                drawCircle(
                                    color = GarageElectricBlue.copy(alpha = 0.25f),
                                    radius = size.width * 0.42f,
                                    center = Offset(size.width * 0.92f, size.height * 0.15f)
                                )
                                drawCircle(
                                    color = GarageSunsetOrange.copy(alpha = 0.14f),
                                    radius = size.width * 0.28f,
                                    center = Offset(size.width * 0.10f, size.height * 0.95f)
                                )
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.toggleRevenueHeroPeriod() }
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    val label = if (state.showTodayRevenueHero) {
                                        "Today's revenue · Tap for month"
                                    } else {
                                        "Monthly revenue (${DateFormatter.formatMonthShort(System.currentTimeMillis())}) · Tap for today"
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFFBAE6FD),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                val heroVal = if (state.showTodayRevenueHero) {
                                    state.todayRevenuePaise
                                } else {
                                    state.monthlyRevenuePaise
                                }
                                Text(
                                    text = CurrencyFormatter.formatInr(heroVal, state.settings.currencySymbol),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 32.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = Color.White
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GarageElectricBlue.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenReports)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalanceWallet,
                                        contentDescription = "Open financial reports",
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Pending payments (${state.pendingInvoicesCount})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = CurrencyFormatter.formatInr(state.pendingPaymentsPaise, state.settings.currencySymbol),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = Color(0xFFFDE047)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(listOf(GarageSunsetOrange, GarageOrange))
                                    )
                                    .clickable(onClick = onOpenPendingInvoices)
                                    .testTag("collect_pending_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "Collect",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Colorful Tinted 3-Column KPI Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardKpiTile(
                        icon = Icons.Filled.Group,
                        tileBg = GarageSoftBlue,
                        tileBorder = GarageBlueBorder,
                        iconBg = GarageElectricBlue,
                        valueColor = GarageNavy,
                        value = state.totalCustomers.toString(),
                        label = "Customers",
                        onClick = onOpenCustomers,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardKpiTile(
                        icon = Icons.Filled.TwoWheeler,
                        tileBg = GarageSoftGreen,
                        tileBorder = GarageGreenBorder,
                        iconBg = GarageEmerald,
                        valueColor = GarageSuccess,
                        value = state.totalVehicles.toString(),
                        label = "Vehicles",
                        onClick = onOpenVehicles,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardKpiTile(
                        icon = Icons.Filled.Build,
                        tileBg = GarageSoftOrange,
                        tileBorder = GarageOrangeBorder,
                        iconBg = GarageSunsetOrange,
                        valueColor = GarageWarningText,
                        value = state.todayJobsCount.toString(),
                        label = "Active jobs",
                        onClick = onOpenServices,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Colorful 2x2 Quick Actions Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Quick actions")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientActionButton(
                            icon = Icons.Filled.Build,
                            label = "New service",
                            gradientColors = listOf(GarageSunsetOrange, GarageOrange),
                            contentColor = Color.White,
                            onClick = onNewService,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_new_service")
                        )
                        GradientActionButton(
                            icon = Icons.Filled.ReceiptLong,
                            label = "New invoice",
                            gradientColors = listOf(GarageIndigo, GarageElectricBlue),
                            contentColor = Color.White,
                            onClick = onNewInvoice,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_new_invoice")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TintedActionButton(
                            icon = Icons.Filled.PersonAdd,
                            label = "Add customer",
                            containerColor = GarageSoftGreen,
                            borderColor = GarageGreenBorder,
                            accentColor = GarageSuccess,
                            onClick = onAddCustomer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_customer")
                        )
                        TintedActionButton(
                            icon = Icons.Filled.AddCircleOutline,
                            label = "Add vehicle",
                            containerColor = GarageSoftViolet,
                            borderColor = GarageVioletBorder,
                            accentColor = GarageViolet,
                            onClick = onAddVehicle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_vehicle")
                        )
                    }
                }
            }

            // Vibrant Low-Stock Alerts
            if (state.lowStockProducts.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = "Low-stock alerts",
                            actionLabel = "View all (${state.lowStockProducts.size})",
                            onActionClick = onOpenInventory
                        )
                        state.lowStockProducts.take(2).forEach { part ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = GarageSoftRed,
                                border = BorderStroke(1.dp, GarageRedBorder),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenInventory)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GarageError),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.WarningAmber,
                                            contentDescription = "Low stock warning",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = part.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF9F1239),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Only ${part.currentStock} ${part.unit} left · Reorder at ${part.lowStockThreshold}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GarageError
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = GarageError,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Colorful Multi-Tone Revenue Trend Chart
            item {
                GarageCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Revenue trend",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GarageNavy
                            )
                            Text(
                                text = "Billed revenue (${state.settings.currencySymbol})",
                                style = MaterialTheme.typography.bodySmall,
                                color = GarageTextSecondary
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(GarageSoftBlue)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            RevenueChartPeriod.entries.forEach { period ->
                                val selected = period == state.chartPeriod
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) GarageElectricBlue else Color.Transparent,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { viewModel.setChartPeriod(period) }
                                ) {
                                    Text(
                                        text = period.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (selected) Color.White else GarageElectricBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    RevenueBarChart(points = state.chartPoints)
                }
            }

            // Recent Activity Header
            item {
                SectionHeader(
                    title = "Recent activity",
                    actionLabel = "All jobs",
                    onActionClick = onOpenServices
                )
            }

            // Recent Activity Cards with Color-Coded Status Stripe
            if (state.recentActivities.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.Build,
                        title = "No workshop activity yet",
                        subtitle = "Create a service job or invoice to start tracking workshop activity."
                    )
                }
            } else {
                items(state.recentActivities, key = { it.id }) { item ->
                    val stripeColor = when {
                        item.isPaid -> GarageEmerald
                        item.isPendingPayment -> GarageError
                        else -> GarageSunsetOrange
                    }
                    GarageCard(
                        accentStripeColor = stripeColor,
                        onClick = {
                            if (item.invoiceId != null) onOpenInvoiceDetail(item.invoiceId)
                            else onOpenVehicleDetail(item.vehicleId)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GarageNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GarageTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                StatusPill(
                                    text = item.badgeText,
                                    style = when {
                                        item.isPaid -> PillStyle.SUCCESS
                                        item.isPendingPayment -> PillStyle.ERROR
                                        else -> PillStyle.WARNING
                                    },
                                    showDot = !item.isPaid && !item.isPendingPayment
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = DateFormatter.formatTime(item.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GarageTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showUserMenu) {
        AlertDialog(
            onDismissRequest = { showUserMenu = false },
            containerColor = GarageSurface,
            title = {
                Text("Workshop Session", style = MaterialTheme.typography.titleLarge, color = GarageNavy)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Signed in with authorized Gmail",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GarageTextSecondary
                    )
                    val displayUser = activeUser ?: allUsers.firstOrNull()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GarageSoftBlue,
                        border = BorderStroke(1.dp, GarageBlueBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            InitialsAvatar(initials = displayUser?.initials ?: "AR", indexSeed = 0, size = 36.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(displayUser?.name ?: "Aryan", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                Text(
                                    text = displayUser?.email?.ifBlank { AuthConfig.AUTHORIZED_EMAIL } ?: AuthConfig.AUTHORIZED_EMAIL,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GarageTextSecondary
                                )
                            }
                            StatusPill(text = "Active", style = PillStyle.SUCCESS)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showUserMenu = false }) {
                    Text("Close", color = GarageTextSecondary)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUserMenu = false
                        onLockApp()
                    }
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = GarageError)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lock GarageOS", color = GarageError)
                }
            }
        )
    }
}

@Composable
private fun DashboardKpiTile(
    icon: ImageVector,
    tileBg: Color,
    tileBorder: Color,
    iconBg: Color,
    valueColor: Color,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GarageCard(
        modifier = modifier,
        containerColor = tileBg,
        borderColor = tileBorder,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = GarageTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GradientActionButton(
    icon: ImageVector,
    label: String,
    gradientColors: List<Color>,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TintedActionButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    borderColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlobalSearchScreen(
    viewModel: DashboardViewModel,
    onBack: () -> Unit,
    onOpenVehicle: (Long) -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
    onOpenInventory: () -> Unit
) {
    val state by viewModel.globalSearchState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GarageBackground)
            .testTag("global_search_screen")
    ) {
        GarageTopBar(
            title = "Global search",
            subtitle = "Vehicles, customers, invoices & spare parts",
            onBack = onBack
        )

        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            GarageSearchBar(
                query = state.query,
                onQueryChange = viewModel::updateSearchQuery,
                placeholder = "Reg. no, name, phone, #INV, part...",
                testTag = "global_search_input"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val noResults = state.vehicles.isEmpty() && state.customers.isEmpty() &&
            state.invoices.isEmpty() && state.products.isEmpty()

        if (noResults) {
            EmptyStateView(
                icon = Icons.Filled.Search,
                title = "No matches found",
                subtitle = "Try searching by registration number (e.g. PB 10 HD 4821), customer phone, or part name."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.vehicles.isNotEmpty()) {
                    item { SectionHeader(title = "Vehicles (${state.vehicles.size})") }
                    items(state.vehicles, key = { "v_${it.id}" }) { v ->
                        GarageCard(
                            accentStripeColor = GarageElectricBlue,
                            onClick = { onOpenVehicle(v.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    RegPlateBadge(regNumber = v.registrationNumber)
                                    Text("${v.brand} ${v.model}", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    Text(v.ownerName, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GarageElectricBlue)
                            }
                        }
                    }
                }

                if (state.customers.isNotEmpty()) {
                    item { SectionHeader(title = "Customers (${state.customers.size})") }
                    items(state.customers, key = { "c_${it.id}" }) { c ->
                        GarageCard(
                            accentStripeColor = GarageEmerald,
                            onClick = { onOpenCustomer(c.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (c.localName.isNotBlank()) "${c.fullName} · ${c.localName}" else c.fullName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GarageNavy
                                    )
                                    Text(c.phone, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                                StatusPill(text = "${c.vehicleCount} Bike${if (c.vehicleCount == 1) "" else "s"}", style = PillStyle.INFO)
                            }
                        }
                    }
                }

                if (state.invoices.isNotEmpty()) {
                    item { SectionHeader(title = "Invoices (${state.invoices.size})") }
                    items(state.invoices, key = { "inv_${it.id}" }) { inv ->
                        GarageCard(
                            accentStripeColor = if (inv.paymentStatus == "PAID") GarageSuccess else GarageError,
                            onClick = { onOpenInvoice(inv.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(inv.invoiceNumber, style = GarageMonoNumericStyle, color = GarageNavy)
                                    Text("${inv.customerNameSnapshot} · ${inv.vehicleRegSnapshot}", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(CurrencyFormatter.formatInr(inv.grandTotalPaise), style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    StatusPill(
                                        text = inv.paymentStatus,
                                        style = if (inv.paymentStatus == "PAID") PillStyle.SUCCESS else PillStyle.ERROR
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.products.isNotEmpty()) {
                    item { SectionHeader(title = "Spare parts (${state.products.size})") }
                    items(state.products, key = { "p_${it.id}" }) { p ->
                        GarageCard(
                            accentStripeColor = GarageViolet,
                            onClick = onOpenInventory
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GarageSoftViolet),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Inventory2, contentDescription = null, tint = GarageViolet, modifier = Modifier.size(18.dp))
                                    }
                                    Column {
                                        Text(p.name, style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                        Text("${p.category} · ${CurrencyFormatter.formatInr(p.sellingPricePaise)}", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                    }
                                }
                                StatusPill(
                                    text = "Stock: ${p.currentStock}",
                                    style = if (p.currentStock <= p.lowStockThreshold) PillStyle.ERROR else PillStyle.SUCCESS
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
