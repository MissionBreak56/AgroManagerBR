package br.com.agromanager.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PropertyEntity::class, PlotEntity::class, CropEntity::class, HarvestEntity::class,
        FieldActivityEntity::class, InputApplicationEntity::class, HarvestRecordEntity::class,
        InventoryEntity::class, InventoryMovementEntity::class, MachineryEntity::class,
        MaintenanceEntity::class, FinancialEntryEntity::class, FuelRecordEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class AgroDatabase : RoomDatabase() {
    abstract fun propertyDao(): PropertyDao
    abstract fun plotDao(): PlotDao
    abstract fun cropDao(): CropDao
    abstract fun harvestDao(): HarvestDao
    abstract fun fieldActivityDao(): FieldActivityDao
    abstract fun inputApplicationDao(): InputApplicationDao
    abstract fun harvestRecordDao(): HarvestRecordDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun inventoryMovementDao(): InventoryMovementDao
    abstract fun machineryDao(): MachineryDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun financialEntryDao(): FinancialEntryDao
    abstract fun fuelRecordDao(): FuelRecordDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE properties ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL("""CREATE TABLE IF NOT EXISTS plots (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, propertyId INTEGER NOT NULL, name TEXT NOT NULL, areaHectares REAL NOT NULL, soilType TEXT NOT NULL, notes TEXT NOT NULL, FOREIGN KEY(propertyId) REFERENCES properties(id) ON UPDATE NO ACTION ON DELETE CASCADE)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_plots_propertyId ON plots(propertyId)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS crops (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, cultivar TEXT NOT NULL, cycleDays INTEGER NOT NULL, notes TEXT NOT NULL)""")
                db.execSQL("""CREATE TABLE IF NOT EXISTS harvests (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, propertyId INTEGER NOT NULL, plotId INTEGER, cropId INTEGER NOT NULL, name TEXT NOT NULL, startDate TEXT NOT NULL, endDate TEXT NOT NULL, areaHectares REAL NOT NULL, status TEXT NOT NULL, FOREIGN KEY(propertyId) REFERENCES properties(id) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(plotId) REFERENCES plots(id) ON UPDATE NO ACTION ON DELETE SET NULL, FOREIGN KEY(cropId) REFERENCES crops(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_harvests_propertyId ON harvests(propertyId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_harvests_plotId ON harvests(plotId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_harvests_cropId ON harvests(cropId)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE field_activities (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, propertyId INTEGER NOT NULL, plotId INTEGER, harvestId INTEGER, type TEXT NOT NULL, description TEXT NOT NULL, performedAt TEXT NOT NULL, responsible TEXT NOT NULL, notes TEXT NOT NULL, FOREIGN KEY(propertyId) REFERENCES properties(id) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(plotId) REFERENCES plots(id) ON UPDATE NO ACTION ON DELETE SET NULL, FOREIGN KEY(harvestId) REFERENCES harvests(id) ON UPDATE NO ACTION ON DELETE SET NULL)""")
                db.execSQL("CREATE INDEX index_field_activities_propertyId ON field_activities(propertyId)")
                db.execSQL("CREATE INDEX index_field_activities_plotId ON field_activities(plotId)")
                db.execSQL("CREATE INDEX index_field_activities_harvestId ON field_activities(harvestId)")
                db.execSQL("""CREATE TABLE input_applications (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, harvestId INTEGER NOT NULL, category TEXT NOT NULL, productName TEXT NOT NULL, dose REAL NOT NULL, doseUnit TEXT NOT NULL, appliedAreaHectares REAL NOT NULL, appliedAt TEXT NOT NULL, notes TEXT NOT NULL, FOREIGN KEY(harvestId) REFERENCES harvests(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX index_input_applications_harvestId ON input_applications(harvestId)")
                db.execSQL("""CREATE TABLE harvest_records (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, harvestId INTEGER NOT NULL, harvestedAt TEXT NOT NULL, quantity REAL NOT NULL, unit TEXT NOT NULL, moisturePercent REAL, notes TEXT NOT NULL, FOREIGN KEY(harvestId) REFERENCES harvests(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX index_harvest_records_harvestId ON harvest_records(harvestId)")
                db.execSQL("""CREATE TABLE inventory_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, category TEXT NOT NULL, unit TEXT NOT NULL, minimumQuantity REAL NOT NULL, notes TEXT NOT NULL)""")
                db.execSQL("CREATE UNIQUE INDEX index_inventory_items_name_category ON inventory_items(name, category)")
                db.execSQL("""CREATE TABLE inventory_movements (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, itemId INTEGER NOT NULL, movementType TEXT NOT NULL, quantity REAL NOT NULL, occurredAt TEXT NOT NULL, reference TEXT NOT NULL, notes TEXT NOT NULL, FOREIGN KEY(itemId) REFERENCES inventory_items(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX index_inventory_movements_itemId ON inventory_movements(itemId)")
                db.execSQL("CREATE INDEX index_inventory_movements_occurredAt ON inventory_movements(occurredAt)")
                db.execSQL("""CREATE TABLE machinery (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, category TEXT NOT NULL, brand TEXT NOT NULL, model TEXT NOT NULL, identifier TEXT NOT NULL, currentMeter REAL NOT NULL, meterUnit TEXT NOT NULL, notes TEXT NOT NULL)""")
                db.execSQL("""CREATE TABLE maintenance_records (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, machineryId INTEGER NOT NULL, maintenanceType TEXT NOT NULL, description TEXT NOT NULL, performedAt TEXT NOT NULL, meterAtService REAL, cost REAL NOT NULL, nextServiceAt TEXT NOT NULL, notes TEXT NOT NULL, FOREIGN KEY(machineryId) REFERENCES machinery(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX index_maintenance_records_machineryId ON maintenance_records(machineryId)")
                db.execSQL("""CREATE TABLE financial_entries (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, propertyId INTEGER NOT NULL, entryType TEXT NOT NULL, category TEXT NOT NULL, description TEXT NOT NULL, amount REAL NOT NULL, occurredAt TEXT NOT NULL, paymentStatus TEXT NOT NULL, notes TEXT NOT NULL, FOREIGN KEY(propertyId) REFERENCES properties(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX index_financial_entries_propertyId ON financial_entries(propertyId)")
                db.execSQL("CREATE INDEX index_financial_entries_occurredAt ON financial_entries(occurredAt)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE fuel_records (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, machineryId INTEGER NOT NULL, liters REAL NOT NULL, totalCost REAL NOT NULL, occurredAt TEXT NOT NULL, meterAtRefuel REAL NOT NULL, isFullTank INTEGER NOT NULL, notes TEXT NOT NULL, FOREIGN KEY(machineryId) REFERENCES machinery(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX index_fuel_records_machineryId ON fuel_records(machineryId)")
                db.execSQL("CREATE INDEX index_fuel_records_occurredAt ON fuel_records(occurredAt)")
            }
        }

        @Volatile private var INSTANCE: AgroDatabase? = null
        fun getInstance(context: Context): AgroDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AgroDatabase::class.java, "agromanager-br.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build().also { INSTANCE = it }
        }

        fun closeInstance() = synchronized(this) {
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}
