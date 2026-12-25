package br.com.agromanager

import android.app.Activity
import android.database.sqlite.SQLiteDatabase
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.database.sqlite.transaction
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.agromanager.data.AgroDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupPanel(db: AgroDatabase) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val status = remember { mutableStateOf("") }
    val showRestoreConfirm = remember { mutableStateOf(false) }

    val createBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.sqlite3")
    ) { uri ->
        if (uri != null) scope.launch {
            val (message, reopenDatabase) = withContext(Dispatchers.IO) {
                var databaseClosed = false
                val result = runCatching {
                    db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { }
                    AgroDatabase.closeInstance()
                    databaseClosed = true
                    val databaseFile = context.getDatabasePath("agromanager-br.db")
                    check(databaseFile.isFile && databaseFile.length() > 0L) { "Banco local não encontrado ou vazio." }
                    context.contentResolver.openOutputStream(uri, "w")!!.use { output ->
                        databaseFile.inputStream().use { input -> input.copyTo(output) }
                    }
                }
                val text = result.fold(
                    { "Backup criado. Guarde o arquivo em um local seguro." },
                    { "Falha no backup: ${it.message ?: "erro desconhecido"}" }
                )
                text to databaseClosed
            }
            status.value = message
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            if (reopenDatabase) activity?.recreate()
        }
    }

    val restoreBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch {
            val result = withContext(Dispatchers.IO) {
                val temporary = File(context.cacheDir, "agromanager-restore-check.db")
                var databaseClosed = false
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        temporary.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("Não foi possível abrir o arquivo selecionado.")
                    validateBackup(temporary)
                    val destination = context.getDatabasePath("agromanager-br.db")
                    destination.parentFile?.mkdirs()
                    AgroDatabase.closeInstance()
                    databaseClosed = true
                    temporary.copyTo(destination, overwrite = true)
                    File(destination.path + "-wal").delete()
                    File(destination.path + "-shm").delete()
                    "Restauração validada e aplicada."
                } catch (error: Exception) {
                    if (databaseClosed) "Falha após fechar o banco: ${error.message ?: "erro desconhecido"}. O aplicativo será reiniciado para reabrir o banco."
                    else "Restauração cancelada: ${error.message ?: "arquivo inválido"}"
                } finally {
                    temporary.delete()
                }
            }
            status.value = result
            Toast.makeText(context, result, Toast.LENGTH_LONG).show()
            if (result.startsWith("Restauração validada") || result.startsWith("Falha após fechar")) {
                activity?.recreate()
            }
        }
    }

    if (showRestoreConfirm.value) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm.value = false },
            title = { Text("Restaurar backup?") },
            text = { Text("Os dados atuais deste aparelho serão substituídos pelos dados do arquivo selecionado. A restauração aceita backups íntegros das versões 3 e 4; arquivos v3 são atualizados para v4 no arquivo temporário antes da substituição.") },
            confirmButton = {
                Button(onClick = {
                    showRestoreConfirm.value = false
                    restoreBackup.launch(arrayOf("application/vnd.sqlite3", "application/octet-stream", "application/x-sqlite3"))
                }) { Text("Selecionar backup") }
            },
            dismissButton = { TextButton(onClick = { showRestoreConfirm.value = false }) { Text("Cancelar") } }
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Backup e restauração", style = MaterialTheme.typography.titleLarge)
        Text("Crie uma cópia local do banco de dados ou restaure um arquivo salvo anteriormente. Nenhuma conta ou servidor é necessário.")
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Criar backup", style = MaterialTheme.typography.titleMedium)
                Text("Exporta o banco SQLite completo, incluindo cadastros, operações, estoque, abastecimentos e financeiro.")
                Button(
                    onClick = {
                        val date = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                        createBackup.launch("AgroManagerBR-backup-$date.db")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Salvar backup") }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Restaurar backup", style = MaterialTheme.typography.titleMedium)
                Text("Valida a integridade SQLite, a versão do banco e as tabelas obrigatórias antes de substituir os dados atuais.")
                OutlinedButton(onClick = { showRestoreConfirm.value = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Restaurar arquivo")
                }
            }
        }
        if (status.value.isNotBlank()) Text(status.value, style = MaterialTheme.typography.bodySmall)
        Text(
            "Importante: mantenha uma cópia do backup fora do aparelho. A restauração substitui os dados atuais; backups v3 são atualizados para v4 no arquivo temporário; demais versões são recusadas para evitar perda ou corrupção.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

internal fun validateBackup(file: File) {
    require(file.isFile && file.length() > 0L) { "Arquivo vazio ou inexistente." }
    val sqlite = SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READWRITE)
    sqlite.use { database ->
        val version = database.rawQuery("PRAGMA user_version", null).use { cursor ->
            require(cursor.moveToFirst()) { "Não foi possível ler a versão do banco." }
            cursor.getInt(0)
        }
        require(version == 3 || version == 4) { "Versão de banco incompatível. São aceitos backups das versões 3 e 4." }
        if (version == 3) {
            database.transaction {
                execSQL("""CREATE TABLE fuel_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    machineryId INTEGER NOT NULL,
                    liters REAL NOT NULL,
                    totalCost REAL NOT NULL,
                    occurredAt TEXT NOT NULL,
                    meterAtRefuel REAL NOT NULL,
                    isFullTank INTEGER NOT NULL,
                    notes TEXT NOT NULL,
                    FOREIGN KEY(machineryId) REFERENCES machinery(id)
                        ON UPDATE NO ACTION ON DELETE RESTRICT
                )""")
                execSQL("CREATE INDEX index_fuel_records_machineryId ON fuel_records(machineryId)")
                execSQL("CREATE INDEX index_fuel_records_occurredAt ON fuel_records(occurredAt)")
                execSQL("PRAGMA user_version = 4")
            }
        }
        database.rawQuery("PRAGMA integrity_check", null).use { cursor ->
            require(cursor.moveToFirst() && cursor.getString(0) == "ok") { "A verificação de integridade SQLite falhou." }
        }
        database.rawQuery("PRAGMA foreign_key_check", null).use { cursor ->
            require(!cursor.moveToFirst()) { "O backup contém relacionamentos inválidos." }
        }
        val required = setOf(
            "properties", "plots", "crops", "harvests", "field_activities",
            "input_applications", "harvest_records", "inventory_items",
            "inventory_movements", "machinery", "maintenance_records", "financial_entries", "fuel_records"
        )
        val actual = mutableSetOf<String>()
        database.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null).use { cursor ->
            while (cursor.moveToNext()) actual += cursor.getString(0)
        }
        require(actual.containsAll(required)) { "O arquivo não contém todas as tabelas do AgroManager BR." }
    }
}
