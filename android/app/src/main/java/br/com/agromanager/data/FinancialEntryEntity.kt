package br.com.agromanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "financial_entries",
    foreignKeys = [ForeignKey(entity = PropertyEntity::class, parentColumns = ["id"], childColumns = ["propertyId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("propertyId"), Index("occurredAt")])
data class FinancialEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val entryType: String,
    val category: String,
    val description: String,
    val amount: Double,
    val occurredAt: String,
    val paymentStatus: String = "Pendente",
    val notes: String = ""
)
