package com.example.segundo_parcial_progra3.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Transaction
    @Query("SELECT * FROM products ORDER BY id ASC")
    fun getProductos(): Flow<List<ProductWithRelations>>

    @Transaction
    @Query("SELECT * FROM products WHERE categoryName = :categoria ORDER BY id ASC")
    fun getProductosPorCategoria(categoria: String): Flow<List<ProductWithRelations>>

    @Query("SELECT name FROM categories ORDER BY name ASC")
    fun getCategorias(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImages(images: List<ProductImageEntity>)

    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()

    @Transaction
    suspend fun replaceAllProductos(
        categories: List<CategoryEntity>,
        products: List<ProductEntity>,
        images: List<ProductImageEntity>
    ) {
        insertCategories(categories)
        deleteAllProducts()
        insertProducts(products)
        insertImages(images)
    }
}
