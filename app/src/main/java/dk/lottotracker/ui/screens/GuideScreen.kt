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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dk.lottotracker.R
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
    val tipsEnabled by viewModel.tipsEnabled.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.guide_title), fontWeight = FontWeight.Bold) },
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
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(R.string.guide_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            // Kernen i guiden: hvorfor de tre typer opfører sig forskelligt
            if (lotterierEnabled || skrabelodderEnabled || tipsEnabled) {
                GuideCard(stringResource(R.string.guide_types_card_title)) {
                    Text(
                        stringResource(R.string.guide_types_intro),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TypeBlock(
                        name = stringResource(R.string.category_lotto),
                        timing = stringResource(R.string.guide_type_lotto_timing),
                        body = stringResource(R.string.guide_type_lotto_body)
                    )

                    if (tipsEnabled) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        TypeBlock(
                            name = stringResource(R.string.category_tips),
                            timing = stringResource(R.string.guide_type_tips_timing),
                            body = stringResource(R.string.guide_type_tips_body)
                        )
                    }

                    if (lotterierEnabled) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        TypeBlock(
                            name = stringResource(R.string.category_lotteri),
                            timing = stringResource(R.string.guide_type_lotteri_timing),
                            body = stringResource(R.string.guide_type_lotteri_body)
                        )
                    }

                    if (skrabelodderEnabled) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        TypeBlock(
                            name = stringResource(R.string.category_skrabelod),
                            timing = stringResource(R.string.guide_type_skrabelod_timing),
                            body = stringResource(R.string.guide_type_skrabelod_body)
                        )
                    }
                }
            }

            GuideCard(stringResource(R.string.guide_howto_card_title)) {
                Step(1, stringResource(R.string.guide_step1))
                Step(2, stringResource(R.string.guide_step2))
                Step(3, stringResource(R.string.guide_step3))
                if (lotterierEnabled) {
                    Step(4, stringResource(R.string.guide_step4))
                }
            }

            GuideCard(stringResource(R.string.guide_datetime_card_title)) {
                Text(
                    stringResource(R.string.guide_datetime_intro),
                    style = MaterialTheme.typography.bodyMedium
                )
                TypeBlock(
                    name = stringResource(R.string.label_draw_date),
                    timing = stringResource(R.string.guide_draw_date_timing),
                    body = stringResource(R.string.guide_draw_date_body2)
                )
                TypeBlock(
                    name = stringResource(R.string.label_bought_time),
                    timing = stringResource(R.string.guide_bought_time_timing),
                    body = stringResource(R.string.guide_bought_time_body2)
                )
            }

            if (clubsEnabled) {
                GuideCard(stringResource(R.string.guide_clubs_card_title)) {
                    Text(
                        stringResource(R.string.guide_clubs_body),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        stringResource(R.string.guide_clubs_note),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            GuideCard(stringResource(R.string.guide_stats_card_title)) {
                Text(
                    stringResource(R.string.guide_stats_body1),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    stringResource(R.string.guide_stats_body2),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    stringResource(R.string.guide_stats_body3),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            GuideCard(stringResource(R.string.guide_backup_card_title)) {
                Text(
                    stringResource(R.string.guide_backup_body1),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    stringResource(R.string.guide_backup_body2),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            GuideCard(stringResource(R.string.guide_customize_card_title)) {
                Text(
                    stringResource(R.string.guide_customize_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                stringResource(R.string.guide_good_luck),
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
