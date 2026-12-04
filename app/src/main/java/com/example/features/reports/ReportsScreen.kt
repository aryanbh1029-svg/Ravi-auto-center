package com.example.features.reports

import android.content.Intent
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentLate
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateFormatter
import com.example.core.util.PdfInvoiceGenerator
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageTopBar
import com.example.ui.components.RevenueBarChart
import com.example.ui.components.SectionHeader
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBlueBorder
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageDivider
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageEmerald
import com.example.ui.theme.GarageGreenBorder
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageOrangeBorder
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftGreen
import com.example.ui.theme.GarageSoftOrange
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
fun ReportsScreen(
    viewModel: ReportsViewModel,
    onBack: () -> Unit,
    onOpenPendingInvoices: () -> Unit,
    onOpenCustomer: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        containerColor = GarageBackground,
        topBar = {
            GarageTopBar(
                title = "Reports",
                subtitle = "${state.settings.businessName} · ${DateFormatter.formatMonthYear(System.currentTimeMillis())}",
                onBack = onBack,
                trailingContent = {
                    Surface(
                        shape = CircleShape,
                        color = GarageSoftBlue,
                        border = BorderStroke(1.dp, GarageBlueBorder)
                    ) {
                        IconButton(
                            onClick = {
                                val csv = viewModel.buildCsvReport(state)
                                val intent = PdfInvoiceGenerator.createShareTextReportIntent(
                                    context,
                                    csv,
                                    "GarageOS_Report_${state.period.name.lowercase()}.csv"
                                )
                                context.startActivity(Intent.createChooser(intent, "Export Workshop Report"))
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("export_report_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Export CSV report", tint = GarageElectricBlue, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .testTag("reports_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Period selector chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ReportPeriod.entries) { p ->
                            val selected = p == state.period
                            val chipColor = when (p) {
                                ReportPeriod.TODAY -> GarageSunsetOrange
                                ReportPeriod.WEEK -> GarageElectricBlue
                                ReportPeriod.MONTH -> GarageViolet
                                ReportPeriod.YEAR -> GarageEmerald
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.selectPeriod(p) },
                                label = {
                                    Text(
                                        p.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipColor,
                                    selectedLabelColor = Color.White,
                                    containerColor = GarageSurface,
                                    labelColor = GarageTextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = GarageBorder,
                                    selectedBorderColor = chipColor
                                )
                            )
                        }
                    }
                }

                // Daily & Period Revenue cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GarageCard(
                            modifier = Modifier.weight(1f),
                            containerColor = GarageSoftGreen,
                            borderColor = GarageGreenBorder
                        ) {
                            Text("Daily revenue", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = GarageSuccess)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = CurrencyFormatter.formatInr(state.dailyRevenuePaise, state.settings.currencySymbol),
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                                color = GarageSuccess
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Today's billing", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = GarageSuccess.copy(alpha = 0.8f))
                        }
                        GarageCard(
                            modifier = Modifier.weight(1f),
                            containerColor = GarageSoftBlue,
                            borderColor = GarageBlueBorder
                        ) {
                            Text("${state.period.label} revenue", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = GarageElectricBlue)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = CurrencyFormatter.formatInr(state.periodRevenuePaise, state.settings.currencySymbol),
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                                color = GarageElectricBlue
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${state.periodInvoiceCount} invoices", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = GarageElectricBlue.copy(alpha = 0.8f))
                        }
                    }
                }

                // Highlighted Amber Outstanding Payments Card
                item {
                    GarageCard(
                        containerColor = GarageSoftOrange,
                        borderColor = GarageOrangeBorder,
                        accentStripeColor = GarageSunsetOrange,
                        onClick = onOpenPendingInvoices
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Outstanding payments", style = MaterialTheme.typography.labelLarge, color = GarageWarningText)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = CurrencyFormatter.formatInr(state.outstandingPaise, state.settings.currencySymbol),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                    color = GarageWarningText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Across ${state.pendingInvoiceCount} pending invoice${if (state.pendingInvoiceCount == 1) "" else "s"} · Tap to collect",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GarageWarningText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GarageSunsetOrange,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.AssignmentLate, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                }

                // Service Statistics 3-Column Card
                item {
                    GarageCard {
                        Text("Service statistics", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTile(
                                value = state.completedServices.toString(),
                                label = "Completed",
                                containerColor = GarageSoftGreen,
                                borderColor = GarageGreenBorder,
                                valueColor = GarageSuccess,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = state.inProgressServices.toString(),
                                label = "In progress",
                                containerColor = GarageSoftOrange,
                                borderColor = GarageOrangeBorder,
                                valueColor = GarageSunsetOrange,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = CurrencyFormatter.formatInr(state.averageTicketPaise, state.settings.currencySymbol),
                                label = "Avg ticket",
                                containerColor = GarageSoftViolet,
                                borderColor = GarageVioletBorder,
                                valueColor = GarageViolet,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Financial & Inventory Summary + Profit Estimate
                item {
                    GarageCard(accentStripeColor = GarageElectricBlue) {
                        Text("Financial & inventory summary", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                        Spacer(modifier = Modifier.height(12.dp))
                        ReportLine("Labour revenue (${state.period.label})", CurrencyFormatter.formatInr(state.labourRevenuePaise), GarageElectricBlue)
                        HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(vertical = 8.dp))
                        ReportLine("Spare parts billed (${state.period.label})", CurrencyFormatter.formatInr(state.sparePartsRevenuePaise), GarageSunsetOrange)
                        HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(vertical = 8.dp))
                        ReportLine("Estimated net profit", CurrencyFormatter.formatInr(state.estimatedProfitPaise), GarageSuccess)
                        HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(vertical = 8.dp))
                        ReportLine("Stock value on hand (cost)", CurrencyFormatter.formatInr(state.stockValueOnHandPaise), GarageViolet)
                    }
                }

                // 6-Month Revenue Bar Chart
                item {
                    GarageCard {
                        Text("6-Month revenue trend", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                        Spacer(modifier = Modifier.height(12.dp))
                        RevenueBarChart(points = state.revenueChart)
                    }
                }

                // Most Frequently Used Parts
                if (state.topParts.isNotEmpty()) {
                    item { SectionHeader(title = "Most frequently used parts") }
                    item {
                        GarageCard {
                            val badgeColors = listOf(GarageSunsetOrange, GarageElectricBlue, GarageViolet, GarageEmerald)
                            state.topParts.forEachIndexed { idx, part ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = badgeColors[idx % badgeColors.size].copy(alpha = 0.14f),
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = badgeColors[idx % badgeColors.size]
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(part.name, style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                        Text("${part.quantitySold} units used", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                    }
                                    Text(CurrencyFormatter.formatInr(part.revenuePaise), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GarageSuccess)
                                }
                                if (idx < state.topParts.lastIndex) {
                                    HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(vertical = 8.dp))
                                }
                            }
                        }
                    }
                }

                // Top Customers by Spending
                if (state.topCustomers.isNotEmpty()) {
                    item { SectionHeader(title = "Top customers by spending") }
                    item {
                        GarageCard {
                            val badgeColors = listOf(GarageElectricBlue, GarageEmerald, GarageViolet, GarageSunsetOrange)
                            state.topCustomers.forEachIndexed { idx, cust ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenCustomer(cust.id) }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = badgeColors[idx % badgeColors.size].copy(alpha = 0.14f),
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = badgeColors[idx % badgeColors.size]
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cust.fullName, style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                        Text("${cust.vehicleCount} vehicle(s) · ${cust.phone}", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                    }
                                    Text(CurrencyFormatter.formatInr(cust.totalSpentPaise), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GarageElectricBlue)
                                }
                                if (idx < state.topCustomers.lastIndex) {
                                    HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    containerColor: Color = GarageSurfaceLow,
    borderColor: Color = GarageBorder,
    valueColor: Color = GarageNavy,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = valueColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = valueColor.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun ReportLine(label: String, value: String, valueColor: Color = GarageNavy) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = GarageTextSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}
