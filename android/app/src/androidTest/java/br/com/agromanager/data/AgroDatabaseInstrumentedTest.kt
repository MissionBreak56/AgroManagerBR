package br.com.agromanager.data

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.withTransaction
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import br.com.agromanager.domain.Validation
import br.com.agromanager.validateBackup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class AgroDatabaseInstrumentedTest {
    private lateinit var db: AgroDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AgroDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun inventoryUpdateKeepsSamePrimaryKeyAndMovementBalance() = runBlocking {
        val itemId = db.inventoryDao().insert(
            InventoryEntity(name = "Adubo teste", category = "Fertilizante", unit = "kg")
        )
        db.inventoryMovementDao().insert(
            InventoryMovementEntity(itemId = itemId, movementType = "ENTRADA", quantity = 20.0, occurredAt = "2026-12-24")
        )
        db.inventoryMovementDao().insert(
            InventoryMovementEntity(itemId = itemId, movementType = "SAIDA", quantity = 7.5, occurredAt = "2026-12-24")
        )

        val original = db.inventoryDao().findById(itemId)
        assertNotNull(original)
        db.inventoryDao().update(original!!.copy(minimumQuantity = 3.0, unit = "saca"))

        val updated = db.inventoryDao().findById(itemId)
        assertNotNull(updated)
        assertEquals(itemId, updated!!.id)
        assertEquals(3.0, updated.minimumQuantity, 0.0)
        assertEquals("saca", updated.unit)
        assertEquals(12.5, db.inventoryMovementDao().getBalance(itemId), 0.000001)
    }

    @Test
    fun concurrentStockOutflowsAreSerializedAndCannotOversell() = runBlocking {
        val itemId = db.inventoryDao().insert(
            InventoryEntity(name = "Semente concorrente", category = "Semente", unit = "kg")
        )
        db.inventoryMovementDao().insert(
            InventoryMovementEntity(itemId = itemId, movementType = "ENTRADA", quantity = 10.0, occurredAt = "2026-12-24")
        )

        val results = coroutineScope {
            (1..2).map {
                async(Dispatchers.IO) {
                    db.withTransaction {
                        val balance = db.inventoryMovementDao().getBalance(itemId)
                        if (balance >= 7.0) {
                            db.inventoryMovementDao().insert(
                                InventoryMovementEntity(itemId = itemId, movementType = "SAIDA", quantity = 7.0, occurredAt = "2026-12-24")
                            )
                            true
                        } else false
                    }
                }
            }.awaitAll()
        }
        assertEquals(1, results.count { it })
        assertEquals(3.0, db.inventoryMovementDao().getBalance(itemId), 0.000001)
    }

    @Test
    fun removingAnEntryThatWouldMakeStockNegativeIsRejected() = runBlocking {
        val itemId = db.inventoryDao().insert(
            InventoryEntity(name = "Adubo dependente", category = "Fertilizante", unit = "kg")
        )
        val entryId = db.inventoryMovementDao().insert(
            InventoryMovementEntity(itemId = itemId, movementType = "ENTRADA", quantity = 10.0, occurredAt = "2026-12-01")
        )
        db.inventoryMovementDao().insert(
            InventoryMovementEntity(itemId = itemId, movementType = "SAIDA", quantity = 8.0, occurredAt = "2026-12-02")
        )
        val removed = db.withTransaction {
            val current = db.inventoryMovementDao().findById(entryId) ?: return@withTransaction false
            val resulting = db.inventoryMovementDao().getBalance(itemId) - current.quantity
            if (resulting < 0.0) false else {
                db.inventoryMovementDao().delete(current)
                true
            }
        }
        assertFalse(removed)
        assertEquals(2.0, db.inventoryMovementDao().getBalance(itemId), 0.000001)
    }

    @Test
    fun plotsCropsAndHarvestsCanBeEditedWithoutChangingIdsOrRelationships() = runBlocking {
        val propertyId = db.propertyDao().insert(PropertyEntity(name = "Fazenda CRUD", totalAreaHectares = 40.0))
        val cropId = db.cropDao().insert(CropEntity(name = "Milho", cultivar = "Híbrido", cycleDays = 120))
        val plotId = db.plotDao().insert(PlotEntity(propertyId = propertyId, name = "Talhão 1", areaHectares = 12.0))
        val harvestId = db.harvestDao().insert(
            HarvestEntity(propertyId = propertyId, plotId = plotId, cropId = cropId, name = "Safra verão", areaHectares = 10.0)
        )

        db.plotDao().update(PlotEntity(id = plotId, propertyId = propertyId, name = "Talhão Norte", areaHectares = 11.0, soilType = "Argiloso"))
        db.cropDao().update(CropEntity(id = cropId, name = "Milho", cultivar = "Híbrido 2", cycleDays = 125))
        db.harvestDao().update(
            HarvestEntity(id = harvestId, propertyId = propertyId, plotId = plotId, cropId = cropId, name = "Safra atualizada", areaHectares = 9.5, status = "Em andamento")
        )

        assertEquals("Talhão Norte", db.plotDao().observeAll().first().single().name)
        assertEquals("Híbrido 2", db.cropDao().observeAll().first().single().cultivar)
        val harvest = db.harvestDao().observeAll().first().single()
        assertEquals(harvestId, harvest.id)
        assertEquals(plotId, harvest.plotId)
        assertEquals(cropId, harvest.cropId)
        assertEquals("Safra atualizada", harvest.name)
        assertEquals("Em andamento", harvest.status)
    }

    @Test
    fun fuelRecordsPersistAndKeepTheMachineMeterMonotonic() = runBlocking {
        val machineId = db.machineryDao().insert(
            MachineryEntity(name = "Trator teste", category = "Trator", currentMeter = 120.0, meterUnit = "h")
        )
        db.fuelRecordDao().insert(
            FuelRecordEntity(
                machineryId = machineId,
                liters = 45.0,
                totalCost = 270.0,
                occurredAt = "2026-12-20",
                meterAtRefuel = 130.0,
                isFullTank = true
            )
        )
        val machine = db.machineryDao().findById(machineId)!!
        db.machineryDao().update(machine.copy(currentMeter = 130.0))

        val saved = db.fuelRecordDao().observeByMachinery(machineId).first().single()
        assertEquals(machineId, saved.machineryId)
        assertEquals(45.0, saved.liters, 0.0)
        assertEquals(130.0, saved.meterAtRefuel, 0.0)
        assertEquals(130.0, db.machineryDao().findById(machineId)!!.currentMeter, 0.0)

        assertFalse(Validation.validMeterReading(130.0, 100.0))
        assertTrue(Validation.validMeterReading(130.0, 135.0))
        assertEquals(130.0, db.machineryDao().findById(machineId)!!.currentMeter, 0.0)
    }

    @Test
    fun fuelHistoryRestrictsMachineDeletion() = runBlocking {
        val machineId = db.machineryDao().insert(MachineryEntity(name = "Colheitadeira", category = "Colheitadeira"))
        db.fuelRecordDao().insert(
            FuelRecordEntity(machineryId = machineId, liters = 20.0, totalCost = 100.0, occurredAt = "2026-12-24", meterAtRefuel = 0.0, isFullTank = false)
        )
        var rejected = false
        try {
            db.machineryDao().delete(db.machineryDao().findById(machineId)!!)
        } catch (_: SQLiteConstraintException) {
            rejected = true
        }
        assertTrue(rejected)
        assertNotNull(db.machineryDao().findById(machineId))
    }

    @Test
    fun referencedInventoryCannotBeDeleted() = runBlocking {
        val itemId = db.inventoryDao().insert(
            InventoryEntity(name = "Semente teste", category = "Semente", unit = "kg")
        )
        db.inventoryMovementDao().insert(
            InventoryMovementEntity(itemId = itemId, movementType = "ENTRADA", quantity = 5.0, occurredAt = "2026-12-24")
        )

        var rejected = false
        try {
            db.inventoryDao().delete(db.inventoryDao().findById(itemId)!!)
        } catch (_: SQLiteConstraintException) {
            rejected = true
        }
        assertTrue(rejected)
        assertNotNull(db.inventoryDao().findById(itemId))
    }

    @Test
    fun financialUpdateChangesEntryWithoutCreatingDuplicate() = runBlocking {
        val propertyId = db.propertyDao().insert(
            PropertyEntity(name = "Fazenda teste", totalAreaHectares = 10.0)
        )
        val entryId = db.financialEntryDao().insert(
            FinancialEntryEntity(
                propertyId = propertyId,
                entryType = "DESPESA",
                category = "Insumos",
                description = "Compra inicial",
                amount = 120.0,
                occurredAt = "2026-12-24"
            )
        )
        val original = db.financialEntryDao().observeAll().first().single()
        db.financialEntryDao().update(original.copy(description = "Compra corrigida", amount = 135.0))

        val entries = db.financialEntryDao().observeAll().first()
        assertEquals(1, entries.size)
        assertEquals(entryId, entries.single().id)
        assertEquals("Compra corrigida", entries.single().description)
        assertEquals(135.0, entries.single().amount, 0.0)
    }

    @Test
    @Throws(IOException::class)
    fun migrationFromVersionOnePreservesExistingPropertyDataThroughVersionFour() {
        val helper = MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            AgroDatabase::class.java,
            emptyList(),
            FrameworkSQLiteOpenHelperFactory()
        )
        val oldDb = helper.createDatabase("migration-preserve-test", 1)
        oldDb.execSQL(
            "INSERT INTO properties (id, name, municipality, state, totalAreaHectares, createdAt) " +
                "VALUES (41, 'Fazenda legada', 'Medina', 'MG', 18.5, 1766534400000)"
        )
        oldDb.close()

        val migrated = helper.runMigrationsAndValidate(
            "migration-preserve-test",
            4,
            true,
            AgroDatabase.MIGRATION_1_2,
            AgroDatabase.MIGRATION_2_3,
            AgroDatabase.MIGRATION_3_4
        )
        migrated.query("SELECT id, name, municipality, state, totalAreaHectares, notes FROM properties WHERE id = 41").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(41L, cursor.getLong(0))
            assertEquals("Fazenda legada", cursor.getString(1))
            assertEquals("Medina", cursor.getString(2))
            assertEquals("MG", cursor.getString(3))
            assertEquals(18.5, cursor.getDouble(4), 0.0)
            assertEquals("", cursor.getString(5))
        }
        migrated.query("SELECT COUNT(*) FROM fuel_records").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
        }
        migrated.close()
        InstrumentationRegistry.getInstrumentation().targetContext.deleteDatabase("migration-preserve-test")
    }

    @Test
    fun applicationRequiresExistingHarvest() = runBlocking {
        var rejected = false
        try {
            db.inputApplicationDao().insert(
                InputApplicationEntity(
                    harvestId = 999L,
                    category = "Fertilizante",
                    productName = "Produto inválido",
                    dose = 1.0,
                    doseUnit = "L/ha",
                    appliedAreaHectares = 1.0,
                    appliedAt = "2026-12-24"
                )
            )
        } catch (_: SQLiteConstraintException) {
            rejected = true
        }
        assertTrue(rejected)
    }

    @Test
    fun backupValidatorMigratesVersionThreeFileToFour() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = java.io.File(context.cacheDir, "backup-v3-validator.db")
        file.delete()
        val legacy = SQLiteDatabase.openOrCreateDatabase(file.absolutePath, null)
        legacy.use { database ->
            listOf(
                "properties", "plots", "crops", "harvests", "field_activities",
                "input_applications", "harvest_records", "inventory_items",
                "inventory_movements", "machinery", "maintenance_records", "financial_entries"
            ).forEach { table ->
                database.execSQL("CREATE TABLE $table (id INTEGER PRIMARY KEY NOT NULL)")
            }
            database.execSQL("PRAGMA user_version = 3")
        }

        validateBackup(file)

        val migrated = SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        migrated.use { database ->
            database.rawQuery("PRAGMA user_version", null).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(4, cursor.getInt(0))
            }
            database.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='fuel_records'", null).use { cursor ->
                assertTrue(cursor.moveToFirst())
            }
            database.rawQuery("SELECT name FROM sqlite_master WHERE type='index' AND name='index_fuel_records_machineryId'", null).use { cursor ->
                assertTrue(cursor.moveToFirst())
            }
        }
        file.delete()
    }
}
