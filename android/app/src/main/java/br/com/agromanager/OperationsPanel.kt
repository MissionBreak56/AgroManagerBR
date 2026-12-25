package br.com.agromanager

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.room.withTransaction
import androidx.compose.ui.unit.dp
import br.com.agromanager.data.*
import br.com.agromanager.domain.OperationalCalculations
import br.com.agromanager.domain.Validation
import kotlinx.coroutines.launch

@Composable
fun OperationsPanel(db: AgroDatabase, tab: Int) {
    val activities by db.fieldActivityDao().observeAll().collectAsState(initial = emptyList())
    val applications by db.inputApplicationDao().observeAll().collectAsState(initial = emptyList())
    val harvestRecords by db.harvestRecordDao().observeAll().collectAsState(initial = emptyList())
    val inventory by db.inventoryDao().observeAll().collectAsState(initial = emptyList())
    val movements by db.inventoryMovementDao().observeAll().collectAsState(initial = emptyList())
    val machinery by db.machineryDao().observeAll().collectAsState(initial = emptyList())
    val maintenance by db.maintenanceDao().observeAll().collectAsState(initial = emptyList())
    val finance by db.financialEntryDao().observeAll().collectAsState(initial = emptyList())
    val properties by db.propertyDao().observeAll().collectAsState(initial = emptyList())
    val plots by db.plotDao().observeAll().collectAsState(initial = emptyList())
    val harvests by db.harvestDao().observeAll().collectAsState(initial = emptyList())
    val fuelRecords by db.fuelRecordDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var dialog by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var editActivity by remember { mutableStateOf<FieldActivityEntity?>(null) }
    var editApplication by remember { mutableStateOf<InputApplicationEntity?>(null) }
    var editHarvestRecord by remember { mutableStateOf<HarvestRecordEntity?>(null) }
    var editInventory by remember { mutableStateOf<InventoryEntity?>(null) }
    var editMachinery by remember { mutableStateOf<MachineryEntity?>(null) }
    var editMaintenance by remember { mutableStateOf<MaintenanceEntity?>(null) }
    var editFinance by remember { mutableStateOf<FinancialEntryEntity?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                when (tab) { 4 -> "Operações de campo"; 5 -> "Estoque"; 6 -> "Máquinas"; else -> "Financeiro rural" },
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = { dialog = when (tab) { 4 -> "activity"; 5 -> "item"; 6 -> "machine"; else -> "finance" } }) { Text("+ Novo") }
        }
        when (tab) {
            4 -> {
                Text("Atividades", style = MaterialTheme.typography.titleMedium)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { TextButton(onClick = { dialog = "activity" }) { Text("Registrar atividade agrícola") } }
                    items(activities, key = { it.id }) { a ->
                        val plotName = plots.firstOrNull { it.id == a.plotId }?.name
                        val harvestName = harvests.firstOrNull { it.id == a.harvestId }?.name
                        val links = listOfNotNull(plotName?.let { "Talhão: $it" }, harvestName?.let { "Safra: $it" }).joinToString(" • ")
                        DataCard("${a.type} • ${a.performedAt}", listOf(a.description, links, a.responsible.takeIf { it.isNotBlank() }?.let { "Responsável: $it" }).filterNotNull().filter { it.isNotBlank() }.joinToString("\n"), onEdit = { editActivity = a; dialog = "activity" }, onDelete = { scope.launch { runCatching { db.fieldActivityDao().delete(a) }.onFailure { error = "Não foi possível excluir a atividade: ${it.message ?: "erro no banco de dados"}" } } })
                    }
                    item { HorizontalDivider(); Text("Aplicações de insumos", style = MaterialTheme.typography.titleMedium); TextButton(onClick = { dialog = "application" }) { Text("Registrar aplicação") } }
                    items(applications, key = { it.id }) { a ->
                        DataCard("${a.productName} • ${a.category}", "${a.dose} ${a.doseUnit} • ${a.appliedAreaHectares} ha • ${a.appliedAt}", onEdit = { editApplication = a; dialog = "application" }, onDelete = { scope.launch { db.inputApplicationDao().delete(a) } })
                    }
                    item { HorizontalDivider(); Text("Colheitas", style = MaterialTheme.typography.titleMedium); TextButton(onClick = { dialog = "harvestRecord" }) { Text("Registrar produção") } }
                    items(harvestRecords, key = { it.id }) { h ->
                        DataCard("${h.quantity} ${h.unit} • ${h.harvestedAt}", h.moisturePercent?.let { "Umidade: $it%" } ?: "Umidade não informada", onEdit = { editHarvestRecord = h; dialog = "harvestRecord" }, onDelete = { scope.launch { db.harvestRecordDao().delete(h) } })
                    }
                }
            }
            5 -> {
                Text("Produtos e materiais", style = MaterialTheme.typography.titleMedium)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { TextButton(onClick = { dialog = "item" }) { Text("Cadastrar item") } }
                    items(inventory, key = { it.id }) { item ->
                        val balance by db.inventoryMovementDao().observeBalance(item.id).collectAsState(initial = 0.0)
                        val lowStock = balance <= item.minimumQuantity
                        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text("${item.category} • Saldo: $balance ${item.unit}")
                            Text("Mínimo: ${item.minimumQuantity} ${item.unit}")
                            if (lowStock) Text("ALERTA: estoque no mínimo ou abaixo dele.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                            Row { TextButton(onClick = { editInventory = item; dialog = "item" }) { Text("Editar") }; TextButton(onClick = { dialog = "movement:${item.id}:ENTRADA" }) { Text("Entrada") }; TextButton(onClick = { dialog = "movement:${item.id}:SAIDA" }) { Text("Saída") }; TextButton(onClick = { scope.launch { runCatching { db.inventoryDao().delete(item) }.onFailure { error = "O item possui movimentações vinculadas e não pode ser excluído." } } }) { Text("Excluir") } }
                        } }
                    }
                    item { HorizontalDivider(); Text("Movimentações recentes", style = MaterialTheme.typography.titleMedium) }
                    items(movements, key = { it.id }) { m ->
                        val itemName = inventory.firstOrNull { it.id == m.itemId }?.name ?: "Item"
                        DataCard("$itemName • ${m.movementType}", "${m.quantity} • ${m.occurredAt}", onDelete = { scope.launch {
                            val removed = db.withTransaction {
                                val current = db.inventoryMovementDao().findById(m.id)
                                if (current == null) false else {
                                    val balance = db.inventoryMovementDao().getBalance(current.itemId)
                                    val resulting = balance - if (current.movementType == "ENTRADA") current.quantity else -current.quantity
                                    if (resulting < -0.000001) false else { db.inventoryMovementDao().delete(current); true }
                                }
                            }
                            if (!removed) error = "A movimentação não pode ser removida porque deixaria o estoque negativo ou já não existe."
                        } })
                    }
                }
            }
            6 -> {
                Text("Equipamentos", style = MaterialTheme.typography.titleMedium)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { TextButton(onClick = { dialog = "machine" }) { Text("Cadastrar máquina") } }
                    items(machinery, key = { it.id }) { m ->
                        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                            Text(m.name, style = MaterialTheme.typography.titleMedium)
                            Text("${m.category} • ${m.brand} ${m.model}")
                            Text("Horímetro/odômetro: ${m.currentMeter} ${m.meterUnit}")
                            val records = fuelRecords.filter { it.machineryId == m.id }
                            val average = OperationalCalculations.averageFuelConsumption(records, m.meterUnit)
                            Text("Abastecimentos: ${records.size} • Total: %.1f L • R$ %.2f".format(records.sumOf { it.liters }, records.sumOf { it.totalCost }))
                            Text(if (average == null) "Consumo médio: requer dois abastecimentos com tanque cheio." else if (m.meterUnit.equals("km", true)) "Consumo médio: %.2f L/100 km".format(average) else "Consumo médio: %.2f L/h".format(average))
                            Row { TextButton(onClick = { editMachinery = m; dialog = "machine" }) { Text("Editar") }; TextButton(onClick = { dialog = "maintenance:${m.id}" }) { Text("Manutenção") }; TextButton(onClick = { dialog = "fuel:${m.id}" }) { Text("Abastecer") }; TextButton(onClick = { scope.launch { runCatching { db.machineryDao().delete(m) }.onFailure { error = "A máquina possui abastecimentos ou manutenções vinculados e não pode ser excluída." } } }) { Text("Excluir") } }
                        } }
                    }
                    item { HorizontalDivider(); Text("Histórico de manutenção", style = MaterialTheme.typography.titleMedium) }
                    items(maintenance, key = { it.id }) { m ->
                        val machineName = machinery.firstOrNull { it.id == m.machineryId }?.name ?: "Máquina"
                        DataCard("$machineName • ${m.maintenanceType}", "${m.description} • ${m.performedAt} • R$ ${m.cost}", onEdit = { editMaintenance = m; dialog = "maintenance:${m.machineryId}" }, onDelete = { scope.launch { runCatching { db.maintenanceDao().delete(m) }.onFailure { error = "Não foi possível excluir a manutenção: ${it.message ?: "erro no banco"}" } } })
                    }
                    item { HorizontalDivider(); Text("Histórico de abastecimento", style = MaterialTheme.typography.titleMedium) }
                    items(fuelRecords, key = { "fuel-${it.id}" }) { f ->
                        val machineName = machinery.firstOrNull { it.id == f.machineryId }?.name ?: "Máquina"
                        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                            Text("$machineName • ${f.liters} L • R$ ${f.totalCost}", style = MaterialTheme.typography.titleSmall)
                            Text("${f.occurredAt} • ${f.meterAtRefuel} • ${if (f.isFullTank) "Tanque cheio" else "Abastecimento parcial"}", style = MaterialTheme.typography.bodySmall)
                        } }
                    }
                }
            }
            else -> {
                Text("Lançamentos", style = MaterialTheme.typography.titleMedium)
                val summary = OperationalCalculations.financialSummary(finance)
                Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) { Column(Modifier.padding(14.dp)) {
                    Text("Resultado por competência", style = MaterialTheme.typography.titleSmall)
                    Text("Receitas lançadas: R$ %.2f".format(summary.accruedIncome))
                    Text("Despesas lançadas: R$ %.2f".format(summary.accruedExpenses))
                    Text("Resultado: R$ %.2f".format(summary.accruedResult), style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    Text("Fluxo de caixa realizado", style = MaterialTheme.typography.titleSmall)
                    Text("Recebido: R$ %.2f • Pago: R$ %.2f".format(summary.receivedIncome, summary.paidExpenses))
                    Text("Saldo de caixa: R$ %.2f".format(summary.cashResult))
                    Text("A receber: R$ %.2f • A pagar: R$ %.2f".format(summary.pendingReceivables, summary.pendingPayables))
                } }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { TextButton(onClick = { dialog = "finance" }) { Text("Novo lançamento") } }
                    items(finance, key = { it.id }) { f ->
                        val property = properties.firstOrNull { it.id == f.propertyId }?.name ?: "Propriedade"
                        DataCard("${f.entryType} • ${f.description}", "$property • ${f.category} • R$ ${f.amount} • ${f.occurredAt} • ${f.paymentStatus}", onEdit = { editFinance = f; dialog = "finance" }, onDelete = { scope.launch { db.financialEntryDao().delete(f) } })
                    }
                }
            }
        }
    }

    when {
        dialog == "activity" -> ActivityForm(properties, plots, harvests, editActivity, onDismiss = { editActivity = null; dialog = "" }) { item -> scope.launch { if (item.id == 0L) db.fieldActivityDao().insert(item) else db.fieldActivityDao().update(item) }; editActivity = null; dialog = "" }
        dialog == "application" -> ApplicationForm(harvests, editApplication, onDismiss = { editApplication = null; dialog = "" }) { item -> scope.launch { if (item.id == 0L) db.inputApplicationDao().insert(item) else db.inputApplicationDao().update(item) }; editApplication = null; dialog = "" }
        dialog == "harvestRecord" -> HarvestRecordForm(harvests, editHarvestRecord, onDismiss = { editHarvestRecord = null; dialog = "" }) { item -> scope.launch { if (item.id == 0L) db.harvestRecordDao().insert(item) else db.harvestRecordDao().update(item) }; editHarvestRecord = null; dialog = "" }
        dialog == "item" -> InventoryForm(editInventory, onDismiss = { editInventory = null; dialog = "" }) { item -> scope.launch { if (item.id == 0L) db.inventoryDao().insert(item) else db.inventoryDao().update(item) }; editInventory = null; dialog = "" }
        dialog.startsWith("movement:") -> {
            val p = dialog.split(":")
            MovementForm(p.getOrNull(1)?.toLongOrNull() ?: 0L, p.getOrNull(2) ?: "ENTRADA", onDismiss = { dialog = "" }) { item -> scope.launch {
                val inserted = db.withTransaction {
                    val fresh = db.inventoryDao().findById(item.itemId)
                    val currentBalance = db.inventoryMovementDao().getBalance(item.itemId)
                    if (fresh == null) false
                    else if (item.movementType == "SAIDA" && item.quantity > currentBalance + 0.000001) false
                    else { db.inventoryMovementDao().insert(item); true }
                }
                if (!inserted) error = "Não foi possível registrar a movimentação: item inexistente ou saldo insuficiente."
            }; dialog = "" }
        }
        dialog == "machine" -> MachineryForm(editMachinery, onDismiss = { editMachinery = null; dialog = "" }) { item -> scope.launch { if (item.id == 0L) db.machineryDao().insert(item) else db.machineryDao().update(item) }; editMachinery = null; dialog = "" }
        dialog.startsWith("maintenance:") -> MaintenanceForm(dialog.substringAfter(":").toLongOrNull() ?: editMaintenance?.machineryId ?: 0L, editMaintenance, onDismiss = { editMaintenance = null; dialog = "" }) { item -> scope.launch { if (item.id == 0L) db.maintenanceDao().insert(item) else db.maintenanceDao().update(item) }; editMaintenance = null; dialog = "" }
        dialog.startsWith("fuel:") -> {
            val machineId = dialog.substringAfter(":").toLongOrNull() ?: 0L
            val machine = machinery.firstOrNull { it.id == machineId }
            if (machine != null) FuelForm(machine, onDismiss = { dialog = "" }) { item ->
                scope.launch {
                    runCatching {
                        db.withTransaction {
                            val current = checkNotNull(db.machineryDao().findById(machineId)) { "Máquina não encontrada." }
                            val latest = db.fuelRecordDao().findLatestByMeter(machineId)
                            require(item.meterAtRefuel + 0.000001 >= current.currentMeter) { "O horímetro/odômetro não pode ser reduzido." }
                            require(latest == null || item.meterAtRefuel + 0.000001 >= latest.meterAtRefuel) { "A leitura não pode ser inferior a um abastecimento anterior." }
                            db.fuelRecordDao().insert(item)
                            db.machineryDao().update(current.copy(currentMeter = item.meterAtRefuel))
                        }
                    }.onFailure { error = it.message ?: "Falha ao registrar abastecimento." }
                }
                dialog = ""
            }
        }
        dialog == "finance" -> FinanceForm(properties, editFinance, onDismiss = { editFinance = null; dialog = "" }) { item -> scope.launch { if (item.id == 0L) db.financialEntryDao().insert(item) else db.financialEntryDao().update(item) }; editFinance = null; dialog = "" }
    }
    if (error.isNotBlank()) AlertDialog(onDismissRequest = { error = "" }, title = { Text("Operação não permitida") }, text = { Text(error) }, confirmButton = { TextButton(onClick = { error = "" }) { Text("OK") } })
}

