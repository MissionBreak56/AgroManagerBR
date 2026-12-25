package br.com.agromanager

import br.com.agromanager.data.FinancialEntryEntity
import br.com.agromanager.data.FuelRecordEntity
import br.com.agromanager.data.InventoryMovementEntity
import br.com.agromanager.data.PropertyEntity
import br.com.agromanager.domain.OperationalCalculations
import br.com.agromanager.domain.Validation
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test fun propertyKeepsItsCoreFields() {
        val property = PropertyEntity(name = "Fazenda Central", totalAreaHectares = 12.5)
        assertEquals("Fazenda Central", property.name)
        assertEquals(12.5, property.totalAreaHectares, 0.0)
    }

    @Test fun rejectsBlankAndShortNames() {
        assertFalse(Validation.validName(""))
        assertFalse(Validation.validName("A"))
        assertTrue(Validation.validName("Milho"))
    }

    @Test fun validatesAreasAndPlotBoundaries() {
        assertFalse(Validation.validArea(-1.0))
        assertTrue(Validation.validArea(10.0))
        assertFalse(Validation.validPlotArea(11.0, 10.0))
        assertTrue(Validation.validPlotArea(5.0, 10.0))
    }

    @Test fun validatesCropCycleDateRangeAndMeterMonotonicity() {
        assertFalse(Validation.validCycleDays(-1))
        assertTrue(Validation.validCycleDays(120))
        assertFalse(Validation.validDateRange("2026-10-20", "2026-10-01"))
        assertTrue(Validation.validDateRange("2026-10-01", "2026-10-20"))
        assertFalse(Validation.validDateRange("data-invalida", "2026-10-20"))
        assertFalse(Validation.validDateRange("data-invalida", ""))
        assertTrue(Validation.validDateRange("", "2026-10-20"))
        assertFalse(Validation.validMeterReading(130.0, 129.9))
        assertTrue(Validation.validMeterReading(130.0, 130.0))
        assertTrue(Validation.validMeterReading(130.0, 135.0))
    }

    @Test fun stockBalanceAndMovementRemovalRespectDependencies() {
        val entries = listOf(
            InventoryMovementEntity(id = 1, itemId = 1, movementType = "ENTRADA", quantity = 20.0, occurredAt = "2026-12-24"),
            InventoryMovementEntity(id = 2, itemId = 1, movementType = "SAIDA", quantity = 7.5, occurredAt = "2026-12-24")
        )
        assertEquals(12.5, OperationalCalculations.stockBalance(entries), 0.000001)
        assertFalse(OperationalCalculations.canRemoveMovement(entries, 1))
        assertTrue(OperationalCalculations.canRemoveMovement(entries, 2))
    }

    @Test fun financialSummarySeparatesAccrualAndCashFlow() {
        val entries = listOf(
            FinancialEntryEntity(propertyId = 1, entryType = "RECEITA", category = "Venda", description = "Recebida", amount = 1000.0, occurredAt = "2026-12-01", paymentStatus = "Recebido"),
            FinancialEntryEntity(propertyId = 1, entryType = "RECEITA", category = "Venda", description = "Pendente", amount = 500.0, occurredAt = "2026-12-02", paymentStatus = "Pendente"),
            FinancialEntryEntity(propertyId = 1, entryType = "DESPESA", category = "Insumo", description = "Paga", amount = 200.0, occurredAt = "2026-12-03", paymentStatus = "Pago"),
            FinancialEntryEntity(propertyId = 1, entryType = "DESPESA", category = "Máquina", description = "A pagar", amount = 300.0, occurredAt = "2026-12-04", paymentStatus = "Pendente")
        )
        val summary = OperationalCalculations.financialSummary(entries)
        assertEquals(1500.0, summary.accruedIncome, 0.0)
        assertEquals(500.0, summary.accruedExpenses, 0.0)
        assertEquals(1000.0, summary.accruedResult, 0.0)
        assertEquals(1000.0, summary.receivedIncome, 0.0)
        assertEquals(200.0, summary.paidExpenses, 0.0)
        assertEquals(800.0, summary.cashResult, 0.0)
        assertEquals(500.0, summary.pendingReceivables, 0.0)
        assertEquals(300.0, summary.pendingPayables, 0.0)
    }

    @Test fun fuelConsumptionUsesOnlyFullToFullIntervals() {
        val records = listOf(
            FuelRecordEntity(id = 1, machineryId = 1, liters = 35.0, totalCost = 210.0, occurredAt = "2026-12-01", meterAtRefuel = 100.0, isFullTank = true),
            FuelRecordEntity(id = 2, machineryId = 1, liters = 20.0, totalCost = 120.0, occurredAt = "2026-12-05", meterAtRefuel = 140.0, isFullTank = false),
            FuelRecordEntity(id = 3, machineryId = 1, liters = 30.0, totalCost = 180.0, occurredAt = "2026-12-10", meterAtRefuel = 200.0, isFullTank = true)
        )
        assertEquals(0.5, OperationalCalculations.averageFuelConsumption(records, "h")!!, 0.000001)
    }

    @Test fun roadConsumptionIsReportedPerHundredKilometers() {
        val records = listOf(
            FuelRecordEntity(id = 1, machineryId = 1, liters = 0.0, totalCost = 0.0, occurredAt = "2026-12-01", meterAtRefuel = 1000.0, isFullTank = true),
            FuelRecordEntity(id = 2, machineryId = 1, liters = 60.0, totalCost = 360.0, occurredAt = "2026-12-10", meterAtRefuel = 1500.0, isFullTank = true)
        )
        assertEquals(12.0, OperationalCalculations.averageFuelConsumption(records, "km")!!, 0.000001)
    }
}
