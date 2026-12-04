package com.example.features.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.dao.CustomerSummaryRow
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.ServiceEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.repository.GarageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CustomerFilter(val label: String) {
    ALL("All"),
    PENDING_DUES("Pending Dues"),
    TOP_SPENDERS("Top Spenders")
}

data class CustomerListUiState(
    val query: String = "",
    val filter: CustomerFilter = CustomerFilter.ALL,
    val totalCount: Int = 0,
    val customers: List<CustomerSummaryRow> = emptyList()
)

data class CustomerProfileUiState(
    val customer: CustomerEntity? = null,
    val vehicles: List<VehicleEntity> = emptyList(),
    val services: List<ServiceEntity> = emptyList(),
    val invoices: List<InvoiceEntity> = emptyList(),
    val totalSpentPaise: Long = 0L,
    val pendingPaise: Long = 0L
)

class CustomersViewModel(
    private val repository: GarageRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _filter = MutableStateFlow(CustomerFilter.ALL)
    private val _duplicatePhoneWarning = MutableStateFlow<String?>(null)
    val duplicatePhoneWarning: StateFlow<String?> = _duplicatePhoneWarning.asStateFlow()

    val listUiState: StateFlow<CustomerListUiState> = combine(
        _query,
        _filter,
        repository.observeCustomerSummaries()
    ) { query, filter, all ->
        val q = query.trim().lowercase()
        val searched = if (q.isEmpty()) {
            all
        } else {
            all.filter {
                it.fullName.lowercase().contains(q) ||
                    it.localName.lowercase().contains(q) ||
                    it.phone.replace(" ", "").contains(q.replace(" ", "")) ||
                    it.address.lowercase().contains(q)
            }
        }
        val filtered = when (filter) {
            CustomerFilter.ALL -> searched
            CustomerFilter.PENDING_DUES -> searched.filter { it.pendingAmountPaise > 0L }
                .sortedByDescending { it.pendingAmountPaise }
            CustomerFilter.TOP_SPENDERS -> searched.sortedByDescending { it.totalSpentPaise }
        }
        CustomerListUiState(
            query = query,
            filter = filter,
            totalCount = all.size,
            customers = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CustomerListUiState()
    )

    fun updateQuery(query: String) {
        _query.value = query
    }

    fun updateFilter(filter: CustomerFilter) {
        _filter.value = filter
    }

    fun observeCustomerProfile(customerId: Long): StateFlow<CustomerProfileUiState> {
        return combine(
            repository.observeCustomer(customerId),
            repository.observeVehiclesForCustomer(customerId),
            repository.observeServicesForCustomer(customerId),
            repository.observeInvoicesForCustomer(customerId)
        ) { customer, vehicles, services, invoices ->
            CustomerProfileUiState(
                customer = customer,
                vehicles = vehicles,
                services = services,
                invoices = invoices,
                totalSpentPaise = invoices.sumOf { it.grandTotalPaise },
                pendingPaise = invoices.sumOf { it.pendingAmountPaise }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CustomerProfileUiState()
        )
    }

    fun observeCustomer(customerId: Long) = repository.observeCustomer(customerId)

    fun checkDuplicatePhone(phone: String, excludeId: Long) {
        viewModelScope.launch {
            val dup = repository.findDuplicateCustomerByPhone(phone, excludeId)
            _duplicatePhoneWarning.value = dup?.let {
                "Phone number already exists for ${it.fullName} (${it.phone})."
            }
        }
    }

    fun clearDuplicateWarning() {
        _duplicatePhoneWarning.value = null
    }

    fun saveCustomer(
        id: Long,
        fullName: String,
        localName: String,
        phone: String,
        address: String,
        notes: String,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val savedId = repository.saveCustomer(
                CustomerEntity(
                    id = id,
                    fullName = fullName.trim(),
                    localName = localName.trim(),
                    phone = phone.trim(),
                    address = address.trim(),
                    notes = notes.trim()
                )
            )
            onSaved(savedId)
        }
    }

    fun deleteCustomer(customerId: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.deleteCustomerSafely(customerId))
        }
    }

    companion object {
        fun factory(repository: GarageRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CustomersViewModel(repository) as T
                }
            }
    }
}
