package br.com.agromanager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.agromanager.data.AgroDatabase
import br.com.agromanager.data.FinancialEntryEntity
import br.com.agromanager.data.HarvestEntity
import br.com.agromanager.data.HarvestRecordEntity
import br.com.agromanager.domain.OperationalCalculations
import java.util.Locale

@Composable
fun ReportsPanel(db: AgroDatabase) {
    val harvests by db.harvestDao().observeAll().collectAsState(initial = emptyList())
    val harvestRecords by db.harvestRecordDao().observeAll().collectAsState(initial = emptyList())
    val properties by db.propertyDao().observeAll().collectAsState(initial = emptyList())
    val finance by db.financialEntryDao().observeAll().collectAsState(initial = emptyList())
    val maintenance by db.maintenanceDao().observeAll().collectAsState(initial = emptyList())

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Relatórios", style = MaterialTheme.typography.titleLarge)
            Text("Indicadores calculados a partir dos registros salvos neste aparelho.", style = MaterialTheme.typography.bodySmall)
        }
        item { SectionTitle("Produtividade por safra") }
        if (harvests.isEmpty()) {
            item { ReportCard("Sem safras", "Cadastre uma safra e informe a produção colhida para calcular a produtividade.") }
        } else {
            items(harvests, key = { "yield-${it.id}" }) { harvest ->
                HarvestProductivityCard(harvest, harvestRecords.filter { it.harvestId == harvest.id })
            }
        }
        item { SectionTitle("Custos e resultado por propriedade") }
        if (properties.isEmpty()) {
            item { ReportCard("Sem propriedades", "Cadastre uma propriedade para visualizar os indicadores financeiros.") }
        } else {
            items(properties, key = { "financial-${it.id}" }) { property ->
                val entries = finance.filter { it.propertyId == property.id }
                PropertyFinancialCard(property.name, property.totalAreaHectares, entries)
            }
        }
        item { SectionTitle("Manutenção de máquinas") }
        item {
            val total = maintenance.sumOf { it.cost }
            ReportCard("Custos registrados de manutenção", "R$ ${money(total)} em ${maintenance.size} registro(s). Este total é exibido separadamente e não é somado novamente ao financeiro.")
        }
        item {
            Text(
                "Limites dos indicadores: custos e receitas dependem dos lançamentos feitos no Financeiro. Como os lançamentos ainda são vinculados à propriedade, e não diretamente à safra, o resultado não representa margem de lucro por cultura. Aplicações de insumos sem preço registrado também não entram no custo financeiro.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun HarvestProductivityCard(harvest: HarvestEntity, records: List<HarvestRecordEntity>) {
    val totals = records.groupBy { it.unit.ifBlank { "unidade" } }
        .map { (unit, rows) -> unit to rows.sumOf { it.quantity } }
    val content = when {
        records.isEmpty() -> "Nenhum apontamento de colheita registrado."
        else -> totals.joinToString("\n") { (unit, quantity) ->
            val yieldPerHa = if (harvest.areaHectares > 0) quantity / harvest.areaHectares else null
            if (yieldPerHa == null) "${quantity.pretty()} $unit • área não informada"
            else "${quantity.pretty()} $unit • ${yieldPerHa.pretty()} $unit/ha"
        }
    }
    ReportCard(harvest.name, "Área: ${harvest.areaHectares.pretty()} ha\n$content")
}

@Composable
private fun PropertyFinancialCard(propertyName: String, area: Double, entries: List<FinancialEntryEntity>) {
    val summary = OperationalCalculations.financialSummary(entries)
    val perHectare = if (area > 0) summary.accruedExpenses / area else null
    val detail = buildString {
        append("Competência • Receitas: R$ ${money(summary.accruedIncome)}\n")
        append("Competência • Despesas: R$ ${money(summary.accruedExpenses)}\n")
        append("Resultado por competência: R$ ${money(summary.accruedResult)}\n")
        append("Caixa • Recebido: R$ ${money(summary.receivedIncome)}\n")
        append("Caixa • Pago: R$ ${money(summary.paidExpenses)}\n")
        append("Saldo de caixa: R$ ${money(summary.cashResult)}\n")
        append("A receber: R$ ${money(summary.pendingReceivables)} • A pagar: R$ ${money(summary.pendingPayables)}\n")
        append(if (perHectare == null) "Despesas por hectare: área não informada" else "Despesas lançadas por hectare total: R$ ${money(perHectare)}")
        if (entries.isEmpty()) append("\nNenhum lançamento financeiro.")
    }
    ReportCard(propertyName, detail)
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun ReportCard(title: String, detail: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            HorizontalDivider()
            Text(detail, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun money(value: Double): String = String.format(Locale.forLanguageTag("pt-BR"), "%,.2f", value)
private fun Double.pretty(): String = String.format(Locale.forLanguageTag("pt-BR"), "%,.2f", this)
