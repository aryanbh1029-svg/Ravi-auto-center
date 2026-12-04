package com.example.features.vehicles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.dao.PartUsageStat
import com.example.data.local.dao.VehicleSummaryRow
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

enum class VehicleFilter(val label: String) {
    ALL("All"),
    MOTORCYCLE("Motorcycles"),
    SCOOTER("Scooters"),
    IN_SERVICE("In Service"),
    PAYMENT_DUE("Payment Due")
}

data class VehicleListUiState(
    val query: String = "",
    val filter: VehicleFilter = VehicleFilter.ALL,
    val totalCount: Int = 0,
    val vehicles: List<VehicleSummaryRow> = emptyList()
)

data class VehicleDetailUiState(
    val vehicle: VehicleEntity? = null,
    val owner: CustomerEntity? = null,
    val services: List<ServiceEntity> = emptyList(),
    val invoices: List<InvoiceEntity> = emptyList(),
    val partsUsed: List<PartUsageStat> = emptyList(),
    val totalBilledPaise: Long = 0L,
    val outstandingPaise: Long = 0L,
    val latestDueInvoiceNumber: String? = null
)

class VehiclesViewModel(
    private val repository: GarageRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _filter = MutableStateFlow(VehicleFilter.ALL)
    private val _duplicateRegError = MutableStateFlow<String?>(null)
    val duplicateRegError: StateFlow<String?> = _duplicateRegError.asStateFlow()

    val allCustomers: StateFlow<List<CustomerEntity>> = repository.observeAllCustomers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val listUiState: StateFlow<VehicleListUiState> = combine(
        _query,
        _filter,
        repository.observeVehicleSummaries()
    ) { query, filter, all ->
        val qLower = query.trim().lowercase()
        val qCompact = query.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        val searched = if (qLower.isEmpty()) {
            all
        } else {
            all.filter {
                it.registrationNumber.lowercase().contains(qLower) ||
                    (qCompact.isNotEmpty() && it.registrationNumber.replace(" ", "").uppercase().contains(qCompact)) ||
                    it.brand.lowercase().contains(qLower) ||
                    it.model.lowercase().contains(qLower) ||
                    it.ownerName.lowercase().contains(qLower) ||
                    it.ownerPhone.replace(" ", "").contains(qLower.replace(" ", ""))
            }
        }
        val filtered = when (filter) {
            VehicleFilter.ALL -> searched
            VehicleFilter.MOTORCYCLE -> searched.filter { it.vehicleType == "MOTORCYCLE" }
            VehicleFilter.SCOOTER -> searched.filter { it.vehicleType == "SCOOTER" }
            VehicleFilter.IN_SERVICE -> searched.filter {
                it.latestServiceStatus == "IN_PROGRESS" || it.latestServiceStatus == "PENDING"
            }
            VehicleFilter.PAYMENT_DUE -> searched.filter { it.pendingAmountPaise > 0L }
        }
        VehicleListUiState(
            query = query,
            filter = filter,
            totalCount = all.size,
            vehicles = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VehicleListUiState()
    )

    fun updateQuery(query: String) {
        _query.value = query
    }

    fun updateFilter(filter: VehicleFilter) {
        _filter.value = filter
    }

    fun observeVehicle(vehicleId: Long) = repository.observeVehicle(vehicleId)

    fun observeVehicleDetail(vehicleId: Long): StateFlow<VehicleDetailUiState> {
        return combine(
            repository.observeVehicle(vehicleId),
            repository.observeAllCustomers(),
            repository.observeServicesForVehicle(vehicleId),
            repository.observeInvoicesForVehicle(vehicleId),
            repository.observePartsUsedForVehicle(vehicleId)
        ) { vehicle, customers, services, invoices, parts ->
            val owner = vehicle?.let { v -> customers.find { it.id == v.customerId } }
            val dueInv = invoices.firstOrNull { it.pendingAmountPaise > 0L }
            VehicleDetailUiState(
                vehicle = vehicle,
                owner = owner,
                services = services,
                invoices = invoices,
                partsUsed = parts,
                totalBilledPaise = invoices.sumOf { it.grandTotalPaise },
                outstandingPaise = invoices.sumOf { it.pendingAmountPaise },
                latestDueInvoiceNumber = dueInv?.invoiceNumber
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VehicleDetailUiState()
        )
    }

    fun checkDuplicateReg(regNumber: String, excludeId: Long) {
        viewModelScope.launch {
            val dup = repository.findDuplicateVehicle(regNumber, excludeId)
            _duplicateRegError.value = dup?.let {
                "Registration ${it.registrationNumber} is already registered (${it.brand} ${it.model})."
            }
        }
    }

    fun clearDuplicateRegError() {
        _duplicateRegError.value = null
    }

    fun saveVehicle(
        vehicle: VehicleEntity,
        onResult: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.saveVehicle(vehicle))
        }
    }

    companion object {
        val TWO_WHEELER_BRANDS = listOf(
            "Honda",
            "Royal Enfield",
            "Hero",
            "Bajaj",
            "TVS",
            "Suzuki",
            "Yamaha",
            "KTM",
            "Jawa",
            "Ather",
            "Ola Electric",
            "Vespa",
            "Other"
        )

        fun factory(repository: GarageRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return VehiclesViewModel(repository) as T
                }
            }
    }
}
