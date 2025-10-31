package com.billingpos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.billingpos.app.data.entity.Transaction
import com.billingpos.app.data.entity.TransactionItem
import com.billingpos.app.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TransactionWithItems(
    val transaction: Transaction,
    val items: List<TransactionItem>
)

class TransactionHistoryViewModel(
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()
    
    private val _selectedTransaction = MutableStateFlow<TransactionWithItems?>(null)
    val selectedTransaction: StateFlow<TransactionWithItems?> = _selectedTransaction.asStateFlow()
    
    init {
        loadTransactions()
    }
    
    private fun loadTransactions() {
        viewModelScope.launch {
            transactionRepository.getAllTransactions().collect { transactionList ->
                _transactions.value = transactionList
            }
        }
    }
    
    fun loadTransactionDetails(transactionId: Long) {
        viewModelScope.launch {
            val transaction = transactionRepository.getTransactionById(transactionId)
            val items = transactionRepository.getTransactionItems(transactionId)
            
            if (transaction != null) {
                _selectedTransaction.value = TransactionWithItems(transaction, items)
            }
        }
    }
    
    fun clearSelectedTransaction() {
        _selectedTransaction.value = null
    }
}
