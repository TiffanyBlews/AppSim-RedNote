package com.example.rednote_sim.data.repository

import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductRepository(private val dataLoader: JsonDataLoader) {
    suspend fun getProducts(): List<Product> = withContext(Dispatchers.IO) {
        dataLoader.loadProducts()
    }

    suspend fun getProductById(productId: String): Product? = withContext(Dispatchers.IO) {
        dataLoader.loadProducts().find { it.id == productId }
    }
}
