package dk.lottotracker.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dk.lottotracker.ui.PurchaseViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: PurchaseViewModel,
    onBack: () -> Unit,
    onOpenGuide: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val purchases by viewModel.purchases.collectAsState()
    val lastBackupTime by viewModel.lastBackupTime.collectAsState()
    val lastBackupCount by viewModel.lastBackupCount.collectAsState()
    
    var showImportConfirm by remember { mutableStateOf(false) }
    var pendingJson by remember { mutableStateOf<String?>(null) }

    val availableGames by viewModel.availableGames.collectAsState()
    val availableLotterier by viewModel.availableLotterier.collectAsState()
    val availableClubs by viewModel.availableClubs.collectAsState()
    val availableSkrabelodder by viewModel.availableSkrabelodder.collectAsState()
    val clubsEnabled by viewModel.clubsEnabled.collectAsState()
    val lotterierEnabled by viewModel.lotterierEnabled.collectAsState()
    val skrabelodderEnabled by viewModel.skrabelodderEnabled.collectAsState()

    var editItem by remember { mutableStateOf<Pair<String, String>?>(null) }
    var newItemName by remember { mutableStateOf("") }
    var deleteItem by remember { mutableStateOf<Pair<String, String>?>(null) }
    
    var addItemType by remember { mutableStateOf<String?>(null) }
    var addItemName by remember { mutableStateOf("") }

    // Launcher til at oprette en JSON-fil (eksport)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val json = viewModel.exportAsJson()
            context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
            viewModel.markBackupTaken(purchases.size)
            Toast.makeText(context, "Backup gemt ✓", Toast.LENGTH_SHORT).show()
        }
    }

    // Launcher til at vælge en JSON-fil (import)
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
        if (json != null) {
            pendingJson = json
            showImportConfirm = true
        } else {
            Toast.makeText(context, "Kunne ikke læse filen", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Indstillinger", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tilbage")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Guide — først, så nye brugere ser den med det samme
            Card(
                onClick = onOpenGuide,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Sådan bruger du appen",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Kom godt i gang og se forskellen på de forskellige typer",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Sektion: Funktioner
            Text(
                "Funktioner",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    ToggleRow(
                        title = "Klubber",
                        description = "Slå til hvis du spiller sammen med andre i en lottoklub. " +
                            "Er den slået fra, spørger appen ikke om klub.",
                        checked = clubsEnabled,
                        onCheckedChange = { viewModel.setClubsEnabled(it) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    ToggleRow(
                        title = "Lotterier",
                        description = "Slå til hvis du køber lodsedler til Klasselotteriet, " +
                            "Varelotteriet eller andre lotterier.",
                        checked = lotterierEnabled,
                        onCheckedChange = { viewModel.setLotterierEnabled(it) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    ToggleRow(
                        title = "Skrabelodder",
                        description = "Slå til hvis du køber skrabelodder. Her taster du pris " +
                            "og gevinst ind på én gang, da du skraber med det samme.",
                        checked = skrabelodderEnabled,
                        onCheckedChange = { viewModel.setSkrabelodderEnabled(it) }
                    )
                }
            }

            Text(
                "Slår du en funktion fra, skjules den i hele appen og tælles ikke med i statistikken. " +
                    "Dine gemte køb slettes ikke — de vises igen, hvis du slår funktionen til.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Sektion: Backup
            Text(
                "Backup",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (lastBackupTime > 0L) {
                val newPurchases = (purchases.size - lastBackupCount).coerceAtLeast(0)
                Text(
                    text = "Sidste backup: ${dk.lottotracker.ui.formatDateTime(lastBackupTime)}\n" +
                           if (newPurchases > 0) "$newPurchases nye køb siden sidste backup." else "Backup er fuldt opdateret.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Du har endnu ikke taget en backup.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Eksport-knap
            Card(
                onClick = {
                    val timestamp = java.text.SimpleDateFormat(
                        "yyyy-MM-dd_HHmm", java.util.Locale.US
                    ).format(java.util.Date())
                    exportLauncher.launch("lotto_backup_$timestamp.json")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.FileDownload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Eksportér backup",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${purchases.size} køb gemmes som JSON",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Import-knap
            Card(
                onClick = {
                    importLauncher.launch(arrayOf("application/json", "*/*"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.FileUpload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Importér backup",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Indlæs køb fra en JSON-fil",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                "Backup-filen indeholder alle dine køb i JSON-format. " +
                    "Du kan bruge den til at gendanne dine data, " +
                    "f.eks. efter en geninstallation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Sektion: Administrer Spil & Klubber
            Text(
                "Data",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(vertical = 12.dp)) {
                    SectionLabel("DINE LOTTOSPIL", isFirst = true)
                    if (availableGames.isEmpty()) EmptyHint("Ingen lottospil endnu.")
                    availableGames.forEach { game ->
                        NameRow(
                            name = game,
                            onEdit = { editItem = "game" to game; newItemName = game },
                            onDelete = { deleteItem = "game" to game }
                        )
                    }
                    TextButton(onClick = { addItemType = "game"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text("+ Tilføj lottospil")
                    }

                    if (lotterierEnabled) {
                        SectionLabel("DINE LOTTERIER")
                        if (availableLotterier.isEmpty()) EmptyHint("Ingen lotterier endnu.")
                        availableLotterier.forEach { lotteri ->
                            NameRow(
                                name = lotteri,
                                onEdit = { editItem = "lotteri" to lotteri; newItemName = lotteri },
                                onDelete = { deleteItem = "lotteri" to lotteri }
                            )
                        }
                        TextButton(onClick = { addItemType = "lotteri"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("+ Tilføj lotteri")
                        }
                    }

                    if (skrabelodderEnabled) {
                        SectionLabel("DINE SKRABELODDER")
                        if (availableSkrabelodder.isEmpty()) EmptyHint("Ingen skrabelodder endnu.")
                        availableSkrabelodder.forEach { skrabelod ->
                            NameRow(
                                name = skrabelod,
                                onEdit = { editItem = "skrabelod" to skrabelod; newItemName = skrabelod },
                                onDelete = { deleteItem = "skrabelod" to skrabelod }
                            )
                        }
                        TextButton(onClick = { addItemType = "skrabelod"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("+ Tilføj skrabelod")
                        }
                    }

                    if (clubsEnabled) {
                        SectionLabel("DINE KLUBBER")
                        if (availableClubs.isEmpty()) EmptyHint("Ingen klubber endnu.")
                        availableClubs.forEach { club ->
                            NameRow(
                                name = club,
                                onEdit = { editItem = "club" to club; newItemName = club },
                                onDelete = { deleteItem = "club" to club }
                            )
                        }
                        TextButton(onClick = { addItemType = "club"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("+ Tilføj klub")
                        }
                    }
                }
            }

            // Appens version — så du kan se hvilken udgave du har installeret
            Text(
                "Lotto · version ${dk.lottotracker.BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 16.dp)
            )
        }
    }

    // Bekræftelsesdialog for import
    if (showImportConfirm && pendingJson != null) {
        AlertDialog(
            onDismissRequest = {
                showImportConfirm = false
                pendingJson = null
            },
            title = { Text("Importér backup?") },
            text = {
                Text(
                    "Dette sletter alle nuværende køb (${purchases.size} stk.) " +
                        "og erstatter dem med data fra backup-filen.\n\n" +
                        "Denne handling kan ikke fortrydes."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val json = pendingJson!!
                    showImportConfirm = false
                    pendingJson = null
                    val result = viewModel.importFromJson(json)
                    result.onSuccess { count ->
                        Toast.makeText(
                            context,
                            "$count køb importeret ✓",
                            Toast.LENGTH_SHORT
                        ).show()
                    }.onFailure { e ->
                        Toast.makeText(
                            context,
                            "Fejl: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }) {
                    Text("Importér", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImportConfirm = false
                    pendingJson = null
                }) {
                    Text("Annuller")
                }
            }
        )
    }

    // Dialog for redigering
    if (editItem != null) {
        AlertDialog(
            onDismissRequest = { editItem = null },
            title = {
                Text(
                    when (editItem!!.first) {
                        "game" -> "Rediger lottospil"
                        "lotteri" -> "Rediger lotteri"
                        "skrabelod" -> "Rediger skrabelod"
                        else -> "Rediger klub"
                    }
                )
            },
            text = {
                Column {
                    Text("Navnet opdateres på alle eksisterende køb.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp))
                    OutlinedTextField(
                        value = newItemName,
                        onValueChange = { newItemName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val (type, oldName) = editItem!!
                    when (type) {
                        "game" -> viewModel.renameGame(oldName, newItemName)
                        "lotteri" -> viewModel.renameLotteri(oldName, newItemName)
                        "skrabelod" -> viewModel.renameSkrabelod(oldName, newItemName)
                        else -> viewModel.renameClub(oldName, newItemName)
                    }
                    editItem = null
                }) { Text("Gem") }
            },
            dismissButton = {
                TextButton(onClick = { editItem = null }) { Text("Annuller") }
            }
        )
    }

    // Dialog for tilføjelse
    if (addItemType != null) {
        AlertDialog(
            onDismissRequest = { addItemType = null },
            title = {
                Text(
                    when (addItemType) {
                        "game" -> "Tilføj lottospil"
                        "lotteri" -> "Tilføj lotteri"
                        "skrabelod" -> "Tilføj skrabelod"
                        else -> "Tilføj klub"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = addItemName,
                    onValueChange = { addItemName = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    when (addItemType) {
                        "game" -> viewModel.addCustomGame(addItemName)
                        "lotteri" -> viewModel.addCustomLotteri(addItemName)
                        "skrabelod" -> viewModel.addCustomSkrabelod(addItemName)
                        else -> viewModel.addCustomClub(addItemName)
                    }
                    addItemType = null
                }) { Text("Tilføj") }
            },
            dismissButton = {
                TextButton(onClick = { addItemType = null }) { Text("Annuller") }
            }
        )
    }

    // Bekræftelse før sletning — køb med navnet bevares, så det er ikke destruktivt
    deleteItem?.let { (type, name) ->
        val label = when (type) {
            "game" -> "lottospillet"
            "lotteri" -> "lotteriet"
            "skrabelod" -> "skrabeloddet"
            else -> "klubben"
        }
        AlertDialog(
            onDismissRequest = { deleteItem = null },
            title = { Text("Fjern $name?") },
            text = {
                Text(
                    "$name fjernes fra listen og kan ikke længere vælges når du tilføjer et køb.\n\n" +
                        "Dine eksisterende køb på $label bliver bevaret og tæller stadig med i statistikken. " +
                        "Du kan tilføje navnet igen når som helst."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    when (type) {
                        "game" -> viewModel.deleteGame(name)
                        "lotteri" -> viewModel.deleteLotteri(name)
                        "skrabelod" -> viewModel.deleteSkrabelod(name)
                        else -> viewModel.deleteClub(name)
                    }
                    deleteItem = null
                }) { Text("Fjern", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteItem = null }) { Text("Annuller") }
            }
        )
    }
}

/** Én til/fra-indstilling med overskrift, forklaring og kontakt. */
@Composable
private fun ToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** En række i Data-kortet med navn, rediger- og slet-knap. */
@Composable
private fun NameRow(name: String, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            name,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        IconButton(onClick = onEdit) {
            Icon(Icons.Filled.Edit, "Rediger", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, "Fjern", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )
}

/** Overskrift for en undersektion i "Data"-kortet, med en skillelinje der viser at et nyt afsnit starter. */
@Composable
private fun SectionLabel(text: String, isFirst: Boolean = false) {
    if (!isFirst) {
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(
            horizontal = 20.dp,
            vertical = if (isFirst) 8.dp else 0.dp
        )
    )
    Spacer(Modifier.height(4.dp))
}
