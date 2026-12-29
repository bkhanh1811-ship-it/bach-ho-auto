package net.prototux.aare.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.prototux.aare.R

/**
 * The step-by-step guide, in plain Vietnamese: shown on first launch and always
 * reachable from the home screen. One numbered step per line, one job per step.
 */
@Composable
internal fun GuideScreen(onDone: () -> Unit) {
    Section(stringResource(R.string.guide_page_title)) {
        Text(stringResource(R.string.guide_intro), style = MaterialTheme.typography.bodyMedium)
    }
    GuideSection(R.string.guide_section_prepare, R.string.guide_prepare_steps)
    GuideSection(R.string.guide_section_cert, R.string.guide_cert_steps)
    GuideSection(R.string.guide_section_connect, R.string.guide_connect_steps)
    GuideSection(R.string.guide_section_split, R.string.guide_split_steps)
    GuideSection(R.string.guide_section_bank, R.string.guide_bank_steps)
    GuideSection(R.string.guide_section_trouble, R.string.guide_trouble_steps)
    Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.guide_done))
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun GuideSection(titleRes: Int, stepsRes: Int) {
    Section(stringResource(titleRes)) {
        Text(
            stringResource(stepsRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
