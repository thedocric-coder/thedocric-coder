package com.platform.generated.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "ble_devices")
data class BleDeviceEntity(
    @PrimaryKey val address: String,
    val name: String,
    val rssi: Int,
    val timestamp: Long,
    val isConnected: Boolean
)

@Entity(tableName = "automation_rules")
data class AutomationRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetAddress: String,
    val triggerType: String, // e.g., "NEAR", "FAR"
    val actionType: String, // e.g., "WHATSAPP", "NOTIFICATION"
    val actionPayload: String,
    val isEnabled: Boolean
)

@Dao
interface AutomationDao {
    @Query("SELECT * FROM ble_devices ORDER BY timestamp DESC")
    fun getAllDevices(): Flow<List<BleDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: BleDeviceEntity)

    @Query("DELETE FROM ble_devices")
    suspend fun clearDevices()

    @Query("SELECT * FROM automation_rules")
    fun getAllRules(): Flow<List<AutomationRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: AutomationRuleEntity)

    @Query("DELETE FROM automation_rules WHERE id = :ruleId")
    suspend fun deleteRule(ruleId: Long)
}

@Database(entities = [BleDeviceEntity::class, AutomationRuleEntity::class], version = 1, exportSchema = false)
abstract class AutomationDatabase : RoomDatabase() {
    abstract fun automationDao(): AutomationDao
}