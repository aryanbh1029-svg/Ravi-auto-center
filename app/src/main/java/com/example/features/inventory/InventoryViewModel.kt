package com.example.features.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.InventoryTransactionEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.repository.GarageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InventoryUiState(
    val query: String = "",
    val selectedCategory: String = "All",
    val lowStockOnly: Boolean = false,
    val totalProducts: Int = 0,
    val lowStockCount: Int = 0,
    val products: List<ProductEntity> = emptyList(),
    val categories: List<String> = listOf("All")
)

class InventoryViewModel(
    private val repository: GarageRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _lowStockOnly = MutableStateFlow(false)

    val uiState: StateFlow<InventoryUiState> = combine(
        _query,
        _selectedCategory,
        _lowStockOnly,
        repository.observeAllProducts()
    ) { query, category, lowOnly, all ->
        val lowCount = all.count { it.currentStock <= it.lowStockThreshold }
        val categories = listOf("All") + all.map { it.category }.distinct().sorted()
        val q = query.trim().lowercase()
        val filtered = all.filter { p ->
            val matchQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.category.lowercase().contains(q) ||
                p.sku.lowercase().contains(q)
            val matchCat = category == "All" || p.category == category
            val matchLow = !lowOnly || p.currentStock <= p.lowStockThreshold
            matchQuery && matchCat && matchLow
        }
        InventoryUiState(
            query = query,
            selectedCategory = category,
            lowStockOnly = lowOnly,
            totalProducts = all.size,
            lowStockCount = lowCount,
            products = filtered,
            categories = categories
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InventoryUiState()
    )

    fun updateQuery(query: String) { _query.value = query }
    fun selectCategory(category: String) { _selectedCategory.value = category }
    fun toggleLowStockOnly() { _lowStockOnly.value = !_lowStockOnly.value }

    fun observeTransactions(productId: Long): StateFlow<List<InventoryTransactionEntity>> {
        return repository.observeProductTransactions(productId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun adjustStock(productId: Long, delta: Int, reason: String, userId: Long) {
        viewModelScope.launch {
            repository.adjustProductStock(productId, delta, reason, userId)
        }
    }

    fun saveProduct(product: ProductEntity, userId: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveProduct(product, userId)
            onDone()
        }
    }

    fun deleteProduct(product: ProductEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            onDone()
        }
    }

    companion object {
        val PRODUCT_CATEGORIES = listOf(
            "Lubricants & Oils",
            "Brakes & Cables",
            "Ignition & Electrical",
            "Filters",
            "Clutch & Drive",
            "Tyres & Tubes",
            "Body & Lights",
            "General Spares"
        )

        fun factory(repository: GarageRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return InventoryViewModel(repository) as T
                }
            }
    }
}
