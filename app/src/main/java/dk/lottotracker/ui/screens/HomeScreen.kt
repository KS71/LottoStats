package dk.lottotracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dk.lottotracker.R
import dk.lottotracker.data.Purchase
import dk.lottotracker.ui.CATEGORY_LOTTERI
import dk.lottotracker.ui.CATEGORY_LOTTO
import dk.lottotracker.ui.CATEGORY_SKRABELOD
import dk.lottotracker.ui.CATEGORY_TIPS
import dk.lottotracker.ui.awaitsResult
import dk.lottotracker.ui.PurchaseViewModel
import dk.lottotracker.ui.clubLabel
import dk.lottotracker.ui.formatDateTime
import dk.lottotracker.ui.money
import dk.lottotracker.ui.percent
import dk.lottotracker.ui.resultLabel
import dk.lottotracker.ui.signedMoney
import dk.lottotracker.ui.toLocalDateTime
import dk.lottotracker.ui.theme.WinGreen
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private enum class HomeTab { ALLE, AFVENTER, LOTTERIER }

@Composable
fun HomeScreen(
    viewModel: PurchaseViewModel,
    onSettings: () -> Unit = {},
    onOpenLotteri: (String) -> Unit = {}
) {
    val purchases by viewModel.purchases.collectAsState()
    val clubsEnabled by viewModel.clubsEnabled.collectAsState()
    val lotterierEnabled by viewModel.lotterierEnabled.collectAsState()
    val skrabelodderEnabled by viewModel.skrabelodderEnabled.collectAsState()
    val tipsEnabled by viewModel.tipsEnabled.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.ALLE) }
    var selected by rememberSaveable { mutableStateOf<Purchase?>(null) }
    var editing by rememberSaveable { mutableStateOf<Purchase?>(null) }
    var confirmDelete by rememberSaveable { mutableStateOf<Purchase?>(null) }
    var addWinFor by rememberSaveable { mutableStateOf<String?>(null) }
    // Den nuværende måned er åben fra start; resten foldes ud ved tryk.
    var expandedMonths by rememberSaveable { mutableStateOf(setOf(YearMonth.now())) }

    // Slås lotterier fra mens man står på fanen, falder man tilbage til "Alle".
    val tab = if (!lotterierEnabled && selectedTab == HomeTab.LOTTERIER) HomeTab.ALLE else selectedTab

    val lottoPurchases = purchases.filter { it.category == CATEGORY_LOTTO }
    val lotteriPurchases = purchases.filter { it.category == CATEGORY_LOTTERI }
    // Skrabelodder er enkeltkøb med resultat ligesom lotto, så de hører hjemme i listen.
    // "Afventer" gælder kun lotto — et skrabelod er afgjort i samme øjeblik det købes.
    val skrabelodPurchases =
        if (skrabelodderEnabled) purchases.filter { it.category == CATEGORY_SKRABELOD }
        else emptyList()
    // Tips købes før kampene spilles, så de afventer et resultat ligesom lotto.
    val tipsPurchases =
        if (tipsEnabled) purchases.filter { it.category == CATEGORY_TIPS }
        else emptyList()
    // "Alle" skal være alt — også lotteri-betalinger og -gevinster. Ellers passer
    // månedstotalerne her ikke med statistikkens "Total".
    val alle = (lottoPurchases + tipsPurchases + skrabelodPurchases + if (lotterierEnabled) lotteriPurchases else emptyList())
        .sortedByDescending { it.timestamp }
    val afventer = (lottoPurchases + tipsPurchases).filter { !it.isResolved }
        .sortedByDescending { it.timestamp }
    val pendingCount = afventer.size

    val visible = when (tab) {
        HomeTab.ALLE -> alle
        HomeTab.AFVENTER -> afventer
        HomeTab.LOTTERIER -> emptyList()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Lotto",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onSettings) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.content_desc_settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Chip(
                text = stringResource(R.string.home_tab_all, alle.size),
                selected = tab == HomeTab.ALLE,
                onClick = { selectedTab = HomeTab.ALLE },
                modifier = Modifier.weight(1f)
            )
            Chip(
                text = stringResource(R.string.home_tab_pending, pendingCount),
                selected = tab == HomeTab.AFVENTER,
                onClick = { selectedTab = HomeTab.AFVENTER },
                modifier = Modifier.weight(1f)
            )
            if (lotterierEnabled) {
                Chip(
                    text = stringResource(R.string.home_tab_lotteries, lotteriPurchases.map { it.game }.distinct().size),
                    selected = tab == HomeTab.LOTTERIER,
                    onClick = { selectedTab = HomeTab.LOTTERIER },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (tab == HomeTab.LOTTERIER) {
            LotterierTab(
                lotteriPurchases = lotteriPurchases,
                onOpenLotteri = onOpenLotteri
            )
        } else if (visible.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (alle.isEmpty()) stringResource(R.string.home_empty_all)
                    else stringResource(R.string.home_empty_pending),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 36.dp)
                )
            }
        } else if (tab == HomeTab.AFVENTER) {
            // "Afventer" er en huskeliste — her skal alt være synligt, også gamle køb,
            // så den grupperes bevidst ikke i sammenklappelige måneder.
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visible, key = { it.id }) { purchase ->
                    PurchaseCard(purchase, showClub = clubsEnabled) { selected = purchase }
                }
            }
        } else {
            val grouped = remember(visible) {
                visible.groupBy { YearMonth.from(it.timestamp.toLocalDateTime()) }
                    .toList()
                    .sortedByDescending { it.first }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                grouped.forEach { (month, monthPurchases) ->
                    val isExpanded = month in expandedMonths
                    item(key = "header-$month") {
                        MonthHeader(
                            month = month,
                            purchases = monthPurchases,
                            expanded = isExpanded,
                            onClick = {
                                expandedMonths =
                                    if (isExpanded) expandedMonths - month
                                    else expandedMonths + month
                            }
                        )
                    }
                    if (isExpanded) {
                        items(monthPurchases, key = { it.id }) { purchase ->
                            PurchaseCard(purchase, showClub = clubsEnabled) { selected = purchase }
                        }
                    }
                }
            }
        }
    }

    selected?.let { purchase ->
        if (purchase.category == CATEGORY_LOTTERI) {
            // Lotteri-poster har deres egen redigering — beløb og dato i én dialog.
            EditLotteriEntryDialog(
                purchase = purchase,
                onDismiss = { selected = null },
                onSave = { updated ->
                    viewModel.updatePurchase(updated)
                    selected = null
                },
                onDelete = {
                    selected = null
                    confirmDelete = purchase
                },
                onRegisterWin = {
                    selected = null
                    addWinFor = purchase.game
                }
            )
        } else {
            ResultDialog(
                purchase = purchase,
                onDismiss = { selected = null },
                onSave = { won ->
                    viewModel.setResult(purchase, won)
                    selected = null
                },
                onEdit = {
                    selected = null
                    editing = purchase
                },
                onDelete = {
                    selected = null
                    confirmDelete = purchase
                }
            )
        }
    }

    addWinFor?.let { lotteri ->
        AddWinDialog(
            lotteri = lotteri,
            onDismiss = { addWinFor = null },
            onSave = { amount, timestamp ->
                viewModel.addLotteryWin(lotteri, amount, timestamp)
                addWinFor = null
            }
        )
    }

    editing?.let { purchase ->
        EditPurchaseDialog(
            purchase = purchase,
            viewModel = viewModel,
            clubsEnabled = clubsEnabled,
            onDismiss = { editing = null },
            onSave = { updated ->
                viewModel.updatePurchase(updated)
                editing = null
            }
        )
    }

    confirmDelete?.let { purchase ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(stringResource(R.string.confirm_delete_purchase_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.confirm_delete_purchase_body,
                        purchase.game,
                        money(purchase.price),
                        formatDateTime(purchase.timestamp)
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(purchase)
                    confirmDelete = null
                }) { Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text(stringResource(R.string.common_cancel)) }
            }
        )
    }
}

