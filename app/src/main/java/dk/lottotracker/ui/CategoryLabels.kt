package dk.lottotracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dk.lottotracker.R

/** Lokaliseret visningsnavn for en kategori. Den lagrede værdi (fx "Lotto") ændres ikke. */
@Composable
fun categoryDisplayName(category: String): String = when (category) {
    CATEGORY_LOTTO -> stringResource(R.string.category_lotto)
    CATEGORY_LOTTERI -> stringResource(R.string.category_lotteri)
    CATEGORY_SKRABELOD -> stringResource(R.string.category_skrabelod)
    CATEGORY_TIPS -> stringResource(R.string.category_tips)
    else -> category
}
