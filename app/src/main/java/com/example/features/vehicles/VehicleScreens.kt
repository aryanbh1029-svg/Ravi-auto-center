package com.example.features.vehicles

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Moped
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateFormatter
import com.example.core.util.MediaPhotoStore
import com.example.data.local.dao.VehicleSummaryRow
import com.example.data.local.entity.VehicleEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.EntityPhotoThumbnail
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageFormField
import com.example.ui.components.GarageSearchBar
import com.example.ui.components.GarageTopBar
import com.example.ui.components.PhotoPickerCard
import com.example.ui.components.PillStyle
import com.example.ui.components.RegPlateBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StickyFormActions
import java.io.File
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBlueBorder
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageDivider
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageEmerald
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageGreenBorder
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageNavyDark
import com.example.ui.theme.GarageOrange
import com.example.ui.theme.GarageRedBorder
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftGreen
import com.example.ui.theme.GarageSoftRed
import com.example.ui.theme.GarageSuccess
import com.example.ui.theme.GarageSunsetOrange
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageSurfaceLow
import com.example.ui.theme.GarageTextPrimary
import com.example.ui.theme.GarageTextSecondary
import kotlinx.coroutines.launch

@Composable
fun VehicleListScreen(
    viewModel: VehiclesViewModel,
    onAddVehicle: () -> Unit,
    onOpenVehicleDetail: (Long) -> Unit
) {
    val state by viewModel.listUiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GarageBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("vehicles_list_screen")
        ) {
            // Header matching Screen 05
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Vehicles", style = MaterialTheme.typography.headlineMedium, color = GarageNavy)
                    Text("${state.totalCount} bikes & scooters", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                }
                Button(
                    onClick = onAddVehicle,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.GarageElectricBlue),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("add_vehicle_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add vehicle", style = MaterialTheme.typography.labelLarge)
                }
            }

            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                GarageSearchBar(
                    query = state.query,
                    onQueryChange = viewModel::updateQuery,
                    placeholder = "Search reg. no (e.g. PB 10 HD 4821)",
                    testTag = "vehicles_search_input"
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(VehicleFilter.entries) { filter ->
                    val selected = filter == state.filter
                    val chipColor = when (filter) {
                        VehicleFilter.ALL -> com.example.ui.theme.GarageElectricBlue
                        VehicleFilter.MOTORCYCLE -> com.example.ui.theme.GarageIndigo
                        VehicleFilter.SCOOTER -> com.example.ui.theme.GarageViolet
                        VehicleFilter.IN_SERVICE -> com.example.ui.theme.GarageSunsetOrange
                        VehicleFilter.PAYMENT_DUE -> GarageError
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.updateFilter(filter) },
                        label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipColor,
                            selectedLabelColor = Color.White,
                            containerColor = GarageSurface,
                            labelColor = GarageTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GarageBorder
                        )
                    )
                }
            }

            if (state.vehicles.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.TwoWheeler,
                    title = "No vehicles found",
                    subtitle = "Register motorcycles and scooters with unique plate numbers.",
                    actionLabel = "Add vehicle",
                    onAction = onAddVehicle
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.vehicles, key = { it.id }) { vehicle ->
                        VehicleSummaryCard(
                            vehicle = vehicle,
                            onClick = { onOpenVehicleDetail(vehicle.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleSummaryCard(
    vehicle: VehicleSummaryRow,
    onClick: () -> Unit
) {
    val (statusLabel, pillStyle, stripeColor) = when {
        vehicle.latestServiceStatus == "IN_PROGRESS" -> Triple("In Service", PillStyle.WARNING, com.example.ui.theme.GarageSunsetOrange)
        vehicle.latestServiceStatus == "PENDING" -> Triple("Queued", PillStyle.WARNING, com.example.ui.theme.GarageOrange)
        vehicle.pendingAmountPaise > 0L -> Triple("Payment Due", PillStyle.ERROR, GarageError)
        vehicle.latestServiceStatus == "COMPLETED" -> Triple("Delivered", PillStyle.SUCCESS, com.example.ui.theme.GarageEmerald)
        else -> Triple("Registered", PillStyle.INFO, com.example.ui.theme.GarageElectricBlue)
    }

    GarageCard(
        accentStripeColor = stripeColor,
        onClick = onClick,
        modifier = Modifier.testTag("vehicle_card_${vehicle.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EntityPhotoThumbnail(
                photoPath = vehicle.photoPath,
                fallbackIcon = if (vehicle.vehicleType == "SCOOTER") Icons.Filled.Moped else Icons.Filled.TwoWheeler,
                fallbackBg = GarageSoftBlue,
                fallbackTint = GarageElectricBlue,
                contentDescription = "${vehicle.brand} ${vehicle.model} photo",
                size = 58.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RegPlateBadge(regNumber = vehicle.registrationNumber)
                    StatusPill(text = statusLabel, style = pillStyle, showDot = true)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${vehicle.brand} ${vehicle.model}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GarageNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusPill(
                        text = if (vehicle.vehicleType == "SCOOTER") "Scooter" else "Motorcycle",
                        style = if (vehicle.vehicleType == "SCOOTER") PillStyle.VIOLET else PillStyle.INFO
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = GarageDivider)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = vehicle.ownerName,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = GarageTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = vehicle.lastServiceDate?.let { "Last: ${DateFormatter.formatShortDate(it)}" } ?: "No visits yet",
                style = MaterialTheme.typography.bodySmall,
                color = GarageTextSecondary
            )
        }
    }
}

@Composable
fun AddEditVehicleScreen(
    vehicleId: Long,
    preselectedCustomerId: Long,
    viewModel: VehiclesViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val customers by viewModel.allCustomers.collectAsStateWithLifecycle()
    val existing by remember(vehicleId) { viewModel.observeVehicle(vehicleId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val dupError by viewModel.duplicateRegError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var initialized by remember(vehicleId) { mutableStateOf(vehicleId == 0L) }
    var regNumber by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("MOTORCYCLE") }
    var brand by remember { mutableStateOf("Honda") }
    var model by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var engineCc by remember { mutableStateOf("") }
    var odometer by remember { mutableStateOf("") }
    var selectedCustomerId by remember { mutableStateOf(preselectedCustomerId) }
    var notes by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf("") }

    var brandMenuOpen by remember { mutableStateOf(false) }
    var customerPickerOpen by remember { mutableStateOf(false) }
    var customerSearch by remember { mutableStateOf("") }

    var regError by remember { mutableStateOf<String?>(null) }
    var modelError by remember { mutableStateOf<String?>(null) }
    var customerError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(customers) {
        if (selectedCustomerId == 0L && customers.isNotEmpty() && vehicleId == 0L) {
            selectedCustomerId = customers.first().id
        }
    }

    LaunchedEffect(existing) {
        if (!initialized && existing != null) {
            val v = existing!!
            regNumber = v.registrationNumber
            vehicleType = v.vehicleType
            brand = v.brand
            model = v.model
            color = v.color
            engineCc = v.engineCc
            odometer = if (v.odometerKm > 0) v.odometerKm.toString() else ""
            selectedCustomerId = v.customerId
            notes = v.notes
            photoPath = v.photoPath
            initialized = true
        }
    }

    LaunchedEffect(Unit) { viewModel.clearDuplicateRegError() }

    val selectedCustomer = customers.find { it.id == selectedCustomerId }

    Scaffold(
        containerColor = GarageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GarageTopBar(
                title = if (vehicleId == 0L) "Add vehicle" else "Edit vehicle",
                onBack = onBack,
                trailingContent = {
                    Text("Two-Wheeler", style = MaterialTheme.typography.labelMedium, color = GarageTextSecondary)
                }
            )
        },
        bottomBar = {
            StickyFormActions(
                saveLabel = if (vehicleId == 0L) "Save vehicle" else "Update vehicle",
                onCancel = onBack,
                saveTestTag = "save_vehicle_button",
                onSave = {
                    regError = if (regNumber.trim().isEmpty()) "Registration number is required" else dupError
                    modelError = if (model.trim().isEmpty()) "Model name is required" else null
                    customerError = if (selectedCustomerId == 0L) "Select a customer owner" else null
                    if (regError == null && modelError == null && customerError == null) {
                        viewModel.saveVehicle(
                            VehicleEntity(
                                id = vehicleId,
                                customerId = selectedCustomerId,
                                registrationNumber = regNumber,
                                registrationCompact = "",
                                vehicleType = vehicleType,
                                brand = brand,
                                model = model.trim(),
                                color = color.trim(),
                                engineCc = engineCc.trim(),
                                odometerKm = odometer.toIntOrNull() ?: 0,
                                notes = notes.trim(),
                                photoPath = photoPath,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            )
                        ) { res ->
                            res.onSuccess { onSaved(it) }
                                .onFailure { err ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(err.message ?: "Failed to save vehicle")
                                    }
                                }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("vehicle_form_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GarageCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PhotoPickerCard(
                        photoPath = photoPath,
                        onPhotoChanged = { photoPath = it },
                        filePrefix = "vehicle",
                        title = "Vehicle photo",
                        subtitle = "Add a photo of the motorcycle or scooter from gallery or camera",
                        placeholderIcon = if (vehicleType == "SCOOTER") Icons.Filled.Moped else Icons.Filled.TwoWheeler,
                        accentColor = GarageElectricBlue,
                        softBgColor = GarageSoftBlue,
                        borderColor = GarageBlueBorder,
                        testTagPrefix = "vehicle_photo"
                    )

                    GarageFormField(
                        label = "Registration number",
                        value = regNumber,
                        onValueChange = {
                            regNumber = it.uppercase()
                            regError = null
                            viewModel.checkDuplicateReg(it, vehicleId)
                        },
                        placeholder = "PB 10 HD 4821",
                        required = true,
                        errorText = regError ?: dupError,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        testTag = "vehicle_reg_input"
                    )

                    // Vehicle Type segmented toggle (Motorcycle | Scooter only) matching Screen 06
                    Column {
                        Row {
                            Text("Vehicle type", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                            Text(" *", style = MaterialTheme.typography.labelLarge, color = GarageError)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf("MOTORCYCLE" to "Motorcycle", "SCOOTER" to "Scooter").forEach { (key, label) ->
                                val selected = vehicleType == key
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { vehicleType = key }
                                        .testTag("vehicle_type_$key"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GarageSoftBlue else GarageSurface,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) GarageNavy else GarageBorder
                                    )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (key == "MOTORCYCLE") Icons.Filled.TwoWheeler else Icons.Filled.Moped,
                                            contentDescription = null,
                                            tint = if (selected) GarageNavy else GarageTextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) GarageNavy else GarageTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Manufacturer Dropdown
                    Column {
                        Row {
                            Text("Vehicle manufacturer", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                            Text(" *", style = MaterialTheme.typography.labelLarge, color = GarageError)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GarageSurface,
                                border = BorderStroke(1.dp, GarageBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { brandMenuOpen = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(brand, style = MaterialTheme.typography.bodyLarge, color = GarageTextPrimary)
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Select manufacturer", tint = GarageTextSecondary)
                                }
                            }
                            DropdownMenu(
                                expanded = brandMenuOpen,
                                onDismissRequest = { brandMenuOpen = false },
                                containerColor = GarageSurface
                            ) {
                                VehiclesViewModel.TWO_WHEELER_BRANDS.forEach { b ->
                                    DropdownMenuItem(
                                        text = { Text(b, color = GarageTextPrimary) },
                                        onClick = {
                                            brand = b
                                            brandMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    GarageFormField(
                        label = "Model",
                        value = model,
                        onValueChange = {
                            model = it
                            modelError = null
                        },
                        placeholder = "e.g. Classic 350, Activa 6G, Splendor+",
                        required = true,
                        errorText = modelError,
                        testTag = "vehicle_model_input"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GarageFormField(
                            label = "Color",
                            value = color,
                            onValueChange = { color = it },
                            placeholder = "Pearl White",
                            modifier = Modifier.weight(1f)
                        )
                        GarageFormField(
                            label = "Engine CC",
                            value = engineCc,
                            onValueChange = { engineCc = it },
                            placeholder = "110cc",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    GarageFormField(
                        label = "Odometer (km)",
                        value = odometer,
                        onValueChange = { odometer = it.filter { ch -> ch.isDigit() } },
                        placeholder = "e.g. 18450",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Select Customer Picker
                    Column {
                        Row {
                            Text("Select customer", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                            Text(" *", style = MaterialTheme.typography.labelLarge, color = GarageError)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GarageSurface,
                            border = BorderStroke(1.dp, if (customerError != null) GarageError else GarageBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { customerPickerOpen = true }
                                .testTag("select_customer_picker")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = selectedCustomer?.let { "${it.fullName} (${it.phone})" } ?: "Tap to choose customer",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (selectedCustomer != null) GarageTextPrimary else GarageTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Choose customer", tint = GarageTextSecondary)
                            }
                        }
                        if (customerError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(customerError!!, style = MaterialTheme.typography.bodySmall, color = GarageError)
                        }
                    }

                    GarageFormField(
                        label = "Optional notes",
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Odometer reading, chassis note, or recurring issue...",
                        singleLine = false,
                        minLines = 3
                    )
                }
            }
        }
    }

    if (customerPickerOpen) {
        val filtered = remember(customers, customerSearch) {
            val q = customerSearch.trim().lowercase()
            if (q.isEmpty()) customers else customers.filter {
                it.fullName.lowercase().contains(q) ||
                    it.localName.lowercase().contains(q) ||
                    it.phone.replace(" ", "").contains(q.replace(" ", ""))
            }
        }
        AlertDialog(
            onDismissRequest = { customerPickerOpen = false },
            containerColor = GarageSurface,
            title = { Text("Select Vehicle Owner", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GarageSearchBar(
                        query = customerSearch,
                        onQueryChange = { customerSearch = it },
                        placeholder = "Search customer or phone..."
                    )
                    LazyColumn(
                        modifier = Modifier.height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.id }) { cust ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (cust.id == selectedCustomerId) GarageSoftBlue else GarageSurfaceLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedCustomerId = cust.id
                                        customerError = null
                                        customerPickerOpen = false
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (cust.localName.isNotBlank()) "${cust.fullName} · ${cust.localName}" else cust.fullName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GarageNavy
                                    )
                                    Text(cust.phone, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { customerPickerOpen = false }) {
                    Text("Close", color = GarageNavy)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleDetailScreen(
    vehicleId: Long,
    viewModel: VehiclesViewModel,
    onBack: () -> Unit,
    onEditVehicle: (Long) -> Unit,
    onAddService: (Long) -> Unit,
    onCreateInvoice: (Long) -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onOpenService: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit
) {
    val stateFlow = remember(vehicleId) { viewModel.observeVehicleDetail(vehicleId) }
    val state by stateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val vehicle = state.vehicle

    Scaffold(
        containerColor = GarageBackground,
        topBar = {
            GarageTopBar(
                title = "Vehicle details",
                onBack = onBack,
                trailingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(onClick = { onEditVehicle(vehicleId) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit vehicle", tint = GarageNavy)
                        }
                        Surface(
                            shape = CircleShape,
                            color = GarageSunsetOrange,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onAddService(vehicleId) }
                                .testTag("vehicle_add_service_button")
                        ) {
                            Text(
                                text = "+ Service",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (vehicle == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading vehicle history...", color = GarageTextSecondary)
            }
        } else {
            val latestStatus = state.services.firstOrNull()?.status
            val (statusLabel, statusStyle) = when {
                latestStatus == "IN_PROGRESS" -> "In Service" to PillStyle.WARNING
                latestStatus == "PENDING" -> "Queued" to PillStyle.WARNING
                state.outstandingPaise > 0L -> "Payment Due" to PillStyle.ERROR
                latestStatus == "COMPLETED" -> "Ready" to PillStyle.SUCCESS
                else -> "Active" to PillStyle.INFO
            }
            val heroStripe = when (statusStyle) {
                PillStyle.WARNING -> GarageSunsetOrange
                PillStyle.ERROR -> GarageError
                PillStyle.SUCCESS -> GarageEmerald
                else -> GarageElectricBlue
            }

            var showFullPhoto by remember { mutableStateOf(false) }
            val hasVehiclePhoto = remember(vehicle.photoPath) { MediaPhotoStore.exists(vehicle.photoPath) }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("vehicle_detail_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Vehicle Info Card
                item {
                    GarageCard(accentStripeColor = heroStripe) {
                        if (hasVehiclePhoto) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showFullPhoto = true }
                                    .testTag("vehicle_detail_photo")
                            ) {
                                AsyncImage(
                                    model = File(vehicle.photoPath),
                                    contentDescription = "${vehicle.brand} ${vehicle.model} photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text("View photo", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RegPlateBadge(regNumber = vehicle.registrationNumber)
                            StatusPill(text = statusLabel, style = statusStyle, showDot = true)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${vehicle.brand} ${vehicle.model}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = GarageNavy
                        )
                        val meta = listOf(
                            vehicle.vehicleType.lowercase().replaceFirstChar { it.uppercase() },
                            vehicle.color,
                            vehicle.engineCc,
                            if (vehicle.odometerKm > 0) "${vehicle.odometerKm} km" else ""
                        ).filter { it.isNotBlank() }.joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(meta, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                        }
                        if (vehicle.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(vehicle.notes, style = MaterialTheme.typography.bodySmall, color = GarageTextPrimary)
                        }
                        if (!hasVehiclePhoto) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GarageSoftBlue,
                                border = BorderStroke(1.dp, GarageBlueBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onEditVehicle(vehicleId) }
                                    .testTag("vehicle_detail_add_photo_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = GarageElectricBlue, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Add vehicle photo",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = GarageElectricBlue
                                    )
                                }
                            }
                        }

                        state.owner?.let { owner ->
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = GarageDivider)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenCustomer(owner.id) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (owner.localName.isNotBlank()) "${owner.fullName} · ${owner.localName}" else owner.fullName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy
                                    )
                                    Text(owner.phone, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = GarageSoftGreen,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${owner.phone}"))
                                            context.startActivity(intent)
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Call, contentDescription = "Call owner", tint = GarageSuccess, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // 2-Column Financial Summary
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GarageCard(
                            modifier = Modifier.weight(1f),
                            containerColor = GarageSoftBlue,
                            borderColor = GarageBlueBorder
                        ) {
                            Text("Total historical billing", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = GarageElectricBlue)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = CurrencyFormatter.formatInr(state.totalBilledPaise),
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                                color = GarageElectricBlue
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${state.services.size} visit${if (state.services.size == 1) "" else "s"} recorded",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = GarageElectricBlue.copy(alpha = 0.8f)
                            )
                        }

                        val hasDue = state.outstandingPaise > 0L
                        GarageCard(
                            modifier = Modifier.weight(1f),
                            containerColor = if (hasDue) GarageSoftRed else GarageSoftGreen,
                            borderColor = if (hasDue) GarageRedBorder else GarageGreenBorder
                        ) {
                            Text(
                                text = "Outstanding payment",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (hasDue) GarageError else GarageSuccess
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = CurrencyFormatter.formatInr(state.outstandingPaise),
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                                color = if (hasDue) GarageError else GarageSuccess
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (hasDue) "${state.latestDueInvoiceNumber ?: "Invoice"} due" else "All bills paid",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (hasDue) GarageError else GarageSuccess
                            )
                        }
                    }
                }

                // Quick Generate Invoice CTA
                item {
                    Button(
                        onClick = { onCreateInvoice(vehicleId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("vehicle_create_invoice_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GarageElectricBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create New Invoice for ${vehicle.registrationNumber}", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Spare parts previously used
                if (state.partsUsed.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Spare parts previously used")
                    }
                    item {
                        GarageCard(contentPadding = PaddingValues(14.dp)) {
                            val pillPalette = listOf(PillStyle.INFO, PillStyle.VIOLET, PillStyle.WARNING, PillStyle.SUCCESS)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.partsUsed.forEachIndexed { idx, part ->
                                    val qtySuffix = if (part.totalQuantity > 1) " (x${part.totalQuantity})" else ""
                                    StatusPill(
                                        text = "${part.itemName}$qtySuffix",
                                        style = pillPalette[idx % pillPalette.size]
                                    )
                                }
                            }
                        }
                    }
                }

                // Service history & invoices matching Screen 07
                item {
                    SectionHeader(title = "Service history & invoices")
                }

                if (state.services.isEmpty() && state.invoices.isEmpty()) {
                    item {
                        GarageCard {
                            Text(
                                text = "No service visits or invoices recorded yet for this vehicle.",
                                style = MaterialTheme.typography.bodySmall,
                                color = GarageTextSecondary
                            )
                        }
                    }
                } else {
                    val invoiceByService = state.invoices.filter { it.serviceId != null }.associateBy { it.serviceId!! }
                    items(state.services, key = { "svc_${it.id}" }) { service ->
                        val linkedInv = invoiceByService[service.id]
                        val cardStripe = when {
                            linkedInv != null && linkedInv.pendingAmountPaise > 0L -> GarageError
                            linkedInv != null || service.status == "COMPLETED" -> GarageEmerald
                            else -> GarageSunsetOrange
                        }
                        GarageCard(
                            accentStripeColor = cardStripe,
                            onClick = {
                                if (linkedInv != null) onOpenInvoice(linkedInv.id)
                                else onOpenService(service.id)
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val headerLine = buildString {
                                    append(DateFormatter.formatShortDate(service.serviceDate))
                                    if (linkedInv != null) append(" · ${linkedInv.invoiceNumber}")
                                }
                                Text(headerLine, style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                                val (badgeText, badgeStyle) = when {
                                    linkedInv != null && linkedInv.pendingAmountPaise > 0L ->
                                        "Pending ${CurrencyFormatter.formatInr(linkedInv.pendingAmountPaise)}" to PillStyle.ERROR
                                    linkedInv != null ->
                                        "Paid ${CurrencyFormatter.formatInr(linkedInv.grandTotalPaise)}" to PillStyle.SUCCESS
                                    service.status == "COMPLETED" ->
                                        "Completed · ${CurrencyFormatter.formatInr(service.estimatedTotalPaise)}" to PillStyle.SUCCESS
                                    else -> service.status.replace("_", " ") to PillStyle.WARNING
                                }
                                StatusPill(text = badgeText, style = badgeStyle)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = service.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GarageNavy
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = service.workPerformed.ifBlank { service.complaint },
                                style = MaterialTheme.typography.bodySmall,
                                color = GarageTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Labour: ${CurrencyFormatter.formatInr(service.labourChargesPaise)} · Parts: ${CurrencyFormatter.formatInr(service.partsTotalPaise)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GarageTextSecondary
                                )
                                if (linkedInv == null) {
                                    Text(
                                        text = "Edit service →",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy
                                    )
                                }
                            }
                        }
                    }

                    // Show any standalone invoices not tied to a service record
                    val standaloneInvoices = state.invoices.filter { it.serviceId == null }
                    items(standaloneInvoices, key = { "inv_${it.id}" }) { inv ->
                        GarageCard(
                            accentStripeColor = if (inv.paymentStatus == "PAID") GarageEmerald else GarageError,
                            onClick = { onOpenInvoice(inv.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${DateFormatter.formatShortDate(inv.invoiceDate)} · ${inv.invoiceNumber}", style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                                StatusPill(
                                    text = if (inv.paymentStatus == "PAID") "Paid ${CurrencyFormatter.formatInr(inv.grandTotalPaise)}" else "Due ${CurrencyFormatter.formatInr(inv.pendingAmountPaise)}",
                                    style = if (inv.paymentStatus == "PAID") PillStyle.SUCCESS else PillStyle.ERROR
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Direct Workshop Bill", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                            if (inv.notes.isNotBlank()) {
                                Text(inv.notes, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                            }
                        }
                    }
                }
            }

            if (showFullPhoto && hasVehiclePhoto) {
                FullScreenPhotoDialog(
                    photoPath = vehicle.photoPath,
                    title = "${vehicle.brand} ${vehicle.model} (${vehicle.registrationNumber})",
                    onDismiss = { showFullPhoto = false }
                )
            }
        }
    }
}
