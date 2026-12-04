package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.di.AppContainer
import com.example.data.local.entity.UserEntity
import com.example.features.billing.BillingViewModel
import com.example.features.billing.CreateInvoiceScreen
import com.example.features.billing.InvoiceDetailScreen
import com.example.features.billing.InvoiceListScreen
import com.example.features.customers.AddEditCustomerScreen
import com.example.features.customers.CustomerListScreen
import com.example.features.customers.CustomerProfileScreen
import com.example.features.customers.CustomersViewModel
import com.example.features.dashboard.DashboardScreen
import com.example.features.dashboard.DashboardViewModel
import com.example.features.dashboard.GlobalSearchScreen
import com.example.features.inventory.InventoryScreen
import com.example.features.inventory.InventoryViewModel
import com.example.features.reports.ReportsScreen
import com.example.features.reports.ReportsViewModel
import com.example.features.services.CreateEditServiceScreen
import com.example.features.services.ServiceListScreen
import com.example.features.services.ServicesViewModel
import com.example.features.settings.MoreHubScreen
import com.example.features.settings.SettingsScreen
import com.example.features.settings.SettingsViewModel
import com.example.features.vehicles.AddEditVehicleScreen
import com.example.features.vehicles.VehicleDetailScreen
import com.example.features.vehicles.VehicleListScreen
import com.example.features.vehicles.VehiclesViewModel
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageEmerald
import com.example.ui.theme.GarageIndigo
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftGreen
import com.example.ui.theme.GarageSoftOrange
import com.example.ui.theme.GarageSoftViolet
import com.example.ui.theme.GarageSunsetOrange
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageTextSecondary
import com.example.ui.theme.GarageViolet

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val activeColor: Color,
    val indicatorColor: Color
)

private val bottomTabs = listOf(
    BottomNavTab(GarageRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, GarageElectricBlue, GarageSoftBlue),
    BottomNavTab(GarageRoutes.CUSTOMERS, "Customers", Icons.Filled.Group, Icons.Outlined.Group, GarageEmerald, GarageSoftGreen),
    BottomNavTab(GarageRoutes.VEHICLES, "Vehicles", Icons.Filled.TwoWheeler, Icons.Outlined.TwoWheeler, GarageIndigo, GarageSoftBlue),
    BottomNavTab(GarageRoutes.INVENTORY, "Inventory", Icons.Filled.Inventory2, Icons.Outlined.Inventory2, GarageSunsetOrange, GarageSoftOrange),
    BottomNavTab(GarageRoutes.MORE, "More", Icons.Filled.Menu, Icons.Outlined.Menu, GarageViolet, GarageSoftViolet)
)

