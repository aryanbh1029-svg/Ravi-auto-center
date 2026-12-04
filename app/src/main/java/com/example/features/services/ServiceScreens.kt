package com.example.features.services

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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateFormatter
import com.example.data.repository.ServicePartInput
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageFormField
import com.example.ui.components.GarageSearchBar
import com.example.ui.components.GarageTopBar
import com.example.ui.components.PillStyle
import com.example.ui.components.RegPlateBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBlueBorder
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageDivider
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageEmerald
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageGreenBorder
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageOrangeBorder
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftGreen
import com.example.ui.theme.GarageSoftOrange
import com.example.ui.theme.GarageSuccess
import com.example.ui.theme.GarageSunsetOrange
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageSurfaceLow
import com.example.ui.theme.GarageTextPrimary
import com.example.ui.theme.GarageTextSecondary
import com.example.ui.theme.GarageWarning
import com.example.ui.theme.GarageWarningText
import kotlinx.coroutines.launch

@Composable
fun ServiceListScreen(
    viewModel: ServicesViewModel,
    activeUserId: Long,
    onBack: () -> Unit,
    onCreateService: () -> Unit,
    onEditService: (Long) -> Unit,
    onCreateInvoiceForService: (vehicleId: Long, serviceId: Long) -> Unit
) {
    val state by viewModel.listUiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = GarageBackground,
        topBar = {
            GarageTopBar(
                title = "Service jobs",
                subtitle = "${state.services.size} records",
                onBack = onBack,
                trailingContent = {
                    Button(
                        onClick = onCreateService,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GarageSunsetOrange,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("new_service_list_button")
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
                .testTag("services_list_screen")
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                GarageSearchBar(
                    query = state.query,
                    onQueryChange = viewModel::updateQuery,
                    placeholder = "Search reg. no, customer, complaint..."
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ServiceStatusFilter.entries) { filter ->
                    val selected = filter == state.filter
                    val chipColor = when (filter) {
                        ServiceStatusFilter.ALL -> GarageElectricBlue
                        ServiceStatusFilter.PENDING -> GarageWarning
                        ServiceStatusFilter.IN_PROGRESS -> GarageSunsetOrange
                        ServiceStatusFilter.COMPLETED -> GarageEmerald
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

            if (state.services.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.Build,
                    title = "No service jobs found",
                    subtitle = "Create a new service record to track repairs, parts, and labour.",
                    actionLabel = "Create service",
                    onAction = onCreateService
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.services, key = { it.id }) { svc ->
                        val pillStyle = when (svc.status) {
                            "COMPLETED" -> PillStyle.SUCCESS
                            "IN_PROGRESS" -> PillStyle.WARNING
                            else -> PillStyle.INFO
                        }
                        val stripeColor = when (svc.status) {
                            "COMPLETED" -> GarageEmerald
                            "IN_PROGRESS" -> GarageSunsetOrange
                            else -> GarageElectricBlue
                        }
                        GarageCard(
                            onClick = { onEditService(svc.id) },
                            accentStripeColor = stripeColor
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RegPlateBadge(regNumber = svc.vehicleRegSnapshot)
                                StatusPill(text = svc.status.replace("_", " "), style = pillStyle, showDot = svc.status != "COMPLETED")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(svc.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                            Text(
                                text = "${svc.vehicleModelSnapshot} · ${svc.customerNameSnapshot}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GarageTextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = svc.workPerformed.ifBlank { svc.complaint },
                                style = MaterialTheme.typography.bodySmall,
                                color = GarageTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = GarageDivider)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(DateFormatter.formatShortDate(svc.serviceDate), style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                                    Text(
                                        text = CurrencyFormatter.formatInr(svc.estimatedTotalPaise),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (svc.status != "COMPLETED") {
                                        val nextStatus = if (svc.status == "PENDING") "IN_PROGRESS" else "COMPLETED"
                                        val nextLabel = if (svc.status == "PENDING") "Start" else "Complete"
                                        val nextColor = if (svc.status == "PENDING") GarageSunsetOrange else GarageSuccess
                                        OutlinedButton(
                                            onClick = { viewModel.updateStatus(svc.id, nextStatus, activeUserId) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.2.dp, nextColor),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                nextLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = nextColor
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { onCreateInvoiceForService(svc.vehicleId, svc.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GarageElectricBlue,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Bill", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditServiceScreen(
    serviceId: Long,
    preselectedVehicleId: Long,
    activeUserId: Long,
    viewModel: ServicesViewModel,
    onBack: () -> Unit,
    onSaved: (savedServiceId: Long, vehicleId: Long) -> Unit
) {
    val vehicles by viewModel.allVehicles.collectAsStateWithLifecycle()
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedVehicleId by remember { mutableLongStateOf(preselectedVehicleId) }
    var serviceDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var status by remember { mutableStateOf("IN_PROGRESS") }
    var complaint by remember { mutableStateOf("") }
    var workPerformed by remember { mutableStateOf("") }
    var labourText by remember { mutableStateOf("450") }
    var odometerText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val selectedParts = remember { mutableStateListOf<ServicePartInput>() }

    var vehiclePickerOpen by remember { mutableStateOf(false) }
    var vehicleSearch by remember { mutableStateOf("") }
    var partPickerOpen by remember { mutableStateOf(false) }
    var partSearch by remember { mutableStateOf("") }
    var datePickerOpen by remember { mutableStateOf(false) }
    var complaintError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(serviceId) {
        if (serviceId > 0L) {
            viewModel.loadService(serviceId)?.let { (svc, items) ->
                selectedVehicleId = svc.vehicleId
                serviceDate = svc.serviceDate
                status = svc.status
                complaint = svc.complaint
                workPerformed = svc.workPerformed
                labourText = CurrencyFormatter.paiseToRupeesInput(svc.labourChargesPaise)
                odometerText = if (svc.odometerAtService > 0) svc.odometerAtService.toString() else ""
                notes = svc.notes
                selectedParts.clear()
                selectedParts.addAll(
                    items.map {
                        ServicePartInput(
                            productId = it.productId,
                            itemType = it.itemType,
                            name = it.itemName,
                            quantity = it.quantity,
                            unitPricePaise = it.unitPricePaise,
                            purchaseCostPaise = it.purchaseCostPaise
                        )
                    }
                )
            }
        }
    }

    LaunchedEffect(vehicles) {
        if (selectedVehicleId == 0L && vehicles.isNotEmpty() && serviceId == 0L) {
            selectedVehicleId = vehicles.first().id
        }
    }

    val selectedVehicle = vehicles.find { it.id == selectedVehicleId }
    val labourPaise = CurrencyFormatter.rupeesToPaise(labourText)
    val partsPaise = selectedParts.sumOf { it.unitPricePaise * it.quantity }
    val estimatedTotalPaise = labourPaise + partsPaise

    Scaffold(
        containerColor = GarageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GarageTopBar(
                title = if (serviceId == 0L) "Create service record" else "Edit service record",
                onBack = onBack
            )
        },
        bottomBar = {
            // Sticky Estimated Total + Save Service bar matching Screen 08
            Surface(
                color = GarageSoftBlue,
                border = BorderStroke(1.dp, GarageBlueBorder),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Estimated total", style = MaterialTheme.typography.bodySmall, color = GarageElectricBlue)
                        Text(
                            text = CurrencyFormatter.formatInr(estimatedTotalPaise),
                            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                            color = GarageNavy
                        )
                    }
                    Button(
                        onClick = {
                            if (selectedVehicleId == 0L) {
                                scope.launch { snackbarHostState.showSnackbar("Please select a vehicle first") }
                                return@Button
                            }
                            if (complaint.trim().isEmpty()) {
                                complaintError = "Please describe the complaint or service task"
                                return@Button
                            }
                            viewModel.saveService(
                                serviceId = serviceId,
                                vehicleId = selectedVehicleId,
                                serviceDate = serviceDate,
                                title = complaint.trim().take(48),
                                complaint = complaint,
                                workPerformed = workPerformed,
                                labourChargesPaise = labourPaise,
                                status = status,
                                notes = notes,
                                odometerAtService = odometerText.toIntOrNull() ?: 0,
                                parts = selectedParts.toList(),
                                performedByUserId = activeUserId
                            ) { res ->
                                res.onSuccess { id -> onSaved(id, selectedVehicleId) }
                                    .onFailure { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err.message ?: "Error saving service") }
                                    }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GarageElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("save_service_button"),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        Text(if (serviceId == 0L) "Save service" else "Update service", style = MaterialTheme.typography.labelLarge)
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
                .testTag("service_form_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Vehicle, Date, Status (matching Screen 08)
            GarageCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column {
                        Row {
                            Text("Select vehicle", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                            Text(" *", style = MaterialTheme.typography.labelLarge, color = GarageError)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GarageSurface,
                            border = BorderStroke(1.dp, GarageBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { vehiclePickerOpen = true }
                                .testTag("service_vehicle_picker")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = selectedVehicle?.let {
                                        "${it.registrationNumber} · ${it.brand} ${it.model} (${it.ownerName})"
                                    } ?: "Select a motorcycle or scooter",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GarageTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = GarageTextSecondary)
                            }
                        }
                    }

                    // Service Date Picker
                    Column {
                        Row {
                            Text("Service date", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                            Text(" *", style = MaterialTheme.typography.labelLarge, color = GarageError)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GarageSurface,
                            border = BorderStroke(1.dp, GarageBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { datePickerOpen = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(DateFormatter.formatNumericDate(serviceDate), style = MaterialTheme.typography.bodyLarge, color = GarageTextPrimary)
                                Icon(Icons.Filled.CalendarToday, contentDescription = "Pick date", tint = GarageNavy, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Service Status Selector
                    Column {
                        Text("Service status", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PENDING" to "Pending", "IN_PROGRESS" to "In Progress", "COMPLETED" to "Completed").forEach { (key, label) ->
                                val selected = status == key
                                val selBg = when (key) {
                                    "PENDING" -> GarageSoftBlue
                                    "IN_PROGRESS" -> GarageSoftOrange
                                    else -> GarageSoftGreen
                                }
                                val selAccent = when (key) {
                                    "PENDING" -> GarageElectricBlue
                                    "IN_PROGRESS" -> GarageSunsetOrange
                                    else -> GarageSuccess
                                }
                                val selBorder = when (key) {
                                    "PENDING" -> GarageElectricBlue
                                    "IN_PROGRESS" -> GarageSunsetOrange
                                    else -> GarageEmerald
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { status = key },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) selBg else GarageSurface,
                                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) selBorder else GarageBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (selected) selAccent else GarageTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Card 2: Complaint & Work Performed
            GarageCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    GarageFormField(
                        label = "Complaint / problem description",
                        value = complaint,
                        onValueChange = {
                            complaint = it
                            complaintError = null
                        },
                        placeholder = "Front brake squeaking and periodic 6,000 km service",
                        required = true,
                        singleLine = false,
                        minLines = 2,
                        errorText = complaintError,
                        testTag = "service_complaint_input"
                    )
                    GarageFormField(
                        label = "Work performed",
                        value = workPerformed,
                        onValueChange = { workPerformed = it },
                        placeholder = "Drained old oil, fitted new brake shoe, cleaned air filter & carburettor",
                        singleLine = false,
                        minLines = 2,
                        testTag = "service_work_input"
                    )
                }
            }

            // Card 3: Spare Parts Used + Labour + Notes (matching Screen 08)
            GarageCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Spare parts used", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                        Surface(
                            shape = CircleShape,
                            color = GarageSoftOrange,
                            border = BorderStroke(1.dp, GarageOrangeBorder),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { partPickerOpen = true }
                                .testTag("service_add_part_button")
                        ) {
                            Text(
                                text = "+ Add part",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = GarageWarningText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (selectedParts.isEmpty()) {
                        Text(
                            text = "No spare parts added yet. Tap '+ Add part' to pick from inventory.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GarageTextSecondary
                        )
                    } else {
                        selectedParts.forEachIndexed { idx, part ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GarageSurfaceLow
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(part.name, style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                        Text(
                                            text = "Qty: ${part.quantity} × ${CurrencyFormatter.formatInr(part.unitPricePaise)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GarageTextSecondary
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (part.quantity > 1) {
                                                    selectedParts[idx] = part.copy(quantity = part.quantity - 1)
                                                } else {
                                                    selectedParts.removeAt(idx)
                                                }
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (part.quantity > 1) Icons.Filled.Remove else Icons.Filled.DeleteOutline,
                                                contentDescription = "Decrease quantity",
                                                tint = if (part.quantity > 1) GarageNavy else GarageError,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                selectedParts[idx] = part.copy(quantity = part.quantity + 1)
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = GarageNavy, modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = CurrencyFormatter.formatInr(part.unitPricePaise * part.quantity),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = GarageNavy
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = GarageDivider)

                    GarageFormField(
                        label = "Labour charges (₹)",
                        value = labourText,
                        onValueChange = { labourText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        placeholder = "450",
                        required = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        testTag = "service_labour_input"
                    )

                    GarageFormField(
                        label = "Odometer reading (km)",
                        value = odometerText,
                        onValueChange = { odometerText = it.filter { ch -> ch.isDigit() } },
                        placeholder = "e.g. 18450",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    GarageFormField(
                        label = "Service notes",
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Next service due at 12,000 km...",
                        singleLine = false,
                        minLines = 2
                    )
                }
            }
        }
    }

    if (datePickerOpen) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = serviceDate)
        DatePickerDialog(
            onDismissRequest = { datePickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { serviceDate = it }
                        datePickerOpen = false
                    }
                ) { Text("OK", color = GarageNavy) }
            },
            dismissButton = {
                TextButton(onClick = { datePickerOpen = false }) { Text("Cancel", color = GarageTextSecondary) }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (vehiclePickerOpen) {
        val filtered = remember(vehicles, vehicleSearch) {
            val q = vehicleSearch.trim().lowercase()
            if (q.isEmpty()) vehicles else vehicles.filter {
                it.registrationNumber.lowercase().contains(q) ||
                    it.model.lowercase().contains(q) ||
                    it.ownerName.lowercase().contains(q)
            }
        }
        AlertDialog(
            onDismissRequest = { vehiclePickerOpen = false },
            containerColor = GarageSurface,
            title = { Text("Select Vehicle", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GarageSearchBar(
                        query = vehicleSearch,
                        onQueryChange = { vehicleSearch = it },
                        placeholder = "Search reg. no or owner..."
                    )
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filtered, key = { it.id }) { v ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (v.id == selectedVehicleId) GarageSoftBlue else GarageSurfaceLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedVehicleId = v.id
                                        vehiclePickerOpen = false
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${v.registrationNumber} · ${v.brand} ${v.model}", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    Text(v.ownerName, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { vehiclePickerOpen = false }) { Text("Close", color = GarageNavy) } }
        )
    }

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
            title = { Text("Add Spare Part from Inventory", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GarageSearchBar(
                        query = partSearch,
                        onQueryChange = { partSearch = it },
                        placeholder = "Search oil, brake shoe, filter..."
                    )
                    LazyColumn(modifier = Modifier.height(280.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filtered, key = { it.id }) { p ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GarageSurfaceLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        val existingIdx = selectedParts.indexOfFirst { it.productId == p.id }
                                        if (existingIdx >= 0) {
                                            val cur = selectedParts[existingIdx]
                                            selectedParts[existingIdx] = cur.copy(quantity = cur.quantity + 1)
                                        } else {
                                            selectedParts.add(
                                                ServicePartInput(
                                                    productId = p.id,
                                                    itemType = "PART",
                                                    name = p.name,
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
                                    Text(
                                        text = CurrencyFormatter.formatInr(p.sellingPricePaise),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { partPickerOpen = false }) { Text("Close", color = GarageNavy) } }
        )
    }
}
