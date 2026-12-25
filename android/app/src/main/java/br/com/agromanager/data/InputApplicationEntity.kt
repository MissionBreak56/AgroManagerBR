package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "input_applications",
    foreignKeys = [ForeignKey(entity = HarvestEntity::class, parentColumns = ["id"], childColumns = ["harvestId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("harvestId")])
data class InputApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val harvestId: Long,
    val category: String,
    val productName: String,
    val dose: Double,
    val doseUnit: String,
    val appliedAreaHectares: Double,
    val appliedAt: String,
    val notes: String = ""
)
