package dk.lottotracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dk.lottotracker.R
import dk.lottotracker.data.Purchase
import dk.lottotracker.ui.formatDate
import dk.lottotracker.ui.formatTime
import dk.lottotracker.ui.toEpochMillis
import dk.lottotracker.ui.toLocalDateTime
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

/** Dato- og tidsvælger delt af de forskellige lotteri-dialoger. */
@Composable
private fun DateTimeRow(date: java.time.LocalDate, time: LocalTime, onPickDate: () -> Unit, onPickTime: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = onPickDate,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                "  " + formatDate(LocalDateTime.of(date, time)),
                maxLines = 1,
                overflow = TextOverflow.Clip,
                style = MaterialTheme.typography.labelLarge
            )
        }
        OutlinedButton(
            onClick = onPickTime,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier.weight(1f)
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

@Composable
fun AddWinDialog(
    lotteri: String,
    onDismiss: () -> Unit,
    onSave: (Double, Long) -> Unit
) {
    val now = remember { LocalDateTime.now().withSecond(0).withNano(0) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(now.toLocalDate()) }
    var time by rememberSaveable { mutableStateOf(now.toLocalTime()) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    val parsed = amountText.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.lotteri_add_win_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(lotteri)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(stringResource(R.string.label_prize_kr)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    stringResource(R.string.lotteri_when_won),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DateTimeRow(date, time, onPickDate = { showDatePicker = true }, onPickTime = { showTimePicker = true })
            }
        },
        confirmButton = {
            TextButton(
                onClick = { parsed?.let { onSave(it, LocalDateTime.of(date, time).toEpochMillis()) } },
                enabled = parsed != null && parsed > 0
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

/**
 * Redigér eller slet en eksisterende lotteri-hændelse (betaling eller gevinst).
 * En betaling har price > 0 (og won == 0.0); en gevinst har price == 0.0 og won > 0.
 *
 * [onRegisterWin] er en genvej til at oprette en gevinst på samme lotteri. Gevinsten
 * bliver en selvstændig post - den knyttes ikke til den betaling man står på.
 */
@Composable
fun EditLotteriEntryDialog(
    purchase: Purchase,
    onDismiss: () -> Unit,
    onSave: (Purchase) -> Unit,
    onDelete: () -> Unit,
    onRegisterWin: (() -> Unit)? = null
) {
    val isPayment = purchase.price > 0.0
    val initialAmount = if (isPayment) purchase.price else (purchase.won ?: 0.0)
    var amountText by rememberSaveable { mutableStateOf(if (initialAmount == 0.0) "" else initialAmount.toString()) }
    val initialDt = remember(purchase.id) { purchase.timestamp.toLocalDateTime() }
    var date by rememberSaveable { mutableStateOf(initialDt.toLocalDate()) }
    var time by rememberSaveable { mutableStateOf(initialDt.toLocalTime()) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    val parsed = amountText.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (isPayment) R.string.lotteri_edit_payment_title else R.string.lotteri_edit_win_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(purchase.game)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(stringResource(if (isPayment) R.string.label_price_kr else R.string.label_prize_kr)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    stringResource(R.string.label_date),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DateTimeRow(date, time, onPickDate = { showDatePicker = true }, onPickTime = { showTimePicker = true })

                if (isPayment && onRegisterWin != null) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TextButton(
                        onClick = onRegisterWin,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(stringResource(R.string.lotteri_register_win_shortcut))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    parsed?.let {
                        val ts = LocalDateTime.of(date, time).toEpochMillis()
                        val updated = if (isPayment) purchase.copy(price = it, timestamp = ts)
                        else purchase.copy(won = it, timestamp = ts)
                        onSave(updated)
                    }
                },
                enabled = parsed != null && parsed > 0
            ) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) { Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
            }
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
