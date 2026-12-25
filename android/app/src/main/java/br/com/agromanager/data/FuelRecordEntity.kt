package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "fuel_records",
    foreignKeys = [ForeignKey(
        entity = MachineryEntity::class,
        parentColumns = ["id"],
        childColumns = ["machineryId"],
        onDelete = ForeignKey.RESTRICT
    )],
    indices = [Index("machineryId"), Index("occurredAt")]
)
data class FuelRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val machineryId: Long,
    val liters: Double,
    val totalCost: Double,
    val occurredAt: String,
    val meterAtRefuel: Double,
    val isFullTank: Boolean,
    val notes: String = ""
)
