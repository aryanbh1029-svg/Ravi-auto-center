package com.example.features.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.util.DateFormatter
import com.example.data.local.dao.CustomerSummaryRow
import com.example.data.local.dao.VehicleSummaryRow
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.ServiceEntity
import com.example.data.local.entity.WorkshopSettingsEntity
import com.example.data.repository.GarageRepository
import com.example.ui.components.BarChartPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

enum class RevenueChartPeriod(val label: String) {
    WEEKLY("7 Days"),
    MONTHLY("6 Months")
}

data class RecentActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val isPaid: Boolean,
    val isPendingPayment: Boolean,
    val timestamp: Long,
    val vehicleId: Long,
    val invoiceId: Long? = null
)

data class DashboardUiState(
    val settings: WorkshopSettingsEntity = WorkshopSettingsEntity(),
    val todayRevenuePaise: Long = 0L,
    val monthlyRevenuePaise: Long = 0L,
    val pendingPaymentsPaise: Long = 0L,
    val pendingInvoicesCount: Int = 0,
    val totalCustomers: Int = 0,
    val totalVehicles: Int = 0,
    val todayJobsCount: Int = 0,
    val todayCompletedCount: Int = 0,
    val pendingVehiclesCount: Int = 0,
    val lowStockProducts: List<ProductEntity> = emptyList(),
    val recentActivities: List<RecentActivityItem> = emptyList(),
    val recentTransactions: List<InvoiceEntity> = emptyList(),
    val chartPeriod: RevenueChartPeriod = RevenueChartPeriod.WEEKLY,
    val chartPoints: List<BarChartPoint> = emptyList(),
    val showTodayRevenueHero: Boolean = false
)

data class GlobalSearchUiState(
    val query: String = "",
    val vehicles: List<VehicleSummaryRow> = emptyList(),
    val customers: List<CustomerSummaryRow> = emptyList(),
    val invoices: List<InvoiceEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList()
)

