package br.com.agromanager.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Query("SELECT * FROM properties ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<PropertyEntity>>
    @Insert suspend fun insert(item: PropertyEntity): Long
    @Update suspend fun update(item: PropertyEntity)
    @Query("DELETE FROM properties WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface PlotDao {
    @Query("SELECT * FROM plots ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<PlotEntity>>
    @Query("SELECT * FROM plots WHERE propertyId = :propertyId ORDER BY name COLLATE NOCASE")
    fun observeByProperty(propertyId: Long): Flow<List<PlotEntity>>
    @Insert suspend fun insert(item: PlotEntity): Long
    @Update suspend fun update(item: PlotEntity)
    @Query("DELETE FROM plots WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CropDao {
    @Query("SELECT * FROM crops ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<CropEntity>>
    @Insert suspend fun insert(item: CropEntity): Long
    @Update suspend fun update(item: CropEntity)
    @Query("DELETE FROM crops WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface HarvestDao {
    @Query("SELECT * FROM harvests ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<HarvestEntity>>
    @Insert suspend fun insert(item: HarvestEntity): Long
    @Update suspend fun update(item: HarvestEntity)
    @Query("DELETE FROM harvests WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FieldActivityDao {
    @Query("SELECT * FROM field_activities ORDER BY performedAt DESC, id DESC")
    fun observeAll(): Flow<List<FieldActivityEntity>>
    @Query("SELECT * FROM field_activities WHERE harvestId = :harvestId ORDER BY performedAt DESC")
    fun observeByHarvest(harvestId: Long): Flow<List<FieldActivityEntity>>
    @Insert suspend fun insert(item: FieldActivityEntity): Long
    @Update suspend fun update(item: FieldActivityEntity)
    @Delete suspend fun delete(item: FieldActivityEntity)
}

@Dao
interface InputApplicationDao {
    @Query("SELECT * FROM input_applications ORDER BY appliedAt DESC, id DESC")
    fun observeAll(): Flow<List<InputApplicationEntity>>
    @Query("SELECT * FROM input_applications WHERE harvestId = :harvestId ORDER BY appliedAt DESC")
    fun observeByHarvest(harvestId: Long): Flow<List<InputApplicationEntity>>
    @Insert suspend fun insert(item: InputApplicationEntity): Long
    @Update suspend fun update(item: InputApplicationEntity)
    @Delete suspend fun delete(item: InputApplicationEntity)
}

@Dao
interface HarvestRecordDao {
    @Query("SELECT * FROM harvest_records ORDER BY harvestedAt DESC, id DESC")
    fun observeAll(): Flow<List<HarvestRecordEntity>>
    @Query("SELECT * FROM harvest_records WHERE harvestId = :harvestId ORDER BY harvestedAt DESC")
    fun observeByHarvest(harvestId: Long): Flow<List<HarvestRecordEntity>>
    @Query("SELECT COALESCE(SUM(quantity), 0) FROM harvest_records WHERE harvestId = :harvestId")
    fun observeTotalQuantity(harvestId: Long): Flow<Double>
    @Insert suspend fun insert(item: HarvestRecordEntity): Long
    @Update suspend fun update(item: HarvestRecordEntity)
    @Delete suspend fun delete(item: HarvestRecordEntity)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<InventoryEntity>>
    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun findById(id: Long): InventoryEntity?
    @Insert suspend fun insert(item: InventoryEntity): Long
    @Update suspend fun update(item: InventoryEntity)
    @Delete suspend fun delete(item: InventoryEntity)
}

@Dao
interface InventoryMovementDao {
    @Query("SELECT * FROM inventory_movements ORDER BY occurredAt DESC, id DESC")
    fun observeAll(): Flow<List<InventoryMovementEntity>>
    @Query("SELECT * FROM inventory_movements WHERE itemId = :itemId ORDER BY occurredAt DESC")
    fun observeByItem(itemId: Long): Flow<List<InventoryMovementEntity>>
    @Query("""SELECT COALESCE(SUM(CASE WHEN movementType = 'ENTRADA' THEN quantity ELSE -quantity END), 0)
        FROM inventory_movements WHERE itemId = :itemId""")
    fun observeBalance(itemId: Long): Flow<Double>
    @Query("""SELECT COALESCE(SUM(CASE WHEN movementType = 'ENTRADA' THEN quantity ELSE -quantity END), 0)
        FROM inventory_movements WHERE itemId = :itemId""")
    suspend fun getBalance(itemId: Long): Double
    @Query("SELECT * FROM inventory_movements WHERE id = :id")
    suspend fun findById(id: Long): InventoryMovementEntity?
    @Insert suspend fun insert(item: InventoryMovementEntity): Long
    @Delete suspend fun delete(item: InventoryMovementEntity)
}

@Dao
interface MachineryDao {
    @Query("SELECT * FROM machinery ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<MachineryEntity>>
    @Query("SELECT * FROM machinery WHERE id = :id")
    suspend fun findById(id: Long): MachineryEntity?
    @Insert suspend fun insert(item: MachineryEntity): Long
    @Update suspend fun update(item: MachineryEntity)
    @Delete suspend fun delete(item: MachineryEntity)
}

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_records ORDER BY performedAt DESC, id DESC")
    fun observeAll(): Flow<List<MaintenanceEntity>>
    @Query("SELECT * FROM maintenance_records WHERE machineryId = :machineryId ORDER BY performedAt DESC")
    fun observeByMachinery(machineryId: Long): Flow<List<MaintenanceEntity>>
    @Insert suspend fun insert(item: MaintenanceEntity): Long
    @Update suspend fun update(item: MaintenanceEntity)
    @Delete suspend fun delete(item: MaintenanceEntity)
}

@Dao
interface FinancialEntryDao {
    @Query("SELECT * FROM financial_entries ORDER BY occurredAt DESC, id DESC")
    fun observeAll(): Flow<List<FinancialEntryEntity>>
    @Query("""SELECT COALESCE(SUM(CASE WHEN entryType = 'RECEITA' THEN amount ELSE -amount END), 0)
        FROM financial_entries WHERE propertyId = :propertyId""")
    fun observeNetBalance(propertyId: Long): Flow<Double>
    @Insert suspend fun insert(item: FinancialEntryEntity): Long
    @Update suspend fun update(item: FinancialEntryEntity)
    @Delete suspend fun delete(item: FinancialEntryEntity)
}

@Dao
interface FuelRecordDao {
    @Query("SELECT * FROM fuel_records ORDER BY occurredAt DESC, id DESC")
    fun observeAll(): Flow<List<FuelRecordEntity>>
    @Query("SELECT * FROM fuel_records WHERE machineryId = :machineryId ORDER BY meterAtRefuel, occurredAt, id")
    fun observeByMachinery(machineryId: Long): Flow<List<FuelRecordEntity>>
    @Query("SELECT * FROM fuel_records WHERE machineryId = :machineryId ORDER BY meterAtRefuel DESC, occurredAt DESC, id DESC LIMIT 1")
    suspend fun findLatestByMeter(machineryId: Long): FuelRecordEntity?
    @Insert suspend fun insert(item: FuelRecordEntity): Long
    @Update suspend fun update(item: FuelRecordEntity)
    @Delete suspend fun delete(item: FuelRecordEntity)
}
