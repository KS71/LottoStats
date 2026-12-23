package dk.lottotracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dk.lottotracker.R
import dk.lottotracker.data.Purchase
import dk.lottotracker.ui.CATEGORY_LOTTERI
import dk.lottotracker.ui.CATEGORY_LOTTO
import dk.lottotracker.ui.CATEGORY_SKRABELOD
import dk.lottotracker.ui.CATEGORY_TIPS
import dk.lottotracker.ui.awaitsResult
import dk.lottotracker.ui.PurchaseViewModel
import dk.lottotracker.ui.clubLabel
import dk.lottotracker.ui.money
import dk.lottotracker.ui.percent
import dk.lottotracker.ui.theme.WinGreen
import dk.lottotracker.ui.signedMoney
import dk.lottotracker.ui.toLocalDateTime
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

private data class Stat(
    val name: String,
    val bought: Double,
    val won: Double,
    val count: Int
) {
    val ret: Double get() = if (bought > 0) won / bought * 100.0 else 0.0
    val profit: Double get() = won - bought
}

private fun stats(purchases: List<Purchase>, key: (Purchase) -> String): List<Stat> =
    purchases.filter { it.isResolved }
        .groupBy(key)
        .map { (name, list) ->
            Stat(
                name = name,
                bought = list.sumOf { it.price },
                won = list.sumOf { it.won ?: 0.0 },
                count = list.size
            )
        }
        .sortedByDescending { it.ret }

private fun statFor(name: String, list: List<Purchase>): Stat = Stat(
    name = name,
    bought = list.sumOf { it.price },
    won = list.sumOf { it.won ?: 0.0 },
    count = list.size
)

