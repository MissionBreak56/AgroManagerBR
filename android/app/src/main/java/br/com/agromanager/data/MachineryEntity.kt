package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "machinery")
data class MachineryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val brand: String = "",
    val model: String = "",
    val identifier: String = "",
    val currentMeter: Double = 0.0,
    val meterUnit: String = "h",
    val notes: String = ""
)
