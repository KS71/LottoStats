package dk.lottotracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dk.lottotracker.R
import dk.lottotracker.data.Purchase
import dk.lottotracker.ui.CATEGORY_LOTTERI
import dk.lottotracker.ui.PurchaseViewModel
import dk.lottotracker.ui.theme.WinGreen
import dk.lottotracker.ui.formatDateTime
import dk.lottotracker.ui.money
import dk.lottotracker.ui.percent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotteriDetailScreen(
    viewModel: PurchaseViewModel,
    lotteri: String,
    onBack: () -> Unit
) {
    val purchases by viewModel.purchases.collectAsState()
    val entries = remember(purchases, lotteri) {
        purchases
            .filter { it.category == CATEGORY_LOTTERI && it.game == lotteri }
            .sortedByDescending { it.timestamp }
    }
    val bought = remember(entries) { entries.sumOf { it.price } }
    val won = remember(entries) { entries.sumOf { it.won ?: 0.0 } }
    val ret = if (bought > 0) won / bought * 100.0 else 0.0

    var showAddWin by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf<Purchase?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lotteri, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddWin = true }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.lotteri_add_win_title))
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryItem(stringResource(R.string.stat_bought), money(bought))
                    SummaryItem(stringResource(R.string.stat_won), money(won))
                    SummaryItem(stringResource(R.string.stat_return), percent(ret))
                }
            }

            if (entries.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.lotteri_empty_entries),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp, 0.dp, 20.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        EntryRow(entry) { editing = entry }
                    }
                }
            }
        }
    }

    if (showAddWin) {
        AddWinDialog(
            lotteri = lotteri,
            onDismiss = { showAddWin = false },
            onSave = { amount, timestamp ->
                viewModel.addLotteryWin(lotteri, amount, timestamp)
                showAddWin = false
            }
        )
    }

    editing?.let { entry ->
        EditLotteriEntryDialog(
            purchase = entry,
            onDismiss = { editing = null },
            onSave = { updated ->
                viewModel.updatePurchase(updated)
                editing = null
            },
            onDelete = {
                viewModel.delete(entry)
                editing = null
            }
        )
    }
}

@Composable
private fun SummaryItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Composable
private fun EntryRow(entry: Purchase, onClick: () -> Unit) {
    val isPayment = entry.price > 0.0
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(if (isPayment) R.string.entry_payment else R.string.entry_win),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    formatDateTime(entry.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                if (isPayment) "-" + money(entry.price) else "+" + money(entry.won ?: 0.0),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = if (isPayment) MaterialTheme.colorScheme.onSurface else WinGreen
            )
        }
    }
}
