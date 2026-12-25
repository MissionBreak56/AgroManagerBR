package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "harvests",
    foreignKeys = [
        ForeignKey(entity = PropertyEntity::class, parentColumns = ["id"], childColumns = ["propertyId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = CropEntity::class, parentColumns = ["id"], childColumns = ["cropId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = PlotEntity::class, parentColumns = ["id"], childColumns = ["plotId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("propertyId"), Index("cropId"), Index("plotId")]
)
data class HarvestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val plotId: Long? = null,
    val cropId: Long,
    val name: String,
    val startDate: String = "",
    val endDate: String = "",
    val areaHectares: Double = 0.0,
    val status: String = "Planejada"
)
