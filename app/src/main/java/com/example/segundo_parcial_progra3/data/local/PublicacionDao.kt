package com.example.segundo_parcial_progra3.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PublicacionDao {

    @Transaction
    @Query("SELECT * FROM posts ORDER BY id ASC")
    fun getPublicaciones(): Flow<List<PostWithRateSnapshot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Query("DELETE FROM posts")
    suspend fun deleteAllPosts()

    @Transaction
    suspend fun replaceAllPublicaciones(posts: List<PostEntity>) {
        deleteAllPosts()
        insertPosts(posts)
    }
}
