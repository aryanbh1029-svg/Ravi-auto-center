package com.example.features.inventory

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateFormatter
import com.example.core.util.MediaPhotoStore
import com.example.data.local.entity.ProductEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.EntityPhotoThumbnail
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageFormField
import com.example.ui.components.GarageSearchBar
import com.example.ui.components.PhotoPickerCard
import com.example.ui.components.PillStyle
import com.example.ui.components.StatusPill
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageDivider
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageOrangeBorder
import com.example.ui.theme.GarageSoftOrange
import com.example.ui.theme.GarageSoftRed
import com.example.ui.theme.GarageSuccess
import com.example.ui.theme.GarageSunsetOrange
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageSurfaceLow
import com.example.ui.theme.GarageTextPrimary
import com.example.ui.theme.GarageTextSecondary
import java.io.File

@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel,
    activeUserId: Long
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var detailProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var deletingProduct by remember { mutableStateOf<ProductEntity?>(null) }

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
                .testTag("inventory_screen")
        ) {
            // Header matching Screen 10
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Inventory", style = MaterialTheme.typography.headlineMedium, color = GarageNavy)
                    Text(
                        text = "${state.totalProducts} spare parts · ${state.lowStockCount} low stock",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.lowStockCount > 0) GarageError else GarageTextSecondary
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.GarageSunsetOrange),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("add_inventory_item_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add item", style = MaterialTheme.typography.labelLarge)
                }
            }

            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                GarageSearchBar(
                    query = state.query,
                    onQueryChange = viewModel::updateQuery,
                    placeholder = "Search part name or category...",
                    testTag = "inventory_search_input"
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.lowStockOnly,
                        onClick = viewModel::toggleLowStockOnly,
                        label = { Text("Low Stock (${state.lowStockCount})", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GarageError,
                            selectedLabelColor = Color.White,
                            containerColor = GarageSoftRed,
                            labelColor = GarageError
                        ),
                        border = null
                    )
                }
                items(state.categories) { cat ->
                    val selected = state.selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectCategory(cat) },
                        label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = com.example.ui.theme.GarageElectricBlue,
                            selectedLabelColor = Color.White,
                            containerColor = GarageSurface,
                            labelColor = GarageTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = GarageBorder)
                    )
                }
            }

            if (state.products.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.Inventory2,
                    title = "No spare parts found",
                    subtitle = "Add engine oils, brake shoes, cables, and filters to track workshop stock.",
                    actionLabel = "Add spare part",
                    onAction = { showAddDialog = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.products, key = { it.id }) { product ->
                        val isLow = product.currentStock <= product.lowStockThreshold
                        val catColor = when {
                            product.category.contains("Oil", true) -> com.example.ui.theme.GarageSunsetOrange
                            product.category.contains("Brake", true) -> GarageError
                            product.category.contains("Ignition", true) -> com.example.ui.theme.GarageViolet
                            product.category.contains("Filter", true) -> com.example.ui.theme.GarageSkyBlue
                            product.category.contains("Clutch", true) -> com.example.ui.theme.GarageTeal
                            else -> com.example.ui.theme.GarageElectricBlue
                        }
                        val stockFraction = (product.currentStock.toFloat() / (product.lowStockThreshold * 3).coerceAtLeast(10)).coerceIn(0.06f, 1f)
                        val barColor = if (isLow) GarageError else if (product.currentStock <= product.lowStockThreshold * 2) com.example.ui.theme.GarageWarning else com.example.ui.theme.GarageEmerald

                        GarageCard(
                            accentStripeColor = if (isLow) GarageError else catColor,
                            onClick = { detailProduct = product },
                            modifier = Modifier.testTag("product_card_${product.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                EntityPhotoThumbnail(
                                    photoPath = product.photoPath,
                                    fallbackIcon = Icons.Filled.Inventory2,
                                    fallbackBg = catColor.copy(alpha = 0.12f),
                                    fallbackTint = catColor,
                                    contentDescription = "${product.name} photo",
                                    size = 56.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = product.category,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = catColor
                                    )
                                }
                                StatusPill(
                                    text = if (isLow) "Low: ${product.currentStock}" else "In Stock: ${product.currentStock}",
                                    style = if (isLow) PillStyle.ERROR else PillStyle.SUCCESS,
                                    showDot = true
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            // Visual stock level progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(GarageSurfaceLow)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(stockFraction)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(barColor)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                    Column {
                                        Text("Purchase", style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                                        Text(
                                            text = CurrencyFormatter.formatInr(product.purchasePricePaise),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = GarageTextPrimary
                                        )
                                    }
                                    Column {
                                        Text("Selling", style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                                        Text(
                                            text = CurrencyFormatter.formatInr(product.sellingPricePaise),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = GarageSuccess
                                        )
                                    }
                                }

                                // Vibrant Stock Adjustment Stepper
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = GarageSoftRed,
                                        border = BorderStroke(1.dp, com.example.ui.theme.GarageRedBorder),
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                viewModel.adjustStock(product.id, -1, "Quick stock out (-1)", activeUserId)
                                            }
                                            .testTag("stock_dec_${product.id}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Remove, contentDescription = "Decrease stock", tint = GarageError, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        text = product.currentStock.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = GarageNavy
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = com.example.ui.theme.GarageEmerald,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                viewModel.adjustStock(product.id, +1, "Quick stock in (+1)", activeUserId)
                                            }
                                            .testTag("stock_inc_${product.id}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Add, contentDescription = "Increase stock", tint = Color.White, modifier = Modifier.size(16.dp))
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

    // Add / Edit Product Dialog
    if (showAddDialog || editingProduct != null) {
        ProductFormDialog(
            initial = editingProduct,
            onDismiss = {
                showAddDialog = false
                editingProduct = null
            },
            onSave = { product ->
                viewModel.saveProduct(product, activeUserId) {
                    showAddDialog = false
                    editingProduct = null
                }
            }
        )
    }

    // Product Detail + Stock Movement History Dialog
    detailProduct?.let { prod ->
        val txFlow = remember(prod.id) { viewModel.observeTransactions(prod.id) }
        val transactions by txFlow.collectAsStateWithLifecycle()
        var showFullPhoto by remember(prod.id) { mutableStateOf(false) }
        val hasProdPhoto = remember(prod.photoPath) { MediaPhotoStore.exists(prod.photoPath) }

        AlertDialog(
            onDismissRequest = { detailProduct = null },
            containerColor = GarageSurface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(prod.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GarageNavy, modifier = Modifier.weight(1f))
                    Row {
                        TextButton(onClick = {
                            detailProduct = null
                            editingProduct = prod
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit part", tint = GarageNavy, modifier = Modifier.size(18.dp))
                        }
                        TextButton(onClick = {
                            detailProduct = null
                            deletingProduct = prod
                        }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete part", tint = GarageError, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (hasProdPhoto) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showFullPhoto = true }
                                .testTag("product_detail_photo")
                        ) {
                            AsyncImage(
                                model = File(prod.photoPath),
                                contentDescription = "${prod.name} photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    Text("Zoom", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                    Text("${prod.category} · Reorder at ${prod.lowStockThreshold} ${prod.unit}", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                    Text(
                        text = "Margin: ${CurrencyFormatter.formatInr(prod.sellingPricePaise - prod.purchasePricePaise)} per unit",
                        style = MaterialTheme.typography.labelLarge,
                        color = GarageSuccess
                    )
                    HorizontalDivider(color = GarageDivider)
                    Text("Stock movement history", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                    if (transactions.isEmpty()) {
                        Text("No stock movements recorded yet.", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                    } else {
                        LazyColumn(modifier = Modifier.height(190.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(transactions, key = { it.id }) { tx ->
                                Surface(shape = RoundedCornerShape(10.dp), color = GarageSurfaceLow) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(tx.referenceLabel.ifBlank { tx.transactionType }, style = MaterialTheme.typography.labelMedium, color = GarageNavy)
                                            Text(DateFormatter.formatDateTime(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            val sign = if (tx.quantityDelta > 0) "+" else ""
                                            Text(
                                                text = "$sign${tx.quantityDelta}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (tx.quantityDelta >= 0) GarageSuccess else GarageError
                                            )
                                            Text("Bal: ${tx.stockAfter}", style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detailProduct = null }) { Text("Close", color = GarageNavy) } }
        )

        if (showFullPhoto && hasProdPhoto) {
            FullScreenPhotoDialog(
                photoPath = prod.photoPath,
                title = prod.name,
                onDismiss = { showFullPhoto = false }
            )
        }
    }

    deletingProduct?.let { prod ->
        ConfirmActionDialog(
            title = "Delete spare part?",
            message = "Remove '${prod.name}' from inventory? Past invoices and service history snapshots will remain preserved.",
            confirmLabel = "Delete",
            isDestructive = true,
            onDismiss = { deletingProduct = null },
            onConfirm = {
                viewModel.deleteProduct(prod) { deletingProduct = null }
            }
        )
    }
}

@Composable
private fun ProductFormDialog(
    initial: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: InventoryViewModel.PRODUCT_CATEGORIES.first()) }
    var purchaseText by remember { mutableStateOf(initial?.let { CurrencyFormatter.paiseToRupeesInput(it.purchasePricePaise) } ?: "") }
    var sellingText by remember { mutableStateOf(initial?.let { CurrencyFormatter.paiseToRupeesInput(it.sellingPricePaise) } ?: "") }
    var stockText by remember { mutableStateOf(initial?.currentStock?.toString() ?: "10") }
    var thresholdText by remember { mutableStateOf(initial?.lowStockThreshold?.toString() ?: "5") }
    var unit by remember { mutableStateOf(initial?.unit ?: "pcs") }
    var photoPath by remember { mutableStateOf(initial?.photoPath ?: "") }
    var catMenuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GarageSurface,
        title = {
            Text(
                text = if (initial == null) "Add Spare Part" else "Edit Spare Part",
                style = MaterialTheme.typography.titleLarge,
                color = GarageNavy
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PhotoPickerCard(
                    photoPath = photoPath,
                    onPhotoChanged = { photoPath = it },
                    filePrefix = "product",
                    title = "Product photo",
                    subtitle = "Add spare part photo from gallery or camera",
                    placeholderIcon = Icons.Filled.Inventory2,
                    accentColor = GarageSunsetOrange,
                    softBgColor = GarageSoftOrange,
                    borderColor = GarageOrangeBorder,
                    compact = true,
                    testTagPrefix = "product_photo"
                )
                GarageFormField(label = "Part name", value = name, onValueChange = { name = it }, placeholder = "e.g. Motul 10W30 Oil", required = true, testTag = "product_name_input")
                Column {
                    Text("Category", style = MaterialTheme.typography.labelLarge, color = GarageTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GarageSurface,
                            border = BorderStroke(1.dp, GarageBorder),
                            modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).clickable { catMenuOpen = true }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(category, style = MaterialTheme.typography.bodyMedium, color = GarageTextPrimary)
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = GarageTextSecondary)
                            }
                        }
                        DropdownMenu(expanded = catMenuOpen, onDismissRequest = { catMenuOpen = false }, containerColor = GarageSurface) {
                            InventoryViewModel.PRODUCT_CATEGORIES.forEach { cat ->
                                DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; catMenuOpen = false })
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GarageFormField(
                        label = "Purchase (₹)",
                        value = purchaseText,
                        onValueChange = { purchaseText = it.filter { c -> c.isDigit() || c == '.' } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        testTag = "product_purchase_input"
                    )
                    GarageFormField(
                        label = "Selling (₹)",
                        value = sellingText,
                        onValueChange = { sellingText = it.filter { c -> c.isDigit() || c == '.' } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        testTag = "product_selling_input"
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GarageFormField(
                        label = "Current stock",
                        value = stockText,
                        onValueChange = { stockText = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    GarageFormField(
                        label = "Low alert at",
                        value = thresholdText,
                        onValueChange = { thresholdText = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                GarageFormField(label = "Unit", value = unit, onValueChange = { unit = it }, placeholder = "pcs, bottles, sets")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = GarageTextSecondary) } },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isNotEmpty()) {
                        onSave(
                            ProductEntity(
                                id = initial?.id ?: 0L,
                                name = name.trim(),
                                category = category,
                                sku = initial?.sku ?: "",
                                purchasePricePaise = CurrencyFormatter.rupeesToPaise(purchaseText),
                                sellingPricePaise = CurrencyFormatter.rupeesToPaise(sellingText),
                                currentStock = stockText.toIntOrNull() ?: 0,
                                lowStockThreshold = thresholdText.toIntOrNull() ?: 5,
                                unit = unit.ifBlank { "pcs" },
                                photoPath = photoPath,
                                createdAt = initial?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GarageNavy),
                modifier = Modifier.testTag("save_product_button")
            ) { Text("Save") }
        }
    )
}
