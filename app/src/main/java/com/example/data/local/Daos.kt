package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SupportedAppDao {
    @Query("SELECT * FROM supported_apps ORDER BY isBuiltIn DESC, displayName ASC")
    fun observeAllApps(): Flow<List<SupportedAppEntity>>

    @Query("SELECT * FROM supported_apps WHERE isEnabled = 1")
    suspend fun getEnabledAppsSnapshot(): List<SupportedAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(apps: List<SupportedAppEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(app: SupportedAppEntity)

    @Update
    suspend fun update(app: SupportedAppEntity)

    @Query("UPDATE supported_apps SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("DELETE FROM supported_apps WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomApp(id: String)

    @Query("SELECT COUNT(*) FROM supported_apps")
    suspend fun count(): Int
}

@Dao
interface OrderDecisionDao {
    @Query("SELECT * FROM order_decisions ORDER BY timestampMs DESC LIMIT 250")
    fun observeAllDecisions(): Flow<List<OrderDecisionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(decision: OrderDecisionEntity): Long

    @Query("DELETE FROM order_decisions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM order_decisions")
    suspend fun clearAll()
}
