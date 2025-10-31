package com.billingpos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.billingpos.app.data.entity.Product
import com.billingpos.app.data.entity.Transaction
import com.billingpos.app.data.entity.TransactionItem
import com.billingpos.app.data.repository.ProductRepository
import com.billingpos.app.data.repository.TransactionRepository
import com.billingpos.app.ui.model.CartItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class POSViewModel(
    private val productRepository: ProductRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()
    
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _taxRate = MutableStateFlow(0.08) // 8% tax
    val taxRate: StateFlow<Double> = _taxRate.asStateFlow()
    
    private val _discountAmount = MutableStateFlow(0.0)
    val discountAmount: StateFlow<Double> = _discountAmount.asStateFlow()
    
    val subtotal: StateFlow<Double> = _cartItems.map { items ->
        items.sumOf { it.totalPrice }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    
    val tax: StateFlow<Double> = combine(subtotal, _taxRate) { sub, rate ->
        sub * rate
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    
    val total: StateFlow<Double> = combine(subtotal, tax, _discountAmount) { sub, t, disc ->
        sub + t - disc
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    
    init {
        loadProducts()
        initializeSampleData()
    }
    
    private fun loadProducts() {
        viewModelScope.launch {
            productRepository.getAllProducts().collect { productList ->
                _products.value = productList
            }
        }
    }
    
    private fun initializeSampleData() {
        viewModelScope.launch {
            if (_products.value.isEmpty()) {
                productRepository.initializeSampleData()
            }
        }
    }
    
    fun searchProducts(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.isBlank()) {
                productRepository.getAllProducts().collect { productList ->
                    _products.value = productList
                }
            } else {
                productRepository.searchProducts(query).collect { productList ->
                    _products.value = productList
                }
            }
        }
    }
    
    fun addToCart(product: Product) {
        val currentCart = _cartItems.value.toMutableList()
        val existingItem = currentCart.find { it.product.id == product.id }
        
        if (existingItem != null) {
            val index = currentCart.indexOf(existingItem)
            currentCart[index] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            currentCart.add(CartItem(product, 1))
        }
        
        _cartItems.value = currentCart
    }
    
    fun removeFromCart(cartItem: CartItem) {
        val currentCart = _cartItems.value.toMutableList()
        currentCart.remove(cartItem)
        _cartItems.value = currentCart
    }
    
    fun updateCartItemQuantity(cartItem: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(cartItem)
            return
        }
        
        val currentCart = _cartItems.value.toMutableList()
        val index = currentCart.indexOf(cartItem)
        if (index != -1) {
            currentCart[index] = cartItem.copy(quantity = newQuantity)
            _cartItems.value = currentCart
        }
    }
    
    fun setDiscount(amount: Double) {
        _discountAmount.value = amount.coerceAtLeast(0.0)
    }
    
    fun completeSale(paymentMethod: String, onComplete: (Long) -> Unit) {
        viewModelScope.launch {
            val transaction = Transaction(
                subtotal = subtotal.value,
                tax = tax.value,
                discount = discountAmount.value,
                total = total.value,
                paymentMethod = paymentMethod
            )
            
            val transactionId = transactionRepository.insertTransaction(transaction)
            
            val transactionItems = _cartItems.value.map { cartItem ->
                TransactionItem(
                    transactionId = transactionId,
                    productId = cartItem.product.id,
                    productName = cartItem.product.name,
                    quantity = cartItem.quantity,
                    unitPrice = cartItem.product.price,
                    totalPrice = cartItem.totalPrice
                )
            }
            
            transactionRepository.insertTransactionItems(transactionItems)
            
            clearCart()
            onComplete(transactionId)
        }
    }
    
    fun clearCart() {
        _cartItems.value = emptyList()
        _discountAmount.value = 0.0
    }
}
