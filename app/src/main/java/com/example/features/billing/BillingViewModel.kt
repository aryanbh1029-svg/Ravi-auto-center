package com.example.features.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.dao.VehicleSummaryRow
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.InvoiceItemEntity
import com.example.data.local.entity.PaymentEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.ServiceEntity
import com.example.data.local.entity.ServiceItemEntity
import com.example.data.local.entity.WorkshopSettingsEntity
import com.example.data.repository.GarageRepository
import com.example.data.repository.InvoiceLineInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class InvoiceFilter(val label: String) {
    ALL("All"),
    PENDING("Pending / Due"),
    PAID("Paid")
}

data class InvoiceListUiState(
    val query: String = "",
    val filter: InvoiceFilter = InvoiceFilter.ALL,
    val invoices: List<InvoiceEntity> = emptyList(),
    val totalCollectedPaise: Long = 0L,
    val totalPendingPaise: Long = 0L
)

data class InvoiceDetailUiState(
    val invoice: InvoiceEntity? = null,
    val items: List<InvoiceItemEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val settings: WorkshopSettingsEntity = WorkshopSettingsEntity()
)

class BillingViewModel(
    private val repository: GarageRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _filter = MutableStateFlow(InvoiceFilter.ALL)

    val allVehicles: StateFlow<List<VehicleSummaryRow>> = repository.observeVehicleSummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repository.observeAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentInvoices: StateFlow<List<InvoiceEntity>> = repository.observeAllInvoices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<WorkshopSettingsEntity> = repository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkshopSettingsEntity())

    val listUiState: StateFlow<InvoiceListUiState> = combine(
        _query,
        _filter,
        repository.observeAllInvoices()
    ) { query, filter, all ->
        val q = query.trim().lowercase()
        val searched = if (q.isEmpty()) all else all.filter {
            it.invoiceNumber.lowercase().contains(q) ||
                it.customerNameSnapshot.lowercase().contains(q) ||
                it.vehicleRegSnapshot.lowercase().contains(q) ||
                it.vehicleModelSnapshot.lowercase().contains(q)
        }
        val filtered = when (filter) {
            InvoiceFilter.ALL -> searched
            InvoiceFilter.PENDING -> searched.filter { it.pendingAmountPaise > 0L }
            InvoiceFilter.PAID -> searched.filter { it.paymentStatus == "PAID" }
        }
        InvoiceListUiState(
            query = query,
            filter = filter,
            invoices = filtered,
            totalCollectedPaise = all.sumOf { it.paidAmountPaise },
            totalPendingPaise = all.sumOf { it.pendingAmountPaise }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InvoiceListUiState()
    )

    fun updateQuery(query: String) {
        _query.value = query
    }

    fun updateFilter(filter: InvoiceFilter) {
        _filter.value = filter
    }

    fun applyInitialFilter(filterKey: String?) {
        _filter.value = when (filterKey?.uppercase()) {
            "PENDING" -> InvoiceFilter.PENDING
            "PAID" -> InvoiceFilter.PAID
            else -> InvoiceFilter.ALL
        }
    }

    fun observeInvoiceDetail(invoiceId: Long): StateFlow<InvoiceDetailUiState> {
        return combine(
            repository.observeInvoice(invoiceId),
            repository.observeInvoiceItems(invoiceId),
            repository.observePaymentsForInvoice(invoiceId),
            repository.observeSettings()
        ) { invoice, items, payments, workshopSettings ->
            InvoiceDetailUiState(
                invoice = invoice,
                items = items,
                payments = payments,
                settings = workshopSettings
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InvoiceDetailUiState()
        )
    }

    suspend fun loadServiceForBilling(serviceId: Long): Pair<ServiceEntity, List<ServiceItemEntity>>? {
        return repository.getServiceWithItems(serviceId)
    }

    suspend fun nextInvoiceNumber(): String = repository.previewNextInvoiceNumber()

    fun createInvoice(
        vehicleId: Long,
        serviceId: Long?,
        invoiceDate: Long,
        lines: List<InvoiceLineInput>,
        discountPaise: Long,
        taxPercent: Int,
        paymentMethod: String,
        paymentStatusSelection: String,
        partialPaidPaise: Long,
        notes: String,
        performedByUserId: Long,
        onResult: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.createInvoice(
                    vehicleId = vehicleId,
                    serviceId = serviceId,
                    invoiceDate = invoiceDate,
                    lines = lines,
                    discountPaise = discountPaise,
                    taxPercent = taxPercent,
                    paymentMethod = paymentMethod,
                    paymentStatusSelection = paymentStatusSelection,
                    partialPaidPaise = partialPaidPaise,
                    notes = notes,
                    performedByUserId = performedByUserId
                )
            )
        }
    }

    fun recordPayment(
        invoiceId: Long,
        amountPaise: Long,
        method: String,
        note: String,
        recordedByUserId: Long,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.recordAdditionalPayment(
                    invoiceId = invoiceId,
                    amountPaise = amountPaise,
                    paymentMethod = method,
                    referenceNote = note,
                    recordedByUserId = recordedByUserId
                )
            )
        }
    }

    companion object {
        fun factory(repository: GarageRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BillingViewModel(repository) as T
                }
            }
    }
}
