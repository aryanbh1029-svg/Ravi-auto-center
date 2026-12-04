package com.example.features.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.dao.VehicleSummaryRow
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.ServiceEntity
import com.example.data.local.entity.ServiceItemEntity
import com.example.data.repository.GarageRepository
import com.example.data.repository.ServicePartInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ServiceStatusFilter(val label: String, val key: String?) {
    ALL("All", null),
    PENDING("Pending", "PENDING"),
    IN_PROGRESS("In Progress", "IN_PROGRESS"),
    COMPLETED("Completed", "COMPLETED")
}

data class ServiceListUiState(
    val query: String = "",
    val filter: ServiceStatusFilter = ServiceStatusFilter.ALL,
    val services: List<ServiceEntity> = emptyList()
)

class ServicesViewModel(
    private val repository: GarageRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _filter = MutableStateFlow(ServiceStatusFilter.ALL)

    val allVehicles: StateFlow<List<VehicleSummaryRow>> = repository.observeVehicleSummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repository.observeAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val listUiState: StateFlow<ServiceListUiState> = combine(
        _query,
        _filter,
        repository.observeAllServices()
    ) { query, filter, services ->
        val q = query.trim().lowercase()
        val searched = if (q.isEmpty()) services else services.filter {
            it.vehicleRegSnapshot.lowercase().contains(q) ||
                it.vehicleModelSnapshot.lowercase().contains(q) ||
                it.customerNameSnapshot.lowercase().contains(q) ||
                it.title.lowercase().contains(q) ||
                it.complaint.lowercase().contains(q)
        }
        val filtered = if (filter.key == null) searched else searched.filter { it.status == filter.key }
        ServiceListUiState(query = query, filter = filter, services = filtered)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ServiceListUiState())

    fun updateQuery(query: String) {
        _query.value = query
    }

    fun updateFilter(filter: ServiceStatusFilter) {
        _filter.value = filter
    }

    suspend fun loadService(serviceId: Long): Pair<ServiceEntity, List<ServiceItemEntity>>? {
        return repository.getServiceWithItems(serviceId)
    }

    fun saveService(
        serviceId: Long,
        vehicleId: Long,
        serviceDate: Long,
        title: String,
        complaint: String,
        workPerformed: String,
        labourChargesPaise: Long,
        status: String,
        notes: String,
        odometerAtService: Int,
        parts: List<ServicePartInput>,
        performedByUserId: Long,
        onResult: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.saveServiceRecord(
                    serviceId = serviceId,
                    vehicleId = vehicleId,
                    serviceDate = serviceDate,
                    title = title,
                    complaint = complaint,
                    workPerformed = workPerformed,
                    labourChargesPaise = labourChargesPaise,
                    status = status,
                    notes = notes,
                    odometerAtService = odometerAtService,
                    parts = parts,
                    performedByUserId = performedByUserId
                )
            )
        }
    }

    fun updateStatus(serviceId: Long, newStatus: String, performedByUserId: Long) {
        viewModelScope.launch {
            repository.updateServiceStatus(serviceId, newStatus, performedByUserId)
        }
    }

    companion object {
        fun factory(repository: GarageRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ServicesViewModel(repository) as T
                }
            }
    }
}
