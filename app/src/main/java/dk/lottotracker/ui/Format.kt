package dk.lottotracker.ui

import dk.lottotracker.data.Purchase
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Spiltyper (Lotto-kategorien). Rækkefølgen styrer hvordan de vises. */
val GAMES = listOf("Lotto", "Viking", "Euro")

/**
 * Klubber er personlige, så der er ingen standardklubber — brugeren opretter
 * selv sine egne under Indstillinger eller direkte når et køb tilføjes.
 */
val DEFAULT_CLUBS = emptyList<String>()

/** Standardlotterier (Lotteri-kategorien). Købes periodisk, afventer aldrig. */
val DEFAULT_LOTTERIER = listOf(
    "Klasselotteriet",
    "Landbrugslotteriet",
    "Varelotteriet"
)

/**
 * Skrabelodder skifter navn hele tiden, så der er kun én neutral standard.
 * Brugeren opretter selv de typer, hen rent faktisk køber.
 */
val DEFAULT_SKRABELODDER = listOf("Skrabelod")

const val CATEGORY_LOTTO = "Lotto"
const val CATEGORY_LOTTERI = "Lotteri"

/** Skrabelod: køb og resultat sker samtidig, så [Purchase.won] sættes med det samme. */
const val CATEGORY_SKRABELOD = "Skrabelod"

private val DA = Locale("da", "DK")
private val dateTimeFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy 'kl.' HH:mm")
private val dateFmt = DateTimeFormatter.ofPattern("dd/MM/yy")
private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

fun Long.toLocalDateTime(): LocalDateTime =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDateTime()

fun LocalDateTime.toEpochMillis(): Long =
    atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun formatDateTime(millis: Long): String = millis.toLocalDateTime().format(dateTimeFmt)
fun formatDate(dt: LocalDateTime): String = dt.format(dateFmt)
fun formatTime(dt: LocalDateTime): String = dt.format(timeFmt)

fun money(value: Double): String = String.format(DA, "%,.2f kr", value)
fun percent(value: Double): String = String.format(DA, "%.1f %%", value)

/** Nettoresultat med fortegn, fx "+1.120,00 kr" eller "−521,00 kr". */
fun signedMoney(value: Double): String {
    val sign = if (value < 0) "−" else "+"
    return sign + money(kotlin.math.abs(value))
}

/** Kort resultat-tekst til et køb. */
fun Purchase.resultLabel(pendingLabel: String, lostLabel: String): String = when {
    won == null -> pendingLabel
    won == 0.0 -> lostLabel
    else -> "+" + money(won)
}

/**
 * Vises i stedet for klubnavnet når et lotto-køb ikke hører til en klub —
 * altså når man har spillet alene. Klub er valgfri, og gemmes som tom tekst.
 * Den danske konstant bruges som intern nøgle/fallback (fx til at sammenligne data);
 * den lokaliserede visningstekst hentes separat via stringResource(R.string.solo_club_label).
 */
const val SOLO_CLUB_LABEL = "Alene"

/** Klubnavnet som det skal vises. Tom klub betyder "spillet alene". */
fun Purchase.clubLabel(soloLabel: String = SOLO_CLUB_LABEL): String = club.ifBlank { soloLabel }
