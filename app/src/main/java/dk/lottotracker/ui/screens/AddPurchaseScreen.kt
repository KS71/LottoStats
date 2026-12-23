package dk.lottotracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dk.lottotracker.R
import dk.lottotracker.ui.CATEGORY_LOTTERI
import dk.lottotracker.ui.CATEGORY_LOTTO
import dk.lottotracker.ui.CATEGORY_SKRABELOD
import dk.lottotracker.ui.CATEGORY_TIPS
import dk.lottotracker.ui.PurchaseViewModel
import dk.lottotracker.ui.categoryDisplayName
import dk.lottotracker.ui.formatDate
import dk.lottotracker.ui.formatTime
import dk.lottotracker.ui.toEpochMillis
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPurchaseScreen(
    viewModel: PurchaseViewModel,
    onDone: () -> Unit
) {
    val clubOptions by viewModel.availableClubs.collectAsState()
    val gameOptions by viewModel.availableGames.collectAsState()
    val lotteriOptions by viewModel.availableLotterier.collectAsState()
    val skrabelodOptions by viewModel.availableSkrabelodder.collectAsState()
    val tipsOptions by viewModel.availableTips.collectAsState()
    val clubsEnabled by viewModel.clubsEnabled.collectAsState()
    val lotterierEnabled by viewModel.lotterierEnabled.collectAsState()
    val skrabelodderEnabled by viewModel.skrabelodderEnabled.collectAsState()
    val tipsEnabled by viewModel.tipsEnabled.collectAsState()

    // Kun de kategorier brugeren har slået til. Lotto kan ikke fravælges.
    val categories = buildList {
        add(CATEGORY_LOTTO)
        if (tipsEnabled) add(CATEGORY_TIPS)
        if (lotterierEnabled) add(CATEGORY_LOTTERI)
        if (skrabelodderEnabled) add(CATEGORY_SKRABELOD)
    }

    val now = remember { LocalDateTime.now().withSecond(0).withNano(0) }
    var selectedCategory by rememberSaveable { mutableStateOf(CATEGORY_LOTTO) }
    // Slås en kategori fra mens skærmen er åben, falder vi tilbage til lotto.
    val category = if (selectedCategory in categories) selectedCategory else CATEGORY_LOTTO
    var club by rememberSaveable { mutableStateOf("") }
    var game by rememberSaveable(gameOptions) { mutableStateOf(gameOptions.firstOrNull() ?: "") }
    var lotteri by rememberSaveable(lotteriOptions) { mutableStateOf(lotteriOptions.firstOrNull() ?: "") }
    var skrabelod by rememberSaveable(skrabelodOptions) { mutableStateOf(skrabelodOptions.firstOrNull() ?: "") }
    var tips by rememberSaveable(tipsOptions) { mutableStateOf(tipsOptions.firstOrNull() ?: "") }
    var priceText by rememberSaveable { mutableStateOf("") }
    var wonText by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(now.toLocalDate()) }
    var time by rememberSaveable { mutableStateOf(now.toLocalTime()) }

    var clubExpanded by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showTimeHelp by rememberSaveable { mutableStateOf(false) }

    val isLotto = category == CATEGORY_LOTTO
    val isSkrabelod = category == CATEGORY_SKRABELOD
    val isTips = category == CATEGORY_TIPS
    val price = priceText.replace(',', '.').toDoubleOrNull()
    // Tom gevinst betyder 0 kr — skrabeloddet gav ikke noget.
    val won = if (wonText.isBlank()) 0.0 else wonText.replace(',', '.').toDoubleOrNull()
    // Klub er valgfri — mange spiller alene og hører ikke til nogen klub.
    val canSave = when {
        isLotto -> game.isNotBlank() && price != null && price > 0
        isTips -> tips.isNotBlank() && price != null && price > 0
        isSkrabelod -> skrabelod.isNotBlank() && price != null && price > 0 && won != null
        else -> lotteri.isNotBlank() && price != null && price > 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDone) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
            }
            Text(
                when {
                    isLotto -> stringResource(R.string.add_purchase_title)
                    isTips -> stringResource(R.string.add_tips_title)
                    isSkrabelod -> stringResource(R.string.add_scratch_title)
                    else -> stringResource(R.string.add_lotteri_title)
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            // Kategori — vises kun hvis der er mere end én at vælge imellem
            if (categories.size > 1) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { c ->
                        val sel = category == c
                        Surface(
                            onClick = { selectedCategory = c },
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            contentColor = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(
                                1.dp,
                                if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                categoryDisplayName(c),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 2.dp)
                            )
                        }
                    }
                }
            }

            if (isLotto) {
                // Klub — kun hvis klub-funktionen er slået til
                if (clubsEnabled) {
                ExposedDropdownMenuBox(
                    expanded = clubExpanded,
                    onExpandedChange = { clubExpanded = it }
                ) {
                    OutlinedTextField(
                        value = club,
                        onValueChange = { club = it },
                        label = { Text(stringResource(R.string.club_optional)) },
                        placeholder = { Text(stringResource(R.string.club_placeholder_add)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clubExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryEditable, true)
                    )
                    ExposedDropdownMenu(
                        expanded = clubExpanded,
                        onDismissRequest = { clubExpanded = false }
                    ) {
                        // Første valg: ryd feltet, så man hurtigt kan gå tilbage til "alene"
                        if (club.isNotBlank()) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.solo_club_label)) },
                                onClick = {
                                    club = ""
                                    clubExpanded = false
                                }
                            )
                        }
                        clubOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    club = option
                                    clubExpanded = false
                                }
                            )
                        }
                    }
                }
                }

                // Spil — knapper
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.label_game), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        gameOptions.forEach { g ->
                            val sel = game == g
                            Surface(
                                onClick = { game = g },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                contentColor = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    g,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                                )
                            }
                        }
                    }
                    if (gameOptions.isEmpty()) {
                        Text(
                            stringResource(R.string.no_games_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else if (isTips) {
                // Tips — knapper. Spilles uden klub, og resultatet kommer efter kampene.
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.label_tips), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        tipsOptions.forEach { t ->
                            val sel = tips == t
                            Surface(
                                onClick = { tips = t },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                contentColor = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    t,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                                )
                            }
                        }
                    }
                    if (tipsOptions.isEmpty()) {
                        Text(
                            stringResource(R.string.no_tips_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else if (isSkrabelod) {
                // Skrabelod — knapper
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.label_type), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        skrabelodOptions.forEach { s ->
                            val sel = skrabelod == s
                            Surface(
                                onClick = { skrabelod = s },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                contentColor = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    s,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                                )
                            }
                        }
                    }
                    if (skrabelodOptions.isEmpty()) {
                        Text(
                            stringResource(R.string.no_scratch_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else {
                // Lotteri — knapper
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.label_lotteri), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        lotteriOptions.forEach { l ->
                            val sel = lotteri == l
                            Surface(
                                onClick = { lotteri = l },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                contentColor = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    l,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
                if (lotteriOptions.isEmpty()) {
                    Text(
                        stringResource(R.string.no_lotteri_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    stringResource(R.string.lotteri_payment_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Pris
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text(stringResource(R.string.label_price_kr)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Gevinst — kun for skrabelodder, hvor resultatet kendes med det samme
            if (isSkrabelod) {
                OutlinedTextField(
                    value = wonText,
                    onValueChange = { wonText = it },
                    label = { Text(stringResource(R.string.label_prize_kr)) },
                    placeholder = { Text(stringResource(R.string.prize_placeholder_scratch)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // De to felter betyder ikke det samme: datoen er trækningsdatoen (den afgør
            // hvilken måned købet tæller med i), mens klokkeslættet er tidspunktet fra
            // selve lottosedlen, så flere sedler til samme trækning kan kendes fra hinanden.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.label_draw_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(
                            onClick = { showTimeHelp = true },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = stringResource(R.string.help_time_content_desc),
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            "  " + formatDate(LocalDateTime.of(date, time)),
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        stringResource(R.string.label_bought_time),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp, bottom = 6.dp)
                    )
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            "  " + formatTime(LocalDateTime.of(date, time)),
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val ts = LocalDateTime.of(date, time).toEpochMillis()
                    when {
                        isLotto -> viewModel.addPurchase(if (clubsEnabled) club else "", game, price!!, ts)
                        isTips -> viewModel.addTipsPurchase(tips, price!!, ts)
                        isSkrabelod -> viewModel.addScratchCard(skrabelod, price!!, won ?: 0.0, ts)
                        else -> viewModel.addLotteryPayment(lotteri, price!!, ts)
                    }
                    onDone()
                },
                enabled = canSave,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                Text(
                    when {
                        isLotto -> stringResource(R.string.save_purchase)
                        isSkrabelod -> stringResource(R.string.save_scratch)
                        else -> stringResource(R.string.save_payment)
                    },
                    modifier = Modifier.padding(vertical = 4.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showTimeHelp) {
        AlertDialog(
            onDismissRequest = { showTimeHelp = false },
            title = { Text(stringResource(R.string.time_help_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.time_help_intro))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(R.string.label_draw_date), fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.time_help_draw_date_body))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(R.string.label_bought_time), fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.time_help_bought_time_body))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimeHelp = false }) { Text(stringResource(R.string.time_help_understood)) }
            }
        )
    }

    if (showDatePicker) {
        val initial = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        DatePickerModal(
            initialMillis = initial,
            onConfirm = { millis ->
                date = LocalDateTime.ofEpochSecond(millis / 1000, 0, ZoneOffset.UTC).toLocalDate()
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showTimePicker) {
        TimePickerModal(
            initialHour = time.hour,
            initialMinute = time.minute,
            onConfirm = { h, m ->
                time = LocalTime.of(h, m)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}
