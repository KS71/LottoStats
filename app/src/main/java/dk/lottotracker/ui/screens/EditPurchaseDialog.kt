package dk.lottotracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dk.lottotracker.R
import dk.lottotracker.data.Purchase
import dk.lottotracker.ui.CATEGORY_LOTTO
import dk.lottotracker.ui.CATEGORY_TIPS
import dk.lottotracker.ui.PurchaseViewModel
import dk.lottotracker.ui.formatDate
import dk.lottotracker.ui.formatTime
import dk.lottotracker.ui.toEpochMillis
import dk.lottotracker.ui.toLocalDateTime
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

/**
 * Retter et eksisterende lotto-køb eller skrabelod: spil/type, klub, pris og tidspunkt.
 * Resultatet (gevinsten) rettes et andet sted — i resultat-dialogen — så de to
 * handlinger holdes adskilt.
 */
@Composable
fun EditPurchaseDialog(
    purchase: Purchase,
    viewModel: PurchaseViewModel,
    clubsEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (Purchase) -> Unit
) {
    val isLotto = purchase.category == CATEGORY_LOTTO
    val isTips = purchase.category == CATEGORY_TIPS
    val gameOptions by viewModel.availableGames.collectAsState()
    val skrabelodOptions by viewModel.availableSkrabelodder.collectAsState()
    val tipsOptions by viewModel.availableTips.collectAsState()
    val clubOptions by viewModel.availableClubs.collectAsState()

    // Det nuværende navn skal altid kunne vælges, også hvis det senere er fjernet fra listen.
    val options = remember(isLotto, isTips, gameOptions, skrabelodOptions, tipsOptions, purchase.game) {
        val base = when {
            isLotto -> gameOptions
            isTips -> tipsOptions
            else -> skrabelodOptions
        }
        (base + purchase.game).distinct()
    }

    var game by rememberSaveable(purchase.id) { mutableStateOf(purchase.game) }
    var club by rememberSaveable(purchase.id) { mutableStateOf(purchase.club) }
    var priceText by rememberSaveable(purchase.id) { mutableStateOf(trimZeros(purchase.price)) }
    val initialDt = remember(purchase.id) { purchase.timestamp.toLocalDateTime() }
    var date by rememberSaveable(purchase.id) { mutableStateOf(initialDt.toLocalDate()) }
    var time by rememberSaveable(purchase.id) { mutableStateOf(initialDt.toLocalTime()) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    val price = priceText.replace(',', '.').toDoubleOrNull()
    val canSave = game.isNotBlank() && price != null && price > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    when {
                        isLotto -> R.string.edit_purchase_title
                        isTips -> R.string.edit_tips_title
                        else -> R.string.edit_scratch_title
                    }
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Spil / type
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        stringResource(
                            when {
                                isLotto -> R.string.label_game
                                isTips -> R.string.label_tips
                                else -> R.string.label_type
                            }
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        options.forEach { option ->
                            val sel = game == option
                            Surface(
                                onClick = { game = option },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface,
                                contentColor = if (sel) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (sel) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(
                                    option,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp)
                                )
                            }
                        }
                    }
                }

                // Klub — kun for lotto, og kun hvis funktionen er slået til
                if (isLotto && clubsEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = club,
                            onValueChange = { club = it },
                            label = { Text(stringResource(R.string.club_optional)) },
                            placeholder = { Text(stringResource(R.string.club_placeholder_edit, stringResource(R.string.solo_club_label))) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (clubOptions.isNotEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                clubOptions.forEach { option ->
                                    Surface(
                                        onClick = { club = option },
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Text(
                                            option,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text(stringResource(R.string.label_price_kr)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Samme betydning som på "Nyt køb": datoen er trækningsdatoen,
                // klokkeslættet er det der står på sedlen.
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            stringResource(R.string.label_draw_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                "  " + formatDate(LocalDateTime.of(date, time)),
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        purchase.copy(
                            game = game,
                            club = if (isLotto && clubsEnabled) club.trim() else purchase.club,
                            price = price!!,
                            timestamp = LocalDateTime.of(date, time).toEpochMillis()
                        )
                    )
                },
                enabled = canSave
            ) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        }
    )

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

/** 70.0 → "70", 12.5 → "12.5" — så prisfeltet ikke starter med et grimt ".0". */
private fun trimZeros(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString() else value.toString()
