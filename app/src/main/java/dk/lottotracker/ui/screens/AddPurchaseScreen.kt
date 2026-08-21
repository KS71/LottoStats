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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dk.lottotracker.ui.CATEGORY_LOTTERI
import dk.lottotracker.ui.CATEGORY_LOTTO
import dk.lottotracker.ui.CATEGORY_SKRABELOD
import dk.lottotracker.ui.PurchaseViewModel
import dk.lottotracker.ui.SOLO_CLUB_LABEL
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
    val clubsEnabled by viewModel.clubsEnabled.collectAsState()
    val lotterierEnabled by viewModel.lotterierEnabled.collectAsState()
    val skrabelodderEnabled by viewModel.skrabelodderEnabled.collectAsState()

    // Kun de kategorier brugeren har slået til. Lotto kan ikke fravælges.
    val categories = buildList {
        add(CATEGORY_LOTTO)
        if (lotterierEnabled) add(CATEGORY_LOTTERI)
        if (skrabelodderEnabled) add(CATEGORY_SKRABELOD)
    }

    val now = remember { LocalDateTime.now().withSecond(0).withNano(0) }
    var selectedCategory by remember { mutableStateOf(CATEGORY_LOTTO) }
    // Slås en kategori fra mens skærmen er åben, falder vi tilbage til lotto.
    val category = if (selectedCategory in categories) selectedCategory else CATEGORY_LOTTO
    var club by remember { mutableStateOf("") }
    var game by remember(gameOptions) { mutableStateOf(gameOptions.firstOrNull() ?: "") }
    var lotteri by remember(lotteriOptions) { mutableStateOf(lotteriOptions.firstOrNull() ?: "") }
    var skrabelod by remember(skrabelodOptions) { mutableStateOf(skrabelodOptions.firstOrNull() ?: "") }
    var priceText by remember { mutableStateOf("") }
    var wonText by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(now.toLocalDate()) }
    var time by remember { mutableStateOf(now.toLocalTime()) }

    var clubExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showTimeHelp by remember { mutableStateOf(false) }

    val isLotto = category == CATEGORY_LOTTO
    val isSkrabelod = category == CATEGORY_SKRABELOD
    val price = priceText.replace(',', '.').toDoubleOrNull()
    // Tom gevinst betyder 0 kr — skrabeloddet gav ikke noget.
    val won = if (wonText.isBlank()) 0.0 else wonText.replace(',', '.').toDoubleOrNull()
    // Klub er valgfri — mange spiller alene og hører ikke til nogen klub.
    val canSave = when {
        isLotto -> game.isNotBlank() && price != null && price > 0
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tilbage")
            }
            Text(
                when {
                    isLotto -> "Nyt køb"
                    isSkrabelod -> "Nyt skrabelod"
                    else -> "Ny lotteri-betaling"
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
                                c,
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
                        label = { Text("Klub (valgfri)") },
                        placeholder = { Text("Spiller du alene? Lad feltet stå tomt") },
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
                                text = { Text(SOLO_CLUB_LABEL) },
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
                    Text("Spil", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            "Du har ingen lottospil. Tilføj et under Indstillinger → Dine lottospil.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else if (isSkrabelod) {
                // Skrabelod — knapper
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Type", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            "Du har ingen skrabelodder. Tilføj et under Indstillinger → Dine skrabelodder.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else {
                // Lotteri — knapper
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Lotteri", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        "Du har ingen lotterier. Tilføj et under Indstillinger → Dine lotterier.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    "En lotteri-betaling gemmes med det samme — der er ikke noget der \"afventer\". " +
                        "Gevinster tastes senere ind under fanen \"Lotterier\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Pris
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("Pris (kr)") },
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
                    label = { Text("Gevinst (kr)") },
                    placeholder = { Text("Ingen gevinst? Lad feltet stå tomt") },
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
                            "Trækningsdato",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(
                            onClick = { showTimeHelp = true },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = "Hvad skal jeg vælge her?",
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
                        "Købt kl.",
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
                        isLotto -> "Gem køb"
                        isSkrabelod -> "Gem skrabelod"
                        else -> "Gem betaling"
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
            title = { Text("Dato og klokkeslæt") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("De to felter betyder ikke det samme:")
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Trækningsdato", fontWeight = FontWeight.Bold)
                        Text(
                            "Datoen for den trækning, du spiller med til — ikke den dag du købte sedlen. " +
                                "Det er trækningsdatoen, der afgør hvilken måned købet tæller med i."
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Købt kl.", fontWeight = FontWeight.Bold)
                        Text(
                            "Klokkeslættet der står på din lottoseddel, altså hvornår du købte den. " +
                                "Køber du flere sedler til samme trækning, er klokkeslættet det eneste, " +
                                "der skiller dem ad — så kan du finde den rigtige seddel igen, når du " +
                                "senere skal taste resultatet ind."
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimeHelp = false }) { Text("Forstået") }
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
