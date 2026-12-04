package com.example.features.billing

import android.content.Intent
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateFormatter
import com.example.core.util.PdfInvoiceGenerator
import com.example.data.repository.InvoiceLineInput
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageFormField
import com.example.ui.components.GarageSearchBar
import com.example.ui.components.GarageTopBar
import com.example.ui.components.PillStyle
import com.example.ui.components.RegPlateBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBlueBorder
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageDivider
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageEmerald
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageGreenBorder
import com.example.ui.theme.GarageMonoNumericStyle
import com.example.ui.theme.GarageNavy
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
import com.example.ui.theme.GarageTextPrimary
import com.example.ui.theme.GarageTextSecondary
import com.example.ui.theme.GarageViolet
import com.example.ui.theme.GarageVioletBorder
import com.example.ui.theme.GarageWarning
import com.example.ui.theme.GarageWarningText
import kotlinx.coroutines.launch

@Composable
fun InvoiceListScreen(
    initialFilter: String?,
    viewModel: BillingViewModel,
    onBack: () -> Unit,
    onCreateInvoice: () -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit
) {
    LaunchedEffect(initialFilter) {
        viewModel.applyInitialFilter(initialFilter)
    }
    val state by viewModel.listUiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = GarageBackground,
        topBar = {
            GarageTopBar(
                title = "Billing & invoices",
                subtitle = "${state.invoices.size} invoices",
                onBack = onBack,
                trailingContent = {
                    Button(
                        onClick = onCreateInvoice,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GarageElectricBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("new_invoice_list_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("invoices_list_screen")
        ) {
            // Summary Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GarageCard(
                    modifier = Modifier.weight(1f),
                    containerColor = GarageSoftGreen,
                    borderColor = GarageGreenBorder,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text("Collected", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = GarageSuccess)
                    Text(
                        text = CurrencyFormatter.formatInr(state.totalCollectedPaise),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GarageSuccess
                    )
                }
                GarageCard(
                    modifier = Modifier.weight(1f),
                    containerColor = if (state.totalPendingPaise > 0L) GarageSoftRed else GarageSoftBlue,
                    borderColor = if (state.totalPendingPaise > 0L) GarageRedBorder else GarageBlueBorder,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text(
                        "Pending dues",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (state.totalPendingPaise > 0L) GarageError else GarageElectricBlue
                    )
                    Text(
                        text = CurrencyFormatter.formatInr(state.totalPendingPaise),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (state.totalPendingPaise > 0L) GarageError else GarageElectricBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                GarageSearchBar(
                    query = state.query,
                    onQueryChange = viewModel::updateQuery,
                    placeholder = "Search #INV, customer, reg. no..."
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(InvoiceFilter.entries) { filter ->
                    val selected = filter == state.filter
                    val chipColor = when (filter) {
                        InvoiceFilter.ALL -> GarageElectricBlue
                        InvoiceFilter.PAID -> GarageEmerald
                        InvoiceFilter.PENDING -> GarageError
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.updateFilter(filter) },
                        label = {
                            Text(
                                filter.label,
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

            if (state.invoices.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.ReceiptLong,
                    title = "No invoices match",
                    subtitle = "Generate an invoice for a completed bike service or parts sale.",
                    actionLabel = "Create invoice",
                    onAction = onCreateInvoice
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.invoices, key = { it.id }) { inv ->
                        val stripeColor = when (inv.paymentStatus) {
                            "PAID" -> GarageEmerald
                            "PARTIAL" -> GarageWarning
                            else -> GarageError
                        }
                        GarageCard(
                            onClick = { onOpenInvoiceDetail(inv.id) },
                            accentStripeColor = stripeColor,
                            modifier = Modifier.testTag("invoice_card_${inv.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${inv.customerNameSnapshot} · ${inv.vehicleRegSnapshot}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${inv.invoiceNumber} · ${DateFormatter.formatShortDate(inv.invoiceDate)} · ${inv.paymentMethod}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GarageTextSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = CurrencyFormatter.formatInr(inv.grandTotalPaise),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    StatusPill(
                                        text = when (inv.paymentStatus) {
                                            "PAID" -> "Paid"
                                            "PARTIAL" -> "Due ${CurrencyFormatter.formatInr(inv.pendingAmountPaise)}"
                                            else -> "Pending"
                                        },
                                        style = when (inv.paymentStatus) {
                                            "PAID" -> PillStyle.SUCCESS
                                            "PARTIAL" -> PillStyle.WARNING
                                            else -> PillStyle.ERROR
                                        }
                                    )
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
fun CreateInvoiceScreen(
    preselectedVehicleId: Long,
    preselectedServiceId: Long,
    activeUserId: Long,
    viewModel: BillingViewModel,
    onBack: () -> Unit,
    onInvoiceCreated: (Long) -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit
) {
    val vehicles by viewModel.allVehicles.collectAsStateWithLifecycle()
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val recentInvoices by viewModel.recentInvoices.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var invoiceNumberPreview by remember { mutableStateOf("#INV-2026-119") }
    var selectedVehicleId by remember { mutableLongStateOf(preselectedVehicleId) }
    val lines = remember { mutableStateListOf<InvoiceLineInput>() }
    var discountText by remember { mutableStateOf("0") }
    var taxPercent by remember { mutableIntStateOf(settings.defaultTaxPercent) }
    var paymentMethod by remember { mutableStateOf("UPI") }
    var paymentStatus by remember { mutableStateOf("PAID") }
    var partialPaidText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var vehiclePickerOpen by remember { mutableStateOf(false) }
    var vehicleSearch by remember { mutableStateOf("") }
    var partPickerOpen by remember { mutableStateOf(false) }
    var partSearch by remember { mutableStateOf("") }
    var labourDialogOpen by remember { mutableStateOf(false) }
    var labourDesc by remember { mutableStateOf("Full Service Labour") }
    var labourAmountText by remember { mutableStateOf("450") }

    LaunchedEffect(Unit) {
        invoiceNumberPreview = "#${viewModel.nextInvoiceNumber()}"
        if (preselectedServiceId > 0L) {
            viewModel.loadServiceForBilling(preselectedServiceId)?.let { (svc, items) ->
                selectedVehicleId = svc.vehicleId
                lines.clear()
                items.forEach { item ->
                    lines.add(
                        InvoiceLineInput(
                            productId = item.productId,
                            itemType = if (item.itemType == "PART") "PART" else "LABOUR",
                            description = item.itemName,
                            quantity = item.quantity,
                            unitPricePaise = item.unitPricePaise,
                            purchaseCostPaise = item.purchaseCostPaise
                        )
                    )
                }
                if (svc.labourChargesPaise > 0L) {
                    lines.add(
                        InvoiceLineInput(
                            productId = null,
                            itemType = "LABOUR",
                            description = "Labour charges (${svc.title})",
                            quantity = 1,
                            unitPricePaise = svc.labourChargesPaise
                        )
                    )
                }
            }
        }
    }

    LaunchedEffect(vehicles) {
        if (selectedVehicleId == 0L && vehicles.isNotEmpty()) {
            selectedVehicleId = vehicles.first().id
        }
    }

    val selectedVehicle = vehicles.find { it.id == selectedVehicleId }
    val subtotalPaise = lines.sumOf { it.unitPricePaise * it.quantity }
    val discountPaise = CurrencyFormatter.rupeesToPaise(discountText).coerceIn(0L, subtotalPaise)
    val taxablePaise = (subtotalPaise - discountPaise).coerceAtLeast(0L)
    val taxPaise = CurrencyFormatter.calculateTaxPaise(taxablePaise, taxPercent)
    val grandTotalPaise = taxablePaise + taxPaise

    Scaffold(
        containerColor = GarageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GarageTopBar(
                title = "Billing & invoices",
                onBack = onBack,
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GarageSoftViolet,
                        border = BorderStroke(1.dp, GarageVioletBorder)
                    ) {
                        Text(
                            text = invoiceNumberPreview,
                            style = GarageMonoNumericStyle,
                            color = GarageViolet,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            // Orange Primary CTA matching Screen 09
            Surface(
                color = GarageSurface,
                border = BorderStroke(1.dp, GarageBorder),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            if (selectedVehicleId == 0L) {
                                scope.launch { snackbarHostState.showSnackbar("Select a customer & vehicle first") }
                                return@Button
                            }
                            if (lines.isEmpty()) {
                                scope.launch { snackbarHostState.showSnackbar("Add at least one spare part or labour charge") }
                                return@Button
                            }
                            val partialPaise = CurrencyFormatter.rupeesToPaise(partialPaidText)
                            viewModel.createInvoice(
                                vehicleId = selectedVehicleId,
                                serviceId = preselectedServiceId.takeIf { it > 0L },
                                invoiceDate = System.currentTimeMillis(),
                                lines = lines.toList(),
                                discountPaise = discountPaise,
                                taxPercent = taxPercent,
                                paymentMethod = paymentMethod,
                                paymentStatusSelection = paymentStatus,
                                partialPaidPaise = partialPaise,
                                notes = notes,
                                performedByUserId = activeUserId
                            ) { result ->
                                result.onSuccess { onInvoiceCreated(it) }
                                    .onFailure { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err.message ?: "Error creating invoice") }
                                    }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("create_invoice_submit_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GarageSunsetOrange,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Create invoice · ${CurrencyFormatter.formatInr(grandTotalPaise, settings.currencySymbol)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("create_invoice_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Customer & Vehicle Card matching Screen 09
            GarageCard(onClick = { vehiclePickerOpen = true }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedVehicle?.ownerName ?: "Select customer & vehicle",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GarageNavy
                        )
                        Text(
                            text = selectedVehicle?.let { "${it.ownerPhone} · ${it.brand} ${it.model}" } ?: "Tap to choose",
                            style = MaterialTheme.typography.bodySmall,
                            color = GarageTextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        selectedVehicle?.let { RegPlateBadge(regNumber = it.registrationNumber) }
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = GarageTextSecondary)
                    }
                }
            }

            // Charges & Spare Parts Card matching Screen 09
            GarageCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Charges & spare parts", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = GarageSoftOrange,
                                border = BorderStroke(1.dp, GarageOrangeBorder),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { partPickerOpen = true }
                                    .testTag("invoice_add_part_button")
                            ) {
                                Text("+ Part", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = GarageWarningText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                            Surface(
                                shape = CircleShape,
                                color = GarageSoftViolet,
                                border = BorderStroke(1.dp, GarageVioletBorder),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { labourDialogOpen = true }
                                    .testTag("invoice_add_labour_button")
                            ) {
                                Text("+ Labour", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = GarageViolet, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                    }

                    if (lines.isEmpty()) {
                        Text(
                            text = "Tap '+ Part' or '+ Labour' to add billable charges.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GarageTextSecondary
                        )
                    } else {
                        lines.forEachIndexed { idx, line ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(line.description, style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    Text(
                                        text = if (line.itemType == "PART") "${line.quantity} × ${CurrencyFormatter.formatInr(line.unitPricePaise)}" else "Labour charge",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GarageTextSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = CurrencyFormatter.formatInr(line.unitPricePaise * line.quantity),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy
                                    )
                                    IconButton(
                                        onClick = { lines.removeAt(idx) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove line", tint = GarageError, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            if (idx < lines.lastIndex) HorizontalDivider(color = GarageDivider)
                        }
                    }

                    HorizontalDivider(color = GarageBorder)

                    // Discount & Tax controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        GarageFormField(
                            label = "Discount (₹)",
                            value = discountText,
                            onValueChange = { discountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            placeholder = "0",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text("GST / Tax", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(0, 5, 12, 18).forEach { pct ->
                                    val sel = taxPercent == pct
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (sel) GarageElectricBlue else GarageSurfaceLow,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { taxPercent = pct }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$pct%",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (sel) Color.White else GarageTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Subtotal / Discount / Tax / Grand Total Summary
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SummaryRow("Subtotal", CurrencyFormatter.formatInr(subtotalPaise), GarageTextSecondary)
                        if (discountPaise > 0L) {
                            SummaryRow("Discount", "- ${CurrencyFormatter.formatInr(discountPaise)}", GarageSuccess)
                        }
                        if (taxPaise > 0L) {
                            SummaryRow("Tax ($taxPercent%)", CurrencyFormatter.formatInr(taxPaise), GarageTextSecondary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Grand total", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                            Text(
                                text = CurrencyFormatter.formatInr(grandTotalPaise, settings.currencySymbol),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = GarageNavy
                            )
                        }
                    }
                }
            }

            // Payment Method & Status Card matching Screen 09
            GarageCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Payment method", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("UPI", "CASH", "CARD").forEach { method ->
                            val selected = paymentMethod == method
                            val selBg = when (method) {
                                "UPI" -> GarageSoftViolet
                                "CASH" -> GarageSoftGreen
                                else -> GarageSoftBlue
                            }
                            val selAccent = when (method) {
                                "UPI" -> GarageViolet
                                "CASH" -> GarageSuccess
                                else -> GarageElectricBlue
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { paymentMethod = method },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) selBg else GarageSurface,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) selAccent else GarageBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (method == "UPI") "UPI" else method.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) selAccent else GarageTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Text("Payment status", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("PAID" to "Paid", "PARTIAL" to "Partial", "PENDING" to "Pending").forEach { (key, label) ->
                            val selected = paymentStatus == key
                            val selBg = when (key) {
                                "PAID" -> GarageSoftGreen
                                "PARTIAL" -> GarageSoftOrange
                                else -> GarageSoftRed
                            }
                            val selBorder = when (key) {
                                "PAID" -> GarageSuccess
                                "PARTIAL" -> GarageSunsetOrange
                                else -> GarageError
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { paymentStatus = key }
                                    .testTag("payment_status_$key"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) selBg else GarageSurface,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) selBorder else GarageBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) selBorder else GarageTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (paymentStatus == "PARTIAL") {
                        GarageFormField(
                            label = "Amount received now (₹)",
                            value = partialPaidText,
                            onValueChange = { partialPaidText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            placeholder = "Enter partial payment received",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            testTag = "partial_amount_input"
                        )
                    }

                    GarageFormField(
                        label = "Invoice notes (optional)",
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Warranty note, delivery time, or payment promise..."
                    )
                }
            }

            // Recent Invoice History Preview matching Screen 09
            if (recentInvoices.isNotEmpty()) {
                SectionHeader(title = "Recent invoice history")
                recentInvoices.take(2).forEach { inv ->
                    GarageCard(onClick = { onOpenInvoiceDetail(inv.id) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${inv.customerNameSnapshot} · ${inv.vehicleRegSnapshot}", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                Text("${inv.invoiceNumber} · ${DateFormatter.formatShortDate(inv.invoiceDate)} · ${inv.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(CurrencyFormatter.formatInr(inv.grandTotalPaise), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                                StatusPill(
                                    text = if (inv.paymentStatus == "PAID") "Paid" else inv.paymentStatus,
                                    style = if (inv.paymentStatus == "PAID") PillStyle.SUCCESS else PillStyle.ERROR
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Vehicle picker dialog
    if (vehiclePickerOpen) {
        val filtered = remember(vehicles, vehicleSearch) {
            val q = vehicleSearch.trim().lowercase()
            if (q.isEmpty()) vehicles else vehicles.filter {
                it.registrationNumber.lowercase().contains(q) || it.ownerName.lowercase().contains(q) || it.model.lowercase().contains(q)
            }
        }
        AlertDialog(
            onDismissRequest = { vehiclePickerOpen = false },
            containerColor = GarageSurface,
            title = { Text("Select Vehicle & Owner", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GarageSearchBar(query = vehicleSearch, onQueryChange = { vehicleSearch = it }, placeholder = "Reg. no or owner...")
                    LazyColumn(modifier = Modifier.height(250.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filtered, key = { it.id }) { v ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (v.id == selectedVehicleId) GarageSoftBlue else GarageSurfaceLow,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable {
                                    selectedVehicleId = v.id
                                    vehiclePickerOpen = false
                                }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${v.registrationNumber} · ${v.brand} ${v.model}", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    Text("${v.ownerName} (${v.ownerPhone})", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { vehiclePickerOpen = false }) { Text("Close", color = GarageNavy) } }
        )
    }

    // Part picker dialog
    if (partPickerOpen) {
        val filtered = remember(products, partSearch) {
            val q = partSearch.trim().lowercase()
            if (q.isEmpty()) products else products.filter {
                it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
            }
        }
        AlertDialog(
            onDismissRequest = { partPickerOpen = false },
            containerColor = GarageSurface,
            title = { Text("Add Spare Part", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GarageSearchBar(query = partSearch, onQueryChange = { partSearch = it }, placeholder = "Search inventory...")
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filtered, key = { it.id }) { p ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GarageSurfaceLow,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable {
                                    val idx = lines.indexOfFirst { it.productId == p.id }
                                    if (idx >= 0) {
                                        val cur = lines[idx]
                                        lines[idx] = cur.copy(quantity = cur.quantity + 1)
                                    } else {
                                        lines.add(
                                            InvoiceLineInput(
                                                productId = p.id,
                                                itemType = "PART",
                                                description = p.name,
                                                quantity = 1,
                                                unitPricePaise = p.sellingPricePaise,
                                                purchaseCostPaise = p.purchasePricePaise
                                            )
                                        )
                                    }
                                    partPickerOpen = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                        Text("Stock: ${p.currentStock} ${p.unit}", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                    }
                                    Text(CurrencyFormatter.formatInr(p.sellingPricePaise), style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { partPickerOpen = false }) { Text("Close", color = GarageNavy) } }
        )
    }

    // Add Labour dialog
    if (labourDialogOpen) {
        AlertDialog(
            onDismissRequest = { labourDialogOpen = false },
            containerColor = GarageSurface,
            title = { Text("Add Labour Charge", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GarageFormField(label = "Description", value = labourDesc, onValueChange = { labourDesc = it }, placeholder = "e.g. Full service labour")
                    GarageFormField(
                        label = "Amount (₹)",
                        value = labourAmountText,
                        onValueChange = { labourAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            dismissButton = { TextButton(onClick = { labourDialogOpen = false }) { Text("Cancel", color = GarageTextSecondary) } },
            confirmButton = {
                Button(
                    onClick = {
                        val paise = CurrencyFormatter.rupeesToPaise(labourAmountText)
                        if (labourDesc.isNotBlank() && paise > 0L) {
                            lines.add(
                                InvoiceLineInput(
                                    productId = null,
                                    itemType = "LABOUR",
                                    description = labourDesc.trim(),
                                    quantity = 1,
                                    unitPricePaise = paise
                                )
                            )
                            labourDialogOpen = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GarageNavy)
                ) { Text("Add") }
            }
        )
    }
}

@Composable
fun InvoiceDetailScreen(
    invoiceId: Long,
    activeUserId: Long,
    viewModel: BillingViewModel,
    onBack: () -> Unit,
    onOpenVehicle: (Long) -> Unit
) {
    val stateFlow = remember(invoiceId) { viewModel.observeInvoiceDetail(invoiceId) }
    val state by stateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var paymentDialogOpen by remember { mutableStateOf(false) }
    var payAmountText by remember { mutableStateOf("") }
    var payMethod by remember { mutableStateOf("UPI") }
    var payNote by remember { mutableStateOf("") }

    val invoice = state.invoice

    Scaffold(
        containerColor = GarageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GarageTopBar(
                title = invoice?.invoiceNumber ?: "Invoice",
                subtitle = invoice?.let { DateFormatter.formatDateTime(it.invoiceDate) },
                onBack = onBack,
                trailingContent = {
                    if (invoice != null) {
                        IconButton(
                            onClick = {
                                try {
                                    val pdf = PdfInvoiceGenerator.generateInvoicePdf(
                                        context = context,
                                        settings = state.settings,
                                        invoice = invoice,
                                        items = state.items
                                    )
                                    val shareIntent = PdfInvoiceGenerator.createSharePdfIntent(context, pdf, invoice.invoiceNumber)
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Invoice PDF"))
                                } catch (e: Exception) {
                                    scope.launch { snackbarHostState.showSnackbar("Unable to share PDF: ${e.message}") }
                                }
                            },
                            modifier = Modifier.testTag("share_pdf_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share PDF invoice", tint = GarageNavy)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (invoice == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading invoice...", color = GarageTextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("invoice_detail_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header card
                item {
                    val headerStripe = when (invoice.paymentStatus) {
                        "PAID" -> GarageEmerald
                        "PARTIAL" -> GarageWarning
                        else -> GarageError
                    }
                    GarageCard(
                        onClick = { onOpenVehicle(invoice.vehicleId) },
                        accentStripeColor = headerStripe
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(invoice.customerNameSnapshot, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                                Text(invoice.customerPhoneSnapshot, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                            }
                            StatusPill(
                                text = invoice.paymentStatus,
                                style = when (invoice.paymentStatus) {
                                    "PAID" -> PillStyle.SUCCESS
                                    "PARTIAL" -> PillStyle.WARNING
                                    else -> PillStyle.ERROR
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            RegPlateBadge(regNumber = invoice.vehicleRegSnapshot)
                            Text(invoice.vehicleModelSnapshot, style = MaterialTheme.typography.bodyMedium, color = GarageTextPrimary)
                        }
                    }
                }

                // Itemized Breakdown
                item {
                    GarageCard {
                        Text("Itemized charges", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                        Spacer(modifier = Modifier.height(10.dp))
                        state.items.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.description, style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    Text(
                                        text = "${item.quantity} × ${CurrencyFormatter.formatInr(item.unitPricePaise)} · ${if (item.itemType == "PART") "Spare part" else "Labour"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GarageTextSecondary
                                    )
                                }
                                Text(CurrencyFormatter.formatInr(item.lineTotalPaise), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                            }
                            if (idx < state.items.lastIndex) {
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = GarageDivider)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = GarageBorder)
                        Spacer(modifier = Modifier.height(10.dp))

                        SummaryRow("Subtotal", CurrencyFormatter.formatInr(invoice.subtotalPaise), GarageTextSecondary)
                        if (invoice.discountPaise > 0L) {
                            SummaryRow("Discount", "- ${CurrencyFormatter.formatInr(invoice.discountPaise)}", GarageSuccess)
                        }
                        if (invoice.taxAmountPaise > 0L) {
                            SummaryRow("Tax (${invoice.taxPercent}%)", CurrencyFormatter.formatInr(invoice.taxAmountPaise), GarageTextSecondary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SummaryRow("Grand total", CurrencyFormatter.formatInr(invoice.grandTotalPaise), GarageNavy, bold = true)
                        SummaryRow("Paid", CurrencyFormatter.formatInr(invoice.paidAmountPaise), GarageSuccess)
                        if (invoice.pendingAmountPaise > 0L) {
                            SummaryRow("Balance due", CurrencyFormatter.formatInr(invoice.pendingAmountPaise), GarageError, bold = true)
                        }
                    }
                }

                // Actions: Record Payment + Share PDF
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (invoice.pendingAmountPaise > 0L) {
                            Button(
                                onClick = {
                                    payAmountText = CurrencyFormatter.paiseToRupeesInput(invoice.pendingAmountPaise)
                                    paymentDialogOpen = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("record_payment_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GarageSunsetOrange,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Record payment", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                try {
                                    val pdf = PdfInvoiceGenerator.generateInvoicePdf(
                                        context = context,
                                        settings = state.settings,
                                        invoice = invoice,
                                        items = state.items
                                    )
                                    val shareIntent = PdfInvoiceGenerator.createSharePdfIntent(context, pdf, invoice.invoiceNumber)
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Invoice PDF"))
                                } catch (e: Exception) {
                                    scope.launch { snackbarHostState.showSnackbar("PDF export error: ${e.message}") }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = GarageSoftBlue),
                            border = BorderStroke(1.2.dp, GarageElectricBlue)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = GarageElectricBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share PDF", style = MaterialTheme.typography.labelLarge, color = GarageElectricBlue)
                        }
                    }
                }

                // Payment History
                item { SectionHeader(title = "Payment history (${state.payments.size})") }
                if (state.payments.isEmpty()) {
                    item {
                        GarageCard {
                            Text("No payments recorded yet for this invoice.", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                        }
                    }
                } else {
                    items(state.payments, key = { it.id }) { pay ->
                        GarageCard(accentStripeColor = GarageEmerald) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${pay.paymentMethod} · ${DateFormatter.formatDateTime(pay.paymentDate)}", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    if (pay.referenceNote.isNotBlank()) {
                                        Text(pay.referenceNote, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                    }
                                }
                                Text(
                                    text = "+ ${CurrencyFormatter.formatInr(pay.amountPaise)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GarageSuccess
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (paymentDialogOpen && invoice != null) {
        AlertDialog(
            onDismissRequest = { paymentDialogOpen = false },
            containerColor = GarageSurface,
            title = { Text("Record Payment", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Balance due: ${CurrencyFormatter.formatInr(invoice.pendingAmountPaise)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = GarageError
                    )
                    GarageFormField(
                        label = "Amount received (₹)",
                        value = payAmountText,
                        onValueChange = { payAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("UPI", "CASH", "CARD").forEach { m ->
                            val sel = payMethod == m
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) GarageSoftBlue else GarageSurfaceLow,
                                border = BorderStroke(1.dp, if (sel) GarageNavy else GarageBorder),
                                modifier = Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(10.dp)).clickable { payMethod = m }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(m, style = MaterialTheme.typography.labelMedium, color = if (sel) GarageNavy else GarageTextSecondary)
                                }
                            }
                        }
                    }
                    GarageFormField(
                        label = "Note",
                        value = payNote,
                        onValueChange = { payNote = it },
                        placeholder = "e.g. GPay ref or Cash received"
                    )
                }
            },
            dismissButton = { TextButton(onClick = { paymentDialogOpen = false }) { Text("Cancel", color = GarageTextSecondary) } },
            confirmButton = {
                Button(
                    onClick = {
                        val paise = CurrencyFormatter.rupeesToPaise(payAmountText)
                        viewModel.recordPayment(invoice.id, paise, payMethod, payNote, activeUserId) { res ->
                            res.onSuccess {
                                paymentDialogOpen = false
                                scope.launch { snackbarHostState.showSnackbar("Payment recorded successfully") }
                            }.onFailure { err ->
                                scope.launch { snackbarHostState.showSnackbar(err.message ?: "Payment failed") }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GarageNavy)
                ) { Text("Save payment") }
            }
        )
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = if (bold) GarageNavy else GarageTextSecondary
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp) else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}
