package br.com.agromanager.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val municipality: String = "",
    val state: String = "",
    val totalAreaHectares: Double = 0.0,
    @ColumnInfo(defaultValue = "''") val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
