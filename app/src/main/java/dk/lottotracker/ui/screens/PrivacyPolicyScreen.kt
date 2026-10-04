package dk.lottotracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dk.lottotracker.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.privacy_policy_title), fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                stringResource(R.string.privacy_policy_intro),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )

            SectionHeading(stringResource(R.string.privacy_policy_heading_no_data))
            BulletLine(stringResource(R.string.privacy_policy_point_1))
            BulletLine(stringResource(R.string.privacy_policy_point_2))
            BulletLine(stringResource(R.string.privacy_policy_point_3))
            BulletLine(stringResource(R.string.privacy_policy_point_4))
            BulletLine(stringResource(R.string.privacy_policy_point_5))

            Text(
                stringResource(R.string.privacy_policy_sharing),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                stringResource(R.string.privacy_policy_deletion),
                style = MaterialTheme.typography.bodyMedium
            )

            SectionHeading(stringResource(R.string.privacy_policy_heading_analytics))
            Text(
                stringResource(R.string.privacy_policy_analytics_body),
                style = MaterialTheme.typography.bodyMedium
            )

            SectionHeading(stringResource(R.string.privacy_policy_heading_terms))
            Text(
                stringResource(R.string.privacy_policy_terms_body),
                style = MaterialTheme.typography.bodyMedium
            )

            SectionHeading(stringResource(R.string.privacy_policy_heading_contact))
            Text(
                stringResource(R.string.privacy_policy_contact_body),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                stringResource(R.string.privacy_policy_contact_url),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                stringResource(R.string.privacy_policy_updated),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun BulletLine(text: String) {
    Text(
        "•  $text",
        style = MaterialTheme.typography.bodyMedium
    )
}
