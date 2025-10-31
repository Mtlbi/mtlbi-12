package com.billingpos.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val price: Double,
    val category: String = "",
    val barcode: String = "",
    val stockQuantity: Int = 0,
    val imageUrl: String = ""
)
