package com.example.features.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.AuthConfig
import com.example.core.util.DateFormatter
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.WorkshopSettingsEntity
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageFormField
import com.example.ui.components.GarageLogoMark
import com.example.ui.components.GarageTopBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PillStyle
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBlueBorder
import com.example.ui.theme.GarageDivider
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageEmerald
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageGreenBorder
import com.example.ui.theme.GarageIndigo
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageNavyDark
import com.example.ui.theme.GarageOrangeBorder
import com.example.ui.theme.GarageRedBorder
import com.example.ui.theme.GarageSkyBlue
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftCyan
import com.example.ui.theme.GarageSoftGreen
import com.example.ui.theme.GarageSoftOrange
import com.example.ui.theme.GarageSoftRed
import com.example.ui.theme.GarageSoftTeal
import com.example.ui.theme.GarageSoftViolet
import com.example.ui.theme.GarageSuccess
import com.example.ui.theme.GarageSunsetOrange
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageSurfaceLow
import com.example.ui.theme.GarageTeal
import com.example.ui.theme.GarageTextSecondary
import com.example.ui.theme.GarageViolet
import com.example.ui.theme.GarageVioletBorder
import com.example.ui.theme.GarageWarningText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MoreHubScreen(
    viewModel: SettingsViewModel,
    activeUser: UserEntity?,
    onOpenServices: () -> Unit,
    onOpenInvoices: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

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
                .testTag("more_hub_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text("More", style = MaterialTheme.typography.headlineMedium, color = GarageNavy)
                    Text("Workshop Operations, Reports & Settings", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                }
            }

            // Gradient Workshop Identity Banner
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenSettings)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(GarageNavyDark, GarageNavy, GarageIndigo)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            GarageLogoMark(size = 50.dp, showStatusDot = false)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    state.settings.businessName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                val contactLine = listOf(state.settings.address, state.settings.phone)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                    .ifBlank { "Tap to configure workshop address & phone" }
                                Text(
                                    contactLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = GarageEmerald.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, GarageEmerald.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(GarageEmerald)
                                        )
                                        Text(
                                            text = activeUser?.email?.ifBlank { AuthConfig.AUTHORIZED_EMAIL }
                                                ?: AuthConfig.AUTHORIZED_EMAIL,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            item { SectionHeader(title = "Workshop modules") }

            // Colorful 2x2 Module Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreModuleTile(
                            icon = Icons.Filled.Build,
                            title = "Service jobs",
                            subtitle = "Repair queue & tracking",
                            containerColor = GarageSoftOrange,
                            borderColor = GarageOrangeBorder,
                            accentColor = GarageSunsetOrange,
                            onClick = onOpenServices,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("more_services_row")
                        )
                        MoreModuleTile(
                            icon = Icons.Filled.ReceiptLong,
                            title = "Billing & PDF",
                            subtitle = "Invoices & payments",
                            containerColor = GarageSoftBlue,
                            borderColor = GarageBlueBorder,
                            accentColor = GarageElectricBlue,
                            onClick = onOpenInvoices,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("more_invoices_row")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreModuleTile(
                            icon = Icons.Filled.BarChart,
                            title = "Reports",
                            subtitle = "Revenue, profit & CSV",
                            containerColor = GarageSoftGreen,
                            borderColor = GarageGreenBorder,
                            accentColor = GarageSuccess,
                            onClick = onOpenReports,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("more_reports_row")
                        )
                        MoreModuleTile(
                            icon = Icons.Filled.Settings,
                            title = "Settings",
                            subtitle = "Account, password & backup",
                            containerColor = GarageSoftViolet,
                            borderColor = GarageVioletBorder,
                            accentColor = GarageViolet,
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("more_settings_row")
                        )
                    }
                }
            }

            item { SectionHeader(title = "Security") }

            item {
                GarageCard(
                    onClick = onLockApp,
                    containerColor = GarageSoftRed,
                    borderColor = GarageRedBorder,
                    modifier = Modifier.testTag("more_lock_row")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GarageError),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Lock GarageOS now", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GarageError)
                            Text("Require authorized Gmail & password to resume", style = MaterialTheme.typography.bodySmall, color = GarageError.copy(alpha = 0.8f))
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GarageError)
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreModuleTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    borderColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GarageNavy
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    activeUser: UserEntity?,
    onBack: () -> Unit,
    onSwitchUser: (Long) -> Unit,
    onLockApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showProfileEditor by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showPreferencesDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val isOwner = activeUser?.role == "OWNER"

    // SAF CreateDocument launcher for zero-permission JSON database backup
    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = viewModel.generateBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                    snackbarHostState.showSnackbar("Backup saved successfully with SHA-256 checksum.")
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("Backup export failed: ${e.message}")
                }
            }
        }
    }

    // SAF OpenDocument launcher for zero-permission JSON database restore
    val backupRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val content = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    }
                    val res = viewModel.restoreBackupJson(content)
                    res.onSuccess { msg -> snackbarHostState.showSnackbar(msg) }
                        .onFailure { err -> snackbarHostState.showSnackbar(err.message ?: "Restore failed") }
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("Unable to read backup file: ${e.message}")
                }
            }
        }
    }

    Scaffold(
        containerColor = GarageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GarageTopBar(
                title = "Settings",
                subtitle = "Workshop & Account",
                onBack = onBack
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
                    .testTag("settings_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Workshop Profile Card
                item {
                    GarageCard(
                        onClick = { showProfileEditor = true },
                        accentStripeColor = GarageElectricBlue,
                        modifier = Modifier.testTag("settings_workshop_profile_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            GarageLogoMark(size = 48.dp, showStatusDot = false)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.settings.businessName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GarageNavy
                                )
                                val profileSubtitle = listOf(state.settings.address, state.settings.phone)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                    .ifBlank { "Tap to configure address, phone & GSTIN" }
                                Text(
                                    text = profileSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GarageTextSecondary
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Edit workshop profile", tint = GarageTextSecondary)
                        }
                    }
                }

                // Authorized Gmail Account
                item {
                    SectionHeader(title = "Authorized Gmail account")
                }

                item {
                    GarageCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                        state.users.forEachIndexed { idx, user ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { editingUser = user }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                InitialsAvatar(initials = user.initials, indexSeed = idx, size = 42.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GarageNavy)
                                    Text(
                                        text = user.email.ifBlank { AuthConfig.AUTHORIZED_EMAIL },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GarageTextSecondary
                                    )
                                }
                                StatusPill(
                                    text = "Authorized",
                                    style = PillStyle.SUCCESS
                                )
                            }
                            if (idx < state.users.lastIndex) {
                                HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }

                // App & Data Card
                item {
                    SectionHeader(title = "App & data")
                }

                item {
                    GarageCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                        SettingsActionRow(
                            icon = Icons.Filled.Tune,
                            iconBg = GarageSoftViolet,
                            iconTint = GarageViolet,
                            title = "App preferences",
                            subtitle = "Currency: INR (${state.settings.currencySymbol}) · English/Hindi/Punjabi",
                            onClick = { showPreferencesDialog = true }
                        )
                        HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(horizontal = 16.dp))
                        val backupSub = if (state.preferences.lastBackupTimestamp > 0L) {
                            "Last backed up ${DateFormatter.formatDateTime(state.preferences.lastBackupTimestamp)}"
                        } else {
                            "Offline database · Tap to export or restore backup"
                        }
                        SettingsActionRow(
                            icon = Icons.Filled.CloudUpload,
                            iconBg = GarageSoftCyan,
                            iconTint = GarageSkyBlue,
                            title = "Data backup",
                            subtitle = backupSub,
                            onClick = { showBackupDialog = true },
                            testTag = "settings_backup_row"
                        )
                        HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Filled.Lock,
                            iconBg = GarageSoftOrange,
                            iconTint = GarageSunsetOrange,
                            title = "Security & password lock",
                            subtitle = if (state.preferences.pinLockEnabled) "Gmail & password required on launch" else "Sign-in lock disabled",
                            onClick = { showSecurityDialog = true },
                            testTag = "settings_security_row"
                        )
                        HorizontalDivider(color = GarageDivider, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Filled.Info,
                            iconBg = GarageSoftTeal,
                            iconTint = GarageTeal,
                            title = "About GarageOS",
                            subtitle = "Version 2.4.0 (Android) · Audit log",
                            onClick = { showAboutDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showProfileEditor) {
        WorkshopProfileDialog(
            initial = state.settings,
            onDismiss = { showProfileEditor = false },
            onSave = { updated ->
                viewModel.saveWorkshopProfile(updated) {
                    showProfileEditor = false
                    scope.launch { snackbarHostState.showSnackbar("Workshop profile updated") }
                }
            }
        )
    }

    editingUser?.let { u ->
        EditOwnerAccountDialog(
            user = u,
            onDismiss = { editingUser = null },
            onSave = { newName, currentPassword, newPassword, onError ->
                viewModel.updateUser(u.id, newName, currentPassword, newPassword) { res ->
                    res.onSuccess {
                        editingUser = null
                        scope.launch { snackbarHostState.showSnackbar("Account settings updated") }
                    }.onFailure { err ->
                        onError(err.message ?: "Unable to update account")
                    }
                }
            }
        )
    }

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            containerColor = GarageSurface,
            title = { Text("Database Backup & Restore", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Export a complete SHA-256 verified JSON backup of Ravi Auto Center (customers, bikes, services, invoices, payments, and inventory) or restore from a previous backup file.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GarageTextSecondary
                    )
                    Button(
                        onClick = {
                            showBackupDialog = false
                            val filename = "GarageOS_RaviAuto_Backup_${DateFormatter.formatNumericDate(System.currentTimeMillis()).replace("/", "-")}.json"
                            backupExportLauncher.launch(filename)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GarageNavy)
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Backup (.json)")
                    }
                    OutlinedButton(
                        onClick = {
                            showBackupDialog = false
                            backupRestoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, tint = GarageNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restore from Backup", color = GarageNavy)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBackupDialog = false }) { Text("Close", color = GarageTextSecondary) } }
        )
    }

    if (showSecurityDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            containerColor = GarageSurface,
            title = { Text("Security & Password Lock", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Require sign-in on launch", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                            Text("Restrict workshop data to the authorized Gmail account", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                        }
                        Switch(
                            checked = state.preferences.pinLockEnabled,
                            onCheckedChange = viewModel::togglePinLock,
                            colors = SwitchDefaults.colors(checkedTrackColor = GarageNavy)
                        )
                    }
                    Button(
                        onClick = {
                            showSecurityDialog = false
                            onLockApp()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GarageError)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lock App Immediately")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSecurityDialog = false }) { Text("Done", color = GarageNavy) } }
        )
    }

    if (showPreferencesDialog) {
        AlertDialog(
            onDismissRequest = { showPreferencesDialog = false },
            containerColor = GarageSurface,
            title = { Text("App Preferences", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Interface Language: English", style = MaterialTheme.typography.bodyMedium, color = GarageNavy)
                    Text("Customer Data Scripts: English, हिंदी (Hindi), ਪੰਜਾਬੀ (Punjabi)", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                    HorizontalDivider(color = GarageDivider)
                    Text("Currency: Indian Rupee (INR ₹)", style = MaterialTheme.typography.bodyMedium, color = GarageNavy)
                    Text("Numbering: Indian grouping (₹1,48,600) with exact paise storage.", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                    HorizontalDivider(color = GarageDivider)
                    Text("Storage Mode: Offline-first local SQLite (Room)", style = MaterialTheme.typography.bodyMedium, color = GarageNavy)
                }
            },
            confirmButton = { TextButton(onClick = { showPreferencesDialog = false }) { Text("Close", color = GarageNavy) } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = GarageSurface,
            title = { Text("About GarageOS & Audit Log", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("GarageOS v2.4.0 (Android)", style = MaterialTheme.typography.titleSmall, color = GarageNavy)
                    Text("Built exclusively for ${state.settings.businessName} · Authorized single-Gmail two-wheeler workshop management suite.", style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
                    HorizontalDivider(color = GarageDivider)
                    Text("Recent inventory & billing audit entries", style = MaterialTheme.typography.labelLarge, color = GarageNavy)
                    if (state.recentAuditLogs.isEmpty()) {
                        Text(
                            text = "No inventory or billing transactions recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GarageTextSecondary
                        )
                    } else {
                        LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.recentAuditLogs, key = { it.id }) { log ->
                                Surface(shape = RoundedCornerShape(8.dp), color = GarageSurfaceLow) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(log.productNameSnapshot, style = MaterialTheme.typography.labelMedium, color = GarageNavy)
                                            Text("${log.referenceLabel} · ${DateFormatter.formatShortDate(log.createdAt)}", style = MaterialTheme.typography.labelSmall, color = GarageTextSecondary)
                                        }
                                        val sign = if (log.quantityDelta > 0) "+" else ""
                                        Text(
                                            text = "$sign${log.quantityDelta}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (log.quantityDelta >= 0) GarageSuccess else GarageError
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("Close", color = GarageNavy) } }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GarageNavy)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = GarageTextSecondary)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GarageTextSecondary)
    }
}

@Composable
private fun WorkshopProfileDialog(
    initial: WorkshopSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (WorkshopSettingsEntity) -> Unit
) {
    var businessName by remember { mutableStateOf(initial.businessName) }
    var address by remember { mutableStateOf(initial.address) }
    var phone by remember { mutableStateOf(initial.phone) }
    var gstNumber by remember { mutableStateOf(initial.gstNumber) }
    var invoicePrefix by remember { mutableStateOf(initial.invoicePrefix) }
    var defaultTax by remember { mutableStateOf(initial.defaultTaxPercent.toString()) }
    var footerNote by remember { mutableStateOf(initial.invoiceFooterNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GarageSurface,
        title = { Text("Workshop Profile & Invoice", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GarageFormField(label = "Business name", value = businessName, onValueChange = { businessName = it }, required = true)
                GarageFormField(label = "Workshop address", value = address, onValueChange = { address = it })
                GarageFormField(label = "Contact phone", value = phone, onValueChange = { phone = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                GarageFormField(label = "GSTIN (optional)", value = gstNumber, onValueChange = { gstNumber = it.uppercase() })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GarageFormField(label = "Invoice prefix", value = invoicePrefix, onValueChange = { invoicePrefix = it }, modifier = Modifier.weight(1.3f))
                    GarageFormField(
                        label = "Default Tax %",
                        value = defaultTax,
                        onValueChange = { defaultTax = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                GarageFormField(label = "Invoice footer note", value = footerNote, onValueChange = { footerNote = it }, singleLine = false, minLines = 2)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = GarageTextSecondary) } },
        confirmButton = {
            Button(
                onClick = {
                    if (businessName.isNotBlank()) {
                        onSave(
                            initial.copy(
                                businessName = businessName.trim(),
                                address = address.trim(),
                                phone = phone.trim(),
                                gstNumber = gstNumber.trim(),
                                invoicePrefix = invoicePrefix.ifBlank { "INV-2026-" },
                                defaultTaxPercent = (defaultTax.toIntOrNull() ?: 0).coerceIn(0, 28),
                                invoiceFooterNote = footerNote.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GarageNavy)
            ) { Text("Save") }
        }
    )
}

@Composable
private fun EditOwnerAccountDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onSave: (String, String?, String?, (String) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GarageSurface,
        title = { Text("Authorized Account", style = MaterialTheme.typography.titleLarge, color = GarageNavy) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GarageSoftBlue,
                    border = BorderStroke(1.dp, GarageBlueBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("Authorized Gmail (Locked)", style = MaterialTheme.typography.labelSmall, color = GarageElectricBlue)
                        Text(
                            text = user.email.ifBlank { AuthConfig.AUTHORIZED_EMAIL },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = GarageNavy
                        )
                    }
                }
                GarageFormField(label = "Display name", value = name, onValueChange = { name = it; errorMessage = null }, required = true)
                HorizontalDivider(color = GarageDivider)
                Text("Change password (optional)", style = MaterialTheme.typography.labelLarge, color = GarageNavy)
                androidx.compose.material3.OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it; errorMessage = null },
                    label = { Text("Current password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                androidx.compose.material3.OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; errorMessage = null },
                    label = { Text("New password (min 6 chars)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                androidx.compose.material3.OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMessage = null },
                    label = { Text("Confirm new password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = GarageError
                    )
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = GarageTextSecondary) } },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Display name cannot be empty"
                        return@Button
                    }
                    if (newPassword.isNotEmpty() || confirmPassword.isNotEmpty()) {
                        if (currentPassword.isEmpty()) {
                            errorMessage = "Enter your current password to change it"
                            return@Button
                        }
                        if (newPassword.length < 6) {
                            errorMessage = "New password must be at least 6 characters"
                            return@Button
                        }
                        if (newPassword != confirmPassword) {
                            errorMessage = "New passwords do not match"
                            return@Button
                        }
                    }
                    onSave(
                        name.trim(),
                        currentPassword.ifEmpty { null },
                        newPassword.ifEmpty { null }
                    ) { msg -> errorMessage = msg }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GarageNavy)
            ) { Text("Save") }
        }
    )
}