class DashboardViewModel(
    private val repository: GarageRepository
) : ViewModel() {

    private val _chartPeriod = MutableStateFlow(RevenueChartPeriod.WEEKLY)
    private val _showTodayHero = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")

    private val coreCountsFlow = combine(
        repository.observeSettings(),
        repository.observeCustomerCount(),
        repository.observeVehicleCount(),
        repository.observeLowStockProducts()
    ) { settings, customers, vehicles, lowStock ->
        CoreCounts(settings, customers, vehicles, lowStock)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        coreCountsFlow,
        repository.observeAllServices(),
        repository.observeAllInvoices(),
        _chartPeriod,
        _showTodayHero
    ) { counts, services, invoices, chartPeriod, showTodayHero ->
        val startToday = DateFormatter.startOfTodayMillis()
        val startMonth = DateFormatter.startOfMonthMillis()

        val todayRevenue = invoices.filter { it.invoiceDate >= startToday }.sumOf { it.grandTotalPaise }
        val monthlyRevenue = invoices.filter { it.invoiceDate >= startMonth }.sumOf { it.grandTotalPaise }
        val pendingInvoices = invoices.filter { it.pendingAmountPaise > 0L }
        val pendingTotal = pendingInvoices.sumOf { it.pendingAmountPaise }

        val todayServices = services.filter { it.serviceDate >= startToday }
        val activeJobsCount = services.count { it.status == "PENDING" || it.status == "IN_PROGRESS" }
        val todayJobsDisplay = maxOf(todayServices.size, activeJobsCount)
        val todayCompleted = todayServices.count { it.status == "COMPLETED" }

        val recentFeed = buildRecentActivity(services, invoices)
        val chart = buildChartPoints(invoices, chartPeriod)

        DashboardUiState(
            settings = counts.settings,
            todayRevenuePaise = todayRevenue,
            monthlyRevenuePaise = monthlyRevenue,
            pendingPaymentsPaise = pendingTotal,
            pendingInvoicesCount = pendingInvoices.size,
            totalCustomers = counts.customersCount,
            totalVehicles = counts.vehiclesCount,
            todayJobsCount = todayJobsDisplay,
            todayCompletedCount = todayCompleted,
            pendingVehiclesCount = activeJobsCount,
            lowStockProducts = counts.lowStock,
            recentActivities = recentFeed,
            recentTransactions = invoices.take(5),
            chartPeriod = chartPeriod,
            chartPoints = chart,
            showTodayRevenueHero = showTodayHero
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    val globalSearchState: StateFlow<GlobalSearchUiState> = combine(
        _searchQuery,
        repository.observeVehicleSummaries(),
        repository.observeCustomerSummaries(),
        repository.observeAllInvoices(),
        repository.observeAllProducts()
    ) { query, vehicles, customers, invoices, products ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            GlobalSearchUiState(
                query = query,
                vehicles = vehicles.take(4),
                customers = customers.take(4),
                invoices = invoices.take(3),
                products = products.take(3)
            )
        } else {
            val qLower = trimmed.lowercase()
            val qCompact = trimmed.uppercase().replace(Regex("[^A-Z0-9]"), "")
            GlobalSearchUiState(
                query = query,
                vehicles = vehicles.filter {
                    it.registrationNumber.lowercase().contains(qLower) ||
                        (qCompact.isNotEmpty() && it.registrationNumber.replace(" ", "").uppercase().contains(qCompact)) ||
                        it.model.lowercase().contains(qLower) ||
                        it.brand.lowercase().contains(qLower) ||
                        it.ownerName.lowercase().contains(qLower)
                },
                customers = customers.filter {
                    it.fullName.lowercase().contains(qLower) ||
                        it.localName.lowercase().contains(qLower) ||
                        it.phone.replace(" ", "").contains(qLower.replace(" ", ""))
                },
                invoices = invoices.filter {
                    it.invoiceNumber.lowercase().contains(qLower) ||
                        it.customerNameSnapshot.lowercase().contains(qLower) ||
                        it.vehicleRegSnapshot.lowercase().contains(qLower)
                },
                products = products.filter {
                    it.name.lowercase().contains(qLower) ||
                        it.category.lowercase().contains(qLower) ||
                        it.sku.lowercase().contains(qLower)
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GlobalSearchUiState()
    )

    fun setChartPeriod(period: RevenueChartPeriod) {
        _chartPeriod.value = period
    }

    fun toggleRevenueHeroPeriod() {
        _showTodayHero.value = !_showTodayHero.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun buildRecentActivity(
        services: List<ServiceEntity>,
        invoices: List<InvoiceEntity>
    ): List<RecentActivityItem> {
        val invoiceByService = invoices.filter { it.serviceId != null }.associateBy { it.serviceId!! }
        val items = mutableListOf<RecentActivityItem>()
        services.take(6).forEach { s ->
            val linkedInv = invoiceByService[s.id]
            val badge = when {
                s.status == "IN_PROGRESS" -> "In Service"
                s.status == "PENDING" -> "Queued"
                linkedInv != null && linkedInv.paymentStatus == "PAID" ->
                    "Paid ${com.example.core.util.CurrencyFormatter.formatInr(linkedInv.grandTotalPaise)}"
                linkedInv != null && linkedInv.pendingAmountPaise > 0L ->
                    "Due ${com.example.core.util.CurrencyFormatter.formatInr(linkedInv.pendingAmountPaise)}"
                else -> "Completed"
            }
            items.add(
                RecentActivityItem(
                    id = "svc_${s.id}",
                    title = s.vehicleModelSnapshot,
                    subtitle = "${s.customerNameSnapshot} · ${s.vehicleRegSnapshot}",
                    badgeText = badge,
                    isPaid = linkedInv?.paymentStatus == "PAID",
                    isPendingPayment = linkedInv != null && linkedInv.pendingAmountPaise > 0L && s.status == "COMPLETED",
                    timestamp = s.serviceDate,
                    vehicleId = s.vehicleId,
                    invoiceId = linkedInv?.id
                )
            )
        }
        return items
    }

    private fun buildChartPoints(
        invoices: List<InvoiceEntity>,
        period: RevenueChartPeriod
    ): List<BarChartPoint> {
        return when (period) {
            RevenueChartPeriod.WEEKLY -> {
                val points = mutableListOf<BarChartPoint>()
                for (daysBack in 6 downTo 0) {
                    val calStart = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, -daysBack)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val start = calStart.timeInMillis
                    val end = start + 86_400_000L
                    val total = invoices.filter { it.invoiceDate in start until end }.sumOf { it.grandTotalPaise }
                    points.add(
                        BarChartPoint(
                            label = DateFormatter.formatDayLabel(start),
                            valuePaise = total,
                            highlight = daysBack == 0
                        )
                    )
                }
                points
            }

            RevenueChartPeriod.MONTHLY -> {
                val points = mutableListOf<BarChartPoint>()
                for (monthsBack in 5 downTo 0) {
                    val calStart = Calendar.getInstance().apply {
                        set(Calendar.DAY_OF_MONTH, 1)
                        add(Calendar.MONTH, -monthsBack)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val start = calStart.timeInMillis
                    val calEnd = (calStart.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                    val end = calEnd.timeInMillis
                    val total = invoices.filter { it.invoiceDate in start until end }.sumOf { it.grandTotalPaise }
                    points.add(
                        BarChartPoint(
                            label = DateFormatter.formatMonthShort(start),
                            valuePaise = total,
                            highlight = monthsBack == 0
                        )
                    )
                }
                points
            }
        }
    }

    private data class CoreCounts(
        val settings: WorkshopSettingsEntity,
        val customersCount: Int,
        val vehiclesCount: Int,
        val lowStock: List<ProductEntity>
    )

    companion object {
        fun factory(repository: GarageRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DashboardViewModel(repository) as T
                }
            }
    }
}
