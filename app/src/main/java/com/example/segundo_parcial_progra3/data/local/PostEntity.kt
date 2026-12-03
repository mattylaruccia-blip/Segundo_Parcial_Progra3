package com.example.segundo_parcial_progra3.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "posts",
    foreignKeys = [
        ForeignKey(
            entity = RateSnapshotEntity::class,
            parentColumns = ["id"],
            childColumns = ["rateSnapshotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["rateSnapshotId"])]
)
data class PostEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val rateSnapshotId: Long
)

data class PostWithRateSnapshot(
    @Embedded val post: PostEntity,
    @Relation(
        entity = RateSnapshotEntity::class,
        parentColumn = "rateSnapshotId",
        entityColumn = "id"
    )
    val rateSnapshot: RateSnapshotWithRates
)
