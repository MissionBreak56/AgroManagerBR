package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "maintenance_records",
    foreignKeys = [ForeignKey(entity = MachineryEntity::class, parentColumns = ["id"], childColumns = ["machineryId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("machineryId")])
data class MaintenanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val machineryId: Long,
    val maintenanceType: String,
    val description: String,
    val performedAt: String,
    val meterAtService: Double? = null,
    val cost: Double = 0.0,
    val nextServiceAt: String = "",
    val notes: String = ""
)
