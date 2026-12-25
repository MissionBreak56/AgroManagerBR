package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "harvest_records",
    foreignKeys = [ForeignKey(entity = HarvestEntity::class, parentColumns = ["id"], childColumns = ["harvestId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("harvestId")])
data class HarvestRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val harvestId: Long,
    val harvestedAt: String,
    val quantity: Double,
    val unit: String,
    val moisturePercent: Double? = null,
    val notes: String = ""
)
