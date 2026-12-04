package com.example.features.customers

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateFormatter
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageFormField
import com.example.ui.components.GarageSearchBar
import com.example.ui.components.GarageTopBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PillStyle
import com.example.ui.components.RegPlateBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StickyFormActions
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftGreen
import com.example.ui.theme.GarageSoftOrange
import com.example.ui.theme.GarageSoftRed
import com.example.ui.theme.GarageSuccess
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageTextPrimary
import com.example.ui.theme.GarageTextSecondary
import com.example.ui.theme.GarageWarningText
import kotlinx.coroutines.launch

@Composable
fun CustomerListScreen(
    viewModel: CustomersViewModel,
    onAddCustomer: () -> Unit,
    onOpenCustomerProfile: (Long) -> Unit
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
                .testTag("customers_list_screen")
        ) {
            // Header matching Screen 03
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Customers",
                        style = MaterialTheme.typography.headlineMedium,
                        color = GarageNavy
                    )
                    Text(
                        text = "${state.totalCount} registered owners",
                        style = MaterialTheme.typography.bodySmall,
                        color = GarageTextSecondary
                    )
                }
                Button(
                    onClick = onAddCustomer,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.GarageElectricBlue),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("add_customer_button")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add customer", style = MaterialTheme.typography.labelLarge)
                }
            }

            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                GarageSearchBar(
                    query = state.query,
                    onQueryChange = viewModel::updateQuery,
                    placeholder = "Search name, phone, Hindi/Punjabi...",
                    testTag = "customers_search_input"
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CustomerFilter.entries) { filter ->
                    val selected = filter == state.filter
                    val chipColor = when (filter) {
                        CustomerFilter.ALL -> com.example.ui.theme.GarageElectricBlue
                        CustomerFilter.PENDING_DUES -> GarageError
                        CustomerFilter.TOP_SPENDERS -> com.example.ui.theme.GarageViolet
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

            if (state.customers.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.Group,
                    title = "No customers found",
                    subtitle = "Add your workshop customers in English, Hindi, or Punjabi.",
                    actionLabel = "Add customer",
                    onAction = onAddCustomer
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(state.customers, key = { _, item -> item.id }) { idx, customer ->
                        val initials = customer.fullName.trim().split(Regex("\\s+"))
                            .filter { it.isNotEmpty() }
                            .take(2)
                            .joinToString("") { it.first().uppercase() }
                            .ifEmpty { "CU" }
                        val stripe = if (customer.pendingAmountPaise > 0L) GarageError else com.example.ui.theme.GarageEmerald

                        GarageCard(
                            accentStripeColor = stripe,
                            onClick = { onOpenCustomerProfile(customer.id) },
                            modifier = Modifier.testTag("customer_card_${customer.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                InitialsAvatar(initials = initials, indexSeed = idx, size = 46.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = customer.fullName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (customer.localName.isNotBlank()) {
                                        Text(
                                            text = "· ${customer.localName}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = GarageTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = customer.phone,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GarageTextSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        StatusPill(
                                            text = "${customer.vehicleCount} Bike${if (customer.vehicleCount == 1) "" else "s"}",
                                            style = PillStyle.INFO
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = com.example.ui.theme.GarageElectricBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (customer.pendingAmountPaise > 0L) {
                                        StatusPill(
                                            text = "Due ${CurrencyFormatter.formatInr(customer.pendingAmountPaise)}",
                                            style = PillStyle.ERROR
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
}

@Composable
fun AddEditCustomerScreen(
    customerId: Long,
    viewModel: CustomersViewModel,
    workshopName: String,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val existing by remember(customerId) { viewModel.observeCustomer(customerId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val dupWarning by viewModel.duplicatePhoneWarning.collectAsStateWithLifecycle()

    var initialized by remember(customerId) { mutableStateOf(customerId == 0L) }
    var fullName by remember { mutableStateOf("") }
    var localName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existing) {
        if (!initialized && existing != null) {
            fullName = existing!!.fullName
            localName = existing!!.localName
            phone = existing!!.phone
            address = existing!!.address
            notes = existing!!.notes
            initialized = true
        }
    }

    LaunchedEffect(Unit) {
        viewModel.clearDuplicateWarning()
    }

    Scaffold(
        containerColor = GarageBackground,
        topBar = {
            GarageTopBar(
                title = if (customerId == 0L) "Add customer" else "Edit customer",
                onBack = onBack,
                trailingContent = {
                    Text(
                        text = workshopName,
                        style = MaterialTheme.typography.labelMedium,
                        color = GarageTextSecondary
                    )
                }
            )
        },
        bottomBar = {
            StickyFormActions(
                saveLabel = if (customerId == 0L) "Save customer" else "Update customer",
                onCancel = onBack,
                saveTestTag = "save_customer_button",
                onSave = {
                    nameError = if (fullName.trim().isEmpty()) "Customer name is required" else null
                    phoneError = if (phone.trim().length < 7) "Enter a valid mobile number" else null
                    if (nameError == null && phoneError == null) {
                        viewModel.saveCustomer(
                            id = customerId,
                            fullName = fullName,
                            localName = localName,
                            phone = phone,
                            address = address,
                            notes = notes
                        ) { onSaved() }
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
                .testTag("customer_form_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GarageCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    GarageFormField(
                        label = "Full name",
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            nameError = null
                        },
                        placeholder = "e.g. Sukhdev Singh / ਸੁਖਦੇਵ ਸਿੰਘ",
                        required = true,
                        helperText = "Supports English, Hindi, or Punjabi",
                        errorText = nameError,
                        testTag = "customer_name_input"
                    )

                    GarageFormField(
                        label = "Hindi / Punjabi name (optional)",
                        value = localName,
                        onValueChange = { localName = it },
                        placeholder = "e.g. ਸੁਖਦੇਵ ਸਿੰਘ or सुखदेव सिंह",
                        helperText = "Displayed alongside English name on customer cards"
                    )

                    GarageFormField(
                        label = "Mobile number",
                        value = phone,
                        onValueChange = {
                            phone = it
                            phoneError = null
                            viewModel.checkDuplicatePhone(it, customerId)
                        },
                        placeholder = "+91 98140 00000",
                        required = true,
                        leadingIcon = Icons.Filled.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        errorText = phoneError,
                        testTag = "customer_phone_input"
                    )

                    if (dupWarning != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GarageSoftOrange,
                            border = BorderStroke(1.dp, GarageWarningText.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = GarageWarningText, modifier = Modifier.size(18.dp))
                                Text(dupWarning!!, style = MaterialTheme.typography.bodySmall, color = GarageWarningText)
                            }
                        }
                    }

                    GarageFormField(
                        label = "Address",
                        value = address,
                        onValueChange = { address = it },
                        placeholder = "House no., Mohalla / Colony, Ludhiana",
                        singleLine = false,
                        minLines = 2
                    )

                    GarageFormField(
                        label = "Optional notes",
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Preferred oil brand, payment preference, or Hindi/Punjabi note...",
                        singleLine = false,
                        minLines = 3
                    )
                }
            }
        }
    }
}

@Composable
fun CustomerProfileScreen(
    customerId: Long,
    viewModel: CustomersViewModel,
    onBack: () -> Unit,
    onEditCustomer: (Long) -> Unit,
    onAddVehicle: (Long) -> Unit,
    onOpenVehicleDetail: (Long) -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit,
    onDeleted: () -> Unit
) {
    val stateFlow = remember(customerId) { viewModel.observeCustomerProfile(customerId) }
    val state by stateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val customer = state.customer

    Scaffold(
        containerColor = GarageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GarageTopBar(
                title = "Customer profile",
                onBack = onBack,
                trailingContent = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { onEditCustomer(customerId) },
                            modifier = Modifier.testTag("edit_customer_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit customer", tint = GarageNavy)
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_customer_button")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete customer", tint = GarageError)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (customer == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading customer...", color = GarageTextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("customer_profile_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header card
                item {
                    GarageCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                val initials = customer.fullName.trim().split(Regex("\\s+"))
                                    .filter { it.isNotEmpty() }.take(2)
                                    .joinToString("") { it.first().uppercase() }.ifEmpty { "CU" }
                                InitialsAvatar(initials = initials, indexSeed = customer.id.toInt(), size = 52.dp)
                                Column {
                                    Text(
                                        text = customer.fullName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy
                                    )
                                    if (customer.localName.isNotBlank()) {
                                        Text(customer.localName, style = MaterialTheme.typography.bodyMedium, color = GarageTextPrimary)
                                    }
                                    Text(customer.phone, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = GarageSoftGreen,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${customer.phone}"))
                                        context.startActivity(intent)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Call, contentDescription = "Call customer", tint = GarageSuccess, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        if (customer.address.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GarageTextSecondary, modifier = Modifier.size(16.dp))
                                Text(customer.address, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                            }
                        }
                        if (customer.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Notes, contentDescription = null, tint = GarageTextSecondary, modifier = Modifier.size(16.dp))
                                Text(customer.notes, style = MaterialTheme.typography.bodySmall, color = GarageTextPrimary)
                            }
                        }
                    }
                }

                // Financial KPI Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GarageCard(modifier = Modifier.weight(1f)) {
                            Text("Total spent", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.formatInr(state.totalSpentPaise),
                                style = MaterialTheme.typography.headlineSmall,
                                color = GarageNavy
                            )
                            Text("${state.invoices.size} invoices", style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                        }
                        GarageCard(
                            modifier = Modifier.weight(1f),
                            containerColor = if (state.pendingPaise > 0L) GarageSoftRed else GarageSoftGreen,
                            borderColor = if (state.pendingPaise > 0L) GarageError.copy(alpha = 0.25f) else GarageSuccess.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "Outstanding",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.pendingPaise > 0L) GarageError else GarageSuccess
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.formatInr(state.pendingPaise),
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (state.pendingPaise > 0L) GarageError else GarageSuccess
                            )
                            Text(
                                text = if (state.pendingPaise > 0L) "Payment due" else "All settled",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.pendingPaise > 0L) GarageError else GarageSuccess
                            )
                        }
                    }
                }

                // Registered Vehicles
                item {
                    SectionHeader(
                        title = "Registered bikes & scooters (${state.vehicles.size})",
                        actionLabel = "+ Add vehicle",
                        onActionClick = { onAddVehicle(customerId) }
                    )
                }
                if (state.vehicles.isEmpty()) {
                    item {
                        GarageCard {
                            Text("No vehicles linked to this owner yet.", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                        }
                    }
                } else {
                    items(state.vehicles, key = { "v_${it.id}" }) { vehicle ->
                        GarageCard(onClick = { onOpenVehicleDetail(vehicle.id) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    RegPlateBadge(regNumber = vehicle.registrationNumber)
                                    Text("${vehicle.brand} ${vehicle.model}", style = MaterialTheme.typography.titleMedium, color = GarageNavy)
                                    Text(
                                        text = listOf(vehicle.vehicleType.lowercase().replaceFirstChar { it.uppercase() }, vehicle.color, vehicle.engineCc)
                                            .filter { it.isNotBlank() }.joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GarageTextSecondary
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GarageTextSecondary)
                            }
                        }
                    }
                }

                // Previous Invoices
                item {
                    SectionHeader(title = "Previous invoices (${state.invoices.size})")
                }
                if (state.invoices.isEmpty()) {
                    item {
                        GarageCard {
                            Text("No invoices recorded yet.", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                        }
                    }
                } else {
                    items(state.invoices, key = { "inv_${it.id}" }) { inv ->
                        GarageCard(onClick = { onOpenInvoiceDetail(inv.id) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${inv.invoiceNumber} · ${inv.vehicleRegSnapshot}", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    Text(DateFormatter.formatShortDate(inv.invoiceDate), style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(CurrencyFormatter.formatInr(inv.grandTotalPaise), style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                                    StatusPill(
                                        text = if (inv.paymentStatus == "PAID") "Paid" else "Due ${CurrencyFormatter.formatInr(inv.pendingAmountPaise)}",
                                        style = if (inv.paymentStatus == "PAID") PillStyle.SUCCESS else PillStyle.ERROR
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && customer != null) {
        ConfirmActionDialog(
            title = "Delete customer?",
            message = "Delete ${customer.fullName}? Customers with linked vehicles or historical invoices are protected to preserve workshop records.",
            confirmLabel = "Delete",
            isDestructive = true,
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteCustomer(customerId) { result ->
                    result.onSuccess { onDeleted() }
                        .onFailure { err ->
                            scope.launch {
                                snackbarHostState.showSnackbar(err.message ?: "Unable to delete customer")
                            }
                        }
                }
            }
        )
    }
}
