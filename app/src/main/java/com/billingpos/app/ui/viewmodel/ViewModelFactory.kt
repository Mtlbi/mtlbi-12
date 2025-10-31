package com.billingpos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.billingpos.app.data.repository.ProductRepository
import com.billingpos.app.data.repository.TransactionRepository

class ViewModelFactory(
    private val productRepository: ProductRepository,
    private val transactionRepository: TransactionRepository
) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(POSViewModel::class.java) -> {
                POSViewModel(productRepository, transactionRepository) as T
            }
            modelClass.isAssignableFrom(TransactionHistoryViewModel::class.java) -> {
                TransactionHistoryViewModel(transactionRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