@Composable
fun StatsScreen(viewModel: PurchaseViewModel, onSettings: () -> Unit = {}) {
    val allPurchases by viewModel.purchases.collectAsState()
    val clubsEnabled by viewModel.clubsEnabled.collectAsState()
    val lotterierEnabled by viewModel.lotterierEnabled.collectAsState()
    val skrabelodderEnabled by viewModel.skrabelodderEnabled.collectAsState()
    val tipsEnabled by viewModel.tipsEnabled.collectAsState()

    // Slåede-fra kategorier holdes helt ude af statistikken. Intet slettes —
    // de kommer med igen, hvis funktionen slås til.
    val purchases = remember(allPurchases, lotterierEnabled, skrabelodderEnabled, tipsEnabled) {
        allPurchases.filter {
            when (it.category) {
                CATEGORY_LOTTERI -> lotterierEnabled
                CATEGORY_SKRABELOD -> skrabelodderEnabled
                CATEGORY_TIPS -> tipsEnabled
                else -> true
            }
        }
    }

    val availableYears = remember(purchases) {
        purchases.map { it.timestamp.toLocalDateTime().year }.distinct().sortedDescending()
    }
    // null = "Alle år". Standard, så de samlede tal foroven dækker hele historikken.
    var selectedYear by rememberSaveable { mutableStateOf<Int?>(null) }
    val year = selectedYear?.takeIf { it in availableYears }

    // Årsvalget gælder hele siden — ikke kun tabellen nederst.
    val inYear = remember(purchases, year) {
        if (year == null) purchases
        else purchases.filter { it.timestamp.toLocalDateTime().year == year }
    }

    val lottoResolved = remember(inYear) {
        inYear.filter { it.category == CATEGORY_LOTTO && it.isResolved }
    }
    val lotteriAll = remember(inYear) {
        inYear.filter { it.category == CATEGORY_LOTTERI }
    }
    val skrabelodAll = remember(inYear) {
        inYear.filter { it.category == CATEGORY_SKRABELOD }
    }
    // Kun afgjorte tipskuponer tæller med — en uafgjort kupon har endnu intet resultat.
    val tipsResolved = remember(inYear) {
        inYear.filter { it.category == CATEGORY_TIPS && it.isResolved }
    }
    val resolved = remember(inYear) { inYear.filter { it.isResolved } }
    val totalBought = remember(resolved) { resolved.sumOf { it.price } }
    val totalWon = remember(resolved) { resolved.sumOf { it.won ?: 0.0 } }
    val totalReturn = if (totalBought > 0) totalWon / totalBought * 100.0 else 0.0
    val pending = inYear.count { awaitsResult(it.category) && !it.isResolved }
    // "Pr. spil" viser lottospil, tips, lotterier OG skrabelodder samlet — kun klubber
    // er lotto-specifikt.
    val byGame = remember(lottoResolved, tipsResolved, lotteriAll, skrabelodAll) {
        stats(lottoResolved + tipsResolved + lotteriAll + skrabelodAll) { it.game }
    }
    val soloClubLabel = stringResource(R.string.solo_club_label)
    val byClub = remember(lottoResolved, soloClubLabel) { stats(lottoResolved) { it.clubLabel(soloClubLabel) } }

    // Sammenligning af de typer der rent faktisk er data på.
    val lottoTypeLabel = stringResource(R.string.type_label_lotto)
    val tipsTypeLabel = stringResource(R.string.type_label_tips)
    val lotteriTypeLabel = stringResource(R.string.type_label_lotterier)
    val skrabelodTypeLabel = stringResource(R.string.type_label_skrabelodder)
    val byType = remember(lottoResolved, tipsResolved, lotteriAll, skrabelodAll, lottoTypeLabel, tipsTypeLabel, lotteriTypeLabel, skrabelodTypeLabel) {
        buildList {
            if (lottoResolved.isNotEmpty()) add(statFor(lottoTypeLabel, lottoResolved))
            if (tipsResolved.isNotEmpty()) add(statFor(tipsTypeLabel, tipsResolved))
            if (lotteriAll.isNotEmpty()) add(statFor(lotteriTypeLabel, lotteriAll))
            if (skrabelodAll.isNotEmpty()) add(statFor(skrabelodTypeLabel, skrabelodAll))
        }.sortedByDescending { it.ret }
    }

    // Er et år valgt, deles der op i årets 12 måneder. Ellers vises ét tal pr. år,
    // så månederne ikke blander flere år sammen. Kun afgjorte køb tæller med, så
    // diagram og tabel stemmer med totalen øverst.
    val displayLocale = Locale.getDefault()
    val buckets = remember(resolved, year, availableYears, displayLocale) {
        if (year != null) {
            (1..12).map { m ->
                val rows = resolved.filter { it.timestamp.toLocalDateTime().monthValue == m }
                val month = Month.of(m)
                ChartBucket(
                    label = month.getDisplayName(TextStyle.FULL, displayLocale)
                        .replaceFirstChar { it.titlecase(displayLocale) },
                    shortLabel = month.getDisplayName(TextStyle.SHORT, displayLocale)
                        .replaceFirstChar { it.titlecase(displayLocale) }.take(3),
                    bought = rows.sumOf { it.price },
                    won = rows.sumOf { it.won ?: 0.0 }
                )
            }
        } else {
            availableYears.sorted().map { y ->
                val rows = resolved.filter { it.timestamp.toLocalDateTime().year == y }
                ChartBucket(
                    label = y.toString(),
                    shortLabel = y.toString(),
                    bought = rows.sumOf { it.price },
                    won = rows.sumOf { it.won ?: 0.0 }
                )
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Fast overskrift — samme mål som på Køb-siden, så tandhjulet ikke flytter sig
        // når man skifter mellem de to faner.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.nav_statistik),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            // Årsvælgeren styrer hele siden
            YearDropdown(
                years = availableYears,
                selected = year,
                onSelect = { selectedYear = it }
            )
            IconButton(onClick = onSettings) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.content_desc_settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Nettoresultat-kort
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        stringResource(R.string.net_result_label),
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        signedMoney(totalWon - totalBought),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(R.string.net_result_summary, percent(totalReturn), resolved.size),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(14.dp))
                    HeroRow(stringResource(R.string.stat_bought), money(totalBought))
                    HeroRow(stringResource(R.string.stat_won), money(totalWon))
                    if (pending > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.pending_count_summary, pending),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (resolved.isEmpty()) {
                Text(
                    stringResource(R.string.stats_empty_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // Giver kun mening når der er mindst to typer at holde op mod hinanden.
                if (byType.size > 1) {
                    StatCard(stringResource(R.string.stat_by_type), byType)
                }
                if (byGame.isNotEmpty()) StatCard(stringResource(R.string.stat_by_game), byGame)
                // Spiller man kun alene, er en klub-opdeling med én "Alene"-række uden værdi.
                val hasRealClubs = byClub.any { it.name != soloClubLabel }
                if (clubsEnabled && hasRealClubs) StatCard(stringResource(R.string.stat_by_club), byClub)

                val periodTitle = if (year == null) stringResource(R.string.period_by_year) else stringResource(R.string.period_by_month)
                BucketBarCard(stringResource(R.string.bought_and_won_period, periodTitle), buckets)
                PeriodTable(periodTitle, buckets)
            }
        }
    }
}

@Composable
private fun HeroRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StatCard(title: String, rows: List<Stat>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            rows.forEach { s ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(s.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            stringResource(R.string.stat_row_summary, s.count, money(s.bought), money(s.won)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                    }
                    Text(
                        percent(s.ret),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (s.profit >= 0) WinGreen
                        else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodTable(title: String, buckets: List<ChartBucket>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // Header
            Row(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.label_period), modifier = Modifier.weight(1.2f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.stat_bought), modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.stat_won), modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("%", modifier = Modifier.weight(0.6f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("+/-", modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            val da = Locale("da", "DK")
            buckets.forEach { b ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(b.label, modifier = Modifier.weight(1.2f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text(String.format(da, "%.0f", b.bought), modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall)
                    Text(String.format(da, "%.0f", b.won), modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall)
                    Text(
                        if (b.percent == null) "–" else String.format(da, "%.0f%%", b.percent),
                        modifier = Modifier.weight(0.6f),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(signedWhole(b.net, da), modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/** Helt kronebeløb med fortegn, fx "+200" eller "−100". Nul vises uden fortegn. */
private fun signedWhole(value: Double, locale: Locale): String {
    val text = String.format(locale, "%.0f", kotlin.math.abs(value))
    return when {
        text == "0" -> text
        value < 0 -> "−$text"
        else -> "+$text"
    }
}

/** Vælger hvilket år hele statistiksiden dækker. null betyder alle år. */
@Composable
private fun YearDropdown(years: List<Int>, selected: Int?, onSelect: (Int?) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val allYearsLabel = stringResource(R.string.all_years_label)

    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
            ) {
                Text(
                    selected?.toString() ?: allYearsLabel,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = stringResource(R.string.select_year_content_desc), modifier = Modifier.size(20.dp))
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = {
                    Text(
                        allYearsLabel,
                        fontWeight = if (selected == null) FontWeight.Bold else FontWeight.Normal
                    )
                },
                onClick = {
                    onSelect(null)
                    expanded = false
                }
            )
            years.forEach { y ->
                DropdownMenuItem(
                    text = { Text(y.toString(), fontWeight = if (y == selected) FontWeight.Bold else FontWeight.Normal) },
                    onClick = {
                        onSelect(y)
                        expanded = false
                    }
                )
            }
        }
    }
}
