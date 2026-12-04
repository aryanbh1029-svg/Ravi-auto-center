package com.example.features.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateFormatter
import com.example.data.local.dao.CustomerSummaryRow
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.InvoiceItemEntity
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

enum class ReportPeriod(val label: String) {
    TODAY("Today"),
    WEEK("This Week"),
    MONTH("This Month"),
    YEAR("This Year")
}

data class TopPartRow(
    val name: String,
    val quantitySold: Int,
    val revenuePaise: Long
)

data class ReportsUiState(
    val period: ReportPeriod = ReportPeriod.MONTH,
    val settings: WorkshopSettingsEntity = WorkshopSettingsEntity(),
    val dailyRevenuePaise: Long = 0L,
    val periodRevenuePaise: Long = 0L,
    val periodInvoiceCount: Int = 0,
    val outstandingPaise: Long = 0L,
    val pendingInvoiceCount: Int = 0,
    val completedServices: Int = 0,
    val inProgressServices: Int = 0,
    val averageTicketPaise: Long = 0L,
    val labourRevenuePaise: Long = 0L,
    val sparePartsRevenuePaise: Long = 0L,
    val estimatedProfitPaise: Long = 0L,
    val stockValueOnHandPaise: Long = 0L,
    val topParts: List<TopPartRow> = emptyList(),
    val topCustomers: List<CustomerSummaryRow> = emptyList(),
    val revenueChart: List<BarChartPoint> = emptyList()
)

