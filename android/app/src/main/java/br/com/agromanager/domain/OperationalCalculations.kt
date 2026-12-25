package br.com.agromanager.domain

import br.com.agromanager.data.FinancialEntryEntity
import br.com.agromanager.data.FuelRecordEntity
import br.com.agromanager.data.InventoryMovementEntity

data class FinancialSummary(
    val accruedIncome: Double,
    val accruedExpenses: Double,
    val accruedResult: Double,
    val receivedIncome: Double,
    val paidExpenses: Double,
    val cashResult: Double,
    val pendingReceivables: Double,
    val pendingPayables: Double
)

object OperationalCalculations {
    fun stockBalance(movements: List<InventoryMovementEntity>): Double =
        movements.sumOf {
            when (it.movementType) {
                "ENTRADA" -> it.quantity
                "SAIDA" -> -it.quantity
                else -> 0.0
            }
        }

    fun canRemoveMovement(movements: List<InventoryMovementEntity>, targetId: Long): Boolean {
        val target = movements.firstOrNull { it.id == targetId } ?: return false
        val resulting = stockBalance(movements) - when (target.movementType) {
            "ENTRADA" -> target.quantity
            "SAIDA" -> -target.quantity
            else -> return false
        }
        return resulting >= -0.000001
    }

    fun financialSummary(entries: List<FinancialEntryEntity>): FinancialSummary {
        val income = entries.filter { it.entryType == "RECEITA" }.sumOf { it.amount }
        val expenses = entries.filter { it.entryType == "DESPESA" }.sumOf { it.amount }
        val received = entries.filter { it.entryType == "RECEITA" && isSettled(it.paymentStatus) }.sumOf { it.amount }
        val paid = entries.filter { it.entryType == "DESPESA" && isSettled(it.paymentStatus) }.sumOf { it.amount }
        val pendingIncome = entries.filter { it.entryType == "RECEITA" && !isSettled(it.paymentStatus) }.sumOf { it.amount }
        val pendingExpenses = entries.filter { it.entryType == "DESPESA" && !isSettled(it.paymentStatus) }.sumOf { it.amount }
        return FinancialSummary(
            accruedIncome = income,
            accruedExpenses = expenses,
            accruedResult = income - expenses,
            receivedIncome = received,
            paidExpenses = paid,
            cashResult = received - paid,
            pendingReceivables = pendingIncome,
            pendingPayables = pendingExpenses
        )
    }

    private fun isSettled(status: String): Boolean =
        status.trim().equals("Pago", ignoreCase = true) ||
            status.trim().equals("Recebido", ignoreCase = true) ||
            status.trim().equals("Quitado", ignoreCase = true)

    fun averageFuelConsumption(records: List<FuelRecordEntity>, meterUnit: String): Double? {
        val ordered = records.sortedWith(compareBy<FuelRecordEntity> { it.meterAtRefuel }.thenBy { it.occurredAt }.thenBy { it.id })
        var previousFull: FuelRecordEntity? = null
        var litersSinceFull = 0.0
        val consumptions = mutableListOf<Double>()
        ordered.forEach { record ->
            if (previousFull == null) {
                if (record.isFullTank) previousFull = record
                return@forEach
            }
            litersSinceFull += record.liters
            if (record.isFullTank) {
                val distance = record.meterAtRefuel - previousFull.meterAtRefuel
                if (distance > 0.0 && litersSinceFull > 0.0) {
                    consumptions += if (meterUnit.equals("km", true)) {
                        litersSinceFull * 100.0 / distance
                    } else {
                        litersSinceFull / distance
                    }
                }
                previousFull = record
                litersSinceFull = 0.0
            }
        }
        return consumptions.takeIf { it.isNotEmpty() }?.average()
    }
}
