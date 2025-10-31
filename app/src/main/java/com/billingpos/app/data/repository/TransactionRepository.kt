package com.billingpos.app.data.repository

import com.billingpos.app.data.dao.TransactionDao
import com.billingpos.app.data.entity.Transaction
import com.billingpos.app.data.entity.TransactionItem
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val transactionDao: TransactionDao) {
    
    fun getAllTransactions(): Flow<List<Transaction>> = transactionDao.getAllTransactions()
    
    suspend fun getTransactionById(id: Long): Transaction? = transactionDao.getTransactionById(id)
    
    suspend fun getTransactionItems(transactionId: Long): List<TransactionItem> = 
        transactionDao.getTransactionItems(transactionId)
    
    suspend fun insertTransaction(transaction: Transaction): Long = 
        transactionDao.insertTransaction(transaction)
    
    suspend fun insertTransactionItems(items: List<TransactionItem>) = 
        transactionDao.insertTransactionItems(items)
    
    suspend fun deleteTransaction(transaction: Transaction) = 
        transactionDao.deleteTransaction(transaction)
}
