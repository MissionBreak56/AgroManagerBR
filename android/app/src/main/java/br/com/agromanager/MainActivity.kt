package br.com.agromanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.agromanager.data.*
import br.com.agromanager.domain.Validation
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val db = AgroDatabase.getInstance(applicationContext)
        setContent { AgroManagerApp(db) }
    }
}

private val AgroDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9BCB70),
    onPrimary = Color(0xFF172312),
    primaryContainer = Color(0xFF29462D),
    onPrimaryContainer = Color(0xFFD8F2C0),
    secondary = Color(0xFFE1BE69),
    onSecondary = Color(0xFF302407),
    background = Color(0xFF0D120F),
    onBackground = Color(0xFFE5ECE5),
    surface = Color(0xFF141B16),
    onSurface = Color(0xFFE5ECE5),
    surfaceVariant = Color(0xFF29352D),
    onSurfaceVariant = Color(0xFFC6D2C7),
    outline = Color(0xFF647466),
    error = Color(0xFFFFB4AB)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgroManagerApp(db: AgroDatabase) {
    val properties by db.propertyDao().observeAll().collectAsState(initial = emptyList())
    val plots by db.plotDao().observeAll().collectAsState(initial = emptyList())
    val crops by db.cropDao().observeAll().collectAsState(initial = emptyList())
    val harvests by db.harvestDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    // 10 = início, 11 = agrupamento de cadastros e ferramentas; 0-9 mantêm os módulos internos.
    var tab by remember { mutableIntStateOf(10) }
    val selectedNavigation = when (tab) {
        10 -> 0
        4 -> 1
        5 -> 2
        6 -> 3
        7 -> 4
        else -> 5
    }
    var dialog by remember { mutableStateOf("") }
    var editingProperty by remember { mutableStateOf<PropertyEntity?>(null) }
    var editingPlot by remember { mutableStateOf<PlotEntity?>(null) }
    var editingCrop by remember { mutableStateOf<CropEntity?>(null) }
    var editingHarvest by remember { mutableStateOf<HarvestEntity?>(null) }
    var error by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = AgroDarkColorScheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Text("AgroManager BR", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            floatingActionButton = {
                if (tab in 0..3) {
                    FloatingActionButton(onClick = {
                        editingProperty = null
                        dialog = when (tab) { 0 -> "property"; 1 -> "plot"; 2 -> "crop"; else -> "harvest" }
                    }) { Icon(Icons.Default.Add, contentDescription = "Adicionar") }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    NavigationBarItem(
                        selected = selectedNavigation == 0,
                        onClick = { tab = 10 },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Início", maxLines = 1, softWrap = false, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedNavigation == 1,
                        onClick = { tab = 4 },
                        icon = { Icon(Icons.Default.Agriculture, contentDescription = null) },
                        label = { Text("Campo", maxLines = 1, softWrap = false, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedNavigation == 2,
                        onClick = { tab = 5 },
                        icon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
                        label = { Text("Estoque", maxLines = 1, softWrap = false, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedNavigation == 3,
                        onClick = { tab = 6 },
                        icon = { Icon(Icons.Default.PrecisionManufacturing, contentDescription = null) },
                        label = { Text("Máq.", maxLines = 1, softWrap = false, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedNavigation == 4,
                        onClick = { tab = 7 },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                        label = { Text("Caixa", maxLines = 1, softWrap = false, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedNavigation == 5,
                        onClick = { tab = 11 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Mais", maxLines = 1, softWrap = false, fontSize = 10.sp) }
                    )
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                when (tab) {
                    10 -> HomeDashboard(
                        properties = properties,
                        plots = plots,
                        harvests = harvests,
                        onOpenField = { tab = 4 },
                        onOpenStock = { tab = 5 },
                        onOpenMachinery = { tab = 6 },
                        onOpenFinance = { tab = 7 },
                        onOpenMore = { tab = 11 }
                    )
                    11 -> MoreModulesPanel(onNavigate = { tab = it })
                    0 -> {
                        Text("Propriedades", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        LazyColumn(contentPadding = PaddingValues(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(properties, key = { it.id }) { item ->
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Text(listOf(item.municipality, item.state).filter { it.isNotBlank() }.joinToString(" - ").ifBlank { "Localização não informada" })
                                        Text("%.2f ha".format(item.totalAreaHectares), style = MaterialTheme.typography.bodySmall)
                                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                            TextButton(onClick = { editingProperty = item; dialog = "property" }) { Text("Editar") }
                                            TextButton(onClick = {
                                                scope.launch {
                                                    try { db.propertyDao().deleteById(item.id) }
                                                    catch (_: Exception) { error = "Não é possível excluir a propriedade enquanto houver talhões, safras, atividades ou lançamentos financeiros vinculados." }
                                                }
                                            }) { Text("Excluir") }
                                        }
                                    }
                                }
                            }
                            if (properties.isEmpty()) item { EmptyState("Cadastre sua primeira propriedade.") }
                        }
                    }
                    1 -> {
                        Text("Talhões", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        LazyColumn(contentPadding = PaddingValues(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(plots, key = { it.id }) { plot ->
                                val parent = properties.firstOrNull { it.id == plot.propertyId }?.name ?: "Propriedade indisponível"
                                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                                    Text(plot.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(parent)
                                    Text("%.2f ha".format(plot.areaHectares))
                                    if (plot.soilType.isNotBlank()) Text("Solo: ${plot.soilType}")
                                    Row {
                                        TextButton(onClick = { editingPlot = plot; dialog = "plot" }) { Text("Editar") }
                                        TextButton(onClick = {
                                            scope.launch {
                                                runCatching { db.plotDao().deleteById(plot.id) }
                                                    .onFailure { error = "Não foi possível excluir o talhão. Verifique vínculos com safras ou atividades." }
                                            }
                                        }) { Text("Excluir") }
                                    }
                                } }
                            }
                            if (plots.isEmpty()) item { EmptyState("Cadastre talhões e vincule-os a uma propriedade.") }
                        }
                    }
                    2 -> {
                        Text("Culturas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        LazyColumn(contentPadding = PaddingValues(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(crops, key = { it.id }) { crop ->
                                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                                    Text(crop.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    if (crop.cultivar.isNotBlank()) Text("Cultivar: ${crop.cultivar}")
                                    Text("Ciclo: ${crop.cycleDays} dias")
                                    Row {
                                        TextButton(onClick = { editingCrop = crop; dialog = "crop" }) { Text("Editar") }
                                        TextButton(onClick = {
                                            scope.launch {
                                                runCatching { db.cropDao().deleteById(crop.id) }
                                                    .onFailure { error = "Não é possível excluir esta cultura porque existe uma safra vinculada a ela." }
                                            }
                                        }) { Text("Excluir") }
                                    }
                                } }
                            }
                            if (crops.isEmpty()) item { EmptyState("Cadastre culturas para utilizá-las nas safras.") }
                        }
                    }
                    3 -> {
                        Text("Safras", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        LazyColumn(contentPadding = PaddingValues(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(harvests, key = { it.id }) { harvest ->
                                val property = properties.firstOrNull { it.id == harvest.propertyId }?.name ?: "Propriedade"
                                val crop = crops.firstOrNull { it.id == harvest.cropId }?.name ?: "Cultura"
                                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                                    Text(harvest.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text("$property • $crop")
                                    Text("Área: %.2f ha • ${harvest.status}".format(harvest.areaHectares))
                                    if (harvest.startDate.isNotBlank()) Text("Início: ${harvest.startDate}")
                                    Row {
                                        TextButton(onClick = { editingHarvest = harvest; dialog = "harvest" }) { Text("Editar") }
                                        TextButton(onClick = {
                                            scope.launch {
                                                runCatching { db.harvestDao().deleteById(harvest.id) }
                                                    .onFailure { error = "A safra possui aplicações ou registros de colheita vinculados. Remova ou realoque esses registros antes de excluí-la." }
                                            }
                                        }) { Text("Excluir") }
                                    }
                                } }
                            }
                            if (harvests.isEmpty()) item { EmptyState("Cadastre uma cultura e uma propriedade antes de criar uma safra.") }
                        }
                    }
                    8 -> ReportsPanel(db)
                    9 -> BackupPanel(db)
                    else -> OperationsPanel(db, tab)
                }
            }
        }

        if (error.isNotBlank()) {
            AlertDialog(onDismissRequest = { error = "" }, title = { Text("Operação não permitida") }, text = { Text(error) }, confirmButton = { TextButton(onClick = { error = "" }) { Text("OK") } })
        }
        when (dialog) {
            "property" -> PropertyDialog(editingProperty, onDismiss = { dialog = "" }) { item ->
                scope.launch { if (item.id == 0L) db.propertyDao().insert(item) else db.propertyDao().update(item) }
                dialog = ""
            }
            "plot" -> PlotDialog(properties, editingPlot, onDismiss = { editingPlot = null; dialog = "" }) { dbItem ->
                scope.launch { if (dbItem.id == 0L) db.plotDao().insert(dbItem) else db.plotDao().update(dbItem) }
                editingPlot = null
                dialog = ""
            }
            "crop" -> CropDialog(editingCrop, onDismiss = { editingCrop = null; dialog = "" }) { item ->
                scope.launch { if (item.id == 0L) db.cropDao().insert(item) else db.cropDao().update(item) }
                editingCrop = null
                dialog = ""
            }
            "harvest" -> HarvestDialog(properties, plots, crops, editingHarvest, onDismiss = { editingHarvest = null; dialog = "" }) { item ->
                scope.launch { if (item.id == 0L) db.harvestDao().insert(item) else db.harvestDao().update(item) }
                editingHarvest = null
                dialog = ""
            }
        }
    }
}

@Composable
private fun HomeDashboard(
    properties: List<PropertyEntity>,
    plots: List<PlotEntity>,
    harvests: List<HarvestEntity>,
    onOpenField: () -> Unit,
    onOpenStock: () -> Unit,
    onOpenMachinery: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenMore: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Visão geral", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Summary("Propriedades", properties.size)
                Summary("Talhões", plots.size)
                Summary("Safras", harvests.size)
            }
        }
        Text("Acesso rápido", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardActionCard(
                modifier = Modifier.weight(1f),
                title = "Campo",
                description = "Atividades, aplicações e colheitas",
                onClick = onOpenField
            )
            DashboardActionCard(
                modifier = Modifier.weight(1f),
                title = "Estoque",
                description = "Produtos, entradas e saídas",
                onClick = onOpenStock
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardActionCard(
                modifier = Modifier.weight(1f),
                title = "Máquinas",
                description = "Manutenção e abastecimentos",
                onClick = onOpenMachinery
            )
            DashboardActionCard(
                modifier = Modifier.weight(1f),
                title = "Financeiro",
                description = "Receitas, despesas e caixa",
                onClick = onOpenFinance
            )
        }
        OutlinedButton(
            onClick = onOpenMore,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Settings, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Cadastros, relatórios e backup")
        }
        Text(
            "Os dados ficam salvos neste aparelho e continuam disponíveis sem internet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DashboardActionCard(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(modifier = modifier.heightIn(min = 142.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onClick) { Text("Abrir") }
        }
    }
}

@Composable
private fun MoreModulesPanel(onNavigate: (Int) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mais módulos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Cadastros e ferramentas que não precisam ficar na navegação principal.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SettingsGroup("Cadastros") {
            SettingsRow("Propriedades", "Dados das fazendas e áreas", 0, onNavigate)
            SettingsRow("Talhões", "Divisão das áreas produtivas", 1, onNavigate)
            SettingsRow("Culturas", "Espécies, cultivares e ciclos", 2, onNavigate)
            SettingsRow("Safras", "Planejamento e acompanhamento", 3, onNavigate)
        }
        SettingsGroup("Relatórios e dados") {
            SettingsRow("Relatórios", "Produtividade e indicadores financeiros", 8, onNavigate)
            SettingsRow("Backup e restauração", "Cópia local e recuperação do banco", 9, onNavigate)
        }
        SettingsGroup("Preferências") {
            Text(
                "Tema escuro ativado por padrão.",
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "O AgroManager BR funciona localmente e não exige conta ou servidor.",
                Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column {
            Text(
                title,
                Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    description: String,
    destination: Int,
    onNavigate: (Int) -> Unit
) {
    TextButton(
        onClick = { onNavigate(destination) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun Summary(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun EmptyState(message: String) {
    Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.large) {
        Text(message, Modifier.padding(18.dp))
    }
}

@Composable
private fun PropertyDialog(existing: PropertyEntity?, onDismiss: () -> Unit, onSave: (PropertyEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var city by remember { mutableStateOf(existing?.municipality ?: "") }
    var state by remember { mutableStateOf(existing?.state ?: "") }
    var area by remember { mutableStateOf(existing?.totalAreaHectares?.toString() ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    val parsedArea = area.replace(',', '.').toDoubleOrNull()
    val valid = Validation.validName(name) && (area.isBlank() || parsedArea?.let { Validation.validArea(it) } == true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nova propriedade" else "Editar propriedade") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nome *") }, singleLine = true)
            OutlinedTextField(city, { city = it }, label = { Text("Município") }, singleLine = true)
            OutlinedTextField(state, { state = it.take(2).uppercase() }, label = { Text("UF") }, singleLine = true)
            OutlinedTextField(area, { area = it }, label = { Text("Área total (ha)") }, singleLine = true, isError = area.isNotBlank() && parsedArea == null)
            OutlinedTextField(notes, { notes = it }, label = { Text("Observações") }, minLines = 2)
        } },
        confirmButton = { Button(enabled = valid, onClick = {
            onSave(PropertyEntity(id = existing?.id ?: 0, name = name.trim(), municipality = city.trim(), state = state.trim(), totalAreaHectares = parsedArea ?: 0.0, notes = notes.trim(), createdAt = existing?.createdAt ?: System.currentTimeMillis()))
        }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun PlotDialog(properties: List<PropertyEntity>, existing: PlotEntity? = null, onDismiss: () -> Unit, onSave: (PlotEntity) -> Unit) {
    var propertyId by remember { mutableLongStateOf(existing?.propertyId ?: properties.firstOrNull()?.id ?: 0L) }
    var expanded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var area by remember { mutableStateOf(existing?.areaHectares?.toString() ?: "") }
    var soil by remember { mutableStateOf(existing?.soilType ?: "") }
    val parent = properties.firstOrNull { it.id == propertyId }
    val parsed = area.replace(',', '.').toDoubleOrNull()
    val valid = parent != null && Validation.validName(name) && parsed != null && Validation.validPlotArea(parsed, parent.totalAreaHectares)
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Novo talhão" else "Editar talhão") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), enabled = properties.isNotEmpty() && existing == null) {
                    Text(parent?.name ?: "Selecione a propriedade")
                }
                DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                    properties.forEach { p -> DropdownMenuItem(text = { Text(p.name) }, onClick = { propertyId = p.id; expanded = false }) }
                }
            }
            OutlinedTextField(name, { name = it }, label = { Text("Nome do talhão *") }, singleLine = true)
            OutlinedTextField(area, { area = it }, label = { Text("Área (ha) *") }, singleLine = true, isError = area.isNotBlank() && !valid)
            OutlinedTextField(soil, { soil = it }, label = { Text("Tipo de solo") }, singleLine = true)
            if (parent != null && parent.totalAreaHectares > 0) Text("Área da propriedade: %.2f ha".format(parent.totalAreaHectares), style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = { Button(enabled = valid, onClick = { onSave(PlotEntity(id = existing?.id ?: 0L, propertyId = propertyId, name = name.trim(), areaHectares = parsed!!, soilType = soil.trim(), notes = existing?.notes ?: "")) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun CropDialog(existing: CropEntity? = null, onDismiss: () -> Unit, onSave: (CropEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var cultivar by remember { mutableStateOf(existing?.cultivar ?: "") }
    var cycle by remember { mutableStateOf(existing?.cycleDays?.toString() ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    val days = cycle.toIntOrNull() ?: 0
    val valid = Validation.validName(name) && (cycle.isBlank() || (cycle.toIntOrNull()?.let { Validation.validCycleDays(it) } == true))
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Nova cultura" else "Editar cultura") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Cultura *") }, singleLine = true)
            OutlinedTextField(cultivar, { cultivar = it }, label = { Text("Cultivar") }, singleLine = true)
            OutlinedTextField(cycle, { cycle = it.filter(Char::isDigit) }, label = { Text("Ciclo (dias)") }, singleLine = true)
            OutlinedTextField(notes, { notes = it }, label = { Text("Observações") }, minLines = 2)
        }
    }, confirmButton = { Button(enabled = valid, onClick = { onSave(CropEntity(id = existing?.id ?: 0L, name = name.trim(), cultivar = cultivar.trim(), cycleDays = days, notes = notes.trim())) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun HarvestDialog(properties: List<PropertyEntity>, plots: List<PlotEntity>, crops: List<CropEntity>, existing: HarvestEntity? = null, onDismiss: () -> Unit, onSave: (HarvestEntity) -> Unit) {
    var propertyId by remember { mutableLongStateOf(existing?.propertyId ?: properties.firstOrNull()?.id ?: 0L) }
    var cropId by remember { mutableLongStateOf(existing?.cropId ?: crops.firstOrNull()?.id ?: 0L) }
    var plotId by remember { mutableStateOf(existing?.plotId) }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var area by remember { mutableStateOf(existing?.areaHectares?.toString() ?: "") }
    var start by remember { mutableStateOf(existing?.startDate ?: "") }
    var end by remember { mutableStateOf(existing?.endDate ?: "") }
    var status by remember { mutableStateOf(existing?.status ?: "Planejada") }
    var menu by remember { mutableStateOf("") }
    val propertyPlots = plots.filter { it.propertyId == propertyId }
    val parsed = area.replace(',', '.').toDoubleOrNull()
    val valid = properties.any { it.id == propertyId } && crops.any { it.id == cropId } && Validation.validName(name) && parsed != null && Validation.validArea(parsed) && Validation.validDateRange(start, end)
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Nova safra" else "Editar safra") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box {
                OutlinedButton(onClick = { menu = "property" }, modifier = Modifier.fillMaxWidth(), enabled = existing == null) { Text(properties.firstOrNull { it.id == propertyId }?.name ?: "Propriedade") }
                DropdownMenu(menu == "property", { menu = "" }) { properties.forEach { p -> DropdownMenuItem(text = { Text(p.name) }, onClick = { propertyId = p.id; plotId = null; menu = "" }) } }
            }
            Box {
                OutlinedButton(onClick = { menu = "crop" }, modifier = Modifier.fillMaxWidth()) { Text(crops.firstOrNull { it.id == cropId }?.name ?: "Cultura") }
                DropdownMenu(menu == "crop", { menu = "" }) { crops.forEach { c -> DropdownMenuItem(text = { Text(c.name) }, onClick = { cropId = c.id; menu = "" }) } }
            }
            Box {
                OutlinedButton(onClick = { menu = "plot" }, modifier = Modifier.fillMaxWidth()) { Text(propertyPlots.firstOrNull { it.id == plotId }?.name ?: "Talhão (opcional)") }
                DropdownMenu(menu == "plot", { menu = "" }) {
                    DropdownMenuItem(text = { Text("Sem talhão") }, onClick = { plotId = null; menu = "" })
                    propertyPlots.forEach { p -> DropdownMenuItem(text = { Text(p.name) }, onClick = { plotId = p.id; menu = "" }) }
                }
            }
            OutlinedTextField(name, { name = it }, label = { Text("Identificação da safra *") }, singleLine = true)
            OutlinedTextField(area, { area = it }, label = { Text("Área plantada (ha) *") }, singleLine = true)
            OutlinedTextField(start, { start = it }, label = { Text("Início (AAAA-MM-DD)") }, singleLine = true)
            OutlinedTextField(end, { end = it }, label = { Text("Fim (AAAA-MM-DD)") }, singleLine = true)
            OutlinedTextField(status, { status = it }, label = { Text("Situação") }, singleLine = true)
        }
    }, confirmButton = { Button(enabled = valid, onClick = { onSave(HarvestEntity(id = existing?.id ?: 0L, propertyId = propertyId, plotId = plotId, cropId = cropId, name = name.trim(), startDate = start.trim(), endDate = end.trim(), areaHectares = parsed!!, status = status.trim())) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
