package com.example.segundo_parcial_progra3.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchangeRateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: RateSnapshotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRates(rates: List<ExchangeRateEntity>)

    @Transaction
    suspend fun insertSnapshotWithRates(
        snapshot: RateSnapshotEntity,
        rates: List<ExchangeRateEntity>
    ): Long {
        val snapshotId = insertSnapshot(snapshot)
        insertRates(rates.map { it.copy(snapshotId = snapshotId) })
        return snapshotId
    }

    @Transaction
    @Query("SELECT * FROM rate_snapshots ORDER BY id DESC LIMIT 1")
    suspend fun getLatestSnapshot(): RateSnapshotWithRates?

    @Transaction
    @Query("SELECT * FROM rate_snapshots ORDER BY id DESC LIMIT 1")
    fun observeLatestSnapshot(): Flow<RateSnapshotWithRates?>
}
