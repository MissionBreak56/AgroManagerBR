package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_items", indices = [Index(value = ["name", "category"], unique = true)])
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val unit: String,
    val minimumQuantity: Double = 0.0,
    val notes: String = ""
)