@Composable
private fun DataCard(title: String, detail: String, onEdit: (() -> Unit)? = null, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(detail, style = MaterialTheme.typography.bodySmall)
        Row { if (onEdit != null) TextButton(onClick = onEdit) { Text("Editar") }; TextButton(onClick = onDelete) { Text("Excluir") } }
    } }
}

@Composable
private fun Choice(label: String, options: List<Pair<Long, String>>, selected: Long, onSelect: (Long) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), enabled = options.isNotEmpty()) {
            Text(options.firstOrNull { it.first == selected }?.second ?: "Selecione $label")
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option.second) }, onClick = { onSelect(option.first); expanded = false }) }
        }
    }
}

@Composable
private fun ActivityForm(properties: List<PropertyEntity>, plots: List<PlotEntity>, harvests: List<HarvestEntity>, existing: FieldActivityEntity? = null, onDismiss: () -> Unit, onSave: (FieldActivityEntity) -> Unit) {
    var property by remember { mutableLongStateOf(existing?.propertyId ?: properties.firstOrNull()?.id ?: 0L) }
    var plotId by remember { mutableStateOf(existing?.plotId) }
    var harvestId by remember { mutableStateOf(existing?.harvestId) }
    var type by remember { mutableStateOf(existing?.type ?: "Plantio") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var date by remember { mutableStateOf(existing?.performedAt ?: java.time.LocalDate.now().toString()) }
    var responsible by remember { mutableStateOf(existing?.responsible ?: "") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Atividade agrícola" else "Editar atividade") }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Choice("propriedade", properties.map { it.id to it.name }, property) { property = it; plotId = null; harvestId = null }
        Choice("talhão opcional", listOf(0L to "Sem talhão") + plots.filter { it.propertyId == property }.map { it.id to it.name }, plotId ?: 0L) { plotId = it.takeIf { id -> id != 0L } }
        Choice("safra opcional", listOf(0L to "Sem safra") + harvests.filter { it.propertyId == property }.map { it.id to it.name }, harvestId ?: 0L) { harvestId = it.takeIf { id -> id != 0L } }
        OutlinedTextField(type, { type = it }, label = { Text("Tipo (plantio, irrigação, preparo...)") })
        OutlinedTextField(description, { description = it }, label = { Text("Descrição *") })
        OutlinedTextField(date, { date = it }, label = { Text("Data (AAAA-MM-DD)") })
        OutlinedTextField(responsible, { responsible = it }, label = { Text("Responsável") })
    } }, confirmButton = { Button(enabled = properties.any { it.id == property } && description.isNotBlank() && (plotId == null || plots.any { it.id == plotId && it.propertyId == property }) && (harvestId == null || harvests.any { it.id == harvestId && it.propertyId == property }) && runCatching { java.time.LocalDate.parse(date) }.isSuccess, onClick = { onSave(FieldActivityEntity(id = existing?.id ?: 0L, propertyId = property, plotId = plotId, harvestId = harvestId, type = type.trim(), description = description.trim(), performedAt = date, responsible = responsible.trim(), notes = existing?.notes ?: "")) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun ApplicationForm(harvests: List<HarvestEntity>, existing: InputApplicationEntity? = null, onDismiss: () -> Unit, onSave: (InputApplicationEntity) -> Unit) {
    var harvest by remember { mutableLongStateOf(existing?.harvestId ?: harvests.firstOrNull()?.id ?: 0L) }
    var category by remember { mutableStateOf(existing?.category ?: "Fertilizante") }
    var product by remember { mutableStateOf(existing?.productName ?: "") }
    var dose by remember { mutableStateOf(existing?.dose?.toString() ?: "") }
    var unit by remember { mutableStateOf(existing?.doseUnit ?: "L/ha") }
    var area by remember { mutableStateOf(existing?.appliedAreaHectares?.toString() ?: "") }
    var date by remember { mutableStateOf(existing?.appliedAt ?: java.time.LocalDate.now().toString()) }
    val d = dose.replace(',', '.').toDoubleOrNull(); val a = area.replace(',', '.').toDoubleOrNull()
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Aplicação de insumo" else "Editar aplicação") }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Choice("safra", harvests.map { it.id to it.name }, harvest) { harvest = it }
        OutlinedTextField(category, { category = it }, label = { Text("Categoria (fertilizante/defensivo)") })
        OutlinedTextField(product, { product = it }, label = { Text("Produto *") })
        OutlinedTextField(dose, { dose = it }, label = { Text("Dose *") })
        OutlinedTextField(unit, { unit = it }, label = { Text("Unidade da dose") })
        OutlinedTextField(area, { area = it }, label = { Text("Área aplicada (ha) *") })
        OutlinedTextField(date, { date = it }, label = { Text("Data") })
    } }, confirmButton = { Button(enabled = harvests.any { it.id == harvest } && product.isNotBlank() && d != null && d > 0 && a != null && a > 0 && runCatching { java.time.LocalDate.parse(date) }.isSuccess, onClick = { onSave(InputApplicationEntity(id = existing?.id ?: 0L, harvestId = harvest, category = category.trim(), productName = product.trim(), dose = d!!, doseUnit = unit.trim(), appliedAreaHectares = a!!, appliedAt = date, notes = existing?.notes ?: "")) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun HarvestRecordForm(harvests: List<HarvestEntity>, existing: HarvestRecordEntity? = null, onDismiss: () -> Unit, onSave: (HarvestRecordEntity) -> Unit) {
    var harvest by remember { mutableLongStateOf(existing?.harvestId ?: harvests.firstOrNull()?.id ?: 0L) }
    var date by remember { mutableStateOf(existing?.harvestedAt ?: java.time.LocalDate.now().toString()) }
    var quantity by remember { mutableStateOf(existing?.quantity?.toString() ?: "") }
    var unit by remember { mutableStateOf(existing?.unit ?: "kg") }
    var moisture by remember { mutableStateOf(existing?.moisturePercent?.toString() ?: "") }
    val q = quantity.replace(',', '.').toDoubleOrNull(); val m = moisture.replace(',', '.').toDoubleOrNull()
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Registro de colheita" else "Editar colheita") }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Choice("safra", harvests.map { it.id to it.name }, harvest) { harvest = it }
        OutlinedTextField(date, { date = it }, label = { Text("Data") })
        OutlinedTextField(quantity, { quantity = it }, label = { Text("Quantidade *") })
        OutlinedTextField(unit, { unit = it }, label = { Text("Unidade (kg, saca, t)") })
        OutlinedTextField(moisture, { moisture = it }, label = { Text("Umidade (%) opcional") })
    } }, confirmButton = { Button(enabled = harvests.any { it.id == harvest } && q != null && q > 0 && (moisture.isBlank() || m != null && m in 0.0..100.0) && runCatching { java.time.LocalDate.parse(date) }.isSuccess, onClick = { onSave(HarvestRecordEntity(id = existing?.id ?: 0L, harvestId = harvest, harvestedAt = date, quantity = q!!, unit = unit.trim(), moisturePercent = m, notes = existing?.notes ?: "")) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun InventoryForm(existing: InventoryEntity? = null, onDismiss: () -> Unit, onSave: (InventoryEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }; var category by remember { mutableStateOf(existing?.category ?: "Insumo") }; var unit by remember { mutableStateOf(existing?.unit ?: "kg") }; var minimum by remember { mutableStateOf(existing?.minimumQuantity?.toString() ?: "0") }
    val min = minimum.replace(',', '.').toDoubleOrNull()
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Novo item de estoque" else "Editar item") }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(name, { name = it }, label = { Text("Nome *") }); OutlinedTextField(category, { category = it }, label = { Text("Categoria") }); OutlinedTextField(unit, { unit = it }, label = { Text("Unidade") }); OutlinedTextField(minimum, { minimum = it }, label = { Text("Estoque mínimo") })
    } }, confirmButton = { Button(enabled = name.isNotBlank() && min != null && min >= 0, onClick = { onSave(InventoryEntity(id = existing?.id ?: 0L, name = name.trim(), category = category.trim(), unit = unit.trim(), minimumQuantity = min!!, notes = existing?.notes ?: "")) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun MovementForm(itemId: Long, type: String, onDismiss: () -> Unit, onSave: (InventoryMovementEntity) -> Unit) {
    var quantity by remember { mutableStateOf("") }; var date by remember { mutableStateOf(java.time.LocalDate.now().toString()) }; var reference by remember { mutableStateOf("") }
    val q = quantity.replace(',', '.').toDoubleOrNull()
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (type == "ENTRADA") "Entrada no estoque" else "Saída do estoque") }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(quantity, { quantity = it }, label = { Text("Quantidade *") }); OutlinedTextField(date, { date = it }, label = { Text("Data") }); OutlinedTextField(reference, { reference = it }, label = { Text("Documento/referência") })
    } }, confirmButton = { Button(enabled = q != null && q > 0 && runCatching { java.time.LocalDate.parse(date) }.isSuccess, onClick = { onSave(InventoryMovementEntity(itemId = itemId, movementType = type, quantity = q!!, occurredAt = date, reference = reference.trim())) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun MachineryForm(existing: MachineryEntity? = null, onDismiss: () -> Unit, onSave: (MachineryEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }; var category by remember { mutableStateOf(existing?.category ?: "Trator") }; var brand by remember { mutableStateOf(existing?.brand ?: "") }; var model by remember { mutableStateOf(existing?.model ?: "") }; var meter by remember { mutableStateOf(existing?.currentMeter?.toString() ?: "0") }; var unit by remember { mutableStateOf(existing?.meterUnit ?: "h") }
    val value = meter.replace(',', '.').toDoubleOrNull()
    val minimumMeter = existing?.currentMeter ?: 0.0
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Nova máquina" else "Editar máquina") }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(name, { name = it }, label = { Text("Nome *") }); OutlinedTextField(category, { category = it }, label = { Text("Categoria") }); OutlinedTextField(brand, { brand = it }, label = { Text("Marca") }); OutlinedTextField(model, { model = it }, label = { Text("Modelo") }); OutlinedTextField(meter, { meter = it }, label = { Text("Horímetro/odômetro atual") }, isError = value != null && value < minimumMeter); OutlinedTextField(unit, { unit = it }, label = { Text("Unidade (h/km)") })
        if (minimumMeter > 0) Text("A leitura não pode ser menor que o valor já registrado: $minimumMeter $unit.", style = MaterialTheme.typography.bodySmall)
    } }, confirmButton = { Button(enabled = name.isNotBlank() && value != null && Validation.validMeterReading(minimumMeter, value) && unit.trim().isNotBlank(), onClick = { onSave(MachineryEntity(id = existing?.id ?: 0L, name = name.trim(), category = category.trim(), brand = brand.trim(), model = model.trim(), identifier = existing?.identifier ?: "", currentMeter = value!!, meterUnit = unit.trim(), notes = existing?.notes ?: "")) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun MaintenanceForm(machineId: Long, existing: MaintenanceEntity? = null, onDismiss: () -> Unit, onSave: (MaintenanceEntity) -> Unit) {
    var type by remember { mutableStateOf(existing?.maintenanceType ?: "Preventiva") }; var description by remember { mutableStateOf(existing?.description ?: "") }; var date by remember { mutableStateOf(existing?.performedAt ?: java.time.LocalDate.now().toString()) }; var cost by remember { mutableStateOf(existing?.cost?.toString() ?: "0") }; var next by remember { mutableStateOf(existing?.nextServiceAt ?: "") }
    val c = cost.replace(',', '.').toDoubleOrNull()
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Manutenção" else "Editar manutenção") }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(type, { type = it }, label = { Text("Tipo") }); OutlinedTextField(description, { description = it }, label = { Text("Descrição *") }); OutlinedTextField(date, { date = it }, label = { Text("Data") }); OutlinedTextField(cost, { cost = it }, label = { Text("Custo (R$)") }); OutlinedTextField(next, { next = it }, label = { Text("Próxima manutenção (AAAA-MM-DD)") })
    } }, confirmButton = { Button(enabled = description.isNotBlank() && c != null && c >= 0 && runCatching { java.time.LocalDate.parse(date) }.isSuccess && (next.isBlank() || runCatching { java.time.LocalDate.parse(next) }.isSuccess), onClick = { onSave(MaintenanceEntity(id = existing?.id ?: 0L, machineryId = machineId, maintenanceType = type.trim(), description = description.trim(), performedAt = date, meterAtService = existing?.meterAtService, cost = c!!, nextServiceAt = next, notes = existing?.notes ?: "")) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun FinanceForm(properties: List<PropertyEntity>, existing: FinancialEntryEntity? = null, onDismiss: () -> Unit, onSave: (FinancialEntryEntity) -> Unit) {
    var property by remember { mutableLongStateOf(existing?.propertyId ?: properties.firstOrNull()?.id ?: 0L) }; var type by remember { mutableStateOf(existing?.entryType ?: "DESPESA") }; var category by remember { mutableStateOf(existing?.category ?: "Insumos") }; var description by remember { mutableStateOf(existing?.description ?: "") }; var amount by remember { mutableStateOf(existing?.amount?.toString() ?: "") }; var date by remember { mutableStateOf(existing?.occurredAt ?: java.time.LocalDate.now().toString()) }; var status by remember { mutableStateOf(existing?.paymentStatus?.takeIf { it.equals("Pago", true) || it.equals("Recebido", true) } ?: "Pendente") }
    val a = amount.replace(',', '.').toDoubleOrNull()
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Lançamento financeiro" else "Editar lançamento") }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Choice("propriedade", properties.map { it.id to it.name }, property) { property = it }
        OutlinedTextField(type, { type = it.uppercase() }, label = { Text("Tipo: RECEITA ou DESPESA") })
        OutlinedTextField(category, { category = it }, label = { Text("Categoria") })
        OutlinedTextField(description, { description = it }, label = { Text("Descrição *") })
        OutlinedTextField(amount, { amount = it }, label = { Text("Valor (R$) *") })
        OutlinedTextField(date, { date = it }, label = { Text("Data") })
        Choice("situação", listOf(0L to "Pendente", 1L to if (type == "RECEITA") "Recebido" else "Pago"), if (status.equals("Pago", true) || status.equals("Recebido", true)) 1L else 0L) { status = if (it == 0L) "Pendente" else if (type == "RECEITA") "Recebido" else "Pago" }
    } }, confirmButton = { Button(enabled = properties.any { it.id == property } && type in listOf("RECEITA", "DESPESA") && description.isNotBlank() && a != null && a > 0 && runCatching { java.time.LocalDate.parse(date) }.isSuccess, onClick = { onSave(FinancialEntryEntity(id = existing?.id ?: 0L, propertyId = property, entryType = type, category = category.trim(), description = description.trim(), amount = a!!, occurredAt = date, paymentStatus = status, notes = existing?.notes ?: "")) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}


@Composable
private fun FuelForm(machine: MachineryEntity, onDismiss: () -> Unit, onSave: (FuelRecordEntity) -> Unit) {
    var liters by remember { mutableStateOf("") }
    var totalCost by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(java.time.LocalDate.now().toString()) }
    var meter by remember { mutableStateOf(machine.currentMeter.toString()) }
    var fullTank by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }
    val parsedLiters = liters.replace(',', '.').toDoubleOrNull()
    val parsedCost = totalCost.replace(',', '.').toDoubleOrNull()
    val parsedMeter = meter.replace(',', '.').toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Abastecimento • ${machine.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(liters, { liters = it }, label = { Text("Litros abastecidos *") }, singleLine = true)
                OutlinedTextField(totalCost, { totalCost = it }, label = { Text("Valor total (R$) *") }, singleLine = true)
                OutlinedTextField(date, { date = it }, label = { Text("Data (AAAA-MM-DD)") }, singleLine = true)
                OutlinedTextField(meter, { meter = it }, label = { Text("Horímetro/odômetro (${machine.meterUnit})") }, singleLine = true)
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = fullTank, onCheckedChange = { fullTank = it })
                    Text("Tanque completado (para cálculo de consumo)")
                }
                OutlinedTextField(notes, { notes = it }, label = { Text("Observações") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                enabled = parsedLiters != null && parsedLiters > 0 &&
                    parsedCost != null && parsedCost >= 0 &&
                    parsedMeter != null && parsedMeter >= machine.currentMeter &&
                    runCatching { java.time.LocalDate.parse(date) }.isSuccess,
                onClick = {
                    onSave(FuelRecordEntity(
                        machineryId = machine.id,
                        liters = parsedLiters!!,
                        totalCost = parsedCost!!,
                        occurredAt = date,
                        meterAtRefuel = parsedMeter!!,
                        isFullTank = fullTank,
                        notes = notes.trim()
                    ))
                }
            ) { Text("Salvar abastecimento") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
