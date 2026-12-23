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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import dk.lottotracker.R
import dk.lottotracker.ui.PurchaseViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: PurchaseViewModel,
    onBack: () -> Unit,
    onOpenGuide: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit = {}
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
    val availableTips by viewModel.availableTips.collectAsState()
    val clubsEnabled by viewModel.clubsEnabled.collectAsState()
    val lotterierEnabled by viewModel.lotterierEnabled.collectAsState()
    val skrabelodderEnabled by viewModel.skrabelodderEnabled.collectAsState()
    val tipsEnabled by viewModel.tipsEnabled.collectAsState()

    var editItem by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }
    var newItemName by rememberSaveable { mutableStateOf("") }
    var deleteItem by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }
    
    var addItemType by rememberSaveable { mutableStateOf<String?>(null) }
    var addItemName by rememberSaveable { mutableStateOf("") }

    // Launcher til at oprette en JSON-fil (eksport)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val json = viewModel.exportAsJson()
            context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
            viewModel.markBackupTaken(purchases.size)
            Toast.makeText(context, context.getString(R.string.toast_backup_saved), Toast.LENGTH_SHORT).show()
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
            Toast.makeText(context, context.getString(R.string.toast_read_file_failed), Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.settings_title), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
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
                            stringResource(R.string.guide_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            stringResource(R.string.guide_card_subtitle),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Sektion: Sprog
            Text(
                stringResource(R.string.settings_section_language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )

            LanguageSelector()

            // Sektion: Anonym brugsstatistik (valgfri, fra som standard)
            var analyticsOn by rememberSaveable { mutableStateOf(dk.lottotracker.Analytics.isEnabled(context)) }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                ToggleRow(
                    title = stringResource(R.string.settings_analytics_title),
                    description = stringResource(R.string.settings_analytics_desc),
                    checked = analyticsOn,
                    onCheckedChange = {
                        analyticsOn = it
                        dk.lottotracker.Analytics.setEnabled(context, it)
                    }
                )
            }

            // Sektion: Funktioner
            Text(
                stringResource(R.string.settings_section_features),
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
                        title = stringResource(R.string.settings_toggle_clubs_title),
                        description = stringResource(R.string.settings_toggle_clubs_desc),
                        checked = clubsEnabled,
                        onCheckedChange = { viewModel.setClubsEnabled(it) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    ToggleRow(
                        title = stringResource(R.string.settings_toggle_tips_title),
                        description = stringResource(R.string.settings_toggle_tips_desc),
                        checked = tipsEnabled,
                        onCheckedChange = { viewModel.setTipsEnabled(it) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    ToggleRow(
                        title = stringResource(R.string.settings_toggle_lotterier_title),
                        description = stringResource(R.string.settings_toggle_lotterier_desc),
                        checked = lotterierEnabled,
                        onCheckedChange = { viewModel.setLotterierEnabled(it) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    ToggleRow(
                        title = stringResource(R.string.settings_toggle_skrabelodder_title),
                        description = stringResource(R.string.settings_toggle_skrabelodder_desc),
                        checked = skrabelodderEnabled,
                        onCheckedChange = { viewModel.setSkrabelodderEnabled(it) }
                    )
                }
            }

            Text(
                stringResource(R.string.settings_features_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Sektion: Backup
            Text(
                stringResource(R.string.settings_section_backup),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (lastBackupTime > 0L) {
                val newPurchases = (purchases.size - lastBackupCount).coerceAtLeast(0)
                Text(
                    text = stringResource(R.string.backup_last_summary, dk.lottotracker.ui.formatDateTime(lastBackupTime)) + "\n" +
                           if (newPurchases > 0) stringResource(R.string.backup_new_purchases, newPurchases) else stringResource(R.string.backup_up_to_date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = stringResource(R.string.backup_none_yet),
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
                            stringResource(R.string.settings_export_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            stringResource(R.string.settings_export_subtitle, purchases.size),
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
                            stringResource(R.string.settings_import_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            stringResource(R.string.settings_import_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                stringResource(R.string.settings_backup_explainer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Sektion: Administrer Spil & Klubber
            Text(
                stringResource(R.string.settings_section_data),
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
                    SectionLabel(stringResource(R.string.settings_label_games), isFirst = true)
                    if (availableGames.isEmpty()) EmptyHint(stringResource(R.string.settings_empty_games))
                    availableGames.forEach { game ->
                        NameRow(
                            name = game,
                            onEdit = { editItem = "game" to game; newItemName = game },
                            onDelete = { deleteItem = "game" to game }
                        )
                    }
                    TextButton(onClick = { addItemType = "game"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(stringResource(R.string.settings_add_game_button))
                    }

                    if (tipsEnabled) {
                        SectionLabel(stringResource(R.string.settings_label_tips))
                        if (availableTips.isEmpty()) EmptyHint(stringResource(R.string.settings_empty_tips))
                        availableTips.forEach { tips ->
                            NameRow(
                                name = tips,
                                onEdit = { editItem = "tips" to tips; newItemName = tips },
                                onDelete = { deleteItem = "tips" to tips }
                            )
                        }
                        TextButton(onClick = { addItemType = "tips"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(stringResource(R.string.settings_add_tips_button))
                        }
                    }

                    if (lotterierEnabled) {
                        SectionLabel(stringResource(R.string.settings_label_lotterier))
                        if (availableLotterier.isEmpty()) EmptyHint(stringResource(R.string.settings_empty_lotterier))
                        availableLotterier.forEach { lotteri ->
                            NameRow(
                                name = lotteri,
                                onEdit = { editItem = "lotteri" to lotteri; newItemName = lotteri },
                                onDelete = { deleteItem = "lotteri" to lotteri }
                            )
                        }
                        TextButton(onClick = { addItemType = "lotteri"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(stringResource(R.string.settings_add_lotteri_button))
                        }
                    }

                    if (skrabelodderEnabled) {
                        SectionLabel(stringResource(R.string.settings_label_skrabelodder))
                        if (availableSkrabelodder.isEmpty()) EmptyHint(stringResource(R.string.settings_empty_skrabelodder))
                        availableSkrabelodder.forEach { skrabelod ->
                            NameRow(
                                name = skrabelod,
                                onEdit = { editItem = "skrabelod" to skrabelod; newItemName = skrabelod },
                                onDelete = { deleteItem = "skrabelod" to skrabelod }
                            )
                        }
                        TextButton(onClick = { addItemType = "skrabelod"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(stringResource(R.string.settings_add_skrabelod_button))
                        }
                    }

                    if (clubsEnabled) {
                        SectionLabel(stringResource(R.string.settings_label_clubs))
                        if (availableClubs.isEmpty()) EmptyHint(stringResource(R.string.settings_empty_clubs))
                        availableClubs.forEach { club ->
                            NameRow(
                                name = club,
                                onEdit = { editItem = "club" to club; newItemName = club },
                                onDelete = { deleteItem = "club" to club }
                            )
                        }
                        TextButton(onClick = { addItemType = "club"; addItemName = "" }, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(stringResource(R.string.settings_add_club_button))
                        }
                    }
                }
            }

            // Privatlivspolitik — skal kunne tilgås fra appen, ikke kun Play Store-listen
            TextButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.settings_privacy_policy))
            }

            // Appens version — så du kan se hvilken udgave du har installeret
            Text(
                stringResource(R.string.settings_version, dk.lottotracker.BuildConfig.VERSION_NAME),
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
            title = { Text(stringResource(R.string.settings_import_confirm_title)) },
            text = {
                Text(stringResource(R.string.settings_import_confirm_body, purchases.size))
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
                            context.getString(R.string.toast_import_success, count),
                            Toast.LENGTH_SHORT
                        ).show()
                    }.onFailure { e ->
                        Toast.makeText(
                            context,
                            context.getString(R.string.toast_import_error, e.message),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }) {
                    Text(stringResource(R.string.settings_import_confirm_action), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImportConfirm = false
                    pendingJson = null
                }) {
                    Text(stringResource(R.string.common_cancel))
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
                    stringResource(
                        when (editItem!!.first) {
                            "game" -> R.string.settings_edit_game_title
                            "tips" -> R.string.settings_edit_tips_title
                            "lotteri" -> R.string.settings_edit_lotteri_title
                            "skrabelod" -> R.string.settings_edit_skrabelod_title
                            else -> R.string.settings_edit_club_title
                        }
                    )
                )
            },
            text = {
                Column {
                    Text(stringResource(R.string.settings_edit_name_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp))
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
                        "tips" -> viewModel.renameTips(oldName, newItemName)
                        "lotteri" -> viewModel.renameLotteri(oldName, newItemName)
                        "skrabelod" -> viewModel.renameSkrabelod(oldName, newItemName)
                        else -> viewModel.renameClub(oldName, newItemName)
                    }
                    editItem = null
                }) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = {
                TextButton(onClick = { editItem = null }) { Text(stringResource(R.string.common_cancel)) }
            }
        )
    }

    // Dialog for tilføjelse
    if (addItemType != null) {
        AlertDialog(
            onDismissRequest = { addItemType = null },
            title = {
                Text(
                    stringResource(
                        when (addItemType) {
                            "game" -> R.string.settings_add_game_title
                            "tips" -> R.string.settings_add_tips_title
                            "lotteri" -> R.string.settings_add_lotteri_title
                            "skrabelod" -> R.string.settings_add_skrabelod_title
                            else -> R.string.settings_add_club_title
                        }
                    )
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
                        "tips" -> viewModel.addCustomTips(addItemName)
                        "lotteri" -> viewModel.addCustomLotteri(addItemName)
                        "skrabelod" -> viewModel.addCustomSkrabelod(addItemName)
                        else -> viewModel.addCustomClub(addItemName)
                    }
                    addItemType = null
                }) { Text(stringResource(R.string.common_add)) }
            },
            dismissButton = {
                TextButton(onClick = { addItemType = null }) { Text(stringResource(R.string.common_cancel)) }
            }
        )
    }

    // Bekræftelse før sletning — køb med navnet bevares, så det er ikke destruktivt
    deleteItem?.let { (type, name) ->
        val label = stringResource(
            when (type) {
                "game" -> R.string.settings_delete_label_game
                "tips" -> R.string.settings_delete_label_tips
                "lotteri" -> R.string.settings_delete_label_lotteri
                "skrabelod" -> R.string.settings_delete_label_skrabelod
                else -> R.string.settings_delete_label_club
            }
        )
        AlertDialog(
            onDismissRequest = { deleteItem = null },
            title = { Text(stringResource(R.string.settings_remove_title, name)) },
            text = {
                Text(stringResource(R.string.settings_remove_body, name, label))
            },
            confirmButton = {
                TextButton(onClick = {
                    when (type) {
                        "game" -> viewModel.deleteGame(name)
                        "tips" -> viewModel.deleteTips(name)
                        "lotteri" -> viewModel.deleteLotteri(name)
                        "skrabelod" -> viewModel.deleteSkrabelod(name)
                        else -> viewModel.deleteClub(name)
                    }
                    deleteItem = null
                }) { Text(stringResource(R.string.settings_remove_action), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteItem = null }) { Text(stringResource(R.string.common_cancel)) }
            }
        )
    }
}

/** To-valgs sprogvælger (Dansk/English) der skifter appens sprog med det samme. */
@Composable
private fun LanguageSelector() {
    val currentTag = AppCompatDelegate.getApplicationLocales().get(0)?.language
    val selected = if (currentTag == "en") "en" else "da"

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    ) {
        LanguageOption(
            label = "Dansk",
            selected = selected == "da",
            onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("da")) },
            modifier = Modifier.weight(1f)
        )
        LanguageOption(
            label = "English",
            selected = selected == "en",
            onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en")) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun LanguageOption(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
    ) {
        Text(
            label,
            textAlign = TextAlign.Center,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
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
            Icon(Icons.Filled.Edit, stringResource(R.string.settings_edit_content_desc), Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, stringResource(R.string.settings_remove_content_desc), Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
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
