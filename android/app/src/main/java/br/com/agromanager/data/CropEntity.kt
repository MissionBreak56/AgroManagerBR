package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crops")
data class CropEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val cultivar: String = "",
    val cycleDays: Int = 0,
    val notes: String = ""
)
