package com.example.segundo_parcial_progra3.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "rate_snapshots")
data class RateSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val base: String
)

data class RateSnapshotWithRates(
    @Embedded val snapshot: RateSnapshotEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "snapshotId"
    )
    val rates: List<ExchangeRateEntity>
)
