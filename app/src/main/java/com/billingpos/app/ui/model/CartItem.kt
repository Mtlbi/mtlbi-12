package com.billingpos.app.ui.model

import com.billingpos.app.data.entity.Product

data class CartItem(
    val product: Product,
    val quantity: Int = 1
) {
    val totalPrice: Double
        get() = product.price * quantity
}
