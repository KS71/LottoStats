package dk.lottotracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dk.lottotracker.ui.PurchaseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(
    viewModel: PurchaseViewModel,
    onBack: () -> Unit
) {
    // Guiden nævner kun de funktioner, brugeren rent faktisk har slået til.
    val clubsEnabled by viewModel.clubsEnabled.collectAsState()
    val lotterierEnabled by viewModel.lotterierEnabled.collectAsState()
    val skrabelodderEnabled by viewModel.skrabelodderEnabled.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Sådan bruger du appen", fontWeight = FontWeight.Bold) },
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
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Appen holder styr på, hvad du bruger på lotto — og hvad du får igen. " +
                    "Du taster hvert køb ind, og senere hvad du vandt. Så regner appen ud, " +
                    "hvor stor en del af dine penge du har fået tilbage.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            // Kernen i guiden: hvorfor de tre typer opfører sig forskelligt
            if (lotterierEnabled || skrabelodderEnabled) {
                GuideCard("De forskellige typer") {
                    Text(
                        "Typerne opfører sig forskelligt, fordi du får resultatet at vide " +
                            "på forskellige tidspunkter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TypeBlock(
                        name = "Lotto",
                        timing = "Resultatet kommer senere",
                        body = "Du køber en eller flere rækker, måske en hel kupon, til en trækning, " +
                            "og først bagefter ved du, om du vandt. Derfor får købet status " +
                            "\"Afventer\", indtil du selv taster resultatet ind."
                    )

                    if (lotterierEnabled) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        TypeBlock(
                            name = "Lotteri",
                            timing = "Betaling og gevinst hænger ikke sammen",
                            body = "Du betaler for et lodnummer — måske hver måned eller hvert kvartal — " +
                                "og beholder nummeret i lang tid. Gevinster dukker op undervejs uden at " +
                                "høre til én bestemt betaling. Derfor registrerer du betalinger og " +
                                "gevinster hver for sig, og der findes ingen \"Afventer\"."
                        )
                    }

                    if (skrabelodderEnabled) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        TypeBlock(
                            name = "Skrabelod",
                            timing = "Resultatet kender du med det samme",
                            body = "Du skraber loddet på stedet og ved straks, om der var gevinst. " +
                                "Derfor taster du pris og gevinst ind på én gang. Vandt du ingenting, " +
                                "lader du bare gevinstfeltet stå tomt."
                        )
                    }
                }
            }

            GuideCard("Sådan gør du") {
                Step(1, "Tryk på den runde +-knap nederst for at tilføje et køb.")
                Step(2, "Udfyld felterne og tryk Gem.")
                Step(
                    3,
                    "Når lottotrækningen er sket, går du til fanen \"Afventer\", trykker på " +
                        "købet og taster gevinsten ind — eller markerer det som tabt."
                )
                if (lotterierEnabled) {
                    Step(
                        4,
                        "Vinder du på et lotteri, går du til fanen \"Lotterier\", trykker på " +
                            "lotteriet og tilføjer gevinsten."
                    )
                }
            }

            GuideCard("Dato og klokkeslæt") {
                Text(
                    "Når du gemmer et køb, skal du udfylde to felter, der ikke betyder det samme.",
                    style = MaterialTheme.typography.bodyMedium
                )
                TypeBlock(
                    name = "Trækningsdato",
                    timing = "Ikke den dag du købte sedlen",
                    body = "Datoen for den trækning, du spiller med til. Det er den, der afgør " +
                        "hvilken måned købet tæller med i — både i listen og i statistikken."
                )
                TypeBlock(
                    name = "Købt kl.",
                    timing = "Står trykt på din lottoseddel",
                    body = "Tidspunktet hvor du købte sedlen. Køber du flere sedler til samme " +
                        "trækning, er klokkeslættet det eneste, der skiller dem ad — så kan du " +
                        "finde den rigtige seddel igen, når du senere skal taste resultatet ind."
                )
            }

            if (clubsEnabled) {
                GuideCard("Klubber") {
                    Text(
                        "Spiller du sammen med andre i en lottoklub, kan du sætte en klub på hvert " +
                            "køb. Så kan du bagefter se, hvilken klub der giver dig mest tilbage.\n\n" +
                            "Spiller du alene, lader du bare klubfeltet stå tomt.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Vigtigt: skriv kun din egen andel. Køber I for 210 kr sammen, og du lægger " +
                            "70 kr, skriver du 70 kr — og senere din egen del af gevinsten.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            GuideCard("Statistikken") {
                Text(
                    "Retur viser, hvor stor en del af dine penge du har fået tilbage. Køber du for " +
                        "1.000 kr og vinder 300 kr, er returen 30 %.\n\n" +
                        "Nettoresultat er forskellen mellem det, du har købt for, og det, du har vundet.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Øverst kan du vælge år. Vælger du et bestemt år, gælder det for hele siden — " +
                        "både tal, grafer og tabel. Vælger du \"Alle år\", ser du hele din historik, " +
                        "og tabellen nederst viser ét år ad gangen i stedet for måneder.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Kun afgjorte køb tæller med. Et lottokøb, der stadig afventer et resultat, " +
                        "indgår ikke i beregningerne.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            GuideCard("Husk backup") {
                Text(
                    "Alle dine data ligger kun på din telefon. Intet sendes nogen steder hen, og " +
                        "der er ingen konto eller sky.\n\nDet betyder også, at dine data forsvinder, " +
                        "hvis du afinstallerer appen eller skifter telefon.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Tag derfor en backup en gang imellem under Indstillinger → Eksportér backup, " +
                        "og gem filen et sikkert sted.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            GuideCard("Tilpas appen") {
                Text(
                    "Bruger du ikke klubber, lotterier eller skrabelodder, kan du slå dem fra " +
                        "øverst under Indstillinger. Så forsvinder de fra hele appen — men intet " +
                        "bliver slettet, og du kan altid slå dem til igen.\n\n" +
                        "Samme sted kan du tilføje, omdøbe og fjerne dine egne spil, lotterier og klubber.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                "Held og lykke 🍀",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun GuideCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

/** Én af de tre købstyper, med en kort linje om hvornår resultatet kendes. */
@Composable
private fun TypeBlock(name: String, timing: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(
            timing,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Nummereret trin — rækkefølgen er reel, da man først kan taste resultat efter et køb. */
@Composable
private fun Step(number: Int, text: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            "$number.",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(22.dp)
        )
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