@Composable
fun GarageMainShell(
    container: AppContainer,
    activeUser: UserEntity?,
    allUsers: List<UserEntity>,
    workshopName: String,
    onSwitchUser: (Long) -> Unit,
    onLockApp: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in GarageRoutes.topLevelRoutes

    val dashboardVm: DashboardViewModel = viewModel(factory = DashboardViewModel.factory(container.repository))
    val customersVm: CustomersViewModel = viewModel(factory = CustomersViewModel.factory(container.repository))
    val vehiclesVm: VehiclesViewModel = viewModel(factory = VehiclesViewModel.factory(container.repository))
    val servicesVm: ServicesViewModel = viewModel(factory = ServicesViewModel.factory(container.repository))
    val billingVm: BillingViewModel = viewModel(factory = BillingViewModel.factory(container.repository))
    val inventoryVm: InventoryViewModel = viewModel(factory = InventoryViewModel.factory(container.repository))
    val reportsVm: ReportsViewModel = viewModel(factory = ReportsViewModel.factory(container.repository))
    val settingsVm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(container.repository, container.preferences))

    val activeUserId = activeUser?.id ?: 1L

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = GarageBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                Box {
                    HorizontalDivider(color = GarageBorder)
                    NavigationBar(
                        containerColor = GarageSurface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = tab.activeColor,
                                    selectedTextColor = tab.activeColor,
                                    unselectedIconColor = GarageTextSecondary,
                                    unselectedTextColor = GarageTextSecondary,
                                    indicatorColor = tab.indicatorColor
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = GarageRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Home / Dashboard
            composable(GarageRoutes.HOME) {
                DashboardScreen(
                    viewModel = dashboardVm,
                    activeUser = activeUser,
                    allUsers = allUsers,
                    onOpenGlobalSearch = { navController.navigate(GarageRoutes.GLOBAL_SEARCH) },
                    onOpenCustomers = { navigateTopTab(GarageRoutes.CUSTOMERS) },
                    onOpenVehicles = { navigateTopTab(GarageRoutes.VEHICLES) },
                    onOpenServices = { navController.navigate(GarageRoutes.SERVICES_LIST) },
                    onOpenInventory = { navigateTopTab(GarageRoutes.INVENTORY) },
                    onOpenReports = { navController.navigate(GarageRoutes.REPORTS) },
                    onOpenPendingInvoices = { navController.navigate(GarageRoutes.invoicesList("PENDING")) },
                    onNewService = { navController.navigate(GarageRoutes.serviceForm()) },
                    onNewInvoice = { navController.navigate(GarageRoutes.createInvoice()) },
                    onAddCustomer = { navController.navigate(GarageRoutes.customerForm()) },
                    onAddVehicle = { navController.navigate(GarageRoutes.vehicleForm()) },
                    onOpenVehicleDetail = { id -> navController.navigate(GarageRoutes.vehicleDetail(id)) },
                    onOpenInvoiceDetail = { id -> navController.navigate(GarageRoutes.invoiceDetail(id)) },
                    onSwitchUser = onSwitchUser,
                    onLockApp = onLockApp
                )
            }

            // Global Search
            composable(GarageRoutes.GLOBAL_SEARCH) {
                GlobalSearchScreen(
                    viewModel = dashboardVm,
                    onBack = { navController.popBackStack() },
                    onOpenVehicle = { id -> navController.navigate(GarageRoutes.vehicleDetail(id)) },
                    onOpenCustomer = { id -> navController.navigate(GarageRoutes.customerProfile(id)) },
                    onOpenInvoice = { id -> navController.navigate(GarageRoutes.invoiceDetail(id)) },
                    onOpenInventory = { navigateTopTab(GarageRoutes.INVENTORY) }
                )
            }

            // 2. Customers Tab & Flows
            composable(GarageRoutes.CUSTOMERS) {
                CustomerListScreen(
                    viewModel = customersVm,
                    onAddCustomer = { navController.navigate(GarageRoutes.customerForm()) },
                    onOpenCustomerProfile = { id -> navController.navigate(GarageRoutes.customerProfile(id)) }
                )
            }
            composable(
                route = GarageRoutes.CUSTOMER_FORM,
                arguments = listOf(navArgument("customerId") { type = NavType.LongType; defaultValue = 0L })
            ) { entry ->
                val customerId = entry.arguments?.getLong("customerId") ?: 0L
                AddEditCustomerScreen(
                    customerId = customerId,
                    viewModel = customersVm,
                    workshopName = workshopName,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = GarageRoutes.CUSTOMER_PROFILE,
                arguments = listOf(navArgument("customerId") { type = NavType.LongType })
            ) { entry ->
                val customerId = entry.arguments?.getLong("customerId") ?: 0L
                CustomerProfileScreen(
                    customerId = customerId,
                    viewModel = customersVm,
                    onBack = { navController.popBackStack() },
                    onEditCustomer = { id -> navController.navigate(GarageRoutes.customerForm(id)) },
                    onAddVehicle = { cid -> navController.navigate(GarageRoutes.vehicleForm(customerId = cid)) },
                    onOpenVehicleDetail = { vid -> navController.navigate(GarageRoutes.vehicleDetail(vid)) },
                    onOpenInvoiceDetail = { invId -> navController.navigate(GarageRoutes.invoiceDetail(invId)) },
                    onDeleted = { navController.popBackStack() }
                )
            }

            // 3. Vehicles Tab & Flows
            composable(GarageRoutes.VEHICLES) {
                VehicleListScreen(
                    viewModel = vehiclesVm,
                    onAddVehicle = { navController.navigate(GarageRoutes.vehicleForm()) },
                    onOpenVehicleDetail = { id -> navController.navigate(GarageRoutes.vehicleDetail(id)) }
                )
            }
            composable(
                route = GarageRoutes.VEHICLE_FORM,
                arguments = listOf(
                    navArgument("vehicleId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("customerId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val vehicleId = entry.arguments?.getLong("vehicleId") ?: 0L
                val customerId = entry.arguments?.getLong("customerId") ?: 0L
                AddEditVehicleScreen(
                    vehicleId = vehicleId,
                    preselectedCustomerId = customerId,
                    viewModel = vehiclesVm,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = GarageRoutes.VEHICLE_DETAIL,
                arguments = listOf(navArgument("vehicleId") { type = NavType.LongType })
            ) { entry ->
                val vehicleId = entry.arguments?.getLong("vehicleId") ?: 0L
                VehicleDetailScreen(
                    vehicleId = vehicleId,
                    viewModel = vehiclesVm,
                    onBack = { navController.popBackStack() },
                    onEditVehicle = { id -> navController.navigate(GarageRoutes.vehicleForm(vehicleId = id)) },
                    onAddService = { vid -> navController.navigate(GarageRoutes.serviceForm(vehicleId = vid)) },
                    onCreateInvoice = { vid -> navController.navigate(GarageRoutes.createInvoice(vehicleId = vid)) },
                    onOpenCustomer = { cid -> navController.navigate(GarageRoutes.customerProfile(cid)) },
                    onOpenService = { sid -> navController.navigate(GarageRoutes.serviceForm(serviceId = sid)) },
                    onOpenInvoice = { invId -> navController.navigate(GarageRoutes.invoiceDetail(invId)) }
                )
            }

            // 4. Inventory Tab
            composable(GarageRoutes.INVENTORY) {
                InventoryScreen(
                    viewModel = inventoryVm,
                    activeUserId = activeUserId
                )
            }

            // 5. More Hub Tab
            composable(GarageRoutes.MORE) {
                MoreHubScreen(
                    viewModel = settingsVm,
                    activeUser = activeUser,
                    onOpenServices = { navController.navigate(GarageRoutes.SERVICES_LIST) },
                    onOpenInvoices = { navController.navigate(GarageRoutes.invoicesList()) },
                    onOpenReports = { navController.navigate(GarageRoutes.REPORTS) },
                    onOpenSettings = { navController.navigate(GarageRoutes.SETTINGS) },
                    onLockApp = onLockApp
                )
            }

            // Services Flows
            composable(GarageRoutes.SERVICES_LIST) {
                ServiceListScreen(
                    viewModel = servicesVm,
                    activeUserId = activeUserId,
                    onBack = { navController.popBackStack() },
                    onCreateService = { navController.navigate(GarageRoutes.serviceForm()) },
                    onEditService = { id -> navController.navigate(GarageRoutes.serviceForm(serviceId = id)) },
                    onCreateInvoiceForService = { vid, sid ->
                        navController.navigate(GarageRoutes.createInvoice(vehicleId = vid, serviceId = sid))
                    }
                )
            }
            composable(
                route = GarageRoutes.SERVICE_FORM,
                arguments = listOf(
                    navArgument("serviceId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("vehicleId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val serviceId = entry.arguments?.getLong("serviceId") ?: 0L
                val vehicleId = entry.arguments?.getLong("vehicleId") ?: 0L
                CreateEditServiceScreen(
                    serviceId = serviceId,
                    preselectedVehicleId = vehicleId,
                    activeUserId = activeUserId,
                    viewModel = servicesVm,
                    onBack = { navController.popBackStack() },
                    onSaved = { _, _ -> navController.popBackStack() }
                )
            }

            // Billing & Invoices Flows
            composable(
                route = GarageRoutes.INVOICES_LIST,
                arguments = listOf(navArgument("filter") { type = NavType.StringType; defaultValue = "ALL" })
            ) { entry ->
                val filter = entry.arguments?.getString("filter")
                InvoiceListScreen(
                    initialFilter = filter,
                    viewModel = billingVm,
                    onBack = { navController.popBackStack() },
                    onCreateInvoice = { navController.navigate(GarageRoutes.createInvoice()) },
                    onOpenInvoiceDetail = { id -> navController.navigate(GarageRoutes.invoiceDetail(id)) }
                )
            }
            composable(
                route = GarageRoutes.CREATE_INVOICE,
                arguments = listOf(
                    navArgument("vehicleId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("serviceId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val vehicleId = entry.arguments?.getLong("vehicleId") ?: 0L
                val serviceId = entry.arguments?.getLong("serviceId") ?: 0L
                CreateInvoiceScreen(
                    preselectedVehicleId = vehicleId,
                    preselectedServiceId = serviceId,
                    activeUserId = activeUserId,
                    viewModel = billingVm,
                    onBack = { navController.popBackStack() },
                    onInvoiceCreated = { newId ->
                        navController.popBackStack()
                        navController.navigate(GarageRoutes.invoiceDetail(newId))
                    },
                    onOpenInvoiceDetail = { id -> navController.navigate(GarageRoutes.invoiceDetail(id)) }
                )
            }
            composable(
                route = GarageRoutes.INVOICE_DETAIL,
                arguments = listOf(navArgument("invoiceId") { type = NavType.LongType })
            ) { entry ->
                val invoiceId = entry.arguments?.getLong("invoiceId") ?: 0L
                InvoiceDetailScreen(
                    invoiceId = invoiceId,
                    activeUserId = activeUserId,
                    viewModel = billingVm,
                    onBack = { navController.popBackStack() },
                    onOpenVehicle = { vid -> navController.navigate(GarageRoutes.vehicleDetail(vid)) }
                )
            }

            // Reports & Analytics
            composable(GarageRoutes.REPORTS) {
                ReportsScreen(
                    viewModel = reportsVm,
                    onBack = { navController.popBackStack() },
                    onOpenPendingInvoices = { navController.navigate(GarageRoutes.invoicesList("PENDING")) },
                    onOpenCustomer = { cid -> navController.navigate(GarageRoutes.customerProfile(cid)) }
                )
            }

            // Settings
            composable(GarageRoutes.SETTINGS) {
                SettingsScreen(
                    viewModel = settingsVm,
                    activeUser = activeUser,
                    onBack = { navController.popBackStack() },
                    onSwitchUser = onSwitchUser,
                    onLockApp = onLockApp
                )
            }
        }
    }
}
