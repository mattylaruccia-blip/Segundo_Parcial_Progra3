package com.example.segundo_parcial_progra3.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["name"],
            childColumns = ["categoryName"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RateSnapshotEntity::class,
            parentColumns = ["id"],
            childColumns = ["rateSnapshotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["categoryName"]),
        Index(value = ["rateSnapshotId"])
    ]
)
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val categoryName: String,
    val priceUsd: Double,
    val rating: Double,
    val stock: Int,
    val thumbnail: String,
    val rateSnapshotId: Long
)

data class ProductWithRelations(
    @Embedded val product: ProductEntity,
    @Relation(
        parentColumn = "categoryName",
        entityColumn = "name"
    )
    val category: CategoryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val images: List<ProductImageEntity>,
    @Relation(
        entity = RateSnapshotEntity::class,
        parentColumn = "rateSnapshotId",
        entityColumn = "id"
    )
    val rateSnapshot: RateSnapshotWithRates
)
