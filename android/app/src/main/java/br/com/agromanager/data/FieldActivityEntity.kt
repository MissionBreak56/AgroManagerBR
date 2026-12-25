package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "field_activities",
    foreignKeys = [
        ForeignKey(entity = PropertyEntity::class, parentColumns = ["id"], childColumns = ["propertyId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = PlotEntity::class, parentColumns = ["id"], childColumns = ["plotId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = HarvestEntity::class, parentColumns = ["id"], childColumns = ["harvestId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("propertyId"), Index("plotId"), Index("harvestId")])
data class FieldActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val plotId: Long? = null,
    val harvestId: Long? = null,
    val type: String,
    val description: String,
    val performedAt: String,
    val responsible: String = "",
    val notes: String = ""
)