/** Sammenklappelig månedsoverskrift med totaler for måneden. */
@Composable
private fun MonthHeader(
    month: YearMonth,
    purchases: List<Purchase>,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val bought = purchases.sumOf { it.price }
    val won = purchases.sumOf { it.won ?: 0.0 }
    val net = won - bought
    val displayLocale = Locale.getDefault()
    val monthName = remember(month, displayLocale) {
        month.month.getDisplayName(TextStyle.FULL, displayLocale)
            .replaceFirstChar { it.titlecase(displayLocale) } + " " + month.year
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
            contentColor = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface
        ),
        border = if (expanded) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(monthName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.home_month_summary, purchases.size, money(bought), money(won)),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Text(
                signedMoney(net),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer
                else if (net >= 0) WinGreen else MaterialTheme.colorScheme.error
            )
            Icon(
                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = stringResource(if (expanded) R.string.home_hide_month else R.string.home_show_month),
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

private data class LotteriStat(
    val name: String,
    val bought: Double,
    val won: Double
) {
    val ret: Double get() = if (bought > 0) won / bought * 100.0 else 0.0
}

@Composable
private fun LotterierTab(
    lotteriPurchases: List<Purchase>,
    onOpenLotteri: (String) -> Unit
) {
    val stats = remember(lotteriPurchases) {
        lotteriPurchases.groupBy { it.game }
            .map { (name, list) ->
                LotteriStat(
                    name = name,
                    bought = list.sumOf { it.price },
                    won = list.sumOf { it.won ?: 0.0 }
                )
            }
            .sortedByDescending { it.ret }
    }

    if (stats.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                stringResource(R.string.home_empty_lotterier),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 36.dp)
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(stats, key = { it.name }) { s ->
            LotteriCard(s) { onOpenLotteri(s.name) }
        }
    }
}

@Composable
private fun LotteriCard(stat: LotteriStat, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stat.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.stat_bought_won, money(stat.bought), money(stat.won)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Text(
                    stringResource(R.string.tap_for_details),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Text(
                percent(stat.ret),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = if (stat.won - stat.bought >= 0) WinGreen else MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .then(
                if (selected) Modifier
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(999.dp))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun PurchaseCard(purchase: Purchase, showClub: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // En lotteri-gevinst er en selvstændig post uden pris — så vises kun navnet.
            val isLotteriWin = purchase.category == CATEGORY_LOTTERI && purchase.price == 0.0
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(purchase.game, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    if (!isLotteriWin) {
                        Text(
                            "  · " + money(purchase.price),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                // Klub findes kun for lotto. Er klubber slået fra, vises kun et klubnavn
                // på ældre køb der rent faktisk har ét — ellers ville hver række sige "Alene".
                if (purchase.category == CATEGORY_LOTTO && (showClub || purchase.club.isNotBlank())) {
                    Text(
                        purchase.clubLabel(stringResource(R.string.solo_club_label)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (purchase.club.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                Text(
                    formatDateTime(purchase.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ResultBadge(purchase)
        }
    }
}

@Composable
private fun ResultBadge(purchase: Purchase) {
    // En lotteri-betaling har intet resultat — den er hverken vundet eller tabt.
    val isLotteriPayment =
        purchase.category == CATEGORY_LOTTERI && purchase.price > 0.0 && (purchase.won ?: 0.0) == 0.0
    if (isLotteriPayment) {
        Text(
            text = stringResource(R.string.entry_payment),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )
        return
    }

    val color = when {
        purchase.won == null -> MaterialTheme.colorScheme.onSurface
        purchase.won == 0.0 -> MaterialTheme.colorScheme.error
        else -> WinGreen
    }
    Text(
        text = purchase.resultLabel(stringResource(R.string.result_pending), stringResource(R.string.result_lost)),
        color = color,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun ResultDialog(
    purchase: Purchase,
    onDismiss: () -> Unit,
    onSave: (Double?) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var wonText by rememberSaveable {
        mutableStateOf(
            when (val w = purchase.won) {
                null, 0.0 -> ""
                else -> w.toString()
            }
        )
    }
    val parsedWon = wonText.replace(',', '.').toDoubleOrNull()

    val isLotto = purchase.category == CATEGORY_LOTTO
    // Tips afventer et resultat ligesom lotto, men spilles uden klub.
    val awaits = awaitsResult(purchase.category)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (awaits) R.string.result_dialog_title_lotto else R.string.result_dialog_title_scratch)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (isLotto) "${purchase.game} · ${purchase.clubLabel(stringResource(R.string.solo_club_label))}" else purchase.game)
                Text(
                    stringResource(R.string.home_bought_for_at, money(purchase.price), formatDateTime(purchase.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = wonText,
                    onValueChange = { wonText = it },
                    label = { Text(stringResource(R.string.label_won_kr)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    AssistChip(
                        onClick = { onSave(0.0) },
                        label = { Text(stringResource(R.string.mark_as_lost)) }
                    )
                    // Kun lotto og tips kan sættes tilbage til "afventer" — et skrabelod
                    // er altid afgjort i samme øjeblik det er købt.
                    if (awaits && purchase.isResolved) {
                        AssistChip(
                            onClick = { onSave(null) },
                            label = { Text(stringResource(R.string.reset_action)) }
                        )
                    }
                    AssistChip(
                        onClick = onEdit,
                        label = { Text(stringResource(R.string.edit_purchase_title)) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(parsedWon ?: 0.0) },
                enabled = wonText.isBlank() || parsedWon != null
            ) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) { Text(stringResource(R.string.common_delete)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
            }
        }
    )
}
