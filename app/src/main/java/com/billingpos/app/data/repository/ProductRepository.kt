package com.billingpos.app.data.repository

import com.billingpos.app.data.dao.ProductDao
import com.billingpos.app.data.entity.Product
import kotlinx.coroutines.flow.Flow

class ProductRepository(private val productDao: ProductDao) {
    
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()
    
    fun searchProducts(query: String): Flow<List<Product>> = productDao.searchProducts(query)
    
    suspend fun getProductById(id: Long): Product? = productDao.getProductById(id)
    
    suspend fun insertProduct(product: Product): Long = productDao.insertProduct(product)
    
    suspend fun insertProducts(products: List<Product>) = productDao.insertProducts(products)
    
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)
    
    suspend fun initializeSampleData() {
        val sampleProducts = listOf(
            Product(name = "Coffee", description = "Premium coffee beans", price = 4.99, category = "Beverages", stockQuantity = 100),
            Product(name = "Tea", description = "Green tea", price = 3.49, category = "Beverages", stockQuantity = 80),
            Product(name = "Sandwich", description = "Club sandwich", price = 7.99, category = "Food", stockQuantity = 50),
            Product(name = "Salad", description = "Caesar salad", price = 6.99, category = "Food", stockQuantity = 40),
            Product(name = "Juice", description = "Orange juice", price = 3.99, category = "Beverages", stockQuantity = 60),
            Product(name = "Muffin", description = "Blueberry muffin", price = 2.99, category = "Bakery", stockQuantity = 70),
            Product(name = "Croissant", description = "Butter croissant", price = 3.49, category = "Bakery", stockQuantity = 55),
            Product(name = "Water", description = "Bottled water", price = 1.99, category = "Beverages", stockQuantity = 150),
            Product(name = "Chips", description = "Potato chips", price = 2.49, category = "Snacks", stockQuantity = 90),
            Product(name = "Cookie", description = "Chocolate chip cookie", price = 1.99, category = "Bakery", stockQuantity = 100)
        )
        insertProducts(sampleProducts)
    }
}