class ReportsViewModel(
    private val repository: GarageRepository
) : ViewModel() {

    private val _period = MutableStateFlow(ReportPeriod.MONTH)

    private val primaryStreams = combine(
        repository.observeAllInvoices(),
        repository.observeAllInvoiceItems(),
        repository.observeAllServices(),
        repository.observeAllProducts()
    ) { invoices, items, services, products ->
        RawReportsData(invoices, items, services, products)
    }

    val uiState: StateFlow<ReportsUiState> = combine(
        _period,
        primaryStreams,
        repository.observeCustomerSummaries(),
        repository.observeSettings()
    ) { period, raw, customers, settings ->
        val startToday = DateFormatter.startOfTodayMillis()
        val periodStart = when (period) {
            ReportPeriod.TODAY -> startToday
            ReportPeriod.WEEK -> DateFormatter.startOfWeekMillis()
            ReportPeriod.MONTH -> DateFormatter.startOfMonthMillis()
            ReportPeriod.YEAR -> DateFormatter.startOfYearMillis()
        }

        val periodInvoices = raw.invoices.filter { it.invoiceDate >= periodStart }
        val periodInvoiceIds = periodInvoices.map { it.id }.toSet()
        val periodItems = raw.invoiceItems.filter { it.invoiceId in periodInvoiceIds }

        val dailyRevenue = raw.invoices.filter { it.invoiceDate >= startToday }.sumOf { it.grandTotalPaise }
        val periodRevenue = periodInvoices.sumOf { it.grandTotalPaise }
        val pendingInvoices = raw.invoices.filter { it.pendingAmountPaise > 0L }
        val outstanding = pendingInvoices.sumOf { it.pendingAmountPaise }

        val periodServices = raw.services.filter { it.serviceDate >= periodStart }
        val completedCount = periodServices.count { it.status == "COMPLETED" }
        val inProgressCount = raw.services.count { it.status == "IN_PROGRESS" || it.status == "PENDING" }
        val avgTicket = if (periodInvoices.isNotEmpty()) periodRevenue / periodInvoices.size else 0L

        val labourRev = periodItems.filter { it.itemType == "LABOUR" }.sumOf { it.lineTotalPaise }
        val partsRev = periodItems.filter { it.itemType == "PART" }.sumOf { it.lineTotalPaise }
        val partsCost = periodItems.filter { it.itemType == "PART" }.sumOf { it.purchaseCostPaise * it.quantity }
        val discounts = periodInvoices.sumOf { it.discountPaise }
        val estimatedProfit = (labourRev + (partsRev - partsCost) - discounts).coerceAtLeast(0L)

        val stockValue = raw.products.sumOf { it.purchasePricePaise * it.currentStock }

        val topParts = periodItems
            .filter { it.itemType == "PART" }
            .groupBy { it.description }
            .map { (name, list) ->
                TopPartRow(
                    name = name,
                    quantitySold = list.sumOf { it.quantity },
                    revenuePaise = list.sumOf { it.lineTotalPaise }
                )
            }
            .sortedByDescending { it.quantitySold }
            .take(5)

        val topCustomers = customers
            .filter { it.totalSpentPaise > 0L }
            .sortedByDescending { it.totalSpentPaise }
            .take(5)

        val chart = buildMonthlyChart(raw.invoices)

        ReportsUiState(
            period = period,
            settings = settings,
            dailyRevenuePaise = dailyRevenue,
            periodRevenuePaise = periodRevenue,
            periodInvoiceCount = periodInvoices.size,
            outstandingPaise = outstanding,
            pendingInvoiceCount = pendingInvoices.size,
            completedServices = completedCount,
            inProgressServices = inProgressCount,
            averageTicketPaise = avgTicket,
            labourRevenuePaise = labourRev,
            sparePartsRevenuePaise = partsRev,
            estimatedProfitPaise = estimatedProfit,
            stockValueOnHandPaise = stockValue,
            topParts = topParts,
            topCustomers = topCustomers,
            revenueChart = chart
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReportsUiState()
    )

    fun selectPeriod(period: ReportPeriod) {
        _period.value = period
    }

    fun buildCsvReport(state: ReportsUiState): String {
        val sb = StringBuilder()
        sb.appendLine("GarageOS Workshop Financial Report - ${state.settings.businessName}")
        sb.appendLine("Period,${state.period.label}")
        sb.appendLine("Generated,${DateFormatter.formatDateTime(System.currentTimeMillis())}")
        sb.appendLine()
        sb.appendLine("Metric,Amount (INR)")
        sb.appendLine("Daily Revenue,${CurrencyFormatter.paiseToRupeesInput(state.dailyRevenuePaise)}")
        sb.appendLine("${state.period.label} Revenue,${CurrencyFormatter.paiseToRupeesInput(state.periodRevenuePaise)}")
        sb.appendLine("Outstanding Payments,${CurrencyFormatter.paiseToRupeesInput(state.outstandingPaise)}")
        sb.appendLine("Labour Revenue,${CurrencyFormatter.paiseToRupeesInput(state.labourRevenuePaise)}")
        sb.appendLine("Spare Parts Billed,${CurrencyFormatter.paiseToRupeesInput(state.sparePartsRevenuePaise)}")
        sb.appendLine("Estimated Profit,${CurrencyFormatter.paiseToRupeesInput(state.estimatedProfitPaise)}")
        sb.appendLine("Stock Value On Hand,${CurrencyFormatter.paiseToRupeesInput(state.stockValueOnHandPaise)}")
        sb.appendLine()
        sb.appendLine("Top Parts Used,Quantity,Revenue (INR)")
        state.topParts.forEach {
            sb.appendLine("\"${it.name}\",${it.quantitySold},${CurrencyFormatter.paiseToRupeesInput(it.revenuePaise)}")
        }
        sb.appendLine()
        sb.appendLine("Top Customers,Phone,Total Spent (INR),Pending (INR)")
        state.topCustomers.forEach {
            sb.appendLine("\"${it.fullName}\",${it.phone},${CurrencyFormatter.paiseToRupeesInput(it.totalSpentPaise)},${CurrencyFormatter.paiseToRupeesInput(it.pendingAmountPaise)}")
        }
        return sb.toString()
    }

    private fun buildMonthlyChart(invoices: List<InvoiceEntity>): List<BarChartPoint> {
        val points = mutableListOf<BarChartPoint>()
        for (i in 5 downTo 0) {
            val startCal = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -i)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = startCal.timeInMillis
            val end = (startCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
            val total = invoices.filter { it.invoiceDate in start until end }.sumOf { it.grandTotalPaise }
            points.add(BarChartPoint(DateFormatter.formatMonthShort(start), total, highlight = i == 0))
        }
        return points
    }

    private data class RawReportsData(
        val invoices: List<InvoiceEntity>,
        val invoiceItems: List<InvoiceItemEntity>,
        val services: List<ServiceEntity>,
        val products: List<ProductEntity>
    )

    companion object {
        fun factory(repository: GarageRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReportsViewModel(repository) as T
                }
            }
    }
}
